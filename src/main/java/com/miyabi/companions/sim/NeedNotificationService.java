package com.miyabi.companions.sim;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import com.miyabi.companions.data.NeedType;

/**
 * Limite les notifications de besoin : au plus une par propriétaire et par besoin pendant un
 * intervalle donné.
 *
 * <p>
 * Le service est volontairement indépendant de Minecraft : il ne décide que du droit d'envoyer un
 * message. L'adaptateur serveur vérifie que le propriétaire est en ligne, puis écrit dans le chat.
 * Aucune notification n'est destinée à un autre joueur.
 * </p>
 */
public final class NeedNotificationService {

    /** Intervalle par défaut : 6 000 ticks, soit cinq minutes. */
    public static final long DEFAULT_INTERVAL_TICKS = 6000L;

    private final long intervalTicks;
    private final Map<Key, Long> lastSent = new HashMap<>();

    public NeedNotificationService() {
        this(DEFAULT_INTERVAL_TICKS);
    }

    /**
     * @throws IllegalArgumentException si l'intervalle est négatif
     */
    public NeedNotificationService(long intervalTicks) {
        if (intervalTicks < 0L) {
            throw new IllegalArgumentException("intervalTicks must not be negative: " + intervalTicks);
        }
        this.intervalTicks = intervalTicks;
    }

    /**
     * Réserve le droit d'envoyer une notification pour ce propriétaire et ce besoin.
     *
     * <p>
     * Une horloge qui recule autorise de nouveau l'envoi : c'est préférable à un blocage silencieux
     * après une restauration de sauvegarde.
     * </p>
     *
     * @return vrai si une notification peut être envoyée maintenant
     */
    public boolean shouldNotify(UUID ownerUuid, NeedType need, long now) {
        if (ownerUuid == null) {
            throw new IllegalArgumentException("ownerUuid must not be null");
        }
        if (need == null) {
            throw new IllegalArgumentException("need must not be null");
        }
        if (now < 0L) {
            throw new IllegalArgumentException("now must not be negative");
        }

        Key key = new Key(ownerUuid, need);
        Long last = this.lastSent.get(key);
        if (last != null) {
            long elapsed = now - last.longValue();
            if (elapsed >= 0L && elapsed < this.intervalTicks) {
                return false;
            }
        }
        this.lastSent.put(key, Long.valueOf(now));
        return true;
    }

    /** Oublie tous les délais ; appelé au déchargement du monde. */
    public void clear() {
        this.lastSent.clear();
    }

    /** Message chat destiné au propriétaire. */
    public static String message(String name, NeedType need) {
        if (need == null) {
            throw new IllegalArgumentException("need must not be null");
        }
        String who = name == null || name.length() == 0 ? "Votre compagnon" : name;
        if (need == NeedType.ATTENTION) {
            return "Miyabi : " + who + " réclame votre attention.";
        }
        return "Miyabi : " + who + " a besoin de " + label(need) + ".";
    }

    private static String label(NeedType need) {
        switch (need) {
            case SATIETY:
                return "la satiété";
            case ENERGY:
                return "l'énergie";
            case COMFORT:
                return "le confort";
            case ATTENTION:
                return "l'attention";
            case SAFETY:
                return "la sécurité";
            default:
                return need.name()
                    .toLowerCase(Locale.ROOT);
        }
    }

    private static final class Key {

        private final UUID owner;
        private final NeedType need;

        private Key(UUID owner, NeedType need) {
            this.owner = owner;
            this.need = need;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Key)) {
                return false;
            }
            Key key = (Key) other;
            return this.owner.equals(key.owner) && this.need == key.need;
        }

        @Override
        public int hashCode() {
            return 31 * this.owner.hashCode() + this.need.hashCode();
        }
    }
}
