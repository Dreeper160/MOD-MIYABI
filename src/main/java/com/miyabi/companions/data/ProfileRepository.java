package com.miyabi.companions.data;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Index en mémoire des profils.
 *
 * <p>
 * Le repository ne connaît ni le monde ni les entités : il ne manipule que des
 * {@link CompanionProfile}. Les index propriétaire et chunk sont maintenus lors de l'ajout, de la
 * suppression et de la réindexation.
 * </p>
 */
public final class ProfileRepository {

    private static final int CHUNK_BITS = 22;
    private static final long CHUNK_MASK = (1L << CHUNK_BITS) - 1L;
    private static final int DIMENSION_BITS = 12;
    private static final long DIMENSION_MASK = (1L << DIMENSION_BITS) - 1L;

    private final Map<UUID, CompanionProfile> byId = new LinkedHashMap<>();
    private final Map<UUID, Set<UUID>> byOwner = new HashMap<>();
    private final Set<UUID> unowned = new LinkedHashSet<>();
    private final Map<Long, Set<UUID>> byChunk = new HashMap<>();

    /** Anciennes clés d'index, pour pouvoir retirer un profil réindexé. */
    private final Map<UUID, UUID> indexedOwner = new HashMap<>();
    private final Map<UUID, Long> indexedChunk = new HashMap<>();

    /**
     * Ajoute un profil.
     *
     * @return {@code false} si un profil portant déjà cet UUID existe
     */
    public boolean add(CompanionProfile profile) {
        if (profile == null || this.byId.containsKey(profile.getUuid())) {
            return false;
        }
        this.byId.put(profile.getUuid(), profile);
        index(profile);
        return true;
    }

    /** Retire un profil et met à jour les index. */
    public CompanionProfile remove(UUID uuid) {
        if (uuid == null) {
            return null;
        }
        CompanionProfile removed = this.byId.remove(uuid);
        if (removed != null) {
            unindex(uuid);
        }
        return removed;
    }

    public CompanionProfile get(UUID uuid) {
        return uuid == null ? null : this.byId.get(uuid);
    }

    public int size() {
        return this.byId.size();
    }

    public boolean isEmpty() {
        return this.byId.isEmpty();
    }

    public Collection<CompanionProfile> all() {
        return Collections.unmodifiableCollection(this.byId.values());
    }

    /**
     * Profils d'un propriétaire.
     *
     * @param ownerUuid propriétaire, ou {@code null} pour les profils sans propriétaire
     */
    public Set<UUID> getByOwner(UUID ownerUuid) {
        Set<UUID> ids = ownerUuid == null ? this.unowned : this.byOwner.get(ownerUuid);
        if (ids == null || ids.isEmpty()) {
            return Collections.emptySet();
        }
        return Collections.unmodifiableSet(new LinkedHashSet<>(ids));
    }

    /** Profils dont le {@code lastKnown} tombe dans le chunk demandé. */
    public Set<UUID> getByChunk(int dimension, int chunkX, int chunkZ) {
        Set<UUID> ids = this.byChunk.get(chunkKey(dimension, chunkX, chunkZ));
        if (ids == null || ids.isEmpty()) {
            return Collections.emptySet();
        }
        return Collections.unmodifiableSet(new LinkedHashSet<>(ids));
    }

    /**
     * Recalcule les index d'un profil après modification du propriétaire ou de {@code lastKnown}.
     *
     * @return {@code false} si le profil n'est pas dans le repository
     */
    public boolean reindex(CompanionProfile profile) {
        if (profile == null || !this.byId.containsKey(profile.getUuid())) {
            return false;
        }
        unindex(profile.getUuid());
        this.byId.put(profile.getUuid(), profile);
        index(profile);
        return true;
    }

    public void clear() {
        this.byId.clear();
        this.byOwner.clear();
        this.unowned.clear();
        this.byChunk.clear();
        this.indexedOwner.clear();
        this.indexedChunk.clear();
    }

    /** Clé compacte dimension + chunkX + chunkZ, utilisée par l'index spatial. */
    static long chunkKey(int dimension, int chunkX, int chunkZ) {
        long dimensionPart = ((long) dimension & DIMENSION_MASK) << (CHUNK_BITS * 2);
        long xPart = ((long) chunkX & CHUNK_MASK) << CHUNK_BITS;
        long zPart = (long) chunkZ & CHUNK_MASK;
        return dimensionPart | xPart | zPart;
    }

    private void index(CompanionProfile profile) {
        UUID uuid = profile.getUuid();
        UUID owner = profile.getOwnerUuid();
        if (owner == null) {
            this.unowned.add(uuid);
        } else {
            this.byOwner.computeIfAbsent(owner, key -> new LinkedHashSet<>())
                .add(uuid);
        }
        this.indexedOwner.put(uuid, owner);

        long chunk = chunkKey(
            profile.getLastKnownDimension(),
            profile.getLastKnownX() >> 4,
            profile.getLastKnownZ() >> 4);
        this.byChunk.computeIfAbsent(chunk, key -> new LinkedHashSet<>())
            .add(uuid);
        this.indexedChunk.put(uuid, chunk);
    }

    private void unindex(UUID uuid) {
        UUID owner = this.indexedOwner.remove(uuid);
        if (owner == null) {
            this.unowned.remove(uuid);
        } else {
            Set<UUID> ownerIds = this.byOwner.get(owner);
            if (ownerIds != null) {
                ownerIds.remove(uuid);
                if (ownerIds.isEmpty()) {
                    this.byOwner.remove(owner);
                }
            }
        }

        Long chunk = this.indexedChunk.remove(uuid);
        if (chunk != null) {
            Set<UUID> chunkIds = this.byChunk.get(chunk);
            if (chunkIds != null) {
                chunkIds.remove(uuid);
                if (chunkIds.isEmpty()) {
                    this.byChunk.remove(chunk);
                }
            }
        }
    }
}
