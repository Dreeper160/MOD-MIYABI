package com.miyabi.companions.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

import com.miyabi.companions.Config;
import com.miyabi.companions.MiyabiCompanions;
import com.miyabi.companions.data.CompanionEventType;
import com.miyabi.companions.data.CompanionProfile;
import com.miyabi.companions.data.DespawnReason;
import com.miyabi.companions.data.NeedType;
import com.miyabi.companions.entity.EntityCompanion;
import com.miyabi.companions.entity.ai.PathfindingStats;
import com.miyabi.companions.lifecycle.CompanionClaim;
import com.miyabi.companions.lifecycle.CompanionLifecycle;
import com.miyabi.companions.lifecycle.CompanionLifecycleHandler;
import com.miyabi.companions.lifecycle.SimulationHandler;
import com.miyabi.companions.network.AckCode;
import com.miyabi.companions.network.CompanionCommandType;
import com.miyabi.companions.network.CompanionOrderService;
import com.miyabi.companions.network.MessageCompanionCommand;
import com.miyabi.companions.network.NetworkStats;
import com.miyabi.companions.persistence.CompanionWorldData;
import com.miyabi.companions.sim.CompanionEvent;
import com.miyabi.companions.sim.danger.DangerSensor;
import com.miyabi.companions.sim.scheduler.PerfSnapshot;
import com.miyabi.companions.sim.scheduler.WorkKind;
import com.miyabi.companions.util.CompanionSpawn;

/**
 * Commande {@code /miyabi}, réservée aux OP (niveau 2).
 *
 * <p>
 * Sous-commandes :
 * </p>
 * <ul>
 * <li>{@code spawn [joueur]} : invoque un compagnon devant le joueur ;</li>
 * <li>{@code despawn [rayon]} : retire les compagnons autour de l'expéditeur (16 blocs par défaut,
 * 128 au maximum). Nécessaire car, en 1.7.10, {@code /kill} ignore ses arguments et ne tue que
 * l'expéditeur : les sélecteurs {@code @e} n'existent qu'à partir de 1.8.</li>
 * <li>{@code debug ...} : diagnostics en lecture seule et un despawn ciblé, détaillés dans
 * {@link #debug(ICommandSender, String[])}.</li>
 * <li>{@code order <ordre> [uuid]} : outil de test des ordres, mêmes contrôles que le réseau.</li>
 * </ul>
 *
 * <p>
 * Contrairement à {@code /summon} en 1.7.10, la commande implémente
 * {@link #addTabCompletionOptions}.
 * </p>
 */
public class CommandMiyabi extends CommandBase {

    /** Sous-commande d'invocation. */
    private static final String SUB_SPAWN = "spawn";

    /** Sous-commande de retrait. */
    private static final String SUB_DESPAWN = "despawn";

    /** Sous-commande de diagnostic. */
    private static final String SUB_DEBUG = "debug";

    /** Ordre de test, mêmes contrôles que le paquet réseau. */
    private static final String SUB_ORDER = "order";

    /** Diagnostic d'un profil précis. */
    private static final String SUB_PROFILE = "profile";

    /** Liste des profils. */
    private static final String SUB_PROFILES = "profiles";

    /** Profils d'un propriétaire. */
    private static final String SUB_OWNER = "owner";

    /** Compagnons chargés autour de l'expéditeur. */
    private static final String SUB_NEARBY = "nearby";

    /** Compteurs du cycle de vie. */
    private static final String SUB_STATS = "stats";

    /** Entités chargées sans profil et éligibilité à la migration. */
    private static final String SUB_SCAN = "scan";

    /** État détaillé du cycle de vie d'un profil. */
    private static final String SUB_LIFECYCLE = "lifecycle";

    /** Retrait administratif ciblé d'un profil. */
    private static final String SUB_DESPAWN_PROFILE = "despawn";

    /** Injection d'une valeur de besoin. */
    private static final String SUB_NEEDS = "needs";

    /** Publication d'un événement synthétique. */
    private static final String SUB_EVENT = "event";

    /** Simulation accélérée d'un profil. */
    private static final String SUB_SIMULATE = "simulate";

    /** Compteurs de l'ordonnanceur budgété (4b). */
    private static final String SUB_PERF = "perf";

    /** Variante de {@code perf} qui remet les compteurs à zéro. */
    private static final String PERF_RESET = "reset";

    /** Quarantaine forcée d'un type de travail, pour le test en jeu. */
    private static final String SUB_QUARANTINE = "quarantine";

    /** Variante de {@code needs} qui applique une restauration. */
    private static final String NEEDS_RESTORE = "restore";

    /** Rayon appliqué quand l'argument est omis. */
    private static final int DEFAULT_RADIUS = 16;

    /** Plafond du rayon, pour éviter un balayage déraisonnable. */
    private static final int MAX_RADIUS = 128;

    /** Nombre de profils affichés par défaut. */
    private static final int DEFAULT_LIST_LIMIT = 20;

    /** Plafond du nombre de profils affichés. */
    private static final int MAX_LIST_LIMIT = 100;

    @Override
    public String getCommandName() {
        return "miyabi";
    }

    @Override
    public int getRequiredPermissionLevel() {
        // 2 = OP : la commande crée ou retire des entités, donc elle modifie le monde.
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/miyabi <spawn [joueur] | despawn [rayon] | order <ordre> [uuid] | debug "
            + "<profile|profiles|owner|nearby|stats|scan|lifecycle|despawn|needs|event|simulate|perf|quarantine> ...>";
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length < 1) {
            throw new WrongUsageException(getCommandUsage(sender));
        }

        if (SUB_SPAWN.equalsIgnoreCase(args[0])) {
            spawn(sender, args);
        } else if (SUB_DESPAWN.equalsIgnoreCase(args[0])) {
            int radius = args.length >= 2 ? parseIntBounded(sender, args[1], 1, MAX_RADIUS) : DEFAULT_RADIUS;
            despawn(sender, radius);
        } else if (SUB_DEBUG.equalsIgnoreCase(args[0])) {
            debug(sender, args);
        } else if (SUB_ORDER.equalsIgnoreCase(args[0])) {
            order(sender, args);
        } else {
            throw new WrongUsageException(getCommandUsage(sender));
        }
    }

    /** {@code /miyabi spawn [joueur]} */
    private void spawn(ICommandSender sender, String[] args) {
        EntityPlayer target;
        if (args.length >= 2) {
            // getPlayer() lève une CommandException si le nom est inconnu ou ambigu.
            target = getPlayer(sender, args[1]);
        } else if (sender instanceof EntityPlayer) {
            target = (EntityPlayer) sender;
        } else {
            // Console : pas de position ni de monde propre, il faut nommer un joueur.
            throw new WrongUsageException(getCommandUsage(sender));
        }

        EntityCompanion spawned = CompanionSpawn.spawnFor(target);
        if (spawned == null) {
            send(sender, "Miyabi Companions : création refusée ; vérifier les données du monde et les logs.");
            return;
        }
        send(sender, "Miyabi Companions : compagnon invoqué pour " + target.getCommandSenderName());
    }

    /**
     * {@code /miyabi debug ...}
     *
     * <p>
     * Toutes les vues sont en lecture seule, sauf {@code debug despawn <uuid>} qui retire une
     * entité et marque son profil {@link DespawnReason#ADMIN}. Les commandes de liste sont bornées
     * pour ne pas noyer le chat.
     * </p>
     */
    private void debug(ICommandSender sender, String[] args) {
        if (args.length < 2) {
            throw new WrongUsageException(getCommandUsage(sender));
        }

        if (SUB_PROFILE.equalsIgnoreCase(args[1])) {
            debugProfile(sender, args);
        } else if (SUB_PROFILES.equalsIgnoreCase(args[1])) {
            debugProfiles(sender, args);
        } else if (SUB_OWNER.equalsIgnoreCase(args[1])) {
            debugOwner(sender, args);
        } else if (SUB_NEARBY.equalsIgnoreCase(args[1])) {
            debugNearby(sender, args);
        } else if (SUB_STATS.equalsIgnoreCase(args[1])) {
            debugStats(sender);
        } else if (SUB_SCAN.equalsIgnoreCase(args[1])) {
            debugScan(sender, args);
        } else if (SUB_LIFECYCLE.equalsIgnoreCase(args[1])) {
            debugLifecycle(sender, args);
        } else if (SUB_DESPAWN_PROFILE.equalsIgnoreCase(args[1])) {
            debugDespawn(sender, args);
        } else if (SUB_NEEDS.equalsIgnoreCase(args[1])) {
            debugNeeds(sender, args);
        } else if (SUB_EVENT.equalsIgnoreCase(args[1])) {
            debugEvent(sender, args);
        } else if (SUB_SIMULATE.equalsIgnoreCase(args[1])) {
            debugSimulate(sender, args);
        } else if (SUB_PERF.equalsIgnoreCase(args[1])) {
            debugPerf(sender, args);
        } else if (SUB_QUARANTINE.equalsIgnoreCase(args[1])) {
            debugQuarantine(sender, args);
        } else {
            throw new WrongUsageException(getCommandUsage(sender));
        }
    }

    /**
     * {@code /miyabi debug needs <uuid> <besoin> <valeur>} ou
     * {@code /miyabi debug needs restore <uuid> <besoin> <montant>}.
     *
     * <p>
     * Outil de validation : la valeur écrite reste bornée par le profil, et une restauration passe
     * par le même code que les événements. Aucune action de jeu n'est créée.
     * </p>
     */
    private void debugNeeds(ICommandSender sender, String[] args) {
        boolean restore = args.length >= 3 && NEEDS_RESTORE.equalsIgnoreCase(args[2]);
        if (restore) {
            if (args.length < 6) {
                throw new WrongUsageException(getCommandUsage(sender));
            }
        } else if (args.length < 5) {
            throw new WrongUsageException(getCommandUsage(sender));
        }

        UUID profileUuid = parseUuid(sender, args[restore ? 3 : 2]);
        NeedType need = parseNeed(sender, args[restore ? 4 : 3]);
        int amount = restore ? parseIntBounded(sender, args[5], -NeedType.MAX_VALUE, NeedType.MAX_VALUE)
            : parseIntBounded(sender, args[4], NeedType.MIN_VALUE, NeedType.MAX_VALUE);

        CompanionWorldData data = resolveData(sender);
        if (data == null) {
            return;
        }
        warnIfUnreadable(sender, data);
        CompanionProfile profile = data.get(profileUuid);
        if (profile == null) {
            send(sender, "Miyabi Companions : profil inconnu " + profileUuid);
            return;
        }

        boolean changed;
        if (restore) {
            if (!SimulationHandler.INSTANCE.isActive()) {
                send(sender, "Miyabi Companions : simulation inactive ; restauration refusée.");
                return;
            }
            changed = SimulationHandler.INSTANCE.restore(profile, need, amount);
        } else {
            int before = profile.getNeed(need);
            profile.setNeed(need, amount);
            changed = before != profile.getNeed(need);
            if (changed) {
                data.markChanged(profile);
            }
        }
        send(
            sender,
            "Miyabi Companions : " + need.name()
                .toLowerCase(Locale.ROOT) + " = " + profile.getNeed(need) + (changed ? "" : " (inchangé)"));
    }

    /** {@code /miyabi debug event <uuid> <type> [intensité]} : injection synthétique. */
    private void debugEvent(ICommandSender sender, String[] args) {
        if (args.length < 4) {
            throw new WrongUsageException(getCommandUsage(sender));
        }
        UUID profileUuid = parseUuid(sender, args[2]);
        CompanionEventType type = parseEventType(sender, args[3]);
        int intensity = args.length >= 5
            ? parseIntBounded(sender, args[4], CompanionEvent.MIN_INTENSITY, CompanionEvent.MAX_INTENSITY)
            : CompanionEvent.MAX_INTENSITY;

        CompanionWorldData data = resolveData(sender);
        if (data == null) {
            return;
        }
        warnIfUnreadable(sender, data);
        if (data.get(profileUuid) == null) {
            send(sender, "Miyabi Companions : profil inconnu " + profileUuid);
            return;
        }
        if (!SimulationHandler.INSTANCE.publish(new CompanionEvent(profileUuid, type, intensity))) {
            send(sender, "Miyabi Companions : simulation inactive ; événement non publié.");
            return;
        }
        send(
            sender,
            "Miyabi Companions : " + CommandMessages.eventPublished(
                String.valueOf(type),
                intensity,
                SimulationHandler.PASS_INTERVAL_TICKS,
                SimulationHandler.INSTANCE.isEntityLoaded(profileUuid)));
    }

    /** {@code /miyabi debug simulate <uuid> <ticks>} : avance un profil sans attendre. */
    private void debugSimulate(ICommandSender sender, String[] args) {
        if (args.length < 4) {
            throw new WrongUsageException(getCommandUsage(sender));
        }
        UUID profileUuid = parseUuid(sender, args[2]);
        int ticks = parseIntBounded(sender, args[3], 1, 24000);

        CompanionWorldData data = resolveData(sender);
        if (data == null) {
            return;
        }
        warnIfUnreadable(sender, data);
        CompanionProfile profile = data.get(profileUuid);
        if (profile == null) {
            send(sender, "Miyabi Companions : profil inconnu " + profileUuid);
            return;
        }
        if (!SimulationHandler.INSTANCE.isActive()) {
            send(sender, "Miyabi Companions : simulation inactive ; simulation refusée.");
            return;
        }
        boolean changed = SimulationHandler.INSTANCE.simulate(profile, ticks);
        send(sender, "Miyabi Companions : " + CommandMessages.simulated(ticks, changed));
    }

    /**
     * {@code /miyabi debug perf [reset]} : compteurs de l'ordonnanceur budgété.
     *
     * <p>
     * Lecture seule, sauf {@code reset} qui remet les compteurs à zéro pour ouvrir une fenêtre de
     * mesure (V4-04 : 1 200 ticks avec 16 compagnons). Aucun état de jeu n'est modifié.
     * </p>
     */
    private void debugPerf(ICommandSender sender, String[] args) {
        long at = SimulationHandler.INSTANCE.currentTicks();
        if (args.length >= 3 && PERF_RESET.equalsIgnoreCase(args[2])) {
            SimulationHandler.INSTANCE.resetPerfCounters();
            String message = "Miyabi Companions : compteurs remis à zéro, fenêtre de mesure ouverte, quarantaines levées.";
            send(sender, message);
            // Une ligne par exécution : le reset est aussi traçable dans le journal.
            MiyabiCompanions.LOG.info("[PERF] tick " + at + " | reset");
            return;
        }

        PerfSnapshot snapshot = SimulationHandler.INSTANCE.perfSnapshot();
        List<String> lines = new ArrayList<>();
        lines.add(
            "Miyabi Companions : ordonnanceur (budget " + Config.tickBudgetMicros
                + " µs/tick, LOD "
                + (Config.enableLod ? "actif" : "inactif")
                + ")");
        lines.add(
            "  moyenne            : " + snapshot.averageTickMicros() + " µs/tick sur " + snapshot.ticks() + " tick(s)");
        for (String line : snapshot.lines()) {
            lines.add(line);
        }
        DangerSensor.Stats danger = SimulationHandler.INSTANCE.dangerStats();
        for (String line : danger.lines()) {
            lines.add(line);
        }
        lines.add(SimulationHandler.INSTANCE.fleeTimingLine());
        for (String line : PathfindingStats.INSTANCE.lines()) {
            lines.add(line);
        }
        // Aucun système social n'est codé (ARCHITECTURE.md §5.2) : aucune paire n'est évaluée, donc
        // aucun chiffre ne peut être mesuré. La ligne le dit explicitement au lieu d'afficher 0.
        lines.add("  social             : n/d (aucun système social codé : aucune paire évaluée)");
        for (String line : NetworkStats.INSTANCE.lines()) {
            lines.add(line);
        }

        // En-tête stable et unique par exécution, puis une ligne par valeur. Aucun coût au tick :
        // ce chemin n'est pris que lorsque la commande est tapée.
        MiyabiCompanions.LOG.info("[PERF] tick " + at);
        for (String line : lines) {
            send(sender, line);
            MiyabiCompanions.LOG.info("[PERF] " + line);
        }
    }

    /**
     * {@code /miyabi debug quarantine <besoins|émotions|décision>} : coupe volontairement un type.
     *
     * <p>
     * Sert à voir la ligne {@code WARN} unique et à faire bouger le compteur d'avertissements.
     * Effet inverse : {@code /miyabi debug perf reset}, qui lève toutes les quarantaines.
     * </p>
     */
    private void debugQuarantine(ICommandSender sender, String[] args) {
        if (args.length < 3) {
            throw new WrongUsageException("/miyabi debug quarantine <besoins|émotions|décision>");
        }
        WorkKind kind = parseWorkKind(args[2]);
        boolean forced = SimulationHandler.INSTANCE.forceQuarantine(kind);
        send(
            sender,
            forced
                ? "Miyabi Companions : quarantaine forcée pour « " + kind.label() + " » ; un seul WARN doit apparaître."
                : "Miyabi Companions : « " + kind.label() + " » est déjà en quarantaine ; aucun nouveau WARN.");
    }

    private static WorkKind parseWorkKind(String token) {
        for (WorkKind kind : WorkKind.values()) {
            if (kind.name()
                .equalsIgnoreCase(token)
                || kind.label()
                    .equalsIgnoreCase(token)) {
                return kind;
            }
        }
        throw new WrongUsageException("/miyabi debug quarantine <besoins|émotions|décision>");
    }

    /** {@code /miyabi debug profile <uuid>} */
    private void debugProfile(ICommandSender sender, String[] args) {
        if (args.length < 3) {
            throw new WrongUsageException(getCommandUsage(sender));
        }
        UUID profileUuid = parseUuid(sender, args[2]);
        CompanionWorldData data = resolveData(sender);
        if (data == null) {
            return;
        }
        warnIfUnreadable(sender, data);

        CompanionProfile profile = data.get(profileUuid);
        if (profile == null) {
            send(sender, "Miyabi Companions : profil inconnu " + profileUuid);
            return;
        }

        CompanionClaim claim = CompanionLifecycleHandler.INSTANCE.getClaim(profileUuid);
        for (String line : ProfileDump.format(profile, claim)) {
            send(sender, line);
        }
    }

    /** {@code /miyabi debug profiles [limite]} */
    private void debugProfiles(ICommandSender sender, String[] args) {
        int limit = args.length >= 3 ? parseIntBounded(sender, args[2], 1, MAX_LIST_LIMIT) : DEFAULT_LIST_LIMIT;
        CompanionWorldData data = resolveData(sender);
        if (data == null) {
            return;
        }
        warnIfUnreadable(sender, data);

        send(sender, "Miyabi Companions : " + data.size() + " profil(s), affichage limité à " + limit);
        int shown = 0;
        for (CompanionProfile profile : data.all()) {
            if (shown >= limit) {
                break;
            }
            send(
                sender,
                ProfileDump.formatSummary(profile, CompanionLifecycleHandler.INSTANCE.getClaim(profile.getUuid())));
            shown++;
        }
        if (data.size() > shown) {
            send(sender, "Miyabi Companions : " + (data.size() - shown) + " profil(s) non affiché(s).");
        }
    }

    /** {@code /miyabi debug owner <joueur>} */
    private void debugOwner(ICommandSender sender, String[] args) {
        if (args.length < 3) {
            throw new WrongUsageException(getCommandUsage(sender));
        }
        EntityPlayer target = getPlayer(sender, args[2]);
        CompanionWorldData data = resolveData(sender);
        if (data == null) {
            return;
        }
        warnIfUnreadable(sender, data);

        UUID ownerUuid = target.getUniqueID();
        Set<UUID> profiles = data.getByOwner(ownerUuid);
        send(sender, "Miyabi Companions : " + profiles.size() + " profil(s) pour " + target.getCommandSenderName());
        for (UUID profileUuid : profiles) {
            CompanionProfile profile = data.get(profileUuid);
            if (profile != null) {
                send(
                    sender,
                    ProfileDump.formatSummary(profile, CompanionLifecycleHandler.INSTANCE.getClaim(profileUuid)));
            }
        }
    }

    /** {@code /miyabi debug nearby [rayon]} */
    private void debugNearby(ICommandSender sender, String[] args) {
        if (!(sender instanceof EntityPlayer)) {
            send(sender, "Miyabi Companions : commande réservée à un joueur.");
            return;
        }
        int radius = args.length >= 3 ? parseIntBounded(sender, args[2], 1, MAX_RADIUS) : DEFAULT_RADIUS;
        EntityPlayer player = (EntityPlayer) sender;
        World world = player.worldObj;

        @SuppressWarnings("unchecked")
        List<EntityCompanion> companions = world.getEntitiesWithinAABB(EntityCompanion.class, box(player, radius));
        send(sender, "Miyabi Companions : " + companions.size() + " compagnon(s) à proximité (rayon " + radius + ")");
        for (EntityCompanion companion : companions) {
            if (companion.isDead) {
                continue;
            }
            CompanionClaim claim = CompanionLifecycleHandler.INSTANCE.getClaim(companion.getProfileUuid());
            boolean claimed = claim != null && claim.getEntityId() == companion.getEntityId()
                && claim.getDimension() == companion.dimension;
            send(
                sender,
                ProfileDump.formatEntity(
                    companion.getEntityId(),
                    companion.getProfileUuid(),
                    companion.getOwnerUuid(),
                    companion.getName(),
                    companion.dimension,
                    companion.posX,
                    companion.posY,
                    companion.posZ,
                    claimed));
        }
    }

    /** {@code /miyabi debug stats} */
    private void debugStats(ICommandSender sender) {
        CompanionWorldData data = resolveData(sender);
        if (data == null) {
            return;
        }

        int[] reasons = new int[DespawnReason.values().length];
        int legacy = 0;
        for (CompanionProfile profile : data.all()) {
            reasons[profile.getDespawnReason()
                .ordinal()]++;
            if (profile.hasFlag(CompanionProfile.FLAG_LEGACY_ADOPTED)) {
                legacy++;
            }
        }

        CompanionLifecycleHandler handler = CompanionLifecycleHandler.INSTANCE;
        send(
            sender,
            "Miyabi Companions : cycle de vie " + (handler.isActive() ? "actif" : "inactif")
                + " | données écrivables "
                + (data.isSafeToWrite() ? "oui" : "non")
                + " | migration legacy "
                + (Config.legacyMigrationEnabled ? "activée" : "désactivée"));
        send(
            sender,
            "Miyabi Companions : profils " + data.size()
                + " | legacy "
                + legacy
                + " | revendications "
                + handler.getClaimCount()
                + " | file "
                + handler.getQueuedProfileCount());
        send(
            sender,
            "Miyabi Companions : propriétaires en ligne " + handler.getOnlineOwnerCount()
                + " | rangements GO_HOME en attente "
                + handler.getPendingStoreCount());

        StringBuilder states = new StringBuilder();
        for (DespawnReason reason : DespawnReason.values()) {
            if (states.length() > 0) {
                states.append(" | ");
            }
            states.append(reason.name())
                .append('=')
                .append(reasons[reason.ordinal()]);
        }
        send(sender, "Miyabi Companions : états " + states);
    }

    /** {@code /miyabi debug scan [rayon]} : entités chargées sans profil et migration possible. */
    private void debugScan(ICommandSender sender, String[] args) {
        if (!(sender instanceof EntityPlayer)) {
            send(sender, "Miyabi Companions : commande réservée à un joueur.");
            return;
        }
        int radius = args.length >= 3 ? parseIntBounded(sender, args[2], 1, MAX_RADIUS) : DEFAULT_RADIUS;
        CompanionWorldData data = resolveData(sender);
        if (data == null) {
            return;
        }
        EntityPlayer player = (EntityPlayer) sender;
        if (!CompanionLifecycleHandler.INSTANCE.isActive()) {
            send(sender, "Miyabi Companions : cycle de vie inactif ; la migration ne sera pas appliquée.");
        }

        @SuppressWarnings("unchecked")
        List<EntityCompanion> companions = player.worldObj
            .getEntitiesWithinAABB(EntityCompanion.class, box(player, radius));
        int known = 0;
        int migratable = 0;
        int noUuid = 0;
        int noOwner = 0;

        send(sender, "Miyabi Companions : scan de " + companions.size() + " entité(s) (rayon " + radius + ")");
        for (EntityCompanion companion : companions) {
            if (companion.isDead) {
                continue;
            }
            UUID profileUuid = companion.getProfileUuid();
            CompanionProfile profile = profileUuid == null ? null : data.get(profileUuid);
            String state;
            if (profile != null) {
                state = "profil connu (" + profile.getDespawnReason() + ")";
                known++;
            } else if (!companion.hasStoredProfileUuid()) {
                state = "UUID non persisté : migration impossible";
                noUuid++;
            } else if (!Config.legacyMigrationEnabled) {
                state = "migration désactivée";
            } else if (companion.getOwnerUuid() == null) {
                state = "sans propriétaire : migration impossible";
                noOwner++;
            } else if (CompanionLifecycle.canMigrateLegacy(
                Config.legacyMigrationEnabled,
                companion.hasStoredProfileUuid(),
                profileUuid,
                profile != null,
                companion.getOwnerUuid())) {
                    state = "migration possible au prochain tick";
                    migratable++;
                } else {
                    state = "migration impossible (UUID invalide)";
                    noUuid++;
                }
            send(
                sender,
                "Miyabi Companions : entité " + companion.getEntityId() + " | profil " + profileUuid + " | " + state);
        }
        send(
            sender,
            "Miyabi Companions : bilan " + known
                + " connu(s), "
                + migratable
                + " migrable(s), "
                + noUuid
                + " sans UUID persisté, "
                + noOwner
                + " sans propriétaire.");
    }

    /** {@code /miyabi debug lifecycle <uuid>} */
    private void debugLifecycle(ICommandSender sender, String[] args) {
        if (args.length < 3) {
            throw new WrongUsageException(getCommandUsage(sender));
        }
        UUID profileUuid = parseUuid(sender, args[2]);
        CompanionWorldData data = resolveData(sender);
        if (data == null) {
            return;
        }
        CompanionProfile profile = data.get(profileUuid);
        if (profile == null) {
            send(sender, "Miyabi Companions : profil inconnu " + profileUuid);
            return;
        }

        MinecraftServer server = MinecraftServer.getServer();
        if (server == null) {
            send(sender, "Miyabi Companions : serveur indisponible.");
            return;
        }

        CompanionLifecycleHandler handler = CompanionLifecycleHandler.INSTANCE;
        CompanionClaim claim = handler.getClaim(profileUuid);
        EntityCompanion live = handler.findLoadedEntity(server, profileUuid);
        UUID ownerUuid = profile.getOwnerUuid();

        send(sender, "Miyabi Companions : cycle de vie de " + profileUuid);
        send(sender, "  coordinateur        : " + (handler.isActive() ? "actif" : "inactif"));
        for (String line : ProfileDump.format(profile, claim)) {
            send(sender, line);
        }
        send(
            sender,
            "  propriétaire en ligne : "
                + (ownerUuid == null ? "sans propriétaire" : (handler.isOwnerOnline(ownerUuid) ? "oui" : "non")));
        send(
            sender,
            "  entité vivante      : "
                + (live == null ? "aucune" : "entité " + live.getEntityId() + " dim " + live.dimension));
        World world = server.worldServerForDimension(profile.getLastKnownDimension());
        boolean chunkLoaded = world != null && world.getChunkProvider()
            .chunkExists(profile.getLastKnownX() >> 4, profile.getLastKnownZ() >> 4);
        send(sender, "  chunk lastKnown     : " + (chunkLoaded ? "chargé" : "non chargé"));
        int countdown = handler.getStoreCountdown(ownerUuid);
        send(sender, "  rangement GO_HOME   : " + (countdown < 0 ? "aucun" : "dans " + countdown + " tick(s)"));
    }

    /** {@code /miyabi debug despawn <uuid>} : retire l'entité vivante et marque le profil ADMIN. */
    private void debugDespawn(ICommandSender sender, String[] args) {
        if (args.length < 3) {
            throw new WrongUsageException(getCommandUsage(sender));
        }
        if (!CompanionLifecycleHandler.INSTANCE.isActive()) {
            send(
                sender,
                "Miyabi Companions : cycle de vie inactif ; despawn refusé pour ne pas laisser un profil orphelin.");
            return;
        }
        UUID profileUuid = parseUuid(sender, args[2]);
        CompanionWorldData data = resolveData(sender);
        if (data == null) {
            return;
        }
        CompanionProfile profile = data.get(profileUuid);
        if (profile == null) {
            send(sender, "Miyabi Companions : profil inconnu " + profileUuid);
            return;
        }

        MinecraftServer server = MinecraftServer.getServer();
        EntityCompanion live = server == null ? null
            : CompanionLifecycleHandler.INSTANCE.findLoadedEntity(server, profileUuid);
        if (live == null) {
            send(sender, "Miyabi Companions : aucune entité vivante chargée pour " + profileUuid);
            return;
        }

        CompanionLifecycleHandler.INSTANCE.markAdminDespawn(live);
        live.setDead();
        send(
            sender,
            "Miyabi Companions : entité " + live
                .getEntityId() + " retirée ; profil " + profileUuid + " en état " + profile.getDespawnReason());
    }

    /**
     * {@code /miyabi order <ordre> [uuid]} : outil de test.
     *
     * <p>
     * Passe par {@link CompanionOrderService}, le même service que le paquet réseau : la commande
     * ne peut donc pas accepter un ordre que le client se verrait refuser. Sans UUID, le compagnon
     * le plus proche du joueur est pris, ce qui évite de copier un UUID pour chaque essai.
     * </p>
     */
    private void order(ICommandSender sender, String[] args) {
        if (!(sender instanceof EntityPlayerMP)) {
            throw new WrongUsageException("Commande réservée à un joueur : un ordre vise une entité.");
        }
        if (args.length < 2) {
            throw new WrongUsageException(getCommandUsage(sender));
        }

        EntityPlayerMP player = (EntityPlayerMP) sender;
        CompanionCommandType type = parseOrderType(sender, args[1]);
        EntityCompanion companion;
        if (args.length >= 3) {
            UUID profileUuid = parseUuid(sender, args[2]);
            companion = CompanionLifecycleHandler.INSTANCE.findLoadedEntity(MinecraftServer.getServer(), profileUuid);
            if (companion == null) {
                send(sender, "Miyabi Companions : aucune entité chargée pour " + profileUuid);
                return;
            }
        } else {
            companion = nearestOwned(player);
            if (companion == null) {
                send(sender, "Miyabi Companions : aucun compagnon chargé à portée de commande.");
                return;
            }
        }

        AckCode code = CompanionOrderService.submit(player, companion.getProfileUuid(), type, false, 0, 0, 0);
        String orderName = type.name()
            .toLowerCase(Locale.ROOT);
        if (code == AckCode.OK) {
            send(sender, "Miyabi Companions : ordre « " + orderName + " » accepté pour " + companion.getProfileUuid());
        } else {
            send(sender, "Miyabi Companions : ordre « " + orderName + " » refusé (" + code.name() + ").");
        }
    }

    /**
     * Compagnon chargé, possédé par le joueur, le plus proche dans la limite de commande.
     *
     * <p>
     * Ne garde ici que ce qui dépend du monde (chargement, propriété, dimension) ; la règle de
     * sélection elle-même est dans {@link NearestCompanion}, testable hors jeu.
     * </p>
     */
    private static EntityCompanion nearestOwned(EntityPlayerMP player) {
        List<EntityCompanion> candidates = new ArrayList<>();
        for (Object element : player.worldObj.loadedEntityList) {
            if (!(element instanceof EntityCompanion)) {
                continue;
            }
            EntityCompanion companion = (EntityCompanion) element;
            if (companion.isDead || !companion.isEntityAlive()) {
                continue;
            }
            if (!player.getUniqueID()
                .equals(companion.getOwnerUuid()) || companion.dimension != player.dimension) {
                continue;
            }
            candidates.add(companion);
        }

        double[] distancesSq = new double[candidates.size()];
        for (int i = 0; i < candidates.size(); i++) {
            distancesSq[i] = candidates.get(i)
                .getDistanceSqToEntity(player);
        }
        double maxDistanceSq = MessageCompanionCommand.MAX_COMMAND_DISTANCE
            * MessageCompanionCommand.MAX_COMMAND_DISTANCE;
        int nearest = NearestCompanion.indexOfNearest(distancesSq, maxDistanceSq);
        return nearest < 0 ? null : candidates.get(nearest);
    }

    /** Charge les données de l'Overworld, ou signale l'échec. */
    private CompanionWorldData resolveData(ICommandSender sender) {
        MinecraftServer server = MinecraftServer.getServer();
        World overworld = server == null ? null : server.worldServerForDimension(0);
        if (overworld == null) {
            send(sender, "Miyabi Companions : monde principal indisponible.");
            return null;
        }
        try {
            return CompanionWorldData.get(overworld);
        } catch (RuntimeException e) {
            send(sender, "Miyabi Companions : données du monde illisibles ; voir les logs.");
            return null;
        }
    }

    private void warnIfUnreadable(ICommandSender sender, CompanionWorldData data) {
        if (!data.isSafeToWrite()) {
            send(
                sender,
                "Miyabi Companions : fichier de profils illisible ; diagnostic en lecture seule, écriture interdite.");
        }
    }

    private UUID parseUuid(ICommandSender sender, String raw) {
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException e) {
            throw new WrongUsageException(getCommandUsage(sender));
        }
    }

    private static AxisAlignedBB box(EntityPlayer player, int radius) {
        ChunkCoordinates origin = player.getPlayerCoordinates();
        return AxisAlignedBB.getBoundingBox(
            origin.posX - radius,
            origin.posY - radius,
            origin.posZ - radius,
            origin.posX + radius,
            origin.posY + radius,
            origin.posZ + radius);
    }

    /**
     * {@code /miyabi despawn [rayon]}
     *
     * <p>
     * {@code getEntitiesWithinAABB} filtre déjà sur la classe : aucune autre entité n'est touchée.
     * {@code setDead()} retire immédiatement l'entité, côté serveur, et le client reçoit le paquet
     * de destruction correspondant.
     * </p>
     */
    private void despawn(ICommandSender sender, int radius) {
        if (!CompanionLifecycleHandler.INSTANCE.isActive()) {
            send(
                sender,
                "Miyabi Companions : cycle de vie inactif ; despawn refusé pour ne pas laisser un profil orphelin.");
            return;
        }
        ChunkCoordinates origin = sender.getPlayerCoordinates();
        World world = sender.getEntityWorld();

        AxisAlignedBB box = AxisAlignedBB.getBoundingBox(
            origin.posX - radius,
            origin.posY - radius,
            origin.posZ - radius,
            origin.posX + radius,
            origin.posY + radius,
            origin.posZ + radius);

        @SuppressWarnings("unchecked")
        List<EntityCompanion> companions = world.getEntitiesWithinAABB(EntityCompanion.class, box);

        int removed = 0;
        for (EntityCompanion companion : companions) {
            if (!companion.isDead) {
                // Libère la revendication et marque le profil ADMIN avant la destruction : le
                // compagnon ne doit pas réapparaître au prochain chargement de chunk.
                CompanionLifecycleHandler.INSTANCE.markAdminDespawn(companion);
                companion.setDead();
                removed++;
            }
        }

        send(
            sender,
            "Miyabi Companions : " + removed + " compagnon(s) retiré(s) dans un rayon de " + radius + " blocs.");
    }

    /**
     * Complétion à la tabulation : sous-commande au premier argument, joueurs, rayons ou
     * sous-commandes de diagnostic ensuite.
     */
    @Override
    public List<String> addTabCompletionOptions(ICommandSender sender, String[] args) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, SUB_SPAWN, SUB_DESPAWN, SUB_ORDER, SUB_DEBUG);
        }
        if (args.length == 2) {
            if (SUB_SPAWN.equalsIgnoreCase(args[0])) {
                return usernames(args);
            }
            if (SUB_ORDER.equalsIgnoreCase(args[0])) {
                return getListOfStringsMatchingLastWord(args, orderNames());
            }
            if (SUB_DESPAWN.equalsIgnoreCase(args[0])) {
                return getListOfStringsMatchingLastWord(args, "8", "16", "32", "64");
            }
            if (SUB_DEBUG.equalsIgnoreCase(args[0])) {
                return getListOfStringsMatchingLastWord(
                    args,
                    SUB_PROFILE,
                    SUB_PROFILES,
                    SUB_OWNER,
                    SUB_NEARBY,
                    SUB_STATS,
                    SUB_SCAN,
                    SUB_LIFECYCLE,
                    SUB_DESPAWN_PROFILE,
                    SUB_NEEDS,
                    SUB_EVENT,
                    SUB_SIMULATE,
                    SUB_PERF);
            }
        }
        if (args.length == 3 && SUB_DEBUG.equalsIgnoreCase(args[0])) {
            if (SUB_OWNER.equalsIgnoreCase(args[1])) {
                return usernames(args);
            }
            if (SUB_PROFILES.equalsIgnoreCase(args[1])) {
                return getListOfStringsMatchingLastWord(args, "20", "50", "100");
            }
            if (SUB_NEARBY.equalsIgnoreCase(args[1]) || SUB_SCAN.equalsIgnoreCase(args[1])) {
                return getListOfStringsMatchingLastWord(args, "8", "16", "32", "64");
            }
            if (SUB_NEEDS.equalsIgnoreCase(args[1])) {
                return getListOfStringsMatchingLastWord(args, NEEDS_RESTORE);
            }
        }
        if (args.length == 4 && SUB_DEBUG.equalsIgnoreCase(args[0])) {
            if (SUB_EVENT.equalsIgnoreCase(args[1])) {
                return eventTypes(args);
            }
            if (SUB_NEEDS.equalsIgnoreCase(args[1]) && !NEEDS_RESTORE.equalsIgnoreCase(args[2])) {
                return needTypes(args);
            }
            if (SUB_SIMULATE.equalsIgnoreCase(args[1])) {
                return getListOfStringsMatchingLastWord(args, "1000", "6000", "24000");
            }
        }
        if (args.length == 5 && SUB_DEBUG.equalsIgnoreCase(args[0])
            && SUB_NEEDS.equalsIgnoreCase(args[1])
            && NEEDS_RESTORE.equalsIgnoreCase(args[2])) {
            return needTypes(args);
        }
        return null;
    }

    private static List<String> needTypes(String[] args) {
        String[] names = new String[NeedType.values().length];
        for (int i = 0; i < names.length; i++) {
            names[i] = NeedType.values()[i].name()
                .toLowerCase(Locale.ROOT);
        }
        return getListOfStringsMatchingLastWord(args, names);
    }

    private static List<String> eventTypes(String[] args) {
        String[] names = new String[CompanionEventType.values().length];
        for (int i = 0; i < names.length; i++) {
            names[i] = CompanionEventType.values()[i].name()
                .toLowerCase(Locale.ROOT);
        }
        return getListOfStringsMatchingLastWord(args, names);
    }

    private static NeedType parseNeed(ICommandSender sender, String raw) {
        try {
            return NeedType.valueOf(raw.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new WrongUsageException("Besoin inconnu : " + raw);
        }
    }

    private static CompanionEventType parseEventType(ICommandSender sender, String raw) {
        try {
            return CompanionEventType.valueOf(raw.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new WrongUsageException("Événement inconnu : " + raw);
        }
    }

    private static CompanionCommandType parseOrderType(ICommandSender sender, String raw) {
        try {
            return CompanionCommandType.valueOf(raw.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new WrongUsageException("Ordre inconnu : " + raw);
        }
    }

    private static String[] orderNames() {
        CompanionCommandType[] types = CompanionCommandType.values();
        String[] names = new String[types.length];
        for (int i = 0; i < names.length; i++) {
            names[i] = types[i].name()
                .toLowerCase(Locale.ROOT);
        }
        return names;
    }

    private List<String> usernames(String[] args) {
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null) {
            return null;
        }
        return getListOfStringsMatchingLastWord(args, server.getAllUsernames());
    }

    private static void send(ICommandSender sender, String message) {
        sender.addChatMessage(new ChatComponentText(message));
    }
}
