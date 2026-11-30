package com.miyabi.companions.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.miyabi.companions.data.CompanionProfile;
import com.miyabi.companions.lifecycle.CompanionClaim;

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
