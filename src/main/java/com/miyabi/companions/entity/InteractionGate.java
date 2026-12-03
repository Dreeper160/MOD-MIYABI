package com.miyabi.companions.entity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Filtre les appels d'interaction dupliqués d'un même joueur sur une même entité.
 *
 * <p>
 * En 1.7.10 avec Backhand, un clic droit peut appeler {@code EntityCompanion.interact} deux fois
 * dans le même tick : une fois pour la main principale, une fois pour la main secondaire. Le
 * premier appel publie l'événement, le second doit être ignoré.
 * </p>
 *
 * <p>
 * L'état est volontairement transitoire : seule la dernière interaction de chaque joueur est
 * mémorisée, et uniquement pour l'entité qui possède cette instance. Aucun accès concurrent n'est
 * prévu : les interactions sont traitées sur le thread serveur.
 * </p>
 */
final class InteractionGate {

    /** Dernier tick d'interaction, par UUID de joueur. */
    private final Map<UUID, Long> lastTickByPlayer = new HashMap<>();

    /**
     * Autorise l'interaction si ce joueur n'a pas déjà interagi avec cette entité pendant le tick.
     *
     * @param playerId identifiant du joueur, jamais {@code null} en pratique
     * @param tick     tick courant du monde
     * @return {@code true} pour le premier appel du tick, {@code false} pour un doublon
     */
    boolean allow(UUID playerId, long tick) {
        if (playerId == null || tick < 0L) {
            return false;
        }

        Long previous = this.lastTickByPlayer.get(playerId);
        if (previous != null && previous.longValue() == tick) {
            return false;
        }

        this.lastTickByPlayer.put(playerId, Long.valueOf(tick));
        return true;
    }
}
