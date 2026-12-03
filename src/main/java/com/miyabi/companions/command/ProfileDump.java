package com.miyabi.companions.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.miyabi.companions.data.CompanionProfile;
import com.miyabi.companions.data.EmotionType;
import com.miyabi.companions.data.NeedType;
import com.miyabi.companions.data.PersonalityTrait;
import com.miyabi.companions.lifecycle.CompanionClaim;
import com.miyabi.companions.sim.EmotionSystem;

/**
 * Mise en forme lisible d'un profil pour {@code /miyabi debug profile}.
 *
 * <p>
 * Cette classe ne touche ni au monde ni aux entités : elle transforme un {@link CompanionProfile}
 * et une éventuelle {@link CompanionClaim} en lignes de texte. Elle est donc testable sans serveur,
 * et la commande se contente de lire puis d'envoyer le résultat.
 * </p>
 */
public final class ProfileDump {

    private static final EmotionSystem EMOTIONS = new EmotionSystem();

    private ProfileDump() {
        // Classe utilitaire.
    }

    /**
     * Produit les lignes du dump, dans un ordre stable.
     *
     * @throws IllegalArgumentException si {@code profile} est nul
     */
    public static List<String> format(CompanionProfile profile, CompanionClaim claim) {
        if (profile == null) {
            throw new IllegalArgumentException("profile must not be null");
        }

        List<String> lines = new ArrayList<>();
        lines.add("Profil " + profile.getUuid());
        lines.add("  propriétaire : " + (profile.getOwnerUuid() == null ? "aucun" : profile.getOwnerUuid()));
        lines.add("  nom          : \"" + printable(profile.getName()) + "\"");
        lines.add("  variante     : " + profile.getVariant());
        lines.add("  schéma       : " + profile.getSchemaVersion());
        lines.add("  état         : " + profile.getDespawnReason());
        lines.add("  drapeaux     : " + formatFlags(profile.getFlags()));
        lines.add("  legacy       : " + (profile.hasFlag(CompanionProfile.FLAG_LEGACY_ADOPTED) ? "oui" : "non"));
        lines.add(
            "  foyer        : dim " + profile.getHomeDimension()
                + " ("
                + profile.getHomeX()
                + ", "
                + profile.getHomeY()
                + ", "
                + profile.getHomeZ()
                + ")");
        lines.add(
            "  dernière pos : dim " + profile.getLastKnownDimension()
                + " ("
                + profile.getLastKnownX()
                + ", "
                + profile.getLastKnownY()
                + ", "
                + profile.getLastKnownZ()
                + "), yaw "
                + String.format(Locale.ROOT, "%.2f", Float.valueOf(profile.getLastKnownYaw())));
        lines.add(
            "  chunk        : dim " + profile.getLastKnownDimension()
                + " chunk ("
                + (profile.getLastKnownX() >> 4)
                + ", "
                + (profile.getLastKnownZ() >> 4)
                + ")");
        lines.add("  besoins      : " + formatNeeds(profile));
        lines.add("  humeur       : " + formatMood(profile));
        lines.add("  personnalité : " + formatPersonality(profile));
        lines.add(
            "  simulation   : lastNeedsTick " + profile.getLastNeedsTick()
                + " | lastMoodTick "
                + profile.getLastMoodTick());
        lines.add(formatClaim(claim, profile.getUuid()));
        return lines;
    }

    /** Résumé d'une ligne, pour les listes de profils. */
    public static String formatSummary(CompanionProfile profile, CompanionClaim claim) {
        if (profile == null) {
            throw new IllegalArgumentException("profile must not be null");
        }
        return profile.getUuid() + " | "
            + (profile.getOwnerUuid() == null ? "aucun" : profile.getOwnerUuid())
            + " | \""
            + printable(profile.getName())
            + "\" | "
            + profile.getDespawnReason()
            + " | dim "
            + profile.getLastKnownDimension()
            + " ("
            + profile.getLastKnownX()
            + ", "
            + profile.getLastKnownY()
            + ", "
            + profile.getLastKnownZ()
            + ") | legacy "
            + (profile.hasFlag(CompanionProfile.FLAG_LEGACY_ADOPTED) ? "oui" : "non")
            + " | "
            + formatClaimInline(claim, profile.getUuid());
    }

    /** Ligne d'une entité vivante, pour le diagnostic de proximité. */
    public static String formatEntity(int entityId, UUID profileUuid, UUID ownerUuid, String name, int dimension,
        double x, double y, double z, boolean claimed) {
        int blockX = (int) Math.floor(x);
        int blockY = (int) Math.floor(y);
        int blockZ = (int) Math.floor(z);
        return "entité " + entityId
            + " | profil "
            + profileUuid
            + " | "
            + (claimed ? "revendiqué" : "non revendiqué")
            + " | propriétaire "
            + (ownerUuid == null ? "aucun" : ownerUuid)
            + " | \""
            + printable(name)
            + "\" | dim "
            + dimension
            + " ("
            + blockX
            + ", "
            + blockY
            + ", "
            + blockZ
            + ")";
    }

    private static String formatNeeds(CompanionProfile profile) {
        StringBuilder builder = new StringBuilder();
        for (NeedType type : NeedType.values()) {
            if (builder.length() > 0) {
                builder.append(" | ");
            }
            builder.append(needLabel(type))
                .append(' ')
                .append(profile.getNeed(type));
        }
        return builder.toString();
    }

    private static String formatMood(CompanionProfile profile) {
        StringBuilder builder = new StringBuilder();
        for (EmotionType emotion : EmotionType.values()) {
            if (builder.length() > 0) {
                builder.append(" | ");
            }
            builder.append(emotionLabel(emotion))
                .append(' ')
                .append(profile.getEmotion(emotion));
        }
        EmotionType dominant = EMOTIONS.dominant(profile);
        builder.append(" | dominant ")
            .append(dominantLabel(dominant))
            .append(" (")
            .append(profile.getEmotion(dominant))
            .append(')');
        return builder.toString();
    }

    private static String formatPersonality(CompanionProfile profile) {
        StringBuilder builder = new StringBuilder();
        for (PersonalityTrait trait : PersonalityTrait.values()) {
            if (builder.length() > 0) {
                builder.append(" | ");
            }
            builder.append(traitLabel(trait))
                .append(' ')
                .append(
                    profile.getPersonality()
                        .get(trait));
        }
        return builder.toString();
    }

    private static String needLabel(NeedType type) {
        switch (type) {
            case SATIETY:
                return "satiété";
            case ENERGY:
                return "énergie";
            case COMFORT:
                return "confort";
            case ATTENTION:
                return "attention";
            case SAFETY:
                return "sécurité";
            default:
                return type.name();
        }
    }

    private static String emotionLabel(EmotionType emotion) {
        switch (emotion) {
            case JOY:
                return "joie";
            case SADNESS:
                return "tristesse";
            case CURIOSITY:
                return "curiosité";
            case FEAR:
                return "peur";
            case FRUSTRATION:
                return "frustration";
            case EXCITEMENT:
                return "excitation";
            case CALM:
                return "calme";
            case PRIDE:
                return "fierté";
            default:
                return emotion.name();
        }
    }

    private static String dominantLabel(EmotionType emotion) {
        return emotionLabel(emotion).toUpperCase(Locale.ROOT);
    }

    private static String traitLabel(PersonalityTrait trait) {
        switch (trait) {
            case CURIOSITY:
                return "curiosité";
            case DISCIPLINE:
                return "discipline";
            case COURAGE:
                return "courage";
            case INTELLIGENCE:
                return "intelligence";
            case SOCIABILITY:
                return "sociabilité";
            case AFFECTION:
                return "affection";
            case PATIENCE:
                return "patience";
            case MOTIVATION:
                return "motivation";
            case INDEPENDENCE:
                return "indépendance";
            default:
                return trait.name();
        }
    }

    private static String formatClaim(CompanionClaim claim, UUID profileUuid) {
        if (claim == null || !profileUuid.equals(claim.getProfileUuid())) {
            return "  revendication: aucune";
        }
        return "  revendication: entité " + claim.getEntityId() + ", dim " + claim.getDimension();
    }

    private static String formatClaimInline(CompanionClaim claim, UUID profileUuid) {
        if (claim == null || !profileUuid.equals(claim.getProfileUuid())) {
            return "claim aucune";
        }
        return "claim entité " + claim.getEntityId() + " dim " + claim.getDimension();
    }

    /** Remplace les caractères de contrôle qui casseraient une ligne de chat. */
    private static String printable(String value) {
        if (value == null) {
            return "";
        }
        return value.replace('\n', ' ')
            .replace('\r', ' ')
            .replace('\t', ' ');
    }

    /** Affiche les drapeaux en hexadécimal et, si possible, avec leurs noms connus. */
    static String formatFlags(int flags) {
        StringBuilder names = new StringBuilder();
        appendFlagName(names, flags, CompanionProfile.FLAG_LEGACY_ADOPTED, "LEGACY_ADOPTED");
        appendFlagName(names, flags, CompanionProfile.FLAG_RETURN_HOME_PENDING, "RETURN_HOME_PENDING");

        String hex = String.format(Locale.ROOT, "0x%08X", Integer.valueOf(flags));
        if (names.length() == 0) {
            return hex;
        }
        return hex + " (" + names + ")";
    }

    private static void appendFlagName(StringBuilder names, int flags, int flag, String name) {
        if ((flags & flag) == 0) {
            return;
        }
        if (names.length() > 0) {
            names.append(", ");
        }
        names.append(name);
    }
}
