package com.miyabi.companions.client.state;

import java.util.UUID;

import com.miyabi.companions.MiyabiCompanions;
import com.miyabi.companions.network.AckCode;
import com.miyabi.companions.network.AckSink;

/**
 * Dernier acquittement reçu, conservé pour l'interface (P4a-04).
 *
 * <p>
 * La classe ne contient <b>aucun</b> type de rendu : elle stocke des valeurs. Le client l'installe
 * comme destination des acquittements au démarrage ; le serveur dédié ne la charge jamais.
 * </p>
 *
 * <p>
 * Elle ne décide rien : elle recopie ce que le serveur a répondu. C'est la règle du client passif
 * (architecture serveur autoritative) — un affichage ne doit jamais inventer un état.
 * </p>
 */
public final class ClientCommandFeedback implements AckSink {

    /** Instance unique, installée par {@code ClientProxy}. */
    public static final ClientCommandFeedback INSTANCE = new ClientCommandFeedback();

    private UUID lastProfileUuid;
    private byte lastCommandId = -1;
    private AckCode lastCode = AckCode.OK;
    private long lastUpdateMillis;
    private int receivedCount;

    private ClientCommandFeedback() {
        // Singleton.
    }

    @Override
    public void onAck(UUID profileUuid, byte commandId, AckCode code) {
        this.lastProfileUuid = profileUuid;
        this.lastCommandId = commandId;
        this.lastCode = code == null ? AckCode.INVALID : code;
        this.lastUpdateMillis = System.currentTimeMillis();
        this.receivedCount++;
        MiyabiCompanions.LOG.debug(
            "[NET] Ack recu : " + this.lastCode
                .name() + " pour " + profileUuid + " (total " + this.receivedCount + ")");
    }

    public UUID getLastProfileUuid() {
        return this.lastProfileUuid;
    }

    public byte getLastCommandId() {
        return this.lastCommandId;
    }

    public AckCode getLastCode() {
        return this.lastCode;
    }

    public long getLastUpdateMillis() {
        return this.lastUpdateMillis;
    }

    public int getReceivedCount() {
        return this.receivedCount;
    }

    /** Remise à zéro à la déconnexion : aucune information d'une session ne survit. */
    public void reset() {
        this.lastProfileUuid = null;
        this.lastCommandId = -1;
        this.lastCode = AckCode.OK;
        this.lastUpdateMillis = 0L;
        this.receivedCount = 0;
    }
}
