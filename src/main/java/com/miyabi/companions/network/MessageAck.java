package com.miyabi.companions.network;

import java.util.UUID;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * Acquittement d'un ordre, du serveur vers le client (discriminant {@value #DISCRIMINATOR}).
 *
 * <p>
 * Charge utile fixe de 18 octets : UUID du profil (16), identifiant de l'ordre (1), code de
 * résultat (1). Aucun texte libre : les libellés sont des clés de langue côté client, ce qui évite
 * d'envoyer des chaînes arbitraires et permet la traduction.
 * </p>
 *
 * <p>
 * Ce paquet est la garantie du critère « un ordre refusé renvoie toujours une raison » : le serveur
 * en envoie un pour <b>chaque</b> ordre reçu, accepté ou non.
 * </p>
 */
public class MessageAck implements IMessage {

    /** Discriminant du canal {@code MIYABICOMP}. */
    public static final byte DISCRIMINATOR = 0x14;

    /** Taille fixe de la charge utile. */
    private static final int BYTES = 18;

    private UUID profileUuid;
    private byte commandId;
    private AckCode code;
    private boolean damaged;

    /** Constructeur vide exigé par {@code SimpleImpl}. */
    public MessageAck() {
        // Rempli par fromBytes.
    }

    public MessageAck(UUID profileUuid, byte commandId, AckCode code) {
        this.profileUuid = profileUuid;
        this.commandId = commandId;
        this.code = code;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.damaged = false;
        if (buf.readableBytes() < BYTES) {
            this.damaged = true;
            return;
        }
        this.profileUuid = new UUID(buf.readLong(), buf.readLong());
        this.commandId = buf.readByte();
        this.code = AckCode.fromId(buf.readUnsignedByte());
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeLong(this.profileUuid == null ? 0L : this.profileUuid.getMostSignificantBits());
        buf.writeLong(this.profileUuid == null ? 0L : this.profileUuid.getLeastSignificantBits());
        buf.writeByte(this.commandId);
        buf.writeByte(this.code == null ? AckCode.INVALID.getId() : this.code.getId());
    }

    public UUID getProfileUuid() {
        return this.profileUuid;
    }

    public byte getCommandId() {
        return this.commandId;
    }

    public AckCode getCode() {
        return this.code == null ? AckCode.INVALID : this.code;
    }

    public boolean isDamaged() {
        return this.damaged;
    }

    /** Taille sérialisée de la charge utile, en octets, pour le compteur réseau. */
    public int payloadBytes() {
        return BYTES;
    }

    /**
     * Réception côté client.
     *
     * <p>
     * Le handler ne fait qu'enregistrer le résultat via {@link CompanionNetwork#ackSink()} : aucune
     * classe de rendu n'est référencée ici, donc un serveur dédié peut charger cette classe sans
     * jamais charger quoi que ce soit de client.
     * </p>
     */
    public static class Handler implements IMessageHandler<MessageAck, IMessage> {

        @Override
        public IMessage onMessage(MessageAck message, MessageContext ctx) {
            if (message == null || message.isDamaged()) {
                return null;
            }
            CompanionNetwork.ackSink()
                .onAck(message.getProfileUuid(), message.getCommandId(), message.getCode());
            return null;
        }
    }
}
