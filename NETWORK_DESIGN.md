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

> **[DÉCISION] 3 décembre 2026 (A37) :** la **Phase 4a** n'implémente que `CompanionCommand` (0x01) et `Ack` (0x14). Les paquets `StatePublic`, `StateOwner`, `Rules` et `Roster` passent en **4b**, avec les niveaux de visibilité du §3.3. Les paquets `Bubble`, `DialogueChoice`, `ProfileRequest`, `ProfileDetail` et `Fx` restent aux phases ultérieures. La Phase 4a doit donc fonctionner **sans aucun état synchronisé** : la GUI n'affiche que ce que le serveur a acquitté.

### 3.1 Client → Serveur

| Disc. | Nom | Charge utile | Fréquence max | Validation serveur |
|---|---|---|---|---|
| `0x01` | `CompanionCommand` | `uuid` (16), `commandId` (1), `flags` (1), `x,y,z` optionnels (12) | 10/s/joueur, 20 ticks/compagnon | propriétaire, dimension, distance ≤ 48, entité vivante, énumération bornée, chunk chargé pour une cible |
| `0x02` | `CompanionEdit` | `uuid`, `op` (1 : rename/setHome/setProfession/clearHome), `stringValue` (≤ 64 pour un nom), `pos` optionnel | 2/s/joueur | propriétaire, permissions, nom filtré à 64 caractères, home dans un chunk **existant** |
| `0x03` | `ProfileRequest` | `uuid` | 1/s/joueur | **propriétaire uniquement** ; un non-propriétaire reçoit `Ack DENIED` sans contenu (voir §3.3) |
| `0x04` | `DialogueChoice` | `uuid`, `lineId` (4), `choiceIndex` (1) | 1/s/compagnon | la ligne doit être celle proposée, non expirée (≤ 10 s) |
| `0x05` | `RosterRequest` | — | 1/10 s | connexion valide |

> Remarque : `RosterRequest` est facultatif ; le serveur pousse le roster à la connexion. Il n'existe que pour la resynchronisation après un `/reload` côté client.

### 3.2 Serveur → Client

| Disc. | Nom | Charge utile | Fréquence | Destinataires |
|---|---|---|---|---|
| `0x10` | `StatePublic` | `count` (1), puis par compagnon : `uuid`, `revision` (VarInt), `pose` (1), `emotion` (1), `workProgress` (1) — **jamais `needs`** | 2 Hz, et seulement si `revision` a changé | tout joueur trackant l'entité (propriétaire compris) |
| `0x17` | `StateOwner` | `count`, puis par compagnon : `uuid`, `revision`, `needs` compactés (3 octets), `intentClass` (1), `taskFlags` (1) | 2 Hz, si `revision` a changé | **propriétaire uniquement** |
| `0x11` | `Roster` | `count`, puis `uuid`, `name`, `profession`, `level`, `flags` | connexion + changement | propriétaire |
| `0x12` | `Bubble` | `uuid`, `emotion` (1), `text` (≤ 160), `durationTicks` (short) | 1 / 6 s / compagnon | joueurs à ≤ 32 blocs |
| `0x13` | `Fx` | `uuid`, `fxId` (1), `params` (2 octets) | regroupé avec `StatePublic` (niveau public uniquement) | idem |
| `0x14` | `Ack` | `uuid`, `commandId`, `resultCode` (1) | en réponse | demandeur |
| `0x15` | `Rules` | `maxPerPlayer`, `maxGlobal`, `decisionInterval`, `simDistance`, `bubblesEnabled` | connexion + changement de config | tous |
| `0x16` | `ProfileDetail` | `uuid`, `NBTTagCompound` sérialisé, **≤ 4 Ko** | sur demande (1 / 2 s) | **propriétaire uniquement** |

Codes de résultat `Ack` : `OK`, `NOT_OWNER`, `NOT_FOUND`, `OUT_OF_RANGE`, `UNLOADED`, `COOLDOWN`, `LIMIT_REACHED`, `INVALID`, `BUSY`, `DENIED`.

### 3.3 Niveaux de visibilité (règle de confidentialité)

Trois niveaux, et un seul par donnée. Un paquet ne mélange jamais deux niveaux. Cette section est la **référence** : `RISKS.md` R-24 et `ARCHITECTURE.md` I7 en dépendent.

**Niveau 1 — Public** (tout joueur qui tracke l'entité)
Ce qu'un joueur verrait de toute façon à l'écran, plus l'identité minimale : `uuid` (nécessaire au protocole), nom, variante visuelle, métier et niveau affichés, pose, émotion **dominante** seule, progression de travail (0-100), bulles de dialogue composées en contexte public, effets visuels.
Aucun besoin chiffré, aucun souvenir, aucune relation, aucune intention détaillée.

**Niveau 2 — Propriétaire uniquement** (`profile.ownerUuid == joueur`)
Les 5 besoins détaillés, l'humeur complète (valence/arousal + 8 émotions), la personnalité (9 traits), les compétences/XP, les souvenirs (48 entrées), les relations (32 entrées) et leurs scores, `home`, `lastKnown`, les timers, la tâche courante et sa cible, les événements récents, le `ProfileDetail` complet.
Un opérateur n'y accède pas par défaut : les commandes d'administration existent, mais elles sont tracées et n'empruntent pas les paquets de jeu.

**Niveau 3 — Interne au serveur** (jamais sérialisé vers un client)
Scores d'utilité et poids de l'arbitre, graine et état du générateur aléatoire, chemins de pathfinding et cibles intermédiaires, références d'entités, index du `ProfileRepository` et du `CompanionRuntimeRegistry`, champs `runtime` (cooldowns, dernier tick de décision), journaux de diagnostic, UUID de joueurs hors ligne, compteurs anti-spam et données de modération.

**Règles**
1. **Pas de mélange** : chaque message ne transporte que des champs d'un même niveau (`StatePublic`, `StateOwner`, `Bubble`, `ProfileDetail`, `Roster`).
2. **Filtrage à l'émission**, jamais à la réception : le serveur choisit les destinataires (`EntityTracker` + propriété). Un client ne reçoit pas un champ qu'il devrait ignorer.
3. **Le texte est un vecteur de fuite** : le composeur de dialogue reçoit deux contextes distincts — `PublicContext` (pose, émotion dominante, météo, biome, heure, métier) et `OwnerContext` (besoins, souvenirs, relations). Une réplique destinée à `Bubble` est **toujours** composée depuis `PublicContext` seul : un souvenir privé ne peut pas apparaître dans une bulle vue par un tiers.
4. **Révision partagée** : `revision` couvre les deux niveaux ; un non-propriétaire qui reçoit une révision sans les champs propriétaire ne doit pas en déduire un état incomplet — il n'affiche simplement pas ces champs.
5. **Stabilité** : changer le niveau d'un champ est un changement de `protocolVersion` (§8).
6. **Défaut fermé** : un champ ajouté sans niveau déclaré est traité comme niveau 3 (interne) tant qu'il n'est pas classé.

**Test dédié (Phase 4)** : deux clients, A propriétaire et B non propriétaire ; capture des paquets de B ; vérifier qu'aucun octet de `StateOwner` ni de `ProfileDetail` ne lui parvient, et qu'aucune bulle de B ne mentionne un souvenir ou un besoin de A.

## 4. Synchronisation

### 4.1 Ce que Forge fait déjà
`EntityTrackerEntry` gère position/rotation/vitesse selon `trackingRange` et `updateFrequency` (voir `TECHNICAL_RESEARCH.md` §2.3). On ne réimplémente **pas** la position.

### 4.2 Ce que le mod ajoute
- **Spawn data** (`IEntityAdditionalSpawnData`) : `profileUuid`, `variant`, `name`, `ownerName` — tout ce qu'il faut pour rendre l'entité immédiatement, sans attendre un état.
- **DataWatcher** : 2 valeurs chaudes seulement.
  - id 24 : `byte` = `poseId` (idle/walk/sleep/work/…)
  - id 25 : `byte` = `emotionId` (dominante)
  Ces valeurs changent rarement et bénéficient du paquet de métadonnées vanilla.
- **`StatePublic` / `StateOwner`** : scindés par niveau de visibilité (§3.3). `StatePublic` (≈ 8 octets/compagnon) part vers tous les trackers ; `StateOwner` (≈ 6 octets/compagnon) ne part que vers le propriétaire. Les deux à 2 Hz, uniquement si la révision a changé. Coût estimé : 16 compagnons ≈ 130 o (public) + 100 o (propriétaire) par envoi.
- **`revision` monotone** par compagnon : le client ignore un état dont la révision est ≤ à celle déjà appliquée. Protège contre le réordonnancement perçu et les paquets obsolètes.

### 4.3 Anti-spam de dialogue
Le serveur décide de la réplique (L1/L2) et l'envoie en `Bubble`. Il applique : 1 réplique / 6 s / compagnon, 3 / 10 s par joueur, suppression si le joueur a désactivé les bulles (`Rules`/config client). Le client n'invente jamais de réplique.

## 5. Threading — vérifié : les handlers tournent déjà sur le thread de jeu

**Fait vérifié dans le code 1.7.10 (pas dans la documentation 1.8+) : un handler `SimpleImpl` s'exécute sur le thread de jeu.**

- `FMLProxyPacket` est un `Packet` qui ne redéfinit pas `hasPriority()` ; `Packet.hasPriority()` retourne `false`. `NetworkManager.channelRead0` le met donc dans `receivedPacketsQueue` au lieu de le traiter inline.
- Cette file est drainée par `NetworkSystem.networkTick()`, appelé depuis `MinecraftServer.updateTimeLightAndEntities()` (thread `Server thread`), et côté client par `PlayerControllerMP.updateController()`, appelé depuis `Minecraft.runTick()`.
- `FMLProxyPacket.processPacket` écrit ensuite dans un `EmbeddedChannel`, qui exécute `decode`/`fromBytes` puis `SimpleChannelHandlerWrapper.channelRead0` → `onMessage` **sur le thread appelant**, c'est-à-dire le thread de jeu.

Chaîne complète, citations et numéros de lignes : `TECHNICAL_RESEARCH.md` §3.2.

Conséquence : **aucune file de hand-off n'est nécessaire, et aucune n'est prévue.** Ce qui protège réellement l'état :

1. **Validation** (indépendante du thread) : bornes de décodage, propriété, dimension, distance, chunk chargé, permissions, cooldown — voir §6.
2. **Ordre** : TCP livre dans l'ordre par connexion et la file de `NetworkManager` est FIFO ; `revision` monotone côté client écarte un état périmé. Rien à réordonner.
3. **Handler court** : `onMessage` valide et applique une intention, sans décision coûteuse (celles-ci restent dans `CompanionScheduler`, budgété). Un handler long bloque le tick, pas un autre thread.
4. **Garde défensif optionnel** : si un chemin réellement hors thread apparaît (paquet prioritaire, canal de handshake, intégration tierce, test), passer par `Minecraft.func_152344_a` côté client ou `ServerThreadUtil.addScheduledTask` de GTNHLib côté serveur — les deux exécutent immédiatement si on est déjà sur le bon thread. Aucun des deux n'est requis sur le chemin normal, et GTNHLib n'est **pas** une dépendance du mod.

**Exceptions hors thread à ne pas confondre avec notre canal** : les paquets déclarés prioritaires (`hasPriority() == true`) sont traités inline dans `channelRead0` (thread netty) ; les messages `FML|HS`/`REGISTER`/`UNREGISTER` sont traités directement par `NetworkDispatcher` (thread netty). Le canal `MIYABICOMP` n'est ni l'un ni l'autre.

⚠️ La documentation GTNH affirme l'inverse (« onMessage from its network channel ») ; cet écart est documenté et non repris comme un fait. ❓ Contrôle empirique en Phase 4 : journaliser le nom du thread dans `onMessage`.

Côté client, les handlers ne touchent qu'aux objets de rendu/HUD ; aucune action monde.

## 6. Modèle de permission et de confiance

| Règle | Détail |
|---|---|
| Propriété | `profile.ownerUuid == player.getUniqueID()`. Un non-propriétaire ne peut pas donner d'ordre. |
| Confidentialité | Trois niveaux (§3.3), filtrage **à l'émission** : aucun besoin, souvenir ou relation ne part vers un non-propriétaire, dans aucun paquet. |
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
4. Au rechargement, `ChunkEvent.Load` **inscrit** les profils dont `lastKnown` est dans ce chunk dans la file de réconciliation ; le spawn n'a lieu qu'en fin de tick serveur, après adoption d'une éventuelle entité restaurée. Protocole complet (revendication, départage, balayage) : `ARCHITECTURE.md` §4.1.
5. Si le chunk est rechargé alors que la compagnon était en pleine tâche : l'ordre est **repris** si la cible est encore valide et chargée, sinon abandonné avec un événement `TASK_FAILED` (retour au gardien si proche).

### 7.2 Déconnexion du propriétaire
Politique configurable (`ownerOfflinePolicy`) :
- `STAY` : le compagnon reste, continue sa vie locale tant que le chunk est chargé.
- `GO_HOME` (défaut) : intention « retour au foyer », puis despawn vers le profil si le foyer est atteint ou après un délai.
- `STORE` : despawn immédiat vers le profil, au foyer.

Aucun cas ne supprime le profil. La limite de population reste comptée (un joueur hors ligne ne libère pas son quota par défaut ; option `freeQuotaWhenOffline`, défaut false).

### 7.3 Reconnexion
1. `PlayerLoggedInEvent` → envoi de `Rules`, puis `Roster`.
2. Les entités déjà trackées envoient leur spawn data ; `StatePublic` (et `StateOwner` pour le propriétaire) suit sous 1 s.
3. Le client **ne réutilise aucun cache** d'une session précédente : toute vue est reconstruite.

### 7.4 Redémarrage du serveur
1. `CompanionWorldData` est chargé depuis `world/data/miyabi_companions.dat` (Overworld).
2. Les chunks rechargés recréent des entités depuis leur NBT ; chaque entité porte `profileUuid`.
3. Réconciliation : pour chaque entité `EntityCompanion` chargée, si le profil manque → l'entité se retire (log d'avertissement) ; si le profil existe → l'entité devient la projection officielle (I1), les champs critiques (nom, variante, propriétaire) sont relus **depuis le profil** pour écraser un NBT divergent.
4. Aucune duplication : la réconciliation s'appuie sur `CompanionRuntimeRegistry` (index `uuid → {entityId, dimension}`), reconstruit au chargement du monde, et sur le protocole de revendication de `ARCHITECTURE.md` §4.1 (adoption, départage par `entityId`, balayage de sûreté, `despawnReason`).

### 7.5 Ordre de chargement FML
- `preInit` : config, enregistrement de l'entité (`EntityRegistry.registerModEntity`), paquets, recettes/objets.
- `init` : enregistrement des métiers, chargement des banques de dialogue, abonnements d'événements.
- `postInit` : sélection des intégrations (`Loader.isModLoaded`), commandes.
- `serverStarted` / `worldLoad` : chargement/réconciliation des profils ; **aucune** entité spawnée avant que le monde soit prêt.
- `worldUnload` / `serverStopping` : flush des profils `dirty`. (Aucun ticket de chunk à libérer : la fonctionnalité est retirée de la v1, voir `PERFORMANCE.md` §5.)

## 8. Versionnement et compatibilité réseau

> **[DÉCISION] 3 décembre 2026 (D-P4-8, A37) :** **aucun `protocolVersion` explicite en v1**. FML refuse déjà un mod absent (`Missing mods`) et une version différente entre client et serveur ; le paquet `Hello` reste une option si le mod accepte un jour des clients de versions différentes.

- Champ `protocolVersion` (byte) dans le canal logique : un client d'une version antérieure est détecté à la connexion et reçoit un message clair (« ce serveur nécessite Miyabi Companions ≥ x.y »), plutôt qu'un comportement silencieusement faux. ⚠️ FML gère déjà le rejet des mods absents via `networkMod`/`@NetworkMod`? En 1.7.10 : déclarer `@Mod(dependencies = ...)` et un `FMLNetworkHandler` n'est pas trivial ; la voie simple est un paquet `Hello` C→S en `PlayerLoggedInEvent` côté client. ❓ à valider.
- **Règle** : un champ ajouté en fin de paquet est toléré ; un champ retiré ou réordonné impose un changement de `protocolVersion`.
- Les paquets inconnus (discriminateur non enregistré) sont ignorés par FML/SimpleImpl ; le mod ne doit pas supposer l'inverse.

## 9. Plan de tests réseau (à exécuter en Phase 3-4)

| Test | Attendu |
|---|---|
| Solo, joueur crée 16 compagnons | aucun lag perceptible, `StatePublic` ≤ 2 Hz |
| Nom du thread dans `onMessage` (log temporaire) | `Server thread` côté serveur, thread de `runTick()` côté client, jamais `Netty …` |
| 2 clients, même serveur dédié, chacun ses compagnons | chaque client ne voit que les états des compagnons trackés ; pas de fuite d'info |
| Client B non propriétaire, capture des paquets | aucun champ de `StateOwner` ni de `ProfileDetail` ; aucune bulle contenant un souvenir ou un besoin |
| Monde de test avec deux entités au même `uuid` | une seule survit au premier tick ; l'autre se détruit avec un `WARN` |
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

1. ~~Faut-il un `Hello`/`protocolVersion` explicite ?~~ **Tranché le 3 décembre 2026 (D-P4-8, A37) : non** — FML refuse déjà un mod absent et une version différente ; voir §8.
2. Les helpers VarInt de `PacketBuffer` sont-ils utilisables tels quels en 1.7.10 dans cet environnement ? ❓
3. Compression : Forge compresse-t-il le canal (`NetworkRegistry` compression threshold) ? À vérifier avant d'optimiser. ❓
4. ~~Faut-il envoyer un état aux joueurs **non** propriétaires ?~~ **Tranché** : oui, mais uniquement au niveau **public** (`StatePublic`, §3.3) — pose, émotion dominante, nom, variante, progression. Besoins, souvenirs et relations restent au propriétaire.
