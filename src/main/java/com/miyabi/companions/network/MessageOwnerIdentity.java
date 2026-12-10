package com.miyabi.companions.network;

import java.util.UUID;

import com.miyabi.companions.MiyabiCompanions;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * Identité serveur du joueur, du serveur vers le client (discriminant {@value #DISCRIMINATOR}).
 *
 * <p>
 * Charge utile fixe de 16 octets : l'UUID du joueur tel que le serveur le voit. Le client s'en sert
 * pour filtrer les compagnons qu'il affiche : en mode hors-ligne, cet UUID diffère de celui de la
 * session cliente, et aucun paquet de 1.7.10 ne le transporte par ailleurs (voir
 * {@link OwnerIdentitySink}).
 * </p>
 *
 * <p>
 * Aucune donnée n'est décidée ici : le serveur dit une fois pour toutes quelle identité il applique
 * aux profils ; le client se contente de la retenir pour sa session. Le décodage est défensif : un
 * tampon trop court ou un UUID nul ne lève pas d'exception, il est ignoré.
 * </p>
 */
public class MessageOwnerIdentity implements IMessage {

    /**
     * Discriminant du canal {@code MIYABICOMP}.
     *
     * <p>
     * {@code 0x18} : libre dans le catalogue de {@code NETWORK_DESIGN.md} §3, qui réserve
     * {@code 0x01-0x05} au client vers serveur et {@code 0x10-0x17} au serveur vers client.
     * </p>
     */
    public static final byte DISCRIMINATOR = 0x18;

    /** Taille fixe de la charge utile : un UUID en deux long. */
    private static final int BYTES = 16;

    private UUID ownerUuid;
    private boolean damaged;

    /** Constructeur vide exigé par {@code SimpleImpl}. */
    public MessageOwnerIdentity() {
        // Rempli par fromBytes.
    }

    public MessageOwnerIdentity(UUID ownerUuid) {
        this.ownerUuid = ownerUuid;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.damaged = false;
        if (buf.readableBytes() < BYTES) {
            this.damaged = true;
            return;
        }
        UUID decoded = new UUID(buf.readLong(), buf.readLong());
        if (isNil(decoded)) {
            // Un UUID nul ne désigne aucun joueur : le message est inutilisable, pas dangereux.
            this.damaged = true;
            return;
        }
        this.ownerUuid = decoded;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeLong(this.ownerUuid == null ? 0L : this.ownerUuid.getMostSignificantBits());
        buf.writeLong(this.ownerUuid == null ? 0L : this.ownerUuid.getLeastSignificantBits());
    }

    /** UUID du joueur tel que le serveur le voit, ou {@code null} si le message est inutilisable. */
    public UUID getOwnerUuid() {
        return this.ownerUuid;
    }

    public boolean isDamaged() {
        return this.damaged;
    }

    /** Vrai si le message porte une identité exploitable. */
    public boolean isStructurallyValid() {
        return !this.damaged && !isNil(this.ownerUuid);
    }

    /** Taille sérialisée de la charge utile, en octets, pour le compteur réseau. */
    public int payloadBytes() {
        return BYTES;
    }

    private static boolean isNil(UUID uuid) {
        return uuid == null || (uuid.getMostSignificantBits() == 0L && uuid.getLeastSignificantBits() == 0L);
    }

    /**
     * Réception côté client.
     *
     * <p>
     * Comme pour {@link MessageAck}, le handler ne fait que transmettre l'UUID à
     * {@link CompanionNetwork#identitySink()} : aucune classe de rendu n'est référencée ici, donc un
     * serveur dédié peut charger cette classe sans charger quoi que ce soit de client.
     * </p>
     */
    public static class Handler implements IMessageHandler<MessageOwnerIdentity, IMessage> {

        @Override
        public IMessage onMessage(MessageOwnerIdentity message, MessageContext ctx) {
            if (message == null || !message.isStructurallyValid()) {
                return null;
            }
            // INFO : une ligne par session, et la vérification du test LAN ne dépend pas du niveau
            // de journalisation du client.
            MiyabiCompanions.LOG.info("[NET] Identite du proprietaire recue du serveur : " + message.getOwnerUuid());
            CompanionNetwork.identitySink()
                .onOwnerIdentity(message.getOwnerUuid());
            return null;
        }
    }
}
