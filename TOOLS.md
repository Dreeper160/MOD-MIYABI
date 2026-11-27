# Miyabi Companions — Outils nécessaires

> Phase 0. Aucun outil n'est supposé installé. Cette liste distingue ce qui est **immédiatement nécessaire**, ce qui le sera **plus tard**, ce qui est **optionnel**, et ce dont **vous n'avez pas besoin**.
> Aucune installation n'est à faire maintenant : la Phase 0 est documentaire.

## 1. À installer maintenant (Phase 1)

| Outil | Version recommandée | Obligatoire | Pourquoi | Lien officiel | Alternative libre | Contraintes |
|---|---|---|---|---|---|---|
| **JDK 25** (Eclipse Temurin) | 25 LTS | **Oui** (build) | Lance le daemon Gradle 9.7.1 (Gradle 9 exige ≥ 17). **Ne sert pas à exécuter le jeu.** | https://adoptium.net/temurin/releases/?version=25 | OpenJDK 25 d'Oracle, Microsoft Build of OpenJDK 25, Zulu 25 | Ne **pas** confondre avec la JVM du jeu ; plusieurs JDK cohabitent sans problème |
| **JRE/JDK 8** (Eclipse Temurin 8, **64 bits**) | 8u4xx | **Oui** (jeu) | **JVM d'exécution cible** : lance `runClient`/`runServer` en Java 8 et reproduit exactement l'hébergeur | https://adoptium.net/temurin/releases/?version=8 | OpenJDK 8, Zulu 8 | Impérativement **64 bits** ; ne pas utiliser une 32 bits |
| **Git** | 2.4x | **Oui** (exigence du projet) | Historique, commits incrémentaux, revue des diffs | https://git-scm.com/downloads | — | Configurer `user.name` / `user.email` |
| **IDE Java** — IntelliJ IDEA Community | 2025.x | Recommandé (fortement) | Import Gradle, navigation dans les sources décompilées 1.7.10, debug, hotswap | https://www.jetbrains.com/idea/download/ | VS Code + extension Java, Eclipse | Ne pas laisser l'IDE compiler à la place de Gradle (import Gradle obligatoire) |
| **Compte Minecraft (Microsoft)** | — | **Oui** | Lancer le client et tester en jeu | https://www.minecraft.net/ | — | GTNH exige un compte valide |
| **Launcher Prism** | dernière | **Oui** | Installer GTNH **2.9.2 (archive Java 8)** et tester l'intégration réelle (recommandé par le wiki GTNH) | https://prismlauncher.org/download/ | MultiMC | Allouer 4-6 Go de RAM |
| **Client GTNH (Java 8)** | 2.9.2 | **Oui** | Tests en conditions réelles sur la cible | https://www.gtnewhorizons.com/downloads/ (`GT_New_Horizons_2.9.2_Java_8.zip`) | — | Ne **pas** prendre l'archive `Java_17-26` : le pack serveur doit correspondre à la JVM, et le client doit être la même version de pack |

> Le **Gradle wrapper 9.7.1** est fourni dans le `starter.zip` du template GTNH : **ne pas installer Gradle manuellement**.

## 2. Nécessaires plus tard

| Outil | Version | Obligatoire | Pourquoi | Phase | Lien | Alternative libre |
|---|---|---|---|---|---|---|
| **Serveur dédié GTNH (Java 8)** | 2.9.2, `GT_New_Horizons_2.9.2_Server_Java_8.zip` | **Oui** | Tester le multi, le threading réseau, les classes client absentes, et reproduire l'hébergeur Java 8 | **1** (démarrage) puis 4+ | https://www.gtnewhorizons.com/downloads/ | — | Le serveur **ne démarre pas** si l'archive ne correspond pas à la JVM |
| **Blockbench** | dernière | **Oui** (art) | Modélisation 3D, export Java « Forge 1.7 - 1.13 » | 1 (placeholder) / 9 (final) | https://www.blockbench.net/ | — |
| **Éditeur d'image** | — | **Oui** (art) | Textures pixel art 64×64 / 128×128 | 9 | Krita : https://krita.org/ · GIMP : https://www.gimp.org/ | Krita/GIMP/LibreSprite |
| **Éditeur audio** | — | Optionnel | Effets sonores, nettoyage | 9 | https://www.audacityteam.org/ | Audacity |
| **Arguments GC Java 8** | selon l'hébergeur | Recommandé | Java 8 + GC par défaut saccade au-delà de 8 Go ; documenter un jeu d'arguments et demander lesquels sont appliqués côté hébergeur | 1 (info) / 10 (mesure) | https://wiki.gtnewhorizons.com/wiki/Installing_and_Migrating (section « Java Arguments for Java 8 ») | — | Aucune installation ; pure configuration |

## 3. Optionnels (confort / diagnostic)

| Outil | Utilité | Lien | Remarque |
|---|---|---|---|
| **VisualVM** | Profilage CPU/mémoire, fuites | https://visualvm.github.io/ | Se connecte à une **JVM Java 8** (local ou JMX) ; c'est l'outil de profilage de la cible |
| **YourKit Java Profiler** | Profilage avancé, allocations | https://www.yourkit.com/java/profiler/ | Payant, **gratuit pour l'open source** ; mentionné par GTNH |
| ~~**JFR**~~ | **Indisponible sur OpenJDK 8**, la JVM cible (pas de JFR en open source avant Java 11) | — | Utiliser VisualVM ou YourKit sur la JVM Java 8 |
| **GitHub Desktop / Fork / GitKraken** | Interface graphique Git | https://desktop.github.com/ · https://git-fork.com/ | Facultatif |
| **Notepad++ / VS Code** | Lecture de logs, JSON de dialogue | https://notepad-plus-plus.org/ | Facultatif |
| **7-Zip** | Inspecter un jar, comparer des builds | https://www.7-zip.org/ | Facultatif |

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

1. **JDK 25** (pour Gradle) **et JRE/JDK 8 64 bits** (pour le jeu) — deux installations distinctes ; `java -version` doit afficher `25` pour le premier, `1.8.0_4xx` pour le second.
2. **Git** → `git --version`.
3. **IntelliJ IDEA Community** → ouvrir le projet via `build.gradle.kts` (import Gradle, pas « projet Java »).
4. **Prism + client GTNH 2.9.2 (archive Java 8)** → lancer une fois le pack **sans** le mod, sous Java 8, pour vérifier que l'environnement est sain.
5. **Blockbench** (peut attendre la Phase 9, mais utile dès le placeholder).

## 6. Vérifications d'environnement (à exécuter au début de la Phase 1)

```bash
java -version                      # attendu : 25.x (daemon Gradle)
"$JAVA8_HOME/bin/java" -version    # attendu : 1.8.0_4xx (JVM du jeu)
git --version
./gradlew --version                # attendu : Gradle 9.7.1, JVM 25
./gradlew build                    # attendu : BUILD SUCCESSFUL, jar dans build/libs
./gradlew runClient                # doit démarrer le jeu sur Java 8 (configuration sans « Java 25 » dans le nom)
```

Si `./gradlew --version` signale une JVM trop ancienne, définir `JAVA_HOME` sur le JDK 25 (ne pas modifier la toolchain du projet). Si le jeu démarre sur Java 25, la configuration de run choisie n'est pas la bonne : vérifier le log de démarrage (`java.version`) avant tout autre diagnostic.

## 7. Coût et licences

- Tous les outils **obligatoires** listés ci-dessus sont gratuits, sauf le compte Minecraft (achat unique) et un éventuel YourKit.
- Les modèles, textures et sons produits devront être **originaux** ou libres de droits ; les licences des ressources tierces seront documentées dans le `README` du mod.
- La licence du code reste à décider avec vous (voir question en fin de Phase 0).
