package com.miyabi.companions.sim;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.miyabi.companions.data.CompanionEventType;
import com.miyabi.companions.data.CompanionProfile;
import com.miyabi.companions.data.NeedType;

/**
 * Fait évoluer les cinq besoins d'un profil.
 *
 * <p>
 * La décroissance est calculée en temps de monde, jamais en nombre d'appels. Le calcul utilise une
 * horloge entière et des taux fixes : découper une même durée en plusieurs appels ne change donc
 * pas le total, à l'arrondi près. Aucun chunk, bloc ou type Minecraft n'est touché.
 * </p>
 */
public final class NeedsSystem {

    /** Durée nominale d'une passe de simulation. */
    public static final int PASS_TICKS = 20;

    /** Plafond par défaut du rattrapage hors ligne : une journée Minecraft. */
    public static final long DEFAULT_OFFLINE_CATCH_UP_CAP_TICKS = 24000L;

    /** Multiplicateur minimal de décroissance. */
    public static final double MIN_DECAY_MULTIPLIER = 0.1D;

    /** Multiplicateur maximal de décroissance. */
    public static final double MAX_DECAY_MULTIPLIER = 10.0D;

    /** Points perdus par 10 000 ticks, avant multiplicateur, dans l'ordre de {@link NeedType}. */
    private static final int[] DECAY_PER_10_000_TICKS = { 139, 208, 104, 167, 0 };

    static {
        if (DECAY_PER_10_000_TICKS.length != NeedType.values().length) {
            throw new ExceptionInInitializerError("decay table must have one entry per NeedType");
        }
    }

    private static final long MULTIPLIER_SCALE = 1000L;
    private static final long DECAY_TIME_SCALE = 10_000L * MULTIPLIER_SCALE;

    private static final int PASSIVE_ATTENTION_CAP = 900;
    private static final int PASSIVE_SAFETY_CAP = 800;

    private final long decayMultiplierPermille;
    private final long offlineCatchUpCapTicks;
    private final Set<UUID> ignoredAlerted = new HashSet<>();

    public NeedsSystem() {
        this(1.0D, DEFAULT_OFFLINE_CATCH_UP_CAP_TICKS);
    }

    /**
     * @param decayMultiplier        multiplicateur de décroissance, entre 0,1 et 10
     * @param offlineCatchUpCapTicks plafond de rattrapage, positif ou nul
     */
    public NeedsSystem(double decayMultiplier, long offlineCatchUpCapTicks) {
        if (!(decayMultiplier >= MIN_DECAY_MULTIPLIER && decayMultiplier <= MAX_DECAY_MULTIPLIER)) {
            throw new IllegalArgumentException("decayMultiplier out of range: " + decayMultiplier);
        }
        if (offlineCatchUpCapTicks < 0L) {
            throw new IllegalArgumentException("offlineCatchUpCapTicks must not be negative");
        }
        this.decayMultiplierPermille = Math.round(decayMultiplier * MULTIPLIER_SCALE);
        this.offlineCatchUpCapTicks = offlineCatchUpCapTicks;
    }

    /**
     * Applique les événements puis la décroissance, sans restauration passive.
     *
     * <p>
     * L'ordre est volontairement fixe : les effets d'événement sont appliqués avant le calcul du
     * temps écoulé, de sorte qu'une restauration ne soit pas immédiatement annulée par la
     * décroissance de la même passe. Cette méthode ne modifie pas la restauration passive, qui est
     * réservée à {@link #pass(CompanionProfile, long, boolean, List)}.
     * </p>
     *
     * @return vrai si un besoin ou l'horodatage a changé
     */
    public boolean advance(CompanionProfile profile, long now, List<CompanionEvent> events) {
        if (profile == null) {
            throw new IllegalArgumentException("profile must not be null");
        }
        if (events == null) {
            throw new IllegalArgumentException("events must not be null");
        }
        if (now < 0L) {
            throw new IllegalArgumentException("now must not be negative");
        }

        boolean changed = false;
        for (CompanionEvent event : events) {
            if (applyEvent(profile, event)) {
                changed = true;
            }
        }

        long last = profile.getLastNeedsTick();
        long effectiveNow = Math.max(now, last);
        if (last == 0L) {
            boolean timestampChanged = last != effectiveNow;
            profile.setLastNeedsTick(effectiveNow);
            return changed || timestampChanged;
        }

        long elapsed = effectiveNow - last;
        if (elapsed > this.offlineCatchUpCapTicks) {
            elapsed = this.offlineCatchUpCapTicks;
        }
        long start = effectiveNow - elapsed;

        if (elapsed > 0L) {
            for (NeedType type : NeedType.values()) {
                int decayPer10k = decayRateFor(type);
                if (decayPer10k == 0) {
                    continue;
                }
                long decayed = decayedPoints(decayPer10k, effectiveNow) - decayedPoints(decayPer10k, start);
                if (decayed <= 0L) {
                    continue;
                }
                int before = profile.getNeed(type);
                int after = (int) Math.max(0L, (long) before - decayed);
                if (after != before) {
                    profile.setNeed(type, after);
                    changed = true;
                }
            }
        }

        boolean timestampChanged = profile.getLastNeedsTick() != effectiveNow;
        profile.setLastNeedsTick(effectiveNow);
        return changed || timestampChanged;
    }

    /**
     * Applique une passe complète : événements, décroissance, puis restauration passive.
     *
     * @param ownerNearby vrai si le propriétaire est en ligne, dans la même dimension et à 16 blocs
     *                    ou moins
     */
    public boolean pass(CompanionProfile profile, long now, boolean ownerNearby, List<CompanionEvent> events) {
        if (events == null) {
            throw new IllegalArgumentException("events must not be null");
        }
        boolean changed = advance(profile, now, events);

        boolean danger = false;
        for (CompanionEvent event : events) {
            if (event != null && event.getType() == CompanionEventType.DANGER
                && profile.getUuid()
                    .equals(event.getProfileUuid())) {
                danger = true;
                break;
            }
        }
        if (applyPassiveRestoration(profile, ownerNearby, danger)) {
            changed = true;
        }
        return changed;
    }

    /**
     * Ajoute un point d'attention si le propriétaire est proche, et un point de sécurité hors
     * danger. Les plafonds sont respectivement 900 et 800.
     */
    public boolean applyPassiveRestoration(CompanionProfile profile, boolean ownerNearby, boolean dangerActive) {
        if (profile == null) {
            throw new IllegalArgumentException("profile must not be null");
        }
        boolean changed = false;
        if (ownerNearby) {
            int attention = profile.getNeed(NeedType.ATTENTION);
            if (attention < PASSIVE_ATTENTION_CAP) {
                profile.setNeed(NeedType.ATTENTION, Math.min(PASSIVE_ATTENTION_CAP, attention + 1));
                changed = true;
            }
        }
        if (!dangerActive) {
            int safety = profile.getNeed(NeedType.SAFETY);
            if (safety < PASSIVE_SAFETY_CAP) {
                profile.setNeed(NeedType.SAFETY, Math.min(PASSIVE_SAFETY_CAP, safety + 1));
                changed = true;
            }
        }
        return changed;
    }

    /**
     * Applique l'effet d'un événement sur les besoins du profil concerné.
     *
     * @return vrai si au moins un besoin a changé
     */
    public boolean applyEvent(CompanionProfile profile, CompanionEvent event) {
        if (profile == null) {
            throw new IllegalArgumentException("profile must not be null");
        }
        if (event == null) {
            throw new IllegalArgumentException("event must not be null");
        }
        if (!profile.getUuid()
            .equals(event.getProfileUuid())) {
            return false;
        }

        boolean changed = false;
        switch (event.getType()) {
            case FED:
                changed |= restore(profile, NeedType.SATIETY, 400, NeedSource.FED);
                changed |= restore(profile, NeedType.COMFORT, 50, NeedSource.FED);
                break;
            case SLEPT:
                changed |= restore(profile, NeedType.ENERGY, 600, NeedSource.SLEPT);
                changed |= restore(profile, NeedType.COMFORT, 200, NeedSource.SLEPT);
                break;
            case INTERACTED:
                changed |= restore(profile, NeedType.ATTENTION, 250, NeedSource.INTERACTED);
                changed |= restore(profile, NeedType.COMFORT, 25, NeedSource.INTERACTED);
                break;
            case SOCIALIZED:
                changed |= restore(profile, NeedType.ATTENTION, 150, NeedSource.SOCIALIZED);
                break;
            case RETURNED_HOME:
                changed |= restore(profile, NeedType.COMFORT, 150, NeedSource.RETURNED_HOME);
                changed |= restore(profile, NeedType.ATTENTION, 100, NeedSource.RETURNED_HOME);
                changed |= restore(profile, NeedType.SAFETY, 200, NeedSource.RETURNED_HOME);
                break;
            case DANGER:
                changed |= restore(profile, NeedType.SAFETY, -(100 + 3 * event.getIntensity()), NeedSource.DANGER);
                break;
            default:
                break;
        }
        return changed;
    }

    /**
     * Restaure ou retire des points à un besoin, sans toucher à {@code lastNeedsTick}.
     *
     * <p>
     * La valeur est bornée à 0–1000. Le paramètre {@code source} sert au diagnostic et n'influence
     * pas le calcul.
     * </p>
     *
     * @return vrai si la valeur a changé
     */
    public boolean restore(CompanionProfile profile, NeedType type, int amount, NeedSource source) {
        if (profile == null) {
            throw new IllegalArgumentException("profile must not be null");
        }
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }
        if (source == null) {
            throw new IllegalArgumentException("source must not be null");
        }
        int before = profile.getNeed(type);
        long target = (long) before + amount;
        int after = (int) Math.max(NeedType.MIN_VALUE, Math.min(NeedType.MAX_VALUE, target));
        if (after != before) {
            profile.setNeed(type, after);
            return true;
        }
        return false;
    }

    /**
     * Détecte le franchissement à la baisse du seuil critique d'attention.
     *
     * <p>
     * L'alerte n'est émise qu'une fois tant que l'attention reste sous 200 ; elle se réarme quand
     * l'attention remonte au-dessus de 350. L'état est transitoire et n'est pas persisté.
     * </p>
     *
     * @return vrai si un nouvel événement {@code IGNORED_LONG_TIME} doit être publié
     */
    public boolean pollIgnoredLongTime(CompanionProfile profile) {
        if (profile == null) {
            throw new IllegalArgumentException("profile must not be null");
        }
        UUID uuid = profile.getUuid();
        int attention = profile.getNeed(NeedType.ATTENTION);
        boolean alerted = this.ignoredAlerted.contains(uuid);
        if (!alerted && attention <= NeedType.CRITICAL_THRESHOLD) {
            this.ignoredAlerted.add(uuid);
            return true;
        }
        if (alerted && attention > NeedType.ALERT_THRESHOLD) {
            this.ignoredAlerted.remove(uuid);
        }
        return false;
    }

    /** Taux de décroissance par 10 000 ticks, avant multiplicateur, pour un besoin. */
    static int decayRateFor(NeedType type) {
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }
        return DECAY_PER_10_000_TICKS[type.ordinal()];
    }

    /**
     * Points de décroissance cumulés depuis le début du monde, pour un taux et un instant donnés.
     *
     * <p>
     * La différence entre deux instants est indépendante du découpage : c'est ce qui rend le
     * résultat stable entre une passe par tick et une passe toutes les 20 ticks. La décomposition
     * évite de multiplier directement un temps de monde par un taux trop grand.
     * </p>
     */
    private long decayedPoints(int ratePer10k, long time) {
        long scaledRate = (long) ratePer10k * this.decayMultiplierPermille;
        long whole = time / DECAY_TIME_SCALE;
        long remainder = time % DECAY_TIME_SCALE;
        return scaledRate * whole + (scaledRate * remainder) / DECAY_TIME_SCALE;
    }
}
