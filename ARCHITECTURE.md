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
| `...sim` | Scheduler, LOD, systèmes de besoins/émotions, arbitre d'intentions | client, réseau concret |
| `...ai` | Tâches d'exécution `EntityAIBase`, navigation, capteurs | rendu, GT |
| `...social` | Directeur social (paires, cooldowns), deltas de relations | rendu |
| `...dialogue` | Contexte, banque de répliques, sélecteur, composeur local, présentation | rendu, GT |
| `...profession` | Définitions de métiers, ordres de travail, progression | GT concret |
| `...entity` | `EntityCompanion`, spawn data, NBT d'entité, cycle de vie | client, GT |
| `...network` | Canal, paquets, codecs, validation | rendu |
| `...integration` | Interfaces neutres (`IMachineProbe`, `IItemMover`, `IIntegration`) + factory | `gregtech.*` dans les signatures publiques |
| `...integration.gregtech` | Adaptateur GT5U, **seul** endroit qui importe `gregtech.*` | — |
| `...client` | Proxies client, renderer, modèle, animation, GUI, keybinds, HUD | logique serveur |
| `...util` | NBT, maths, temps, texte | — |

Règles de dépendance (vérifiables par revue, plus tard par un test d'architecture) :
- `data` ne connaît **ni** `world` **ni** `net.minecraft.entity`.
- `sim` connaît `data` + une abstraction `CompanionWorldView` (implémentée côté serveur).
- `entity` dépend de `data`, `sim`, `ai`, `network`.
- `client` peut dépendre de tout, personne ne dépend de `client`.
- Aucun paquet hors `integration.gregtech` ne contient `import gregtech.` ou `import com.gtnewhorizon.gtnhlib.`.

## 3. Modèle de données

### 3.1 `CompanionProfile` (persistant)
| Champ | Type | Bornes / remarque |
|---|---|---|
| `uuid` | UUID | identité immuable, clé primaire |
| `ownerUuid` | UUID | propriétaire ; `null` = compagnon sauvage/abandonné |
| `name` | String | ≤ 32 caractères, filtré |
| `variant` | byte | variante visuelle (palette/accessoire) |
| `personality` | 9 × byte | curiosité, discipline, courage, intelligence, sociabilité, affection, patience, motivation, indépendance (0-100) |
| `needs` | 5 × short | satiété, énergie, confort, attention, sécurité (0-1000 pour la précision interne) |
| `mood` | 2 × byte + 8 × byte | valence/arousal + intensités émotionnelles (joie, tristesse, curiosité, peur, frustration, excitation, calme, fierté) |
| `skills` | map | ≤ 10 entrées `skillId → {xp:int, level:byte}` |
| `profession` | short | id de métier, 0 = aucun |
| `relationships` | map | ≤ 32 entrées `uuid → {score:short, flags:byte, lastSeen:long}` (LRU) |
| `memories` | ring | ≤ 48 entrées (voir §3.3) |
| `home` | dim + BlockPos | point de retour |
| `lastKnown` | dim + BlockPos + yaw | réapparition |
| `flags` | int | downed, following, resting, keepLoaded, dirty |
| `timers` | int[] | cooldowns, dernier repas, dernier sommeil |
| `schemaVersion` | byte | migrations |

**Budget de taille cible** : ≤ 6 Ko NBT par compagnon → 16 compagnons = ~96 Ko par joueur, soit ~1,5 Mo pour 16 joueurs. Objectif mesuré en Phase 2, pas supposé.

### 3.2 Séparation runtime / persistance
- `CompanionRuntime` (non sauvegardé) : intention courante, cible, chemin, cooldowns, dernier tick de décision, `revision` de synchronisation, référence d'entité.
- Sur le serveur, le profil est la **source de vérité** ; l'entité lit et écrit dedans à chaque transition (pas de duplication de champs).
- Sur le client, `ClientCompanionView` contient un sous-ensemble en lecture seule (état visuel, émotion dominante, nom, variante, progression affichable).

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

## 5. Simulation

### 5.1 Systèmes
- `NeedsSystem` : décroissance continue mais calculée en **temps de monde écoulé**, pas par tick. `dt` = ticks depuis le dernier calcul (borné à une valeur max pour éviter les sauts après une absence).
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
| `performance` | `tickBudgetMicros`, `maxDecisionsPerTick`, `enableLod`, `keepLoadedWhenWorking` | 2000 / 8 / true / false | 200-20000 / 1-64 |
| `dialogue` | `bubblesEnabled`, `chatEnabled`, `minIntervalTicks`, `allowExternalProvider` | true / false / 120 / false | — |
| `integration` | `enableGregTech`, `maxMonitoredMachines`, `machinePollIntervalTicks` | true / 8 / 40 | — |
| `limits` | `maxMemories`, `maxRelationships` | 48 / 32 | 8-128 / 4-64 |

Règles : toute valeur hors bornes est **bornée** avec un avertissement dans le log (jamais de crash) ; la config serveur est autoritative ; un sous-ensemble (limites, intervalles, activation des bulles) est envoyé au client à la connexion (`Rules` packet) pour que l'UI reste cohérente.

## 10. Décisions d'architecture

**Décidé par l'utilisateur** : cible **GTNH 2.9.2 exécutée sur JVM Java 8**, client et serveur dédié (contrainte d'hébergement). Détail et preuves : `COMPATIBILITY.md` §1.1.

**Encore ouvertes** (à trancher avant la phase concernée) :

1. **Identité visuelle** : un seul archétype « Mini Miyabi » décliné en variantes (palettes/accessoires), ou plusieurs silhouettes distinctes dès la v1 (coût artisanal nettement supérieur). → avant la Phase 9.
2. **Périmètre de la v1** : compagnons + besoins + IA + dialogue + persistance + multi (recommandé), en repoussant les métiers GT à une phase ultérieure. → avant la Phase 1.
3. **Licence et publication** : MIT (comme le template GTNH) ou autre ; impacte `LICENSE`, l'en-tête des fichiers et la publication Maven/Modrinth. → avant la Phase 1.
