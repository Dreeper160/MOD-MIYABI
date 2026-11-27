# Miyabi Companions — Compatibilité

> Phase 0 — document de recherche et de conception. **Aucun code du mod n'existe encore.**
> Légende : ✅ = vérifié sur une source primaire (lien fourni) · ⚠️ = hypothèse raisonnable, à valider · ❓ = à tester en jeu.

## 1. Environnement cible exact

| Élément | Valeur retenue | Statut | Source |
|---|---|---|---|
| Minecraft | 1.7.10 | ✅ | `gradle.properties` du template GTNH (`minecraftVersion = 1.7.10`) — https://github.com/GTNewHorizons/ExampleMod1.7.10/blob/master/gradle.properties |
| Forge | **10.13.4.1614** | ✅ | Même fichier (`forgeVersion = 10.13.4.1614`) ; le README de GT5-Unofficial indique « Forge versions 1428-1480 are known to break multiplayer. 1614 is recommended » — https://github.com/GTNewHorizons/GT5-Unofficial |
| MCP | canal `stable`, mappings `12` | ✅ | `gradle.properties` du template |
| Pack GTNH visé | **2.9.x** (dernière release publiée : 2.9.2, 26 nov. 2026) | ✅ | https://www.curseforge.com/minecraft/modpacks/gt-new-horizons · https://github.com/GTNewHorizons/GT-New-Horizons-Modpack |
| GT5-Unofficial dans le pack 2.9.0 | 5.09.54.265 | ✅ | README du pack, section Modlist |
| GTNHLib dans le pack 2.9.0 | 0.11.54 | ✅ | README du pack, section Modlist |
| JVM du jeu (client) | Java 25 pour GTNH 2.8+ ; Java 17-21 pour les versions antérieures | ✅ | https://wiki.gtnewhorizons.com/wiki/Installing_and_Migrating |
| JVM du jeu (serveur dédié) | Java 17-26 (archives « Java 17-26 ») ou Java 8 | ✅ | https://wiki.gtnewhorizons.com/wiki/Server_Setup · https://www.curseforge.com/minecraft/modpacks/gt-new-horizons (fichier `GT_New_Horizons_2.9.2_Server_Java_17-26.zip`) |
| JVM du daemon Gradle | **JDK 25** (`.java-version` = `25`) ; Gradle 9 exige ≥ 17 | ✅ | https://raw.githubusercontent.com/GTNewHorizons/ExampleMod1.7.10/master/.java-version · https://docs.gradle.org/current/userguide/compatibility.html |
| Gradle wrapper | 9.7.1 | ✅ | `gradle/wrapper/gradle-wrapper.properties` du template |
| Bytecode produit | **Java 8** (syntaxe moderne via Jabel) | ✅ | `enableModernJavaSyntax = jabel` — commentaire du template : « Jabel syntax-only support, compiles to J8 bytecode » |
| Plugin de build | `com.gtnewhorizons.gtnhconvention` (GTNHGradle, basé sur RetroFuturaGradle) | ✅ | https://github.com/GTNewHorizons/GTNHGradle · https://www.gtnewhorizons.com/GTNH-Dev-Doc/build-tools/understand-the-gtnh-build-system-stack |

**Conséquence importante** : le JDK qui lance Gradle (25) n'est pas celui qui exécute le jeu. La doc GTNH distingue explicitement quatre rôles (wrapper, daemon, toolchain/compilation, JVM Minecraft) — https://www.gtnewhorizons.com/GTNH-Dev-Doc/build-tools/understand-java-and-runtime-selection. Il ne faut donc pas « corriger » un problème de bytecode en changeant JAVA_HOME.

## 2. Contraintes de compatibilité structurantes

### 2.1 Langage et API Java
- Le bytecode cible est **Java 8** : pas de `record`, `sealed`, `switch` sur patterns *à l'exécution* sans Jabel (Jabel ne traduit que la **syntaxe**, pas les **API**). Toute API post-Java 8 (`List.of`, `Optional.isEmpty`, `Map.of`, `var` hors syntaxe, streams parallèles récents) est interdite. ⚠️ Règle d'équipe proposée : n'utiliser que des API Java 8, vérifiées à la compilation.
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
| GeckoLib | ❌ pas de support 1.7.10 (le tableau officiel commence à 1.12.2) | **Rejeté** |
| LLibrary | ✅ une version 1.7.10 existe (LLibrary 1.5.2) | ❌ rejeté : dépendance runtime supplémentaire imposée au pack, API orientée 1.7.10 ancienne et peu maintenue |
| AnimationAPI | ✅ 1.2.4 pour 1.7.10 | ❌ rejeté (même raison) |
| Tabula (iChun) | ⚠️ page officielle indique 1.8.0 ; compatibilité 1.7.10 non établie | ❌ comme dépendance ; éventuellement comme outil local |
| Blockbench | ✅ template d'export Java « Forge 1.7 - 1.13 » présent dans le dépôt officiel | ✅ **outil de modélisation retenu** |
| `ModelBase` / `ModelRenderer` / `RenderLiving` | ✅ natifs | ✅ **système d'animation maison** (voir `ARCHITECTURE.md` §7) |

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
| GeckoLib | incompatible 1.7.10 |
| LLibrary / AnimationAPI | ajoutent une dépendance runtime au pack, pour un besoin couvert par un système maison (~600 lignes) |
| ModularUI / ModularUI2 | utile pour des GUI complexes ; non nécessaire pour une v1 ; ajouterait une dépendance dure |
| Baubles, Curios | hors périmètre (accessoires) |
| Journeymap / Xaero | intégration carte hors périmètre v1 |

## 4. Incompatibilités et pièges connus

1. **Perte d'entité au déchargement de chunk** : une entité sortie de `entityLists` (téléportation lointaine, vitesse > 32 blocs/tick, piston) n'est plus sauvegardée et **disparaît** au rechargement. → toujours déplacer une compagnon par `setPosition` + tick normal, jamais par téléportation brutale hors simulation ; le profil persistant rend de toute façon la perte non destructive. ✅ (comportement 1.7.10 documenté + bug MC-108469)
2. **Pas de hook de déchargement d'entité** : seul `ChunkEvent.Unload` (+ parcours de `chunk.entityLists`) permet d'observer le départ. ✅
3. **`getBlock`/`getTileEntity` peuvent charger un chunk** ; pour un test « sans chargement », utiliser `world.blockExists(x, y, z)` (coordonnées bloc) ou `chunkExists(x >> 4, z >> 4)`. ✅ Doc GTNH « Work safely across chunk boundaries ».
4. **Force-loading de chunks** : `ForgeChunkManager` le permet, mais 16 compagnons × tickets = catastrophe de TPS/RAM. → désactivé par défaut, option explicite. ✅ (API confirmée ; valeurs par défaut 1.7.10 non vérifiées ❓)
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
5. Coût réel du rendu de 16 modèles chibi à ~48 boîtes chacun sur un client GTNH (mesure nécessaire, pas d'estimation présentée comme fait).

## 7. Sources principales

- Template GTNH : https://github.com/GTNewHorizons/ExampleMod1.7.10
- GTNHGradle : https://github.com/GTNewHorizons/GTNHGradle
- Doc dev GTNH : https://www.gtnewhorizons.com/GTNH-Dev-Doc/
- Javadoc Forge 1.7.10 : https://skmedix.github.io/ForgeJavaDocs/javadoc/forge/1.7.10-10.13.4.1614/
- GT5-Unofficial : https://github.com/GTNewHorizons/GT5-Unofficial
- GTNHLib : https://github.com/GTNewHorizons/GTNHLib
- Wiki GTNH (installation, serveur) : https://wiki.gtnewhorizons.com/wiki/Installing_and_Migrating · https://wiki.gtnewhorizons.com/wiki/Server_Setup
