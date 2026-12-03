package com.miyabi.companions.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.miyabi.companions.MiyabiCompanions;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

/**
 * Canal réseau du mod et point d'envoi unique.
 *
 * <p>
 * Un seul canal, nommé {@value #CHANNEL_NAME}, tel que spécifié dans {@code NETWORK_DESIGN.md} §2.
 * Deux paquets seulement en Phase 4a : {@link MessageCompanionCommand} (client → serveur) et
 * {@link MessageAck} (serveur → client).
 * </p>
 *
 * <p>
 * Les discriminateurs sont <b>stables</b> et font partie du protocole : ne jamais les réutiliser
 * pour un autre message. Le canal est créé au {@code preInit} des deux côtés, avant toute connexion.
 * </p>
 */
public final class CompanionNetwork {

    /** Nom du canal ; court et stable. */
    public static final String CHANNEL_NAME = "MIYABICOMP";

    private static final CommandRateLimiter RATE_LIMITER = new CommandRateLimiter();
    private static final CommandCooldowns COOLDOWNS = new CommandCooldowns();

    private static SimpleNetworkWrapper channel;

    /**
     * Destination par défaut des acquittements : journalisation seulement.
     *
     * <p>
     * Le client la remplace au démarrage par {@code ClientCommandFeedback}. Sur un serveur dédié,
     * cette implémentation reste en place et ne charge aucune classe cliente.
     * </p>
     */
    private static volatile AckSink ackSink = new AckSink() {

        @Override
        public void onAck(java.util.UUID profileUuid, byte commandId, AckCode code) {
            MiyabiCompanions.LOG.debug("[NET] Ack " + code.name() + " (ordre " + commandId + ") pour " + profileUuid);
        }
    };

    private CompanionNetwork() {
        // Classe utilitaire.
    }

    /**
     * Crée le canal et enregistre les paquets. Appelé une seule fois par côté, au {@code preInit}.
     *
     * <p>
     * Le handler d'{@code Ack} n'est enregistré que côté client : un serveur dédié n'a rien à faire
     * d'un message qui lui est destiné, et cela évite de charger inutilement la chaîne d'affichage.
     * </p>
     */
    public static void register() {
        if (channel != null) {
            return;
        }
        channel = NetworkRegistry.INSTANCE.newSimpleChannel(CHANNEL_NAME);
        channel.registerMessage(
            new MessageCompanionCommand.Handler(),
            MessageCompanionCommand.class,
            MessageCompanionCommand.DISCRIMINATOR,
            Side.SERVER);
        if (FMLCommonHandler.instance()
            .getSide()
            .isClient()) {
            channel.registerMessage(new MessageAck.Handler(), MessageAck.class, MessageAck.DISCRIMINATOR, Side.CLIENT);
        }
    }

    /** Remplace la destination des acquittements (appelé par le proxy client). */
    public static void setAckSink(AckSink sink) {
        if (sink != null) {
            ackSink = sink;
        }
    }

    /** Destination courante des acquittements. */
    public static AckSink ackSink() {
        return ackSink;
    }

    /** Quota d'ordres par joueur (serveur). */
    public static CommandRateLimiter rateLimiter() {
        return RATE_LIMITER;
    }

    /** Intervalle minimal par compagnon (serveur). */
    public static CommandCooldowns cooldowns() {
        return COOLDOWNS;
    }

    /**
     * Envoie un ordre au serveur. À n'appeler que depuis le client.
     *
     * @throws IllegalStateException si le canal n'a pas été enregistré (appel trop tôt)
     */
    public static void sendCommand(MessageCompanionCommand message) {
        requireChannel();
        channel.sendToServer(message);
    }

    /** Envoie un acquittement à un joueur. Appelé depuis le thread serveur uniquement. */
    public static void sendAck(EntityPlayerMP player, MessageAck message) {
        requireChannel();
        // Une déconnexion entre la planification et l'envoi laisse playerNetServerHandler à null.
        if (player != null && player.playerNetServerHandler != null) {
            channel.sendTo(message, player);
        }
    }

    /** Vrai si le canal est prêt (diagnostic et tests). */
    public static boolean isRegistered() {
        return channel != null;
    }

    private static void requireChannel() {
        if (channel == null) {
            throw new IllegalStateException("CompanionNetwork.register() n'a pas encore ete appele");
        }
    }
}
