# Miyabi Companions — Préparation de la Phase 4 (version détaillée)

> **Statut : [DÉCISION] 3 décembre 2026 (A37)** — les douze décisions D-P4-1 à D-P4-12 sont **adoptées telles que recommandées** (§5) et la phase est **scindée en 4a / 4b** (§6 bis). **Aucune ligne de code n'est écrite.**
>
> **Convention** : **`j-h`** = jour-homme de travail (≈ 6 h effectives) ; **« jour Minecraft »** = 24 000 ticks = 20 minutes réelles.
>
> **Version 3 — 3 décembre 2026** : décisions adoptées, découpage 4a/4b, notation `j-h`.
>
> **Version 2 — 3 décembre 2026** : version détaillée demandée (« voir tout ce qu'il y a à faire »). La version 1 (même date) listait 12 tickets ; celle-ci descend au niveau des sous-tâches, des classes à créer, des fichiers touchés, des tests et des preuves attendues.

- **Phase** : 4 — IA, intentions, ordres, réseau de base.
- **Entrées** : `ROADMAP.md` (Phase 4), `ARCHITECTURE.md` §5–§5.2 et §9, `NETWORK_DESIGN.md` §3–§6, `PERFORMANCE.md` §2–§4, `RISKS.md`.
- **État de départ** : Phase 3 close (A19–A20), rendu placeholder vérifié (A33), GeckoLib déclaré et distribué (A34), dépendance confirmée par FML (A35), `master` = `7dcc16a`.

---

## 1. Definition of done de la phase

La Phase 4 est close quand **les sept affirmations** suivantes sont vraies, chacune avec sa preuve :

1. Un joueur donne six ordres à son compagnon, en solo, en LAN et sur serveur dédié à deux clients ; chaque refus renvoie une raison.
2. Le compagnon choisit seul une activité cohérente (manger, dormir, suivre, flâner) sans yo-yo visible sur 10 minutes.
3. 16 compagnons tiennent dans le budget : dépassement ≤ 0,3 ms, dette nulle en régime stable.
4. Aucun chunk n'est chargé par le mod, ni par un ordre, ni par une tâche.
5. Un client non propriétaire ne reçoit aucun champ privé (besoins, humeur, souvenirs).
6. Le serveur redémarre pendant une tâche : reprise ou abandon propre, aucun doublon d'entité.
7. Le jar serveur ne contient aucune classe cliente et démarre sans client.

---

## 2. Ce qui existe déjà — à ne pas refaire

| Brique | État | Réutilisé en Phase 4 pour |
|---|---|---|
| `CompanionProfile` (schéma 2, besoins, humeur, personnalité) | ✅ livré | source de vérité pour l'arbitre |
| `NeedsSystem`, `EmotionSystem`, `CompanionEventBus` | ✅ livrés, testés | entrées des décisions ; `FED`/`SLEPT` deviennent réels |
| `CompanionLifecycle`, `CompanionClaim`, `CompanionRuntimeRegistry` | ✅ livrés | spawn/despawn, réconciliation |
| `CompanionWorldData`, `CompanionProfileNbt` | ✅ livrés | persistance, purge à la suppression |
| `EntityCompanion` (NBT, DataWatcher 12/13, spawn data, noyade, animations) | ✅ livré | support des tâches et de l'état |
| `SimulationPilot`, `SimulationHandler`, commandes `debug` | ✅ livrés | banc de test headless, `/miyabi debug perf` |
| `ItemKeepsake`, `ItemMiyabiDebugger` | ✅ livrés | création, diagnostic |
| Rendu GeckoLib + assets placeholder | ✅ livré | animation `sit`/`sleep` si D-P4-2 |

**Conséquence** : la Phase 4 ajoute de l'**IA**, du **réseau** et de l'**interface**, pas de la persistance ni du cycle de vie.

---

## 3. Tout ce qu'il y a à faire — inventaire complet

### A. Environnement et prérequis (3 items)

1. Copier `dist/miyabicompanions-1b07957.jar` (ou le build courant) et `dist/geckolib-unofficial-1.7.10-1.0.4.jar` dans le client Prism.
2. Préparer un **serveur de test Phase 4** (copie du monde + les deux jars) sans toucher au 25565 avant la vérification finale.
3. Vérifier au démarrage : `Missing mods` absent, `GeckoLib 3.0.40` listé, `/summon` fonctionne.

### B. Réseau (13 items)

4. Créer le paquet `network` : `CompanionNetwork` (canal `MIYABICOMP`, `newSimpleChannel`).
5. Enregistrer six messages avec des discriminateurs **stables** : `0x01 CompanionCommand`, `0x14 Ack`, `0x10 StatePublic`, `0x17 StateOwner`, `0x15 Rules`, `0x11 Roster`.
6. Écrire les codecs `toBytes`/`fromBytes` avec **bornes avant allocation** (longueur de chaîne, nombre d'éléments, index d'énumération).
7. Implémenter `IMessage` + `IMessageHandler` côté serveur pour `CompanionCommand`.
8. Implémenter les handlers côté client pour `StatePublic`, `StateOwner`, `Rules`, `Roster`, `Ack`.
9. Ajouter un **token bucket** par joueur (10 ordres/s, 20 ticks par compagnon).
10. Valider côté serveur : propriété, dimension, distance ≤ 48, entité vivante, chunk chargé pour une cible.
11. Renvoyer **toujours** un `Ack` avec un code (`OK`, `NOT_OWNER`, `NOT_FOUND`, `OUT_OF_RANGE`, `UNLOADED`, `COOLDOWN`, `LIMIT_REACHED`, `INVALID`, `BUSY`, `DENIED`).
12. Ajouter le **log temporaire du nom de thread** dans `onMessage` (retiré après la campagne P4-10).
13. Envoyer `Rules` à la connexion (`PlayerLoggedInEvent`) et `Roster` juste après.
14. Refuser un paquet inconnu ou tronqué sans exception (rejet + compteur de diagnostic).
15. Documenter le format des six paquets dans `NETWORK_DESIGN.md` (section « implémenté »), sans changer le contrat.
16. Vérifier la taille réelle des paquets (objectif ≈ 8 o/compagnon pour `StatePublic`, ≈ 6 o pour `StateOwner`).

### C. État et synchronisation (8 items)

17. Ajouter une `revision` monotone par compagnon (runtime serveur, remise à zéro au restart).
18. `StatePublic` : `uuid`, `revision`, `pose`, `emotion` dominante, `workProgress` — **jamais** de besoin.
19. `StateOwner` : `uuid`, `revision`, 5 besoins compactés (3 octets), `intentClass`, `taskFlags` — propriétaire uniquement.
20. Cache client par `uuid` : ignorer une `revision` ≤ à celle déjà appliquée.
21. Brancher `StatePublic` sur `EntityTracker` (2 Hz, seulement si la révision a changé).
22. Brancher `StateOwner` sur la connexion du propriétaire (même cadence, même filtre).
23. Compléter le DataWatcher si nécessaire (pose déjà en 13 ; émotion dominante à ajouter en 14 ou via `StatePublic` seulement — **décision technique à prendre en P4-02**).
24. Test unitaire : un `StatePublic` ne peut pas sérialiser un champ privé (le test échoue si le champ est ajouté au mauvais message).

### D. `CompanionScheduler` (11 items)

25. Structure `CompanionRuntime` : `nextDecisionTick`, `lodTier`, `priorityBucket`, `pathPhase`, `intent`, `task`, `revision`, compteurs.
26. Quatre buckets de priorité + index circulaire (O(1) par sélection).
27. Budget par tick : `tickBudgetMicros`, sous-budgets 70 % décisions / 20 % social / 10 % marge.
28. Admission par coût estimé (EWMA par type d'item) ; on n'entame pas ce qui ne tient pas.
29. Dette : dépassement mesuré retiré du tick suivant, plancher 25 %.
30. Quarantaine automatique d'un type d'item qui dépasse 2 × son pire cas déclaré.
31. Compteur d'équité (anti-famine) et round-robin.
32. LOD : `FULL` (≤ 96 blocs), `NEAR` (au-delà, entité chargée), `DORMANT` (chunk déchargé) ; transitions définies.
33. Intervalles par situation : 5 / 20 / 40 / 100 ticks (table `PERFORMANCE.md` §3.3).
34. Aucune allocation dans la boucle chaude (pas de `Stream`, pas d'itérateur alloué).
35. Instrumentation : `overruns`, `maxOvershootMicros`, `budgetDebt`, `itemsParTick`.
36. Tests purs à horloge simulée : dépassement borné, dette nulle, aucun compagnon affamé sur 10 000 ticks.

### E. `IntentDirector` (10 items)

37. Type `Intent` (énumération ou classe scellée) : `IDLE`, `FOLLOW`, `STAY`, `GO_HOME`, `REST`, `EAT`, `WANDER`, `FLEE`, `ORDER_FOLLOW`, `ORDER_STAY`…
38. Fonction d'utilité : somme pondérée besoins × personnalité + contexte − coût × relation.
39. Hystérésis par intention (seuil d'entrée ≠ seuil de sortie) pour tuer le yo-yo.
40. Ordre strict de priorité : réflexe > survie > ordre du gardien > travail > social > idle.
41. Non-interruptibilité : une intention `nonInterruptible` ne cède qu'à un réflexe.
42. Évaluation réflexe bon marché (danger, lave, chute) à chaque passe.
43. Décision = **aucun accès monde** (pas de `getBlock`) : uniquement profil + runtime + position.
44. Déterminisme : aucun `Random` non seedé ; tests reproductibles.
45. Journal de décision (debug) : intention retenue + score des deux suivantes.
46. Tests : deux personnalités → deux choix ; 1 000 ticks sans oscillation ; saturation des besoins → priorité correcte.

### F. `BehaviorExecutor` et tâches (14 items)

47. `BehaviorExecutor` : traduit une intention en 0 ou 1 tâche active, avec `setMutexBits` (MOVE=1, LOOK=2, INTERACT=4, WORK=8).
48. Retrait propre : arrêt de tâche, remise à zéro des flags, pas de tâche fantôme.
49. Tâche **suivre** (`EntityAIFollowOwner` ou équivalent adapté au gardien).
50. Tâche **rester** (assis/immobile, sans pathfinding).
51. Tâche **venir** (cible ponctuelle, abandon si injoignable).
52. Tâche **rentrer** (foyer du profil, dimension différente = échec propre).
53. Tâche **se reposer** (nuit ou énergie basse ; animation `sleep` si D-P4-2).
54. Tâche **flâner** (errements bornés ≤ 16 blocs autour du point d'ancrage).
55. Tâche **manger** (consomme un item autorisé de l'inventaire du gardien ou du monde, **jamais** un item inventé).
56. Tâche **fuir** (réflexe : s'éloigner d'une source de dégâts, 5 s max).
57. Priorité et interruption : une tâche d'ordre est interrompue par un réflexe, pas par une flânerie.
58. Émission d'événements : `TASK_DONE`, `TASK_FAILED` via `CompanionEventBus`.
59. Aucun chargement de chunk : vérifier `world.blockExists` avant toute lecture.
60. Tests : une seule tâche active, arrêt propre, aucune fuite de référence après retrait.

### G. Pathfinding (8 items)

61. `PathService` : file dédiée plafonnée (128), rejet + backoff au-delà.
62. Quota 0,15 ms/tick, au plus 1 calcul/tick en voie normale, 2 avec la voie réflexe.
63. `pathPhase = hash(uuid) % 20` : une demande n'est éligible qu'à certains ticks.
64. Réutilisation du chemin tant que la cible n'a pas bougé de plus de 2 blocs.
65. Distance plafonnée à 32 blocs, découpage en paliers au-delà.
66. Déduplication : même dimension + même cible arrondie + même profil → un seul chemin partagé.
67. Cache LRU 64 entrées, TTL 100 ticks, invalidation sur `BlockEvent`.
68. Abandon après 3 échecs consécutifs → `TASK_FAILED` + backoff 200 ticks.
69. Mesures : `pathRequests/s`, `pathComputes/s`, `pathComputeMaxMicros`, `pathQueueDepth`, `pathFailRate`.

### H. Ordres, GUI et clavier (12 items)

70. `CompanionCommand` de bout en bout : clic → paquet → validation → intention → `Ack`.
71. Six ordres joueur : suivre, rester, venir, rentrer, se reposer, flâner (D-P4-4).
72. Cooldown par compagnon (20 ticks) et par joueur (token bucket).
73. Keybind configurable (Forge `KeyBinding`, catégorie « Miyabi »).
74. GUI en **liste** (D-P4-3) : sélection du compagnon, six entrées, état désactivé + raison.
75. Sélection : compagnon le plus proche à ≤ 48 blocs, ou celui visé.
76. Textes `lang/en_US.lang` et `fr_FR.lang` pour chaque ordre, chaque code d'`Ack`, chaque titre de GUI.
77. Icône/onglet si nécessaire (aucune texture nouvelle au-delà d'un fond de GUI).
78. HUD minimal (si D-P4-1) : cinq jauges + émotion dominante, position configurable.
79. Rafraîchissement du HUD uniquement à la réception d'un état (pas de calcul par frame).
80. Aucune décision côté client : la GUI n'affiche que ce que le serveur a envoyé.
81. Gestion du cas « aucun compagnon » : message clair, pas de GUI vide.
82. Test manuel : ouvrir/fermer la GUI ne désynchronise pas le jeu (pas de pause, pas de fuite).

### I. Administration et diagnostic (7 items)

83. `/miyabi order <uuid|nearest> <ordre>` pour les tests sans GUI.
84. `/miyabi delete <uuid>` + purge des tampons et alertes (R3-07) si D-P4-6.
85. `/miyabi debug perf` : scheduler, chemins, paquets, LOD, notifications.
86. Compteurs de paquets : envoyés/reçus/rejetés par type.
87. Trace de décision par compagnon (`debug intent <uuid>`), lecteur seul.
88. Vérification OP : les commandes d'administration restent réservées au niveau 2.
89. Aucune commande ne crée ni ne déplace un chunk.

### J. Tests (11 items)

90. Tests unitaires codecs : aller-retour, chaîne trop longue, liste énorme, énumération inconnue, paquet tronqué.
91. Tests unitaires visibilité : `StatePublic` sans besoin ; `StateOwner` réservé au propriétaire.
92. Tests unitaires scheduler : budget, dette, équité, LOD, 10 000 ticks.
93. Tests unitaires arbitre : déterminisme, hystérésis, priorités, personnalité.
94. Tests unitaires exécuteur : une tâche, arrêt propre, mutex.
95. Tests unitaires `PathService` : quota, `pathPhase`, dédup, abandon après 3 échecs.
96. Tests unitaires commandes : validation, codes `Ack`, token bucket.
97. Simulation headless : 3 jours avec ordres périodiques, aucun état incohérent.
98. Campagne protocole : solo, LAN, dédié 2 clients, spam 500, chunk non chargé, redémarrage.
99. Test de non-régression : les 180 tests existants restent verts.
100. Test de jar : `unzip -l` sans `client/`, `runServer` sans exception.

### K. Documentation (6 items)

101. `TEST_PROTOCOL_P4.md` (cas, commandes, preuves attendues).
102. `RAPPORT.md` : une entrée par lot, addenda pour les corrections.
103. `ROADMAP.md` : état de la Phase 4 au fil des jalons.
104. `NETWORK_DESIGN.md` : section « implémenté » (formats réels, tailles mesurées).
105. `PERFORMANCE.md` : budget réellement appliqué + mesures.
106. `CURRENT_STATE.md` et `COMPATIBILITY.md` si une dépendance ou un comportement change.

**Total : 106 items**, dont 45 items de code, 21 de tests, 13 de réseau, 12 d'interface/commandes, 6 de documentation, 3 d'environnement (les autres sont des vérifications transverses).

---

## 4. Architecture détaillée

### 4.1 Packages prévus

```
com.miyabi.companions
├── network/            CompanionNetwork, messages, handlers, TokenBucket
├── runtime/            CompanionRuntime, RuntimeRegistry (volatile, serveur)
├── ai/
│   ├── scheduler/      CompanionScheduler, Budget, Admission, LodPolicy
│   ├── intent/         Intent, IntentDirector, IntentScore
│   ├── behavior/       BehaviorExecutor, tasks/
│   └── path/           PathService, PathRequest, PathCache
├── client/
│   ├── gui/            GuiCompanionOrders, HudCompanionNeeds
│   ├── input/          KeyBindings
│   └── state/          ClientCompanionState (cache, révisions)
└── command/            CommandMiyabi (+ order, delete, debug perf, debug intent)
```

Règles : `network` et `runtime` sont du **code commun** (aucun import client) ; `client.*` n'est chargé que par `ClientProxy`.

### 4.2 Cycle d'une décision (un compagnon, un tick éligible)

1. Le scheduler sélectionne l'item (bucket, échéance, équité).
2. Vérifie le budget restant avec le coût estimé.
3. `IntentDirector` calcule les scores (profil + runtime + position, aucun accès monde).
4. Compare au seuil d'hystérésis de l'intention courante.
5. Si changement : `BehaviorExecutor` retire l'ancienne tâche, installe la nouvelle.
6. Si la tâche a besoin d'un chemin : `PathRequest` dans la file dédiée (jamais de calcul ici).
7. Met à jour `nextDecisionTick`, l'EWMA de coût, la `revision` si l'état public change.
8. Écrit éventuellement une ligne de trace (debug).

### 4.3 Cycle d'un ordre (joueur → effet)

1. Keybind ou GUI : sélection du compagnon cible.
2. Client : construit `CompanionCommand` (uuid, commandId, flags, position éventuelle).
3. Envoi ; aucune modification locale de l'état.
4. Serveur, `onMessage` (thread de jeu) : token bucket, propriété, dimension, distance, entité vivante.
5. Échec → `Ack` avec code, aucun changement.
6. Succès → intention d'ordre installée, priorité 3, `nonInterruptible` sauf réflexe.
7. `Ack OK` immédiat (pas d'attente de fin de tâche).
8. Exécution ; `TASK_DONE`/`TASK_FAILED` plus tard.
9. `StateOwner` reflète la nouvelle intention à la prochaine révision.

---

## 5. Décisions — **adoptées le 3 décembre 2026**

> Les douze décisions ci-dessous sont **validées telles que recommandées** (A37). Chaque ticket qu'elles bloquaient est donc débloqué ; les options non retenues restent écrites pour mémoire — elles documentent ce qui a été écarté, pas une alternative encore ouverte.

| ID | Sujet | Recommandation | Conséquence si A |
|---|---|---|---|
| D-P4-1 | HUD minimal | **oui** | +1 ticket partiel (P4-02b), valide `StateOwner` visuellement |
| D-P4-2 | Clips `sit` + `sleep` | **oui** | +1 h de JSON, ordres lisibles |
| D-P4-3 | GUI en liste | **oui** | P4-06 sans géométrie de roue |
| D-P4-4 | 6 ordres + 2 autonomes | **oui** | reformule V4-01 et `ROADMAP.md` |
| D-P4-5 | Ordres au propriétaire seul | **oui** | `NOT_OWNER` testé, pas de co-gestion |
| D-P4-6 | `/miyabi delete` + purge | **oui, en fin de phase** | ferme R3-07 |
| D-P4-7 | Notifications attention seule | **oui** | aucun changement de code |
| D-P4-8 | Pas de `protocolVersion` | **oui** | -0,5 j, FML suffit |
| D-P4-9 | `PathNavigate` vanilla | **oui** | -2 j par rapport à un A* maison |
| D-P4-10 | LOD `NEAR` | **oui** | critère V4-06 mesurable |
| D-P4-11 | Budget 2 000 µs plafond / 500 µs cible | **oui** | à écrire dans `PERFORMANCE.md` |
| D-P4-12 | Serveur de test séparé | **oui** | P4-00 sur copie, 25565 intact |

**Si une décision est refusée**, le ticket correspondant est réécrit avant de commencer : aucune décision n'est « contournée » en cours de route.

---

## 6. Tickets détaillés (inventaire de référence)

> Les tickets P4-00 à P4-11 ci-dessous restent l'**inventaire détaillé de référence** : ils décrivent toutes les sous-tâches. Leur répartition effective dans 4a / 4b, avec les identifiants `P4a-*` / `P4b-*`, est en **§6 bis**.
>
> Coûts en **j-h** **[HYPOTHÈSE]**, hors attente de décisions. « Preuve » = ce qui sera montré dans le rapport.

### P4-00 — Environnement (0,25 j) · dépend de D-P4-12

- Copier les deux jars sur le client Prism ; vérifier `dist/*.sha256`.
- Créer la copie de serveur `server-p4` (monde copié, port dédié, deux jars).
- Vérifier : `Missing mods` absent, `/summon` OK, `/miyabi debug stats` OK.
- **Preuve** : deux logs de démarrage.

### P4-01 — Socle réseau (1,5 j) · dépend de D-P4-8

- `CompanionNetwork` + six messages + discriminateurs.
- Codecs bornés, tests unitaires associés (items 90).
- `Rules` + `Roster` à la connexion ; `Ack` de test.
- `TokenBucket` + compteurs.
- Log temporaire de thread dans `onMessage`.
- **Preuve** : tests codecs verts, log de thread `Server thread`, `Rules` reçu côté client.

### P4-02 — État synchronisé (1,5 j) · dépend de P4-01, D-P4-1

- `revision`, `StatePublic`, `StateOwner`, cache client.
- `StatePublic` via `EntityTracker`, `StateOwner` via propriétaire.
- HUD minimal (si D-P4-1) : jauges + émotion.
- **Preuve** : test de non-fuite (items 91), capture d'écran du HUD, deux clients.

### P4-03 — Scheduler (2 j) · dépend de D-P4-10/11

- `CompanionRuntime`, buckets, budget, EWMA, dette, quarantaine, équité.
- LOD `FULL`/`NEAR`/`DORMANT` + intervalles.
- Compteurs.
- **Preuve** : tests à horloge simulée (10 000 ticks), aucune allocation mesurée sur 1 200 ticks.

### P4-04 — Arbitre (2 j)

- `Intent`, scores, hystérésis, priorités, réflexe.
- Trace de décision.
- **Preuve** : déterminisme (deux runs identiques), 0 oscillation sur 1 000 ticks, deux personnalités → deux comportements.

### P4-05 — Exécuteur et tâches (2 j) · dépend de P4-04, D-P4-2

- `BehaviorExecutor` + 8 tâches + mutex + arrêt propre.
- Événements `TASK_DONE`/`TASK_FAILED`.
- **Preuve** : une seule tâche active, aucune tâche fantôme, comportement visible en jeu.

### P4-06 — Ordres et interface (2 j) · dépend de P4-01/05, D-P4-3/4/5

- `CompanionCommand` complet, validation, `Ack` motivé.
- GUI liste + keybind + textes.
- `/miyabi order` pour les tests.
- **Preuve** : six ordres exécutés, six refus motivés (non-propriétaire, distance, dimension, chunk, cooldown, entité absente).

### P4-07 — Pathfinding (1,5 j) · dépend de P4-05, D-P4-9

- `PathService`, file, quota, `pathPhase`, réutilisation, dédup, cache, backoff.
- **Preuve** : `pathQueueDepth`, `pathComputeMaxMicros`, zéro calcul dans la décision.

### P4-08 — Diagnostic (0,5 j)

- `/miyabi debug perf`, `debug intent`, compteurs de paquets.
- **Preuve** : sortie chiffrée reproductible.

### P4-09 — Cycle de vie et suppression (1,5 j) · dépend de P4-06, D-P4-6

- Ordre pendant déchargement, reprise après redémarrage.
- `/miyabi delete` + purge R3-07.
- **Preuve** : scénario de redémarrage, `.dat` sans orphelin, R3-07 fermé.

### P4-10 — Campagne de tests (1,5 j)

- `TEST_PROTOCOL_P4.md` + exécution des cas 01–12.
- Deux clients, spam, chunks, thread, redémarrage.
- **Preuve** : rapport par cas, logs joints.

### P4-11 — Clôture (0,5 j)

- Mesures finales, risques, rapport de phase, docs.
- **Preuve** : décision de clôture.

**Total : ≈ 17 jours**, à majorer de ~20 % d'aléas → **≈ 20 jours** **[HYPOTHÈSE]**.

---

## 6 bis. Répartition 4a / 4b (décidée le 3 décembre 2026)

### Phase 4a — « jouable » (≈ 6,25 j-h, soit ≈ 7,5 j-h avec 20 % d'aléas)

| Ticket | Contenu | Coût |
|---|---|---|
| P4a-00 | Environnement : deux jars dans Prism, serveur de test dédié (D-P4-12) | 0,25 |
| P4a-01 | Réseau minimal : `CompanionCommand` + `Ack`, codecs bornés, validation complète, token bucket, log de thread (D-P4-5, D-P4-8) | 1 |
| P4a-02 | Arbitre : intentions de base, utilité, hystérésis, priorités, trace de décision | 1,25 |
| P4a-03 | Exécuteur + quatre tâches (suivre, aller à un point, rester, flâner) + clips `sit`/`sleep` sur le placeholder (D-P4-2) | 1,5 |
| P4a-04 | GUI en liste, keybind, `/miyabi order`, textes (D-P4-3) | 1,25 |
| P4a-05 | Tests unitaires, session solo de bout en bout, rapport | 1 |

**Prouvé à la fin de 4a** : six ordres exécutés ou refusés avec raison, choix autonome lisible, aucune exception, un seul joueur. **Non prouvé** : budget sous charge, LOD, multi, état synchronisé.

### Phase 4b — « durcie » (≈ 11 j-h, réductible à 6–8 selon mesures)

| Ticket | Contenu | Coût |
|---|---|---|
| P4b-01 | `StatePublic`/`StateOwner`, `revision`, cache client, HUD cinq jauges (D-P4-1) | 1,5 |
| P4b-02 | Scheduler budgété (admission, EWMA, dette, quarantaine, équité) + LOD `NEAR` (D-P4-10, D-P4-11) | 2 |
| P4b-03 | Service de pathfinding (file, quota 0,15 ms, `pathPhase`, cache, backoff) — si la mesure de 4a le justifie (D-P4-9) | 1,5 |
| P4b-04 | `manger` et `fuir` autonomes (D-P4-4), consommation réelle d'items | 1,5 |
| P4b-05 | `Rules`/`Roster`, `/miyabi delete` + purge R3-07 (D-P4-6, D-P4-7) | 1,5 |
| P4b-06 | Campagne 2 clients + serveur dédié, `/miyabi debug perf`, spam 500 | 2,5 |
| P4b-07 | Clôture : mesures, risques, rapport de phase | 0,5 |

**Déclencheurs de 4b** : passage en multi-joueurs, mesure de 4a dépassant la cible de `PERFORMANCE.md`, ou besoin du HUD. Tant qu'aucun n'est vrai, 4a reste jouable en solo.

## 7. Ordre, dépendances, parallélisation

```
P4-00
  └─ P4-01 ──► P4-02
        └────────────► P4-06 ──► P4-09
P4-03 ──► P4-04 ──► P4-05 ──► P4-07
                        └──► P4-08 ──► P4-10 ──► P4-11
```

- **Parallélisable** : P4-03 (scheduler) peut démarrer avant P4-02, car il ne dépend que du profil existant.
- **Chemin critique** : P4-01 → P4-02 → P4-06 → P4-09 → P4-10.
- **Jalons** : J1 réseau (P4-01/02), J2 IA (P4-03/04/05), J3 ordres (P4-06/07), J4 preuves (P4-08→P4-11).

---

## 8. Critères d'acceptation détaillés

| ID | Critère | Procédure exacte | Preuve attendue |
|---|---|---|---|
| V4-01 | Ordres en solo, LAN, dédié 2 clients | 6 ordres × 3 environnements | tableau de résultats, 18 lignes |
| V4-02 | Refus toujours motivé | 6 refus provoqués volontairement | codes `Ack` |
| V4-03 | Thread de jeu | log temporaire `Thread.currentThread().getName()` | `Server thread` / thread client, jamais `Netty` |
| V4-04 | Budget 16 compagnons | 1 200 ticks, `/miyabi debug perf` | moyenne, dépassement, dette |
| V4-05 | Aucun chunk chargé | compteur `ChunkEvent.Load` avant/après 5 min | delta ≈ bruit de fond |
| V4-06 | `NEAR` ≈ `FULL` | 5 min, deux compagnons, mêmes événements | écart ≤ 2 %, décisions ≤ 1/5 s |
| V4-07 | Confidentialité | client B non propriétaire, capture | aucun champ privé |
| V4-08 | Spam 500 ordres | rafale depuis un client | rejets, TPS stable |
| V4-09 | Décodage hostile | paquet tronqué, chaîne 10 Mo | rejet, aucune exception |
| V4-10 | Redémarrage en tâche | arrêt pendant une tâche | reprise ou `TASK_FAILED`, 0 doublon |
| V4-11 | Jar serveur propre | `unzip -l` + `runServer` | 0 classe `client/` |

---

## 9. Risques et parades

| Risque | Parade | Vérification |
|---|---|---|
| R-15 coût CPU | budget, LOD, pathfinding hors décision | V4-04 |
| R-7 threading | pas de hand-off, handler court, test de thread | V4-03 |
| R-20/21/24 sécurité | validation avant allocation, propriété, débit | V4-07/08/09 |
| R-30 friction | autonomie réelle (manger, dormir seuls) | test « 30 min sans s'en occuper » |
| R-41 nourrissage | `FED` produit par la tâche manger | V4-06 + observation |
| R-1/R-2 périmètre | ce document ; tout ajout = décision | revue de fin de phase |
| R-32 attentes visuelles | liens `sit`/`sleep` sur placeholder | revue visuelle |

---

## 10. Questions techniques à lever

1. Nombre maximal de nœuds de `PathFinder` en 1.7.10 (borne le pire cas) — **inconnu**.
2. `EntityAITasks` avec 8 tâches et `setMutexBits` : à vérifier sur le code source, pas sur la doc.
3. `KeyBinding` + `KeyInputEvent` en 1.7.10 sans dépendance : test minimal avant la GUI.
4. Taille réelle de `StatePublic`/`StateOwner` après sérialisation.
5. Coût d'un `Ack` par ordre à deux joueurs (aucun risque identifié, à mesurer).
6. Faut-il un DataWatcher pour l'émotion dominante, ou `StatePublic` suffit-il ? (à trancher en P4-02)

---

## 11. Ce que la phase ne prouvera pas

- La qualité littéraire du dialogue (Phase 5).
- Le rendu final ni son coût (Phase 9).
- La tenue sur 100 cycles de connexion (STAB-01, avant bêta).
- Le comportement sur un serveur public saturé.
- L'absence de régression dans le pack complet (un run de dev ne reproduit pas GTNH).

---

## 12. Décisions prises (3 décembre 2026)

| # | Décision retenue | Où elle s'applique |
|---|---|---|
| D-P4-1 | HUD minimal à cinq jauges | 4b (P4b-01) |
| D-P4-2 | Clips `sit` + `sleep` sur le placeholder | 4a (P4a-03) |
| D-P4-3 | GUI d'ordres en liste | 4a (P4a-04) |
| D-P4-4 | 6 ordres joueur + `manger`/`fuir` autonomes | 4a (ordres) / 4b (autonomes) |
| D-P4-5 | Ordres réservés au propriétaire (`NOT_OWNER` sinon) | 4a (P4a-01) |
| D-P4-6 | `/miyabi delete` + purge R3-07 | 4b (P4b-05) |
| D-P4-7 | Notifications limitées à l'attention | inchangé |
| D-P4-8 | Aucun `protocolVersion` explicite | 4a (P4a-01) |
| D-P4-9 | `PathNavigate` vanilla d'abord | 4a ; service en 4b si mesure le justifie |
| D-P4-10 | LOD `NEAR` | 4b (P4b-02) |
| D-P4-11 | Budget : 2 000 µs plafond, 500 µs cible | 4b ; écrit dans `PERFORMANCE.md` |
| D-P4-12 | Serveur de test séparé | 4a (P4a-00) |

**Effet documentaire** : `ROADMAP.md` (Phase 4 annotée 4a/4b), `PERFORMANCE.md` (§2 budget explicité, §3 scheduler en 4b, §4 `NEAR` en 4b), `NETWORK_DESIGN.md` (§3 deux paquets en 4a, §8 pas de `protocolVersion`) sont mis à jour dans le même mouvement (A37).

**Prochaine étape** : `P4a-00` puis `P4a-01`, sur autorisation.
