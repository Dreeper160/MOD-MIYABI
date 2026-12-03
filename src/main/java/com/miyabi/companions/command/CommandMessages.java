package com.miyabi.companions.command;

/**
 * Messages d'acquittement des commandes de diagnostic.
 *
 * <p>
 * Ils sont isolés ici pour être testés sans charger Minecraft : aucun type du jeu n'y apparaît. Le
 * message doit rester exact, car c'est le seul contrat visible de la commande.
 * </p>
 */
public final class CommandMessages {

    private CommandMessages() {}

    /**
     * Acquittement de {@code debug event}.
     *
     * <p>
     * Un événement n'est appliqué qu'à la passe d'un profil dont l'entité revendiquée est chargée :
     * promettre une passe imminente sans entité chargée serait faux.
     * </p>
     *
     * @param type          type d'événement, déjà validé
     * @param intensity     intensité appliquée
     * @param intervalTicks intervalle d'une passe, en ticks
     * @param entityLoaded  vrai si une entité revendiquée est chargée pour ce profil
     */
    public static String eventPublished(String type, int intensity, int intervalTicks, boolean entityLoaded) {
        if (entityLoaded) {
            return "événement " + type
                + " ("
                + intensity
                + ") publié ; appliqué à la prochaine passe (≤ "
                + intervalTicks
                + " ticks).";
        }
        return "événement " + type
            + " ("
            + intensity
            + ") publié ; en attente du chargement d'une entité revendiquée (aucune passe avant).";
    }

    /**
     * Acquittement de {@code debug simulate}.
     *
     * <p>
     * L'avance directe n'applique ni passe complète, ni restauration passive, ni proximité : le
     * message le dit pour éviter de la confondre avec une simulation réelle.
     * </p>
     *
     * @param ticks   durée simulée, en ticks
     * @param changed vrai si le profil a changé
     */
    public static String simulated(int ticks, boolean changed) {
        return ticks + " tick(s) simulés (avance directe, sans passe ni restauration passive) ; "
            + (changed ? "profil modifié." : "aucun changement.");
    }
}
