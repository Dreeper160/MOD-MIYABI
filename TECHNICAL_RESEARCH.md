# Miyabi Companions — Recherche technique

> Phase 0. Ce document consigne les **faits vérifiés**, les **hypothèses** et les **questions ouvertes**.
> Légende : ✅ vérifié · ⚠️ hypothèse · ❓ à tester · ❌ écarté.

## 1. Environnement de développement

### 1.1 Pile de build confirmée
Le template officiel GTNH n'est plus un `build.gradle` de plusieurs centaines de lignes : c'est un projet quasi vide qui applique une convention.

```kotlin
// build.gradle.kts du template
plugins { id("com.gtnewhorizons.gtnhconvention") }
```

```kotlin
// settings.gradle.kts (extrait)
plugins { id("com.gtnewhorizons.gtnhsettingsconvention") version "2.0.33" }
```

✅ Sources : https://github.com/GTNewHorizons/ExampleMod1.7.10/blob/master/build.gradle.kts et `settings.gradle.kts`.

La pile réelle est : **GTNHGradle** (conventions, versioning, toolchains, formatage, runs IDE) → **RetroFuturaGradle** (préparation de l'environnement 1.7.10, décompilation, patch, remap, reobf) → Gradle 9.7.1 → JDK 25 pour le daemon. Compilation en bytecode Java 8 via **Jabel**.

Le JDK 25 ne sert qu'à **construire** : la doc GTNH précise « The daemon pin is not a requirement to run every game instance on Java 25. » La JVM du jeu est choisie séparément — ici **Java 8** (§1.5).
✅ https://www.gtnewhorizons.com/GTNH-Dev-Doc/build-tools/understand-the-gtnh-build-system-stack

### 1.2 Ce qu'il ne faut pas faire
- ❌ Utiliser ForgeGradle 1.2 / `setupDecompWorkspace` « à la main » : RFG remplace cette chaîne, et la doc GTNH indique que les tâches de préparation produisent `build/rfg/mcp_patched_minecraft-sources.jar`.
- ❌ Cloner le dépôt ExampleMod pour en faire le projet (le README demande d'utiliser `starter.zip`).
- ❌ Changer la toolchain pour « régler » une erreur de bytecode : le JDK du daemon, la cible de compilation et la JVM du jeu sont trois réglages distincts. ✅ (doc « Java and runtime selection »)
- ⚠️ `forceToolchainVersion` est explicitement déconseillé par le template (`-1`).

### 1.3 Runs de test : ce que GTNHGradle génère réellement (vérifié dans le source)

Le wiki de développement dit : « find the `Run Client (Java 25, Hotswap)` configuration … if you want to check whether your changes behave differently on Java 8, switch to the configuration without a Java version in its name. » ✅ https://wiki.gtnewhorizons.com/wiki/Development

Le source du plugin précise cette phrase — et elle ne veut pas dire ce qu'on croit lire. ✅ Vérifié **localement** le 28 nov. 2026 sur une copie temporaire du template officiel (`starter.zip`, 65 526 o) et des plugins aux versions réellement résolues : GTNHGradle **2.0.33** (`ModernJavaModule.java`, `ToolchainModule.java`) et RFG **2.0.5** (`RunMinecraftTask.java`, `IMinecraftyExtension.java`, `MCPTasks.java`). Lignes citées dans `TOOLS.md` §6.1 A.

| Élément | Réalité vérifiée dans le source |
|---|---|
| Toolchain de compilation | `computeToolchainVersion(mode)` = **17** en mode `jabel` (8 en `false`, 25 en `jvmdowngrader`/`modern`) |
| `--release` | En mode `jabel`, `options.release = 8` est appliqué à **toutes** les tâches `JavaCompile` sauf `compileMcLauncherJava` / `compilePatchedMcJava` |
| JVM des tâches de base ✅ local | `RunMinecraftTask.java:120` pose `getJavaLauncher().convention(mcExt.getToolchainLauncher(project))` ; `IMinecraftyExtension.java:176` fixe `getJvmLanguageVersion().convention(JavaLanguageVersion.of(8))` ; GTNHGradle 2.0.33 ne mentionne `jvmLanguageVersion` **nulle part** → `runClient`/`runServer` demandent **Java 8** |
| LWJGL des tâches de base ✅ local | `RunMinecraftTask.java:98` : `getLwjglVersion().convention(2)` ; `IMinecraftyExtension.java:190-191` : `getMainLwjglVersion().convention(2)` + `finalizeValueOnRead()` → **LWJGL2** ; seul `RunHotswappableMinecraftTask.java:67-68` fait `getLwjglVersion().set(3)` |
| Tâches à JVM explicite | `runClient17/21/25` et `runServer17/21/25` (toolchains JetBrains dédiées), plus `runClientX`/`runServerX` **seulement** si `forceToolchainVersion != -1` |
| Tâche Java 8 fournie | **Aucune** : il n'existe pas de `runClient8` |

Lecture : la « configuration sans version dans son nom » (`runClient`/`runServer`) est celle qui demande **Java 8 + LWJGL2**, c'est-à-dire la cible ; `runClient17/21/25` demandent Java moderne + LWJGL3 et ne valident rien pour nous. Le build reste sur JDK 25 (daemon) et la compilation sur la toolchain 17 (`--release 8`) : trois JDK, trois rôles, aucun n'est interchangeable.

Réserve unique : RFG pose le lanceur en **convention** (Java 8) alors que GTNHGradle règle la toolchain du projet à 17 ; laquelle l'emporte à l'exécution est un comportement de Gradle, à constater au premier lancement (`TOOLS.md` §6.1 B.1 et C).

✅ **Preuve locale, pas seulement documentaire.** Les lignes ci-dessus ont été relevées dans une copie temporaire du `starter.zip` officiel et des plugins aux versions réellement résolues (28 nov. 2026), puis la copie a été supprimée. Détail complet : `TOOLS.md` §6.1 A.

Reste ouvert : la **précédence** entre la convention `javaLauncher` de RFG (Java 8) et la toolchain 17 posée par GTNHGradle — comportement de Gradle, non lisible dans ces sources → à constater au premier `java.version` (`TOOLS.md` §6.1 B.1, C).

Contraintes associées :
- Le JDK 8 doit être **trouvable** par Gradle (installation Temurin 8 ou téléchargement via le résolveur de toolchains) : sinon `launcherFor(8)` échoue et le run ne démarre pas.
- **Ne pas** utiliser `forceToolchainVersion = 8` : le source montre que cela désactive Jabel (`useJabel = mode == JABEL && !forcedToolchain`) et compile avec javac 8, donc sans syntaxe moderne.
- **Validation obligatoire au premier lancement** : lire `java.version` dans la sortie du client et du serveur. Tant que ce n'est pas fait, la JVM du run reste **établie par lecture du code**, pas observée.

La doc GTNH recommande aussi de tester **aussi** sur un serveur dédié, car le serveur intégré du solo masque les erreurs de frontière client/serveur :
> « Use a dedicated server when your change affects server state, networking, or client/server interaction. Singleplayer's integrated server shares the client process and can hide class-loading or synchronization failures. »
✅ https://www.gtnewhorizons.com/GTNH-Dev-Doc/start-here/build-and-run

### 1.4 Tests automatisés
`dependencies.gradle` documente une configuration `testCONFIG` (« replace CONFIG by one of the above … same as above but for the test sources »), ce qui confirme l'existence d'un source set de test dans la convention GTNH. ⚠️ Le branchement exact de JUnit (version, tâche `test`) doit être vérifié dans la configuration générée au début de la Phase 1.
→ Conclusion : les **algorithmes purs** (besoins, mémoire, sélection de dialogue, codecs) sont testables hors jeu ; le comportement en jeu ne l'est pas sans lancer Minecraft.

### 1.5 Cible d'exécution : GTNH 2.9.2 sur Java 8 (vérifié)

L'hébergeur impose Java 8 ; la cible du projet est donc **GTNH 2.9.2 exécuté sur JVM Java 8**, côté client et serveur dédié. Ce n'est pas un choix de confort : GTNH recommande Java 17+ pour la performance, mais publie et supporte des archives Java 8.

Archives publiées pour 2.9.2 (vérifiées par `HEAD` HTTP : 200 + `Content-Length`) :

| Archive | Fichier | Taille |
|---|---|---|
| Prism/MultiMC | `GT_New_Horizons_2.9.2_Java_8.zip` | 738 334 287 o |
| Serveur dédié | `GT_New_Horizons_2.9.2_Server_Java_8.zip` | 556 907 689 o |
| Lanceur vanilla | `GT_New_Horizons_2.9.2_Client_Java_8.zip` | 736 992 256 o |

Le wiki serveur impose l'appariement archive ↔ JVM (« Make sure to pick the .zip file that matches the Java version the server will be running, or it will fail ») et autorise des JVM différentes entre joueurs et serveur, à version de pack identique. ✅

**Bytecode ≠ compatibilité runtime.** Un jar en bytecode 52 peut parfaitement échouer sur une JVM 8 s'il :
1. appelle une méthode ajoutée après Java 8 (`NoSuchMethodError`) ;
2. référence une classe absente de l'archive Java 8 (mod, bibliothèque ou variante de modset) ;
3. dépend d'une API de la variante 17+ (lwjgl3ify, `java9args.txt`).
Les trois conditions à tenir sont donc : **bytecode 8**, **API 8 uniquement**, **dépendances présentes dans le modset Java 8**.

**Spécificités de l'archive Java 8** : pas de chaîne lwjgl3ify (`lwjgl3ify-forgePatches.jar`, `java9args.txt`, `startserver-java9.*` sont les marqueurs de la variante 17+), donc **LWJGL2** ; au-delà de 8 Go alloués, le wiki signale des saccades dues au GC par défaut. ✅/⚠️

**Outillage (vérifié dans le source)** : en mode `jabel`, GTNHGradle fixe la toolchain à **17** et applique `options.release = 8` à toutes les tâches `JavaCompile` (sauf les deux tâches de *Minecraft* lui-même) — voir §1.3. Les API Java 9+ échouent donc **à la compilation**, et non chez le joueur. ✅

Trois JDK cohabitent, chacun pour un rôle distinct : **25** (daemon Gradle) · **17** (toolchain de compilation, `--release 8`) · **8** (JVM du jeu).

## 2. Entités, IA et persistance (Forge 1.7.10)

### 2.1 `EntityAIBase` / `EntityAITasks` — sémantique exacte
```java
boolean shouldExecute();
boolean continueExecuting();   // défaut : shouldExecute()
boolean isInterruptible();     // défaut : true
void startExecuting();
void resetTask();
void updateTask();
void setMutexBits(int bits);
int getMutexBits();
```
```java
EntityAITasks(Profiler); void addTask(int priority, EntityAIBase task);
void removeTask(EntityAIBase task); void onUpdateTasks();
```
Comportement du code 1.7.10 :
```java
private int tickCount;
private int tickRate = 3;
public void onUpdateTasks() {
  if (this.tickCount++ % this.tickRate == 0) { /* sélection: shouldExecute / canUse */ }
  else { /* uniquement: resetTask() si !continueExecuting() */ }
  /* puis, chaque tick: updateTask() des tâches actives */
}
```
Conséquences de conception :
1. La **sélection** est déjà limitée à 1 tick sur 3 par vanilla ; impossible de descendre plus bas sans code custom.
2. L'**exécution** (`updateTask`) est par tick : une tâche de déplacement coûte donc chaque tick. Il faut limiter le *nombre* de tâches actives simultanément, pas seulement leur fréquence.
3. `setMutexBits` est un ET binaire : deux tâches qui partagent un bit ne peuvent pas tourner ensemble. Une hiérarchie claire de bits (MOVE / LOOK / INTERACT / WORK) est nécessaire.
4. Une tâche de priorité inférieure (entier plus grand) ne démarre pas si une tâche non interruptible de priorité supérieure est active.
✅ javadoc 1.7.10 `EntityAIBase`/`EntityAITasks` + source 1.7.10 `EntityAITasks.java`.

**Décision** : ne pas empiler 30 `EntityAIBase` ; utiliser **un arbitre d'intentions** (hors tick, budgété) qui pilote **une petite famille de tâches** d'exécution (suivre / aller à / travailler / flâner / dormir / fuir).

### 2.2 `DataWatcher`
- `addObject(int id, Object value)` : `IllegalArgumentException` si `id > 31` ; types limités (byte, short, int, float, String, ItemStack).
- Synchronisation automatique via le paquet de métadonnées, déclenchée par le tracker.
- **Non persistant** : ce n'est pas une solution de sauvegarde.
✅ javadoc 1.7.10 `DataWatcher` + source 1.7.10.

**Décision** : DataWatcher réservé à 2 valeurs chaudes (état visuel compact, émotion dominante), tout le reste en paquets batchés. Les identifiants 0/1/6/7/8 sont déjà pris par la hiérarchie `Entity`/`EntityLivingBase` ; choisir des identifiants hauts (p. ex. 24-30) et documenter la carte.

### 2.3 `EntityRegistry.registerModEntity`
```java
public static void registerModEntity(Class<? extends Entity> entityClass, String entityName,
        int id, Object mod, int trackingRange, int updateFrequency, boolean sendsVelocityUpdates)
```
- `trackingRange` = rayon en **blocs** (plafonné par la view-distance du serveur) ; `updateFrequency` = période en **ticks** des paquets de mouvement ; `sendsVelocityUpdates` = envoi de `S12PacketEntityVelocity`.
- `EntityTrackerEntry` envoie la position si `ticks % updateFrequency == 0`, ou si `isAirBorne`, ou si le DataWatcher a changé ; téléport complet si delta > 128/32 blocs ou tous les 400 ticks.
✅ javadoc 1.7.10 + source `EntityTrackerEntry.java`/`EntityTracker.java`.

**Décision** : `trackingRange` 64-80, `updateFrequency` 3, `sendsVelocityUpdates = true`. Ne pas descendre `updateFrequency` à 1 « pour la fluidité » : le rendu client interpole déjà.

### 2.4 Spawn data
```java
public interface IEntityAdditionalSpawnData {
    void writeSpawnData(ByteBuf buffer);
    void readSpawnData(ByteBuf additionalData);
}
```
Appelé uniquement au spawn / à l'entrée en tracking — pas pour du state continu. ✅
**Usage** : identité minimale (UUID du profil, variante visuelle, nom, propriétaire) pour que le client puisse rendre l'entité sans attendre un paquet de state.

### 2.5 Persistance NBT
```java
protected abstract void writeEntityToNBT(NBTTagCompound tag);
protected abstract void readEntityFromNBT(NBTTagCompound tag);
public NBTTagCompound writeToNBT(NBTTagCompound tag);
public boolean writeToNBTOptional(NBTTagCompound tag);
```
`AnvilChunkLoader.writeChunkToNBT` itère `chunk.entityLists[0..15]` et écrit chaque entité via `writeToNBTOptional`. ✅
→ Une entité **doit** rester dans un `entityLists` pour être sauvegardée. Le modèle « profil + entité projection » protège contre ce piège.

### 2.6 `WorldSavedData` / `MapStorage`
```java
public abstract void readFromNBT(NBTTagCompound tag);
public abstract void writeToNBT(NBTTagCompound tag);  // signature 1.7.10
public void markDirty();
```
`MapStorage.loadData(Class, String)` instancie par réflexion et appelle `readFromNBT` ; stockage dans `world/data/<name>.dat`. ⚠️ En 1.7.10, `MapStorage` est **par monde/dimension** : utiliser le `mapStorage` de l'Overworld pour des données globales, et documenter ce choix.
✅ javadoc 1.7.10 + implémentations vanilla (`MapGenStructureData`, `MapData`).

### 2.7 Chunks
- `ChunkProviderServer.unloadQueuedChunks()` → `chunk.onChunkUnload()` → `world.unloadEntities(list)` ; le chunk est sauvegardé juste après, donc les entités sont bien écrites.
- Au tick suivant, `World.updateEntities()` retire ces entités de `loadedEntityList` → plus de `onUpdate`, plus d'IA, plus de `ticksExisted`.
- Au rechargement, `AnvilChunkLoader.readChunkFromNBT` crée de **nouvelles instances** via `EntityList.createEntityFromNBT`. Toute référence Java à l'ancienne instance est morte.
- Il n'y a **pas** de `Entity.onChunkUnload()` en 1.7.10 : le seul point d'observation est `ChunkEvent.Unload`.
✅ source 1.7.10 `Chunk.java`, `World.java`, `ChunkProviderServer.java`, `AnvilChunkLoader.java` ; discussion Forge.

**Conséquence** : l'identité d'un compagnon ne peut pas être portée par l'instance d'entité. Elle doit être un **UUID de profil** persisté, avec réconciliation au chargement.

### 2.8 `ForgeChunkManager`
API confirmée : `requestTicket`, `forceChunk`, `releaseTicket`, `setForcedChunkLoadingCallback`, `Ticket#getModData`, `getChunkList`. Configuration via `forgeChunkLoading.cfg`. ✅ (javadoc ère 1.7.10 / 1.8.9 identique)
❓ Quotas par défaut et casse exacte du nom de fichier en 1.7.10 non confirmés.
**Décision** : aucun ticket de chunk, et **aucune option** en v1 (la fonctionnalité est retirée, décision utilisateur du 27 nov. 2026). Un compagnon ne provoque jamais le chargement d'une zone ; une tâche dont la cible sort d'un chunk chargé échoue proprement (`TASK_FAILED`/`UNLOADED`) — voir `PERFORMANCE.md` §5.

### 2.9 Accès au monde sans chargement
- `world.getBlock` / `getTileEntity` peuvent descendre jusqu'à `provideChunk` → **chargement de chunk**.
- Test non chargeant : `world.blockExists(x, y, z)` (coordonnées bloc) ; au niveau du provider : `chunkExists(x >> 4, z >> 4)`.
- Un objet (tile) doit être **re-résolu** après un cycle de vie (unload/reload) ; ne jamais garder une référence de tile valide « pour toujours ».
✅ https://www.gtnewhorizons.com/GTNH-Dev-Doc/minecraft-forge-internals/work-safely-across-chunk-boundaries/

Cette règle est directement applicable aux compagnons « logisticiens » et « moniteurs de machines ».

## 3. Réseau

### 3.1 API
```java
SimpleNetworkWrapper(String channelName);
<REQ extends IMessage, REPLY extends IMessage> void registerMessage(
    Class<? extends IMessageHandler<REQ,REPLY>> handler, Class<REQ> type, int discriminator, Side side);
Packet getPacketFrom(IMessage message);
void sendTo(IMessage message, EntityPlayerMP player);
void sendToAll(IMessage message);
void sendToAllAround(IMessage message, NetworkRegistry.TargetPoint point);
void sendToDimension(IMessage message, int dimensionId);
void sendToServer(IMessage message);
```
- Le `Side` de `registerMessage` est le côté de **traitement**, pas d'envoi ; un message bidirectionnel s'enregistre deux fois avec le même discriminateur.
- Côté serveur, l'émetteur s'obtient par `ctx.getServerHandler().playerEntity`.
✅ javadoc SimpleNetworkWrapper / `NetworkRegistry`.

### 3.2 Threading — ce que fait réellement FML 1.7.10 (vérifié dans le code)

**Conclusion, établie sur le code 1.7.10 et non sur la documentation 1.8+ : un handler `SimpleImpl` s'exécute sur le thread de jeu.** Aucun transfert inter-thread n'est nécessaire pour un paquet de charge utile ordinaire.

1. **Thread netty (lecture du canal).** `NetworkManager.channelRead0(...)` :
   ```java
   if (p_channelRead0_2_.hasPriority())
   {
       p_channelRead0_2_.processPacket(this.netHandler);
   }
   else
   {
       this.receivedPacketsQueue.add(p_channelRead0_2_);
   }
   ```
   (lignes 130-140 de la source 1.7.10 : https://raw.githubusercontent.com/vmarchaud/Alkazia/master/1.7.10/Client/src/minecraft/net/minecraft/network/NetworkManager.java)

2. **`FMLProxyPacket` est un `Packet` ordinaire.** Il ne redéfinit pas `hasPriority()`, et `Packet.hasPriority()` retourne `false` (`Packet.java`, lignes 77-80). Il est donc **toujours mis en file**, jamais traité inline. Côté FML, `NetworkDispatcher` s'insère avant le gestionnaire vanilla :
   ```java
   this.manager.channel().pipeline().addBefore("packet_handler", "fml:packet_handler", this);
   ```
   puis convertit `C17PacketCustomPayload`/`S3FPacketCustomPayload` en `FMLProxyPacket` et fait `context.fireChannelRead(proxy)` → `NetworkManager` → file. ✅ https://github.com/MinecraftForge/FML/blob/1.7.10/src/main/java/cpw/mods/fml/common/network/handshake/NetworkDispatcher.java

3. **Drain côté serveur : thread principal.** `updateTimeLightAndEntities()` (appelée par `tick()`, bouclée dans `run()` sur le thread nommé `"Server thread"` par `startServerThread()`) contient :
   ```java
   this.func_147137_ag().networkTick();
   ```
   → `NetworkSystem.networkTick()` → `var3.processReceivedPackets()` → jusqu'à 1000 paquets → `var3.processPacket(this.netHandler)`. ✅ `MinecraftServer.java:719`, `NetworkSystem.java:181`, `NetworkManager.java:248-251`.

4. **Drain côté client : thread principal aussi.** En jeu : `Minecraft.runTick()` → `this.playerController.updateController()` (`Minecraft.java:1757`) → `PlayerControllerMP.updateController()` → `this.netClientHandler.getNetworkManager().processReceivedPackets();` (`PlayerControllerMP.java:317-319`). Pendant la connexion (monde pas encore chargé) : `Minecraft.java:2225` et `GuiConnecting.java:114`.

5. **Décodage et handler.** `FMLProxyPacket.processPacket(netHandler)` fait `internalChannel.writeInbound(this)` sur le `FMLEmbeddedChannel`. Un `EmbeddedChannel` netty exécute ses handlers **sur le thread appelant** : `FMLIndexedMessageToMessageCodec.decode` (donc `fromBytes`) puis `SimpleChannelHandlerWrapper.channelRead0` → `messageHandler.onMessage(msg, context)`. ✅ https://github.com/MinecraftForge/FML/blob/1.7.10/src/main/java/cpw/mods/fml/common/network/simpleimpl/SimpleChannelHandlerWrapper.java

**Sur le chemin normal, `fromBytes` et `onMessage` s'exécutent donc sur le thread de jeu, dans cet ordre, côté serveur comme côté client.** Un `Side` ne prouve rien sur le thread, mais ici le thread est de toute façon le bon.

**Exceptions vérifiées** (à connaître, pas à utiliser par défaut) :
- un paquet dont `hasPriority()` vaut `true` est traité **inline** dans `channelRead0`, donc sur le thread netty ;
- les canaux de handshake `FML|HS`, `REGISTER`, `UNREGISTER` sont traités **directement dans `NetworkDispatcher`** (`handshakeChannel.writeInbound(...)`), donc hors thread de jeu ;
- tout code qui appellerait `processPacket`/`onMessage` depuis un autre thread (framework tiers, tâche asynchrone, test).

**Ce qui reste vrai et mérite d'être noté** : `IThreadListener` et `MinecraftServer.addScheduledTask` **n'existent pas en 1.7.10** (introduits en 1.8). ✅ Le client a en revanche `Minecraft.func_152344_a(Runnable)` / `func_152345_ab()` (exécution immédiate si on est déjà sur le thread client, sinon file vidée au début de `runTick()`), et GTNHLib fournit l'équivalent serveur `com.gtnewhorizon.gtnhlib.util.ServerThreadUtil.addScheduledTask(Runnable)` : « If the current thread is server thread, it will be invoked immediately. Otherwise, it will be invoked in the next server loop. » ✅

**Décision** : **aucun `ServerThreadDispatcher`.** Le handler valide puis applique directement, en restant court. Un garde défensif (`Minecraft.func_152344_a` / `ServerThreadUtil.addScheduledTask`) n'est ajouté que si un chemin réellement hors thread est introduit plus tard. Aucune dépendance à GTNHLib pour le réseau.

**Écart avec la documentation GTNH** : la page « Understand client and server boundaries » affirme que « the handler wrapper calls onMessage from its network channel ». Le code FML 1.7.10 ci-dessus ne montre pas ce comportement pour un paquet `SimpleImpl` ordinaire. ⚠️ Cette affirmation n'est pas reprise comme un fait ; elle reste valable pour les exceptions (handshake, paquets prioritaires) et justifie un garde défensif. ❓ Vérification empirique en Phase 4 : journaliser `Thread.currentThread().getName()` dans `onMessage` (attendu : `Server thread` côté serveur, le thread de `runTick()` côté client, jamais `Netty …`).

### 3.3 Taille et validation
- En 1.7.10 les plugin channels sont préfixés par un `short` ; Forge sait découper les gros paquets **S→C** en `FML|MP` (parts de 1 048 495 octets), pas les C→S. ✅ (wiki.vg Forge handshake)
- ❓ Constante `MAX_LENGTH` absente du javadoc 1.7.10 → traiter « ≤ 32 Ko » comme une règle de sécurité, pas comme une constante confirmée.
- `fromBytes` est appelé **avant** le handler : valider longueurs et bornes pendant le décodage, pas après. ✅ Doc GTNH.

## 4. Rendu, modèles, animations

### 4.1 Socle
- `RendererLivingEntity` / `RenderLiving` rendent un `ModelBase` ; `ModelBase` expose `render`, `setRotationAngles`, `setLivingAnimations`.
- `ModelRenderer` : `addBox`, `setRotationPoint`, `rotateAngleX/Y/Z` (radians), `addChild` → hiérarchie de pièces rigides (pas de skinning de sommets).
- Enregistrement : `RenderingRegistry.registerEntityRenderingHandler(EntityFoo.class, new RenderFoo(new ModelFoo(), 0.5F))`, appelé depuis le `ClientProxy`. ✅
- `RenderManager.instance.entityRenderMap` existe mais ne doit pas être modifié directement (contourne Forge). ⚠️ préférer `RenderingRegistry`.

### 4.2 Animation sans bibliothèque
Approche retenue : **clips de keyframes précalculés** appliqués aux `ModelRenderer`.
- Un clip = liste de canaux `(part, axe, [t0, t1], angle0, angle1, easing)`.
- Lecture à `t = (ticksExisted + partialTicks) / durée`, poids de blend par état.
- Aucune allocation dans la boucle de rendu : tableaux `float[]` préalloués, clips immuables, poses réutilisées.
- Toujours **recalculer depuis la pose de repos** à chaque frame (sinon dérive cumulative).
- Interpolation par plus court arc pour éviter les sauts à ±π. ✅ (bonne pratique ; pas une API)
- La locomotion (`limbSwing`, `limbSwingAmount`) reste pilotée par `setRotationAngles` vanilla, puis modulée par les clips (respiration, oreilles, queue).

### 4.3 Outils
- **Blockbench** : gratuit, export Java « Forge 1.7 - 1.13 » présent dans le dépôt officiel → point de départ pour générer la géométrie, puis conversion en `ModelRenderer` hiérarchique. ✅
- **Techne** : historique, encore utilisable, mais non maintenu. ⚠️
- **Tabula** : à vérifier avant usage (page officielle indique 1.8.0). ⚠️
- Textures : Krita/GIMP (libres) ; Aseprite (payant) ou LibreSprite (libre) pour le pixel art.
- Audio : Audacity (libre).

## 5. Intégration GregTech / GTNH

### 5.1 Faits vérifiés
| Élément | Constat | Source |
|---|---|---|
| `IGregTechTileEntity` | interface du tile GT, **étend `IFluidHandler`** (Forge) | https://github.com/GTNewHorizons/GT5-Unofficial/blob/master/src/main/java/gregtech/api/interfaces/tileentity/IGregTechTileEntity.java |
| Inventaire machine | **n'étend pas** `IInventory`/`ISidedInventory` → pas d'accès générique présumé | idem |
| Accès à la machine | `getMetaTileEntity()` renvoie le `MetaTileEntity` ; type concret variable selon la famille | doc GTNH + sources |
| Utilitaires | `gregtech.api.util.GTUtility` est le nom utilisé par le code actuel (`GT_Utility` n'est **pas** garanti présent) | MTECokeOven, sources |
| Multiblocs | `MTEMultiBlockBase` expose `getStoredInputs()`, `getStoredFluids()` ; l'avertissement interne indique que la lecture des entrées ME peut ne pas refléter la quantité exacte → utiliser `depleteInput` pour consommer | MTEMultiBlockBase.java |
| API distribuée | artefact `com.github.GTNewHorizons:GT5-Unofficial:<version>:dev` ; **pas d'artefact « API » stable séparé** | dependencies.gradle de mods GTNH |
| Incorporation | `GregTechAPI` demande de **ne pas** inclure les fichiers d'API dans le jar du mod | GregTechAPI.java |
| Événements machine | pas de bus public « machine démarrée/arrêtée » ; `onPostTick` est un point d'extension pour **son propre** MTE | sources MTE |

### 5.2 Conséquences de conception
1. **Aucune écriture directe** dans les champs internes (`mInventory`, progression, énergie). On passe par les contrats publics : `IInventory`/`ISidedInventory` du tile ou de la hatch, `IFluidHandler`, et `getMetaTileEntity()` pour l'état lisible.
2. **Pas de téléportation d'items** : un compagnon transporte des stacks physiquement (inventaire interne borné), puis insère via les règles du conteneur cible (`isItemValidForSlot`, `getAccessibleSlotsFromSide`, `canInsertItem`, limites de stack). Les tuyaux/ME restent l'infrastructure du joueur.
3. **Pas de scan global** : les machines surveillées sont **désignées par le joueur** (liste bornée, p. ex. 8 par compagnon) et vérifiées avec `blockExists` avant lecture.
4. **Aucun bypass de tier** : pas de craft, pas de génération de ressources, pas de « réparation » de machine, pas de contournement d'énergie.
5. **Isolation** : tout le code GT est derrière `integration.gt` + une interface neutre (`IMachineProbe`, `IItemMover`), choisie par une factory qui teste `Loader.isModLoaded("gregtech")`. Les classes communes ne mentionnent **jamais** un type `gregtech.*`.

### 5.3 Zones grises à lever en Phase 8 (❓)
- Nom et contrat exact des hatches d'entrée/sortie dans le tag 5.09.54.265.
- Méthode fiable pour lire « machine active / en cours / bloquée » sans accès aux champs internes.
- Comportement des couvertures (covers) et des machines qui refusent l'insertion selon le côté.
- Interaction avec les machines multi-blocs (accès par le contrôleur vs les hatches).

## 6. Réseau, sauvegarde et performance : synthèse des décisions techniques

| Sujet | Décision | Justification |
|---|---|---|
| Modèle de données | Profil persistant (`CompanionProfile`) + entité projection (`EntityCompanion`) | les entités 1.7.10 meurent au déchargement de chunk |
| IA | Arbitre d'intentions budgété + petites tâches d'exécution | `EntityAITasks` ne throttlee pas l'exécution |
| Réseau | `SimpleNetworkWrapper` seul ; handlers déjà sur le thread de jeu | paquets mis en file par `NetworkManager`, drainés par la boucle serveur/client (vérifié) |
| Sync | DataWatcher minimal + paquets batchés 2 Hz | limite de 31 IDs, coût réseau |
| Persistance | NBT d'entité + `WorldSavedData` global (Overworld) | survit aux chunks, aux redémarrages, aux déconnexions |
| Animation | clips maison sur `ModelRenderer` | aucune lib compatible/maintenable sans dépendance dure |
| GT | `compileOnly` + adaptateur isolé | pas de dépendance dure, pas de shading |
| Config | `net.minecraftforge.common.config.Configuration` | natif, documenté, sans dépendance |

## 7. Ce que je n'ai pas pu vérifier

1. La constante de taille maximale d'un paquet Forge 1.7.10 (voir §3.3).
2. Les quotas par défaut de `forgeChunkLoading.cfg` en 1.7.10.
3. La présence éventuelle d'une façade `GT_Utility` dans les builds récents (seul `GTUtility` est attesté).
4. La stabilité de LLibrary/AnimationAPI en 1.7.10 dans un pack GTNH (non testé, non retenu).
5. Le comportement exact de GTNH 2.9 face à un mod ajouté hors pack (ordre de chargement, messages).
6. Les performances réelles (aucune mesure effectuée : aucun code n'existe).
7. Le comportement du thread dans un pack GTNH patché (Hodgepodge, Angelica, etc.) : le chemin FML/vanilla 1.7.10 a été lu, mais aucun runtime GTNH n'a été instrumenté pour confirmer qu'aucun patch ne modifie `processReceivedPackets`. ❓
8. La version exacte de GT5-Unofficial et de GTNHLib dans le manifeste 2.9.2 (le README du dépôt reflète 2.9.0 : 5.09.54.265 / 0.11.54).
9. Sélection du JRE 8 pour les runs : **demandée par le template vérifié** (GTNHGradle 2.0.33, RFG 2.0.5 : `jvmLanguageVersion = 8`, LWJGL2, §1.3). Inconnues restantes : précédence convention RFG / toolchain 17 au lancement, obtention effective d'un JDK 8 sur la machine.
12. La JVM réellement utilisée par `runClient` : **rien n'est encore observé**. Java 8 + LWJGL2 est ce que le code du template **demande** (preuve locale, §1.3) ; seule une exécution peut le constater (`java.version`).
10. La composition du modset de l'archive Java 8 (mods de rendu, versions) : non inspectée (archive de ~557 Mo non téléchargée).
11. Le comportement et la performance réels de GTNH 2.9.2 sous Java 8 : aucune mesure, aucun lancement.
