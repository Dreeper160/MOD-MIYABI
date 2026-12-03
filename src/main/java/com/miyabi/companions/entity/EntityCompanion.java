package com.miyabi.companions.entity;

import java.util.UUID;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import com.miyabi.companions.MiyabiCompanions;
import com.miyabi.companions.entity.ai.BehaviorExecutor;
import com.miyabi.companions.item.ItemMiyabiDebugger;
import com.miyabi.companions.lifecycle.SimulationHandler;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;

/**
 * Entité physique du compagnon.
 *
 * <p>
 * Cette classe est une projection : l'identité durable appartient au profil (Phase 2), et l'entité
 * ne porte ici que ce qui est nécessaire à son affichage et à son existence dans le monde. Elle reste
 * dans le code commun : aucun import client.
 * </p>
 *
 * <p>
 * Répartition des données :
 * </p>
 * <ul>
 * <li><b>NBT</b> : identité durable (UUID de profil et de propriétaire), variante, nom.</li>
 * <li><b>DataWatcher</b> : valeurs synchronisées avec les clients (indices 12 et 13) ; les indices 6 à 11
 * sont enregistrés par la superclasse et ne doivent pas être réutilisés.</li>
 * <li><b>Données de spawn</b> : uniquement les deux UUID, en taille fixe.</li>
 * </ul>
 */
public class EntityCompanion extends EntityCreature implements IEntityAdditionalSpawnData, IAnimatable {

    /** Indice DataWatcher de la variante (octet). */
    private static final int DW_VARIANT = 12;

    /** Indice DataWatcher de la pose (octet). */
    private static final int DW_POSE = 13;

    /** Taille du flux de spawn : deux UUID de 16 octets. */
    private static final int SPAWN_DATA_MIN_BYTES = 32;

    /** Nombre maximal de caractères acceptés pour le nom affiché. */
    private static final int MAX_NAME_LENGTH = 64;

    /** Nombre de rejets avant de rejournaliser (les rejets intermédiaires restent comptés). */
    private static final int REJECT_LOG_INTERVAL = 100;

    /** Nom de l'animation jouée à l'arrêt, tel qu'écrit dans le fichier d'animations du modèle. */
    private static final String ANIM_IDLE = "idle";

    /** Nom de l'animation jouée en déplacement. */
    private static final String ANIM_WALK = "walk";

    /** Durée du fondu entre deux animations, en ticks (4 ticks = 0,2 s). */
    private static final float ANIM_TRANSITION_TICKS = 4.0F;

    /** Nom du contrôleur d'animation ; unique par entité et utilisé par le diagnostic. */
    private static final String CONTROLLER_MOVEMENT = "movement";

    /**
     * Vitesse de déplacement de base, dans l'unité de l'attribut {@code movementSpeed}.
     *
     * <p>
     * Cette valeur doit être fixée <b>explicitement</b>. {@code EntityCreature} n'en fixe aucune et
     * le défaut de {@code SharedMonsterAttributes.movementSpeed} est 0,7 ; chaque mob vanilla écrase
     * donc cette valeur dans son propre {@code applyEntityAttributes}. La vitesse réelle varie comme
     * le <b>carré</b> de cet attribut (la tâche demande 1,0, et le déplacement multiplie la vitesse
     * d'IA par la direction, elle-même égale à cette vitesse) : 0,7 donne ~21 blocs/s, près de quatre
     * fois un sprint. Constaté en jeu le 2026-12-03 sur l'ordre « suivre », où le compagnon semblait
     * se téléporter.
     * </p>
     *
     * <p>
     * 0,35 le place à ~5,4 blocs/s : au-dessus de la marche du joueur (~4,4) pour qu'il puisse
     * rejoindre son gardien, en dessous du sprint (~5,7) pour qu'il ne le double pas. Un loup vanilla
     * (0,3, ~4,0 blocs/s) est plus lent que la marche : il ne tient ce rôle que grâce à sa
     * téléportation de secours, que ce mod s'interdit.
     * </p>
     */
    private static final double MOVE_SPEED = 0.35D;

    /** Vitesse verticale ajoutée par tick en eau, avant la physique de déplacement. */
    private static final double WATER_BUOYANCY = 0.04D;

    /** Plafond de la vitesse verticale de flottabilité, pour éviter une remontée trop rapide. */
    private static final double WATER_MAX_UPWARD_MOTION = 0.08D;

    /**
     * Nombre total de flux de spawn rejetés depuis le démarrage du client.
     *
     * <p>
     * Ce compteur est un diagnostic <b>côté client</b> : {@link #readSpawnData(ByteBuf)} n'est appelé
     * que sur le client, jamais sur un serveur dédié. Il est remis à zéro à chaque redémarrage du client
     * et n'est pas synchronisé (accès depuis le thread de jeu uniquement).
     * </p>
     *
     * <p>
     * Consultation : {@link #getRejectedSpawnDataCount()} depuis n'importe quelle classe du mod,
     * ou le journal (premier rejet puis un message tous les {@value #REJECT_LOG_INTERVAL} rejets).
     * Une future commande de diagnostic cliente pourra l'afficher sans modification.
     * </p>
     */
    private static int rejectedSpawnDataCount;

    /** Dernière cause de rejet, pour le diagnostic ; {@code null} tant qu'aucun rejet n'a eu lieu. */
    private static String lastSpawnDataRejection;

    /** Identifiant durable du profil, sauvegardé en NBT. */
    private UUID profileUuid;

    /**
     * Vrai si l'UUID de profil vient du NBT chargé, et non du constructeur. Seules ces entités
     * peuvent être migrées automatiquement : un UUID aléatoire créé à la volée ne serait pas stable
     * entre deux chargements.
     */
    private boolean storedProfileUuid;

    /** Variante visuelle du compagnon (palette, accessoire). */
    private byte variant;

    /** Nom d'affichage du compagnon. */
    private String name;

    /** Identifiant du propriétaire ; {@code null} si le compagnon n'en a pas. */
    private UUID ownerUuid;

    /** Filtre les doubles appels d'interaction d'un même joueur dans le même tick. */
    private final InteractionGate interactionGate = new InteractionGate();

    /** Exécuteur d'intentions, créé à la demande et utilisé côté serveur seulement. */
    private BehaviorExecutor behavior;

    /**
     * Usine d'animations GeckoLib : détient les contrôleurs et l'horloge d'animation de cette entité.
     *
     * <p>
     * Champ <b>commun</b>, comme l'interface {@link IAnimatable} : aucun modèle ni renderer n'est importé
     * ici. Un serveur dédié construit donc l'entité sans charger une seule classe cliente ; seuls le type
     * {@link EntityCompanion} et son identifiant suffisent au réseau.
     * </p>
     */
    private final AnimationFactory animationFactory = new AnimationFactory(this);

    public EntityCompanion(World world) {
        super(world);

        // Taille de collision alignée sur le modèle : 20 unités de modèle × 0,75 = 0,9375 bloc.
        // Entity fixe par défaut 0,6 × 1,8 (taille d'un joueur) : la boîte était presque deux fois
        // trop haute. setSize() recalcule aussi la boundingBox courante ; et comme
        // EntityLivingBase.getEyeHeight() renvoie height × 0,85, le point de vue descend à ~0,797.
        this.setSize(0.5F, 0.9375F);

        // UUID aléatoire par défaut : jamais nul, jamais partagé entre deux instances.
        // La Phase 2 le remplacera par l'UUID du profil ; readEntityFromNBT ne l'écrase
        // que si le NBT contient une valeur valide.
        this.profileUuid = UUID.randomUUID();
        this.variant = 0;
        this.name = "";
        this.ownerUuid = null;

        // Initialisation des données synchronisées dans le corps du constructeur :
        // les initialiseurs de champs s'exécutent après le constructeur de la superclasse,
        // donc après entityInit().
        this.setVariant((byte) 0);
        this.setName("");
    }

    /**
     * Applique la vitesse du code à la construction (voir {@link #MOVE_SPEED}).
     *
     * <p>
     * Appelée par le constructeur de {@code EntityLivingBase}, donc <b>avant</b> l'initialisation des
     * champs de cette classe : {@link #MOVE_SPEED} est une constante de compilation, utilisable à ce
     * moment-là, mais aucun champ d'instance ne doit être lu ici.
     * </p>
     */
    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        applyMoveSpeed();
    }

    /**
     * Écrit la vitesse du code dans l'attribut. Point d'écriture unique, partagé par la construction
     * et par la lecture du NBT : deux écritures séparées finiraient par diverger.
     */
    private void applyMoveSpeed() {
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(MOVE_SPEED);
    }

    @Override
    protected void entityInit() {
        // Indispensable : enregistre les indices 6 à 11 de la superclasse
        // (santé, potions, nom personnalisé, affichage du label).
        // Une redéfinition Java remplace la méthode parente : sans super, ces indices
        // resteraient absents du DataWatcher et setHealth() lèverait une NullPointerException.
        super.entityInit();

        this.getDataWatcher()
            .addObject(DW_VARIANT, Byte.valueOf((byte) 0));
        this.getDataWatcher()
            .addObject(DW_POSE, Byte.valueOf((byte) 0));
    }

    // ------------------------------------------------------------------
    // IA
    // ------------------------------------------------------------------

    /**
     * Active la nouvelle IA ({@code EntityAITasks}) au lieu de l'ancienne IA de {@link EntityCreature}.
     *
     * <p>
     * Aucune tâche n'est enregistrée : la liste {@code tasks} reste vide, donc le compagnon ne prend
     * aucune initiative. Mais {@code EntityCreature.updateEntityActionState()} contient une IA
     * historique (errance, suivi de chemin, saut dans l'eau) qui s'exécute quand cette méthode renvoie
     * {@code false}. Renvoyer {@code true} fait appel à {@code EntityLiving.updateAITasks()}, qui ne
     * fait alors que les contrôles communs (despawn, navigation vide).
     * </p>
     *
     * <p>
     * La physique vanilla (gravité, collisions, poussée par les entités) reste active : elle ne dépend
     * pas de l'IA.
     * </p>
     */
    @Override
    protected boolean isAIEnabled() {
        return true;
    }

    /**
     * Empêche le despawn naturel.
     *
     * <p>
     * {@code updateAITasks()} appelle {@code despawnEntity()} à chaque tick ; sans cette redéfinition,
     * un compagnon laissé à plus de 128 blocs du joueur pourrait disparaître.
     * </p>
     */
    @Override
    protected boolean canDespawn() {
        return false;
    }

    /**
     * Clic droit sur le compagnon : publie un événement {@code INTERACTED} côté serveur.
     *
     * <p>
     * La valeur de retour reste {@code false} pour ne pas consommer l'utilisation de l'objet tenu
     * en main : le comportement vanilla du clic droit est conservé.
     * </p>
     *
     * <p>
     * Deux protections s'appliquent :
     * </p>
     * <ul>
     * <li>un clic avec l'outil de diagnostic ne publie aucun événement : l'outil est en lecture
     * seule ;</li>
     * <li>Backhand peut appeler cette méthode deux fois dans le même tick (main puis main
     * secondaire) ; {@link InteractionGate} ne laisse passer que le premier appel.</li>
     * </ul>
     */
    @Override
    public boolean interact(EntityPlayer player) {
        if (player == null || this.worldObj.isRemote) {
            return false;
        }
        if (isHoldingDebugger(player)) {
            return false;
        }
        if (this.interactionGate.allow(player.getUniqueID(), this.worldObj.getTotalWorldTime())) {
            SimulationHandler.INSTANCE.publishInteracted(this);
        }
        return false;
    }

    /** Vrai si le joueur tient l'outil de diagnostic en main. */
    private static boolean isHoldingDebugger(EntityPlayer player) {
        ItemStack held = player.getCurrentEquippedItem();
        return held != null && held.getItem() instanceof ItemMiyabiDebugger;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        // P3-10-07 : un compagnon est une projection, pas un être vivant autonome. Même avec la
        // flottabilité, une poche d'eau fermée ou un knockback sous la surface ne doit pas le tuer
        // par noyade. On annule uniquement la source vanilla "drown" ; les autres dégâts passent.
        if (source == DamageSource.drown) {
            return false;
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    public void onLivingUpdate() {
        // P3-10-07 : flottabilité serveur. La physique de l'eau (moveEntityWithHeading) consomme
        // motionY avant de le réduire ; la vitesse doit donc être ajoutée AVANT super, sinon elle
        // n'influence que le tick suivant. Le plafond évite de transformer un coup en tremplin.
        if (!this.worldObj.isRemote && this.isInWater() && this.motionY < WATER_MAX_UPWARD_MOTION) {
            this.motionY = Math.min(this.motionY + WATER_BUOYANCY, WATER_MAX_UPWARD_MOTION);
        }
        super.onLivingUpdate();

        // Phase 4a : l'exécuteur lit l'intention courante et installe au plus une tâche. Appelé
        // après super pour ne pas interférer avec la physique de ce tick ; le chemin posé
        // s'applique au tick suivant, invisible en jeu.
        if (!this.worldObj.isRemote) {
            this.getBehavior()
                .tick();
        }
    }

    // ------------------------------------------------------------------
    // Persistance NBT
    // ------------------------------------------------------------------

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);

        if (this.profileUuid == null) {
            // Garde défensive : ne devrait jamais arriver, aucun chemin ne met profileUuid à null.
            this.profileUuid = UUID.randomUUID();
        }
        tag.setLong("MiyabiProfileUuidMost", this.profileUuid.getMostSignificantBits());
        tag.setLong("MiyabiProfileUuidLeast", this.profileUuid.getLeastSignificantBits());

        tag.setByte("MiyabiVariant", this.getVariant());
        tag.setString("MiyabiName", this.name);

        if (this.ownerUuid != null) {
            tag.setLong("MiyabiOwnerUuidMost", this.ownerUuid.getMostSignificantBits());
            tag.setLong("MiyabiOwnerUuidLeast", this.ownerUuid.getLeastSignificantBits());
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);

        UUID loadedProfile = readUuid(tag, "MiyabiProfileUuidMost", "MiyabiProfileUuidLeast");
        if (loadedProfile != null) {
            this.profileUuid = loadedProfile;
            this.storedProfileUuid = true;
        } else {
            this.storedProfileUuid = false;
            // On conserve l'UUID aléatoire du constructeur : unique et non nul, contrairement
            // à un UUID (0,0) qui serait partagé par toutes les entités dont le NBT est incomplet.
            // DEBUG et non WARN : c'est le cas nominal d'un premier spawn (/summon, œuf), où le NBT
            // ne contient pas encore de profil. Un WARN ici noierait les vraies anomalies.
            MiyabiCompanions.LOG.debug(
                "Miyabi Companions : profil absent en NBT (premier spawn) ; UUID aléatoire conservé pour l'entité "
                    + this.getEntityId());
        }

        this.setVariant(tag.getByte("MiyabiVariant"));

        // Le nom du mod fait foi ; à défaut, on récupère celui posé par un nametag vanilla
        // (CustomName), que la superclasse vient de relire.
        String storedName = tag.getString("MiyabiName");
        if (storedName.length() == 0) {
            storedName = this.getCustomNameTag();
        }
        this.setName(storedName);

        this.ownerUuid = readUuid(tag, "MiyabiOwnerUuidMost", "MiyabiOwnerUuidLeast");

        // Les attributs sont sauvegardés en NBT : EntityLivingBase.readEntityFromNBT restaure
        // movementSpeed depuis la sauvegarde, donc un compagnon enregistré avant ce correctif
        // reviendrait à 0,7. La vitesse est une propriété du code, on la réimpose en dernier.
        applyMoveSpeed();
    }

    /**
     * Lit un UUID stocké en deux longs.
     *
     * @return l'UUID, ou {@code null} si les clés sont absentes, mal typées ou si la valeur est nulle
     */
    private static UUID readUuid(NBTTagCompound tag, String keyMost, String keyLeast) {
        // 4 = type NBTTagLong : une clé présente mais d'un autre type renverrait 0L silencieusement.
        if (!tag.hasKey(keyMost, 4) || !tag.hasKey(keyLeast, 4)) {
            return null;
        }
        return toUuidOrNull(tag.getLong(keyMost), tag.getLong(keyLeast));
    }

    /** Construit un UUID, ou renvoie {@code null} pour la valeur nulle (0,0). */
    private static UUID toUuidOrNull(long most, long least) {
        return (most == 0L && least == 0L) ? null : new UUID(most, least);
    }

    // ------------------------------------------------------------------
    // Données de spawn (serveur -> client)
    // ------------------------------------------------------------------

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        // Format fixe de 32 octets : deux UUID. La variante, la pose et le nom voyagent
        // dans la liste du DataWatcher, écrite avant ces données par FML.
        UUID profile = this.profileUuid != null ? this.profileUuid : UUID.randomUUID();
        this.profileUuid = profile;

        buffer.writeLong(profile.getMostSignificantBits());
        buffer.writeLong(profile.getLeastSignificantBits());

        if (this.ownerUuid != null) {
            buffer.writeLong(this.ownerUuid.getMostSignificantBits());
            buffer.writeLong(this.ownerUuid.getLeastSignificantBits());
        } else {
            buffer.writeLong(0L);
            buffer.writeLong(0L);
        }
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        // Contrôle de taille AVANT toute lecture, y compris le premier long :
        // un readLong() sur un buffer trop court lèverait IndexOutOfBoundsException,
        // que FML relancerait vers Netty (échec du canal).
        if (buffer.readableBytes() < SPAWN_DATA_MIN_BYTES) {
            rejectSpawnData(
                "flux trop court : " + buffer.readableBytes() + " octet(s) au lieu de " + SPAWN_DATA_MIN_BYTES);
            this.setDead();
            return;
        }

        // À partir d'ici, toutes les lectures sont de taille fixe et sûres.
        long profileMost = buffer.readLong();
        long profileLeast = buffer.readLong();
        long ownerMost = buffer.readLong();
        long ownerLeast = buffer.readLong();

        UUID profile = toUuidOrNull(profileMost, profileLeast);
        if (profile == null) {
            rejectSpawnData("UUID de profil nul");
            this.setDead();
            return;
        }

        this.profileUuid = profile;
        // Un propriétaire nul (0,0) est légitime : le compagnon n'appartient à personne.
        this.ownerUuid = toUuidOrNull(ownerMost, ownerLeast);
    }

    /**
     * Rejet silencieux d'un flux de spawn invalide : aucune exception, aucun message au joueur.
     *
     * <p>
     * Le compteur est toujours incrémenté ; la journalisation est volontairement limitée pour ne pas
     * saturer les logs en cas de répétition (serveur bogué, boucle de respawn).
     * </p>
     */
    private static void rejectSpawnData(String reason) {
        rejectedSpawnDataCount++;
        lastSpawnDataRejection = reason;

        if (rejectedSpawnDataCount == 1 || rejectedSpawnDataCount % REJECT_LOG_INTERVAL == 0) {
            MiyabiCompanions.LOG.warn(
                "Miyabi Companions : " + rejectedSpawnDataCount
                    + " flux de spawn rejeté(s) ; dernière cause : "
                    + reason);
        }
    }

    /** Retourne le nombre de flux de spawn rejetés depuis le démarrage du client (diagnostic). */
    public static int getRejectedSpawnDataCount() {
        return rejectedSpawnDataCount;
    }

    /** Retourne la dernière cause de rejet, ou {@code null} si aucun rejet n'a eu lieu. */
    public static String getLastSpawnDataRejectionReason() {
        return lastSpawnDataRejection;
    }

    // ------------------------------------------------------------------
    // Animations (GeckoLib)
    // ------------------------------------------------------------------

    /**
     * Enregistre le contrôleur d'animation de l'entité auprès de GeckoLib.
     *
     * <p>
     * Appelé une seule fois par identifiant d'entité, à la première frame de rendu : le contrôleur vit
     * ensuite dans l'{@code AnimationData} de l'entité, côté client uniquement.
     * </p>
     */
    @Override
    public void registerControllers(AnimationData data) {
        data.addAnimationController(
            new AnimationController<>(this, CONTROLLER_MOVEMENT, ANIM_TRANSITION_TICKS, this::movementAnimation));
    }

    /**
     * Choisit l'animation à jouer selon le déplacement réel de l'entité.
     *
     * <p>
     * {@link AnimationEvent#isMoving()} s'appuie sur {@code limbSwingAmount} : il devient faux dès que
     * l'entité s'immobilise, et le fondu de {@value #ANIM_TRANSITION_TICKS} ticks évite un passage brutal
     * de {@code walk} à {@code idle}. Redemander la même animation à chaque frame est le fonctionnement
     * prévu par GeckoLib : le contrôleur ignore une demande identique.
     * </p>
     */
    private PlayState movementAnimation(AnimationEvent<EntityCompanion> event) {
        String animation = event.isMoving() ? ANIM_WALK : ANIM_IDLE;
        event.getController()
            .setAnimation(new AnimationBuilder().addAnimation(animation, true));
        return PlayState.CONTINUE;
    }

    /** Retourne l'usine d'animations exigée par {@link IAnimatable}. */
    @Override
    public AnimationFactory getFactory() {
        return this.animationFactory;
    }

    // ------------------------------------------------------------------
    // Accesseurs
    // ------------------------------------------------------------------

    public UUID getProfileUuid() {
        return this.profileUuid;
    }

    /**
     * Vrai si l'UUID de profil a été lu depuis le NBT. Une entité fraîchement construite renvoie
     * {@code false} : son UUID aléatoire ne doit pas servir de base à une migration persistante.
     */
    public boolean hasStoredProfileUuid() {
        return this.storedProfileUuid;
    }

    /**
     * Fixe l'identité durable avant l'ajout au monde.
     *
     * <p>
     * Utilisé par la création d'un profil et par la réconciliation. Une valeur nulle ou l'UUID
     * nul (0,0) est refusée : ces valeurs servent de sentinelle dans le codec NBT et ne peuvent
     * pas désigner un profil réel.
     * </p>
     */
    public void setProfileUuid(UUID profileUuid) {
        if (profileUuid == null) {
            throw new IllegalArgumentException("profileUuid must not be null");
        }
        if (profileUuid.getMostSignificantBits() == 0L && profileUuid.getLeastSignificantBits() == 0L) {
            throw new IllegalArgumentException("profileUuid must not be nil");
        }
        this.profileUuid = profileUuid;
    }

    /** Exécuteur d'intentions du compagnon ; jamais {@code null} après le premier appel. */
    public BehaviorExecutor getBehavior() {
        if (this.behavior == null) {
            this.behavior = new BehaviorExecutor(this);
        }
        return this.behavior;
    }

    public UUID getOwnerUuid() {
        return this.ownerUuid;
    }

    public void setOwnerUuid(UUID ownerUuid) {
        this.ownerUuid = ownerUuid;
    }

    /** Variante synchronisée : la valeur lue est celle reçue du serveur. */
    public byte getVariant() {
        return this.getDataWatcher()
            .getWatchableObjectByte(DW_VARIANT);
    }

    public void setVariant(byte variant) {
        this.variant = variant;
        this.getDataWatcher()
            .updateObject(DW_VARIANT, Byte.valueOf(variant));
    }

    /**
     * Nom du mod : miroir serveur du nom vanilla.
     *
     * <p>
     * Le champ {@code name} n'est pas synchronisé par le réseau. Côté client, il reste à sa valeur
     * de construction : tout affichage doit passer par {@link #getCommandSenderName()} ou
     * {@link #getCustomNameTag()}, dont la valeur est synchronisée par le DataWatcher (indice 10).
     * </p>
     */
    public String getName() {
        return this.name;
    }

    /**
     * Redéfinition : le nom passe d'abord par le nettoyage du mod (null, plafond, surrogats),
     * puis le champ miroir est mis à jour.
     *
     * <p>
     * Vanilla appelle cette méthode (nametag, chargement NBT, commandes) : le dispatch dynamique
     * garantit que le champ reste aligné sans que le code appelant connaisse {@code EntityCompanion}.
     * </p>
     */
    @Override
    public void setCustomNameTag(String name) {
        String safe = sanitizeName(name);
        super.setCustomNameTag(safe);
        this.name = safe;
    }

    /** Point d'entrée du mod : délègue à la redéfinition ci-dessus. */
    public void setName(String name) {
        this.setCustomNameTag(name);
    }

    /** Normalise un nom : null devient "", plafond de 64 caractères sans couper une paire de surrogats. */
    private static String sanitizeName(String name) {
        String safe = name == null ? "" : name;
        if (safe.length() > MAX_NAME_LENGTH) {
            int end = MAX_NAME_LENGTH;
            if (Character.isHighSurrogate(safe.charAt(end - 1))) {
                end--;
            }
            safe = safe.substring(0, end);
        }
        return safe;
    }

    /** Pose synchronisée : état de présentation, non persistant. */
    public byte getPoseId() {
        return this.getDataWatcher()
            .getWatchableObjectByte(DW_POSE);
    }

    public void setPoseId(byte poseId) {
        this.getDataWatcher()
            .updateObject(DW_POSE, Byte.valueOf(poseId));
    }
}
