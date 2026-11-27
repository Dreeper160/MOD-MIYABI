# Miyabi Companions — Outils nécessaires

> Phase 0. Aucun outil n'est supposé installé. Cette liste distingue ce qui est **immédiatement nécessaire**, ce qui le sera **plus tard**, ce qui est **optionnel**, et ce dont **vous n'avez pas besoin**.
> Aucune installation n'est à faire maintenant : la Phase 0 est documentaire.

## 1. À installer maintenant (Phase 1)

| Outil | Version recommandée | Obligatoire | Pourquoi | Lien officiel | Alternative libre | Contraintes |
|---|---|---|---|---|---|---|
| **JDK 25** (Eclipse Temurin) | 25 LTS | **Oui** (daemon) — souvent **automatique** | Lance le daemon Gradle 9.7.1. Le template le **pin** dans `gradle/gradle-daemon-jvm.properties` (`toolchainVersion=25` + URLs de téléchargement par plateforme) : Gradle le récupère seul au premier lancement. Gradle 9.7.1 accepte de tourner sur **Java 17 à 27** (Java 25 supporté depuis Gradle 9.1.0) : 25 n'est donc pas une contrainte de Gradle mais du template. **Ne sert pas à exécuter le jeu.** | https://adoptium.net/temurin/releases/?version=25 | OpenJDK 25, Microsoft Build of OpenJDK 25, Zulu 25 | Ne **pas** confondre avec la JVM du jeu ; plusieurs JDK cohabitent sans problème. Hors ligne / pare-feu bloque le téléchargement → installer à la main |
| **JDK 17** (Eclipse Temurin) | 17 LTS | **Oui** (compilation) — souvent **automatique** | **Toolchain de compilation** en mode Jabel : `javac 17` avec `--release 8` (vérifié dans le source de GTNHGradle). Provisé par le résolveur de toolchains (foojay) configuré par le template, sinon à installer | https://adoptium.net/temurin/releases/?version=17 | OpenJDK 17, Zulu 17 | Ne pas le confondre avec la JVM du jeu (8) ni avec le daemon (25). Même réserve hors ligne |
| **JRE/JDK 8** (Eclipse Temurin 8, **64 bits**) | 8u4xx | **Oui** (jeu) | **JVM d'exécution cible** : c'est celle que `runClient`/`runServer` utilisent déjà (lanceur `minecraft.jvmLanguageVersion = 8`, §6.1) et celle de Prism ; seules les tâches `runClient17/21/25` sont en Java moderne | https://adoptium.net/temurin/releases/?version=8 | OpenJDK 8, Zulu 8 | Impérativement **64 bits** ; à installer à la main, c'est la pièce la plus délicate |
| **Git** | 2.4x | **Oui** (exigence du projet) | Historique, commits incrémentaux, revue des diffs | https://git-scm.com/downloads | — | Configurer `user.name` / `user.email` |
| **IDE Java** — IntelliJ IDEA Community | 2025.x | Recommandé (fortement) | Import Gradle, navigation dans les sources décompilées 1.7.10, debug, hotswap | https://www.jetbrains.com/idea/download/ | VS Code + extension Java, Eclipse | Ne pas laisser l'IDE compiler à la place de Gradle (import Gradle obligatoire) |
| **Compte Minecraft (Microsoft)** | — | **Déjà possédé** | Lancer le client et tester en jeu | — | — | **Aucune dépense à prévoir** (compte existant de l'utilisateur). GTNH exige simplement un compte valide |
| **Launcher Prism** | dernière | **Oui** | Installer GTNH **2.9.2 (archive Java 8)** et tester l'intégration réelle (recommandé par le wiki GTNH) | https://prismlauncher.org/download/ | MultiMC | Allouer 4-6 Go de RAM |
| **Client GTNH (Java 8)** | 2.9.2 | **Oui** | Tests en conditions réelles sur la cible | https://www.gtnewhorizons.com/downloads/ (`GT_New_Horizons_2.9.2_Java_8.zip`) | — | Ne **pas** prendre l'archive `Java_17-26` : le pack serveur doit correspondre à la JVM, et le client doit être la même version de pack |

> Le **Gradle wrapper 9.7.1** est fourni dans le `starter.zip` du template GTNH : **ne pas installer Gradle manuellement**.

## 2. Nécessaires plus tard

| Outil | Version | Obligatoire | Pourquoi | Phase | Lien | Alternative libre |
|---|---|---|---|---|---|---|
| **Serveur dédié GTNH (Java 8)** | 2.9.2, `GT_New_Horizons_2.9.2_Server_Java_8.zip` | **Oui** | Tester le multi, le threading réseau, les classes client absentes, et reproduire l'hébergeur Java 8 | **1** (démarrage) puis 4+ | https://www.gtnewhorizons.com/downloads/ | — | Le serveur **ne démarre pas** si l'archive ne correspond pas à la JVM |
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

**Ce qui n'est pas fourni** ❌ : les **animations**. L'onglet « Animate » de Blockbench est utilisable comme outil d'autorité pour concevoir les mouvements, mais l'export d'animation pour entité Java passe par des plugins (GeckoLib, ou « Animated Java » orienté 1.16+) — hors de question ici (aucune dépendance runtime, `COMPATIBILITY.md` §2.3). Nos `AnimationClip` (canaux `partId/axis/keyframes`, durées en ticks) sont donc écrits/convertis à la main ou par un petit convertisseur interne ; c'est un travail de Phase 9.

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
./gradlew runClient                # démarre en Java 8 + LWJGL2 (convention RFG, voir §6.1)
```

### 6.1 Démonstration « daemon 25 + jeu en Java 8 » — tranchée par lecture du code amont

**Verdict : la configuration demandée existe déjà dans le template. Il n'y a aucune tâche Gradle à écrire, et le run de dev est en LWJGL2.** La version précédente de ce document affirmait le contraire (« `runClient` démarre en Java 17 », « GTNHGradle configure LWJGL3 pour le run de dev ») : c'était faux, par confusion entre les tâches de run **modernes** et les tâches de **base**.

**État de la preuve (28 nov. 2026)** : ce dépôt **ne contient encore aucun template cloné** — `git ls-files` renvoie 9 fichiers `.md` + `.gitignore`, sans `build.gradle.kts`, `settings.gradle.kts`, `gradle/`, `gradlew` ni `.gradle/`, la Phase 1 n'ayant pas commencé. Les citations ci-dessous renvoient donc aux **sources amont** (dépôts `ExampleMod1.7.10`, `RetroFuturaGradle`, `GTNHGradle`, branche `master`), **pas à des lignes d'un clone local**. Elles devront être recoupées fichier par fichier — versions de plugin comprises — au moment où le template sera appliqué.

Chaîne de preuve, dans l'ordre de l'appel :

| # | Fait | Source exacte |
|---|---|---|
| 1 | Le lanceur Java des runs est une **convention**, donc surchargeable par `set()` | `RetroFuturaGradle/plugin/src/main/java/com/gtnewhorizons/retrofuturagradle/minecraft/RunMinecraftTask.java`, `setup(Project)` : `getJavaLauncher().convention(mcExt.getToolchainLauncher(project));` |
| 2 | Cette convention demande **Java 8** | `RetroFuturaGradle/.../IMinecraftyExtension.java`, `getToolchainLauncher(Project)` : `spec.getLanguageVersion().set(jvmLanguageVersion)` ; et `applyMinecraftyConventions` : `getJvmLanguageVersion().convention(JavaLanguageVersion.of(8));` (javadoc : « The JVM language version to use for Minecraft (de)compilation tasks. Default is 8. ») |
| 3 | GTNHGradle ne modifie pas cette valeur en mode `jabel` | `GTNHGradle/src/main/java/com/gtnewhorizons/gtnhgradle/modules/ToolchainModule.java` règle `java.getToolchain().getLanguageVersion().set(JavaLanguageVersion.of(javaVersion))` (17) et `jc.getOptions().getRelease().set(8)`, mais ne touche jamais `minecraft.jvmLanguageVersion` ; `ModernJavaModule.java` non plus |
| 4 | Le run de base est en **LWJGL2** | `RunMinecraftTask` constructeur : `getLwjglVersion().convention(2);` ; `IMinecraftyExtension` : `getMainLwjglVersion().convention(2); … finalizeValueOnRead();` ; `setup(Project)` : `classpath(mcTasks.getLwjglConfiguration(getLwjglVersion()))` + natives via `getTaskExtractNatives(...)` |
| 5 | **Seules** les tâches modernes passent en LWJGL3 | `GTNHGradle/.../tasks/RunHotswappableMinecraftTask.java`, constructeur : `this.getLwjglVersion().set(3);` (description : « using modern Java, lwjgl3ify and Hodgepodge ») — classe utilisée uniquement par `runClient17/21/25` et `runServer17/21/25` |
| 6 | Signatures réelles | classe `com.gtnewhorizons.retrofuturagradle.minecraft.RunMinecraftTask extends org.gradle.api.tasks.JavaExec` ; constructeur `@Inject RunMinecraftTask(Distribution side, Gradle gradle)` ; méthode `public void setup(Project project)` ; propriété héritée `JavaExec.getJavaLauncher()` (`Property<JavaLauncher>`) |

Ce que cela donne concrètement :

| Tâche | JVM | LWJGL | Représente la cible Java 8 ? |
|---|---|---|---|
| `runClient` / `runServer` | **Java 8** (convention RFG) | 2 | **Oui** — même couple que le pack Java 8 |
| `runClient17` / `runServer17` | 17 | 3 | Non |
| `runClient21` / `runClient25` | 21 / 25 | 3 | Non |

Le wiki GTNH dit la même chose que le code : « if you want to check whether your changes behave differently on Java 8, switch to the configuration without a Java version in its name » — cette configuration **est** Java 8.

**Aucune ligne de Gradle n'est donc nécessaire.** Si un épinglage explicite devenait utile (plusieurs JDK 8 installés), il se fait sur les tâches existantes, avec les signatures ci-dessus :

```kotlin
val java8 = javaToolchains.launcherFor { languageVersion = JavaLanguageVersion.of(8) }

tasks.named<RunMinecraftTask>("runClient") {
    javaLauncher.set(java8)   // set() explicite : remplace la convention posée par setup()
}
tasks.named<RunMinecraftTask>("runServer") {
    javaLauncher.set(java8)
}
```

**Ce qui reste à prouver au premier lancement** (et rien d'autre) :
1. `java.version = 1.8.0_…` dans le log du client ;
2. idem côté serveur ;
3. le chemin d'un JDK 8 dans la ligne de commande du processus de jeu ;
4. que Gradle trouve bien un JDK 8 (installation locale ou téléchargement automatique).

❓ **Trois limites de cette lecture**, à lever dès que le template est en place :
1. la **version** de GTNHGradle/RFG réellement résolue par le template n'a pas été établie — elle dépend du plugin `com.gtnewhorizons.gtnhsettingsconvention` (`settings.gradle.kts`, version 2.0.33), et un clone pourrait donc exécuter un code différent de celui lu sur `master` ;
2. les **scripts Groovy externes** chargés par blowdryer (`dependencies.gradle` et scripts « standard ») n'ont pas été lus — ce sont les seuls endroits qui pourraient encore modifier ces valeurs ;
3. l'obtention automatique d'un JDK 8 dépend du résolveur de toolchains appliqué par ce même plugin de settings : déduit d'un commentaire de `ToolchainModule`, pas lu ligne à ligne.

**La référence reste le chemin hébergeur**, car un run de dev ne contient pas le pack : la doc GTNH l'écrit noir sur blanc (« A development run contains your mod and its configured dependencies, so it doesn't reproduce the entire GTNH pack »). Pour valider Java 8 dans les conditions réelles : `./gradlew build` → jar dans `mods/` de l'instance Prism Java 8 **et** du serveur `..._Server_Java_8.zip` → lancer.

**Ce qu'il ne faut pas faire.** `forceToolchainVersion = 8` : `ToolchainModule` montre que cela désactive Jabel (`useJabel = mode == JABEL && !forcedToolchain`) et compile avec javac 8, donc sans syntaxe moderne. Et changer `JAVA_HOME` ne change pas la JVM du jeu : les critères de daemon priment pour Gradle, et le lanceur du jeu est un réglage distinct.

Si `./gradlew --version` signale une JVM trop ancienne, définir `JAVA_HOME` sur le JDK 25 (ne pas modifier la toolchain du projet).

## 7. Coût et licences

- Tous les outils **obligatoires** sont **gratuits**. Le compte Minecraft est déjà en votre possession : **aucune dépense** de ce côté. Le seul outil payant potentiel est YourKit, dont la licence open source n'est pas acquise (§3.1).
- Les modèles, textures et sons produits devront être **originaux** ou libres de droits ; les licences des ressources tierces seront documentées dans le `README` du mod.
- **La licence du code reste volontairement non tranchée** (décision de l'utilisateur). Conséquence : aucun fichier `LICENSE` n'est créé et aucune publication Maven/Modrinth n'est faite avant son accord explicite. Les en-têtes de fichiers restent neutres jusque-là.
