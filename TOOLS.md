# Miyabi Companions — Outils nécessaires

> Phase 0. Aucun outil n'est supposé installé. Cette liste distingue ce qui est **immédiatement nécessaire**, ce qui le sera **plus tard**, ce qui est **optionnel**, et ce dont **vous n'avez pas besoin**.
> Aucune installation n'est à faire maintenant : la Phase 0 est documentaire.

## 1. À installer maintenant (Phase 1)

| Outil | Version recommandée | Obligatoire | Pourquoi | Lien officiel | Alternative libre | Contraintes |
|---|---|---|---|---|---|---|
| **JDK 25** (Eclipse Temurin) | 25 LTS | **Oui** (daemon) — souvent **automatique** | Lance le daemon Gradle 9.7.1. Le template le **pin** dans `gradle/gradle-daemon-jvm.properties` (`toolchainVersion=25` + URLs de téléchargement par plateforme) : Gradle le récupère seul au premier lancement. Gradle 9.7.1 accepte de tourner sur **Java 17 à 27** (Java 25 supporté depuis Gradle 9.1.0) : 25 n'est donc pas une contrainte de Gradle mais du template. **Ne sert pas à exécuter le jeu.** | https://adoptium.net/temurin/releases/?version=25 | OpenJDK 25, Microsoft Build of OpenJDK 25, Zulu 25 | Ne **pas** confondre avec la JVM du jeu ; plusieurs JDK cohabitent sans problème. Hors ligne / pare-feu bloque le téléchargement → installer à la main |
| **JDK 17** (Eclipse Temurin) | 17 LTS | **Oui** (compilation) — souvent **automatique** | **Toolchain de compilation** en mode Jabel : `javac 17` avec `--release 8` (vérifié dans le source de GTNHGradle). Provisé par le résolveur de toolchains (foojay) configuré par le template, sinon à installer | https://adoptium.net/temurin/releases/?version=17 | OpenJDK 17, Zulu 17 | Ne pas le confondre avec la JVM du jeu (8) ni avec le daemon (25). Même réserve hors ligne |
| **JRE/JDK 8** (Eclipse Temurin 8, **64 bits**) | 8u4xx | **Oui** (jeu) | **JVM d'exécution cible** : celle de Prism et du serveur. Celle que **demandent** aussi `runClient`/`runServer` (lanceur `jvmLanguageVersion = 8`, vérifié dans le template, §6.1 A) ; seules les tâches `runClient17/21/25` visent Java moderne. Le lancement effectif reste à constater (§6.1 B/C) | https://adoptium.net/temurin/releases/?version=8 | OpenJDK 8, Zulu 8 | Impérativement **64 bits** ; à installer à la main, c'est la pièce la plus délicate |
| **Git** | 2.4x | **Oui** (exigence du projet) | Historique, commits incrémentaux, revue des diffs | https://git-scm.com/downloads | — | Configurer `user.name` / `user.email` |
| **IDE Java** — IntelliJ IDEA Community | 2025.x | Recommandé (fortement) | Import Gradle, navigation dans les sources décompilées 1.7.10, debug, hotswap | https://www.jetbrains.com/idea/download/ | VS Code + extension Java, Eclipse | Ne pas laisser l'IDE compiler à la place de Gradle (import Gradle obligatoire) |
| **Compte Minecraft (Microsoft)** | — | **Déjà possédé** | Lancer le client et tester en jeu | — | — | **Aucune dépense à prévoir** (compte existant de l'utilisateur). GTNH exige simplement un compte valide |
| **Launcher Prism** | dernière | **Oui** | Installer GTNH **2.9.2 (archive Java 8)** et tester l'intégration réelle (recommandé par le wiki GTNH) | https://prismlauncher.org/download/ | MultiMC | Allouer 4-6 Go de RAM |
| **Client GTNH (Java 8)** | 2.9.2 | **Oui** | Tests en conditions réelles sur la cible | https://www.gtnewhorizons.com/downloads/ (`GT_New_Horizons_2.9.2_Java_8.zip`) | — | Ne **pas** prendre l'archive `Java_17-26` : le pack serveur doit correspondre à la JVM, et le client doit être la même version de pack |

> Le **Gradle wrapper 9.7.1** est fourni dans le `starter.zip` du template GTNH : **ne pas installer Gradle manuellement**.

### 1.1 Chaîne Java réellement configurée sur cette machine (28 nov. 2026)

Aucun `java` dans le `PATH` et aucun `JAVA_HOME` global : chaque invocation fixe donc le JDK 25 **en ligne de commande**, sans modifier la configuration système.

| Rôle | Chemin | Version constatée |
|---|---|---|
| Lancement de Gradle (wrapper + daemon) | `%APPDATA%\PrismLauncher\java\java-runtime-epsilon` | **25.0.1** (Microsoft) |
| Toolchain de compilation | `%USERPROFILE%\.gradle\jdks\eclipse_adoptium-17-amd64-windows.2` (téléchargé par foojay) | **17.0.21.1** |
| JVM du jeu (`runClient` / `runServer`, instance Prism) | `C:\Program Files\Eclipse Adoptium\jdk-8.0.512.9-hotspot` | **1.8.0_512** (Temurin, 64 bits) |

Commande type, depuis la racine du projet :

```bash
JAVA_HOME="C:/Users/Ulrich/AppData/Roaming/PrismLauncher/java/java-runtime-epsilon" ./gradlew build
```

**Premier build constaté** : `BUILD SUCCESSFUL in 10m 18s`, jar `build/libs/mymodid-<hash>.jar` (avant renommage) en **bytecode major 52** (`javap -v`). foojay a provisionné **JDK 17.0.21.1** (et 21.0.13.1) dans `~/.gradle/jdks` : aucun JDK 17 n'a été installé manuellement. Le template conserve ses identifiants d'exemple (`com.myname.mymodid`), le renommage étant prévu dans un commit distinct.

> ⚠️ Le chemin du projet contient des espaces (`Projet par défaut`) : ce build a fonctionné, mais c'est un point à surveiller si un plugin futur s'en plaint.

## 2. Nécessaires plus tard

| Outil | Version | Obligatoire | Pourquoi | Phase | Lien | Alternative libre |
|---|---|---|---|---|---|---|
| **`runServer` (serveur de dev du template)** | fourni par GTNHGradle | Recommandé | Smoke test rapide et sans téléchargement : chargement du mod, enregistrement d'entité, classes client absentes, côté `Side.SERVER` | 1 (fin de phase) puis à chaque build | — (tâche Gradle) | — | Headless ; `eula.txt` à accepter une fois ; **ne contient pas le pack GTNH** |
| **Serveur GTNH hébergé (TickHosting)** | 2.9.2 **Java 8** | **Oui** pour le multi réel | Tests à deux joueurs, latence, reconnexion, conditions hébergeur, sans serveur local à maintenir. Accès SFTP ; `mods/` modifiable ; Java 8 sélectionnable | 4+ (phase réseau) | panneau du serveur (`https://tickhosting.com/`) | Serveur dédié local `..._Server_Java_8.zip` en secours | **Version du pack et JVM à vérifier dans le panneau** ; sauvegarder le monde avant chaque déploiement ; backups manuels sur offre gratuite |
| **Blockbench** | dernière | **Oui** (art) | Modélisation 3D. Format **« Modded Entity »** avec le template d'export **« Forge 1.7 - 1.13 »** — voir §2.1 | 9 (final ; possible dès la Phase 1 pour le placeholder) | https://www.blockbench.net/ | — |
| **Éditeur d'image** | — | **Oui** (art) | Textures pixel art 64×64 / 128×128 | 9 | Krita : https://krita.org/ · GIMP : https://www.gimp.org/ | Krita/GIMP/LibreSprite |
| **Éditeur audio** | — | Optionnel | Effets sonores, nettoyage | 9 | https://www.audacityteam.org/ | Audacity |
| **Arguments GC Java 8** | selon l'hébergeur | Recommandé | Java 8 + GC par défaut saccade au-delà de 8 Go ; documenter un jeu d'arguments et demander lesquels sont appliqués côté hébergeur | 1 (info) / 10 (mesure) | https://wiki.gtnewhorizons.com/wiki/Installing_and_Migrating (section « Java Arguments for Java 8 ») | — | Aucune installation ; pure configuration |

### 2.1 Chaîne de modélisation : ce que Blockbench exporte vraiment

Le format compte : **« Java Block/Item »** (`.json`, modèles de blocs/objets, 3×3×3 max, une seule rotation par élément, **pas d'animation**) n'est pas ce qu'il nous faut. Le bon format est **« Modded Entity »** (`.java`), dont le template **« Forge 1.7 - 1.13 »** produit exactement :

```java
public class MonModele extends ModelBase {
    private final ModelRenderer corps;          // un champ par os
    public MonModele() {
        textureWidth = 64; textureHeight = 64;
        corps = new ModelRenderer(this);
        corps.setRotationPoint(0.0F, 24.0F, 0.0F);
        corps.cubeList.add(new ModelBox(corps, 0, 0, -4, -8, -4, 8, 8, 8, 0.0F, false));
    }
    @Override public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) { … }
}
```

**Ce qui est donc compatible** ✅ : la géométrie, c'est-à-dire `ModelBase` + hiérarchie de `ModelRenderer` + `ModelBox`, exactement l'architecture prévue (`ARCHITECTURE.md` §7). L'export est un **point de départ à coller puis adapter** (renommage, `setRotationAngle` en `rotateAngleX/Y/Z`, notre propre `render` pilotée par `AnimationPlayer`), pas un fichier à déposer tel quel.

> **[MISE À JOUR du 3 décembre 2026]** Le paragraphe ci-dessous date du 28 novembre : il décrivait l'hypothèse « système maison uniquement » (Phase 3). Depuis, **GeckoLib Unofficial 1.7.10 a été retenu** (A22), **validé par le spike** (A26 : rendu et animation en jeu) et **intégré au build** (A29–A30). La chaîne de modélisation réelle est décrite dans **`BLOCKBENCH_EXPORT.md`** ; le texte d'origine est conservé tel quel ci-dessous pour l'historique.

**Ce qui n'est pas fourni** ❌ (au 28 nov. 2026) : les **animations**. L'onglet « Animate » de Blockbench est utilisable comme outil d'autorité pour concevoir les mouvements, mais l'export d'animation pour entité Java passe par des plugins (GeckoLib, ou « Animated Java » orienté 1.16+) — hors de question ici (aucune dépendance runtime, `COMPATIBILITY.md` §2.3). Nos `AnimationClip` (canaux `partId/axis/keyframes`, durées en ticks) sont donc écrits/convertis à la main ou par un petit convertisseur interne ; c'est un travail de Phase 9.

**Points à vérifier au premier essai** ❓ (aucun test effectué) : la convention de `rotationPoint` de Blockbench par rapport à notre `ModelRenderer` ; le paramètre `mirror` de `ModelBox` ; la taille de texture ; et le fait que les pivots exportés collent aux proportions chibi (tête ≈ 40 % de la hauteur) prévues dans l'architecture.

## 3. Optionnels (confort / diagnostic)

| Outil | Utilité | Lien | Remarque |
|---|---|---|---|
| **VisualVM** | Profilage CPU/mémoire, fuites | https://visualvm.github.io/ | Se connecte à une **JVM Java 8** (local ou JMX) ; c'est l'outil de profilage de la cible |
| **YourKit Java Profiler** | Profilage avancé, allocations | https://www.yourkit.com/java/profiler/ | Payant par défaut. **Gratuit seulement sous conditions** (voir §3.1) ; non acquis pour ce projet à ce stade |
| ~~**JFR**~~ | **Indisponible sur OpenJDK 8**, la JVM cible (pas de JFR en open source avant Java 11) | — | Utiliser VisualVM ou YourKit sur la JVM Java 8 |
| **GitHub Desktop / Fork / GitKraken** | Interface graphique Git | https://desktop.github.com/ · https://git-fork.com/ | Facultatif |
| **Notepad++ / VS Code** | Lecture de logs, JSON de dialogue | https://notepad-plus-plus.org/ | Facultatif |
| **7-Zip** | Inspecter un jar, comparer des builds | https://www.7-zip.org/ | Facultatif |

### 3.1 YourKit : conditions exactes de la gratuité

La gratuité n'est **ni automatique, ni liée à Java 8** : c'est une licence commerciale accordée sur demande. Conditions vérifiées :

| Condition | Détail |
|---|---|
| Public | Développeurs d'un projet **open source non commercial**, avec une communauté **établie et active** |
| Démarche | Écrire au service commercial (`sales@yourkit.com`) ; ce n'est pas un formulaire instantané |
| Contrepartie | Ajouter une **référence au site de YourKit sur les pages web du projet** |
| Périmètre | Usage pour **ce projet uniquement**, non commercial, sans bénéfice principal pour un tiers (EULA §(g)) |
| Copies | Une copie installée à la fois par clé ; désactivation nécessaire pour changer de machine |

**Conséquence pour Miyabi Companions** : le projet n'a **ni licence tranchée ni page publique** (décision volontairement ouverte, `ARCHITECTURE.md` §10.1). Il n'est donc **pas éligible aujourd'hui**. Prévoir VisualVM (gratuit), qui suffit à la Phase 10 ; envisager YourKit seulement si le profilage devient bloquant, et après publication du projet.

❓ À vérifier le jour venu : la version courante de YourKit doit encore supporter le profilage d'une JVM **8** (cible du projet), et VisualVM récent peut exiger un JDK récent *pour tourner* tout en profilant une JVM 8.

## 4. Vous n'avez PAS besoin d'installer

| Outil | Pourquoi non |
|---|---|
| Gradle | le wrapper 9.7.1 est fourni par le template |
| Forge / Minecraft Forge installer | RetroFuturaGradle télécharge et patche les sources |
| ForgeGradle | remplacé par RFG/GTNHGradle |
| MCP / mappings | configurés par le template (`stable` / `12`) |
| Un JDK 17-26 **pour exécuter le jeu** | la cible d'exécution est Java 8 ; un JDK 25 reste nécessaire pour Gradle (voir §1) |
| Node.js, npm, Bun | le mod est 100 % Java |
| Python | aucun script requis (les scripts utilitaires éventuels seraient en Java/Gradle) |
| Docker | sauf si vous préférez installer GTNH via un conteneur, non nécessaire ici |
| GeckoLib / LLibrary / AnimationAPI | écartés (voir `COMPATIBILITY.md` §2.3) |
| Un LLM ou une clé API | le dialogue fonctionne hors ligne ; l'IA externe est une option désactivée |
| Un serveur web / base de données | hors périmètre |

## 5. Ordre d'installation recommandé (Phase 1)

1. **Trois JDK aux rôles distincts** : **25** (daemon), **17** (toolchain de compilation, `--release 8`), **8 64 bits** (jeu). Les deux premiers sont normalement téléchargés par Gradle lui-même (critères du template + résolveur foojay) : **n'installer à la main que le JDK 8**, et seulement installer 25/17 si le premier `./gradlew` échoue à les obtenir. Vérifier chacun avec son chemin complet : ils ne sont pas interchangeables.
2. **Git** → `git --version`.
3. **IntelliJ IDEA Community** → ouvrir le projet via `build.gradle.kts` (import Gradle, pas « projet Java »).
4. **Prism + client GTNH 2.9.2 (archive Java 8)** → voir la règle d'instance ci-dessous, puis lancer une fois le pack **sans** le mod, sous Java 8, pour vérifier que l'environnement est sain.

### 5.1 Prism : nouvelle instance ou installation existante ?

Cela dépend de **l'archive d'origine** de l'instance existante — c'est le point à ne pas rater :

| Cas | Que faire | Pourquoi |
|---|---|---|
| Instance créée depuis `GT_New_Horizons_2.9.2_Java_8.zip` | **Réutilisable** ; vérifier que l'entrée Java pointe bien sur le JDK/JRE **8 64 bits** | Le modset correspond déjà à la JVM cible |
| Instance créée depuis `GT_New_Horizons_2.9.2_Java_17-26.zip` | **Ne pas** simplement changer la JVM : créer une **nouvelle instance** depuis l'archive Java 8 | La variante 17+ embarque une chaîne (lwjgl3ify, `java9args.txt`) absente de la variante Java 8 : le pack doit correspondre à la JVM |
| Version antérieure (2.8.x ou autre) | Nouvelle instance 2.9.2 Java 8 | La version de pack doit être identique au serveur testé |

**Recommandation** : garder **deux** instances — `GTNH 2.9.2 Java 8` **vierge** (référence de comparaison pour les mesures de performance, `PERFORMANCE.md` §10.2) et une copie de test où l'on dépose le jar du mod dans `mods/`. Ne jamais tester dans l'instance de jeu habituelle : un mod instable peut corrompre un monde existant, et la mesure de référence devient impossible.
5. **Blockbench** (peut attendre la Phase 9, mais utile dès le placeholder).

## 6. Vérifications d'environnement (à exécuter au début de la Phase 1)

```bash
java -version                      # attendu : 25.x (daemon Gradle)
"$JAVA17_HOME/bin/java" -version   # attendu : 17.x  (toolchain de compilation)
"$JAVA8_HOME/bin/java" -version    # attendu : 1.8.0_4xx (JVM du jeu)
git --version
./gradlew --version                # attendu : Gradle 9.7.1, JVM 25
./gradlew tasks --all | grep -i "run"   # lister les tâches de run réellement présentes
./gradlew build                    # attendu : BUILD SUCCESSFUL, jar dans build/libs
javap -v build/libs/*.jar | grep "major"  # attendu : major version 52
./gradlew runClient                # demande Java 8 + LWJGL2 (vérifié dans le template) ; à constater (voir §6.1 B/C)
```

### 6.1 « daemon 25 + jeu en Java 8 » — vérifié dans le template officiel

**Vérifié le 28 novembre 2026** sur une copie temporaire du template officiel, supprimée après lecture (aucun build, aucune installation, aucune tâche Gradle). Trois niveaux, à ne jamais confondre :

- **A. Prouvé par le code lu localement** — fichier + ligne dans le template, dans GTNHGradle 2.0.33 et dans RetroFuturaGradle 2.0.5.
- **B. Ce que la lecture seule ne tranche pas** — précédence des conventions Gradle, disponibilité d'un JDK 8.
- **C. À confirmer par un premier lancement** — `java.version`, chemin du JDK, LWJGL réellement chargée.

Une version antérieure de ce document affirmait que `runClient` démarrait en Java 17 : le code lu montre qu'il s'agissait d'une confusion entre tâches **modernes** et tâches de **base** (A). L'unique incertitude restante sur le choix de la JVM est une question de précédence entre deux conventions Gradle (B.1), pas de configuration.

#### 0. Copie temporaire de référence — vérifiée puis supprimée le 28 novembre 2026

Aucun template n'existe dans le dépôt (9 fichiers : 8 `.md` + `.gitignore`). Une **copie temporaire** a donc été créée **hors du dépôt**, à partir de l'actif de release officiel, puis supprimée une fois l'inspection terminée.

| Élément | Valeur constatée |
|---|---|
| Source | `https://github.com/GTNewHorizons/ExampleMod1.7.10/releases/download/master-packages/starter.zip` (le dépôt lui-même est explicitement à ne pas cloner : « Do not clone or fork this repository ») |
| Taille | 65 526 octets |
| Contenu | 37 entrées, horodatage interne 2026-11-07 |
| Plugins récupérés au tag correspondant | GTNHGradle **2.0.33** (154 964 o), RetroFuturaGradle **2.0.5** (388 133 o), scripts blowdryer tag **0.2.2** (106 557 o) |
| Emplacement | `/tmp/gtnh-template-ref`, hors dépôt, supprimé après lecture |
| Opérations | `unzip`, `cat -n`, `grep -n`, `awk` uniquement — **aucun build, aucune installation, aucune tâche Gradle** |

#### A. Prouvé par le code lu localement (fichier + ligne)

**Template** (copie de `starter.zip`) :

| Fait | Fichier:ligne |
|---|---|
| Version demandée du plugin settings | `settings.gradle.kts:20` → `id("com.gtnewhorizons.gtnhsettingsconvention") version("2.0.33")` |
| Plugin de build (sa version est résolue par le précédent) | `build.gradle.kts:3` → `id("com.gtnewhorizons.gtnhconvention")` |
| Mode de syntaxe | `gradle.properties:47` → `enableModernJavaSyntax = jabel` |
| Cible | `gradle.properties:24` → `minecraftVersion = 1.7.10` ; `:27` → `forgeVersion = 10.13.4.1614` |
| Aucune clé JVM/LWJGL dans le projet | `gradle.properties` : ni `jvmLanguageVersion`, ni `mainLwjglVersion`, ni `gtnhGradleVersion` (seul `forceToolchainVersion` apparaît, commenté, ligne 51) |
| JVM du daemon | `.java-version:1` → `25` ; `gradle/gradle-daemon-jvm.properties:12` → `toolchainVersion=25` |
| Gradle | `gradle/wrapper/gradle-wrapper.properties:3` → `gradle-9.7.1-bin.zip` |

**GTNHGradle 2.0.33** :

| Fait | Fichier:ligne |
|---|---|
| RFG épinglé | `build.gradle.kts:48` → `api(pluginDep("com.gtnewhorizons.retrofuturagradle","2.0.5"))` |
| Toolchain de compilation | `ToolchainModule.java:127` puis `:499-508` → `computeToolchainVersion` : `case JABEL -> 17` |
| Application de la toolchain | `ToolchainModule.java:137-139` → `java.getToolchain().getLanguageVersion().set(JavaLanguageVersion.of(javaVersion))` |
| `--release 8` en mode jabel | `ToolchainModule.java:180-183` |
| **Aucune surcharge du lanceur des runs de base** | `grep -rn 'jvmLanguageVersion'` sur tout le dépôt GTNHGradle : **0 occurrence** |
| Tâches modernes seulement | `ModernJavaModule.java:165-232` → `runClient17/21/25` et `runServer17/21/25`, type `RunHotswappableMinecraftTask` |
| lwjgl3ify isolé des runs de base | `ModernJavaModule.java:123-125` → ajouté à la configuration `java17Dependencies`, jamais à `runtimeClasspath` |
| JVM 25 + LWJGL3 des tâches modernes | `RunHotswappableMinecraftTask.java:65` (`getTargetJvmVersion().convention(25)`), `:67-68` (`getLwjglVersion().set(3)`) |
| Résolveur de toolchains | `GTNHSettingsConventionPlugin.java:42` → `plugins.apply(FoojayToolchainsConventionPlugin.class)` |

**RetroFuturaGradle 2.0.5** :

| Fait | Fichier:ligne |
|---|---|
| Tâches de base enregistrées par RFG | `mcp/MCPTasks.java:580` (`register("runClient", RunMinecraftTask.class, Distribution.CLIENT)`) et `:587` (`task.setup(project)`) ; `:606` et `:608` pour `runServer` |
| LWJGL2 par défaut | `minecraft/RunMinecraftTask.java:98` → `getLwjglVersion().convention(2)` |
| LWJGL hérité de l'extension | `RunMinecraftTask.java:114` → `convention(mcExt.getMainLwjglVersion())` ; `IMinecraftyExtension.java:190-191` → `getMainLwjglVersion().convention(2)` + `finalizeValueOnRead()` |
| Lanceur posé en convention | `RunMinecraftTask.java:120` → `getJavaLauncher().convention(mcExt.getToolchainLauncher(project))` |
| Java 8 par défaut | `IMinecraftyExtension.java:176` → `getJvmLanguageVersion().convention(JavaLanguageVersion.of(8))` |
| Le lanceur consomme cette valeur | `IMinecraftyExtension.java:220-231` → `spec.getLanguageVersion().set(jvmLanguageVersion)` |
| Propriété LWJGL de la tâche | `RunMinecraftTask.java:75` → `public abstract Property<Integer> getLwjglVersion()` |

**Scripts blowdryer (tag 0.2.2)** : seul script présent, `gtnhShared/spotless.gradle`. Le `javaLauncher = project.javaToolchains.launcherFor(project.java17Toolchain)` de `build.gradle:800` appartient à la classe Groovy `RunHotswappableMinecraftTask`, instanciée par `runClient17`/`runServer17` (`:817` et `:828`) ; le template n'applique aucun `apply from` vers ces scripts → **sans effet sur les runs de base**.

**Verdict** : dans le template officiel publié (contenu du 7 novembre 2026 : `gtnhsettingsconvention 2.0.33` → GTNHGradle 2.0.33 → RFG 2.0.5), **`runClient` et `runServer` demandent Java 8 et LWJGL2**. La compilation utilise la toolchain **17** avec `--release 8` ; Java 21/25 et LWJGL3 sont réservés aux tâches `runClient17/21/25` et `runServer17/21/25`.

| Tâche | JVM demandée | LWJGL | Preuve |
|---|---|---|---|
| `runClient` / `runServer` | 8 | 2 | `IMinecraftyExtension.java:176`, `RunMinecraftTask.java:98` et `:120`, `MCPTasks.java:580` et `:606` |
| `runClient17/21/25`, `runServer17/21/25` | 17 / 21 / 25 | 3 | `ModernJavaModule.java:165-232`, `RunHotswappableMinecraftTask.java:65` et `:67-68` |
| Compilation du mod | 17 (`--release 8`) | — | `ToolchainModule.java:127`, `:137-139`, `:180-183` |
| Daemon Gradle | 25 | — | `.java-version:1`, `gradle-daemon-jvm.properties:12` |

#### B. Ce que la lecture seule ne tranche pas

1. **Précédence entre deux conventions Gradle.** RFG pose `javaLauncher` sur Java 8 (`RunMinecraftTask.java:120` → `IMinecraftyExtension.java:176`), mais GTNHGradle règle `java.toolchain` sur 17 (`ToolchainModule.java:137-139`). Laquelle l'emporte à l'exécution est un comportement de Gradle, non une valeur lisible dans ces sources : **à constater au premier lancement** (`java.version`).
2. **Disponibilité d'un JDK 8 sur la machine.** Le résolveur foojay est appliqué (`GTNHSettingsConventionPlugin.java:42`), mais son téléchargement effectif d'un JDK reste une action à autoriser.
3. **Le pack GTNH 2.9.2 lui-même** : hors périmètre de cette vérification, inchangé.

#### Snippet d'épinglage (réintroduit, non compilé)

Écrit contre les signatures réellement lues (`RunMinecraftTask.java:75` pour `getLwjglVersion()`, `:120` pour la convention `javaLauncher`). Il n'est **pas compilé** — aucun build n'a été exécuté — et il ne lève pas l'incertitude B.1, puisqu'il écrit la même propriété : il rend seulement l'intention explicite. Les défauts étant déjà corrects (A), il est facultatif.

```kotlin
import com.gtnewhorizons.retrofuturagradle.minecraft.RunMinecraftTask
import org.gradle.jvm.toolchain.JavaLanguageVersion

// Épingle les runs de base sur Java 8 + LWJGL2 (défauts déjà corrects : voir §6.1 A).
tasks.withType<RunMinecraftTask>().configureEach {
    if (name == "runClient" || name == "runServer") {
        javaLauncher.set(javaToolchains.launcherFor {
            languageVersion.set(JavaLanguageVersion.of(8))
        })
        lwjglVersion.set(2)
    }
}
```

#### C. À confirmer par un premier lancement

1. `java.version = 1.8.0_…` dans le log du client ;
2. idem côté serveur ;
3. le chemin d'un JDK 8 dans la ligne de commande du processus de jeu ;
4. la version de LWJGL effectivement chargée (2 demandée, prouvé en A) ;
5. la découverte effective du JDK 8 par Gradle (local ou téléchargé).

**La référence reste le chemin hébergeur**, car un run de dev ne contient pas le pack : la doc GTNH l'écrit noir sur blanc (« A development run contains your mod and its configured dependencies, so it doesn't reproduce the entire GTNH pack »). Pour valider Java 8 dans les conditions réelles : `./gradlew build` → jar dans `mods/` de l'instance Prism Java 8 **et** du serveur `..._Server_Java_8.zip` → lancer.

**Ce qu'il ne faut pas faire.** `forceToolchainVersion = 8` : `ToolchainModule` montre que cela désactive Jabel (`useJabel = mode == JABEL && !forcedToolchain`) et compile avec javac 8, donc sans syntaxe moderne. Et changer `JAVA_HOME` ne change pas la JVM du jeu : les critères de daemon priment pour Gradle, et le lanceur du jeu est un réglage distinct.

Si `./gradlew --version` signale une JVM trop ancienne, définir `JAVA_HOME` sur le JDK 25 (ne pas modifier la toolchain du projet).

## 7. Coût et licences

- Tous les outils **obligatoires** sont **gratuits**. Le compte Minecraft est déjà en votre possession : **aucune dépense** de ce côté. Le seul outil payant potentiel est YourKit, dont la licence open source n'est pas acquise (§3.1).
- Les modèles, textures et sons produits devront être **originaux** ou libres de droits ; les licences des ressources tierces seront documentées dans le `README` du mod.
- **La licence du code reste volontairement non tranchée** (décision de l'utilisateur). Conséquence : aucun fichier `LICENSE` n'est créé et aucune publication Maven/Modrinth n'est faite avant son accord explicite. Les en-têtes de fichiers restent neutres jusque-là.
