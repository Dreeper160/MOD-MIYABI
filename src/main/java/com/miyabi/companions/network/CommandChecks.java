package com.miyabi.companions.network;

/**
 * Résultat des vérifications d'un ordre, sans aucune dépendance à Minecraft.
 *
 * <p>
 * Chaque champ vaut {@code true} par défaut : un test n'a donc qu'à mettre à {@code false} la
 * vérification qu'il veut faire échouer, sans connaître l'ordre des contrôles. C'est ce qui rend
 * {@link CommandValidator#validate(CommandChecks)} lisible et testable hors jeu.
 * </p>
 */
public final class CommandChecks {

    private boolean commandValid = true;
    private boolean rateAllowed = true;
    private boolean entityFound = true;
    private boolean ownerMatches = true;
    private boolean sameDimension = true;
    private boolean withinRange = true;
    private boolean chunkLoaded = true;
    private boolean cooldownReady = true;

    /** Paquet décodable : UUID non nul, type connu, coordonnées dans les bornes. */
    public CommandChecks commandValid(boolean value) {
        this.commandValid = value;
        return this;
    }

    /** Le token bucket du joueur autorise un ordre de plus. */
    public CommandChecks rateAllowed(boolean value) {
        this.rateAllowed = value;
        return this;
    }

    /** Une entité vivante et chargée porte l'UUID de profil demandé. */
    public CommandChecks entityFound(boolean value) {
        this.entityFound = value;
        return this;
    }

    /** Le demandeur est le propriétaire du profil. */
    public CommandChecks ownerMatches(boolean value) {
        this.ownerMatches = value;
        return this;
    }

    /** Le compagnon est dans la même dimension que le joueur. */
    public CommandChecks sameDimension(boolean value) {
        this.sameDimension = value;
        return this;
    }

    /** Le compagnon est à portée (distance maximale de commande). */
    public CommandChecks withinRange(boolean value) {
        this.withinRange = value;
        return this;
    }

    /** Pour un ordre avec coordonnées : le chunk cible est chargé. */
    public CommandChecks chunkLoaded(boolean value) {
        this.chunkLoaded = value;
        return this;
    }

    /** L'intervalle minimal depuis le dernier ordre sur ce compagnon est écoulé. */
    public CommandChecks cooldownReady(boolean value) {
        this.cooldownReady = value;
        return this;
    }

    public boolean isCommandValid() {
        return this.commandValid;
    }

    public boolean isRateAllowed() {
        return this.rateAllowed;
    }

    public boolean isEntityFound() {
        return this.entityFound;
    }

    public boolean isOwnerMatches() {
        return this.ownerMatches;
    }

    public boolean isSameDimension() {
        return this.sameDimension;
    }

    public boolean isWithinRange() {
        return this.withinRange;
    }

    public boolean isChunkLoaded() {
        return this.chunkLoaded;
    }

    public boolean isCooldownReady() {
        return this.cooldownReady;
    }
}
