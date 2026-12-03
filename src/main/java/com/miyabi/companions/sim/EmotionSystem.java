package com.miyabi.companions.sim;

import java.util.List;

import com.miyabi.companions.data.CompanionEventType;
import com.miyabi.companions.data.CompanionProfile;
import com.miyabi.companions.data.EmotionType;
import com.miyabi.companions.data.NeedType;
import com.miyabi.companions.data.Personality;
import com.miyabi.companions.data.PersonalityTrait;

/**
 * Dérive l'humeur d'un profil à partir de ses besoins, des événements et de sa personnalité.
 *
 * <p>
 * Les gains d'événement sont immédiats ; l'inertie ramène ensuite les intensités vers des cibles
 * issues des besoins. Les émotions montent plus vite qu'elles ne retombent. Tous les calculs sont
 * déterministes et restent dans les bornes du schéma 2.
 * </p>
 */
public final class EmotionSystem {

    /** Fraction de l'écart parcourue par tick quand une émotion monte. */
    private static final double RISE_PER_TICK = 0.0125D;

    /** Fraction de l'écart parcourue par tick quand une émotion retombe. */
    private static final double FALL_PER_TICK = 0.0025D;

    private static final int[] VECTOR_INTERACTED = { 8, 0, 4, 0, -2, 2, 2, 0 };
    private static final int[] VECTOR_FED = { 10, -4, 0, 0, -6, 0, 6, 0 };
    private static final int[] VECTOR_SLEPT = { 4, -4, 0, -4, -6, 0, 12, 0 };
    private static final int[] VECTOR_DANGER = { -6, 4, 0, 20, 4, 4, -10, 0 };
    private static final int[] VECTOR_TASK_DONE = { 8, -2, 2, 0, -4, 4, 2, 10 };
    private static final int[] VECTOR_TASK_FAILED = { -4, 4, 0, 0, 12, 0, -4, -4 };
    private static final int[] VECTOR_SOCIALIZED = { 10, -4, 4, 0, -2, 4, 4, 0 };
    private static final int[] VECTOR_IGNORED = { -6, 10, 0, 0, 4, 0, -4, 0 };
    private static final int[] VECTOR_RETURNED_HOME = { 12, -8, 2, -6, -4, 2, 8, 2 };
    private static final int[] VECTOR_NONE = { 0, 0, 0, 0, 0, 0, 0, 0 };

    /**
     * Applique une impulsion d'événement, puis fait évoluer l'humeur vers ses cibles.
     *
     * <p>
     * Si l'humeur n'a jamais été initialisée ({@code lastMoodTick == 0}), elle est seulement
     * horodatée : aucune inertie rétroactive n'est appliquée au premier chargement.
     * </p>
     *
     * @return vrai si une intensité, la valence, l'arousal ou l'horodatage a changé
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

        long last = profile.getLastMoodTick();
        long effectiveNow = Math.max(now, last);
        if (last == 0L) {
            boolean timestampChanged = last != effectiveNow;
            profile.setLastMoodTick(effectiveNow);
            return changed || timestampChanged;
        }

        long elapsed = effectiveNow - last;
        double rise = Math.min(1.0D, elapsed * RISE_PER_TICK);
        double fall = Math.min(1.0D, elapsed * FALL_PER_TICK);
        int[] targets = targetsFromNeeds(profile);

        for (EmotionType emotion : EmotionType.values()) {
            int current = profile.getEmotion(emotion);
            int target = targets[emotion.ordinal()];
            double factor = target >= current ? rise : fall;
            int next = (int) Math.round(current + (target - current) * factor);
            next = clamp(next, EmotionType.MIN_INTENSITY, EmotionType.MAX_INTENSITY);
            if (next != current) {
                profile.setEmotion(emotion, next);
                changed = true;
            }
        }

        if (updateValenceAndArousal(profile)) {
            changed = true;
        }
        boolean timestampChanged = profile.getLastMoodTick() != effectiveNow;
        profile.setLastMoodTick(effectiveNow);
        return changed || timestampChanged;
    }

    /**
     * Applique immédiatement le vecteur d'un événement, pondéré par la personnalité.
     *
     * @return vrai si l'humeur a changé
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

        int[] vector = vectorFor(event.getType());
        boolean changed = false;
        for (EmotionType emotion : EmotionType.values()) {
            int base = vector[emotion.ordinal()];
            if (base == 0) {
                continue;
            }
            int impulse = scale(base, event.getIntensity());
            int weighted = weight(profile, event.getType(), emotion, impulse);
            if (weighted == 0) {
                continue;
            }
            int before = profile.getEmotion(emotion);
            int after = clamp(before + weighted, EmotionType.MIN_INTENSITY, EmotionType.MAX_INTENSITY);
            if (after != before) {
                profile.setEmotion(emotion, after);
                changed = true;
            }
        }
        if (updateValenceAndArousal(profile)) {
            changed = true;
        }
        return changed;
    }

    /**
     * Émotion dominante, les égalités étant tranchées par l'ordre fixe de {@link EmotionType}.
     */
    public EmotionType dominant(CompanionProfile profile) {
        if (profile == null) {
            throw new IllegalArgumentException("profile must not be null");
        }
        EmotionType dominant = EmotionType.JOY;
        int maximum = profile.getEmotion(dominant);
        for (EmotionType emotion : EmotionType.values()) {
            int intensity = profile.getEmotion(emotion);
            if (intensity > maximum) {
                maximum = intensity;
                dominant = emotion;
            }
        }
        return dominant;
    }

    /** Cibles d'intensité dérivées des besoins, dans l'ordre de {@link EmotionType}. */
    private static int[] targetsFromNeeds(CompanionProfile profile) {
        int satiety = profile.getNeed(NeedType.SATIETY);
        int energy = profile.getNeed(NeedType.ENERGY);
        int comfort = profile.getNeed(NeedType.COMFORT);
        int attention = profile.getNeed(NeedType.ATTENTION);
        int safety = profile.getNeed(NeedType.SAFETY);

        int[] targets = new int[EmotionType.values().length];
        targets[EmotionType.JOY.ordinal()] = (satiety + comfort + attention) / 60;
        targets[EmotionType.SADNESS.ordinal()] = (1000 - satiety + 1000 - attention + 1000 - energy) / 60;
        targets[EmotionType.CURIOSITY.ordinal()] = (attention + energy) / 80;
        targets[EmotionType.FEAR.ordinal()] = (1000 - safety) / 12;
        targets[EmotionType.FRUSTRATION.ordinal()] = (1000 - comfort + 1000 - satiety) / 50;
        targets[EmotionType.EXCITEMENT.ordinal()] = (energy + attention) / 120;
        targets[EmotionType.CALM.ordinal()] = (comfort + safety) / 50;
        targets[EmotionType.PRIDE.ordinal()] = 0;
        return targets;
    }

    private static int[] vectorFor(CompanionEventType type) {
        switch (type) {
            case INTERACTED:
                return VECTOR_INTERACTED;
            case FED:
                return VECTOR_FED;
            case SLEPT:
                return VECTOR_SLEPT;
            case DANGER:
                return VECTOR_DANGER;
            case TASK_DONE:
                return VECTOR_TASK_DONE;
            case TASK_FAILED:
                return VECTOR_TASK_FAILED;
            case SOCIALIZED:
                return VECTOR_SOCIALIZED;
            case IGNORED_LONG_TIME:
                return VECTOR_IGNORED;
            case RETURNED_HOME:
                return VECTOR_RETURNED_HOME;
            default:
                return VECTOR_NONE;
        }
    }

    /**
     * Pondère une impulsion selon le trait principal.
     *
     * <p>
     * Les seuils sont exprimés en pourcentage : 50–150. Pour les émotions négatives, un trait élevé
     * réduit le gain et augmente le soulagement ; pour les émotions positives, il fait l'inverse.
     * </p>
     */
    private static int weight(CompanionProfile profile, CompanionEventType event, EmotionType emotion, int impulse) {
        Personality personality = profile.getPersonality();
        int positive = 100;
        int negative = 100;

        switch (emotion) {
            case FEAR:
                positive = 150 - personality.get(PersonalityTrait.COURAGE);
                negative = 50 + personality.get(PersonalityTrait.COURAGE);
                break;
            case FRUSTRATION:
                positive = 150 - personality.get(PersonalityTrait.PATIENCE);
                negative = 50 + personality.get(PersonalityTrait.PATIENCE);
                break;
            case CURIOSITY:
                positive = 50
                    + (personality.get(PersonalityTrait.CURIOSITY) + personality.get(PersonalityTrait.INTELLIGENCE))
                        / 2;
                negative = 150 - personality.get(PersonalityTrait.INTELLIGENCE);
                break;
            case JOY:
                if (event == CompanionEventType.SOCIALIZED) {
                    positive = 50 + personality.get(PersonalityTrait.SOCIABILITY);
                    negative = 150 - personality.get(PersonalityTrait.SOCIABILITY);
                } else if (event == CompanionEventType.INTERACTED) {
                    positive = 50 + personality.get(PersonalityTrait.AFFECTION);
                    negative = 150 - personality.get(PersonalityTrait.AFFECTION);
                }
                break;
            case CALM:
                if (event == CompanionEventType.INTERACTED || event == CompanionEventType.FED
                    || event == CompanionEventType.SLEPT) {
                    positive = 50 + personality.get(PersonalityTrait.AFFECTION);
                    negative = 150 - personality.get(PersonalityTrait.AFFECTION);
                }
                break;
            case PRIDE:
                if (event == CompanionEventType.TASK_DONE) {
                    positive = 50 + personality.get(PersonalityTrait.DISCIPLINE);
                    negative = 150 - personality.get(PersonalityTrait.DISCIPLINE);
                } else if (event == CompanionEventType.TASK_FAILED) {
                    positive = 50 + personality.get(PersonalityTrait.MOTIVATION);
                    negative = 150 - personality.get(PersonalityTrait.MOTIVATION);
                }
                break;
            case SADNESS:
                if (event == CompanionEventType.TASK_FAILED) {
                    positive = 150 - personality.get(PersonalityTrait.MOTIVATION);
                    negative = 50 + personality.get(PersonalityTrait.MOTIVATION);
                } else if (event == CompanionEventType.IGNORED_LONG_TIME) {
                    positive = 150 - personality.get(PersonalityTrait.INDEPENDENCE);
                    negative = 50 + personality.get(PersonalityTrait.INDEPENDENCE);
                }
                break;
            default:
                break;
        }
        return applyPercent(impulse, impulse >= 0 ? positive : negative);
    }

    private static int scale(int value, int intensity) {
        return applyPercent(value, intensity);
    }

    private static int applyPercent(int value, int percent) {
        long product = (long) value * percent;
        if (product >= 0L) {
            return (int) ((product + 50L) / 100L);
        }
        return (int) -((-product + 50L) / 100L);
    }

    private static boolean updateValenceAndArousal(CompanionProfile profile) {
        int beforeValence = profile.getValence();
        int beforeArousal = profile.getArousal();

        int joy = profile.getEmotion(EmotionType.JOY);
        int sadness = profile.getEmotion(EmotionType.SADNESS);
        int fear = profile.getEmotion(EmotionType.FEAR);
        int frustration = profile.getEmotion(EmotionType.FRUSTRATION);
        int excitement = profile.getEmotion(EmotionType.EXCITEMENT);
        int calm = profile.getEmotion(EmotionType.CALM);
        int pride = profile.getEmotion(EmotionType.PRIDE);

        int positive = joy + excitement + calm + pride;
        int negative = sadness + fear + frustration;
        int valence = clamp(positive - negative, EmotionType.MIN_VALENCE, EmotionType.MAX_VALENCE);
        int arousal = clamp(
            (joy + excitement * 2 + fear + frustration) / 5,
            EmotionType.MIN_AROUSAL,
            EmotionType.MAX_AROUSAL);

        profile.setValence(valence);
        profile.setArousal(arousal);
        return beforeValence != valence || beforeArousal != arousal;
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
