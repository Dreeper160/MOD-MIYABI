package com.miyabi.companions.client.state;

import java.util.UUID;

import com.miyabi.companions.network.OwnerIdentitySink;

/**
 * UUID du joueur tel que le serveur le voit, pour la session courante.
 *
 * <p>
 * En mode hors-ligne, le serveur dérive l'UUID du pseudo ({@code OfflinePlayer:<nom>}) alors que le
 * client garde celui de sa session : les deux diffèrent, et aucun paquet de 1.7.10 ne transporte
 * l'UUID d'un joueur. Le serveur l'annonce donc une fois à la connexion
 * ({@code MessageOwnerIdentity}), et cette classe le retient.
 * </p>
 *
 * <p>
 * Classe cliente uniquement : elle est référencée par {@code ClientProxy}, {@code GuiCompanionOrders}
 * et {@code ClientNetworkHandler}, jamais par le code commun. Elle ne contient aucun type de rendu
 * et ne décide rien : elle recopie ce que le serveur a dit. Tant qu'aucune identité n'est arrivée
 * (solo, ou avant le paquet), {@link #effectiveOwnerUuid(UUID)} rend l'UUID local.
 * </p>
 */
public final class ClientIdentity implements OwnerIdentitySink {

    /** Instance unique, installée par {@code ClientProxy}. */
    public static final ClientIdentity INSTANCE = new ClientIdentity();

    /**
     * Écrit par le thread de jeu à la réception du paquet, lu par la GUI sur le même thread ;
     * {@code volatile} couvre le cas d'une écriture depuis un autre thread du client.
     */
    private volatile UUID ownerUuid;

    private ClientIdentity() {
        // Singleton.
    }

    @Override
    public void onOwnerIdentity(UUID ownerUuid) {
        if (ownerUuid == null) {
            return;
        }
        this.ownerUuid = ownerUuid;
    }

    /** UUID annoncé par le serveur, ou {@code null} tant qu'aucun paquet n'est arrivé. */
    public UUID getOwnerUuid() {
        return this.ownerUuid;
    }

    /**
     * UUID à utiliser pour reconnaître ses propres compagnons.
     *
     * <p>
     * Celui du serveur prime dès qu'il est connu : c'est le seul que portent les profils. Le repli
     * ne sert qu'avant l'arrivée du paquet et en solo, où client et serveur intégré partagent le
     * même profil.
     * </p>
     */
    public UUID effectiveOwnerUuid(UUID fallback) {
        UUID server = this.ownerUuid;
        return server != null ? server : fallback;
    }

    /** Déconnexion : aucune identité d'une session ne survit à la suivante. */
    public void reset() {
        this.ownerUuid = null;
    }
}
