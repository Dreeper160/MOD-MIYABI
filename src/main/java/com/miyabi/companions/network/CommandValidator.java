package com.miyabi.companions.network;

/**
 * Décide du code de retour d'un ordre, dans un ordre de priorité fixe.
 *
 * <p>
 * La classe est <b>pure</b> : elle ne voit ni joueur, ni entité, ni monde. C'est
 * l'adaptateur Minecraft ({@link MessageCompanionCommand.Handler}) qui remplit les vérifications.
 * Cette séparation permet de tester chaque refus sans lancer un serveur.
 * </p>
 *
 * <p>
 * L'ordre des contrôles est celui du moins cher au plus cher, et il a une conséquence visible :
 * un joueur non propriétaire reçoit {@link AckCode#NOT_OWNER} même s'il est aussi trop loin, parce
 * que la propriété est vérifiée avant la distance. C'est volontaire : le code renvoyé décrit la
 * première raison qui empêche l'ordre, pas la liste complète.
 * </p>
 */
public final class CommandValidator {

    private CommandValidator() {
        // Classe utilitaire : pas d'instance.
    }

    /**
     * Renvoie le premier refus rencontré, ou {@link AckCode#OK}.
     *
     * @param checks vérifications déjà calculées ; {@code null} est traité comme paquet invalide
     */
    public static AckCode validate(CommandChecks checks) {
        if (checks == null || !checks.isCommandValid()) {
            return AckCode.INVALID;
        }
        if (!checks.isRateAllowed()) {
            return AckCode.LIMIT_REACHED;
        }
        if (!checks.isEntityFound()) {
            return AckCode.NOT_FOUND;
        }
        if (!checks.isOwnerMatches()) {
            return AckCode.NOT_OWNER;
        }
        if (!checks.isSameDimension()) {
            return AckCode.OUT_OF_RANGE;
        }
        if (!checks.isWithinRange()) {
            return AckCode.OUT_OF_RANGE;
        }
        if (!checks.isChunkLoaded()) {
            return AckCode.UNLOADED;
        }
        if (!checks.isCooldownReady()) {
            return AckCode.COOLDOWN;
        }
        return AckCode.OK;
    }
}
