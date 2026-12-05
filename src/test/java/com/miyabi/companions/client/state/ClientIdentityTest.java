package com.miyabi.companions.client.state;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.UUID;

import org.junit.Before;
import org.junit.Test;

/**
 * Logique de l'identité cliente : repli local, priorité au serveur, remise à zéro.
 *
 * <p>
 * Ce test couvre la décision la plus visible du correctif A16 : sur un serveur en mode hors-ligne,
 * l'UUID de la session cliente ({@link #SESSION}) n'est pas celui des profils ({@link #SERVER}).
 * La GUI doit filtrer sur le second dès qu'il est connu, et sur le premier avant.
 * </p>
 */
public class ClientIdentityTest {

    /** UUID de session côté client, tel que {@code mc.thePlayer.getUniqueID()} le rend. */
    private static final UUID SESSION = new UUID(0x1111222233334444L, 0x5555666677778888L);

    /** UUID serveur, distinct de celui de la session : valeurs synthétiques, aucun compte réel. */
    private static final UUID SERVER = new UUID(0x0A0B0C0D0E0F1011L, 0x1213141516171819L);

    @Before
    public void resetIdentity() {
        // L'instance est un singleton partagé : chaque test part d'un état vierge.
        ClientIdentity.INSTANCE.reset();
    }

    @Test
    public void fallbackIsUsedBeforeAnyIdentity() {
        assertNull(ClientIdentity.INSTANCE.getOwnerUuid());
        assertEquals(SESSION, ClientIdentity.INSTANCE.effectiveOwnerUuid(SESSION));
    }

    @Test
    public void serverIdentityWinsOverSessionUuid() {
        ClientIdentity.INSTANCE.onOwnerIdentity(SERVER);

        assertEquals(SERVER, ClientIdentity.INSTANCE.getOwnerUuid());
        assertEquals(SERVER, ClientIdentity.INSTANCE.effectiveOwnerUuid(SESSION));
    }

    @Test
    public void nullIdentityIsIgnored() {
        ClientIdentity.INSTANCE.onOwnerIdentity(SERVER);
        ClientIdentity.INSTANCE.onOwnerIdentity(null);

        assertEquals(SERVER, ClientIdentity.INSTANCE.getOwnerUuid());
    }

    @Test
    public void resetRestoresTheLocalFallback() {
        ClientIdentity.INSTANCE.onOwnerIdentity(SERVER);
        ClientIdentity.INSTANCE.reset();

        assertNull(ClientIdentity.INSTANCE.getOwnerUuid());
        assertEquals(SESSION, ClientIdentity.INSTANCE.effectiveOwnerUuid(SESSION));
    }
}
