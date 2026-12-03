package com.miyabi.companions.network;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Intervalle minimal entre deux ordres sur le <b>même</b> compagnon.
 *
 * <p>
 * Le token bucket limite le débit par joueur ; ce garde-fou limite le débit par compagnon
 * ({@value #MIN_INTERVAL_TICKS} ticks, soit une seconde). Les deux sont nécessaires : sans le second,
 * un joueur pourrait alterner entre ses seize compagnons pour saturer le comportement.
 * </p>
 *
 * <p>
 * Le temps est un numéro de tick de monde fourni par l'appelant, ce qui garde la classe pure et
 * testable. Un tick qui recule (changement de monde) est traité comme « jamais commandé ».
 * </p>
 */
public final class CommandCooldowns {

    /** Intervalle minimal entre deux ordres sur un même compagnon : 20 ticks (1 seconde). */
    public static final long MIN_INTERVAL_TICKS = 20L;

    private final Map<UUID, Long> lastCommandTick = new HashMap<>();

    /**
     * Vrai si un ordre peut être accepté maintenant pour ce compagnon.
     *
     * @param profileUuid compagnon visé
     * @param currentTick tick de monde courant
     */
    public boolean isReady(UUID profileUuid, long currentTick) {
        if (profileUuid == null) {
            return false;
        }
        Long last = this.lastCommandTick.get(profileUuid);
        if (last == null) {
            return true;
        }
        long elapsed = currentTick - last.longValue();
        return elapsed < 0L || elapsed >= MIN_INTERVAL_TICKS;
    }

    /** Enregistre l'acceptation d'un ordre pour ce compagnon. */
    public void mark(UUID profileUuid, long currentTick) {
        if (profileUuid != null) {
            this.lastCommandTick.put(profileUuid, Long.valueOf(currentTick));
        }
    }

    /** Oublie l'historique d'un compagnon (profil supprimé). */
    public void remove(UUID profileUuid) {
        if (profileUuid != null) {
            this.lastCommandTick.remove(profileUuid);
        }
    }

    public int size() {
        return this.lastCommandTick.size();
    }

    public void clear() {
        this.lastCommandTick.clear();
    }
}
