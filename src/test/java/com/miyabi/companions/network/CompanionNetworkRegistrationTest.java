package com.miyabi.companions.network;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Test;

import cpw.mods.fml.relauncher.Side;

/**
 * Enregistrement des paquets : la boucle réellement utilisée par {@code CompanionNetwork.register()}
 * est rejouée avec un collecteur factice, sans FML.
 *
 * <p>
 * Ce test vise un défaut précis, constaté sur le serveur dédié le 2026-12-03 : {@code MessageAck}
 * n'était enregistré que sous {@code if (isClient())}. Or {@code SimpleNetworkWrapper} alimente un
 * codec unique qui encode <b>aussi</b> les paquets sortants ; privé de l'entrée, le serveur écrivait
 * le discriminant {@code 0} (valeur par défaut de Trove), et le client rejetait le paquet
 * (« Undefined message for discriminator 0 »).
 * </p>
 *
 * <p>
 * Il vérifie la <b>décision</b> d'enregistrement (quel paquet, quel discriminant, quel côté) ; il
 * n'exerce ni le codec netty de Forge, ni un serveur réel.
 * </p>
 */
public class CompanionNetworkRegistrationTest {

    /** Rejoue la boucle d'enregistrement et rend les entrées qu'elle a produites. */
    private static List<CompanionNetwork.Packet> capture() {
        final List<CompanionNetwork.Packet> captured = new ArrayList<>();
        CompanionNetwork.registerAll(
            (handler, messageType, discriminator, side) -> captured
                .add(new CompanionNetwork.Packet(messageType, discriminator, side, handler)));
        return captured;
    }

    @Test
    public void everyPacketIsRegisteredExactlyOnce() {
        List<CompanionNetwork.Packet> registered = capture();

        Set<Class<?>> types = new HashSet<>();
        for (CompanionNetwork.Packet packet : registered) {
            assertTrue("paquet enregistre deux fois : " + packet.messageType.getName(), types.add(packet.messageType));
        }
        assertTrue("Commande absente", types.contains(MessageCompanionCommand.class));
        assertTrue("Ack absent", types.contains(MessageAck.class));
        assertTrue("Identite absente", types.contains(MessageOwnerIdentity.class));
    }

    @Test
    public void discriminatorsAreUniqueAndStable() {
        Set<Integer> seen = new HashSet<>();
        for (CompanionNetwork.Packet packet : capture()) {
            assertTrue(
                "discriminant reutilise : " + packet.discriminator + " (" + packet.messageType.getName() + ")",
                seen.add(packet.discriminator));
        }
        // Valeurs du protocole : les figer ici rend tout changement visible en revue.
        assertEquals(0x01, MessageCompanionCommand.DISCRIMINATOR);
        assertEquals(0x14, MessageAck.DISCRIMINATOR);
        assertEquals(0x18, MessageOwnerIdentity.DISCRIMINATOR);
    }

    @Test
    public void everyPacketIsRegisteredOnItsProcessingSide() {
        // Le fond du correctif A16 : les deux paquets serveur -> client doivent figurer dans la
        // boucle, meme sur un serveur dedie, sinon le codec d'encodage ignore leur discriminant.
        assertRegistered(MessageCompanionCommand.class, MessageCompanionCommand.DISCRIMINATOR, Side.SERVER);
        assertRegistered(MessageAck.class, MessageAck.DISCRIMINATOR, Side.CLIENT);
        assertRegistered(MessageOwnerIdentity.class, MessageOwnerIdentity.DISCRIMINATOR, Side.CLIENT);
    }

    private static void assertRegistered(Class<?> type, int discriminator, Side side) {
        for (CompanionNetwork.Packet packet : capture()) {
            if (packet.messageType != type) {
                continue;
            }
            assertEquals("discriminant de " + type.getName(), discriminator, packet.discriminator);
            assertEquals("cote de traitement de " + type.getName(), side, packet.side);
            assertNotNull("handler de " + type.getName(), packet.handler);
            return;
        }
        throw new AssertionError("paquet non enregistre : " + type.getName());
    }
}
