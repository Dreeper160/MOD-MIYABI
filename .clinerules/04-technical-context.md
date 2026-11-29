# 04 — Contexte technique permanent

Ce fichier fixe les faits que Cline ne rediscute pas et les contraintes qu'il doit vérifier. Tout ce qui n'y figure pas doit être vérifié dans le dépôt ou dans les sources réelles avant d'être affirmé.

## 1. Cible d'exécution

| Élément | Valeur | Nature |
|---|---|---|
| Minecraft | **1.7.10** | contrainte |
| Forge | **10.13.4.1614** | contrainte (versions 1428–1480 connues comme cassant le multijoueur) |
| Modpack cible | **GT New Horizons 2.9.2**, variante **Java 8** | contrainte verrouillée |
| JVM du jeu | **Java 8** (client et serveur dédié) | contrainte d'hébergement |
| Bytecode produit | **Java 8** (major 52) | contrainte |
| Syntaxe source | Java 9–14 via **Jabel** (syntaxe seulement) | outil |
| Toolchain de compilation | JDK 17 avec `options.release = 8` | outil |
| Daemon Gradle | JDK 25 | outil |
| LWJGL | **2.x** (pas de chaîne lwjgl3ify dans la variante Java 8) | contrainte |
| Build | GTNHGradle / RetroFuturaGradle, plugin `com.gtnewhorizons.gtnhconvention` | outil |
| Mappings | MCP canal `stable`, mappings `12` | outil |

### Conséquences que Cline doit contrôler

1. **Bytecode 8 et API Java 8 sont deux conditions distinctes.** Jabel traduit la syntaxe, il ne rétroporte aucune API. Toute utilisation de `List.of`, `Map.of`, `Set.of`, `Optional.isEmpty`, `String.isBlank`, `String.strip`, `StackWalker`, `java.net.http.*`, `ProcessHandle`, `var` en champ, `record`, `sealed`, *text block*, *pattern matching* est une anomalie : elle compile ou non, mais échoue à l'exécution sur Java 8.
2. **Trois JDK, trois rôles.** Ne jamais conclure qu'un problème d'exécution se règle en changeant `JAVA_HOME` : le JDK du daemon n'est pas celui du jeu.
3. **Aucune dépendance runtime nouvelle dans le pack.** Une bibliothèque absente de l'archive Java 8 de GTNH 2.9.2 est une dépendance interdite, même disponible sur Maven.
4. **Aucune dépendance à la chaîne lwjgl3ify** : ni `java9args.txt`, ni `lwjgl3ify-forgePatches.jar`, ni API LWJGL3.
5. **Aucun changement de version** (Java, Forge, Gradle, MCP, dépendances) n'est une correction acceptable : c'est une décision utilisateur.

## 2. API réelles de la plateforme — pièges vérifiés

| Point | Fait établi | Conséquence pour la revue |
|---|---|---|
| `EntityAITasks` | sélection des tâches tous les 3 ticks (`tickRate = 3`), `updateTask()` chaque tick pour les tâches actives ; conflits par `setMutexBits` | on ne peut pas réguler le coût d'exécution par `EntityAITasks` seul ; une couche de décision séparée est nécessaire |
| `IThreadListener` / `addScheduledTask` | **absents en 1.7.10** (introduits en 1.8) | toute utilisation est un BUG de compilation ou une confusion de version |
| Threading réseau | les handlers `IMessage` s'exécutent déjà sur le thread de jeu (file de `NetworkManager`, `processReceivedPackets()`) | un hand-off supplémentaire est inutile ; un traitement long dans le handler est un défaut de performance |
| `DataWatcher` | identifiants ≤ 31, types byte/short/int/float/String/ItemStack, non persistant | impropre à un état riche ; réservé à quelques valeurs « chaudes » |
| Déchargement de chunk | les entités quittent `loadedEntityList` et sont sauvegardées dans le chunk ; **pas de `Entity.onChunkUnload()`** en 1.7.10 | impose le modèle « profil persistant + entité projection » |
| `SimpleNetworkWrapper` | un `FMLProxyPacket` n'a pas de priorité ; traitement dans la boucle de jeu | valider les données et garder le handler court |
| Accès au monde | `world.blockExists(x,y,z)` avant `getBlock` / `getTileEntity` sur un chunk non chargé | tout accès non gardé est au moins un RISQUE ÉLEVÉE |
| GT5-Unofficial / GTNHLib | versions exactes du manifeste 2.9.2 à relever ; l'intégration est optionnelle et confinée | ne jamais supposer une signature d'API GT sans l'avoir lue |

## 3. Architecture obligatoire

**Server-authoritative.** Le mod doit fonctionner en **solo, en LAN et sur serveur dédié**, dans les trois cas avec le même code serveur comme seule autorité.

Répartition non négociable :

- **Serveur** : besoins, émotions, personnalité, mémoire, relations, IA, tâches, progression, persistance, propriété, permissions, interactions avec le monde, spawn et destruction d'entités.
- **Client** : rendu, modèles, animations, sons, interface, bulles de dialogue, cache d'affichage. Jamais d'état autoritatif.
- **Commun** : aucun import de classe client ; aucune classe client chargeable sur un serveur dédié.

Règles vérifiables :

1. **Validation stricte des paquets.** Toute donnée venue du client est non fiable : type, longueur de chaîne, taille de liste, index d'énumération, UUID, propriété, distance, dimension, fréquence. Bornes vérifiées **avant** allocation. Un paquet invalide est rejeté silencieusement avec compteur de diagnostic — jamais d'exception non gérée, jamais de kick abusif.
2. **Confidentialité à l'émission.** Aucune donnée de niveau « propriétaire » ou « interne » n'est envoyée à un non-propriétaire, dans aucun paquet.
3. **Cycle de vie fiable.** Création, revendication, adoption, doublon, déchargement, changement de dimension, déconnexion, reconnexion, redémarrage, mort, suppression : chaque transition est décidée côté serveur et ne doit **ni dupliquer ni perdre** un profil.
4. **Un profil, une entité vivante par dimension.** Une entité sans revendication n'est pas vivante pour le mod. Une seconde instance se détruit sans fusion de NBT.
5. **Aucun tick sur chunk déchargé.** Seul un rattrapage borné s'exécute au retour.
6. **Persistance différée.** Tout changement d'état persistant marque le monde `dirty` ; jamais d'écriture disque par tick.
7. **Aucune référence Java à une entité au-delà de son cycle de vie** : les références sont re-résolues par identifiant.
8. **Plusieurs compagnons par joueur** doivent rester utilisables ; aucune affirmation de performance sans mesure réelle.
9. **Respect de la progression GTNH** : le mod ne doit ni fournir un contournement de progression, ni dépendre d'un contenu que le joueur n'a pas encore atteint.
10. **Aucun appel réseau sortant non décidé** : pas d'IA externe, pas de télémétrie, pas de service tiers par défaut.

Toute dérogation à ces règles est une anomalie **au minimum ÉLEVÉE**, sauf décision utilisateur explicite et documentée, qui devient alors un RISQUE documenté et non un BUG.

## 4. Découpage des modules et frontières de dépendance

Règles à vérifier dans les imports réels :

- `...data` ne connaît ni le monde ni `net.minecraft.entity` ;
- `...sim` connaît `...data` et une abstraction de vue du monde, pas le client ni le réseau concret ;
- `...entity` dépend de `...data`, `...sim`, `...ai`, `...network` ;
- `...client` peut dépendre de tout ; **personne ne dépend de `...client`** ;
- seuls les paquets `...integration.gregtech` contiennent `import gregtech.*` ou `import com.gtnewhorizon.gtnhlib.*` ;
- les signatures publiques de `...integration` n'exposent aucun type GregTech.

Une violation est au minimum ÉLEVÉE si elle expose une classe client au serveur ou fait fuiter GregTech hors de son adaptateur.

## 5. Ce qui fait foi

Pour constater l'**état du code** : les fichiers du dépôt. Pour constater l'**intention** : `ARCHITECTURE.md`, `NETWORK_DESIGN.md`, `TECHNICAL_RESEARCH.md`, `COMPATIBILITY.md`, `PERFORMANCE.md`, `RISKS.md`, `ROADMAP.md`, `TOOLS.md`. Pour constater l'**historique déclaré** : `RAPPORT.md`.

Aucun de ces documents ne prouve qu'une fonctionnalité est implémentée. Un document qui décrit une intention non codée n'est pas un bug du code : c'est un écart à signaler, classé INFORMATION ou SUSPECT selon qu'il trompe ou non un lecteur sur l'état réel.

## 6. Vérification obligatoire des API — interdiction d'inventer

Avant d'affirmer qu'une méthode, une classe, un champ, une constante, une dépendance ou une capacité existe :

1. **Chercher l'usage réel** dans `src/` et dans les jars décompilés ou les sources du projet.
2. **Vérifier la signature** dans la source de la bibliothèque concernée (Forge 1.7.10, MCP, GT5U, GTNHLib, Bibliotheca si présente).
3. **Distinguer** les trois cas : présent et utilisable · présent mais réservé à un autre côté · absent.
4. **Si la vérification est impossible**, écrire explicitement **[NON VÉRIFIÉ]** et formuler l'anomalie comme SUSPECT, avec l'investigation qui permettrait de trancher.

Interdits :

- citer une méthode « probablement présente » comme si elle l'était ;
- proposer une correction qui repose sur une API non vérifiée ;
- affirmer qu'une API « existe depuis toujours » ou « fonctionne comme en 1.12 » ;
- extrapoler depuis une autre version de Minecraft, de Forge ou de Java ;
- inventer un nom de classe, de paquet, de dépendance ou de fichier de configuration.

Une recommandation qui ne peut pas être vérifiée doit être présentée comme telle, avec sa dépendance à une vérification préalable.
