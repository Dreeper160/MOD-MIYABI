package com.miyabi.companions.network;

import java.util.UUID;

import net.minecraft.entity.player.EntityPlayerMP;

import com.miyabi.companions.MiyabiCompanions;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

/**
 * Canal réseau du mod et point d'envoi unique.
 *
 * <p>
 * Un seul canal, nommé {@value #CHANNEL_NAME}, tel que spécifié dans {@code NETWORK_DESIGN.md} §2.
 * Trois paquets : {@link MessageCompanionCommand} (client vers serveur), {@link MessageAck} et
 * {@link MessageOwnerIdentity} (serveur vers client).
 * </p>
 *
 * <p>
 * Les discriminateurs sont <b>stables</b> et font partie du protocole : ne jamais les réutiliser
 * pour un autre message. Le canal est créé au {@code preInit} des deux côtés, avant toute connexion.
 * </p>
 *
 * <p>
 * <b>Tous</b> les paquets sont enregistrés des deux côtés, quelle que soit la présence physique d'un
 * client : {@code registerMessage} alimente un codec unique qui sert aussi bien à décoder les
 * paquets entrants qu'à <b>encoder</b> les sortants. Un paquet serveur vers client omis côté serveur
 * part donc avec le discriminant {@code 0} au lieu du sien, et le client le rejette (addendum A16).
 * Seul le <i>handler</i> est côté client ; la classe du message, elle, reste commune.
 * </p>
 */
public final class CompanionNetwork {

    /** Nom du canal ; court et stable. */
    public static final String CHANNEL_NAME = "MIYABICOMP";

    private static final CommandRateLimiter RATE_LIMITER = new CommandRateLimiter();
    private static final CommandCooldowns COOLDOWNS = new CommandCooldowns();

    /**
     * Table des paquets du canal : source <b>unique</b> de l'enregistrement.
     *
     * <p>
     * Un test unitaire la parcourt via {@link #registerAll(Registrar)} (unicité des discriminants,
     * complétude, côté de traitement) : c'est la garde contre le défaut d'origine, où
     * {@code MessageAck} n'était déclaré que sous {@code if (isClient())}. Aucune entrée ne doit
     * être ajoutée sans son test.
     * </p>
     */
    private static final Packet[] PACKETS = {
        new Packet(
            MessageCompanionCommand.class,
            MessageCompanionCommand.DISCRIMINATOR,
            Side.SERVER,
            new MessageCompanionCommand.Handler()),
        new Packet(MessageAck.class, MessageAck.DISCRIMINATOR, Side.CLIENT, new MessageAck.Handler()),
        new Packet(
            MessageOwnerIdentity.class,
            MessageOwnerIdentity.DISCRIMINATOR,
            Side.CLIENT,
            new MessageOwnerIdentity.Handler()) };

    private static SimpleNetworkWrapper channel;

    /**
     * Destination par défaut des acquittements : journalisation seulement.
     *
     * <p>
     * Le client la remplace au démarrage par {@code ClientCommandFeedback}. Sur un serveur dédié,
     * cette implémentation reste en place et ne charge aucune classe cliente.
     * </p>
     */
    private static volatile AckSink ackSink = new AckSink() {

        @Override
        public void onAck(java.util.UUID profileUuid, byte commandId, AckCode code) {
            MiyabiCompanions.LOG.debug("[NET] Ack " + code.name() + " (ordre " + commandId + ") pour " + profileUuid);
        }
    };

    /**
     * Destination par défaut de l'identité serveur : journalisation seulement.
     *
     * <p>
     * Le client la remplace au démarrage par {@code ClientIdentity}. Sur un serveur dédié, cette
     * implémentation reste en place : le serveur n'envoie ce paquet que vers un client.
     * </p>
     */
    private static volatile OwnerIdentitySink identitySink = new OwnerIdentitySink() {

        @Override
        public void onOwnerIdentity(UUID ownerUuid) {
            MiyabiCompanions.LOG.debug("[NET] Identite du proprietaire recue sans destination : " + ownerUuid);
        }
    };

    private CompanionNetwork() {
        // Classe utilitaire.
    }

    /**
     * Crée le canal et enregistre les paquets. Appelé une seule fois par côté, au {@code preInit}.
     *
     * <p>
     * L'enregistrement est <b>inconditionnel</b> : chaque paquet est déclaré des deux côtés, y
     * compris ceux dont le handler ne s'exécute que sur le client. La raison est dans le codec :
     * {@code SimpleIndexedCodec.encode} cherche le discriminant de la classe dans la table de
     * {@code registerMessage}. Sans entrée sur un serveur dédié, il écrit {@code 0}.
     * </p>
     */
    public static void register() {
        if (channel != null) {
            return;
        }
        channel = NetworkRegistry.INSTANCE.newSimpleChannel(CHANNEL_NAME);
        final SimpleNetworkWrapper wrapper = channel;
        registerAll(
            (handler, messageType, discriminator,
                side) -> registerOne(wrapper, handler, messageType, discriminator, side));
    }

    /**
     * Enregistre toutes les entrées de {@link #PACKETS}, dans l'ordre de la table.
     *
     * <p>
     * Séparé de {@link #register()} pour être exerçable sans FML : un test fournit un
     * {@link Registrar} qui recueille les enregistrements. Toute condition de côté glissée ici —
     * exactement la forme du défaut d'A16 — ferait donc échouer ce test.
     * </p>
     */
    static void registerAll(Registrar registrar) {
        for (Packet packet : PACKETS) {
            registrar.register(packet.handler, packet.messageType, packet.discriminator, packet.side);
        }
    }

    /**
     * Enregistre un paquet dans le canal FML.
     *
     * <p>
     * La signature de {@code SimpleNetworkWrapper} est générique par paquet, alors que la table est
     * homogène : le transtypage est donc inévitable. Il reste sûr tant que chaque entrée associe
     * son propre handler à son message ; le test d'enregistrement vérifie le type, le discriminant
     * et le côté, pas l'appariement générique handler/message.
     * </p>
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static void registerOne(SimpleNetworkWrapper wrapper,
        IMessageHandler<? extends IMessage, ? extends IMessage> handler, Class<? extends IMessage> messageType,
        int discriminator, Side side) {
        wrapper.registerMessage((IMessageHandler) handler, (Class) messageType, discriminator, side);
    }

    /** Destination d'un enregistrement, isolée de FML pour être testable. */
    interface Registrar {

        void register(IMessageHandler<? extends IMessage, ? extends IMessage> handler,
            Class<? extends IMessage> messageType, int discriminator, Side side);
    }

    /**
     * Description d'un paquet du canal.
     *
     * <p>
     * Champs immuables, visibilité de paquet : cet objet décrit un enregistrement, il ne le décide
     * pas.
     * </p>
     */
    static final class Packet {

        final Class<? extends IMessage> messageType;
        final int discriminator;
        final Side side;
        final IMessageHandler<? extends IMessage, ? extends IMessage> handler;

        Packet(Class<? extends IMessage> messageType, int discriminator, Side side,
            IMessageHandler<? extends IMessage, ? extends IMessage> handler) {
            this.messageType = messageType;
            this.discriminator = discriminator;
            this.side = side;
            this.handler = handler;
        }
    }

    /** Remplace la destination des acquittements (appelé par le proxy client). */
    public static void setAckSink(AckSink sink) {
        if (sink != null) {
            ackSink = sink;
        }
    }

    /** Destination courante des acquittements. */
    public static AckSink ackSink() {
        return ackSink;
    }

    /** Remplace la destination de l'identité serveur (appelé par le proxy client). */
    public static void setIdentitySink(OwnerIdentitySink sink) {
        if (sink != null) {
            identitySink = sink;
        }
    }

    /** Destination courante de l'identité serveur. */
    public static OwnerIdentitySink identitySink() {
        return identitySink;
    }

    /** Quota d'ordres par joueur (serveur). */
    public static CommandRateLimiter rateLimiter() {
        return RATE_LIMITER;
    }

    /** Intervalle minimal par compagnon (serveur). */
    public static CommandCooldowns cooldowns() {
        return COOLDOWNS;
    }

    /**
     * Envoie un ordre au serveur. À n'appeler que depuis le client.
     *
     * @throws IllegalStateException si le canal n'a pas été enregistré (appel trop tôt)
     */
    public static void sendCommand(MessageCompanionCommand message) {
        requireChannel();
        channel.sendToServer(message);
        NetworkStats.INSTANCE.recordSend(message.payloadBytes());
    }

    /** Envoie un acquittement à un joueur. Appelé depuis le thread serveur uniquement. */
    public static void sendAck(EntityPlayerMP player, MessageAck message) {
        requireChannel();
        // Une déconnexion entre la planification et l'envoi laisse playerNetServerHandler à null.
        if (player != null && player.playerNetServerHandler != null) {
            channel.sendTo(message, player);
            NetworkStats.INSTANCE.recordSend(message.payloadBytes());
        }
    }

    /**
     * Annonce au client l'UUID du joueur tel que le serveur le voit.
     *
     * <p>
     * À appeler sur le thread serveur, une fois la connexion établie (à la connexion du joueur) :
     * à ce moment, le canal FML est ouvert et le client peut retenir l'identité pour la session.
     * </p>
     */
    public static void sendOwnerIdentity(EntityPlayerMP player) {
        requireChannel();
        if (player != null && player.playerNetServerHandler != null) {
            UUID ownerUuid = player.getUniqueID();
            MessageOwnerIdentity message = new MessageOwnerIdentity(ownerUuid);
            channel.sendTo(message, player);
            NetworkStats.INSTANCE.recordSend(message.payloadBytes());
            // INFO : une ligne par connexion, pour que la preuve ne dépende pas du niveau de log.
            MiyabiCompanions.LOG.info("[NET] Identite envoyee a " + player.getCommandSenderName() + " : " + ownerUuid);
        }
    }

    /** Vrai si le canal est prêt (diagnostic et tests). */
    public static boolean isRegistered() {
        return channel != null;
    }

    private static void requireChannel() {
        if (channel == null) {
            throw new IllegalStateException("CompanionNetwork.register() n'a pas encore ete appele");
        }
    }
}
