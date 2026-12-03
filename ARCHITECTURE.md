# Miyabi Companions — Architecture

> Phase 0. Aucun code n'est écrit. Ce document décrit l'architecture **proposée**, avec ses invariants et ses compromis.

## 1. Vue d'ensemble

Le mod suit trois idées structurantes :

1. **Le compagnon est un profil, pas une entité.** Un `CompanionProfile` persistant porte l'identité, les besoins, les émotions, les compétences, les souvenirs et les relations. `EntityCompanion` n'est que la **projection physique** de ce profil dans un monde chargé. C'est la seule façon fiable de survivre au déchargement de chunk, aux redémarrages et aux déconnexions en 1.7.10 (voir `TECHNICAL_RESEARCH.md` §2.7).
2. **Décider et exécuter sont deux choses séparées.** Un arbitre d'intentions budgété décide *rarement* ; une petite famille de tâches d'exécution agit *chaque tick*.
3. **Le serveur est seul maître.** Le client affiche et demande ; il ne décide ni ne modifie rien d'autoritatif.

```
                        ┌──────────────────────── CLIENT ────────────────────────┐
                        │  Renderer + Modèle + Clips d'animation                 │
                        │  GUI (roster, fiche, ordres) · Bulles de dialogue      │
                        │  ClientCompanionView (état reçu, jamais autoritatif)   │
                        └───────────────▲────────────────────────┬───────────────┘
                                        │ S→C                    │ C→S
                        ┌───────────────┴────────────────────────▼───────────────┐
                        │                  RÉSEAU (SimpleNetworkWrapper)         │
                        │  validation ; exécution déjà sur le thread de jeu      │
                        └───────────────▲────────────────────────┬───────────────┘
                                        │                        │
   ┌────────────────────────────────────┴────────────────────────▼───────────────────────────┐
   │                                      SERVEUR                                             │
   │                                                                                          │
   │  CompanionScheduler (budget CPU, LOD, round-robin)                                        │
   │        │                                                                                 │
   │        ├── NeedsSystem ──► EmotionSystem ──► IntentDirector ──► BehaviorExecutor          │
   │        │        ▲                ▲                 │                    │                 │
   │        │        │                │                 │                    ▼                 │
   │        │   CompanionEventBus ◄───┴─────────────────┘            EntityAIBase (5-7 max)     │
   │        │        │                                                       │                 │
   │        │        ├──► MemoryLog (ring buffer borné)                      ▼                 │
   │        │        ├──► RelationshipMap (LRU borné)              EntityCompanion (corps)      │
   │        │        └──► DialogueEngine (L1 + L2)                          │                 │
   │        │                                                                │                 │
   │  ProfileRepository ◄──── CompanionWorldData (WorldSavedData) ◄──────────┘                 │
   │        │                                                                                 │
   │        └──► integration.* (interfaces neutres) ──► integration.gregtech (optionnel)       │
   └──────────────────────────────────────────────────────────────────────────────────────────┘
```

## 2. Découpage des modules

| Module (paquet) | Responsabilité | Ne dépend jamais de |
|---|---|---|
| `miyabicompanions` (racine) | `@Mod`, cycle de vie FML, proxies, config, commandes | client concret, GT |
| `...data` | Profil, identité, personnalité, besoins, humeur, compétences, souvenirs, relations, sérialisation NBT | monde, réseau, rendu |
| `...persistence` | `CompanionWorldData` (`WorldSavedData`), chargement/sauvegarde de l'Overworld | entités, client, réseau |
| `...lifecycle` | Spawn, réconciliation, adoption, événements Forge, application des décisions de cycle de vie | client, rendu, GT concret |
| `...sim` | Scheduler, LOD, systèmes de besoins/émotions, arbitre d'intentions | client, réseau concret |
| `...ai` | Tâches d'exécution `EntityAIBase`, navigation, capteurs | rendu, GT |
| `...social` | Directeur social (paires, cooldowns), deltas de relations | rendu |
| `...dialogue` | Contexte, banque de répliques, sélecteur, composeur local, présentation | rendu, GT |
| `...profession` | Définitions de métiers, ordres de travail, progression | GT concret |
| `...entity` | `EntityCompanion`, spawn data, NBT d'entité, projection du profil | client, GT, `persistence` |
| `...network` | Canal, paquets, codecs, validation | rendu |
| `...integration` | Interfaces neutres (`IMachineProbe`, `IItemMover`, `IIntegration`) + factory | `gregtech.*` dans les signatures publiques |
| `...integration.gregtech` | Adaptateur GT5U, **seul** endroit qui importe `gregtech.*` | — |
| `...client` | Proxies client, renderer, modèle, animation, GUI, keybinds, HUD | logique serveur |
| `...util` | NBT, maths, temps, texte | — |

Règles de dépendance (vérifiables par revue, plus tard par un test d'architecture) :
- `data` ne connaît **ni** `world` **ni** `net.minecraft.entity`.
- `persistence` connaît `data` et le monde ; il ne connaît **ni** `entity` **ni** `client`.
- `lifecycle` coordonne `data`, `persistence` et `entity` ; il ne connaît **ni** `client` **ni** le rendu.
- `sim` connaît `data` + une abstraction `CompanionWorldView` (implémentée côté serveur).
- `entity` dépend de `data`, `sim`, `ai`, `network` ; il ne dépend pas de `persistence`.
- `client` peut dépendre de tout, personne ne dépend de `client`.
- Aucun paquet hors `integration.gregtech` ne contient `import gregtech.` ou `import com.gtnewhorizon.gtnhlib.`.

## 3. Modèle de données

### 3.1 `CompanionProfile` (persistant)
| Champ | Type | Bornes / remarque |
|---|---|---|
| `uuid` | UUID | identité immuable, clé primaire |
| `ownerUuid` | UUID | **obligatoire** (décision du 30 nov. 2026) ; `null` interdit pour tout nouveau profil, voir I9 et §10.1 |
| `name` | String | ≤ 64 caractères, filtré sans couper une paire de surrogats (décision Phase 2) |
| `variant` | byte | variante visuelle (palette/accessoire) |
| `personality` | 9 × byte | curiosité, discipline, courage, intelligence, sociabilité, affection, patience, motivation, indépendance (0-100) |
| `needs` | 5 × short | satiété, énergie, confort, attention, sécurité (0-1000 pour la précision interne) |
| `mood` | 2 × byte + 8 × byte | valence/arousal + intensités émotionnelles (joie, tristesse, curiosité, peur, frustration, excitation, calme, fierté) |
| `skills` | map | ≤ 10 entrées `skillId → {xp:int, level:byte}` |
| `profession` | short | id de métier, 0 = aucun |
| `relationships` | map | ≤ 32 entrées `uuid → {score:short, flags:byte, lastSeen:long}` (LRU) |
| `memories` | ring | ≤ 48 entrées (voir §3.3) |
| `home` | dim + x/y/z (entiers) | point de retour ; pas de `BlockPos` en 1.7.10 |
| `lastKnown` | dim + x/y/z (entiers) + yaw | réapparition |
| `flags` | int | downed, following, resting, dirty |
| `lastSimTick` | long | dernière intégration besoins/émotions (base du `dt`) |
| `despawnReason` | byte | `NONE`, `UNLOAD`, `OWNER_OFFLINE`, `DEATH`, `ADMIN` — seul `UNLOAD` autorise un respawn (§4.1) |
| `timers` | int[] | cooldowns, dernier repas, dernier sommeil |
| `schemaVersion` | byte | migrations |

**Budget de taille cible** : ≤ 6 Ko NBT par compagnon → 16 compagnons = ~96 Ko par joueur, soit ~1,5 Mo pour 16 joueurs. Objectif mesuré en Phase 2, pas supposé.

### 3.2 Séparation runtime / persistance
- `CompanionRuntime` (non sauvegardé) : intention courante, cible, chemin, cooldowns, dernier tick de décision, `revision` de synchronisation, référence d'entité.
- Sur le serveur, le profil est la **source de vérité** ; l'entité lit et écrit dedans à chaque transition (pas de duplication de champs).
- Sur le client, `ClientCompanionView` contient un sous-ensemble en lecture seule (état visuel, émotion dominante, nom, variante, progression affichable).
- Le profil reste **entièrement côté serveur** : besoins détaillés, souvenirs et relations ne sont jamais sérialisés vers un client non propriétaire (niveaux de visibilité : `NETWORK_DESIGN.md` §3.3).

### 3.3 Mémoire bornée
`MemoryLog` = anneau de taille fixe (48) de `MemoryEntry { eventCode:byte, subjectUuid:UUID?, worldTime:long, valence:byte, strength:byte }`.
Règles de rétention :
1. Insertion O(1) ; si plein, l'entrée de **plus faible poids** est évincée, poids = `strength × récence × importance(eventCode)`.
2. Les événements `IMPORTANT` (premier repas préféré, sauvetage, dispute grave) ont un plancher de poids et ne sont évincés qu'en dernier.
3. Décroissance passive : à chaque chargement, `strength--` au-delà d'un seuil de temps (pas de tick par tick).
4. Aucune chaîne de texte stockée : uniquement des codes → taille fixe et pas de duplication.

### 3.4 Relations bornées
`RelationshipMap` : 32 entrées max, éviction LRU sur `lastSeen`, score -1000..1000, flags (ami, rival, peur, admiration, dette). Une relation est clé par **UUID** (pas par nom) et survit au rename.

## 4. Cycle de vie d'un compagnon

```
CRÉATION (objet « keepsake » utilisé par le gardien)
   │  vérif : limite par joueur, limite globale, nom valide, propriétaire
   ▼
PROFIL enregistré (CompanionWorldData) + ENTITÉ spawnée au point d'usage
   │
   ├── ACTIF (chunk chargé, joueur proche)      → LOD FULL
   ├── ACTIF ÉLOIGNÉ (chunk chargé, joueur loin)→ LOD NEAR
   ├── DORMANT (chunk déchargé)                 → entité détruite par vanilla,
   │                                               profil intact, aucun tick,
   │                                               « rattrapage » borné au retour
   ├── GARDE (joueur hors ligne)                → politique configurable :
   │                                               stay / go_home / store
   └── K.O. (dégâts)                            → downed, retour au foyer,
                                                   pénalités d'affection, pas de mort définitive
SUPPRESSION (commande explicite du propriétaire + confirmation)
```

Invariants à respecter dans tout le code :
- **I1** — Un `uuid` de profil désigne au plus une entité vivante par dimension.
- **I2** — Une entité porte toujours un `uuid` de profil valide ; si le profil est absent, l'entité se retire proprement (jamais de NPE, jamais de compagnon anonyme).
- **I3** — Aucun tick de simulation pour un profil dont le chunk est déchargé ; seule une fonction de rattrapage bornée s'exécute au chargement.
- **I4** — Tout changement d'état persistant marque le monde `dirty` (sauvegarde différée), jamais une écriture disque par tick.
- **I5** — Le client ne peut jamais provoquer un changement d'état sans validation serveur.
- **I6** — Aucune référence Java à une entité n'est conservée au-delà de son cycle de vie (les références sont re-résolues).
- **I7** — Aucune donnée de niveau « propriétaire » ou « interne » (`NETWORK_DESIGN.md` §3.3) n'est envoyée à un joueur non propriétaire, quel que soit le paquet.
- **I8** — Un profil n'est relié qu'à **une** entité vivante par dimension, via une revendication unique dans `CompanionRuntimeRegistry` (§4.1). Toute autre instance se détruit à la revendication.
- **I9** — Tout compagnon appartient à **exactement un joueur** : `ownerUuid` n'est jamais `null`, aucune entité ne peut vivre sans profil ni propriétaire, et il n'existe ni apparition naturelle ni œuf de spawn. Seuls `/miyabi spawn <joueur>` et l'objet Miyabi Keepsake créent un compagnon, en liant le joueur qui l'utilise. **[DÉCISION]** de l'utilisateur le 30 nov. 2026 ; l'obtention du keepsake en survie reste à étudier.

### 4.1 Protocole anti-doublon : entité restaurée vs entité recréée

**Le problème** : au rechargement d'un chunk ou au redémarrage, deux chemins peuvent créer une entité pour le même `uuid` — (a) Minecraft restaure l'entité depuis le NBT du chunk, (b) la réconciliation recrée une entité depuis `lastKnown`. Si les deux coexistent, le profil devient ambigu et le compagnon se dédouble.

**Règle unique** : le profil n'est **jamais** relié à une entité par le constructeur ni par la lecture du NBT. Il l'est uniquement par une **revendication** (`claim`) enregistrée dans `CompanionRuntimeRegistry` (index `profileUuid → {entityId, dimension}`). Une entité sans revendication n'est pas vivante pour le mod, même si elle existe dans le monde.

Étapes, dans l'ordre où elles s'exécutent réellement :

1. **Aucun spawn pendant le chargement.** `ChunkEvent.Load` et `WorldEvent.Load` ne font qu'**inscrire** des `uuid` dans une file de réconciliation. L'ordre entre la restauration NBT de vanilla et ces événements n'est pas garanti ; spawner depuis un événement de chargement produit exactement le doublon à éviter. ❓ L'ordre exact sera journalisé en Phase 2.
2. **File drainée en fin de tick serveur**, quand toutes les entités restaurées sont déjà dans `loadedEntityList`. Pour chaque `uuid` en attente : si `findLive(uuid, dim)` trouve une entité → **adoption** (on relie le runtime à l'entité existante, on ne spawne pas) ; sinon → un seul spawn.
3. **Revendication au premier tick** de l'entité :
   - `ACCEPTED` : l'entité devient la projection officielle ; les champs critiques (propriétaire, nom, variante) sont relus **depuis le profil**, qui écrase un NBT divergent.
   - `DUPLICATE` : une autre instance vivante porte déjà ce `uuid` dans cette dimension → l'entité se détruit immédiatement (`setDead()`), **sans** fusionner son NBT, avec un `WARN` citant les deux `entityId`. La revendication reste à l'instance déjà établie.
   - **Propriété vérifiée** : une revendication n'est valide que si l'entité retrouvée porte le **même UUID de profil** ; un `entityId` réutilisé par une autre entité ne suffit pas. Une revendication périmée est libérée avant de décider qu'un candidat est un doublon.
   - Départage déterministe si deux instances revendiquent dans le même tick : **le plus petit `entityId`** l'emporte (identifiants attribués de façon monotone par `EntityList`).
4. **Libération explicite**, sinon une revendication périmée bloque toute réapparition :
   - `ChunkEvent.Unload` → libération, profil `DORMANT`, `lastKnown` conservé, `despawnReason = UNLOAD` ;
   - `onDeath` / suppression par commande → libération, `despawnReason = DEATH | ADMIN` ;
   - changement de dimension → libération dans l'ancienne dimension **avant** la revendication dans la nouvelle.
   - **États terminaux** : `DEATH` et `ADMIN` ne sont jamais écrasés par un déchargement de chunk ou une libération de dimension ; une entité restaurée dans ces états est retirée.
   - **Déconnexion du propriétaire** : la politique `ownerOfflinePolicy` décide du sort des profils non terminaux. `STAY` ne touche à rien ; `STORE` range immédiatement le profil au foyer (`lastKnown` = foyer, `despawnReason = OWNER_OFFLINE`, entité vivante retirée) ; `GO_HOME` applique ce rangement après `ownerOfflineGoHomeDelayTicks` ticks, ou immédiatement si le compagnon est déjà au foyer ou n'a plus d'entité. À la reconnexion, `OWNER_OFFLINE` repasse à `UNLOAD` et le profil est remis en file ; aucun respawn n'a lieu tant que le profil reste `OWNER_OFFLINE`.
5. **Balayage de sûreté** (1×/s, thread serveur) : toute revendication dont l'entité est `isDead`, introuvable par `getEntityByID`, dans une autre dimension, ou dont l'UUID de profil diffère est supprimée. C'est le filet pour les destructions que vanilla effectue sans passer par nos hooks.
6. **Respawn conditionnel** : la réconciliation ne recrée une entité que si `despawnReason == UNLOAD` et qu'aucune revendication valide n'existe, **même dans une autre dimension**. Un compagnon rangé (`STORE`), mort (`DEATH`) ou supprimé (`ADMIN`) ne réapparaît pas parce qu'un chunk se recharge.
7. **I2 avec délai de grâce** : une entité dont le profil est introuvable ne se supprime pas au premier tick (les données du monde peuvent être encore en chargement) ; elle réessaie pendant 100 ticks, puis se retire avec un `WARN`.

**Conséquences de conception** : le registre n'est manipulé que sur le thread serveur (aucun verrou) ; `spawnFromProfile` est idempotent par construction (`findLive` avant spawn) ; aucune entité ne conserve de référence vers son profil (§3.2), seulement le `uuid`.

**Tests associés** (Phase 2) : monde de test contenant deux entités au même `uuid` → une seule survit, l'autre est détruite avec un log ; 100 cycles chargement/déchargement → jamais deux entités ; redémarrage pendant une tâche → une entité et tâche reprise ; `STORE` puis rechargement → aucune réapparition.

**Migration Phase 1** : une entité sans profil dont l'UUID de profil est lu depuis le NBT, et dont le profil est absent des données, reçoit un profil `NONE` marqué `FLAG_LEGACY_ADOPTED` (`LegacyProfileFactory`). Le propriétaire, le nom, la variante et la position courante sont repris tels quels ; **un propriétaire est obligatoire** (I9) et une entité dont le NBT n'en contient pas n'est pas adoptée. L'entité est ensuite revendiquée et adoptée normalement. Un UUID non persisté interdit aussi la migration : l'entité reste retirée après le délai de grâce. `legacyMigrationEnabled` (défaut vrai) permet de désactiver ce comportement.

**Migration Phase 1 sans propriétaire — décision appliquée.** L'invariant I9 rend incompatibles les entités Phase 1 dont le NBT ne contient aucun propriétaire ; avant I9, le code les adoptait avec `ownerUuid = null` (`LegacyProfileFactory` acceptait `null`, `ProfileRepository` entretenait un index `unowned`).

**[DÉCISION] du 30 novembre 2026 — option (a) + schéma strict.** Refuser la migration quand le propriétaire manque, et exiger `ownerMost`/`ownerLeast` dans le schéma NBT strict, à la lecture comme à l'écriture. Le propriétaire est écrit au spawn depuis le premier commit Phase 1 (`2dd9a45`), donc les compagnons Phase 1 légitimes ne sont pas concernés ; un profil sans propriétaire ne peut venir que d'une anomalie (`/summon`, NBT édité, corruption). Contrôle en lecture seule du 30 nov. 2026 : 12 profils (8 dans `world-t4`, 1 dans `test phase 2`, 3 dans `test phase 2(2)`), **0 sans propriétaire** — aucun `.dat` connu ne serait invalidé.

Alternatives documentées, **écartées pour l'instant** : (b) commande administrative d'attribution du propriétaire avant adoption, à réserver à la réparation d'un monde anomal ; (c) exception `FLAG_LEGACY_ADOPTED` avec `null`, qui contredit I9 et laisse des compagnons hors politique hors-ligne. La décision est implémentée le 30 novembre 2026 : `canMigrateLegacy` exige un propriétaire, `LegacyProfileFactory` le refuse nul, et le schéma NBT l'exige en lecture comme en écriture. En complément, `CompanionWorldData` refuse de réinscrire une instance vide quand le fichier `.dat` existe mais n'a pas pu être lu (quarantaine `MapStorage`, observée en T6-08).

**Diagnostic** : `/miyabi debug` propose `profile <uuid>`, `profiles [limite]`, `owner <joueur>`, `nearby [rayon]`, `stats`, `scan [rayon]`, `lifecycle <uuid>` et `despawn <uuid>`. Les sept premières sont en lecture seule ; `despawn` retire une entité et marque le profil `ADMIN`. `ProfileDump` reste pur et testé sans monde ; les commandes sont réservées aux OP.

## 5. Simulation

### 5.1 Systèmes
- `NeedsSystem` : décroissance continue mais calculée en **temps de monde écoulé**, pas par tick. `dt` = ticks depuis le dernier calcul (borné à une valeur max pour éviter les sauts après une absence). Conséquence : la fréquence d'échantillonnage (FULL ou NEAR) ne change pas le résultat, seulement sa précision — voir `PERFORMANCE.md` §4.1.
- `EmotionSystem` : humeur dérivée des besoins, des événements récents et de la personnalité, avec inertie (les émotions montent vite, retombent lentement). Deux compagnons de personnalité différente réagissent différemment au même événement par pondération.
- `IntentDirector` : évalue un petit ensemble d'intentions concurrentes par **fonction d'utilité** :

```
score(intent) = Σ (poids_personnalité × besoin_normalisé)
              + bonus_contexte (danger, propriétaire proche, tâche en cours)
              − coût (fatigue, distance, risque, peur)
              × multiplicateur_relation(confiance)
```
Chaque intention a un **seuil d'hystérésis** pour éviter le yo-yo entre deux activités.
- `BehaviorExecutor` : traduit l'intention en 0-1 tâche active, avec `setMutexBits` explicites (MOVE=1, LOOK=2, INTERACT=4, WORK=8). Une seule tâche d'exécution active à la fois dans la v1.
- `CompanionEventBus` : événements de domaine (`INTERACTED`, `FED`, `SLEPT`, `TASK_DONE`, `TASK_FAILED`, `DANGER`, `SOCIALIZED`, `IGNORED_LONG_TIME`, `RETURNED_HOME`) → mémoire, relations, émotions, XP, dialogue. Découplé : les systèmes s'abonnent, aucun appel en dur.

### 5.2 Priorités et interruptions
Ordre strict :
1. **Réflexe** (danger immédiat, dégâts, lave, chute) — évalué souvent, très bon marché, peut interrompre tout.
2. **Survie** (s'effondrer de fatigue, faim critique) — interruptible uniquement par 1.
3. **Ordre du gardien** (avec vérification de faisabilité).
4. **Travail en cours** (profession).
5. **Social**.
6. **Idle / flânerie / jeu**.

Une intention ne peut interrompre une intention de niveau supérieur que si celle-ci n'est pas `nonInterruptible`. Le gardien reçoit toujours un retour (`Ack`) si son ordre a été refusé, avec un code de raison.

### 5.3 Rattrapage après absence (« offline catch-up »)
Au chargement d'un profil, on applique **une seule fois** une fonction bornée :
`needs = clamp(needs − taux × min(elapsedTicks, CAP))`.
`CAP` par défaut = 1 journée Minecraft (24 000 ticks), configurable. Objectif : le compagnon n'est ni « mort de faim » après une semaine d'absence, ni intact après une nuit. Les souvenirs ne se créent pas pendant l'absence (on n'invente pas d'événements).

## 6. Dialogue (architecture)

Trois couches, comme demandé :
1. **L1 — banque de répliques** : `DialogueTemplate` sérialisé en JSON dans les ressources, tags (émotion, besoin, relation, métier, moment, biome, météo), slots typés. Chargé au démarrage, immuable, indexé par tags pour éviter un parcours complet.
2. **L2 — composeur local** : sélection filtrée + pondérée (personnalité, intensité, récence, cooldown par catégorie), puis composition de 1-3 clauses (ouverture + noyau + clôture) avec règles grammaticales et limites de longueur. Déterministe à graine fixée pour les tests.
3. **L3 — IA externe** : `DialogueProvider` avec `LocalProvider` par défaut et `DisabledByDefaultHttpProvider` (opt-in serveur, timeout court, aucune donnée de position/nom transmise, repli silencieux). Jamais requis pour jouer.

Présentation : bulle au-dessus de la tête (rendu client) + ligne optionnelle dans le chat, configurable, avec anti-spam (1 réplique / 6 s / compagnon, 3 / 10 s par joueur, appliqué côté serveur — voir `NETWORK_DESIGN.md` §4.3).

## 7. Rendu, modèles, animations

- `ModelCompanion extends ModelBase` : hiérarchie de `ModelRenderer` (tête, cheveux, oreilles, torse, bras ×2, jambes ×2, jupe/accessoire, queue) — proportions chibi (tête ≈ 40 % de la hauteur), hauteur finale ≈ 0,9-1,0 bloc.
- `RenderCompanion extends RenderLiving` : texture par variante, ombre réduite, `preRenderCallback` pour l'échelle, `passSpecialRender` pour le nom (configurable).
- `AnimationClip` immuable : canaux `(partId, axis, keyframes[])`, durées en ticks, easing (linéaire, ease-in-out, overshoot léger). `AnimationPlayer` mélange 2 clips (poids) + locomotion vanilla.
- Clips minimum v1 : `idle`, `walk`, `run`, `sit`, `sleep`, `work`, `carry`, `happy`, `sad`, `angry`, `scared`, `wave`.
- Aucune allocation par frame ; aucune classe client chargée côté serveur (tout derrière le `ClientProxy`).
- **La cible de rendu (≤ 1 ms ajoutée pour 16 compagnons) est une hypothèse**, à mesurer avec les modèles, animations et expressions finaux dans le pack complet — pas avec une entité de test, et pas en run de dev (`PERFORMANCE.md` §2 et §10.6).

## 8. Intégration GTNH

- Contrat neutre : `IMachineProbe` (`probe(WorldView, pos) → MachineStatus`), `IItemMover` (`insert(...) → Result`), `IIntegration` (`id()`, `isAvailable()`).
- `IntegrationRegistry` choisit les implémentations au `postInit` selon `Loader.isModLoaded`.
- `integration.gregtech` : lecture d'état via `IGregTechTileEntity#getMetaTileEntity()`, `IFluidHandler` pour les fluides, `IInventory`/`ISidedInventory` pour les inventaires exposés ; insertion **respectant les règles du conteneur**.
- Aucun contournement de tier, aucune recette, aucune énergie, aucun spawn d'items.

## 9. Configuration

Fichier `config/miyabicompanions.cfg` (Forge `Configuration`), catégories :

| Catégorie | Clés (extrait) | Défaut | Validation |
|---|---|---|---|
| `general` | `maxCompanionsPerPlayer`, `maxGlobalCompanions`, `allowCompanionDeletion` | 16 / 128 / true | 1-64 / 1-4096 |
| `simulation` | `decisionIntervalTicks`, `needsDecayScale`, `offlineCatchUpCapTicks`, `simulationDistance` | 20 / 1.0 / 24000 / 96 | 5-200 / 0.1-5.0 / 0-240000 / 16-256 |
| `performance` | `tickBudgetMicros`, `maxDecisionsPerTick`, `enableLod`, `pathBudgetMicros`, `maxReflexPerTick` | 2000 / 8 / true / 150 / 4 | 200-20000 / 1-64 / 20-2000 / 1-16 |
| `dialogue` | `bubblesEnabled`, `chatEnabled`, `minIntervalTicks`, `allowExternalProvider` | true / false / 120 / false | — |
| `integration` | `enableGregTech`, `maxMonitoredMachines`, `machinePollIntervalTicks` | true / 8 / 40 | — |
| `limits` | `maxMemories`, `maxRelationships` | 48 / 32 | 8-128 / 4-64 |

> **[DÉCISION] 3 décembre 2026 (D-P4-11, A37/A38) — plafond et cible sont deux choses différentes.** `tickBudgetMicros = 2000` est le **plafond dur** par tick (2 ms) : on ne l'entame pas s'il ne reste pas assez de temps, et un dépassement est borné puis repayé au tick suivant. La **cible** de performance reste **≤ 0,5 ms/tick en moyenne** pour 16 compagnons (`PERFORMANCE.md` §2) : c'est le régime stable attendu, mesuré sur 1 200 ticks. Le plafond borne le **pire** tick, la cible décrit le tick **moyen** ; les deux se mesurent séparément (`/miyabi debug perf` : `maxOvershootMicros` d'un côté, moyenne de l'autre). Ce plafond n'entre en vigueur qu'avec le **scheduler budgété de la Phase 4b** ; la **Phase 4a** n'applique qu'un plafond de décisions par tick (`maxDecisionsPerTick`), et les clés `enableLod` et `pathBudgetMicros` ne prennent effet qu'en 4b (`PHASE4_PREPARATION.md` §6 bis).

Règles : toute valeur hors bornes est **bornée** avec un avertissement dans le log (jamais de crash) ; la config serveur est autoritative ; un sous-ensemble (limites, intervalles, activation des bulles) est envoyé au client à la connexion (`Rules` packet) pour que l'UI reste cohérente.

Il n'existe **aucune clé de chargement de chunk** : la fonctionnalité est retirée de la v1 (`PERFORMANCE.md` §5).

## 10. Décisions d'architecture

### 10.1 Décidé par l'utilisateur (27 nov. 2026)

1. **Cible d'exécution** : **GTNH 2.9.2 sur JVM Java 8**, client et serveur dédié, contrainte d'hébergement. Détail et preuves : `COMPATIBILITY.md` §1.1.
2. **Identité visuelle** : **un seul archétype « Mini Miyabi », décliné en variantes** (palettes/accessoires) pour la v1. Pas plusieurs silhouettes distinctes.
3. **Périmètre de la v1** : compagnons, besoins, émotions, personnalité, IA autonome, ordres, dialogue local, persistance et multijoueur.
4. **Hors v1, reporté à des phases ultérieures** : métiers Minecraft (Phase 7) et intégration GregTech avancée (Phase 8).
5. **Licence** : **volontairement non tranchée**. Aucune licence n'est choisie sans accord explicite de l'utilisateur ; conséquences pratiques tant que la décision n'est pas prise : pas de fichier `LICENSE`, en-têtes de fichiers neutres, pas de publication Maven/Modrinth (`ROADMAP.md` Phase 1 et 10, `TOOLS.md` §7).
6. **Propriété obligatoire** (30 nov. 2026) : tout compagnon appartient à un joueur ; aucun compagnon sauvage, aucune apparition naturelle, aucun œuf de spawn. La création passe uniquement par une commande ou par l'objet Miyabi Keepsake, qui lient le joueur utilisateur. L'obtention du keepsake en survie est reportée à une étude ultérieure. Voir I9 (§4) et les points à trancher (§4.1 et §10.2).

### 10.2 Restant à trancher

| Sujet | Quand | Impact |
|---|---|---|
| **Licence et publication** | avant la Phase 10 (release) — pas bloquant avant | `LICENSE`, en-têtes, publication |
| **Dépendance runtime supplémentaire** (LLibrary, GeckoLib, ModularUI…) | seulement si un besoin réel apparaît | [`RISKS.md`](RISKS.md) R-9, R-11 ; hors v1 par défaut |
| **Dialogue IA externe (Phase 11)** | après la Phase 5, décision explicite | optionnelle, désactivée par défaut |
| **Migration Phase 1 sans propriétaire** (I9) | implémentée le 30 nov. 2026 | **[DÉCISION]** refus si le propriétaire manque ; l'option (b) d'attribution administrative reste un outil de réparation (§4.1) |
| **Validation au chargement d'un profil sans propriétaire** (I9) | implémentée le 30 nov. 2026 | **[DÉCISION]** propriétaire exigé par le schéma NBT strict et refus d'écriture d'une instance vide quand le `.dat` existe (§4.1) |
