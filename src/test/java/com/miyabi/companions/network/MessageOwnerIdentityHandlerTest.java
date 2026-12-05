package com.miyabi.companions.network;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.UUID;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

/**
 * Câblage du handler d'identité vers le sink client.
 *
 * <p>
 * C'est le maillon qu'aucun test de codec ne couvre : si {@code Handler.onMessage} cessait de
 * transmettre l'UUID, le paquet arriverait, serait journalisé, et la GUI resterait vide — exactement
 * le symptôme d'origine. Le sink est remplacé par un collecteur le temps du test, puis restauré.
 * </p>
 */
public class MessageOwnerIdentityHandlerTest {

    /** UUID synthétique : le test ne dépend d'aucun compte réel. */
    private static final UUID SERVER = new UUID(0x0A0B0C0D0E0F1011L, 0x1213141516171819L);

    private OwnerIdentitySink previousSink;
    private UUID received;
    private int calls;

    @Before
    public void installCollector() {
        this.previousSink = CompanionNetwork.identitySink();
        CompanionNetwork.setIdentitySink(ownerUuid -> {
            this.received = ownerUuid;
            this.calls++;
        });
    }

    @After
    public void restoreSink() {
        CompanionNetwork.setIdentitySink(this.previousSink);
    }

    @Test
    public void handlerForwardsTheServerIdentity() {
        new MessageOwnerIdentity.Handler().onMessage(new MessageOwnerIdentity(SERVER), null);

        assertEquals(1, this.calls);
        assertEquals(SERVER, this.received);
    }

    @Test
    public void damagedMessageIsNotForwarded() {
        MessageOwnerIdentity damaged = new MessageOwnerIdentity();
        ByteBuf buf = Unpooled.buffer();
        new MessageOwnerIdentity(SERVER).toBytes(buf);
        buf.writerIndex(4);
        damaged.fromBytes(buf);

        new MessageOwnerIdentity.Handler().onMessage(damaged, null);

        assertEquals(0, this.calls);
        assertNull(this.received);
    }
}
