package com.miyabi.companions.command;

/**
 * Choix du plus proche dans une limite de distance, sans dépendance à Minecraft.
 *
 * <p>
 * La règle vivait dans une boucle mêlée à {@code loadedEntityList} et à {@code EntityCompanion} :
 * impossible à tester hors du jeu. Elle est isolée ici, sur des distances au carré, pour être
 * vérifiée sur des cas limites — égalité, borne exacte, distance non finie.
 * </p>
 *
 * <p>
 * Les distances sont au carré (comme {@code getDistanceSqToEntity}) : comparer des carrés revient à
 * comparer les distances, sans racine carrée, et le seuil est comparé dans la même unité.
 * </p>
 */
final class NearestCompanion {

    private NearestCompanion() {}

    /**
     * Rang du plus proche dont la distance au carré est dans la limite.
     *
     * <p>
     * Retourne {@code -1} si aucun candidat ne convient. La borne est inclusive, comme la
     * validation d'ordre du serveur ({@code distanceSq <= max^2}). En cas d'égalité, le premier
     * rang l'emporte : le résultat ne doit pas dépendre d'un ordre de parcours arbitraire. Une
     * distance {@code NaN} ou négative est ignorée — {@code NaN} est faux dans toute comparaison,
     * donc sans ce filtre il pourrait être élu « plus proche ».
     * </p>
     */
    static int indexOfNearest(double[] distancesSq, double maxDistanceSq) {
        int best = -1;
        double bestDistanceSq = Double.MAX_VALUE;
        for (int i = 0; i < distancesSq.length; i++) {
            double distanceSq = distancesSq[i];
            if (Double.isNaN(distanceSq) || distanceSq < 0.0D
                || distanceSq > maxDistanceSq
                || distanceSq >= bestDistanceSq) {
                continue;
            }
            best = i;
            bestDistanceSq = distanceSq;
        }
        return best;
    }
}
