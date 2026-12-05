package com.miyabi.companions.network;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.UUID;

import org.junit.Test;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

/**
 * Codecs des deux paquets : aller-retour, troncature, valeurs inconnues.
 *
 * <p>
 * Les tests de troncature sont les plus importants : un paquet court venu d'un client ne doit
 * jamais lever d'exception non gérée (critère V4-09), sinon la connexion tombe.
 * </p>
 */
public class CompanionNetworkCodecTest {

    private static final UUID PROFILE = new UUID(0x0123456789ABCDEFL, 0x0FEDCBA987654321L);

    private static ByteBuf encode(MessageCompanionCommand message) {
        ByteBuf buf = Unpooled.buffer();
        message.toBytes(buf);
        return buf;
    }

    @Test
    public void commandRoundTripWithoutPosition() {
        MessageCompanionCommand decoded = new MessageCompanionCommand();
        decoded.fromBytes(encode(new MessageCompanionCommand(PROFILE, CompanionCommandType.STAY)));

        assertFalse(decoded.isDamaged());
        assertTrue(decoded.isStructurallyValid());
        assertEquals(PROFILE, decoded.getProfileUuid());
        assertEquals(CompanionCommandType.STAY, decoded.getType());
        assertFalse(decoded.hasPosition());
        assertEquals(CompanionCommandType.STAY.getId(), decoded.getCommandId());
    }

    @Test
    public void commandRoundTripWithPosition() {
        ByteBuf buf = encode(MessageCompanionCommand.withTarget(PROFILE, CompanionCommandType.GO_HOME, 120, 64, -340));
        MessageCompanionCommand decoded = new MessageCompanionCommand();
        decoded.fromBytes(buf);

        assertFalse(decoded.isDamaged());
        assertTrue(decoded.hasPosition());
        assertEquals(120, decoded.getX());
        assertEquals(64, decoded.getY());
        assertEquals(-340, decoded.getZ());
        assertEquals(30, buf.writerIndex());
    }

    @Test
    public void truncatedHeaderIsDamagedWithoutException() {
        ByteBuf buf = encode(new MessageCompanionCommand(PROFILE, CompanionCommandType.COME));
        buf.writerIndex(5);

        MessageCompanionCommand decoded = new MessageCompanionCommand();
        decoded.fromBytes(buf);

        assertTrue(decoded.isDamaged());
        assertFalse(decoded.isStructurallyValid());
        assertNull(decoded.getProfileUuid());
    }

    @Test
    public void truncatedPositionIsDamagedWithoutException() {
        ByteBuf buf = encode(MessageCompanionCommand.withTarget(PROFILE, CompanionCommandType.WANDER, 1, 2, 3));
        buf.writerIndex(22); // en-tête complet + 4 octets de coordonnées

        MessageCompanionCommand decoded = new MessageCompanionCommand();
        decoded.fromBytes(buf);

        assertTrue(decoded.isDamaged());
        assertFalse(decoded.hasPosition());
        assertFalse(decoded.isStructurallyValid());
    }

    @Test
    public void unknownCommandIdIsInvalidButDecodable() {
        ByteBuf buf = Unpooled.buffer();
        buf.writeLong(PROFILE.getMostSignificantBits());
        buf.writeLong(PROFILE.getLeastSignificantBits());
        buf.writeByte(99);
        buf.writeByte(0);

        MessageCompanionCommand decoded = new MessageCompanionCommand();
        decoded.fromBytes(buf);

        assertFalse(decoded.isDamaged());
        assertNull(decoded.getType());
        assertFalse(decoded.isStructurallyValid());
        assertEquals((byte) -1, decoded.getCommandId());
    }

    @Test
    public void nilUuidIsRejected() {
        assertFalse(new MessageCompanionCommand(new UUID(0L, 0L), CompanionCommandType.FOLLOW).isStructurallyValid());
    }

    @Test
    public void outOfBoundsCoordinatesAreRejected() {
        assertFalse(
            MessageCompanionCommand.withTarget(PROFILE, CompanionCommandType.GO_HOME, 0, 500, 0)
                .isStructurallyValid());
        assertFalse(
            MessageCompanionCommand.withTarget(PROFILE, CompanionCommandType.GO_HOME, 31000000, 64, 0)
                .isStructurallyValid());
    }

    @Test
    public void ackRoundTrip() {
        ByteBuf buf = Unpooled.buffer();
        MessageAck ack = new MessageAck(PROFILE, CompanionCommandType.REST.getId(), AckCode.OUT_OF_RANGE);
        ack.toBytes(buf);

        MessageAck decoded = new MessageAck();
        decoded.fromBytes(buf);

        assertFalse(decoded.isDamaged());
        assertEquals(PROFILE, decoded.getProfileUuid());
        assertEquals(CompanionCommandType.REST.getId(), decoded.getCommandId());
        assertEquals(AckCode.OUT_OF_RANGE, decoded.getCode());
    }

    @Test
    public void truncatedAckIsDamagedWithoutException() {
        ByteBuf buf = Unpooled.buffer();
        new MessageAck(PROFILE, (byte) 0, AckCode.OK).toBytes(buf);
        buf.writerIndex(3);

        MessageAck decoded = new MessageAck();
        decoded.fromBytes(buf);

        assertTrue(decoded.isDamaged());
    }

    @Test
    public void ownerIdentityRoundTrip() {
        ByteBuf buf = Unpooled.buffer();
        new MessageOwnerIdentity(PROFILE).toBytes(buf);

        assertEquals(16, buf.writerIndex());

        MessageOwnerIdentity decoded = new MessageOwnerIdentity();
        decoded.fromBytes(buf);

        assertFalse(decoded.isDamaged());
        assertTrue(decoded.isStructurallyValid());
        assertEquals(PROFILE, decoded.getOwnerUuid());
    }

    @Test
    public void truncatedOwnerIdentityIsDamagedWithoutException() {
        ByteBuf buf = Unpooled.buffer();
        new MessageOwnerIdentity(PROFILE).toBytes(buf);
        buf.writerIndex(7);

        MessageOwnerIdentity decoded = new MessageOwnerIdentity();
        decoded.fromBytes(buf);

        assertTrue(decoded.isDamaged());
        assertFalse(decoded.isStructurallyValid());
        assertNull(decoded.getOwnerUuid());
    }

    @Test
    public void nilOwnerIdentityIsRejected() {
        ByteBuf buf = Unpooled.buffer();
        new MessageOwnerIdentity(new UUID(0L, 0L)).toBytes(buf);

        MessageOwnerIdentity decoded = new MessageOwnerIdentity();
        decoded.fromBytes(buf);

        assertTrue(decoded.isDamaged());
        assertFalse(decoded.isStructurallyValid());
        assertNull(decoded.getOwnerUuid());
    }

    @Test
    public void unknownAckCodeBecomesInvalid() {
        ByteBuf buf = Unpooled.buffer();
        buf.writeLong(PROFILE.getMostSignificantBits());
        buf.writeLong(PROFILE.getLeastSignificantBits());
        buf.writeByte(0);
        buf.writeByte(200);

        MessageAck decoded = new MessageAck();
        decoded.fromBytes(buf);

        assertEquals(AckCode.INVALID, decoded.getCode());
    }
}
