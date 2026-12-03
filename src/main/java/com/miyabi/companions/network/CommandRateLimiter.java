package com.miyabi.companions.network;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Un {@link TokenBucket} par joueur, pour le débit des ordres.
 *
 * <p>
 * Paramètres retenus d'après {@code NETWORK_DESIGN.md} §3.1 : <b>10 ordres par seconde</b>, avec une
 * rafale de 10. Un joueur qui clique normalement ne les atteint jamais ; un client modifié qui
 * inonde le canal est écrêté sans kick et sans exception.
 * </p>
 *
 * <p>
 * Deux nettoyages, et aucun ne touche au quota d'un joueur actif :
 * </p>
 * <ul>
 * <li>à la déconnexion, {@link #remove(UUID)} oublie le seau du joueur ;</li>
 * <li>si la map dépasse {@value #MAX_ENTRIES} entrées (déconnexion manquée), seuls les seaux
 * inactifs depuis plus de {@value #IDLE_TTL_MILLIS} ms sont retirés. Un seau plein étant
 * indiscernable d'un seau neuf, cette éviction ne rend aucun jeton.</li>
 * </ul>
 *
 * <p>
 * Une purge qui viderait toute la map remettrait le quota de <b>tous</b> les joueurs d'un coup : un
 * client pourrait s'en servir pour envoyer une rafale sans limite. C'est précisément ce que cette
 * classe ne fait plus.
 * </p>
 */
public final class CommandRateLimiter {

    /** Débit nominal : 10 ordres par seconde. */
    public static final double ORDERS_PER_SECOND = 10.0D;

    /** Taille de rafale : 10 ordres consommables d'un coup. */
    public static final int BURST = 10;

    /** Au-delà de ce nombre d'entrées, les seaux inactifs sont purgés. */
    public static final int MAX_ENTRIES = 256;

    /**
     * Inactivité au-delà de laquelle un seau est jetable.
     *
     * <p>
     * 60 s : un seau se remplit entièrement en 1 s (10 jetons à 10/s). Passé une minute sans usage,
     * le seau est donc plein et son état ne porte plus aucune information utile.
     * </p>
     */
    public static final long IDLE_TTL_MILLIS = 60000L;

    private final Map<UUID, TokenBucket> buckets = new HashMap<>();

    /**
     * Consomme un jeton pour ce joueur.
     *
     * @return {@code false} si le quota est dépassé ; l'appelant répond alors
     *         {@link AckCode#LIMIT_REACHED}
     */
    public boolean tryAcquire(UUID playerUuid, long nowMillis) {
        if (playerUuid == null) {
            return false;
        }
        TokenBucket bucket = this.buckets.get(playerUuid);
        if (bucket == null) {
            bucket = new TokenBucket(BURST, ORDERS_PER_SECOND, nowMillis);
            this.buckets.put(playerUuid, bucket);
        }
        if (this.buckets.size() > MAX_ENTRIES) {
            purgeIdle(nowMillis, playerUuid);
        }
        return bucket.tryAcquire(nowMillis);
    }

    /**
     * Retire les seaux inactifs depuis plus de {@link #IDLE_TTL_MILLIS}.
     *
     * @param nowMillis horloge courante
     * @param keep      seau à ne jamais retirer (le joueur en cours d'appel), ou {@code null}
     * @return nombre de seaux retirés
     */
    int purgeIdle(long nowMillis, UUID keep) {
        int removed = 0;
        Iterator<Map.Entry<UUID, TokenBucket>> iterator = this.buckets.entrySet()
            .iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, TokenBucket> entry = iterator.next();
            if (entry.getKey()
                .equals(keep)) {
                continue;
            }
            long idleMillis = nowMillis - entry.getValue()
                .getLastUsedMillis();
            // Une horloge qui recule donne un âge négatif : on conserve, par prudence.
            if (idleMillis > IDLE_TTL_MILLIS) {
                iterator.remove();
                removed++;
            }
        }
        return removed;
    }

    /** Oublie le quota d'un joueur (déconnexion, changement de session). */
    public void remove(UUID playerUuid) {
        if (playerUuid != null) {
            this.buckets.remove(playerUuid);
        }
    }

    /** Nombre de joueurs suivis (diagnostic). */
    public int size() {
        return this.buckets.size();
    }

    /** Vide la map (arrêt du serveur, tests). */
    public void clear() {
        this.buckets.clear();
    }
}
