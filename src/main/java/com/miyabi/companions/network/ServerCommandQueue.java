package com.miyabi.companions.network;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

import net.minecraft.server.MinecraftServer;

import com.miyabi.companions.MiyabiCompanions;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * File d'ordres reçus sur le thread réseau, vidée sur le thread de jeu.
 *
 * <p>
 * En 1.7.10, {@code SimpleImpl} appelle les handlers sur le <b>thread réseau</b> et l'API du serveur
 * n'offre aucune file de tâches planifiées (contrairement à 1.8 et suivants). Toucher
 * {@code loadedEntityList} depuis ce thread provoquerait une {@code ConcurrentModificationException}
 * dès qu'un chunk se charge : la parade est donc une file thread-safe consommée au tick serveur.
 * </p>
 *
 * <p>
 * Elle est <b>bornée</b> ({@value #MAX_PENDING} entrées, {@value #MAX_PER_TICK} traitées par tick) :
 * un client qui inonderait le canal ne peut ni faire grossir la file sans limite ni monopoliser le
 * tick. Le token bucket de {@link CommandRateLimiter} rend d'ailleurs ce cas improbable.
 * </p>
 *
 * <p>
 * Coût : un tick de latence au plus (50 ms). C'est invisible pour un ordre, et c'est le prix de la
 * sûreté de thread.
 * </p>
 */
public final class ServerCommandQueue {

    /** Nombre maximal de tâches en attente ; au-delà, l'ordre est abandonné. */
    public static final int MAX_PENDING = 256;

    /** Nombre maximal de tâches exécutées par tick. */
    public static final int MAX_PER_TICK = 64;

    private static final Queue<Runnable> QUEUE = new ConcurrentLinkedQueue<>();
    private static final AtomicInteger PENDING = new AtomicInteger();

    private ServerCommandQueue() {
        // Classe utilitaire.
    }

    /**
     * Dépose une tâche (appelé depuis le thread réseau).
     *
     * @return {@code false} si la file est saturée ; l'appelant abandonne l'ordre
     */
    public static boolean enqueue(Runnable task) {
        if (task == null) {
            return false;
        }
        if (PENDING.get() >= MAX_PENDING) {
            return false;
        }
        QUEUE.add(task);
        PENDING.incrementAndGet();
        return true;
    }

    /**
     * Exécute au plus {@code max} tâches. Appelé sur le thread de jeu uniquement.
     *
     * <p>
     * Une tâche qui lève une exception est journalisée puis oubliée : un ordre défectueux ne doit
     * jamais interrompre le tick du serveur ni les ordres suivants.
     * </p>
     *
     * @return nombre de tâches exécutées
     */
    public static int drain(int max) {
        int done = 0;
        while (done < max) {
            Runnable task = QUEUE.poll();
            if (task == null) {
                break;
            }
            PENDING.decrementAndGet();
            try {
                task.run();
            } catch (RuntimeException e) {
                MiyabiCompanions.LOG.error("Miyabi Companions : ordre en file interrompu", e);
            }
            done++;
        }
        return done;
    }

    /** Tâches en attente (diagnostic). */
    public static int pending() {
        return PENDING.get();
    }

    /** Vide la file : arrêt du serveur, ou file orpheline. */
    public static void clear() {
        QUEUE.clear();
        PENDING.set(0);
    }

    /** Enregistre la consommation de la file au tick serveur. Appelé une fois, en init. */
    public static void register() {
        FMLCommonHandler.instance()
            .bus()
            .register(new Handler());
    }

    /** Adaptateur Forge : vide la file à la fin de chaque tick serveur. */
    public static final class Handler {

        @SubscribeEvent
        public void onServerTick(TickEvent.ServerTickEvent event) {
            if (event == null || event.phase != TickEvent.Phase.END) {
                return;
            }
            if (MinecraftServer.getServer() == null) {
                // File orpheline (serveur arrêté entre deux ticks) : on ne garde pas de références.
                clear();
                return;
            }
            drain(MAX_PER_TICK);
        }

        @SubscribeEvent
        public void onServerStopped(FMLServerStoppedEvent event) {
            clear();
        }
    }
}
