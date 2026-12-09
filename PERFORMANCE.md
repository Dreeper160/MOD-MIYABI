# Miyabi Companions — Performance

> Phase 0. **Aucune mesure n'a été effectuée** : il n'existe pas encore de code. Les chiffres ci-dessous sont des **objectifs de conception**, pas des résultats. Ils devront être validés par profilage en Phase 10 (et dès la Phase 3 pour les systèmes de simulation).

## 1. Contrainte de départ

GTNH est un pack lourd (plus de 300 mods, monde à grande échelle, machines nombreuses). Le budget CPU disponible pour ce mod est **faible** : un serveur GTNH tourne souvent entre 20 et 40 TPS selon la base. Ajouter 16 compagnons par joueur avec une IA naïve (chaque entité, chaque tick, avec pathfinding et scans) dégraderait un serveur déjà chargé. La conception part donc de la contrainte, pas des fonctionnalités.

**Toutes les mesures se font sur la JVM cible Java 8** (GTNH 2.9.2, archive Java 8). Les chiffres obtenus sur Java 17+ ne sont pas transposables : GC et JIT diffèrent, et Java 8 est la contrainte réelle de l'hébergeur.

## 2. Objectifs chiffrés (à valider)

| Métrique | Objectif | Comment on mesurera |
|---|---|---|
| Coût CPU du mod, 16 compagnons actifs, 1 joueur | ≤ 0,5 ms/tick en moyenne | `/miyabi debug perf`, mesure sur 1200 ticks, comparée à une base sans le mod |
| Coût CPU, 4 joueurs × 16 compagnons (64) | ≤ 2 ms/tick en moyenne, pic ≤ 5 ms | idem, serveur dédié |
| Allocation mémoire du mod par tick | ~0 objet alloué en régime stable | profilage VisualVM/YourKit sur la **JVM Java 8** (JFR indisponible) |
| Bande passante par joueur | ≤ 1,5 Ko/s **sur le fil** (charge utile + encapsulation, §7.1) | compteur interne pour la charge utile, capture réseau pour le trafic réel |
| Taille disque par joueur (16 profils) | ≤ 120 Ko | inspection du `.dat` |
| Impact sur le tick client | aucun coût de simulation ; **hypothèse** : rendu ≤ 1 ms ajoutée pour 16 compagnons visibles — à mesurer avec les modèles, animations et expressions finaux, dans le pack GTNH 2.9.2 Java 8 complet | profilage client, protocole §10.6 |

> **[DÉCISION] 3 décembre 2026 (D-P4-11, A37) :** la cible **≤ 0,5 ms/tick pour 16 compagnons** est une **moyenne mesurée**, alors que le **plafond dur** appliqué par le scheduler est `tickBudgetMicros = 2000` (2 ms/tick). Les deux valeurs sont désormais explicites et ne sont pas contradictoires : 2 000 µs est le plafond qu'on ne franchit pas, 500 µs la moyenne qu'on vise. Les deux sont mesurées par `/miyabi debug perf`.

Ces cibles sont des **hypothèses de travail**. Si la mesure les dépasse, on réduit la portée (LOD, intervalles) — on ne « compense » pas par du cache opaque.

En particulier, **la cible de rendu de 1 ms ne peut pas être validée avec une entité de test** : une boîte texturée ne coûte pas ce que coûtent 16 modèles à ~48 `ModelRenderer`, deux clips mélangés et des expressions faciales. Elle sera mesurée en Phase 9 avec les ressources finales, et **dans le pack complet** : un run de développement ne reproduit pas le pack (« A development run contains your mod and its configured dependencies, so it doesn't reproduce the entire GTNH pack » — ✅ https://www.gtnewhorizons.com/GTNH-Dev-Doc/start-here/build-and-run).

## 3. Ordonnanceur (`CompanionScheduler`)

> **[DÉCISION] 3 décembre 2026 (A37) :** le scheduler **budgété** décrit dans cette section est livré en **Phase 4b**. La **Phase 4a** utilise un ordonnanceur simplifié : échéances étalées par `hash(uuid) % N`, plafond de décisions par tick, compteur de temps par passe. Les garanties du §3.2 (admission par coût estimé, dette repayée, quarantaine) ne sont **pas** revendiquées en 4a — elles le seront en 4b, après mesure.

### 3.1 Principe
Un seul tick de simulation par serveur, pas un tick par compagnon. L'ordonnanceur maintient pour chaque profil :

```
nextDecisionTick  : long   // quand réévaluer l'intention
lodTier           : byte   // FULL / NEAR / DORMANT
priorityBucket    : byte   // 0 = urgent, 3 = idle
pathPhase         : byte   // 0-19, étalement du pathfinding (§3.4)
```

À chaque tick serveur :

```
budgetNominal = config.tickBudgetMicros * 1000
sousBudget    = budgetNominal * 0.7          // décisions (social : 20 %, marge : 10 %)
deadline      = start + sousBudget
pour chaque item candidat (file triée par priorité puis nextDecisionTick) :
    si lodTier == DORMANT : skip
    si nextDecisionTick > tickCourant : skip
    coutEstime = estimation[typeItem]        // EWMA des coûts observés (§3.2)
    si now + coutEstime > deadline : break   // on n'ENTAME pas ce qui ne rentre pas
    décider(item)                            // utilitaire pur, coût borné
    appliquer(intention)                     // installe/retire 0..1 tâche
    estimation[typeItem] = EWMA(mesure)      // la mesure réelle alimente l'admission
    nextDecisionTick = tickCourant + intervalle(item)
si file non vide : on reprend au tick suivant (round-robin équitable, pas de famine)
```

Propriétés recherchées :
- **Budget d'admission** : on n'entame pas un item dont le coût estimé ne tient pas dans le temps restant. Voir §3.2 pour ce que cela garantit réellement (et ce que cela ne garantit pas).
- **Coût borné par construction** : un item budgété ne fait ni pathfinding, ni lecture de bloc, ni I/O, ni allocation de collection. Les opérations chères vivent dans leurs propres files (§3.4).
- **Équité** : un compteur de « privation » garantit qu'aucun compagnon n'attend indéfiniment.
- **Pas de tri coûteux** : la file est organisée en 4 buckets (urgence), chacun avec un index circulaire → O(1) par sélection en pratique.
- **Aucun objet alloué** : itérateurs réutilisés, pas de `Stream`, pas de `Optional` dans la boucle chaude.

### 3.2 Garantie réaliste : ce qui est promis, et ce qui ne l'est pas

**Ce qui n'est pas promis** : « le budget ne sera jamais dépassé ». C'est faux pour tout ordonnanceur coopératif : un item déjà commencé ne peut pas être interrompu sans laisser un état incohérent (intention à moitié appliquée, tâche installée sans cible). Couper au milieu est plus dangereux que dépasser.

**Ce qui est promis, et vérifiable :**

1. **Dépassement borné par le pire cas d'un seul item.** L'admission n'entame un item que si son coût estimé tient dans le temps restant, donc le dépassement maximal vaut `pireCas(item) − coutEstime(item)` — jamais la somme de plusieurs items.
2. **Dette repayée au tick suivant.** Le dépassement mesuré est retiré du budget du tick suivant, avec un plancher (25 % du budget nominal) pour éviter la famine : la moyenne reste sous la cible même si un tick dépasse.
3. **Quarantaine automatique.** Un type dont cinq mesures consécutives dépassent `2 × pireCas` déclaré — après trois mesures de chauffe — est mis en quarantaine : il n'est plus ordonné jusqu'à investigation. L'état reste visible dans `/miyabi debug perf` (`quarantinedSkips` et liste des types) ; en plus, le passage en quarantaine écrit un `WARN` **unique par épisode**, qui nomme le type et la raison. Une régression durable ne s'installe donc pas silencieusement. Avec les trois mesures de chauffe, un épisode pathologique s'exécute au plus **huit fois** (3 + 5) avant d'être coupé : au-delà, le type n'est plus ordonné, donc plus mesuré, et le reste jusqu'à investigation. Limite : aucune commande ne lève une quarantaine en jeu sauf `/miyabi debug perf reset`, qui la lève avec les compteurs et rouvre une fenêtre de mesure. Dans cette fenêtre, `/miyabi debug perf` expose par type le **p95**, la **plus longue série** au-dessus du seuil et le **nombre de mesures**, plus le nombre de `WARN` de quarantaine émis depuis le reset. Rien n'est collecté ni affiché avant ce reset ; le chemin chaud ne paie qu'un test de booléen. `docs/TEST_SESSION.md` décrit la session de mesure unique.
4. **Sous-budgets séparés** : décisions 70 %, social 20 %, marge 10 %. Un poste ne peut pas manger les autres.
5. **Observabilité obligatoire** : `overruns`, `maxOvershootMicros`, `budgetDebt`, `itemsParTick`. Objectifs mesurés : **dépassement ≤ 0,3 ms** et **dette nulle en régime stable**.

**Les opérations coûteuses ne sont pas dans la boucle.** Sont interdits dans un item budgété : pathfinding, `getBlock`/`getTileEntity`, chargement de chunk, I/O disque, allocation de collection, parcours complet d'inventaire, recherche d'entité dans le monde. Elles passent par des files dédiées avec leur propre quota (§3.4 pour le pathfinding, §3.5 pour le danger). C'est cette séparation — et non la précision d'une horloge — qui rend le budget crédible.

**Cas des priorités réflexes** : un item de priorité 0 (danger immédiat) ignore le sous-budget des décisions mais pas la marge, et reste borné par le petit nombre de compagnons réellement en danger. Au-delà de `maxReflexPerTick` (4), les suivants passent au tick suivant : un compagnon qui fuit une seconde plus tard reste préférable à un serveur qui s'effondre.

### 3.3 Intervalles par défaut
| Situation | Intervalle de décision |
|---|---|
| Danger / combat / joueur qui vient d'interagir | 5 ticks |
| Compagnon qui suit son gardien, tâche active | 20 ticks |
| Compagnon inactif à proximité d'un joueur | 40 ticks |
| Compagnon loin de tout joueur (chunk chargé) | 100 ticks |
| Chunk déchargé | jamais (rattrapage au chargement) |

✅ Contrainte vérifiée : `EntityAITasks` sélectionne déjà 1 tick sur 3 et exécute `updateTask()` chaque tick (voir `TECHNICAL_RESEARCH.md` §2.1). D'où la séparation stricte **décision** (budgétée) / **exécution** (vanilla, bornée en nombre de tâches).

### 3.4 Pathfinding : file dédiée, service séquentiel

Avec 64 compagnons, « un recalcul par compagnon toutes les 20 ticks » ne signifie pas « 3 recalculs par tick, sans pic » : si les 64 échéances tombent sur le même tick (création en série, rechargement massif de chunks, ordre global), le pic est de 64 A* d'un coup. Trois mécanismes l'empêchent.

**a) Jamais de calcul dans la décision.** Une décision qui a besoin d'un chemin émet une `PathRequest { uuid, cible, priorité, tick }` dans une file dédiée, plafonnée (128). Au-delà, la demande est rejetée et ré-essayée avec un backoff : le compagnon reste sur son chemin courant.

**b) Service séquentiel, un seul calcul à la fois.** Tout s'exécute sur le thread serveur : il n'y a pas de concurrence, seulement un risque de rafale. Le service traite **au plus 1 recalcul par tick** en voie normale et **2 au total** en incluant la voie réflexe, sous un quota de **0,15 ms/tick**. Le premier quota atteint arrête le service. La voie réflexe (fuite, lave, chute) ne peut pas être bloquée par la voie normale, mais reste plafonnée : elle est bornée par le nombre de compagnons réellement en danger.

**c) Étalement déterministe (`pathPhase`).** Chaque compagnon reçoit `pathPhase = hash(uuid) % 20`. Une demande n'est **éligible** qu'aux ticks où `tick % 20 == pathPhase`. Les échéances ne peuvent donc plus coïncider : la charge se répartit sur 20 ticks au lieu de tomber d'un bloc, y compris après un rechargement massif ou une création en série. C'est ce qui répond au « plusieurs compagnons recalculent simultanément » — la simultanéité est structurellement impossible.

**Coûts bornés à la source :**
- **Réutilisation** : tant que le chemin courant est valide et que la cible n'a pas bougé de plus de 2 blocs, on ne recalcule pas. La vérification périodique (20 ticks) ne déclenche un A* que si le chemin est invalide, bloqué ou terminé.
- **Distance plafonnée** : cible à ≤ 32 blocs ; au-delà, la tâche se découpe en paliers (le compagnon s'approche puis redemande), ce qui borne le nombre de nœuds explorés.
- **Déduplication** : même dimension + même cible (arrondie au bloc) + même unité de déplacement → **un seul chemin calculé, partagé en lecture seule**. Un groupe qui suit son gardien ne coûte qu'un A*.
- **Cache LRU** : 64 entrées, clé `(dimension, cible arrondie, profil de déplacement)`, TTL 100 ticks, invalidé sur `BlockEvent` ou collision détectée.
- **Abandon après échec** : 3 échecs consécutifs → `TASK_FAILED` et backoff de 200 ticks. Sans cela, 64 compagnons bloqués redemandent un chemin en boucle : c'est le vrai scénario catastrophe.
- ❓ Le nombre de nœuds maximal de `PathFinder` en 1.7.10 n'a pas été relevé ici ; il borne le pire cas par calcul et sera vérifié en Phase 4.

**Mesures** : `pathRequests/s`, `pathComputes/s`, `pathComputeMaxMicros`, `pathQueueDepth`, `pathFailRate`. Hypothèses de travail : ≤ 1 recalcul/tick en moyenne, ≤ 2 sur le pire tick, ≤ 0,2 ms par calcul, file vide 95 % du temps.

### 3.5 Danger : senseur dédié, snapshot lu par la décision

La détection de danger (`getEntitiesWithinAABB` sur 12 blocs) ne peut pas vivre dans `DECISION` : son coût dépend du nombre d'entités chargées, pas du budget. Elle est portée par `DangerSensor`, un service séquentiel hors `CompanionScheduler`, sur le modèle du pathfinding.

**a) Service plafonné.** Chaque tick, le senseur parcourt au plus `MAX_SCANS_PER_TICK = 4` compagnons et s'arrête dès que `BUDGET_MICROS = 100` µs est atteint. Un scan commencé n'est jamais interrompu : le quota borne le tick suivant, pas le travail en cours. Le curseur tourne sur la liste des profils pour qu'aucun ne soit affamé.

**b) Intervalles et péremption.** Un compagnon `FULL` est scanné tous les `FULL_INTERVAL_TICKS = 5` ticks, un `NEAR` tous les `NEAR_INTERVAL_TICKS = 20`. Le snapshot reste valide `intervalle + EXPIRY_SLACK_TICKS`, soit cinq ticks de marge ; au-delà, un `SAFE` devient `UNKNOWN`, mais un `DANGER` **reste `DANGER`** jusqu'à un scan frais : le plafond de scans peut retarder la confirmation, et l'absence de scan ne prouve pas la fin du danger. La décision ne libère jamais un réflexe sur `UNKNOWN` ni sur un `DANGER` périmé ; elle attend un `SAFE` frais. Le premier passage couvre au plus 4 compagnons par tick, donc 16 compagnons en 4 ticks.

**c) La décision et l'IA de fuite lisent le même snapshot.** `SimulationHandler.decide` lit `DangerSensor.status(uuid, tick)` : `DANGER` installe `FLEE`, `SAFE` permet de le libérer, `UNKNOWN` conserve l'état courant. `EntityAIFleeDanger` lit le snapshot du senseur : il ne relance aucun balayage et prend la position de la menace dans ce résultat. La recherche d'entité ne subsiste que dans `SimulationHandler.scanDanger`, appelée par le senseur ; la décision lit encore le jour du monde et la distance du gardien, comme avant. Le constructeur à deux arguments de la tâche garde un scan de secours pour un appel direct sans senseur ; ce chemin n'est pas utilisé par `BehaviorExecutor`.

**Limites connues** : la latence d'installation de `FLEE` peut atteindre un intervalle de scan plus l'attente dans la file (quota ou plafond) ; `DECISION` conserve un pire cas déclaré de 200 µs par prudence, à re-mesurer une fois le senseur observé en jeu. Les compteurs du senseur sont exposés dans `/miyabi debug perf` (`danger` et `danger cache`) : scans, entités examinées, durée du dernier scan et pics. Le plafond reste de 4 scans par tick ; la tâche de fuite n'en ajoute aucun.

## 4. Niveaux de simulation (LOD)

> **[DÉCISION] 3 décembre 2026 (D-P4-10, A37) :** le niveau **`NEAR`** est livré en **Phase 4b** ; la **4a** ne distingue que `FULL` et `DORMANT` (chunk déchargé). Le critère de parité ± 2 % après 5 minutes est un critère de **4b**, pas de 4a. Le tableau ci-dessous reste la référence pour 4b.

| Niveau | Condition | Ce qui tourne |
|---|---|---|
| `FULL` | chunk chargé, joueur (ou gardien) à ≤ `simulationDistance` (96 blocs par défaut) | besoins, émotions, décisions, social, dialogue, animations, rendu |
| `NEAR` | chunk chargé, joueur au-delà de `simulationDistance` (aucun rayon propre) | besoins (pas 1 tick sur 1), décisions rares, pas de social hors paires proches, pas de dialogue |
| `DORMANT` | chunk déchargé | **rien**. Le profil est en mémoire, `lastKnown` conservé ; rattrapage borné au chargement |
| `GHOST` (optionnel, non v1) | propriétaire hors ligne, politique `STORE` | rien ; le profil est compté dans le quota |

Règles :
- Le passage `FULL → NEAR` ne détruit pas la tâche en cours, il augmente son intervalle de réévaluation.
- Le passage `→ DORMANT` termine proprement la tâche (`TASK_FAILED`/`TASK_INTERRUPTED`), écrit `lastKnown`, libère les références d'entité.
- Aucun tick « fantôme » : on ne simule pas les besoins d'un chunk déchargé pour ensuite devoir réconcilier.

### 4.1 Fréquences exactes en NEAR (et pourquoi ce n'est pas « figé »)

Deux principes, et une distinction qui règle la question :

1. **Rien n'est simulé « par tick »** : besoins et émotions sont intégrés en **temps de monde écoulé** (`dt = world.getTotalWorldTime() − lastSimTick`). Baisser la fréquence d'échantillonnage ne change donc pas le résultat, seulement sa précision d'arrondi. Un compagnon NEAR et un compagnon FULL ont **les mêmes besoins** après 5 minutes, à quelques pour cent près.
2. **Les événements ne sont pas échantillonnés** : le `CompanionEventBus` traite un événement **au moment où il se produit**, dans tous les LOD actifs, avec son horodatage. Une émotion ne « rate » donc jamais une réaction ; seule la fixation de l'état ralentit.

| Couche | FULL | NEAR | DORMANT |
|---|---|---|---|
| Besoins (intégration par `dt`) | toutes les 20 ticks | **toutes les 20 ticks** — même cadence, coût O(1) | rien ; rattrapage borné au chargement |
| Émotions (décroissance par `dt`) | 20 ticks | **40 ticks** | rien |
| Événements (`CompanionEventBus`) | immédiat | **immédiat** | aucun (non générés) |
| Décisions (arbitre) | 5 à 40 ticks (§3.3) | **100 ticks** | aucune |
| Tâche active (`updateTask` vanilla) | chaque tick | **chaque tick**, tâche allégée | aucune |
| Social | 20 ticks | paires proches uniquement | aucun |
| Dialogue / bulles | oui | non | non |
| `StatePublic` | 2 Hz si changement | 2 Hz si changement | aucun (entité détruite) |

Ce que NEAR ne fait **pas** : il ne gèle pas l'entité. Le corps continue de tourner (vanilla `onLivingUpdate`, `EntityTrackerEntry` continue d'envoyer position et rotation), donc un compagnon éloigné se déplace, tombe et vit normalement ; seules les couches *chères* (décision, social, dialogue) ralentissent. La pose envoyée reste cohérente parce qu'elle n'est émise que sur changement de révision.

Transition NEAR → FULL : **aucun rattrapage supplémentaire** n'est appliqué, puisque l'intégration par `dt` a déjà maintenu les besoins à jour. Le rattrapage borné (`offlineCatchUpCapTicks`) ne sert qu'après une absence de simulation réelle (chunk déchargé).

## 5. Comportement dans les chunks

- **Aucun chargement de chunk provoqué par le mod** : `playerChunkMap` et `ChunkProviderServer` restent maîtres. Toute lecture de position passe par `world.blockExists(x, y, z)` avant `getBlock`/`getTileEntity`. ✅ Doc GTNH.
- **Aucun ticket de chunk en v1 : la fonctionnalité est retirée, pas seulement désactivée.** Décision de l'utilisateur (27 nov. 2026) : un compagnon ne provoque **jamais** le chargement d'une zone, ni pour continuer une tâche, ni pour « rester chargé ». Concrètement : aucune référence à `ForgeChunkManager` dans le code, aucun `setForcedChunkLoadingCallback`, aucun appel à `requestTicket`/`forceChunk`, et la clé `keepLoadedWhenWorking` **disparaît** de la configuration — une clé qui ne fait rien est un mensonge. ✅ API existante, volontairement non utilisée.
- **Conséquence sur les tâches** : une tâche dont la cible sort d'un chunk chargé est **abandonnée** (`TASK_FAILED`, raison `UNLOADED`), journalisée une fois, et le compagnon rentre vers son gardien s'il est atteignable ; sinon il reste `DORMANT` avec son profil intact. Aucune tâche ne « reprend » un chunk pour survivre.
- **Réexamen** : fonctionnalité reportée à une version ultérieure, avec quota explicite (1 ticket/joueur) et décision explicite si elle revient (`RISKS.md` R-19).
- **Déchargement** : `ChunkEvent.Unload` → marquage `DORMANT` + flush différé du profil. Aucune entité retenue en mémoire.
- **Rechargement** : réconciliation par `uuid` (voir `NETWORK_DESIGN.md` §7.4). Coût O(profils de la région), pas O(tous les profils) : index spatial par chunk (`Map<chunkKey, Set<uuid>>`) reconstruit au chargement du monde.

## 6. Coût du social (O(n²) évité)

Le social est le piège classique : 64 compagnons → 2016 paires si on teste toutes les paires.

Stratégie :
1. **Grille spatiale par dimension**, cellules de 8 blocs, reconstruite à chaque tick social (fréquence 20 ticks), uniquement pour les compagnons `FULL`.
2. Seules les paires **dans la même cellule ou cellules adjacentes** sont évaluées → O(n × k) avec k petit (≤ 6 en pratique).
3. Budget global de paires évaluées par seconde (ex. 64) ; au-delà, on reporte.
4. Coût par paire : distance au carré (pas de racine), test de relation existante (map), cooldown → quelques dizaines de nanosecondes.
5. Une interaction sociale ne déclenche **pas** de pathfinding systématique ; elle est soit verbale (bulle), soit une animation à distance. Se déplacer vers l'autre est une intention, donc budgétée.

## 7. Réseau

| Mesure | Valeur |
|---|---|
| `StatePublic` / `StateOwner` | 2 Hz, uniquement sur changement de révision ; `StatePublic` vers tous les trackers, `StateOwner` au propriétaire seul (`NETWORK_DESIGN.md` §3.3) |
| Taille par compagnon | ~8 octets en public (uuid compressé en index de session + revision + pose/émotion/progression) et ~6 octets en propriétaire (3 octets de besoins + intention) — charges utiles, hors encapsulation (§7.1) |
| `Bubble` | 1 / 6 s / compagnon, ≤ 160 octets |
| `Roster` | à la connexion seulement |
| `ProfileDetail` | à la demande, ≤ 4 Ko, 1 / s |
| C→S | token bucket 10 paquets/s/joueur |

Détail important : **ne pas** utiliser de paquet par compagnon par tick. Regrouper. Ne pas envoyer d'état à un joueur qui ne tracke pas l'entité. Ne pas envoyer si la révision n'a pas changé (un compagnon qui dort ne « bouge » pas).

### 7.1 Charge utile sérialisée ≠ bande passante réelle

Les chiffres du tableau ci-dessus sont des **charges utiles** (octets écrits par `toBytes`), pas du trafic. Un paquet réel paie en plus :
- l'encapsulation Forge/FML : identifiant de paquet, longueur, **nom du canal** (`MIYABICOMP`, renvoyé à chaque paquet) et discriminateur — de l'ordre de 10 à 15 octets incompressibles par paquet ;
- l'en-tête de compression vanilla (1 à 3 octets si le seuil de compression est actif) ;
- TCP/IP : ~40 octets par segment (IPv4 + TCP), **dominant** quand les paquets sont petits et fréquents.

Ordre de grandeur, 16 compagnons, 2 Hz, un joueur :

| Poste | Charge utile / envoi | Encapsulation | Trafic / s |
|---|---|---|---|
| `StatePublic` | 16 × 8 = 128 o | ~+50 o | ~0,36 Ko/s |
| `StateOwner` | 16 × 6 = 96 o | ~+50 o | ~0,29 Ko/s |
| `Bubble` (1 / 6 s) | ~160 o | ~+50 o | ~0,04 Ko/s |
| **Total** | ~0,45 Ko/s | | **~0,7 Ko/s** |

Conclusion : avec des paquets de cette taille, **l'encapsulation représente 30 à 45 % du trafic**. La cible de 1,5 Ko/s porte donc sur la **bande passante réelle**, avec une répartition indicative : `StatePublic` ≤ 0,5 · `StateOwner` ≤ 0,5 · bulles ≤ 0,2 · rafales (`Roster`, `ProfileDetail`) ≤ 0,3 Ko/s en moyenne amortie.

Ces chiffres restent des **estimations de conception** : les tailles d'en-tête doivent être relevées sur une capture (`tcpdump`/Wireshark), pas supposées. Si la cible est dépassée, le levier prévu — sans toucher aux niveaux de visibilité — est le **regroupement** : un unique paquet par fenêtre de 500 ms pour le propriétaire, contenant ses deux niveaux (il est seul destinataire, donc le niveau « propriétaire » reste respecté), divise le nombre d'en-têtes par deux.

## 8. Population et limites

| Limite | Défaut | Configurable | Portée |
|---|---|---|---|
| Compagnons par joueur | **16** | oui (1-64) | serveur |
| Compagnons par monde | 128 | oui (1-4096) | serveur |
| Compagnons par chunk | 4 | oui | serveur |
| Machines surveillées par compagnon | 8 | oui | serveur |
| Souvenirs par compagnon | 48 | oui (8-128) | serveur |
| Relations par compagnon | 32 | oui (4-64) | serveur |
| Paires sociales évaluées / s | 64 | oui | serveur |

Le quota est vérifié **à la création**, pas à chaque tick. Un joueur hors ligne conserve son quota par défaut (option contraire disponible).

## 9. Risques de performance identifiés et parades

| Risque | Pourquoi | Parade |
|---|---|---|
| Pathfinding en rafale | `PathNavigate` fait un A* coûteux ; 64 échéances qui tombent sur le même tick = pic | File dédiée plafonnée, 1 calcul/tick (2 en réflexe), quota 0,15 ms/tick, étalement par `pathPhase`, déduplication et cache LRU (§3.4) |
| Dépassement du budget | un ordonnanceur coopératif ne peut pas interrompre un item déjà commencé | admission sur coût estimé, pire cas borné, dette repayée au tick suivant, quarantaine à 2× (§3.2) |
| Faux positif de quarantaine sur `EMOTIONS` | seuil de 80 µs (2 × 40) sous le p95 mesuré de 171 µs (p50 24 µs, A2) : cinq mesures consécutives au-dessus peuvent couper un travail sain sous charge | `WARN` unique par épisode et état dans `/miyabi debug perf` pour le constater ; seuil **non relevé sans mesure par type** (A26) ; relever d'abord p95 et plus longue série consécutive au-dessus de 80 µs, par type, sur serveur dédié avec 4+ compagnons |
| Chargement de chunk accidentel | une lecture de bloc ou un A* hors chunk chargé charge la zone | `blockExists` systématique, aucune API `ForgeChunkManager` (§5), compteur de chargements en test |
| `updateTask()` par tick | comportement vanilla non contournable | peu de tâches actives, pas de tâche « décorative » |
| Scans d'inventaires | un inventaire de 64 slots × 16 compagnons × 2 Hz | uniquement à la demande (ordre explicite), index de slots en cache invalidé par `InventoryChangedEvent`/ouverture |
| Scans de machines GT | `getTileEntity` peut charger un chunk | liste bornée de machines désignées, `blockExists` d'abord, polling 40 ticks |
| Fuite mémoire d'entités | références conservées après unload | invariant I6 + WeakHashMap pour les vues client |
| Sauvegarde excessive | écriture NBT par tick | flag `dirty` + sauvegarde différée (autosave du monde) |
| Boucle de dialogue coûteuse | filtrage de milliers de répliques | index par tags + sélection en 2 étapes (tags → tirage pondéré) |
| Synchronisation excessive | un paquet par changement | batch 2 Hz + révision |
| Pathologies de `EntityTracker` | `trackingRange` trop grand | 64-80 blocs, `updateFrequency = 3` |

## 10. Plan de mesure

1. **Commande de diagnostic** `/miyabi debug perf` : coût moyen/pic du scheduler, décisions/s, ticks sautés par budget, taille des files, nombre d'entités par LOD, octets réseau/s, taille du `.dat`.
2. **Comparaison de base** : protocole figé en **§11** (une mesure unique sans le mod, sur le même monde et la même JVM) ; plus de va-et-vient « mod retiré puis réinstallé » à chaque campagne.
3. **Profilage** : VisualVM, ou YourKit si licence OSS. **JFR n'est pas disponible sur OpenJDK 8**, la JVM cible. Analyse des allocations dans la boucle de rendu et dans le scheduler.
4. **Test de charge** : 4 joueurs, 64 compagnons, zones chargées, tâches simultanées ; mesure du TPS serveur et du temps de tick.
5. **Test de sauvegarde** : 500 cycles save/load, vérification de l'absence de croissance du fichier.

6. **Rendu (Phase 9)** : 16 compagnons visibles, modèles, animations et expressions **finaux**, dans le pack GTNH 2.9.2 Java 8 complet (pas en run de dev), 1080p, distance de rendu par défaut. Mesurer le **delta** par rapport à la même scène sans compagnons, et séparer modèle / animation / expressions avec un interrupteur `debugFreezeAnimations`. Hypothèse à confirmer : ≤ 1 ms ajoutée.
7. **Réseau réel** : capture Wireshark/tcpdump sur 5 minutes, 2 clients ; comparer la charge utile (`/miyabi debug perf`) aux octets réellement transmis ; vérifier l'encapsulation ≤ 45 % (§7.1).
8. **Chunks** : compter les `ChunkEvent.Load` avec et sans compagnons actifs ; attendu : **aucune différence attribuable au mod**.
9. **NEAR** : deux compagnons identiques, l'un `FULL`, l'autre `NEAR` ; comparer les besoins après 5 et 20 minutes (écart attendu ≤ 2 %).

Aucun de ces tests n'a été exécuté. Les résultats seront consignés dans ce document au fil des phases, avec la configuration matérielle utilisée.

## 11. Base de référence vanilla (figée)

> **[DÉCISION] 7 décembre 2026 (utilisateur).** La base « sans le mod » n'est plus reproduite à chaque
> campagne : elle est **mesurée une seule fois**, sur le serveur de la campagne, **avant** d'y
> installer le jar, puis **figée** ici. Elle sert de **garde-fou**, pas de juge : V4-04 se prononce sur
> le compteur interne du mod (§2), pas sur une soustraction.

### 11.1 Pourquoi une base figée, et pas une soustraction

Un serveur GTNH 2.9.2 varie de plusieurs millisecondes d'un tick à l'autre (machines, fluides, mobs,
chunks qui se chargent). Soustraire deux moyennes prises à des moments différents produit un écart
dont l'incertitude dépasse largement les 500 µs visés : le résultat serait un chiffre, pas une mesure.
La base figée répond donc à une autre question, plus étroite et vérifiable : **le serveur se comporte-t-il
comme avant l'ajout du mod, dans les mêmes conditions ?**

### 11.2 Protocole (une seule fois, ≈ 40 min)

1. Sur la copie `server-p4b` (PR-3 du plan 4b), **avant** d'installer le mod : retirer
   `mods/miyabi*.jar` vers `mods-off/`. Même monde (`world-p4b`), mêmes `server.properties`, mêmes
   flags JVM que la campagne à venir.
2. Démarrer, attendre `Done (…s)!`, puis **3 min de chauffe** sans joueur connecté.
3. Relever **5 fois à 60 s d'intervalle** le temps de tick moyen : `/forge tps` (Forge 1.7.10).
   Repli si la commande n'existe pas : `/cofh tps` (CoFH Core est présent dans GTNH). **[HYPOTHÈSE]**
   l'une des deux répond ; le contrôle coûte une commande, à faire en tête de J0.
4. Retenir la **médiane** des 5 relevés, noter **min** et **max**.
5. Arrêter proprement, remettre le jar dans `mods/`. **Le même monde** sert ensuite à la campagne :
   base et mesure portent sur des conditions identiques.
6. Consigner le bloc §11.3 ci-dessous, daté, sans réécrire les blocs antérieurs.

### 11.3 Bloc à remplir (un bloc par base mesurée)

| Champ | Valeur |
|---|---|
| Date et heure | [[à remplir]] |
| Machine | CPU (modèle), RAM totale |
| JVM | `java -version` (attendu : Temurin 8.0.512) |
| Flags JVM | copie exacte de la ligne de lancement |
| `server.properties` | `view-distance`, `level-type`, `max-players`, `online-mode` |
| Monde | `level-name`, SHA-256 de `level.dat` |
| Mods | nombre de jars + empreinte de `ls mods/*.jar \| sort \| sha256sum` |
| Instrument | commande exacte (`/forge tps` ou `/cofh tps`) |
| Relevés (ms) | 5 valeurs, ordre chronologique |
| Valeur retenue | médiane, avec min et max |
| Conditions | aucun joueur connecté, 3 min de chauffe, 5 min de mesure |
| Limite | ce que cette base **ne** couvre pas (état du monde, météo, mobs) |

### 11.4 Règle d'usage

- **V4-04 se juge sur `/miyabi debug perf`** (moyenne et plafond en µs/tick du mod). La base figée
  n'entre pas dans le calcul du critère.
- **Garde-fou** : si, pendant la campagne, le tick moyen du serveur dépasse la base de plus de
  **2 ms** sans machine ni joueur pour l'expliquer, la mesure est **invalidée**, pas interprétée.
- **Re-mesure courte** (5 min) au début de chaque campagne. Si l'écart avec la base figée dépasse
  **10 %** (machine chargée, monde vieilli), la valeur **du jour** est utilisée et ajoutée en
  **nouveau bloc daté** — la base figée n'est jamais réécrite.
- Si ni `/forge tps` ni `/cofh tps` ne répondent : la base vanilla est **abandonnée par dérogation**,
  consignée comme telle, et seul le compteur interne du mod est utilisé.
