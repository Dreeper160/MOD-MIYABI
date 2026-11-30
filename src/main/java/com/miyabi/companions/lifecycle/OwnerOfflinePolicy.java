package com.miyabi.companions.lifecycle;

import java.util.Locale;

/**
 * Politique appliquée aux compagnons dont le propriétaire se déconnecte.
 *
 * <p>
 * La décision est volontairement séparée de l'application au monde : elle peut être testée sans
 * serveur. Le coordinateur traduit ensuite {@link Action} en stockage immédiat, en stockage différé
 * ou en absence d'action.
 * </p>
 */
public enum OwnerOfflinePolicy {

    /** Le compagnon reste dans le monde et continue sa vie locale tant que son chunk est chargé. */
    STAY,

    /** Le compagnon rejoint son foyer, avec un délai borné si aucun chemin n'est disponible. */
    GO_HOME,

    /** Le compagnon est rangé immédiatement dans son profil, au foyer. */
    STORE;

    /** Action concrète demandée au coordinateur. */
    public enum Action {
        NONE,
        STORE,
        SCHEDULE
    }

    /**
     * Lit une valeur de configuration sans jamais lever d'exception. Une valeur inconnue ou vide
     * revient à {@link #GO_HOME}, valeur par défaut documentée.
     */
    public static OwnerOfflinePolicy fromConfig(String raw) {
        if (raw == null) {
            return GO_HOME;
        }
        String normalized = raw.trim()
            .toUpperCase(Locale.ROOT);
        for (OwnerOfflinePolicy policy : values()) {
            if (policy.name()
                .equals(normalized)) {
                return policy;
            }
        }
        return GO_HOME;
    }

    /**
     * Décide avec deux faits observés : une entité vivante existe-t-elle, et est-elle déjà au
     * foyer ? Une entité absente est considérée comme déjà rangée.
     */
    public Action decide(boolean hasLiveEntity, boolean atHome) {
        switch (this) {
            case STAY:
                return Action.NONE;
            case STORE:
                return Action.STORE;
            case GO_HOME:
                return !hasLiveEntity || atHome ? Action.STORE : Action.SCHEDULE;
            default:
                throw new IllegalStateException("unknown owner offline policy: " + this);
        }
    }
}
