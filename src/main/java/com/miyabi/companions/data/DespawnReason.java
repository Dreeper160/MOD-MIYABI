package com.miyabi.companions.data;

/**
 * Raison pour laquelle un profil n'a plus d'entité vivante.
 *
 * <p>
 * Seul {@link #UNLOAD} autorise la réconciliation à recréer une entité lorsque le chunk est
 * rechargé. Les autres valeurs représentent un état volontaire ou définitif.
 * </p>
 */
public enum DespawnReason {

    /** Le profil est actif ou n'a pas encore été retiré. */
    NONE((byte) 0),

    /** L'entité a été retirée parce que son chunk s'est déchargé. */
    UNLOAD((byte) 1),

    /** Le propriétaire est hors ligne et la politique a rangé le compagnon. */
    OWNER_OFFLINE((byte) 2),

    /** L'entité est morte. */
    DEATH((byte) 3),

    /** Le compagnon a été retiré par une commande administrative. */
    ADMIN((byte) 4);

    private final byte id;

    DespawnReason(byte id) {
        this.id = id;
    }

    /** Identifiant stable utilisé dans le NBT. */
    public byte getId() {
        return this.id;
    }

    /**
     * Retourne la raison correspondant à l'identifiant, ou {@code null} si elle est inconnue.
     *
     * <p>
     * La lecture stricte des données du monde utilise cette variante pour refuser un fichier
     * qu'elle ne comprend pas, au lieu de le normaliser silencieusement en {@link #NONE}.
     * </p>
     */
    public static DespawnReason fromIdOrNull(byte id) {
        for (DespawnReason reason : values()) {
            if (reason.id == id) {
                return reason;
            }
        }
        return null;
    }

    /**
     * Retourne la raison correspondant à l'identifiant.
     *
     * <p>
     * Une valeur inconnue est ramenée à {@link #NONE} pour la lecture tolérante d'un profil
     * isolé. Le chargement d'un fichier de monde utilise {@link #fromIdOrNull(byte)}.
     * </p>
     */
    public static DespawnReason fromId(byte id) {
        DespawnReason reason = fromIdOrNull(id);
        return reason == null ? NONE : reason;
    }
}
