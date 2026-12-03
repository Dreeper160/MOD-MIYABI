# Miyabi Companions — Compatibilité

> Phase 0 — document de recherche et de conception. **Aucun code du mod n'existe encore.**
> Légende : ✅ = vérifié sur une source primaire (lien fourni) · ⚠️ = hypothèse raisonnable, à valider · ❓ = à tester en jeu.

## 1. Environnement cible exact

| Élément | Valeur retenue | Statut | Source |
|---|---|---|---|
| Minecraft | 1.7.10 | ✅ | `gradle.properties` du template GTNH (`minecraftVersion = 1.7.10`) — https://github.com/GTNewHorizons/ExampleMod1.7.10/blob/master/gradle.properties |
| Forge | **10.13.4.1614** | ✅ | Même fichier (`forgeVersion = 10.13.4.1614`) ; le README de GT5-Unofficial indique « Forge versions 1428-1480 are known to break multiplayer. 1614 is recommended » — https://github.com/GTNewHorizons/GT5-Unofficial |
| MCP | canal `stable`, mappings `12` | ✅ | `gradle.properties` du template |
| Pack GTNH visé | **2.9.2** (stable, 26 nov. 2026), **archives Java 8** — cible verrouillée | ✅ | https://www.gtnewhorizons.com/downloads/ · https://www.gtnewhorizons.com/version-history/ |
| Archives 2.9.2 vérifiées | Prism `GT_New_Horizons_2.9.2_Java_8.zip` (738 334 287 o) · serveur `GT_New_Horizons_2.9.2_Server_Java_8.zip` (556 907 689 o) · lanceur vanilla `GT_New_Horizons_2.9.2_Client_Java_8.zip` (736 992 256 o) | ✅ | Requêtes `HEAD` du 27 nov. 2026 sur downloads.gtnewhorizons.com : HTTP 200 + `Content-Length` |
| GT5-Unofficial dans le pack | 5.09.54.265 attesté pour le manifeste **2.9.0** ; version exacte du manifeste **2.9.2** à relever | ⚠️ | README du pack (reflète 2.9.0) ; ❓ à confirmer dans l'archive 2.9.2 |
| GTNHLib dans le pack 2.9.0 | 0.11.54 | ✅ | README du pack, section Modlist |
| JVM du jeu (client) | **Java 8 64 bits** (cible), via l'archive Java 8 dédiée | ✅ | https://wiki.gtnewhorizons.com/wiki/Installing_and_Migrating (section « Prism Launcher or MultiMC with Java 8 ») + archive vérifiée ci-dessus |
| JVM du jeu (serveur dédié) | **Java 8 64 bits** ; le pack **doit** être `..._Server_Java_8.zip` (appariement obligatoire, sinon le serveur ne démarre pas) | ✅ | https://wiki.gtnewhorizons.com/wiki/Server_Setup (« Servers can run either the Java8 or Java17+ build of GTNH » ; « …or it will fail ») |
| JVM du daemon Gradle | **JDK 25** (`.java-version` = `25`) ; Gradle 9 exige ≥ 17 | ✅ | https://raw.githubusercontent.com/GTNewHorizons/ExampleMod1.7.10/master/.java-version · https://docs.gradle.org/current/userguide/compatibility.html |
| Gradle wrapper | 9.7.1 | ✅ | `gradle/wrapper/gradle-wrapper.properties` du template |
| Bytecode produit | **Java 8** (major 52) ; syntaxe Java 9-14 via Jabel | ✅ | `enableModernJavaSyntax = jabel` — commentaire du template : « Jabel syntax-only support, compiles to J8 bytecode » ; https://github.com/bsideup/jabel |
| JDK de compilation (toolchain) | **17** en mode `jabel`, avec `options.release = 8` | ✅ | Source GTNHGradle, `ToolchainModule` : `computeToolchainVersion(jabel) = 17` et `options.release = 8` sur toutes les `JavaCompile` |
| JVM d'exécution | **Java 8** → aucune API post-8 disponible au runtime, même si le bytecode est correct | ✅ | cible verrouillée (§1.1) ; Jabel ne rétroporte que la syntaxe |
| Plugin de build | `com.gtnewhorizons.gtnhconvention` (GTNHGradle, basé sur RetroFuturaGradle) | ✅ | https://github.com/GTNewHorizons/GTNHGradle · https://www.gtnewhorizons.com/GTNH-Dev-Doc/build-tools/understand-the-gtnh-build-system-stack |

**Conséquence importante** : le JDK qui lance Gradle (25) n'est pas celui qui exécute le jeu. La doc GTNH distingue explicitement quatre rôles (wrapper, daemon, toolchain/compilation, JVM Minecraft) — https://www.gtnewhorizons.com/GTNH-Dev-Doc/build-tools/understand-java-and-runtime-selection — et précise : « The daemon pin is not a requirement to run every game instance on Java 25. » Il ne faut donc pas « corriger » un problème de bytecode en changeant JAVA_HOME, ni conclure qu'un build réussi prouve une exécution correcte sur Java 8.

### 1.1 Cible d'exécution verrouillée : GTNH 2.9.2 sur Java 8

Décision de l'utilisateur, imposée par l'hébergeur : **le serveur tourne en Java 8**. Le mod est donc développé, testé et livré pour **GTNH 2.9.2 + JVM Java 8**, client et serveur dédié.

Faits vérifiés :
- GTNH publie **pour 2.9.2** trois archives Java 8 distinctes : Prism/MultiMC (`..._Java_8.zip`), serveur (`..._Server_Java_8.zip`) et lanceur vanilla (`..._Client_Java_8.zip`). ✅ (`HEAD` HTTP 200 + tailles, tableau §1)
- Le wiki serveur est explicite : « Servers can run either the Java8 or Java17+ build of GTNH », et le pack serveur **doit** correspondre à la JVM : « Make sure to pick the .zip file that matches the Java version the server will be running, or it will fail. » ✅
- Les joueurs peuvent utiliser une autre JVM que le serveur (« Players connecting to the server can run either Java8 or Java17+ … it doesn't have to match the server's »), mais **la version du pack doit être identique** partout. ✅

**Environnement serveur de référence (28 nov. 2026)** : le serveur GTNH de l'utilisateur est hébergé chez **TickHosting** (accès SFTP, `mods/` modifiable, version de Java sélectionnable). Il devient l'environnement multijoueur de référence **à condition d'être en GTNH 2.9.2 + Java 8** ; sa version exacte et sa JVM restent à vérifier dans le panneau (§6). Un serveur en 2.9.1, ou en variante `Java_17-26`, ne vaut **pas** validation : il ne sert qu'à des tests de confort. Le pack serveur local `..._Server_Java_8.zip` n'est qu'un secours ; `runServer` (tâche du template, sans pack) reste le garde-fou serveur de la Phase 1.
- Java 8 est **supporté mais non recommandé** par GTNH (« JRE 17+ is strongly recommended ») : l'archive Java 8 est une **variante de modset**, c'est elle qui fait foi pour ce projet, pas l'archive 17-26. ⚠️
- Spécificités Java 8 : pas de `java9args.txt` ni de `lwjgl3ify-forgePatches.jar` (marqueurs de la variante 17+), donc rendu **LWJGL2** ; le wiki signale des saccades au-delà de 8 Go alloués, à cause du GC par défaut. ✅/⚠️

Conséquences pour le projet :
1. **Tous les tests** (client, LAN, serveur dédié) se font sur l'archive Java 8. Un test réussi sur l'archive 17-26 ne vaut **pas** validation.
2. Le mod doit être en **bytecode 8** *et* n'appeler **aucune API Java 9+** : deux conditions distinctes (§2.1).
3. Le budget de performance doit être tenu sur la JVM Java 8, plus lente et moins bien optimisée que 17+ (`PERFORMANCE.md`).
4. La chaîne lwjgl3ify étant absente, le rendu ne doit dépendre d'aucune de ses API.
5. **Trois JDK** cohabitent et ne sont pas interchangeables : 25 (daemon Gradle), 17 (toolchain de compilation, `--release 8`), 8 (JVM du jeu).
6. **Les tâches de base demandent Java 8 + LWJGL2** : vérifié le 28 nov. 2026 dans le template officiel (`gtnhsettingsconvention 2.0.33` → GTNHGradle 2.0.33 → RFG 2.0.5), où `IMinecraftyExtension.java:176` fixe `jvmLanguageVersion` à 8 et `RunMinecraftTask.java:98` la LWJGL à 2 ; seules `runClient17/21/25` passent en Java moderne + LWJGL3. ✅ Reste à constater par un lancement, la précédence entre la convention RFG et la toolchain 17 de GTNHGradle n'étant pas lisible dans les sources (`TOOLS.md` §6.1 B.1, C).

## 2. Contraintes de compatibilité structurantes

### 2.1 Langage et API Java
- **Bytecode cible = Java 8, et JVM d'exécution = Java 8.** Deux règles distinctes : (a) Jabel ne traduit que la **syntaxe** Java 9-14 (`var`, `switch` expressions, etc.) vers du bytecode 52 ; (b) il ne rétroporte **aucune API**. `List.of`, `Map.of`, `Optional.isEmpty`, `String.isBlank`, `StackWalker`, `java.net.http.HttpClient`, `ProcessHandle`… sont interdits et échouent à l'exécution (`NoSuchMethodError` / `NoClassDefFoundError`).
- Parade **déjà en place** : en mode `jabel`, GTNHGradle applique `options.release = 8` à toutes les tâches `JavaCompile` (vérifié dans `ToolchainModule`), exactement ce que recommande Jabel (« Make sure we're not using Java 9+ APIs »). Les API 9+ échouent donc à la compilation. ✅ Reste à le constater sur un build réel (❓).
- **Syntaxe au-delà de Java 14 à éviter** : records, `sealed`, pattern matching, text blocks sortent du périmètre annoncé de Jabel (« use modern Java 9-14 syntax when targeting Java 8 »). ⚠️
- `Optional`, lambdas, streams et `java.util.function` sont disponibles (Java 8). ✅
- Aucune dépendance Kotlin/Scala : GTNH n'embarque pas de runtime Kotlin et l'ajouter alourdirait le pack. ⚠️ (décision de conception)

### 2.2 Environnement Forge 1.7.10
| Point | Fait vérifié | Conséquence pour le mod |
|---|---|---|
| `EntityAITasks` | sélection des tâches 1 tick sur 3 (`tickRate = 3`), `updateTask()` **chaque tick** pour les tâches actives ; conflits via `setMutexBits` (ET binaire) | On ne peut pas « throttler » le coût d'exécution via `EntityAITasks` seul → une couche de décision séparée est nécessaire (voir `PERFORMANCE.md`) |
| `IThreadListener` / `addScheduledTask` | **n'existent pas en 1.7.10** (introduits en 1.8) ; le client possède `Minecraft.func_152344_a(Runnable)` (exécution immédiate si déjà sur le thread client) | Aucun ordonnanceur serveur générique n'est nécessaire : les handlers s'exécutent déjà sur le thread de jeu (ligne suivante) |
| `SimpleNetworkWrapper` | un `FMLProxyPacket` n'a pas de priorité → `NetworkManager.channelRead0` le met en file, et `processReceivedPackets()` le traite depuis la boucle serveur/client : `onMessage` tourne **sur le thread de jeu** | Aucun hand-off à écrire ; valider les données et garder le handler court (voir `NETWORK_DESIGN.md` §5) |
| `DataWatcher` | identifiants ≤ **31**, types byte/short/int/float/String/ItemStack ; non persistant | Ne convient pas au state riche ; réservé à 2-3 valeurs « chaudes » |
| Entités & chunks | au déchargement, les entités sont retirées de `loadedEntityList` et sauvegardées dans le chunk ; **pas de `Entity.onChunkUnload()` en 1.7.10** | Le modèle « profil persistant + entité projection » est obligatoire (voir `ARCHITECTURE.md`) |
| `EntityTrackerEntry` | envoi de position si `ticks % updateFrequency == 0` ; téléport complet si delta > 128/32 blocs ou tous les 400 ticks | `updateFrequency` et `trackingRange` doivent être choisis, pas laissés par défaut |
| `@SideOnly` | annotation de transformation FML, **pas un garde runtime** | Séparation réelle via `@SidedProxy` + classes client isolées |
| Taille des paquets | Forge 1.7.10 découpe les gros paquets **client→serveur** mal / pas du tout (multipart `FML\|MP` documenté surtout en S→C) | Viser ≤ ~32 Ko par message ; découper manuellement. ❓ constante exacte non confirmée |

Sources : javadoc 1.7.10 `EntityAIBase`, `EntityAITasks`, `DataWatcher`, `EntityTrackerEntry` (https://skmedix.github.io/ForgeJavaDocs/javadoc/forge/1.7.10-10.13.4.1614/) ; code 1.7.10 `Chunk`/`World`/`AnvilChunkLoader` ; wiki.vg Forge handshake.

Threading réseau : chaîne vérifiée dans le code 1.7.10 — `NetworkDispatcher`, `FMLProxyPacket`, `SimpleChannelHandlerWrapper` (FML 1.7.10) et `NetworkManager`, `NetworkSystem`, `MinecraftServer`, `Minecraft`, `PlayerControllerMP` (vanilla). Détail, citations et numéros de lignes : `TECHNICAL_RESEARCH.md` §3.2. ⚠️ La page GTNH « Understand client and server boundaries » (https://www.gtnewhorizons.com/GTNH-Dev-Doc/minecraft-forge-internals/understand-client-and-server-boundaries) affirme au contraire que `onMessage` serait appelé « from its network channel » ; cet écart est documenté, pas repris comme un fait.

### 2.3 Rendu et animation
| Technologie | Compatibilité 1.7.10 | Décision |
|---|---|---|
| GeckoLib (officiel) | ❌ pas de support 1.7.10 (le tableau officiel commence à 1.12.2) | **Rejeté** |
| GeckoLib **Unofficial** 1.7.10 | ✅ 1.0.4 (6 oct. 2025, MIT, client **et** serveur, jar 4 238 778 o, 185 k téléchargements) ; **absent de GTNH 2.9.2** ; **serveur dédié vérifié** (charge sans conflit, A23) ; **modèle et animation confirmés en jeu** (3 déc. 2026, A26) ; **16 entités à 242 FPS** (A28) | **[DÉCISION] retenu — spike GO** (A26) ; dépendance Gradle intégrée via CurseMaven, **distribution client + serveur en §3.5** (`P3_DEC_01_DECISION.md` §6.4) |
| LLibrary | ✅ une version 1.7.10 existe (LLibrary 1.5.2) | ❌ rejeté : dépendance runtime supplémentaire imposée au pack, API orientée 1.7.10 ancienne et peu maintenue |
| AnimationAPI | ✅ 1.2.4 pour 1.7.10 | ❌ rejeté (même raison) |
| Tabula (iChun) | ⚠️ page officielle indique 1.8.0 ; compatibilité 1.7.10 non établie | ❌ comme dépendance ; éventuellement comme outil local |
| Blockbench | ✅ template d'export Java « Forge 1.7 - 1.13 » présent dans le dépôt officiel | ✅ **outil de modélisation retenu** |
| `ModelBase` / `ModelRenderer` / `RenderLiving` | ✅ natifs | ✅ **système d'animation maison** (voir `ARCHITECTURE.md` §7) |
| Chaîne LWJGL de la cible | ⚠️ archive Java 8 = **LWJGL2**, sans lwjgl3ify | Ne dépendre d'aucune API propre à lwjgl3ify ; tester le rendu sur le pack Java 8 |

Sources : https://wiki.geckolib.com/docs/geckolib3/ · https://www.curseforge.com/minecraft/mc-mods/llibrary/files/all · https://www.curseforge.com/minecraft/mc-mods/animationapi · https://ichun.me/mods/tabula-minecraft-modeler · https://raw.githubusercontent.com/JannisX11/blockbench/master/js/formats/java/modded_entity.ts

## 3. Dépendances

### 3.1 Obligatoires (fournies par GTNH)
| Dépendance | Version cible | Rôle | Statut |
|---|---|---|---|
| Minecraft Forge | 10.13.4.1614 | socle | ✅ présent dans le pack |
| GTNHLib | 0.11.54 (pack 2.9.0) | **aucune dépendance pour le réseau** ; `compileOnly` uniquement parce que `IGregTechTileEntity` référence des types GTNHLib | ⚠️ compilation seulement, jamais de dépendance dure |
| GT5-Unofficial | 5.09.54.265 (pack 2.9.0) | intégration GregTech | ✅ présent, mais **intégration optionnelle** |

### 3.2 Aucune dépendance runtime ajoutée au pack
Objectif : le mod doit fonctionner **avec un simple Forge 1.7.10**, sans GTNH, sans GT5U, sans GTNHLib. C'est une exigence du cahier des charges (« le noyau doit continuer à fonctionner si une intégration optionnelle est absente »). Cela interdit :
- tout appel direct à une classe GT5U/GTNHLib hors du paquet `integration.*` ;
- tout Mixin/Coremod non nécessaire ;
- tout `shadowImplementation` de librairie.

### 3.3 Intégration GregTech — visibilité des classes
- GT5U est consommé en `compileOnly` (ou `devOnlyNonPublishable` pour les runs locaux) avec le classifier `:dev` : `com.github.GTNewHorizons:GT5-Unofficial:5.09.54.265:dev`. ✅ (pratique confirmée par `dependencies.gradle` de plusieurs mods GTNH, p. ex. Hodgepodge/lwjgl3ify)
- `IGregTechTileEntity` référence des types GTNHLib (`CapabilityProvider`) → GTNHLib doit aussi être présent **à la compilation**, en `compileOnly`, même si l'on n'appelle aucune méthode GTNHLib. ⚠️ à confirmer au premier `compileJava`.
- Le `README`/`GregTechAPI` de GT5U demande de **ne pas inclure les fichiers d'API dans le jar du mod** → jamais de shading, jamais de copie de classes `gregtech.*`. ✅
- Aucune API « stable » séparée n'est publiée : la cible est un **tag GT5U épinglé**, et les signatures doivent être revérifiées à chaque mise à jour du pack. ⚠️

### 3.4 Dépendances et bibliothèques écartées
| Candidat | Raison du rejet |
|---|---|
| GeckoLib (officiel) | incompatible 1.7.10 ; la variante **Unofficial** est retenue et validée par le spike (GO, §2.3 ; distribution §3.5) |
| LLibrary / AnimationAPI | ajoutent une dépendance runtime au pack, pour un besoin couvert par un système maison (~600 lignes) |
| ModularUI / ModularUI2 | utile pour des GUI complexes ; non nécessaire pour une v1 ; ajouterait une dépendance dure |
| Baubles, Curios | hors périmètre (accessoires) |
| Journeymap / Xaero | intégration carte hors périmètre v1 |

### 3.5 GeckoLib Unofficial 1.7.10 — distribution client + serveur

GeckoLib **n'est pas fourni par GTNH 2.9.2** : il doit être installé séparément sur le client **et** sur le serveur. Il **n'est jamais embarqué** dans le jar de Miyabi.

| Élément | Valeur |
|---|---|
| Fichier | `geckolib-unofficial-1.7.10-1.0.4.jar` |
| modid / version interne | `geckolib3` / `v3.0.0-master.25+9af9be15e0` |
| Taille | **4 238 778 octets** (4,04 Mio) |
| sha1 | **`49df2514bc0a58f4e8781d7484730d38615d67ae`** |
| Licence | MIT (Goodbird et contributeurs GeckoLib) |
| Origine | projet CurseForge **989311**, fichier **7074949** — https://github.com/Goodbird-git/Geckolib-Unofficial-1.7.10 |
| Environnement | **client et serveur** (exigé des deux côtés) |

**Côté build (développement)** — une seule ligne dans `dependencies.gradle` :

```gradle
devOnlyNonPublishable(rfg.deobf("curse.maven:geckolib-unofficial-1-7-10-989311:7074949"))
```

- résolu par **CurseMaven**, déjà fourni par GTNHGradle (`includeWellKnownRepositories = true`) → **aucun jar dans `libs/`**, aucun changement de `repositories.gradle` ;
- Gradle vérifie le sha1 et range l'artefact sous `~/.gradle/caches/modules-2/files-2.1/curse.maven/…/49df2514bc0a58f4e8781d7484730d38615d67ae/` ;
- `rfg.deobf` remappe le jar SRG en noms MCP pour la compilation ; `devOnlyNonPublishable` le rend disponible à la compilation et aux `runClient`/`runServer`, sans le publier ni l'embarquer ;
- **vérifié le 3 décembre 2026** : compilation réussie d'une classe important l'API GeckoLib, et `runClient` de dev chargeant `geckolib3` (`run/client/config/geckolib3.cfg` créé, aucune erreur) — voir `RAPPORT.md` A30 ;
- ⚠️ le build dépend alors du **réseau** : hors ligne ou CurseMaven indisponible, la résolution échoue. Repli documenté — déposer le jar dans `libs/` et écrire `devOnlyNonPublishable(rfg.deobf(files("libs/geckolib-unofficial-1.7.10-1.0.4.jar")))`.

**Côté joueur (client)** : copier le jar dans le dossier `mods/` de l'instance — `…/instances/GT New Horizons 2.9.2/.minecraft/mods/`.

**Côté serveur dédié** : copier le **même** jar (mêmes octets) dans le dossier `mods/` du serveur. FML 1.7.10 refuse par défaut la connexion d'un client qui ne possède pas un mod présent côté serveur : une version différente des deux côtés provoque un refus de connexion, pas un simple avertissement.

**Vérifier une installation** :

```bash
sha1sum mods/geckolib-unofficial-1.7.10-1.0.4.jar
# attendu : 49df2514bc0a58f4e8781d7484730d38615d67ae
```

Toute autre valeur signifie que le fichier n'est pas celui validé par le spike.

**Preuve de non-embarquement** (3 déc. 2026) : jar produit `miyabicompanions-1b07957-master+1b079575e0-dirty.jar`, sha1 `29a9c2a181945d6ad0424d4e43bfe45cc8ad30eb` (identique au build précédent la dépendance), 84 entrées, **0 entrée `software/bernie`**, **0 entrée `geckolib`**.

> **[FAIT] Mise à jour du 3 décembre 2026 (addendum A32) :** le jar courant est `miyabicompanions-1b07957-master+1b079575e0-dirty.jar`, **131 630 o**, sha1 `55eb4e9a74c405ec35dcfad41cf6f96ed9f1cffe`, 90 entrées, **0 entrée `software/bernie`** : GeckoLib reste bien non embarqué. En revanche la dépendance devient **obligatoire à l'exécution des deux côtés** : `EntityCompanion` (code commun) implémente `IAnimatable`, donc un serveur dont le `mods/` ne contient pas GeckoLib 1.0.4 échoue au chargement de la classe d'entité (`NoClassDefFoundError`), alors que le jar précédent s'en passait. Le serveur du port 25565 ne contient pas encore ce jar : y installer ce build demande de copier GeckoLib d'abord.

> **[FAIT] Mise à jour du 3 décembre 2026 (addendum A34) :** la dépendance est désormais **déclarée** dans l'annotation `@Mod` — `dependencies = "required-after:geckolib3"` (`MiyabiCompanions.java`, chaîne vérifiée dans le bytecode par `javap -v`). FML affiche donc `Missing mods: geckolib3` au lieu de laisser le mod se charger puis échouer en `NoClassDefFoundError`. Les deux artefacts sont déposés dans **`dist/`** avec leur empreinte sha256 (`miyabicompanions-1b07957.jar`, `geckolib-unofficial-1.7.10-1.0.4.jar`), et la procédure client/serveur est dans **`dist/INSTALLATION.md`**. Le serveur du port 25565 n'a pas encore reçu GeckoLib : il doit être mis à jour avant tout test dédié.

**Interdits** : ne pas ajouter ce jar au pack GTNH 2.9.2 ni modifier les dépendances du pack (AGENTS §11) ; ne pas republier le jar sous une autre version. La distribution se fait par dépôt manuel dans `mods/`, côté client et côté serveur.

## 4. Incompatibilités et pièges connus

1. **Perte d'entité au déchargement de chunk** : une entité sortie de `entityLists` (téléportation lointaine, vitesse > 32 blocs/tick, piston) n'est plus sauvegardée et **disparaît** au rechargement. → toujours déplacer une compagnon par `setPosition` + tick normal, jamais par téléportation brutale hors simulation ; le profil persistant rend de toute façon la perte non destructive. ✅ (comportement 1.7.10 documenté + bug MC-108469)
2. **Pas de hook de déchargement d'entité** : seul `ChunkEvent.Unload` (+ parcours de `chunk.entityLists`) permet d'observer le départ. ✅
3. **`getBlock`/`getTileEntity` peuvent charger un chunk** ; pour un test « sans chargement », utiliser `world.blockExists(x, y, z)` (coordonnées bloc) ou `chunkExists(x >> 4, z >> 4)`. ✅ Doc GTNH « Work safely across chunk boundaries ».
4. **Force-loading de chunks** : `ForgeChunkManager` le permet, mais 16 compagnons × tickets = catastrophe de TPS/RAM. → **retiré de la v1** (décision de l'utilisateur, 27 nov. 2026) : aucun appel à `ForgeChunkManager`, aucune clé de configuration. ✅ (API confirmée, volontairement non utilisée)
5. **GTNH est un pack lourd** : toute boucle par tick sur N compagnons s'ajoute à un serveur déjà chargé (Hodgepodge, mods de perf, etc.). Le budget CPU doit être conçu dès le départ.
6. **Multiplayer / GT5U** : Forge 1428-1480 cassent le multi d'après GT5U ; rester sur 1614. ✅
7. **`world.isRemote` et `FMLCommonHandler.getEffectiveSide()`** : ce dernier déduit le côté du nom du thread ; il ne remplace pas le côté logique du monde et ne doit jamais autoriser une action autoritative. ✅
8. **Mixin/AT** : à éviter en v1. Si un AT devient indispensable (accès à un champ protégé de `EntityLiving`), le déclarer dans `META-INF/*_at.cfg` via `accessTransformersFile`. ✅ (support documenté par le template)

## 5. Matrice de compatibilité fonctionnelle (cible)

| Fonction | Forge seul | GTNH sans GT5U | GTNH + GT5U |
|---|---|---|---|
| Compagnons, besoins, IA, dialogue local | ✅ | ✅ | ✅ |
| Persistance, limits, réseau | ✅ | ✅ | ✅ |
| Rendu/modèles/animations | ✅ | ✅ | ✅ |
| Professions Minecraft (farm, mine, logistique simple) | ✅ | ✅ | ✅ |
| Monitoring machines GT / transfert vers hatches | ❌ | ❌ | ✅ (module `integration.gt`) |
| Dialogue IA externe (option) | ⚠️ opt-in serveur | ⚠️ opt-in | ⚠️ opt-in |

## 6. Points restant à vérifier (❓)

1. Taille maximale réelle d'un `FMLProxyPacket` en 1.7.10 (constante non présente dans le javadoc 1.7.10).
2. Valeurs par défaut de `forgeChunkLoading.cfg` en 1.7.10 (nom de fichier exact et quotas).
3. Signatures exactes d'état machine dans le tag GT5U 5.09.54.265 (`getMetaTileEntity()`, état actif, progression) — à relever dans les sources du tag, pas sur `master`.
4. Comportement de GTNH 2.9 vis-à-vis d'un mod qui déclare `required-after:gregtech` (chargement, ordre, messages de log).
5. Coût réel du rendu de 16 modèles chibi à ~48 boîtes chacun sur un client GTNH 2.9.2 Java 8 (mesure nécessaire, pas d'estimation présentée comme fait).
6. Version exacte de GT5-Unofficial et de GTNHLib dans le manifeste **2.9.2** (le README du dépôt reflète 2.9.0).
7. Nom exact des tâches de run Java 8 générées par GTNHGradle (`runClient`/`runServer` « sans version », ou variante explicite) et nécessité d'un JDK 8 déclaré dans les toolchains.
8. ~~Efficacité de la garde `options.release = 8`~~ **Résolu** : elle est appliquée par GTNHGradle en mode Jabel (source `ToolchainModule`). Reste à la constater sur un build réel.
9. Composition exacte du modset de l'archive Java 8 (mods de rendu, versions) : elle peut différer de l'archive 17-26.

## 7. Sources principales

- Template GTNH : https://github.com/GTNewHorizons/ExampleMod1.7.10
- GTNHGradle : https://github.com/GTNewHorizons/GTNHGradle
- Doc dev GTNH : https://www.gtnewhorizons.com/GTNH-Dev-Doc/
- Javadoc Forge 1.7.10 : https://skmedix.github.io/ForgeJavaDocs/javadoc/forge/1.7.10-10.13.4.1614/
- GT5-Unofficial : https://github.com/GTNewHorizons/GT5-Unofficial
- GTNHLib : https://github.com/GTNewHorizons/GTNHLib
- Téléchargements GTNH (archives Java 8 2.9.2) : https://www.gtnewhorizons.com/downloads/ · https://www.gtnewhorizons.com/version-history/
- Wiki GTNH (installation, serveur) : https://wiki.gtnewhorizons.com/wiki/Installing_and_Migrating · https://wiki.gtnewhorizons.com/wiki/Server_Setup
- Jabel (syntaxe Java 9-14 vers bytecode 8, `options.release = 8`) : https://github.com/bsideup/jabel
