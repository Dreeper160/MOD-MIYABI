# Miyabi Companions — Préparation de la Phase 3

> **Statut : [DÉCISION] préparation demandée par l'utilisateur le 30 novembre 2026 (option A).**
> Ce document est un **plan de conception**. Il ne contient aucun code, ne modifie aucune dépendance
> et n'autorise pas l'implémentation : chaque lot devra être autorisé séparément.
>
> **Sources principales** : `ROADMAP.md` (Phase 3), `ARCHITECTURE.md` (§3, §5, §7),
> `PERFORMANCE.md` (§4), `NETWORK_DESIGN.md` (§3.3), `RISKS.md`, `COMPATIBILITY.md`,
> `CURRENT_STATE.md` (A21) et le code Phase 2 (`CompanionProfile`, `CompanionProfileNbt`,
> `ProfileMigrations`, `ProfileDump`, `CommandMiyabi`).
>
> **Légende** : **[FAIT]** vérifié dans un document ou un fichier · **[HYPOTHÈSE]** plausible,
> non vérifié · **[PROPOSITION]** soumis à validation · **[DÉCISION]** validé par l'utilisateur ·
> **[INCONNU]** information indisponible.

---

## 1. Résumé exécutif

La Phase 3 doit donner au compagnon une **vie interne lisible** : cinq besoins, huit émotions,
neuf traits de personnalité et un bus d'événements de domaine. Elle ne doit **pas** encore décider
d'actions, se déplacer, parler, afficher un HUD réseau ni charger un modèle final.

Le plan repose sur quatre principes :

1. **Le profil reste la source de vérité** ; l'entité n'est qu'une projection.
2. **Tout est calculé côté serveur**, en temps de monde écoulé (`dt`), jamais par tick et jamais
   à partir d'une donnée client.
3. **La Phase 3 est une phase de simulation et de persistance**, pas une phase de gameplay :
   les actions de nourrissage, de repos et de dialogue appartiennent aux Phases 4 et 5.
4. **La décision GeckoLib/Blockbench est un point de passage obligé avant la Phase 4**, mais elle
   ne doit pas ajouter de dépendance pendant la Phase 3.

### 1.1 Ce qui change par rapport à la formulation initiale de la Phase 3

La préparation met en évidence trois ambiguïtés qu'il faut trancher avant d'écrire du code :

| Sujet | Formulation actuelle | Problème | Proposition par défaut |
|---|---|---|---|
| HUD client | « HUD/fiche de debug (client) : jauges, émotion dominante, traits » | Les besoins sont côté serveur ; aucun paquet `StateOwner` n'existe avant la Phase 4. Un HUD nécessite donc du réseau dès la Phase 3. | **Fiche de debug serveur** en Phase 3 ; **HUD client en Phase 4**, avec `StateOwner`. |
| Compagnon ignoré | « manifeste un besoin d'attention (message/bulle) » | La bulle et le dialogue sont en Phase 5 ; la Phase 3 n'a pas de composeur de dialogue. | **Notification chat au propriétaire**, limitée en fréquence, en Phase 3 ; bulle en Phase 5. |
| Compagnon « nourri » | Test de 3 jours avec un compagnon nourri et un compagnon ignoré | Aucune action de nourrissage ou de repos n'existe avant la Phase 4. | **Injection debug + simulation headless** en Phase 3 ; test de gameplay naturel en Phase 4. |
| Restauration des besoins | Le plan ne définit que la décroissance ; `FED` et `SLEPT` ne touchent que les émotions. | Un compagnon suivi ne peut jamais remonter sa satiété, son énergie, son confort ni son attention ; le test « suivi » est impossible. | **Table d'effets besoins par événement**, API `restore`, attention de proximité et sécurité passive ; validation par événements synthétiques. |

Les trois arbitrages de périmètre restent les **points de décision D-P3-1 à D-P3-3** (§11). La
restauration des besoins est une **correction de conception**, pas une option : elle est définie au
§5.2.1 et s'applique à tous les scénarios.

---

## 2. Périmètre

### 2.1 Inclus

- Les **cinq besoins** : satiété, énergie, confort, attention, sécurité, avec leur **décroissance et leur restauration**.
- Les **huit émotions** : joie, tristesse, curiosité, peur, frustration, excitation, calme, fierté,
  avec valence et arousal.
- Les **neuf traits** : curiosité, discipline, courage, intelligence, sociabilité, affection,
  patience, motivation, indépendance.
- Un **bus d'événements de domaine** synchrone, côté serveur.
- La **décroissance par temps écoulé**, le **rattrapage borné** après absence et l'intégration
  dans le cycle serveur.
- Le **schéma 2** du profil et la **migration 1 → 2** (activation de STAB-02).
- Une **fiche de debug** lisible : besoins, émotions, traits, dernier tick de simulation.
- Des **tests unitaires purs**, une **simulation headless de 3 jours** et une validation en jeu
  sur serveur dédié.
- Une **notification chat** au propriétaire pour un besoin critique, si D-P3-3 le confirme.

### 2.2 Exclu

- Toute décision d'action, tout pathfinding, tout ordre et tout `IntentDirector` : **Phase 4**.
- Tout paquet réseau, tout HUD client et toute synchronisation d'état : **Phase 4** par défaut.
- Tout dialogue, toute bulle et tout composeur de répliques : **Phase 5**.
- Les souvenirs, relations, compétences et métiers : phases ultérieures.
- Le modèle final, les animations, les sons et les particules : **Phase 9**.
- GeckoLib, Blockbench, MCP et toute dépendance runtime : **hors Phase 3**, décision avant Phase 4.
- Les actions de nourrissage, de repos, de jeu et d'interaction avec inventaire : **Phase 4**.

### 2.3 Non-objectifs de qualité

La Phase 3 ne cherche pas à « finir » l'équilibrage des besoins. Les taux initiaux sont des
**valeurs de travail**, configurables et calibrées pendant les tests. Une phase 3 dont les valeurs
sont plausibles mais non définitives est un succès ; une phase 3 qui bloque sur l'équilibrage final
est un échec de découpage.

---

## 3. Dépendances

### 3.1 Dépendances déjà satisfaites

| Dépendance | État | Preuve / limite |
|---|---|---|
| Phase 2 close avec dérogations | **[DÉCISION]** A21, 30 nov. 2026 | 20/20 P0 OK ; 29 OK, 1 N/A, 1 couvert, 1 limite, 1 non testé sur 33 |
| `CompanionProfile` persistant | **[FAIT]** | Champs minimaux ; `CURRENT_SCHEMA_VERSION = 1` |
| Codec NBT strict | **[FAIT]** | `CompanionProfileNbt` ; champs inconnus et versions futures refusés |
| Mécanisme de migration | **[FAIT]** | `ProfileMigrations.migrate(...)` ; aucune étape réelle n'est encore branchée |
| Cycle de vie et revendications | **[FAIT]** | `CompanionLifecycle`, `CompanionRuntimeRegistry`, tests Phase 2 |
| Commandes de diagnostic | **[FAIT]** | `/miyabi debug profile`, `profiles`, `stats`, etc. |
| Tests JUnit 4 | **[FAIT]** | 88 tests au dernier état documenté (A15) ; non relancés dans cette préparation |
| Monde de référence | **[FAIT]** | `world-t4` : 11 profils, `.dat` 673 octets, SHA-256 `ec20caf…` |

### 3.2 Dépendances à créer par la Phase 3

| Dépendance | Pourquoi | Ticket |
|---|---|---|
| Types de domaine purs | Éviter que les systèmes dépendent de Minecraft | P3-01 |
| Schéma 2 et migration | Les champs besoins/émotions/traits n'existent pas au schéma 1 | P3-02 |
| `Personality` déterministe | Deux compagnons doivent réagir différemment sans hasard par tick | P3-03 |
| `NeedsSystem` | Décroissance, restauration et bornes | P3-04 |
| `EmotionSystem` | Humeur dérivée, inertie, personnalité | P3-05 |
| `CompanionEventBus` | Découplage des réactions | P3-06 |
| Pilote de simulation minimal | Faire tourner les systèmes sans attendre le scheduler Phase 4 | P3-07 |
| Fiche de debug / injection | Rendre la Phase 3 observable et testable sans action de gameplay | P3-08 |
| Tests et validation | Prouver les invariants | P3-10 |
| Décision GeckoLib | Éviter d'engager la Phase 4 sur un pipeline rejeté | P3-DEC-01 |

### 3.3 Contraintes techniques existantes à respecter

- **Java 8 à l'exécution** : pas d'API Java 9+ ; bytecode major 52.
- **Serveur-authoritative** : aucun calcul de besoin côté client.
- **Aucun chargement de chunk** : ne jamais appeler `getBlock`/`getTileEntity` pour simuler un
  compagnon ; utiliser les revendications et les entités déjà chargées.
- **Aucune classe client** dans `data`, `sim`, `persistence`, `lifecycle` ou `entity`.
- **Aucune dépendance runtime nouvelle** pendant la Phase 3.
- **NBT strict** : tout champ nouveau doit être ajouté au schéma, typé, borné et testé.
- **Budget** : 16 compagnons doivent rester négligeables ; toute mesure doit être faite sur Java 8.

---

## 4. Modèle de données (schéma 2)

### 4.1 Types stables

Les identifiants numériques sont **persistés** : ils ne doivent jamais être réordonnés ni réutilisés.

#### Besoins — `NeedType` (5)

| Id | Nom technique | Nom français | Plage | Rôle |
|---|---|---|---|---|
| 0 | `SATIETY` | satiété | 0–1000 | faim |
| 1 | `ENERGY` | énergie | 0–1000 | fatigue / sommeil |
| 2 | `COMFORT` | confort | 0–1000 | environnement, abri |
| 3 | `ATTENTION` | attention | 0–1000 | lien social avec le propriétaire |
| 4 | `SAFETY` | sécurité | 0–1000 | danger perçu, dégâts |

- 0 = besoin critique, 1000 = besoin pleinement satisfait.
- Seuil critique proposé : **200** ; seuil d'alerte : **350**.
- L'ordre et les identifiants sont figés par un test.

#### Émotions — `EmotionType` (8)

| Id | Nom technique | Nom français |
|---|---|---|
| 0 | `JOY` | joie |
| 1 | `SADNESS` | tristesse |
| 2 | `CURIOSITY` | curiosité |
| 3 | `FEAR` | peur |
| 4 | `FRUSTRATION` | frustration |
| 5 | `EXCITEMENT` | excitation |
| 6 | `CALM` | calme |
| 7 | `PRIDE` | fierté |

Chaque intensité est un entier **0–100**. La valence est un entier **−100 à +100** ; l'arousal
est un entier **0–100**. L'émotion dominante est celle d'intensité maximale ; les égalités sont
résolues par l'ordre fixe ci-dessus (jamais par l'ordre d'une `HashMap`).

#### Traits — `PersonalityTrait` (9)

| Id | Nom technique | Nom français |
|---|---|---|
| 0 | `CURIOSITY` | curiosité |
| 1 | `DISCIPLINE` | discipline |
| 2 | `COURAGE` | courage |
| 3 | `INTELLIGENCE` | intelligence |
| 4 | `SOCIABILITY` | sociabilité |
| 5 | `AFFECTION` | affection |
| 6 | `PATIENCE` | patience |
| 7 | `MOTIVATION` | motivation |
| 8 | `INDEPENDENCE` | indépendance |

Chaque trait est un entier **0–100**. Un profil neuf reçoit une personnalité **déterministe**
dérivée de son UUID (pas de `Random` global, pas de valeur différente après rechargement).

#### Événements — `CompanionEventType` (9)

Les événements de domaine ont aussi des identifiants stables, indépendants de Minecraft. Ils sont
utilisés par le bus, les émotions et la table de restauration ; ils ne doivent jamais être réordonnés.

| Id | Nom technique |
|---|---|
| 0 | `INTERACTED` |
| 1 | `FED` |
| 2 | `SLEPT` |
| 3 | `TASK_DONE` |
| 4 | `TASK_FAILED` |
| 5 | `DANGER` |
| 6 | `SOCIALIZED` |
| 7 | `IGNORED_LONG_TIME` |
| 8 | `RETURNED_HOME` |

### 4.2 Champs persistants ajoutés

| Champ NBT | Type | Contenu | Contrainte |
|---|---|---|---|
| `needs` | `int[5]` | valeurs dans l'ordre `NeedType` | longueur 5, chaque valeur 0–1000 |
| `personality` | `byte[9]` | valeurs dans l'ordre `PersonalityTrait` | longueur 9, chaque valeur 0–100 |
| `mood` | `byte[10]` | valence, arousal, puis 8 émotions | longueur 10, bornes par composant |
| `lastNeedsTick` | `long` | dernier tick d'intégration des besoins | ≥ 0 ; `0` = jamais initialisé |
| `lastMoodTick` | `long` | dernier tick d'intégration des émotions | ≥ 0 ; `0` = jamais initialisé |

Pourquoi deux horodatages : la Phase 4 prévoit des besoins toutes les 20 ticks et des émotions
toutes les 40 ticks en `NEAR`. Un seul `lastSimTick` ferait perdre du `dt` à l'un des deux systèmes.
Le champ `lastSimTick` de `ARCHITECTURE.md` est donc remplacé, à l'implémentation, par ces deux
champs ; la documentation devra être mise à jour en même temps que le code.

### 4.3 Valeurs par défaut et migration 1 → 2

La migration s'applique aux profils existants qui n'ont aucun de ces champs.

| Champ | Valeur par défaut | Justification |
|---|---|---|
| `needs` | `{800, 800, 700, 600, 800}` | compagnon fraîchement créé, ni affamé ni en crise |
| `personality` | dérivée de l'UUID, bornée 30–70 | évite neuf clones à 50 et reste déterministe |
| `mood` | `{0, 40, 0, 0, 40, 0, 0, 0, 50, 0}` | neutre, légèrement calme et éveillé |
| `lastNeedsTick` | `0` | sentinelle : la première simulation initialise sans appliquer de décay |
| `lastMoodTick` | `0` | même règle |

**Règle importante** : `lastNeedsTick == 0` ne signifie pas « absence depuis 1970 ». Au premier
chargement, le système fixe l'horodatage au temps courant du monde et n'applique **aucun** rattrapage.
Cela évite qu'un profil migré perde toute sa satiété immédiatement.

La migration est une étape **unique** `v1 → v2`, appliquée à la racine NBT avant la lecture stricte
des profils. Elle doit :

1. vérifier que la racine est en version 1 ;
2. ajouter les champs à chaque profil ;
3. conserver tous les champs existants, y compris `ownerMost`/`ownerLeast` ;
4. écrire `schemaVersion = 2` ;
5. être idempotente en cas de relecture ;
6. refuser une version future ou inconnue.

**Point de code actuel [FAIT]** : `CompanionProfileNbt.readData` appelle
`ProfileMigrations.migrate(root, version, CURRENT_SCHEMA_VERSION, Collections.emptyList())`.
Passer `CURRENT_SCHEMA_VERSION` à 2 sans brancher l'étape réelle lèverait
`IllegalStateException: missing migration step for version 1`. Le ticket P3-02 doit corriger ce
branchement, pas seulement changer la constante.

### 4.4 Taille et compatibilité

- Budget cible : **≤ 6 Ko NBT par compagnon**, déjà défini dans `ARCHITECTURE.md`.
- Les champs ajoutés sont fixes : 5 × 4 + 9 + 10 + 8 + 8 = **55 octets** de charge utile, hors
  en-têtes NBT. L'impact sur le `.dat` doit rester marginal.
- Aucun champ existant n'est renommé, réordonné ou supprimé.
- Un fichier schéma 1 reste lisible par la migration ; un fichier schéma 2 n'est **pas** lisible
  par l'ancien code, ce qui est attendu et doit être documenté dans la procédure de retour arrière.

---

## 5. Systèmes

### 5.1 `Personality`

**Rôle** : fournir neuf traits stables qui pondèrent les réactions.

- Génération à la création : fonction déterministe de l'UUID, valeurs 30–70, sans `Random` global.
- Migration : même fonction, donc un profil migré reçoit une personnalité cohérente et reproductible.
- Lecture : immuable, bornée, jamais recalculée à chaque tick.
- API pure : `get(trait)`, `isValid()`, `defaultFor(uuid)`.
- Aucun accès au monde, au réseau ou au rendu.

**Invariants** :

- 9 valeurs, toujours 0–100.
- Deux lectures du même UUID donnent exactement les mêmes valeurs.
- Aucun trait n'est utilisé avant d'être persisté.

### 5.2 `NeedsSystem`

**Rôle** : faire évoluer les cinq besoins en fonction du temps écoulé.

**Principe** :

```
dt = clamp(now - lastNeedsTick, 0, offlineCatchUpCapTicks)
needs[i] = clamp(needs[i] - decayPerTick[i] * dt * multiplier, 0, 1000)
lastNeedsTick = now
```

- `dt` est un **temps de monde**, pas un nombre de ticks d'appel.
- La fréquence d'échantillonnage ne change pas le résultat, seulement l'arrondi.
- Le décès, le danger et les événements ne sont pas déduits du `dt` : ils passent par le bus.
- Aucun `getBlock`, aucun pathfinding, aucun chargement de chunk.
- Le calcul est O(5) par compagnon et par passe.

**Taux de travail proposés** (à calibrer, pas définitifs) :

| Besoin | Durée 1000 → 0 | Taux / tick | Note |
|---|---:|---:|---|
| Satiété | 3 jours Minecraft (72 000 ticks) | 0,0139 | repas Phase 4 |
| Énergie | 2 jours (48 000 ticks) | 0,0208 | nuit × 1,5 |
| Confort | 4 jours (96 000 ticks) | 0,0104 | abri / repos |
| Attention | 2,5 jours (60 000 ticks) | 0,0167 | proximité / interaction |
| Sécurité | pas de décroissance passive | 0 | danger = événement, récupération lente |

**Sécurité** : valeur cible 800 en l'absence de danger ; un événement `DANGER` retire 100–400 selon
l'intensité ; la récupération est lente (par exemple 0,02/tick) et plafonnée à 800. Un besoin de
sécurité à 0 ne doit pas tuer : il alimente la peur et, plus tard, la fuite en Phase 4.

#### 5.2.1 Restauration des besoins

La décroissance n'est que la moitié du modèle : sans source de restauration, un compagnon suivi
meurt de faim et le test de 3 jours est impossible. Chaque besoin a donc une ou plusieurs sources,
appliquées **par événement** ou **par passe de simulation**, jamais par un tick implicite.

**API de restauration** :

```
restore(profile, needType, amount, source, now)
needs[needType] = clamp(needs[needType] + amount, 0, 1000)
```

- `amount` est un entier positif pour une restauration, négatif pour une perte.
- `source` est un identifiant de diagnostic (`FED`, `SLEPT`, `INTERACTED`, `SOCIALIZED`,
  `RETURNED_HOME`, `DANGER`, `PROXIMITY`, `SAFE_RECOVERY`).
- `restore` ne modifie **pas** `lastNeedsTick` : la restauration ne doit pas fausser le `dt` de la
  décroissance.
- Une valeur déjà à 1000 reste à 1000 ; aucune restauration ne dépasse 1000.
- Une valeur déjà à 0 reste à 0 pour une perte ; aucune perte ne descend sous 0.

**Effets des événements sur les besoins** :

| Source | Satiété | Énergie | Confort | Attention | Sécurité | Producteur Phase 3 | Producteur Phase 4 |
|---|---:|---:|---:|---:|---:|---|---|
| `FED` | **+400** | 0 | **+50** | 0 | 0 | injection debug uniquement | action de nourrissage |
| `SLEPT` | 0 | **+600** | **+200** | 0 | 0 | injection debug uniquement | action de sommeil |
| `INTERACTED` | 0 | 0 | **+25** | **+250** | 0 | clic droit réel | interaction |
| `SOCIALIZED` | 0 | 0 | 0 | **+150** | 0 | injection debug | Phase 6 |
| `RETURNED_HOME` | 0 | 0 | **+150** | **+100** | **+200** | injection debug | retour au foyer |
| `DANGER` | 0 | 0 | 0 | 0 | **−100 à −400** | dégâts réels | danger |
| `IGNORED_LONG_TIME` | 0 | 0 | 0 | 0 | 0 | seuil dérivé | seuil dérivé |

**Hystérésis d'alerte** : `IGNORED_LONG_TIME` est publié quand l'attention franchit **200** à la
baisse, puis n'est plus publié tant qu'elle n'est pas remontée au-dessus de **350**. C'est un
déclenchement sur front, pas une notification par tick ; il évite les rafales et rend le test
« un seul événement » vérifiable.

**Restauration passive** (une fois par passe de 20 ticks, sans charger de chunk) :

- **Attention** : si le propriétaire est en ligne, dans la même dimension et à **≤ 16 blocs**, et si
  l'attention est **< 900**, `+1 point` par passe. Cela représente la présence du propriétaire ; ce
  n'est ni un ordre ni une action. Le plafond de 900 laisse une marge à l'interaction réelle.
- **Sécurité** : hors `DANGER`, `+1 point` par passe jusqu'à **800**. La sécurité ne se restaure pas
  instantanément après un combat.
- **Satiété, énergie, confort** : aucune restauration passive. Ils dépendent de `FED`, `SLEPT`,
  `INTERACTED` ou `RETURNED_HOME`. C'est volontaire : un compagnon ne doit pas « manger » ou
  « dormir » par simple écoulement du temps.

**Ordre déterministe d'une passe** :

1. appliquer les événements déjà publiés depuis la dernière passe, dans l'ordre de publication ;
2. appliquer la décroissance `dt` des besoins ;
3. appliquer la restauration passive (attention, sécurité) ;
4. clamper chaque valeur dans `[0, 1000]` ;
5. mettre à jour `lastNeedsTick` et marquer le profil modifié si une valeur a changé.

**Phase 3 sans action de gameplay** : `FED` et `SLEPT` n'ont pas de producteur naturel avant la
Phase 4. Ils sont publiés par `debug event` et par le harnais headless ; ce sont des **entrées de
test**, pas des fonctionnalités de jeu. La Phase 4 branchera les actions réelles sur les mêmes
events, sans changer le modèle de besoins.

**Rattrapage hors ligne** :

- `CAP` par défaut : **24 000 ticks** (une journée Minecraft), configurable.
- Appliqué **une seule fois** au chargement du profil, avant la première passe normale.
- Ne crée aucun souvenir, aucun événement et aucune émotion rétroactive.
- Ne s'applique pas aux profils `DORMANT` à chaque tick ; le profil est simplement laissé tel quel,
  puis rattrapé à la prochaine charge utile.
- `lastNeedsTick == 0` : initialiser sans décay.

**Configuration proposée** :

- `needsDecayMultiplier` (0,1–10, défaut 1,0) ;
- `offlineCatchUpCapTicks` (0–24 000, défaut 24 000) ;
- `enableNeedWarnings` (booléen, défaut vrai) ;
- pas de clé `keepLoadedWhenWorking` : elle n'existe pas et ne doit pas revenir.

### 5.3 `EmotionSystem`

**Rôle** : dériver une humeur lisible à partir des besoins, des événements et de la personnalité.

**État** :

- valence ∈ [−100, 100] ;
- arousal ∈ [0, 100] ;
- 8 intensités ∈ [0, 100].

**Entrées** :

1. **Besoins** : une satiété ou une attention basse pousse vers tristesse/frustration ; une sécurité
   basse pousse vers la peur ; un confort bas pousse vers la frustration ; une énergie basse pousse
   vers le calme triste, pas vers l'endormissement (l'action est Phase 4).
2. **Événements** : chaque type a un vecteur d'impulsion (voir §5.4).
3. **Personnalité** : pondère les gains et les pertes.

**Inertie** :

- Les émotions **montent vite** et **retombent lentement**.
- Formule de travail : `valeur += (cible - valeur) * facteur(dt)`, avec un facteur borné.
- Les gains d'événement sont appliqués immédiatement, avant la décroissance.
- L'ordre des opérations est fixe : besoins → événements → personnalité → clamp → dominance.

**Pondérations de personnalité proposées** :

| Trait | Effet principal |
|---|---|
| Courage | réduit le gain de peur |
| Affection | augmente la joie et le calme des interactions |
| Patience | réduit la frustration |
| Curiosité | augmente la curiosité |
| Sociabilité | augmente la joie des événements sociaux |
| Discipline | augmente la fierté après une tâche |
| Motivation | augmente la fierté et réduit la tristesse après un échec |
| Indépendance | réduit la tristesse liée à l'attention |
| Intelligence | module la curiosité et la récupération de calme |

**Dominance** :

- intensité maximale ;
- égalité tranchée par l'ordre fixe des `EmotionType` ;
- l'état public ne transmet que l'émotion dominante (et, plus tard, un palier), jamais les huit
  intensités ni la valence exacte.

**Déterminisme** :

- aucun `Random` ;
- calcul en entiers ou en flottants arrondis de façon fixe ;
- tests avec des UUID et des séquences d'événements fixés.

### 5.4 `CompanionEventBus`

**Rôle** : découpler les producteurs d'événements des consommateurs (émotions, mémoire, relations,
dialogue, XP plus tard).

**Caractéristiques** :

- **serveur uniquement** ;
- synchrone, sur le thread de jeu ;
- événements immuables ;
- abonnés enregistrés une fois, ordre déterministe ;
- une exception d'un abonné est journalisée et **n'interrompt pas** les autres ;
- une publication réentrante est mise en file, pas exécutée au milieu de la diffusion ;
- aucun type Minecraft dans l'API du bus ;
- aucun paquet réseau.

**Événements de domaine** :

| Événement | Producteur Phase 3 | Producteur Phase 4 | Effet besoins |
|---|---|---|---|
| `INTERACTED` | clic droit réel | interaction | attention +250, confort +25 |
| `DANGER` | dégâts réels (`LivingHurtEvent`) | danger | sécurité −100 à −400 |
| `IGNORED_LONG_TIME` | seuil dérivé de l'attention | seuil dérivé | aucun (déclenche la notification) |
| `FED` | **injection debug seulement** | action de nourrissage | satiété +400, confort +50 |
| `SLEPT` | **injection debug seulement** | action de sommeil | énergie +600, confort +200 |
| `TASK_DONE` | Phase 4 | tâche terminée | aucun (émotions) |
| `TASK_FAILED` | Phase 4 | tâche échouée | aucun (émotions) |
| `SOCIALIZED` | injection debug | Phase 6 | attention +150 |
| `RETURNED_HOME` | injection debug | retour au foyer | confort +150, attention +100, sécurité +200 |

Les événements sans producteur réel en Phase 3 doivent être **testés par injection**, pas présentés
comme fonctionnels en jeu. La fiche de debug doit pouvoir en publier un et la restauration doit être
vérifiable dans `debug profile`.

**Vecteurs d'impulsion proposés** (intensité 0–100, avant pondération) :

| Événement | Joie | Tristesse | Curiosité | Peur | Frustration | Excitation | Calme | Fierté |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| `INTERACTED` | +8 | 0 | +4 | 0 | −2 | +2 | +2 | 0 |
| `FED` | +10 | −4 | 0 | 0 | −6 | 0 | +6 | 0 |
| `SLEPT` | +4 | −4 | 0 | −4 | −6 | 0 | +12 | 0 |
| `DANGER` | −6 | +4 | 0 | +20 | +4 | +4 | −10 | 0 |
| `TASK_DONE` | +8 | −2 | +2 | 0 | −4 | +4 | +2 | +10 |
| `TASK_FAILED` | −4 | +4 | 0 | 0 | +12 | 0 | −4 | −4 |
| `SOCIALIZED` | +10 | −4 | +4 | 0 | −2 | +4 | +4 | 0 |
| `IGNORED_LONG_TIME` | −6 | +10 | 0 | 0 | +4 | 0 | −4 | 0 |
| `RETURNED_HOME` | +12 | −8 | +2 | −6 | −4 | +2 | +8 | +2 |

Ces valeurs sont des **valeurs de travail** : elles doivent être calibrées, pas considérées comme
un équilibrage final.

### 5.5 Pilote de simulation minimal

La Phase 3 n'a pas le `CompanionScheduler` de la Phase 4. Elle a besoin d'un pilote minimal, borné
et remplaçable.

**Proposition** :

- un handler serveur, enregistré sur le bus FML, s'exécute toutes les **20 ticks** ;
- il parcourt un petit nombre de profils revendiqués, avec un curseur round-robin ;
- pour chaque profil, il vérifie qu'une entité est chargée et revendiquée ;
- il applique les événements en attente, puis `NeedsSystem.advance` (décroissance + restauration
  passive) et `EmotionSystem.advance` ;
- il ne charge jamais un chunk, ne prend aucune décision et n'envoie aucun paquet ;
- il signale la modification au repository seulement si une valeur a changé ;
- il applique le rattrapage hors ligne au chargement, pas à chaque passe.

**Ce que ce pilote n'est pas** : le scheduler de la Phase 4. Il n'a ni budget CPU, ni LOD, ni
priorité, ni équité. La Phase 4 le remplacera sans changer les systèmes purs.

**Contrainte de test** : un mode headless doit pouvoir appeler les systèmes sans serveur Minecraft,
avec un temps injecté.

### 5.6 Fiche de debug et notification

**Fiche de debug** — extension de `/miyabi debug profile <uuid>` :

```
besoins      : satiété 812 | énergie 744 | confort 690 | attention 520 | sécurité 800
humeur       : joie 12 | tristesse 4 | ... | dominant CALME (52)
personnalité : curiosité 61 | discipline 44 | ...
simulation   : lastNeedsTick 123456 | lastMoodTick 123440
```

**Injection debug** — réservée aux OP, sans effet gameplay :

- `/miyabi debug needs <uuid> <besoin> <valeur>` : fixe une valeur, pour tester les seuils ;
- `/miyabi debug needs restore <uuid> <besoin> <montant>` : applique une restauration, pour tester
  le clamp et les effets d'un événement sans attendre un producteur réel ;
- `/miyabi debug event <uuid> <type> [intensité]` : publie un événement synthétique (`FED`,
  `SLEPT`, `INTERACTED`, `SOCIALIZED`, `RETURNED_HOME`, `DANGER`) ;
- `/miyabi debug simulate <uuid> <ticks>` : avance le profil sans attendre, pour les tests.

Ces commandes sont un **outil de validation**, pas une fonctionnalité de jeu. Elles doivent être
documentées comme telles et ne jamais être présentées comme un moyen de nourrir un compagnon.

**Notification** — si D-P3-3 est confirmé :

- message chat au propriétaire uniquement ;
- au maximum une notification par besoin et par période (par exemple 5 minutes) ;
- aucun texte de dialogue, aucune bulle ;
- aucun blocage du joueur ;
- pas de notification pour un non-propriétaire.

---

## 6. Ordre des étapes

### Lot 0 — Revue de ce plan

- Valider les points D-P3-1 à D-P3-5.
- Confirmer que la Phase 3 reste sans HUD client, sans action de gameplay et sans GeckoLib.
- Aucun code.

### Lot 1 — Domaine et schéma

1. P3-01 : types de domaine, énumérations stables, `Personality`.
2. P3-02 : schéma 2, codec strict, migration 1 → 2, branchement de l'étape réelle.
3. P3-03 : API de profil bornée, valeurs initiales et signal de modification au repository.

**Sortie** : un profil schéma 1 se charge en schéma 2, conserve son propriétaire et ses positions,
et produit les mêmes valeurs à chaque lecture.

### Lot 2 — Systèmes purs

4. P3-04 : `NeedsSystem` (dt, restauration, bornes, offline catch-up).
5. P3-06 : `CompanionEventBus` (ordre, exceptions, réentrance).
6. P3-05 : `EmotionSystem` (besoins, événements, personnalité, dominance).

**Sortie** : les trois systèmes sont testables sans monde, sans entité et sans réseau.

### Lot 3 — Intégration serveur

7. P3-07 : pilote de simulation minimal, chargement des profils, flush des profils modifiés.
8. P3-08 : fiche de debug et injection OP ; P3-09 : notification chat, si D-P3-3 est confirmé.

**Sortie** : en jeu, `/miyabi debug profile` montre des valeurs qui évoluent ; aucun chunk n'est
chargé ; aucun paquet n'est ajouté.

### Lot 4 — Validation

9. P3-10 : tests unitaires, simulation headless de 3 jours, migration sur copie de `world-t4`, puis validation en jeu sur serveur dédié Java 8.
10. P3-11 : documentation et clôture.

**Sortie** : les critères du §7 sont prouvés ou explicitement marqués non testés.

### Lot 5 — Décision modèle

11. P3-DEC-01 : spike GeckoLib/Blockbench, **avant la Phase 4**, sans dépendance dans le projet
    avant le verdict.

---

## 7. Critères de validation

### 7.1 Tests unitaires purs

| ID | Critère | Preuve attendue |
|---|---|---|
| V3-01 | Bornes des 5 besoins | aucune valeur hors 0–1000 après 1 million de pas |
| V3-02 | Décroissance monotone | `needs(t+dt) ≤ needs(t)` pour un besoin passif |
| V3-03 | Indépendance de la fréquence | pas de 1 tick vs pas de 20 ticks : écart ≤ 2 % après 5 minutes |
| V3-04 | Rattrapage borné | absence de 10 jours = même résultat que 1 jour |
| V3-05 | Sentinelle `lastNeedsTick = 0` | aucune décroissance au premier chargement |
| V3-06 | Personnalité déterministe | même UUID = mêmes 9 traits, deux lectures |
| V3-07 | Émotions bornées | 0–100, valence −100..100, arousal 0..100 |
| V3-08 | Inertie | une impulsion retombe sans osciller ; pas de dépassement |
| V3-09 | Dominance stable | égalité tranchée par l'ordre fixe, jamais par `HashMap` |
| V3-10 | Traits opposés | courage 20 vs 80 → peur différente sur le même événement |
| V3-11 | Bus : ordre et isolation | un abonné qui lève n'empêche pas les autres ; ordre stable |
| V3-12 | Bus : réentrance | une publication dans un abonné est mise en file |
| V3-13 | NBT aller-retour | schéma 2 relu à l'identique |
| V3-14 | Migration 1 → 2 | 11 profils, aucun perdu, defaults corrects, owner conservé |
| V3-15 | Refus des fichiers invalides | version future, champ inconnu, longueur incorrecte, valeur hors bornes |
| V3-16 | Aucune dépendance client | les paquets `data`/`sim` ne compilent pas de type client |
| V3-17 | Restauration par événement | `FED` : satiété +400, confort +50 ; `SLEPT` : énergie +600, confort +200 ; `INTERACTED` : attention +250, confort +25 ; clamp à 1000 |
| V3-18 | Restauration passive | attention +1 par passe à ≤ 16 blocs, plafond 900 ; sécurité +1 par passe, plafond 800 ; aucune restauration passive de satiété/énergie/confort |
| V3-19 | Ordre et absence de double comptage | `restore` ne modifie pas `lastNeedsTick` ; événement puis décroissance puis passif, résultat identique à séquence fixe |

### 7.2 Simulation headless de 3 jours

- 3 jours Minecraft = **72 000 ticks**.
- **Compagnon suivi** : needs initiaux `{800, 800, 700, 600, 800}` ; à `t = 0`, puis toutes les
  **24 000 ticks**, événements `FED` et `SLEPT` ; toutes les **6 000 ticks**, `INTERACTED` ;
  propriétaire à ≤ 16 blocs pendant tout le test (restauration passive d'attention).
- **Compagnon ignoré** : mêmes needs initiaux, aucun événement, propriétaire absent ou > 16 blocs.
- Vérifier :
  - aucun besoin hors bornes ;
  - le compagnon suivi reste dans une plage saine (aucun besoin < 350 en fin de test) ;
  - le compagnon ignoré atteint le seuil d'attention et déclenche **un** `IGNORED_LONG_TIME`,
    pas une rafale ;
  - `FED` remonte bien la satiété, `SLEPT` l'énergie, et les deux le confort ; l'attention remonte
    par `INTERACTED` et la proximité ;
  - aucune émotion ne dépasse 100 ;
  - l'émotion dominante est cohérente avec les besoins ;
  - le résultat est identique à graine et séquence fixes.

**Ce que ce test prouve** : la restauration est branchée et le compagnon suivi ne s'effondre pas.
**Ce qu'il ne prouve pas** : qu'un joueur peut réellement le nourrir ou le coucher ; ces actions
sont Phase 4. Le test de gameplay naturel est donc explicitement reporté, pas simulé par une
commande présentée comme du gameplay.

### 7.3 Validation en jeu

Environnement : GTNH 2.9.2, Java 8, serveur dédié, monde de test **copie** de `world-t4`.

| ID | Vérification | Ce qu'elle prouve | Ce qu'elle ne prouve pas |
|---|---|---|---|
| V3-J1 | `/miyabi spawn`, puis `debug profile` | la fiche affiche les nouveaux champs | le gameplay naturel |
| V3-J2 | `debug event FED/SLEPT` + `debug needs restore` | la restauration et les seuils réagissent | le nourrissage réel |
| V3-J3 | `debug event DANGER` | la peur monte et retombe | la fuite (Phase 4) |
| V3-J4 | redémarrage serveur | les valeurs persistent | la migration depuis un monde réel |
| V3-J5 | 3 jours accélérés via debug | la simulation reste bornée | le rythme naturel de jeu |
| V3-J6 | 16 compagnons | pas de pic de tick visible | la performance du pack complet en jeu normal |
| V3-J7 | serveur dédié sans client | aucune classe client chargée | le rendu |
| V3-J8 | compteur `ChunkEvent.Load` | aucun chunk chargé par la simulation | les autres mods |
| V3-J9 | migration sur copie `.dat` 673 octets | 11 profils conservés, schéma 2 | le monde de production |
| V3-J10 | retour arrière | l'ancien jar refuse proprement le schéma 2 | la perte de fonctionnalité |

### 7.4 Critères de sortie de phase

La Phase 3 est **close** si :

1. tous les tests unitaires passent et `spotlessCheck` est vert ;
2. la migration 1 → 2 est prouvée sur une copie de `world-t4` ;
3. le serveur dédié démarre sans classe client et sans crash ;
4. la fiche de debug montre des besoins et des émotions cohérents ;
5. la simulation de 3 jours reste bornée et le compagnon suivi reste au-dessus du seuil de 350 ;
6. `FED`, `SLEPT`, `INTERACTED`, la proximité et la sécurité restaurent les besoins attendus,
   sans dépassement ni double comptage ;
7. aucun chunk n'est chargé par la simulation ;
8. les limites (HUD, nourrissage naturel, bulle) sont explicitement documentées comme reportées ;
9. la décision GeckoLib/Blockbench est planifiée avant la Phase 4.

---

## 8. Risques

| ID | Risque | P | I | Score | Parade | Vérification |
|---|---|---:|---:|---:|---|---|
| P3-R1 | **Migration 1 → 2 incomplète** : constante changée sans étape réelle, ou defaults qui écrasent les profils | 2 | 3 | 6 | Étape unique, branchée et testée ; sentinelle `0` ; copie de `world-t4` ; sauvegarde avant | 11 profils, aucun perdu, aller-retour NBT |
| P3-R2 | **Décroissance non déterministe** : `Random`, ordre de `HashMap`, arrondis flottants | 2 | 3 | 6 | Aucun hasard ; ordre fixe ; arrondi documenté ; tests à UUID fixe | V3-06, V3-09, V3-10 |
| P3-R3 | **Friction des besoins** : le joueur subit une corvée | 3 | 2 | 6 | Décroissance lente, aucun échec définitif, pas d'action obligatoire en Phase 3 | Simulation 3 jours + revue |
| P3-R4 | **Coût CPU caché** : passe trop fréquente ou `getBlock` accidentel | 2 | 3 | 6 | O(5), 20 ticks, aucun chargement de chunk, compteur de chunks | V3-J6, V3-J8 |
| P3-R5 | **Fuite d'information** : besoins envoyés à un non-propriétaire | 2 | 3 | 6 | Aucun paquet en Phase 3 ; HUD reporté ; `StateOwner` en Phase 4 | Revue des imports et des paquets |
| P3-R6 | **Bus réentrant** : une publication dans un abonné casse l'ordre | 2 | 2 | 4 | File de publication + garde `dispatching` | V3-12 |
| P3-R7 | **Validation impossible sans nourrissage** : le critère « nourri » n'est pas testable avant Phase 4 | 3 | 2 | 6 | Injection debug + headless ; test naturel reporté | V3-J2, V3-J5 |
| P3-R8 | **HUD hors périmètre** : le HUD exige un paquet non planifié | 2 | 2 | 4 | HUD reporté en Phase 4 ; fiche de debug en Phase 3 | Revue de périmètre |
| P3-R9 | **Décision GeckoLib tardive** : la Phase 4 construit des animations sur un pipeline rejeté | 3 | 2 | 6 | Gate P3-DEC-01 avant P4-01 | Décision écrite + spike |
| P3-R10 | **Sur-ingénierie** : la Phase 3 devient un scheduler ou un réseau | 2 | 2 | 4 | Périmètre borné ; pilote minimal ; revue de sortie | Liste des tickets respectée |
| P3-R11 | **Restauration absente ou déséquilibrée** : `FED`/`SLEPT` ne remontent pas les besoins, ou les remontent trop, rendant le test « suivi » impossible ou trivial | 3 | 3 | 9 | Table d'effets unique, API `restore`, restauration passive bornée, tests d'événements et de 3 jours | V3-17 à V3-19, §7.2 |

Les risques R-4 (schéma rigide), R-13 (pas de test visuel), R-30 (friction) et R-32 (attentes
visuelles) restent applicables ; ce tableau les spécialise pour la Phase 3.

---

## 9. Tickets

Les tickets sont des **unités de travail futures**. Aucun n'est implémenté à la date de ce document.

| ID | Ticket | Dépend de | Livrable | Critère d'acceptation | Statut |
|---|---|---|---|---|---|
| **P3-00** | Revue et validation de ce plan | — | Décisions D-P3-1 à D-P3-5 | Plan accepté, périmètre confirmé | **En attente** |
| **P3-01** | Types de domaine et personnalité | P3-00 | `NeedType`, `EmotionType`, `PersonalityTrait`, `CompanionEventType`, `Personality` | 5/8/9/9 ids stables, bornes, déterminisme | À faire |
| **P3-02** | Schéma 2 et migration 1 → 2 | P3-01 | `CURRENT_SCHEMA_VERSION = 2`, codec, étape de migration | V3-13 à V3-15, V3-J9 | À faire — active STAB-02 |
| **P3-03** | API de profil bornée et valeurs par défaut | P3-02 | Getters/setters bornés, signal de modification au repository, valeurs initiales | Aller-retour, valeurs par défaut | À faire |
| **P3-04** | `NeedsSystem` | P3-01, P3-03 | Décroissance, `restore`, effets d'événements, restauration passive, clamp, offline catch-up | V3-01 à V3-05, V3-17 à V3-19 | À faire |
| **P3-05** | `CompanionEventBus` | P3-01 | Bus serveur, événements, abonnés | V3-11, V3-12 | À faire |
| **P3-06** | `EmotionSystem` | P3-04, P3-05 | Humeur, inertie, dominance, pondérations | V3-07 à V3-10 | À faire |
| **P3-07** | Pilote de simulation minimal | P3-04, P3-05, P3-06 | Handler serveur 20 ticks, abonnement au bus, round-robin, flush des profils modifiés | Aucun chunk chargé, valeurs à jour | À faire |
| **P3-08** | Fiche de debug et injection OP | P3-07 | `ProfileDump` enrichi, `debug needs`, `debug needs restore`, `debug event`, `debug simulate` | Fiche lisible, commandes bornées | À faire |
| **P3-09** | Notification chat (option D-P3-3) | P3-07 | Message propriétaire, anti-rafale | 1 notification / besoin / 5 min | À faire si confirmé |
| **P3-10** | Tests et validation | P3-01 à P3-08 (+ P3-09 si confirmé) | Tests JUnit, headless, copie `.dat`, serveur | §7.1–§7.4 | **Clos le 2 déc. 2026** (A19) — fiche `P3_10_CLOTURE.md` |
| **P3-11** | Documentation et clôture | P3-10 | `RAPPORT.md`, `CURRENT_STATE.md`, `ROADMAP.md` | Phase 3 close ou limites explicites | **Clos le 2 déc. 2026** (A20) — `RISKS.md` §G.1, fiche de clôture, `ROADMAP.md`, `CURRENT_STATE.md` |
| **P3-OPT-01** | HUD client (option D-P3-1) | P3-07 + `StateOwner` | Overlay client | **Reporté Phase 4 par défaut** | Optionnel |
| **P3-DEC-01** | Décision GeckoLib/Blockbench | P3-00 | Spike et décision écrite | Go/no-go avant P4-01 | **Obligatoire avant Phase 4** |

### 9.1 Dépendances entre tickets

```
P3-00
  ├─► P3-01 ─► P3-02 ─► P3-03
  │              └─► P3-04 ─┐
  │              └─► P3-05 ─┼─► P3-06 ─► P3-07 ─► P3-08 ─► P3-10 ─► P3-11
  │                         └───────────┘         └─► P3-09
  ├─► P3-OPT-01 (reporté Phase 4, nécessite le réseau)
  └─► P3-DEC-01 (avant Phase 4, indépendant du code Phase 3)
```

### 9.2 Ce que chaque ticket ne doit pas faire

- P3-01 : aucune dépendance Minecraft, aucun accès au monde.
- P3-02 : aucune migration silencieuse d'un fichier non sauvegardé.
- P3-03 : aucun champ non borné, aucun setter public non validant.
- P3-04 : aucun `getBlock`, aucun tick par entité, aucune décision.
- P3-05 : aucun type Forge/Minecraft dans l'API, aucun paquet réseau.
- P3-06 : aucun `Random`, aucune lecture client.
- P3-07 : aucun scheduler complet, aucun pathfinding, aucun chargement de chunk.
- P3-08 : aucune commande utilisable par un non-OP, aucun effet gameplay.
- P3-09 : aucune bulle, aucun dialogue, aucun spam.
- P3-10 : aucun test en jeu sur le monde de production.
- P3-DEC-01 : aucune dépendance ajoutée avant le verdict.

---

## 10. Point de décision GeckoLib / Blockbench avant la Phase 4

### 10.1 Pourquoi ce point existe

La Phase 4 ajoute les intentions, les tâches et les premières animations de comportement. La
Phase 9 ajoute le modèle final. Si le pipeline de rendu est choisi après le début de la Phase 4,
les hooks d'animation risquent d'être écrits pour une bibliothèque finalement rejetée, ou pour un
modèle dont la hiérarchie d'os ne correspond pas aux états réels.

### 10.2 Contraintes actuelles du projet

- **[FAIT]** `COMPATIBILITY.md` rejette GeckoLib **officiel** pour 1.7.10 (versions 1.12.2+).
- **[FAIT]** `ARCHITECTURE.md` §7 prévoit un pipeline maison `ModelBase` + `AnimationClip`.
- **[FAIT]** `ROADMAP.md` interdit toute dépendance runtime supplémentaire sans accord explicite.
- **[FAIT]** GeckoLib **Unofficial** 1.7.10 existe (1.0.4, MIT, client + serveur), mais n'est pas
  dans GTNH 2.9.2 et n'a pas été testé dans ce pack.
- **[FAIT]** Blockbench importe un OBJ via Generic Model, mais perd la hiérarchie et ne convertit
  pas un maillage en cubes ; une reconstruction est nécessaire.
- **[INCONNU]** Le chemin de l'OBJ de référence, la disponibilité d'un MCP Blockbench et la
  compatibilité réelle de GeckoLib Unofficial avec GTNH.

### 10.3 Sortie attendue

Un **document de décision** (une page) contenant :

1. le verdict : **adopter**, **rejeter** ou **garder le pipeline maison** ;
2. la version exacte épinglée et le hash du jar ;
3. les résultats du spike : serveur dédié, client, GTNH 2.9.2, Java 8, mixins, performance ;
4. la procédure d'installation client/serveur et le fallback ;
5. les mises à jour documentaires nécessaires (`COMPATIBILITY.md`, `ARCHITECTURE.md`, `ROADMAP.md`,
   `dependencies.gradle` seulement après autorisation) ;
6. la hiérarchie d'os retenue pour Blockbench ;
7. la liste des animations à produire plus tard, sans les produire maintenant.

### 10.4 Périmètre du spike

**Inclus** :

- projet de test **jetable**, hors dépendances du projet ;
- GeckoLib Unofficial 1.0.4, Forge 10.13.4.1614, Java 8 ;
- une entité minimale, un modèle Blockbench simple, une animation ;
- démarrage serveur dédié + client ;
- test dans GTNH 2.9.2 avec le pack complet ;
- mesure du temps de chargement, du rendu et de la taille ;
- vérification des mixins et des conflits.

**Exclu** :

- aucune modification de `dependencies.gradle` avant le verdict ;
- aucun remplacement de `RenderCompanion` dans le projet ;
- aucune reconstruction complète du modèle Mini Miyabi ;
- aucune animation finale ;
- aucun commit, aucune publication.

### 10.5 Critères go/no-go

**Go** si :

- le serveur dédié démarre sans classe client et sans conflit ;
- le client GTNH affiche le modèle et joue l'animation ;
- aucune régression visible de performance sur 16 entités ;
- la licence et la distribution sont compatibles ;
- le pipeline Blockbench → GeckoLib est reproductible ;
- le fallback vers `ModelBase` reste possible.

**No-go** si :

- crash, conflit de mixin ou `NoClassDefFoundError` non résolu ;
- performance inacceptable sur Java 8 ;
- dépendance runtime impossible à distribuer ;
- export Blockbench non reproductible ;
- maintenance ou licence incompatible.

### 10.6 Ce que la Phase 3 ne doit pas faire

- aucun `import software.bernie.geckolib3` ;
- aucune dépendance Gradle ;
- aucun `GeoModel`, `GeoAnimatable` ou `AnimationController` ;
- aucun hook d'animation couplé à une bibliothèque ;
- aucune décision de modèle final.

La Phase 3 peut exposer plus tard un état de présentation neutre (émotion dominante, pose), mais
elle ne doit pas dépendre de GeckoLib pour le faire.

---

## 11. Points de décision à confirmer

| ID | Décision | Proposition par défaut | Impact si refus |
|---|---|---|---|
| **D-P3-1** | HUD client en Phase 3 ? | **Non** : fiche de debug serveur ; HUD en Phase 4 avec `StateOwner` | Ajoute un paquet réseau et du code client à la Phase 3 |
| **D-P3-2** | Test « nourri / ignoré » en Phase 3 ? | **Non** : headless + injection debug ; gameplay naturel en Phase 4 | Exige une action de nourrissage anticipée, hors périmètre |
| **D-P3-3** | Notification d'attention en Phase 3 ? | **Oui**, message chat propriétaire, sans bulle | Le compagnon ignoré n'a aucun signe visible avant Phase 5 |
| **D-P3-4** | Schéma 2 et valeurs par défaut | **Oui**, tels que §4 | La Phase 3 ne peut pas persister les besoins |
| **D-P3-5** | Gate GeckoLib avant Phase 4 | **Oui**, P3-DEC-01 obligatoire | La Phase 4 risque un choix de rendu non validé |

**Décision par défaut du plan** : D-P3-1 = non, D-P3-2 = non, D-P3-3 = oui, D-P3-4 = oui,
D-P3-5 = oui. Ces choix gardent la Phase 3 petite, testable et sans dépendance.

---

## 12. Ce qui devra être mis à jour à l'implémentation

- `ARCHITECTURE.md` §3.1 : remplacer `lastSimTick` par `lastNeedsTick`/`lastMoodTick`, documenter
  les champs du schéma 2 et les types stables.
- `ARCHITECTURE.md` §5.1 : préciser le pilote minimal et le passage au scheduler Phase 4.
- `ROADMAP.md` : Phase 3, critères HUD/bulle/nourrissage et gate GeckoLib.
- `CURRENT_STATE.md` : état Phase 3, STAB-02, tickets.
- `RISKS.md` : risques P3-R1 à P3-R11 et R-39 à R-43.
- `COMPATIBILITY.md` : uniquement après la décision GeckoLib, pas avant.
- `RAPPORT.md` : preuves de tests, limites, état Git.

---

## 13. Résumé pédagogique

**Ce que la Phase 3 est** : un moteur de vie interne. Cinq réservoirs qui se vident, huit émotions
qui réagissent, neuf traits qui modulent, un bus qui découple. Le tout côté serveur, persistant et
testable sans Minecraft.

**Ce qu'elle n'est pas** : un compagnon qui marche, mange, parle ou s'affiche dans un HUD. Ces
couches viendront après, et elles dépendent de ce moteur.

**Décroissance et restauration** : un besoin est un réservoir avec une fuite et des robinets. La
décroissance est la fuite ; `FED`, `SLEPT`, `INTERACTED`, le retour au foyer, la proximité du
propriétaire et la sécurité sont les robinets. Sans robinet, le réservoir ne peut que se vider :
c'est exactement le défaut que la première version du plan avait, et que la table §5.2.1 corrige.
En Phase 3, les robinets `FED`/`SLEPT` sont ouverts par le debug ou le harnais de test, pas par une
action de jeu ; en Phase 4, les actions réelles viendront brancher les mêmes événements.

**Pourquoi la migration est le premier vrai risque** : les besoins doivent être sauvegardés dans
les profils existants. Si le schéma 2 est mal fait, on perd des compagnons ou on les migre avec des
valeurs absurdes. C'est pourquoi STAB-02 devient un ticket actif, et pourquoi la migration se teste
sur une copie, jamais sur le monde de production.

**Pourquoi GeckoLib attend** : le modèle ne doit pas dicter la simulation. La Phase 3 définit ce
qu'un compagnon ressent ; la Phase 4 définit ce qu'il fait ; la Phase 9 décide comment il le montre.
Choisir l'outil de rendu avant les comportements, c'est mettre la charrue avant les bœufs.

**Exercice** : classer ces tâches dans la phase correcte — « décroissance de la satiété » (P3),
« nourrir le compagnon » (P4), « bulle de dialogue » (P5), « animation de peur » (P9), « spike
GeckoLib » (P3-DEC-01, avant P4). Expliquer pourquoi aucune ne peut être déplacée sans casser une
dépendance.
