package com.miyabi.companions.lifecycle;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;

import com.miyabi.companions.Config;
import com.miyabi.companions.MiyabiCompanions;
import com.miyabi.companions.data.CompanionProfile;
import com.miyabi.companions.data.DespawnReason;
import com.miyabi.companions.entity.EntityCompanion;
import com.miyabi.companions.persistence.CompanionWorldData;
import com.miyabi.companions.util.CompanionSpawn;

/**
 * Coordinateur serveur du cycle de vie d'une entité.
 *
 * <p>
 * Cette classe relie trois objets qui restent indépendants : le profil persistant
 * ({@link CompanionWorldData}), la revendication runtime ({@link CompanionRuntimeRegistry}) et
 * l'entité Minecraft ({@link EntityCompanion}). Elle ne décide jamais à partir d'une donnée client :
 * elle ne travaille que sur le thread serveur, à partir des entités réellement chargées.
 * </p>
 *
 * <p>
 * Le chargement d'un chunk ne spawne rien. Il inscrit seulement les UUID dans une file ; la file est
 * vidée en fin de tick, après que vanilla a eu l'occasion de restaurer l'entité depuis le NBT du
 * chunk. L'adoption est toujours préférée au spawn.
 * </p>
 *
 * <p>
 * Une entité sans profil n'est pas immédiatement tuée : elle dispose d'un délai de grâce de
 * {@value #PROFILE_GRACE_TICKS} ticks, car les données du monde peuvent être encore en cours de
 * chargement. Si son UUID de profil est présent en NBT et que la migration est activée, un profil
 * est créé et l'entité est adoptée. Sinon, elle est retirée à l'expiration du délai.
 * </p>
 */
public final class CompanionLifecycle {

    /** Délai laissé à une entité dont le profil n'est pas encore visible (I2). */
    private static final int PROFILE_GRACE_TICKS = 100;

    /** Fréquence du balayage des revendications périmées, en ticks serveur. */
    private static final int SWEEP_INTERVAL_TICKS = 20;

    /** Rayon, en blocs, dans lequel le compagnon est considéré comme déjà au foyer. */
    private static final double HOME_RADIUS_BLOCKS = 4.0D;

    private final CompanionRuntimeRegistry claims = new CompanionRuntimeRegistry();
    private final Deque<UUID> reconciliationQueue = new ArrayDeque<>();
    private final Set<UUID> queuedProfiles = new HashSet<>();

    /**
     * Compteur par entité sans profil. La map est reconstruite à chaque tick : un entityId réutilisé
     * ne peut donc pas hériter du compteur d'une ancienne entité.
     */
    private final Map<Integer, Integer> missingProfileTicks = new HashMap<>();

    /**
     * Entités dont le chunk vient d'être déchargé. Elles sont ignorées pendant le prochain passage
     * de {@link #processLoadedCompanions(MinecraftServer)} : vanilla peut encore les laisser une
     * fraction de tick dans {@code loadedEntityList}.
     */
    private final Set<Integer> ignoredEntities = new HashSet<>();

    /** Propriétaires actuellement connectés, identifiés par l'UUID de leur GameProfile. */
    private final Set<UUID> onlineOwners = new HashSet<>();

    /** Échéances de rangement {@code GO_HOME}, exprimées en valeur de {@link #tickCounter}. */
    private final Map<UUID, Integer> offlineStoreDeadlines = new HashMap<>();

    private CompanionWorldData data;
    private boolean writable;
    private int tickCounter;

    /**
     * Ouvre le coordinateur sur l'Overworld.
     *
     * <p>
     * Si le fichier n'est pas lisible (schéma futur ou NBT corrompu), le coordinateur reste inactif :
     * aucune entité n'est revendiquée et aucune écriture n'est tentée. C'est la même politique
     * « fail-closed » que celle du stockage.
     * </p>
     */
    public void open(World world) {
        if (world == null || world.isRemote || world.provider == null || world.provider.dimensionId != 0) {
            return;
        }
        if (this.data != null) {
            return;
        }
        try {
            WorldServer serverWorld = (WorldServer) world;
            CompanionWorldData loaded = CompanionWorldData.get(serverWorld);
            this.data = loaded;
            this.writable = loaded.isSafeToWrite();
            this.tickCounter = 0;

            if (!this.writable) {
                MiyabiCompanions.LOG.error(
                    "Miyabi Companions : CompanionWorldData n'est pas lisible ; cycle de vie désactivé "
                        + "pour ne pas écraser le fichier.");
                return;
            }

            queueUnloadedProfiles();
        } catch (RuntimeException e) {
            this.data = null;
            this.writable = false;
            MiyabiCompanions.LOG.error("Miyabi Companions : impossible d'ouvrir les données du monde.", e);
        }
    }

    /** Ferme le coordinateur et oublie toutes les références runtime. */
    public void close() {
        this.claims.clear();
        this.reconciliationQueue.clear();
        this.queuedProfiles.clear();
        this.missingProfileTicks.clear();
        this.ignoredEntities.clear();
        this.onlineOwners.clear();
        this.offlineStoreDeadlines.clear();
        this.data = null;
        this.writable = false;
        this.tickCounter = 0;
    }

    /** Indique si le coordinateur peut agir (données chargées et fichier compréhensible). */
    public boolean isActive() {
        return this.data != null && this.writable;
    }

    /** Revendication courante d'un profil, en lecture seule (diagnostic). */
    public CompanionClaim getClaim(UUID profileUuid) {
        return this.claims.get(profileUuid);
    }

    /**
     * Foyer d'un profil, uniquement s'il appartient à la dimension demandée.
     *
     * <p>
     * Passe par {@link #isActive()} : un fichier illisible ne produit aucun foyer, comme le reste du
     * cycle de vie. Les appelants (exécuteur de comportement) ne lisent donc jamais les données du
     * monde directement, et l'échec reste fail-closed.
     * </p>
     *
     * @return les coordonnées, ou {@code null} si le profil est inconnu, le stockage inactif ou le
     *         foyer situé dans une autre dimension
     */
    public HomeLocation findHome(UUID profileUuid, int dimension) {
        if (profileUuid == null || !isActive()) {
            return null;
        }
        CompanionProfile profile = this.data.get(profileUuid);
        if (profile == null || profile.getHomeDimension() != dimension) {
            return null;
        }
        return new HomeLocation(profile.getHomeX(), profile.getHomeY(), profile.getHomeZ());
    }

    /** Nombre de revendications actives (diagnostic). */
    public int getClaimCount() {
        return this.claims.size();
    }

    /** Nombre d'UUID actuellement inscrits dans la file de réconciliation (diagnostic). */
    public int getQueuedProfileCount() {
        return this.queuedProfiles.size();
    }

    /** Nombre de propriétaires suivis comme connectés (diagnostic). */
    public int getOnlineOwnerCount() {
        return this.onlineOwners.size();
    }

    /** Nombre de rangements {@code GO_HOME} encore programmés (diagnostic). */
    public int getPendingStoreCount() {
        return this.offlineStoreDeadlines.size();
    }

    /** Vrai si le propriétaire est actuellement connecté (diagnostic). */
    public boolean isOwnerOnline(UUID ownerUuid) {
        return ownerUuid != null && this.onlineOwners.contains(ownerUuid);
    }

    /**
     * Ticks restants avant le rangement {@code GO_HOME} du propriétaire, ou {@code -1} si aucun
     * rangement n'est programmé (diagnostic).
     */
    public int getStoreCountdown(UUID ownerUuid) {
        if (ownerUuid == null) {
            return -1;
        }
        Integer deadline = this.offlineStoreDeadlines.get(ownerUuid);
        if (deadline == null) {
            return -1;
        }
        return Math.max(0, deadline.intValue() - this.tickCounter);
    }

    /**
     * Appelé par {@code WorldEvent.Load}. Aucun spawn ici : uniquement l'ouverture des données.
     */
    public void onWorldLoad(World world) {
        open(world);
    }

    /** Appelé par {@code WorldEvent.Unload}. */
    public void onWorldUnload(World world) {
        if (world == null || this.data == null) {
            return;
        }
        if (world.provider != null && world.provider.dimensionId == 0) {
            close();
        } else if (world instanceof WorldServer) {
            releaseDimension((WorldServer) world);
        }
    }

    /**
     * Connexion d'un propriétaire. Ses profils rangés par la politique hors-ligne repassent en
     * {@link DespawnReason#UNLOAD} : ils redeviennent réconciliables et seront reprojetés quand le
     * chunk du foyer sera chargé. Aucun spawn n'est tenté ici.
     */
    public void onOwnerLoggedIn(UUID ownerUuid) {
        if (!isActive() || ownerUuid == null) {
            return;
        }
        this.onlineOwners.add(ownerUuid);
        this.offlineStoreDeadlines.remove(ownerUuid);

        for (UUID profileUuid : this.data.getByOwner(ownerUuid)) {
            CompanionProfile profile = this.data.get(profileUuid);
            if (profile == null || profile.getDespawnReason() != DespawnReason.OWNER_OFFLINE) {
                continue;
            }
            profile.setDespawnReason(DespawnReason.UNLOAD);
            this.data.reindex(profile);
            enqueue(profileUuid);
        }
    }

    /**
     * Déconnexion d'un propriétaire. La politique configurée décide, pour chaque profil non
     * terminal : rester vivant, être rangé immédiatement au foyer, ou l'être après un délai borné.
     */
    public void onOwnerLoggedOut(UUID ownerUuid, MinecraftServer server) {
        if (!isActive() || ownerUuid == null || server == null) {
            return;
        }
        this.onlineOwners.remove(ownerUuid);

        OwnerOfflinePolicy policy = Config.getOwnerOfflinePolicy();
        boolean scheduled = false;

        for (UUID profileUuid : this.data.getByOwner(ownerUuid)) {
            CompanionProfile profile = this.data.get(profileUuid);
            if (profile == null || isTerminal(profile.getDespawnReason())
                || profile.getDespawnReason() == DespawnReason.OWNER_OFFLINE) {
                continue;
            }

            EntityCompanion live = findOfficialOrCandidate(server, profileUuid);
            if (live != null) {
                updateLastKnown(profile, live);
            }
            OwnerOfflinePolicy.Action action = policy.decide(live != null, isAtHome(profile));
            if (action == OwnerOfflinePolicy.Action.STORE) {
                storeAtHome(profile, server);
            } else if (action == OwnerOfflinePolicy.Action.SCHEDULE) {
                scheduled = true;
            }
        }

        if (scheduled) {
            this.offlineStoreDeadlines.put(ownerUuid, this.tickCounter + Config.ownerOfflineGoHomeDelayTicks);
        }
    }

    /**
     * Appelé par {@code ChunkEvent.Load}. Le profil n'est pas spawné ici : il est seulement inscrit
     * dans la file de réconciliation.
     */
    public void onChunkLoad(World world, Chunk chunk) {
        if (!isActive() || world == null || world.isRemote || chunk == null) {
            return;
        }
        int dimension = world.provider.dimensionId;
        Collection<UUID> profiles = this.data.getByChunk(dimension, chunk.xPosition, chunk.zPosition);
        for (UUID profileUuid : profiles) {
            CompanionProfile profile = this.data.get(profileUuid);
            if (profile != null && profile.getDespawnReason() == DespawnReason.UNLOAD) {
                enqueue(profileUuid);
            }
        }
    }

    /**
     * Appelé par {@code ChunkEvent.Unload}. L'entité peut encore être présente dans le monde à cet
     * instant : on libère sa revendication et on conserve sa dernière position dans le profil.
     */
    public void onChunkUnload(World world, Chunk chunk) {
        if (!isActive() || world == null || world.isRemote || chunk == null) {
            return;
        }
        int dimension = world.provider.dimensionId;

        // Chunk.onChunkUnload() a déjà demandé le déchargement des entités, mais celles-ci peuvent
        // encore se trouver dans loadedEntityList. On parcourt aussi les listes du chunk : c'est la
        // source la plus fiable à cet instant précis.
        for (int i = 0; i < chunk.entityLists.length; i++) {
            List<?> entities = chunk.entityLists[i];
            for (Object value : entities) {
                if (!(value instanceof EntityCompanion)) {
                    continue;
                }
                EntityCompanion companion = (EntityCompanion) value;
                if (companion.isDead) {
                    // Une entité déjà retirée ne doit pas écrire dans le profil : elle peut encore
                    // figurer dans la liste du chunk avant le prochain passage de vanilla.
                    continue;
                }
                this.ignoredEntities.add(companion.getEntityId());

                UUID profileUuid = companion.getProfileUuid();
                if (profileUuid == null) {
                    continue;
                }

                // Une revendication morte dans ce monde ne doit pas empêcher de marquer la seule
                // projection encore présente avant son déchargement.
                this.releaseStaleClaimInWorld(companion, world, dimension);

                // Un doublon non officiel ne doit pas modifier le profil de l'entité officielle.
                if (isOfficialProjection(companion, dimension)) {
                    markDormant(companion, DespawnReason.UNLOAD);
                }
            }
        }
    }

    /** Appelé par {@code LivingDeathEvent}. */
    public void onDeath(EntityCompanion companion) {
        if (!isActive() || companion == null || companion.worldObj == null || companion.worldObj.isRemote) {
            return;
        }

        UUID profileUuid = companion.getProfileUuid();
        if (profileUuid == null) {
            return;
        }

        // La mort d'un doublon non revendiqué ne doit pas condamner le profil officiel. Si aucune
        // revendication n'existe encore, on ne modifie pas le profil : le tick décidera du sort de
        // l'entité survivante.
        CompanionClaim claim = this.claims.get(profileUuid);
        if (claim == null || !this.claims.isClaimedBy(profileUuid, companion.getEntityId(), companion.dimension)) {
            return;
        }
        markDormant(companion, DespawnReason.DEATH);
    }

    /** Appelé par une commande administrative avant {@code setDead()}. */
    public void onAdminDespawn(EntityCompanion companion) {
        if (!isActive() || companion == null || companion.worldObj == null || companion.worldObj.isRemote) {
            return;
        }

        // La commande doit pouvoir retirer une entité dont la revendication pointe déjà vers une
        // entité morte ; sinon le profil resterait sans état ADMIN.
        this.releaseStaleClaimInWorld(companion, companion.worldObj, companion.dimension);
        if (!isOfficialProjection(companion, companion.dimension)) {
            return;
        }
        markDormant(companion, DespawnReason.ADMIN);
    }

    /**
     * Tick serveur, en fin de tick. L'ordre est important : on nettoie les revendications périmées,
     * on traite les entités réellement présentes, puis seulement on draine la file de spawn.
     */
    public void tick(MinecraftServer server) {
        if (!isActive() || server == null) {
            return;
        }

        this.tickCounter++;
        if (this.tickCounter % SWEEP_INTERVAL_TICKS == 0) {
            sweepStaleClaims(server);
        }

        processOfflineStoreDeadlines(server);
        processLoadedCompanions(server);
        drainReconciliationQueue(server);

        // Le marquage ne vaut que pour le passage qui suit immédiatement le déchargement.
        this.ignoredEntities.clear();
    }

    private void queueUnloadedProfiles() {
        for (CompanionProfile profile : this.data.all()) {
            if (profile.getDespawnReason() == DespawnReason.UNLOAD) {
                enqueue(profile.getUuid());
            }
        }
    }

    private void enqueue(UUID profileUuid) {
        if (profileUuid != null && this.queuedProfiles.add(profileUuid)) {
            this.reconciliationQueue.addLast(profileUuid);
        }
    }

    /**
     * Range un compagnon au foyer : sa position durable devient celle du foyer et le profil passe en
     * {@link DespawnReason#OWNER_OFFLINE}. Une entité vivante est retirée immédiatement.
     *
     * <p>
     * Aucun déplacement n'est calculé : {@code GO_HOME} est volontairement simplifié en un
     * téléportation de la position persistée, sans pathfinding. Un compagnon dont le chunk est déjà
     * déchargé n'a pas d'entité : seul son profil est déplacé.
     * </p>
     */
    private void storeAtHome(CompanionProfile profile, MinecraftServer server) {
        profile
            .setLastKnown(profile.getHomeDimension(), profile.getHomeX(), profile.getHomeY(), profile.getHomeZ(), 0.0F);
        profile.setDespawnReason(DespawnReason.OWNER_OFFLINE);
        this.data.reindex(profile);

        CompanionClaim claim = this.claims.get(profile.getUuid());
        if (claim != null) {
            WorldServer world = server.worldServerForDimension(claim.getDimension());
            Entity entity = world == null ? null : world.getEntityByID(claim.getEntityId());
            if (isClaimOwner(claim, entity)) {
                this.missingProfileTicks.remove(entity.getEntityId());
                entity.setDead();
            }
            this.claims.release(profile.getUuid(), claim.getEntityId(), claim.getDimension());
        }
        for (WorldServer world : server.worldServers) {
            if (world == null || world.isRemote) {
                continue;
            }
            for (Entity entity : world.loadedEntityList) {
                if (entity instanceof EntityCompanion && !entity.isDead
                    && profile.getUuid()
                        .equals(((EntityCompanion) entity).getProfileUuid())) {
                    this.missingProfileTicks.remove(entity.getEntityId());
                    entity.setDead();
                }
            }
        }
    }

    /** Vrai si la dernière position connue est dans le rayon du foyer, dans la bonne dimension. */
    static boolean isAtHome(CompanionProfile profile) {
        if (profile.getLastKnownDimension() != profile.getHomeDimension()) {
            return false;
        }
        double dx = (double) profile.getLastKnownX() - profile.getHomeX();
        double dy = (double) profile.getLastKnownY() - profile.getHomeY();
        double dz = (double) profile.getLastKnownZ() - profile.getHomeZ();
        return dx * dx + dy * dy + dz * dz <= HOME_RADIUS_BLOCKS * HOME_RADIUS_BLOCKS;
    }

    /** Cherche une projection vivante du profil dans toutes les dimensions chargées. */
    public EntityCompanion findLoadedEntity(MinecraftServer server, UUID profileUuid) {
        for (WorldServer world : server.worldServers) {
            if (world == null || world.isRemote) {
                continue;
            }
            EntityCompanion found = findLive(world, profileUuid);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    /** Privilégie la revendication valide ; sinon suit l'ordre de départage du prochain tick. */
    private EntityCompanion findOfficialOrCandidate(MinecraftServer server, UUID profileUuid) {
        releaseStaleClaim(profileUuid, server);
        CompanionClaim claim = this.claims.get(profileUuid);
        if (claim != null) {
            WorldServer world = server.worldServerForDimension(claim.getDimension());
            Entity entity = world == null ? null : world.getEntityByID(claim.getEntityId());
            if (isClaimOwner(claim, entity) && !this.ignoredEntities.contains(entity.getEntityId())) {
                return (EntityCompanion) entity;
            }
        }
        for (WorldServer world : server.worldServers) {
            if (world == null || world.isRemote || world.provider == null) {
                continue;
            }
            EntityCompanion candidate = null;
            for (Entity entity : world.loadedEntityList) {
                if (entity instanceof EntityCompanion && !entity.isDead
                    && !this.ignoredEntities.contains(entity.getEntityId())
                    && profileUuid.equals(((EntityCompanion) entity).getProfileUuid())
                    && (candidate == null || entity.getEntityId() < candidate.getEntityId())) {
                    candidate = (EntityCompanion) entity;
                }
            }
            if (candidate != null) {
                return candidate;
            }
        }
        return null;
    }

    /**
     * Applique les rangements {@code GO_HOME} arrivés à échéance. Une reconnexion entre-temps annule
     * l'échéance et aucun rangement n'a lieu.
     */
    private void processOfflineStoreDeadlines(MinecraftServer server) {
        if (this.offlineStoreDeadlines.isEmpty()) {
            return;
        }

        List<UUID> due = new ArrayList<>();
        for (Map.Entry<UUID, Integer> entry : this.offlineStoreDeadlines.entrySet()) {
            if (entry.getValue() <= this.tickCounter) {
                due.add(entry.getKey());
            }
        }

        for (UUID ownerUuid : due) {
            this.offlineStoreDeadlines.remove(ownerUuid);
            if (this.onlineOwners.contains(ownerUuid)) {
                continue;
            }
            for (UUID profileUuid : this.data.getByOwner(ownerUuid)) {
                CompanionProfile profile = this.data.get(profileUuid);
                if (profile == null || isTerminal(profile.getDespawnReason())
                    || profile.getDespawnReason() == DespawnReason.OWNER_OFFLINE) {
                    continue;
                }
                storeAtHome(profile, server);
            }
        }
    }

    /**
     * Traite les entités réellement chargées.
     *
     * <p>
     * Les entités sont groupées par UUID de profil et triées par {@code entityId} croissant. Le plus
     * petit gagne : il est revendiqué et adopte les champs critiques du profil. Toute autre instance
     * est retirée immédiatement, sans fusionner son NBT. Ce tri rend le résultat déterministe même
     * si l'ordre de {@code loadedEntityList} change.
     * </p>
     */
    private void processLoadedCompanions(MinecraftServer server) {
        Map<Integer, Integer> nextMissingTicks = new HashMap<>();

        for (WorldServer world : server.worldServers) {
            if (world == null || world.isRemote || world.provider == null) {
                continue;
            }
            int dimension = world.provider.dimensionId;
            Map<UUID, List<EntityCompanion>> byProfile = new LinkedHashMap<>();

            for (Entity entity : world.loadedEntityList) {
                if (!(entity instanceof EntityCompanion) || entity.isDead) {
                    continue;
                }
                EntityCompanion companion = (EntityCompanion) entity;
                if (this.ignoredEntities.contains(companion.getEntityId())) {
                    continue;
                }
                UUID profileUuid = companion.getProfileUuid();
                if (profileUuid == null) {
                    continue;
                }
                List<EntityCompanion> group = byProfile
                    .computeIfAbsent(profileUuid, ignored -> new ArrayList<EntityCompanion>());
                group.add(companion);
            }

            for (Map.Entry<UUID, List<EntityCompanion>> entry : byProfile.entrySet()) {
                UUID profileUuid = entry.getKey();
                List<EntityCompanion> group = entry.getValue();
                Collections.sort(group, Comparator.comparingInt(Entity::getEntityId));

                CompanionProfile profile = this.data.get(profileUuid);
                if (profile != null) {
                    // Une revendication pointant vers une entité morte ou absente ne doit pas
                    // éliminer un candidat valide qui se trouve dans cette liste.
                    releaseStaleClaim(profileUuid, server);
                }

                for (EntityCompanion companion : group) {
                    if (profile == null) {
                        profile = tryMigrateLegacy(companion);
                        if (profile == null) {
                            handleMissingProfile(companion, nextMissingTicks);
                            continue;
                        }
                        // Le profil vient d'être créé : une ancienne revendication du même UUID
                        // ne doit pas faire passer l'entité migrée pour un doublon.
                        releaseStaleClaim(profileUuid, server);
                    }

                    // Un profil explicitement mort, administré ou hors-ligne ne doit pas être
                    // ressuscité par une entité restaurée par vanilla.
                    if (profile.getDespawnReason() != DespawnReason.NONE
                        && profile.getDespawnReason() != DespawnReason.UNLOAD) {
                        this.claims.release(profileUuid, companion.getEntityId(), dimension);
                        discard(
                            companion,
                            "profil dans l'état " + profile.getDespawnReason()
                                + " ; aucune projection vivante attendue");
                        continue;
                    }

                    boolean alreadyClaimed = this.claims.isClaimedBy(profileUuid, companion.getEntityId(), dimension);
                    ClaimResult result = this.claims.claim(profileUuid, companion.getEntityId(), dimension);

                    if (result == ClaimResult.ACCEPTED) {
                        if (!alreadyClaimed || profile.getDespawnReason() == DespawnReason.UNLOAD) {
                            adopt(companion, profile);
                        }
                        updateLastKnown(profile, companion);
                    } else {
                        discardDuplicate(companion, profileUuid, this.claims.get(profileUuid));
                    }
                }
            }
        }

        this.missingProfileTicks.clear();
        this.missingProfileTicks.putAll(nextMissingTicks);
    }

    /**
     * Une entité sans profil est laissée vivante pendant un délai de grâce, puis retirée. Ce délai
     * évite de tuer une entité restaurée avant que les données du monde soient disponibles. Une
     * entité de la Phase 1 migrable est adoptée avant d'arriver ici.
     */
    private void handleMissingProfile(EntityCompanion companion, Map<Integer, Integer> nextMissingTicks) {
        int entityId = companion.getEntityId();
        int ticks = this.missingProfileTicks.getOrDefault(entityId, 0) + 1;
        if (ticks >= PROFILE_GRACE_TICKS) {
            MiyabiCompanions.LOG.warn(
                "Miyabi Companions : entité " + entityId
                    + " sans profil après "
                    + PROFILE_GRACE_TICKS
                    + " ticks ; retrait (migration désactivée, UUID non persisté ou profil illisible).");
            companion.setDead();
            return;
        }
        nextMissingTicks.put(entityId, ticks);
    }

    /**
     * Tente de créer le profil manquant d'une entité de la Phase 1.
     *
     * <p>
     * La migration n'est autorisée que si l'UUID de profil vient du NBT : un UUID aléatoire de
     * constructeur changerait à chaque chargement et créerait des profils orphelins. L'invariant
     * I9 exige en outre un propriétaire : une entité de la Phase 1 dont le NBT n'en contient pas
     * n'est pas adoptée et sera retirée après le délai de grâce. Le profil reprend le propriétaire,
     * le nom et la variante de l'entité, et fixe le foyer à sa position courante.
     * </p>
     *
     * @return le profil créé et ajouté aux données, ou {@code null} si la migration est impossible
     */
    private CompanionProfile tryMigrateLegacy(EntityCompanion companion) {
        UUID profileUuid = companion.getProfileUuid();
        if (!canMigrateLegacy(
            Config.legacyMigrationEnabled,
            companion.hasStoredProfileUuid(),
            profileUuid,
            this.data.contains(profileUuid),
            companion.getOwnerUuid())) {
            return null;
        }

        try {
            CompanionProfile profile = LegacyProfileFactory.create(
                profileUuid,
                companion.getOwnerUuid(),
                companion.getName(),
                companion.getVariant(),
                companion.dimension,
                MathHelper.floor_double(companion.posX),
                MathHelper.floor_double(companion.posY),
                MathHelper.floor_double(companion.posZ),
                companion.rotationYaw);

            if (!this.data.add(profile)) {
                return null;
            }
            MiyabiCompanions.LOG.info(
                "Miyabi Companions : entité " + companion.getEntityId()
                    + " migrée vers le profil "
                    + profileUuid
                    + " (propriétaire "
                    + (profile.getOwnerUuid() == null ? "aucun" : profile.getOwnerUuid())
                    + ").");
            return profile;
        } catch (RuntimeException e) {
            MiyabiCompanions.LOG
                .error("Miyabi Companions : échec de migration de l'entité " + companion.getEntityId(), e);
            return null;
        }
    }

    private void adopt(EntityCompanion companion, CompanionProfile profile) {
        // Le profil est la source de vérité pour les champs critiques. Le NBT de l'entité ne peut
        // donc pas imposer un autre propriétaire, un autre nom ou une autre variante.
        companion.setProfileUuid(profile.getUuid());
        companion.setOwnerUuid(profile.getOwnerUuid());
        companion.setName(profile.getName());
        companion.setVariant(profile.getVariant());

        if (profile.getDespawnReason() == DespawnReason.UNLOAD) {
            profile.setDespawnReason(DespawnReason.NONE);
            this.data.reindex(profile);
        }
    }

    private void discardDuplicate(EntityCompanion companion, UUID profileUuid, CompanionClaim winner) {
        String winnerId = winner == null ? "aucune" : Integer.toString(winner.getEntityId());
        MiyabiCompanions.LOG.warn(
            "Miyabi Companions : doublon pour le profil " + profileUuid
                + " ; entité "
                + companion.getEntityId()
                + " retirée, revendication conservée par l'entité "
                + winnerId);
        companion.setDead();
    }

    private void discard(EntityCompanion companion, String reason) {
        MiyabiCompanions.LOG.warn("Miyabi Companions : entité " + companion.getEntityId() + " retirée : " + reason);
        companion.setDead();
    }

    /**
     * Vrai si l'entité est la projection officielle du profil, ou si aucune revendication n'existe
     * encore. Un doublon non revendiqué ne doit jamais modifier l'état du profil officiel.
     */
    private boolean isOfficialProjection(EntityCompanion companion, int dimension) {
        UUID profileUuid = companion.getProfileUuid();
        if (profileUuid == null) {
            return false;
        }
        CompanionClaim claim = this.claims.get(profileUuid);
        return claim == null || this.claims.isClaimedBy(profileUuid, companion.getEntityId(), dimension);
    }

    /**
     * Libère une revendication de ce monde si son propriétaire a disparu. Une revendication dans
     * une autre dimension est laissée intacte : c'est le balayage serveur qui la traitera.
     */
    private void releaseStaleClaimInWorld(EntityCompanion candidate, World world, int dimension) {
        CompanionClaim claim = this.claims.get(candidate.getProfileUuid());
        if (claim == null || claim.getDimension() != dimension) {
            return;
        }
        if (this.claims.isClaimedBy(candidate.getProfileUuid(), candidate.getEntityId(), dimension)) {
            return;
        }

        Entity owner = world.getEntityByID(claim.getEntityId());
        if (!isClaimOwner(claim, owner)) {
            this.claims.release(claim.getProfileUuid(), claim.getEntityId(), claim.getDimension());
        }
    }

    /** Actualise uniquement si la position ou l'orientation de la projection a changé. */
    private void updateLastKnown(CompanionProfile profile, EntityCompanion companion) {
        updateLastKnown(
            this.data,
            profile,
            companion.dimension,
            MathHelper.floor_double(companion.posX),
            MathHelper.floor_double(companion.posY),
            MathHelper.floor_double(companion.posZ),
            companion.rotationYaw);
    }

    static void updateLastKnown(CompanionWorldData data, CompanionProfile profile, int dimension, int x, int y, int z,
        float yaw) {
        if (profile.getLastKnownDimension() == dimension && profile.getLastKnownX() == x
            && profile.getLastKnownY() == y
            && profile.getLastKnownZ() == z
            && Float.compare(profile.getLastKnownYaw(), yaw) == 0) {
            return;
        }
        profile.setLastKnown(dimension, x, y, z, yaw);
        data.reindex(profile);
    }

    private void markDormant(EntityCompanion companion, DespawnReason reason) {
        UUID profileUuid = companion.getProfileUuid();
        if (profileUuid == null) {
            return;
        }

        CompanionProfile profile = this.data.get(profileUuid);
        // Un profil rangé hors ligne ne doit pas redevenir réconciliable parce qu'une entité
        // retardataire se trouve encore dans un chunk qui se décharge.
        boolean keepStored = profile != null && shouldKeepStored(profile.getDespawnReason(), reason);
        if (profile != null && !isTerminal(profile.getDespawnReason()) && !keepStored) {
            profile.setLastKnown(
                companion.dimension,
                MathHelper.floor_double(companion.posX),
                MathHelper.floor_double(companion.posY),
                MathHelper.floor_double(companion.posZ),
                companion.rotationYaw);
            profile.setDespawnReason(reason);
            this.data.reindex(profile);
        }

        // Libération toujours effectuée, même si le profil était déjà dans un état terminal.
        this.claims.release(profileUuid, companion.getEntityId(), companion.dimension);
        this.missingProfileTicks.remove(companion.getEntityId());
    }

    private boolean isTerminal(DespawnReason reason) {
        return reason == DespawnReason.DEATH || reason == DespawnReason.ADMIN;
    }

    /**
     * Vrai si un profil rangé hors ligne doit conserver son état alors qu'un déchargement tente de
     * le passer à {@link DespawnReason#UNLOAD}. Sans cette garde, une entité retardataire encore
     * présente dans les listes d'un chunk déchargé rendrait le profil respawnable.
     */
    static boolean shouldKeepStored(DespawnReason current, DespawnReason next) {
        return next == DespawnReason.UNLOAD && current == DespawnReason.OWNER_OFFLINE;
    }

    /**
     * Vrai si une entité sans profil peut être migrée : migration activée, UUID lu depuis le NBT,
     * UUID valide, profil encore absent et propriétaire connu. Cette règle pure est partagée avec
     * le diagnostic ; le propriétaire obligatoire traduit l'invariant I9.
     */
    public static boolean canMigrateLegacy(boolean migrationEnabled, boolean storedProfileUuid, UUID profileUuid,
        boolean profileKnown, UUID ownerUuid) {
        if (!migrationEnabled || !storedProfileUuid || profileKnown || profileUuid == null || ownerUuid == null) {
            return false;
        }
        return profileUuid.getMostSignificantBits() != 0L || profileUuid.getLeastSignificantBits() != 0L;
    }

    /**
     * Libère toutes les revendications d'une dimension, sans toucher aux autres dimensions. Si
     * l'entité est encore accessible, sa position et son état sont conservés ; sinon le profil est
     * marqué {@link DespawnReason#UNLOAD} pour permettre une réapparition au prochain chargement.
     */
    private void releaseDimension(WorldServer world) {
        int dimension = world.provider == null ? 0 : world.provider.dimensionId;
        List<CompanionClaim> snapshot = new ArrayList<>(this.claims.all());
        for (CompanionClaim claim : snapshot) {
            if (claim.getDimension() != dimension) {
                continue;
            }

            Entity entity = world.getEntityByID(claim.getEntityId());
            if (isClaimOwner(claim, entity)) {
                markDormant((EntityCompanion) entity, DespawnReason.UNLOAD);
                continue;
            }

            CompanionProfile profile = this.data.get(claim.getProfileUuid());
            if (profile != null && !isTerminal(profile.getDespawnReason())) {
                profile.setDespawnReason(DespawnReason.UNLOAD);
                this.data.reindex(profile);
            }
            this.claims.release(claim.getProfileUuid(), claim.getEntityId(), claim.getDimension());
        }
    }

    /**
     * Retire les revendications dont l'entité n'existe plus, est morte ou n'est plus dans la bonne
     * dimension. C'est le filet de sécurité pour les destructions que vanilla fait sans passer par
     * nos hooks.
     */
    private void sweepStaleClaims(MinecraftServer server) {
        List<CompanionClaim> snapshot = new ArrayList<>(this.claims.all());
        for (CompanionClaim claim : snapshot) {
            releaseStaleClaim(claim, server);
        }
    }

    /** Libère une revendication dont l'entité n'est plus valide dans le monde. */
    private void releaseStaleClaim(UUID profileUuid, MinecraftServer server) {
        CompanionClaim claim = this.claims.get(profileUuid);
        if (claim != null) {
            releaseStaleClaim(claim, server);
        }
    }

    private void releaseStaleClaim(CompanionClaim claim, MinecraftServer server) {
        WorldServer world = server.worldServerForDimension(claim.getDimension());
        if (world == null) {
            this.claims.release(claim.getProfileUuid(), claim.getEntityId(), claim.getDimension());
            return;
        }
        Entity entity = world.getEntityByID(claim.getEntityId());
        if (!isClaimOwner(claim, entity)) {
            this.claims.release(claim.getProfileUuid(), claim.getEntityId(), claim.getDimension());
        }
    }

    /**
     * Vérifie que l'entité trouvée est bien la projection du profil, et pas seulement une entité
     * qui a récupéré le même {@code entityId} après la disparition de l'ancienne.
     */
    private boolean isClaimOwner(CompanionClaim claim, Entity entity) {
        if (!(entity instanceof EntityCompanion) || entity.isDead || entity.dimension != claim.getDimension()) {
            return false;
        }
        return claim.getProfileUuid()
            .equals(((EntityCompanion) entity).getProfileUuid());
    }

    /**
     * Vide la file de réconciliation en fin de tick. L'adoption a déjà été tentée par
     * {@link #processLoadedCompanions(MinecraftServer)} ; ici, un spawn n'est autorisé que si aucune
     * entité vivante ne porte le profil et que le chunk cible est déjà chargé. Aucun chunk n'est
     * chargé par cette méthode.
     */
    private void drainReconciliationQueue(MinecraftServer server) {
        int attempts = this.reconciliationQueue.size();
        for (int i = 0; i < attempts; i++) {
            UUID profileUuid = this.reconciliationQueue.pollFirst();
            if (profileUuid == null) {
                return;
            }
            this.queuedProfiles.remove(profileUuid);

            CompanionProfile profile = this.data.get(profileUuid);
            if (profile == null || profile.getDespawnReason() != DespawnReason.UNLOAD) {
                continue;
            }

            // Un candidat ne doit pas être éliminé parce qu'une ancienne revendication pointe
            // encore vers une entité disparue.
            releaseStaleClaim(profileUuid, server);

            WorldServer world = server.worldServerForDimension(profile.getLastKnownDimension());
            if (world == null || world.isRemote) {
                continue;
            }
            EntityCompanion live = findLive(world, profileUuid);
            if (live != null) {
                // Une entité vivante mais non encore adoptée (ignorée après un déchargement,
                // doublon en cours de retrait ou revendication d'une autre dimension) ne doit pas
                // consommer la file. On la garde pour que le prochain tick puisse adopter ou, si
                // l'entité a disparu, spawner.
                enqueue(profileUuid);
                continue;
            }

            // Une revendication encore valide, même dans une autre dimension, interdit un second
            // spawn : sinon on créerait puis détruirait une entité à chaque chargement de chunk.
            if (this.claims.get(profileUuid) != null) {
                continue;
            }

            if (!world.getChunkProvider()
                .chunkExists(profile.getLastKnownX() >> 4, profile.getLastKnownZ() >> 4)) {
                // Le chunk n'est pas chargé : son prochain ChunkEvent.Load remettra l'UUID en file.
                continue;
            }

            try {
                EntityCompanion spawned = CompanionSpawn.spawnFromProfile(profile, world);
                if (spawned == null) {
                    continue;
                }
                ClaimResult result = this.claims.claim(profileUuid, spawned.getEntityId(), spawned.dimension);
                if (result == ClaimResult.ACCEPTED) {
                    adopt(spawned, profile);
                } else {
                    discardDuplicate(spawned, profileUuid, this.claims.get(profileUuid));
                }
            } catch (RuntimeException e) {
                MiyabiCompanions.LOG.error("Miyabi Companions : échec du spawn réconcilié de " + profileUuid, e);
            }
        }
    }

    private EntityCompanion findLive(World world, UUID profileUuid) {
        for (Entity entity : world.loadedEntityList) {
            if (entity instanceof EntityCompanion && !entity.isDead) {
                EntityCompanion companion = (EntityCompanion) entity;
                if (profileUuid.equals(companion.getProfileUuid())) {
                    return companion;
                }
            }
        }
        return null;
    }
}
