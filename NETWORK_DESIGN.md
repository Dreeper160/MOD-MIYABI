# Miyabi Companions — Conception réseau

> Phase 0. Concevoir pour le multi dès le départ : serveur autoritatif, client passif.
> Légende : ✅ vérifié · ⚠️ hypothèse · ❓ à tester.

## 1. Principe directeur

| Question | Réponse |
|---|---|
| Qui décide ? | Le serveur, toujours. |
| Que peut faire le client ? | Demander (ordres, ouverture de fiche, choix de dialogue) et afficher. |
| Que transporte le réseau ? | Des **intentions** (C→S) et des **états dérivés** (S→C). Jamais de position autoritative, jamais d'inventaire autoritatif envoyé par le client. |
| Où sont les données durables ? | Sur le serveur (NBT + `WorldSavedData`). Le client n'a qu'un cache d'affichage. |
| Que se passe-t-il si un paquet est invalide ? | Rejet silencieux + compteur de diagnostic. Jamais d'exception non gérée, jamais de kick abusif. |

## 2. Canal et encodage

- Un seul `SimpleNetworkWrapper` : `NetworkRegistry.INSTANCE.newSimpleChannel("MIYABICOMP")` (nom court, stable). ✅ API 1.7.10.
- Chaque message implémente `IMessage` avec `fromBytes(ByteBuf)` / `toBytes(ByteBuf)`.
- Les handlers sont enregistrés **par couple (message, côté de traitement)**, discriminateur unique par canal. ✅
- Encodage compact : entiers via VarInt quand disponible (`PacketBuffer`), UUID en 16 octets (ou 2 × long), chaînes en `writeString` avec **longueur maximale vérifiée à la lecture**.
- ❓ Les helpers VarInt de `PacketBuffer` existent en 1.7.10 mais doivent être confirmés à la compilation ; sinon, fallback sur `writeShort`/`writeInt`.
- **Aucune donnée sensible** dans un paquet : pas de chemins de fichiers, pas de secrets, pas de coordonnées de joueurs hors ligne.

## 3. Catalogue de paquets

### 3.1 Client → Serveur

| Disc. | Nom | Charge utile | Fréquence max | Validation serveur |
|---|---|---|---|---|
| `0x01` | `CompanionCommand` | `uuid` (16), `commandId` (1), `flags` (1), `x,y,z` optionnels (12) | 10/s/joueur, 20 ticks/compagnon | propriétaire, dimension, distance ≤ 48, entité vivante, énumération bornée, chunk chargé pour une cible |
| `0x02` | `CompanionEdit` | `uuid`, `op` (1 : rename/setHome/setProfession/clearHome), `stringValue` (≤ 32), `pos` optionnel | 2/s/joueur | propriétaire, permissions, nom filtré, home dans un chunk **existant** |
| `0x03` | `ProfileRequest` | `uuid` | 1/s/joueur | propriétaire **ou** joueur à ≤ 8 blocs ; réponse plafonnée |
| `0x04` | `DialogueChoice` | `uuid`, `lineId` (4), `choiceIndex` (1) | 1/s/compagnon | la ligne doit être celle proposée, non expirée (≤ 10 s) |
| `0x05` | `RosterRequest` | — | 1/10 s | connexion valide |

> Remarque : `RosterRequest` est facultatif ; le serveur pousse le roster à la connexion. Il n'existe que pour la resynchronisation après un `/reload` côté client.

### 3.2 Serveur → Client

| Disc. | Nom | Charge utile | Fréquence | Destinataires |
|---|---|---|---|---|
| `0x10` | `StateBatch` | `count` (1), puis par compagnon : `uuid`, `revision` (VarInt), `pose` (1), `emotion` (1), `needs` compactés (3 octets), `workProgress` (1) | 2 Hz, et seulement si `revision` a changé | joueurs trackant les entités concernées |
| `0x11` | `Roster` | `count`, puis `uuid`, `name`, `profession`, `level`, `flags` | connexion + changement | propriétaire |
| `0x12` | `Bubble` | `uuid`, `emotion` (1), `text` (≤ 160), `durationTicks` (short) | 1 / 6 s / compagnon | joueurs à ≤ 32 blocs |
| `0x13` | `Fx` | `uuid`, `fxId` (1), `params` (2 octets) | regroupé avec `StateBatch` | idem |
| `0x14` | `Ack` | `uuid`, `commandId`, `resultCode` (1) | en réponse | demandeur |
| `0x15` | `Rules` | `maxPerPlayer`, `maxGlobal`, `decisionInterval`, `simDistance`, `bubblesEnabled` | connexion + changement de config | tous |
| `0x16` | `ProfileDetail` | `uuid`, `NBTTagCompound` sérialisé, **≤ 4 Ko** | sur demande | propriétaire / proche |

Codes de résultat `Ack` : `OK`, `NOT_OWNER`, `NOT_FOUND`, `OUT_OF_RANGE`, `UNLOADED`, `COOLDOWN`, `LIMIT_REACHED`, `INVALID`, `BUSY`, `DENIED`.

## 4. Synchronisation

### 4.1 Ce que Forge fait déjà
`EntityTrackerEntry` gère position/rotation/vitesse selon `trackingRange` et `updateFrequency` (voir `TECHNICAL_RESEARCH.md` §2.3). On ne réimplémente **pas** la position.

### 4.2 Ce que le mod ajoute
- **Spawn data** (`IEntityAdditionalSpawnData`) : `profileUuid`, `variant`, `name`, `ownerName` — tout ce qu'il faut pour rendre l'entité immédiatement, sans attendre un état.
- **DataWatcher** : 2 valeurs chaudes seulement.
  - id 24 : `byte` = `poseId` (idle/walk/sleep/work/…)
  - id 25 : `byte` = `emotionId` (dominante)
  Ces valeurs changent rarement et bénéficient du paquet de métadonnées vanilla.
- **`StateBatch`** : tout le reste (besoins, progression, révision), à 2 Hz, uniquement pour les compagnons **trackés** par le destinataire, uniquement si la révision a changé. Coût estimé : ~20 octets/compagnon → 16 compagnons ≈ 320 octets par envoi.
- **`revision` monotone** par compagnon : le client ignore un état dont la révision est ≤ à celle déjà appliquée. Protège contre le réordonnancement perçu et les paquets obsolètes.

### 4.3 Anti-spam de dialogue
Le serveur décide de la réplique (L1/L2) et l'envoie en `Bubble`. Il applique : 1 réplique / 6 s / compagnon, 3 / 10 s par joueur, suppression si le joueur a désactivé les bulles (`Rules`/config client). Le client n'invente jamais de réplique.

## 5. Threading — le point critique

**Fait** : en 1.7.10, `IThreadListener` n'existe pas ; `SimpleChannelHandlerWrapper` appelle `onMessage` depuis le thread du canal réseau. Un `Side` ne prouve pas le thread. ✅ Doc GTNH « Understand client and server boundaries ».

Chaîne obligatoire pour **tout** paquet serveur :

```
Netty thread
  └─ onMessage(msg, ctx)
       ├─ décodage borné déjà effectué par fromBytes
       ├─ contrôle de taille et d'énumération (pas d'action monde)
       ├─ ServerThreadDispatcher.submit(() -> handler.handleServer(msg, player))
       └─ return null
Game thread (ServerTickEvent.START)
  └─ drain de la file, plafonné (ex. 200 tâches/tick)
       └─ handleServer : vérifs propriété/dimension/distance/chunk/état, puis action
```

`ServerThreadDispatcher` :
- `ConcurrentLinkedQueue<Runnable>` + compteur atomique.
- Drainé au début de `ServerTickEvent` (phase `START`), **avant** le tick des entités.
- Si le serveur est arrêté, la file est vidée sans exécution (pas d'action après l'arrêt).
- Plafond par tick : si la file dépasse le plafond, les tâches restantes sont reportées (jamais exécutées dans le désordre pour un même joueur ; on peut regrouper par joueur si nécessaire).

⚠️ Alternative documentée : GTNHLib `com.gtnewhorizon.gtnhlib.util.ServerThreadUtil.addScheduledTask` (utilisée par GT5U). Non retenue comme dépendance dure ; un adaptateur optionnel peut la préférer si elle est présente.

Côté client, les handlers modifient uniquement des objets de rendu/HUD ; aucune action monde. Si un handler client doit toucher au monde, il passe par `Minecraft.getMinecraft().func_152344_a(...)` (équivalent client de `addScheduledTask`) ou une file drainée sur `ClientTickEvent`. ⚠️ signature à confirmer à l'implémentation.

## 6. Modèle de permission et de confiance

| Règle | Détail |
|---|---|
| Propriété | `profile.ownerUuid == player.getUniqueID()`. Un non-propriétaire ne peut pas donner d'ordre. |
| Co-gestion | Option future : liste d'« amis » par compagnon, explicite et par UUID ; désactivée en v1. |
| Distance | Un ordre est refusé si le compagnon est à plus de 48 blocs (configurable) ou dans une autre dimension. |
| Chunk | Aucune action de monde sur un chunk non chargé : `world.blockExists(x,y,z)` avant `getBlock`/`getTileEntity`. |
| Opérateurs | Les commandes d'administration (suppression, réassignation) exigent le niveau OP configuré. |
| Limites | Vérifiées côté serveur à la création, jamais côté client. |
| Débit | Compteur par joueur (token bucket) ; dépassement = rejet silencieux + log en debug, pas de kick. |
| Décodage | Longueur de chaîne, nombre d'éléments d'une liste, index d'énumération : bornés **avant** toute allocation. |

**Menaces couvertes** : spam d'ordres, ordre sur le compagnon d'autrui, coordonnées arbitraires provoquant un chargement de chunk, faux paquet de dialogue, rejeu d'un paquet de choix, saturation mémoire par chaîne géante.

**Menaces hors périmètre v1** : triche client (X-ray, fly) — non traitée par le mod ; protection anti-dupe des conteneurs tiers — traitée par les règles d'insertion, pas par une refonte.

## 7. Cycle de vie : chunk, connexion, redémarrage

### 7.1 Déchargement de chunk
1. Vanilla sauvegarde le chunk (donc l'entité) puis retire l'entité de `loadedEntityList`.
2. Le serveur, sur `ChunkEvent.Unload`, marque le profil `DORMANT` (aucun tick), conserve `lastKnown`, libère les références d'entité.
3. `CompanionRuntime` est détruit ; le profil reste en mémoire (léger) et sur disque.
4. Au rechargement, `ChunkEvent.Load` (ou le tick de réconciliation) cherche les profils dont `lastKnown` est dans ce chunk, vérifie qu'aucune entité vivante ne porte déjà l'UUID (I1), puis respawne.
5. Si le chunk est rechargé alors que la compagnon était en pleine tâche : l'ordre est **repris** si la cible est encore valide et chargée, sinon abandonné avec un événement `TASK_FAILED` (retour au gardien si proche).

### 7.2 Déconnexion du propriétaire
Politique configurable (`ownerOfflinePolicy`) :
- `STAY` : le compagnon reste, continue sa vie locale tant que le chunk est chargé.
- `GO_HOME` (défaut) : intention « retour au foyer », puis despawn vers le profil si le foyer est atteint ou après un délai.
- `STORE` : despawn immédiat vers le profil, au foyer.

Aucun cas ne supprime le profil. La limite de population reste comptée (un joueur hors ligne ne libère pas son quota par défaut ; option `freeQuotaWhenOffline`, défaut false).

### 7.3 Reconnexion
1. `PlayerLoggedInEvent` → envoi de `Rules`, puis `Roster`.
2. Les entités déjà trackées envoient leur spawn data ; `StateBatch` suit sous 1 s.
3. Le client **ne réutilise aucun cache** d'une session précédente : toute vue est reconstruite.

### 7.4 Redémarrage du serveur
1. `CompanionWorldData` est chargé depuis `world/data/miyabi_companions.dat` (Overworld).
2. Les chunks rechargés recréent des entités depuis leur NBT ; chaque entité porte `profileUuid`.
3. Réconciliation : pour chaque entité `EntityCompanion` chargée, si le profil manque → l'entité se retire (log d'avertissement) ; si le profil existe → l'entité devient la projection officielle (I1), les champs critiques (nom, variante, propriétaire) sont relus **depuis le profil** pour écraser un NBT divergent.
4. Aucune duplication : la réconciliation s'appuie sur un index `uuid → entityId` reconstruit au chargement.

### 7.5 Ordre de chargement FML
- `preInit` : config, enregistrement de l'entité (`EntityRegistry.registerModEntity`), paquets, recettes/objets.
- `init` : enregistrement des métiers, chargement des banques de dialogue, abonnements d'événements.
- `postInit` : sélection des intégrations (`Loader.isModLoaded`), commandes.
- `serverStarted` / `worldLoad` : chargement/réconciliation des profils ; **aucune** entité spawnée avant que le monde soit prêt.
- `worldUnload` / `serverStopping` : flush des profils `dirty`, libération des tickets de chunk, arrêt du dispatcher.

## 8. Versionnement et compatibilité réseau

- Champ `protocolVersion` (byte) dans le canal logique : un client d'une version antérieure est détecté à la connexion et reçoit un message clair (« ce serveur nécessite Miyabi Companions ≥ x.y »), plutôt qu'un comportement silencieusement faux. ⚠️ FML gère déjà le rejet des mods absents via `networkMod`/`@NetworkMod`? En 1.7.10 : déclarer `@Mod(dependencies = ...)` et un `FMLNetworkHandler` n'est pas trivial ; la voie simple est un paquet `Hello` C→S en `PlayerLoggedInEvent` côté client. ❓ à valider.
- **Règle** : un champ ajouté en fin de paquet est toléré ; un champ retiré ou réordonné impose un changement de `protocolVersion`.
- Les paquets inconnus (discriminateur non enregistré) sont ignorés par FML/SimpleImpl ; le mod ne doit pas supposer l'inverse.

## 9. Plan de tests réseau (à exécuter en Phase 3-4)

| Test | Attendu |
|---|---|
| Solo, joueur crée 16 compagnons | aucun lag perceptible, `StateBatch` ≤ 2 Hz |
| 2 clients, même serveur dédié, chacun ses compagnons | chaque client ne voit que les états des compagnons trackés ; pas de fuite d'info |
| Client A envoie un ordre pour le compagnon de B | `Ack NOT_OWNER`, aucun changement |
| Ordre avec coordonnées dans un chunk non chargé | refus `UNLOADED`, **aucun** chargement de chunk (vérifier avec un profiler / log de chargement) |
| Ordre spamé 500 fois | rejet par token bucket, TPS stable, pas de kick |
| Paquet tronqué / chaîne de 10 Mo | rejet au décodage, aucune exception non gérée |
| Rejeu d'un `DialogueChoice` expiré | refus, aucune réplique |
| Téléportation du joueur loin du compagnon | l'entité cesse d'être trackée, puis reprend à l'entrée dans le rayon |
| Déchargement/rechargement de chunk pendant une tâche | état cohérent, tâche reprise ou `TASK_FAILED` propre |
| Redémarrage serveur | aucun doublon, aucune perte de profil |
| Serveur dédié sans client | aucun chargement de classe `client.*` (log) |

## 10. Questions ouvertes

1. Faut-il un `Hello`/`protocolVersion` explicite, ou s'appuyer sur le rejet FML des mods absents ? ❓
2. Les helpers VarInt de `PacketBuffer` sont-ils utilisables tels quels en 1.7.10 dans cet environnement ? ❓
3. Compression : Forge compresse-t-il le canal (`NetworkRegistry` compression threshold) ? À vérifier avant d'optimiser. ❓
4. Faut-il envoyer `StateBatch` aussi aux joueurs **non** propriétaires qui voient le compagnon (immersion) ? Proposition : oui, mêmes paquets, mais champs limités (pose/émotion/nom), jamais les besoins. À valider.
