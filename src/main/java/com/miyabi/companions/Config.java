package com.miyabi.companions;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

import com.miyabi.companions.lifecycle.OwnerOfflinePolicy;

public class Config {

    /** Valeur par défaut : le compagnon rentre au foyer après un délai borné. */
    public static final String DEFAULT_OWNER_OFFLINE_POLICY = "GO_HOME";

    /** Délai par défaut avant le rangement au foyer : 200 ticks, soit 10 secondes. */
    public static final int DEFAULT_OWNER_OFFLINE_GO_HOME_DELAY_TICKS = 200;

    /** Borne minimale du délai : 0 tick range immédiatement. */
    public static final int MIN_OWNER_OFFLINE_GO_HOME_DELAY_TICKS = 0;

    /** Borne maximale du délai : 24 000 ticks, soit 20 minutes. */
    public static final int MAX_OWNER_OFFLINE_GO_HOME_DELAY_TICKS = 24000;

    /** Migration automatique des entités de la Phase 1 activée par défaut. */
    public static final boolean DEFAULT_LEGACY_MIGRATION_ENABLED = true;

    /** Notification chat d'un besoin critique activée par défaut. */
    public static final boolean DEFAULT_ENABLE_NEED_WARNINGS = true;

    /** Intervalle par défaut entre deux notifications d'un même besoin : 6 000 ticks (5 min). */
    public static final int DEFAULT_NEED_WARNING_INTERVAL_TICKS = 6000;

    /** Borne minimale de l'intervalle de notification : aucune limitation. */
    public static final int MIN_NEED_WARNING_INTERVAL_TICKS = 0;

    /** Borne maximale de l'intervalle de notification : 72 000 ticks (1 heure). */
    public static final int MAX_NEED_WARNING_INTERVAL_TICKS = 72000;

    /** Budget de l'ordonnanceur : plafond dur d'un tick, en microsecondes (2 ms). */
    public static final int DEFAULT_TICK_BUDGET_MICROS = 2000;

    /** Borne minimale du budget : 200 µs. */
    public static final int MIN_TICK_BUDGET_MICROS = 200;

    /** Borne maximale du budget : 20 ms, au-delà le tick serveur est déjà perdu. */
    public static final int MAX_TICK_BUDGET_MICROS = 20000;

    /** LOD activé par défaut ; la 4b en fait un réglage serveur. */
    public static final boolean DEFAULT_ENABLE_LOD = true;

    /** Rayon par défaut du niveau {@code FULL}, en blocs. */
    public static final int DEFAULT_LOD_FULL_DISTANCE = 96;

    /** Borne minimale du rayon {@code FULL}. */
    public static final int MIN_LOD_FULL_DISTANCE = 16;

    /** Borne maximale du rayon {@code FULL}. */
    public static final int MAX_LOD_FULL_DISTANCE = 256;

    /** Rayon par défaut du niveau {@code NEAR}, en blocs. */
    public static final int DEFAULT_LOD_NEAR_DISTANCE = 256;

    /** Borne minimale du rayon {@code NEAR}. */
    public static final int MIN_LOD_NEAR_DISTANCE = 32;

    /** Borne maximale du rayon {@code NEAR}. */
    public static final int MAX_LOD_NEAR_DISTANCE = 512;

    /** Plafond dur d'un tick d'ordonnancement, en microsecondes. */
    public static int tickBudgetMicros = DEFAULT_TICK_BUDGET_MICROS;

    /** Si vrai, les niveaux {@code FULL}/{@code NEAR}/{@code DORMANT} sont appliqués par distance. */
    public static boolean enableLod = DEFAULT_ENABLE_LOD;

    /** Distance, en blocs, dans laquelle un compagnon reste {@code FULL}. */
    public static int lodFullDistance = DEFAULT_LOD_FULL_DISTANCE;

    /** Distance, en blocs, dans laquelle un compagnon reste au moins {@code NEAR}. */
    public static int lodNearDistance = DEFAULT_LOD_NEAR_DISTANCE;

    public static String greeting = "Hello World";

    /**
     * Politique appliquée quand le propriétaire se déconnecte : {@code STAY}, {@code GO_HOME} ou
     * {@code STORE}. La valeur est normalisée avant l'écriture du fichier ; la valeur typée est
     * obtenue par {@link #getOwnerOfflinePolicy()}.
     */
    public static String ownerOfflinePolicy = DEFAULT_OWNER_OFFLINE_POLICY;

    /** Délai, en ticks serveur, avant de ranger un compagnon au foyer en mode {@code GO_HOME}. */
    public static int ownerOfflineGoHomeDelayTicks = DEFAULT_OWNER_OFFLINE_GO_HOME_DELAY_TICKS;

    /**
     * Si vrai, une entité de la Phase 1 dont l'UUID de profil est présent en NBT mais absent des
     * données du monde reçoit un profil au lieu d'être retirée après le délai de grâce.
     */
    public static boolean legacyMigrationEnabled = DEFAULT_LEGACY_MIGRATION_ENABLED;

    /** Si vrai, le propriétaire reçoit un message chat lorsqu'un besoin critique est détecté. */
    public static boolean enableNeedWarnings = DEFAULT_ENABLE_NEED_WARNINGS;

    /** Intervalle minimal, en ticks, entre deux notifications d'un même besoin. */
    public static int needWarningIntervalTicks = DEFAULT_NEED_WARNING_INTERVAL_TICKS;

    public static void synchronizeConfiguration(File configFile) {
        Configuration configuration = new Configuration(configFile);

        greeting = configuration.getString("greeting", Configuration.CATEGORY_GENERAL, greeting, "How shall I greet?");

        ownerOfflinePolicy = configuration.getString(
            "ownerOfflinePolicy",
            Configuration.CATEGORY_GENERAL,
            ownerOfflinePolicy,
            "Politique hors-ligne du propriétaire : STAY (le compagnon reste), "
                + "GO_HOME (rangement au foyer après le délai) ou STORE (rangement immédiat).");
        // Une valeur inconnue ne doit jamais empêcher le mod de démarrer : elle est normalisée
        // tout de suite, de sorte que le fichier affiche la valeur réellement appliquée.
        String rawOwnerOfflinePolicy = ownerOfflinePolicy;
        ownerOfflinePolicy = getOwnerOfflinePolicy().name();
        if (!ownerOfflinePolicy.equals(rawOwnerOfflinePolicy)) {
            configuration.get(Configuration.CATEGORY_GENERAL, "ownerOfflinePolicy", DEFAULT_OWNER_OFFLINE_POLICY)
                .set(ownerOfflinePolicy);
        }

        ownerOfflineGoHomeDelayTicks = configuration.getInt(
            "ownerOfflineGoHomeDelayTicks",
            Configuration.CATEGORY_GENERAL,
            ownerOfflineGoHomeDelayTicks,
            MIN_OWNER_OFFLINE_GO_HOME_DELAY_TICKS,
            MAX_OWNER_OFFLINE_GO_HOME_DELAY_TICKS,
            "Délai en ticks avant le rangement au foyer en mode GO_HOME (20 ticks = 1 seconde).");

        legacyMigrationEnabled = configuration.getBoolean(
            "legacyMigrationEnabled",
            Configuration.CATEGORY_GENERAL,
            legacyMigrationEnabled,
            "Migre automatiquement les entités Phase 1 dont l'UUID de profil est présent en NBT "
                + "mais absent des données du monde.");

        enableNeedWarnings = configuration.getBoolean(
            "enableNeedWarnings",
            Configuration.CATEGORY_GENERAL,
            enableNeedWarnings,
            "Envoie au propriétaire un message chat lorsqu'un besoin critique est détecté.");

        needWarningIntervalTicks = configuration.getInt(
            "needWarningIntervalTicks",
            Configuration.CATEGORY_GENERAL,
            needWarningIntervalTicks,
            MIN_NEED_WARNING_INTERVAL_TICKS,
            MAX_NEED_WARNING_INTERVAL_TICKS,
            "Intervalle minimal, en ticks, entre deux notifications d'un même besoin (20 ticks = 1 s).");

        tickBudgetMicros = configuration.getInt(
            "tickBudgetMicros",
            Configuration.CATEGORY_GENERAL,
            tickBudgetMicros,
            MIN_TICK_BUDGET_MICROS,
            MAX_TICK_BUDGET_MICROS,
            "Plafond dur du temps d'ordonnancement par tick, en microsecondes (1000 = 1 ms).");

        enableLod = configuration.getBoolean(
            "enableLod",
            Configuration.CATEGORY_GENERAL,
            enableLod,
            "Applique les niveaux de simulation FULL/NEAR/DORMANT selon la distance au joueur.");

        lodFullDistance = configuration.getInt(
            "lodFullDistance",
            Configuration.CATEGORY_GENERAL,
            lodFullDistance,
            MIN_LOD_FULL_DISTANCE,
            MAX_LOD_FULL_DISTANCE,
            "Distance en blocs en dessous de laquelle un compagnon simule en FULL.");

        lodNearDistance = configuration.getInt(
            "lodNearDistance",
            Configuration.CATEGORY_GENERAL,
            lodNearDistance,
            MIN_LOD_NEAR_DISTANCE,
            MAX_LOD_NEAR_DISTANCE,
            "Distance en blocs en dessous de laquelle un compagnon simule en NEAR ; au-delà, DORMANT.");
        // Un NEAR plus court que FULL n'a pas de sens : on normalise plutôt que d'échouer.
        lodNearDistance = Math.max(lodNearDistance, lodFullDistance + 1);

        if (configuration.hasChanged()) {
            configuration.save();
        }
    }

    /** Traduit la valeur de configuration en politique typée, sans jamais lever d'exception. */
    public static OwnerOfflinePolicy getOwnerOfflinePolicy() {
        return OwnerOfflinePolicy.fromConfig(ownerOfflinePolicy);
    }
}
