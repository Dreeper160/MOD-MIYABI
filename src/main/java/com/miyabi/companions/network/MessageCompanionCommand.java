package com.miyabi.companions.network;

import java.util.UUID;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;

import com.miyabi.companions.MiyabiCompanions;
import com.miyabi.companions.entity.EntityCompanion;
import com.miyabi.companions.lifecycle.CompanionLifecycleHandler;
import com.miyabi.companions.sim.intent.ArbitrationResult;
import com.miyabi.companions.sim.intent.IntentArbiter;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * Ordre envoyé par le client vers le serveur (discriminant {@value #DISCRIMINATOR}).
 *
 * <p>
 * Charge utile : l'UUID du profil visé (16 octets), le type d'ordre (1 octet), un octet de drapeaux
 * et, si le drapeau {@link #FLAG_HAS_POSITION} est posé, trois entiers de coordonnées (12 octets).
 * Total : 18 octets sans position, 30 avec.
 * </p>
 *
 * <p>
 * Le décodage est <b>défensif</b> : un tampon trop court ne lève pas d'exception, il marque le
 * message {@code damaged}. Le handler répond alors {@link AckCode#INVALID} au lieu de couper la
 * connexion. Un client ne peut donc pas faire tomber un serveur en envoyant trois octets.
 * </p>
 *
 * <p>
 * Rien n'est décidé ici : le paquet transporte une <b>intention</b>. La validation et l'effet sont
 * côté serveur ({@link Handler}), jamais côté client.
 * </p>
 */
public class MessageCompanionCommand implements IMessage {

    /** Discriminant du canal {@code MIYABICOMP}. */
    public static final byte DISCRIMINATOR = 0x01;

    /** Drapeau : les trois entiers de coordonnées sont présents. */
    public static final int FLAG_HAS_POSITION = 1;

    /** UUID + type + drapeaux. */
    private static final int HEADER_BYTES = 18;

    /** Trois entiers de coordonnées. */
    private static final int POSITION_BYTES = 12;

    /** Borne horizontale de vanilla ; au-delà, la coordonnée est refusée. */
    private static final int MAX_HORIZONTAL_COORD = 30000000;

    /** Borne verticale de la génération 1.7.10. */
    private static final int MIN_Y = 0;
    private static final int MAX_Y = 255;

    /** Distance maximale, en blocs, entre le joueur et le compagnon pour un ordre. */
    public static final double MAX_COMMAND_DISTANCE = 48.0D;

    private UUID profileUuid;
    private CompanionCommandType type;
    private byte flags;
    private int x;
    private int y;
    private int z;
    private boolean damaged;

    /** Constructeur vide exigé par {@code SimpleImpl} pour la désérialisation. */
    public MessageCompanionCommand() {
        // Rempli par fromBytes.
    }

    /** Ordre sans coordonnées (suivre, rester, venir, rentrer, se reposer, flâner). */
    public MessageCompanionCommand(UUID profileUuid, CompanionCommandType type) {
        this.profileUuid = profileUuid;
        this.type = type;
        this.flags = 0;
    }

    /** Ordre avec une cible explicite (extension future : « va à cet endroit »). */
    public static MessageCompanionCommand withTarget(UUID profileUuid, CompanionCommandType type, int x, int y, int z) {
        MessageCompanionCommand message = new MessageCompanionCommand(profileUuid, type);
        message.flags = (byte) FLAG_HAS_POSITION;
        message.x = x;
        message.y = y;
        message.z = z;
        return message;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.damaged = false;
        if (buf.readableBytes() < HEADER_BYTES) {
            this.damaged = true;
            return;
        }
        this.profileUuid = new UUID(buf.readLong(), buf.readLong());
        this.type = CompanionCommandType.fromId(buf.readUnsignedByte());
        this.flags = buf.readByte();

        if (hasPosition()) {
            if (buf.readableBytes() < POSITION_BYTES) {
                // Drapeau posé mais coordonnées absentes : message incohérent, jamais une exception.
                this.damaged = true;
                this.flags = 0;
                return;
            }
            this.x = buf.readInt();
            this.y = buf.readInt();
            this.z = buf.readInt();
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeLong(this.profileUuid == null ? 0L : this.profileUuid.getMostSignificantBits());
        buf.writeLong(this.profileUuid == null ? 0L : this.profileUuid.getLeastSignificantBits());
        buf.writeByte(this.type == null ? -1 : this.type.getId());
        buf.writeByte(this.flags);
        if (hasPosition()) {
            buf.writeInt(this.x);
            buf.writeInt(this.y);
            buf.writeInt(this.z);
        }
    }

    /** Vrai si les coordonnées sont présentes. */
    public boolean hasPosition() {
        return (this.flags & FLAG_HAS_POSITION) != 0;
    }

    /**
     * Vérifications structurelles, sans monde ni joueur.
     *
     * <p>
     * Un ordre doit désigner un profil non nul, un type connu, et — s'il porte des coordonnées —
     * une position dans les bornes du monde. Tout le reste se vérifie côté serveur, sur des objets
     * réels.
     * </p>
     */
    public boolean isStructurallyValid() {
        if (this.damaged || this.profileUuid == null || this.type == null) {
            return false;
        }
        if (this.profileUuid.getMostSignificantBits() == 0L && this.profileUuid.getLeastSignificantBits() == 0L) {
            return false;
        }
        if (hasPosition()) {
            if (Math.abs(this.x) > MAX_HORIZONTAL_COORD || Math.abs(this.z) > MAX_HORIZONTAL_COORD) {
                return false;
            }
            if (this.y < MIN_Y || this.y > MAX_Y) {
                return false;
            }
        }
        return true;
    }

    public UUID getProfileUuid() {
        return this.profileUuid;
    }

    public CompanionCommandType getType() {
        return this.type;
    }

    /** Identifiant renvoyé dans l'{@code Ack} ; {@code -1} si le type est inconnu. */
    public byte getCommandId() {
        return this.type == null ? (byte) -1 : this.type.getId();
    }

    public byte getFlags() {
        return this.flags;
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public int getZ() {
        return this.z;
    }

    public boolean isDamaged() {
        return this.damaged;
    }

    /**
     * Traitement serveur de l'ordre.
     *
     * <p>
     * En 1.7.10, {@code SimpleImpl} appelle le handler sur le <b>thread réseau</b>, et l'API du
     * serveur n'offre aucune file de tâches planifiées. Lire {@code loadedEntityList} depuis ce
     * thread exposerait à une {@code ConcurrentModificationException} : l'ordre est donc déposé dans
     * {@link ServerCommandQueue}, vidée au tick serveur. Coût : un tick de latence au plus.
     * </p>
     *
     * <p>
     * Il ne modifie encore <b>rien</b> : P4a-01 livre le transport et la validation ; l'intention et
     * l'exécution arrivent en P4a-02/P4a-03. Un ordre accepté est donc acquitté {@link AckCode#OK}
     * sans effet de gameplay, ce qui est explicite dans le plan.
     * </p>
     */
    public static class Handler implements IMessageHandler<MessageCompanionCommand, IMessage> {

        @Override
        public IMessage onMessage(MessageCompanionCommand message, MessageContext ctx) {
            EntityPlayerMP player = ctx == null || ctx.getServerHandler() == null ? null
                : ctx.getServerHandler().playerEntity;
            MinecraftServer server = MinecraftServer.getServer();
            if (player == null || server == null) {
                return null;
            }

            // TEMPORAIRE (retrait prévu en P4a-10, après la campagne de tests) : prouve V4-03.
            MiyabiCompanions.LOG.info(
                "[NET-THREAD] CompanionCommand de " + player.getCommandSenderName()
                    + " recu sur le thread \""
                    + Thread.currentThread()
                        .getName()
                    + "\"");

            // Thread réseau -> file vidée au tick serveur : le monde n'est lu que sur le thread de jeu.
            if (!ServerCommandQueue.enqueue(() -> handle(message, player, server))) {
                MiyabiCompanions.LOG.warn("[NET] File d'ordres saturee : ordre abandonne.");
            }
            return null;
        }

        /**
         * Traitement sur le thread de jeu : validation puis acquittement.
         *
         * <p>
         * Aucun effet de gameplay : P4a-01 livre le transport et la validation, l'intention et
         * l'exécution arrivent en P4a-02/P4a-03.
         * </p>
         */
        private static void handle(MessageCompanionCommand message, EntityPlayerMP player, MinecraftServer server) {
            // Le joueur a pu se déconnecter entre la réception et ce tick.
            if (player.playerNetServerHandler == null || player.worldObj == null || player.isDead) {
                return;
            }

            long nowMillis = System.currentTimeMillis();
            long worldTick = player.worldObj.getTotalWorldTime();

            CommandChecks checks = new CommandChecks();
            checks.commandValid(message.isStructurallyValid());
            if (checks.isCommandValid()) {
                checks.rateAllowed(
                    CompanionNetwork.rateLimiter()
                        .tryAcquire(player.getUniqueID(), nowMillis));
            }

            if (checks.isCommandValid() && checks.isRateAllowed()) {
                applyServerChecks(checks, message, player, server, worldTick);
            }

            AckCode code = CommandValidator.validate(checks);
            if (code == AckCode.OK) {
                code = installOrder(message, worldTick);
            }
            if (code == AckCode.OK) {
                CompanionNetwork.cooldowns()
                    .mark(message.getProfileUuid(), worldTick);
            } else {
                MiyabiCompanions.LOG
                    .debug("[NET] Ordre refuse (" + code.name() + ") pour " + player.getCommandSenderName());
            }

            CompanionNetwork.sendAck(player, new MessageAck(message.getProfileUuid(), message.getCommandId(), code));
        }

        /**
         * Traduit un ordre validé en intention.
         *
         * <p>
         * L'arbitre peut encore le refuser : un réflexe en cours rend le compagnon indisponible
         * ({@link AckCode#BUSY}). Un refus ici n'a modifié aucun état, et le gardien reçoit la raison.
         * </p>
         */
        private static AckCode installOrder(MessageCompanionCommand message, long worldTick) {
            ArbitrationResult result = IntentArbiter.INSTANCE.submitOrder(
                message.getProfileUuid(),
                message.getType()
                    .toIntent(),
                worldTick);
            if (result != ArbitrationResult.ACCEPTED) {
                return result == ArbitrationResult.REFUSED_BUSY ? AckCode.BUSY : AckCode.INVALID;
            }
            // Trace de décision (P4a-02) : une ligne par ordre accepté, sans coût mesurable.
            MiyabiCompanions.LOG.info(
                "[INTENT] " + message.getType()
                    .toIntent()
                    .name() + " installe a " + worldTick + " (profil " + message.getProfileUuid() + ")");
            return AckCode.OK;
        }

        /**
         * Vérifications qui ont besoin du monde : existence, propriété, dimension, distance, chunk,
         * intervalle. L'ordre des affectations n'a pas d'importance : c'est
         * {@link CommandValidator} qui décide quel refus prime.
         */
        private static void applyServerChecks(CommandChecks checks, MessageCompanionCommand message,
            EntityPlayerMP player, MinecraftServer server, long worldTick) {
            EntityCompanion companion = CompanionLifecycleHandler.INSTANCE
                .findLoadedEntity(server, message.getProfileUuid());

            boolean alive = companion != null && !companion.isDead && companion.isEntityAlive();
            checks.entityFound(alive);
            if (!alive) {
                return;
            }

            UUID ownerUuid = companion.getOwnerUuid();
            checks.ownerMatches(ownerUuid != null && ownerUuid.equals(player.getUniqueID()));
            checks.sameDimension(companion.dimension == player.dimension);
            checks.withinRange(companion.getDistanceSqToEntity(player) <= MAX_COMMAND_DISTANCE * MAX_COMMAND_DISTANCE);
            checks.chunkLoaded(
                !message.hasPosition() || player.worldObj.blockExists(message.getX(), message.getY(), message.getZ()));
            checks.cooldownReady(
                CompanionNetwork.cooldowns()
                    .isReady(message.getProfileUuid(), worldTick));
        }
    }
}
