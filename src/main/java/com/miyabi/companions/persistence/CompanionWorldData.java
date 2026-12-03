package com.miyabi.companions.persistence;

import java.io.File;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.storage.MapStorage;

import com.miyabi.companions.MiyabiCompanions;
import com.miyabi.companions.data.CompanionProfile;
import com.miyabi.companions.data.CompanionProfileNbt;
import com.miyabi.companions.data.ProfileRepository;

/**
 * Données durables des compagnons, stockées dans la sauvegarde du monde.
 *
 * <p>
 * En 1.7.10, {@link WorldSavedData} est le mécanisme vanilla pour conserver des données qui ne
 * appartiennent ni à une entité ni à un chunk. Le fichier est géré par {@link MapStorage} ; le nom
 * {@link #DATA_NAME} produit {@code world/data/miyabi_companions.dat} dans l'Overworld.
 * </p>
 *
 * <p>
 * Cette classe ne crée aucune entité et ne s'abonne à aucun événement : elle ne fait que charger,
 * exposer et sauvegarder le {@link ProfileRepository}. Le raccordement au cycle de vie viendra dans
 * un lot ultérieur.
 * </p>
 */
public class CompanionWorldData extends WorldSavedData {

    /** Nom logique utilisé par {@link MapStorage} ; le suffixe {@code .dat} est ajouté par Minecraft. */
    public static final String DATA_NAME = "miyabi_companions";

    private final ProfileRepository profiles = new ProfileRepository();

    /**
     * Tant que cette valeur est fausse, le fichier chargé n'est pas compris et ne doit pas être
     * remplacé par une version normalisée.
     */
    private boolean safeToWrite = true;

    /**
     * Vrai dès qu'un chargement NBT a été tenté, ou que l'instance a été créée volontairement comme
     * vide. Une instance rendue par {@link MapStorage} sans que cette méthode ait été appelée
     * correspond à un fichier existant qui n'a pas pu être lu.
     */
    private boolean nbtReadAttempted;

    /**
     * Constructeur sans argument pour le code du mod.
     *
     * <p>
     * {@link MapStorage#loadData(Class, String)} ne l'utilise pas : il appelle par réflexion le
     * constructeur public {@code (String)}. Les deux constructeurs sont donc nécessaires.
     * </p>
     */
    public CompanionWorldData() {
        this(DATA_NAME);
    }

    /**
     * Constructeur utilisé par {@link MapStorage} lors du chargement du fichier.
     *
     * @param mapName nom logique fourni par Minecraft
     */
    public CompanionWorldData(String mapName) {
        super(mapName);
    }

    /**
     * Charge les données de l'Overworld, ou crée une instance vide si le fichier n'existe pas.
     *
     * @param world monde serveur ; l'Overworld est attendu
     * @return les données du monde, jamais {@code null}
     */
    public static CompanionWorldData get(World world) {
        if (world == null) {
            throw new IllegalArgumentException("world must not be null");
        }
        if (world.isRemote) {
            throw new IllegalArgumentException("CompanionWorldData is server-only");
        }
        if (world.provider == null || world.provider.dimensionId != 0) {
            throw new IllegalArgumentException("CompanionWorldData must be loaded from the Overworld");
        }
        if (world.mapStorage == null) {
            throw new IllegalStateException("world.mapStorage is not available");
        }

        File dataFile = null;
        if (world.getSaveHandler() != null) {
            dataFile = world.getSaveHandler()
                .getMapFileFromName(DATA_NAME);
        }
        return get(world.mapStorage, dataFile);
    }

    /**
     * Variante testable du chargement, sans construire un {@link World}. Aucun fichier n'étant
     * fourni, la quarantaine décrite ci-dessous ne peut pas être détectée par cette surcharge.
     *
     * @param storage stockage du monde
     * @return les données existantes ou une nouvelle instance enregistrée dans le stockage
     */
    public static CompanionWorldData get(MapStorage storage) {
        return get(storage, null);
    }

    /**
     * Charge les données et détecte le cas où un fichier existe sans avoir pu être lu.
     *
     * <p>
     * {@link MapStorage#loadData(Class, String)} imprime l'exception et renvoie {@code null} quand
     * le NBT est corrompu, exactement comme pour un monde neuf. Sans ce contrôle, le mod créerait
     * une instance vide, la marquerait réinscriptible et écraserait le fichier à la sauvegarde.
     * Si le fichier existe, l'instance renvoyée est donc marquée non réinscriptible.
     * </p>
     *
     * @param storage  stockage du monde
     * @param dataFile fichier attendu, ou {@code null} si inconnu
     * @return les données existantes, ou une instance vide protégée en écriture
     */
    static CompanionWorldData get(MapStorage storage, File dataFile) {
        if (storage == null) {
            throw new IllegalArgumentException("storage must not be null");
        }

        WorldSavedData loaded = storage.loadData(CompanionWorldData.class, DATA_NAME);
        if (loaded == null) {
            CompanionWorldData created = new CompanionWorldData();
            created.nbtReadAttempted = true;
            if (dataFile != null && dataFile.isFile()) {
                created.safeToWrite = false;
                MiyabiCompanions.LOG.error(
                    "Miyabi Companions : " + dataFile
                        + " existe mais n'a pas pu être lu ; écriture refusée pour ne pas \u00e9craser le fichier.");
            }
            storage.setData(DATA_NAME, created);
            return created;
        }
        if (!(loaded instanceof CompanionWorldData)) {
            throw new IllegalStateException("unexpected data class for " + DATA_NAME + ": " + loaded.getClass());
        }
        CompanionWorldData data = (CompanionWorldData) loaded;
        if (!data.nbtReadAttempted && dataFile != null && dataFile.isFile()) {
            data.safeToWrite = false;
            MiyabiCompanions.LOG.error(
                "Miyabi Companions : " + dataFile
                    + " existe mais n'a pas été lu (NBT illisible) ; écriture refusée pour ne pas \u00e9craser le fichier.");
        }
        return data;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        // Décoder avant de vider le repository : une erreur de lecture ne détruit pas l'état courant.
        this.nbtReadAttempted = true;
        this.safeToWrite = false;
        List<CompanionProfile> loaded = CompanionProfileNbt.readData(nbt);
        this.profiles.clear();
        for (CompanionProfile profile : loaded) {
            if (!this.profiles.add(profile)) {
                throw new IllegalStateException("duplicate profile uuid: " + profile.getUuid());
            }
        }
        this.safeToWrite = true;
        setDirty(false);
    }

    /** Indique si les données peuvent être sauvegardées sans perdre un format non compris. */
    public boolean isSafeToWrite() {
        return this.safeToWrite;
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        if (!this.safeToWrite) {
            throw new IllegalStateException("refusing to overwrite unreadable CompanionWorldData");
        }
        if (nbt == null) {
            throw new IllegalArgumentException("nbt must not be null");
        }

        CompanionProfileNbt.writeData(nbt, this.profiles.all());
    }

    /**
     * Ajoute un profil et marque les données du monde comme modifiées.
     *
     * @return {@code false} si l'UUID existe déjà
     */
    public boolean add(CompanionProfile profile) {
        boolean added = this.profiles.add(profile);
        if (added) {
            profile.markClean();
            markDirty();
        }
        return added;
    }

    /**
     * Retire un profil et marque les données du monde comme modifiées.
     *
     * @return le profil retiré, ou {@code null}
     */
    public CompanionProfile remove(UUID uuid) {
        CompanionProfile removed = this.profiles.remove(uuid);
        if (removed != null) {
            markDirty();
        }
        return removed;
    }

    /**
     * Recalcule les index après une mutation du propriétaire ou de {@code lastKnown}.
     */
    public boolean reindex(CompanionProfile profile) {
        boolean reindexed = this.profiles.reindex(profile);
        if (reindexed) {
            profile.markClean();
            markDirty();
        }
        return reindexed;
    }

    /**
     * Signale qu'un profil déjà indexé a été modifié par la simulation.
     *
     * <p>
     * Les besoins et l'humeur ne modifient aucun index : seul le fichier du monde doit être marqué
     * comme modifié. La méthode n'accepte qu'un profil réellement présent et sale, puis acquitte son
     * signal.
     * </p>
     *
     * @return {@code true} si le profil appartient aux données et avait effectivement changé
     */
    public boolean markChanged(CompanionProfile profile) {
        if (profile == null || this.profiles.get(profile.getUuid()) != profile || !profile.isDirty()) {
            return false;
        }
        profile.markClean();
        markDirty();
        return true;
    }

    public CompanionProfile get(UUID uuid) {
        return this.profiles.get(uuid);
    }

    public boolean contains(UUID uuid) {
        return this.profiles.get(uuid) != null;
    }

    public int size() {
        return this.profiles.size();
    }

    public boolean isEmpty() {
        return this.profiles.isEmpty();
    }

    public Collection<CompanionProfile> all() {
        return this.profiles.all();
    }

    public Set<UUID> getByOwner(UUID ownerUuid) {
        return this.profiles.getByOwner(ownerUuid);
    }

    public Set<UUID> getByChunk(int dimension, int chunkX, int chunkZ) {
        return this.profiles.getByChunk(dimension, chunkX, chunkZ);
    }
}
