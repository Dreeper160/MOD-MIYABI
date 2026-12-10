# RAPPORT — Miyabi Companions

> Rapport d'intervention rédigé par l'agent développeur (Freebuff) à destination de la revue technique
> (CodeRabbit, auto-revue, utilisateur). Ce fichier décrit ce qui a été fait, prouvé, non vérifié ou laissé en suspens.
> Il ne constitue ni une validation, ni une autorisation de modifier le dépôt.

## Mode d'emploi

- Les **six interventions les plus récentes** figurent dans ce fichier, de la plus récente à la plus ancienne.
- Les interventions plus anciennes sont archivées dans `reports/INT-AAAAMMJJ-NN.md`, sans suppression ni réécriture.
- Le dossier `reports/` est créé lors de la **première intervention nécessitant un archivage**, c'est-à-dire à partir de la **septième** intervention conservée dans l'historique ; aucune entrée n'est supprimée ni réécrite.
- Chaque entrée est **immuable** : une correction ultérieure se fait par **addendum daté** dans l'entrée concernée.
- Statuts utilisés : **[FAIT]** (vérifié, preuve citée), **[HYPOTHÈSE]**, **[PROPOSITION]**, **[DÉCISION]**, **[INCONNU]**.
- Un rapport relu ne vaut pas autorisation : seule une décision explicite de l'utilisateur autorise la suite.
- Sections obligatoires : **A** Informations générales · **B** Résumé des travaux · **C** Modifications du code ·
  **D** Architecture et sécurité · **E** Tests et vérifications · **F** Problèmes et limites · **G** Git · **H** Revue externe ou décision de l'utilisateur,
  précédées d'un **périmètre de revue**.

## Index des interventions

| ID | Date | Objet | Revue |
|---|---|---|---|
| `INT-20261210-01` | 2026-12-10 | `debug perf` : compteurs pathfinding, social (`n/d`, aucun système codé), réseau ; 9 tests ; tick à 10 858 µs classé « observé une fois, non reproductible » | en attente |
| `INT-20261207-02` | 2026-12-07 | P4b-04 : fuite absente en solo — `DECISION` était mise en quarantaine sur une mesure unique ; politique de quarantaine (3 mesures de chauffe + 5 consécutives), pire cas `DECISION` 80→200 µs, preuve en jeu `hostile=2` → `FLEE pose`, ordre `STAY` mémorisé ; traces retirées ; mesure (addendum A2) : aucun travail coupé, bornes à conserver (proposition) ; auto-revue A3 ; correctifs A4 ; options C3 (A5) ; O2 implémenté (A6, 337 tests) ; péremption conservatrice, test à 64 profils et politique extraite (A7), auto-revue A8 (344 tests) | en attente |
| `INT-20261207-01` | 2026-12-07 | D3–D5 : sonde archivée (`05f3d64c…`, `0e83a64f…`, `d80ddc43…`) et retirée, jar J1 `8b9d740c…` installé serveur + client, `world-p3-10`/`GO_HOME` restaurés, commit `3961e94` des documents de clôture sans push ; `NOT_FOUND` toujours **non observé** ; campagne `P4A-NOTFOUND-01` préparée (procédure manuelle + harnais, non exécutés) ; **addendum A1** (2026-12-07 20:49:34) : variante H2 exécutée, `[NET] Ordre refuse (NOT_FOUND)` **observé** côté serveur, `Ack` client non relevé | en attente |
| `INT-20261205-08` | 2026-12-05 | P4A-LAN-01 : sonde `ChunkEvent.Load`, build, jars et monde neuf ; puis M0/M1 (**118** chargements), GUI 2, six ordres M2–M7 avec `[INTENT]` + `Ack recu : OK` client + comportements ; refus `OUT_OF_RANGE`/`COOLDOWN` observés, M9 validé, `NOT_FOUND` **non vérifié** (course perdue) ; addenda A12–A18 : captures GUI des six pieds de page, M8 exécuté (**clôture OK** sous limites de couverture), arrêt du serveur, checklist de reprise, dossier de décision puis **clôture 4a signée** (limites L1–L9 acceptées) | en attente |
| `INT-20261203-07` | 2026-12-03 | P4a-05 : build propre `90204cc`, cas P4A-05-00 **OK**, fiche §9 armée, procédure §2.4 ; addenda A17–A19 : jar `7fdba1b` installé des deux côtés, session LAN conduite (identité, GUI peuplée sur rapport utilisateur, deux `FOLLOW`), correctif commité en `65cdf6d` puis consigné, non poussé | en attente |
| `INT-20261203-06` | 2026-12-03 | P4a-05 : push, relecture à froid de `NearestCompanion` (aucune régression), protocole de test en jeu ; addendum A1 (commit `dbc19d6`), A2 (protocole corrigé après audit) ; aucun code modifié | en attente |
| `INT-20261203-05` | 2026-12-03 | P4a-05 : plus proche compagnon extrait et testé (8 tests) ; pied de page sans troncature morte ; 274 tests | en attente |
| `INT-20261203-04` | 2026-12-03 | P4a-04 : GUI en liste, keybind, `/miyabi order`, textes ; 266 tests | en attente |
| `INT-20261203-03` | 2026-12-03 | P4a-03 : exécuteur et quatre tâches (suivre, aller à, rester, flâner) ; 253 tests | en attente |
| `INT-20261203-02` | 2026-12-03 | P4a-02 : arbitre d'intentions (utilité, hystérésis, priorités, trace) ; 246 tests | en attente |
| `INT-20261203-01` | 2026-12-03 | P4a-01 : réseau minimal CompanionCommand/Ack, validation serveur, quotas ; purge sélective du limiteur | en attente |
| `INT-20261201-06` | 2026-12-01 | P3-10-07 : flottabilité, annulation de `DamageSource.drown`, outil de debug OP ; addendum A4 : P3-10-06, retrait de `CompanionTrace` ; 171 tests | en attente |
| `INT-20261201-05` | 2026-12-01 | Revue à froid du Lot 3 avant tests en jeu et protocole P3-10 ; 167 tests, 9 constats P1/P2, aucun code modifié | décision utilisateur |
| `INT-20261201-04` | 2026-12-01 | Lot 3 : pilote de simulation 20 ticks, fiche de debug, injection OP et notification chat ; 167 tests, jar bytecode 52 | en attente |
| `INT-20261201-03` | 2026-12-01 | Revue à froid du Lot 2 : 146 tests rejoués, 8 points de vigilance, aucun défaut bloquant ; avis favorable au démarrage du Lot 3 sous conditions | en attente |
| `INT-20261201-02` | 2026-12-01 | Lot 2 : `NeedsSystem`, `CompanionEventBus` et `EmotionSystem` purs, tests d'abord ; 24 nouveaux tests, 146 au total | en attente |
| `INT-20261201-01` | 2026-12-01 | Revue du Lot 1 et migration réelle du `.dat` de `world-t4` ; 11 profils conservés, deux trous de strictness identifiés | en attente |

---

---

---

# INT-20261210-01 — `debug perf` : compteurs pathfinding, social et réseau ; analyse du tick à 10 858 µs

## Périmètre de revue

- **[DÉCISION]** Demande utilisateur du 2026-12-10 : traiter deux points ouverts sans session en jeu, dans cet ordre — instrumenter le pathfinding, le social et le réseau dans `/miyabi debug perf`, avec tests unitaires ; puis chercher la cause du tick à 10 858 µs dans le code et les logs, sans changer le mod sur une hypothèse.
- **[FAIT]** Périmètre livré : deux classes de compteurs, instrumentation des quatre tâches de déplacement et des trois paquets, trois lignes de diagnostic, neuf tests unitaires, analyse du pic.
- **[FAIT]** Hors périmètre : commit, staging, push, fetch ; lancement de serveur, de client ou de monde ; modification des seuils de quarantaine ; `PERFORMANCE.md`.
- **[FAIT]** Questions pour la revue : les compteurs changent-ils un comportement ou un seuil ? La ligne sociale est-elle honnête, sans chiffre inventé ? La conclusion sur le pic reste-t-elle dans les limites de la preuve ?

## A. Informations générales

- **[FAIT]** Date : 2026-12-10. Agent : Freebuff (Buffy). Branche `master`, HEAD `a23e44a`, arbre propre au début de l'intervention.
- **[FAIT]** Autorisation : message utilisateur du 2026-12-10 cité dans le périmètre ; elle exclut le commit et toute session en jeu.
- **[FAIT]** Environnement : Minecraft 1.7.10, Forge 10.13.4.1614, GTNHGradle, Jabel, bytecode 52. Aucune version ni dépendance modifiée.

## B. Résumé des travaux

- **[FAIT] 1. Pathfinding.** `PathfindingStats` compte chaque appel réel à `PathNavigate` (aller à un point, suivre, fuir, flâner) : nombre de calculs, p95, pire calcul. La ligne affiche le quota prévu par `PERFORMANCE.md` §3.4 (150 µs) comme **non appliqué** et « refusés 0 » : le service de pathfinding n'existe pas, donc aucun refus ne peut être compté.
- **[FAIT] 2. Social.** Aucun système social n'est codé : la ligne est `n/d` avec sa raison. Aucun chiffre n'a été inventé.
- **[FAIT] 3. Réseau.** `NetworkStats` compte chaque envoi réel des trois paquets : paquets, octets de charge utile, octets d'encapsulation (15 par paquet, formule de `PERFORMANCE.md` §7.1), débit depuis le reset, charge moyenne, part d'encapsulation.
- **[FAIT] 4. Tick à 10 858 µs.** Analyse des logs de la session 2 et du code ; aucun correctif appliqué.

## C. Modifications du code

- **[FAIT] `entity/ai/PathfindingStats.java`** (nouveau) : compteurs purs, histogramme de 64 µs (0 à 8 192 µs), fenêtre fermée par défaut. `beginNanos()` et `end(long)` ne lisent pas l'horloge et n'allouent rien quand la fenêtre est fermée.
- **[FAIT] Les quatre tâches** (`EntityAIGoToPoint`, `EntityAIFollowGuardian`, `EntityAIFleeDanger`, `EntityAIWanderAroundAnchor`) encadrent leur appel `tryMoveTo…` par `beginNanos()` / `end()`. Aucun autre changement.
- **[FAIT] `network/NetworkStats.java`** (nouveau) : compteurs d'envoi, horloge injectée, fenêtre repartie au reset.
- **[FAIT] Les trois messages** exposent `payloadBytes()` : 18 (Ack), 16 (OwnerIdentity), 18 ou 30 (Commande selon la position).
- **[FAIT] `CompanionNetwork`** enregistre chaque envoi réussi, avec la taille du message réel.
- **[FAIT] `SimulationHandler.resetPerfCounters()`** remet aussi à zéro pathfinding et réseau.
- **[FAIT] `CommandMiyabi.debugPerf`** ajoute les trois lignes, après la ligne de délai de fuite ; le préfixe `[PERF]` est posé par le chemin existant.
- **[FAIT] Tests** : `PathfindingStatsTest` (5) et `NetworkStatsTest` (4).
- **[FAIT] `RAPPORT.md`** : cette entrée ; `INT-20261203-05` archivé vers `reports/INT-20261203-05.md` (69 lignes, contenu inchangé) pour respecter la règle des six entrées.

## D. Architecture et sécurité

- **[FAIT]** Aucune classe cliente chargée côté serveur : les compteurs sont communs et purs.
- **[FAIT]** Aucune décision déplacée : les compteurs n'écrivent que des nombres ; le réseau, l'autorité serveur et les cycles de vie sont inchangés.
- **[FAIT]** Aucun seuil de quarantaine modifié ; les compteurs de pathfinding et de réseau ne participent pas à l'admission.
- **[HYPOTHÈSE]** Le coût ajouté est négligeable : deux tests de booléen par calcul de chemin, quelques incréments par paquet. Il n'a pas été mesuré.

## E. Tests et vérifications

| Commande | Résultat | Prouve | Ne prouve pas |
|---|---|---|---|
| `./gradlew test --rerun-tasks --offline` | `BUILD SUCCESSFUL` (1 min 6 s), exit 0 | compilation et exécution de tous les tests | le rendu en jeu |
| comptage des `build/test-results/test/*.xml` | **374 tests, 0 échec, 0 erreur, 0 ignoré** | 365 tests existants + 9 nouveaux passés | qu'une ligne s'affiche correctement en jeu |

- **[FAIT] `PathfindingStatsTest`** : fenêtre fermée, comptage et pire calcul, p95 au seau supérieur, reset, refus d'une durée négative.
- **[FAIT] `NetworkStatsTest`** : paquets et charge utile, débit sur la fenêtre, reset, refus d'une charge négative.
- **[FAIT] Analyse du pic (session 2, `miyabi-server-session2.log`)** : reset au tick 6731 (01:23:33), lecture au tick 10521 (01:26:43), 190 ticks ordonnancés, 2 141 travaux, moyenne 238 µs/tick.
- **[FAIT] Le pic** : tick max 10 858 µs, travail max 8 339 µs, 4 dépassements sur 190 ticks (max 8 858 µs au-dessus du budget), p95 besoins 64 µs (711 mesures), émotions 48 µs (711), décision 80 µs (710). Scan de danger max 4 019 µs contre 6–7 µs au dernier scan.
- **[FAIT] Le monde n'est pas en cause** : chargement terminé à 01:17:57, soit 5 min 36 s avant le reset ; chargement des chunks, initialisation GeckoLib et profils sont hors de la fenêtre.
- **[FAIT] Le code ne peut pas produire 8 ms** : un travail est une passe O(1) sur les besoins ou les émotions, ou une décision qui lit un snapshot et la liste des joueurs. Aucun scan du monde, aucune I/O, aucune allocation de collection.
- **[FAIT] Les deux maxima sont compatibles avec un premier passage à froid** : à 01:23:29, les 4 profils étaient `DORMANT` et aucun scan n'avait eu lieu ; les entités sont devenues `FULL` après le reset, et le premier scan de danger a coûté 4 019 µs. `CostEstimator` documente déjà ce phénomène (`WARMUP_SAMPLES` : « chargement de classes, interprétation, allocations de démarrage »).
- **[HYPOTHÈSE]** Le pic est une pause JVM unique (JIT, chargement de classes, GC) tombée sur le premier passage complet, pas une boucle du mod.
- **[INCONNU]** Le tick exact du maximum : les compteurs ne conservent que la valeur, pas sa date. Il manque un log de GC, un JFR, ou une ligne par tick au-dessus du budget pour trancher.

## F. Problèmes et limites

- **[FAIT] Classification du pic : « observé une fois à la première passe complète, non reproductible ».** Le libellé « au chargement » serait faux : la fenêtre commence après le chargement du monde.
- **[FAIT]** Aucun correctif appliqué : la cause n'est pas prouvée.
- **[FAIT]** Pathfinding : le quota de 150 µs n'est pas appliqué ; « refusés 0 » est structurel, pas une mesure de charge.
- **[FAIT]** p95 du pathfinding arrondi au seau de 64 µs, saturé à 8 192 µs.
- **[FAIT]** Réseau : l'encapsulation est calculée (15 octets), pas capturée ; compression et TCP/IP exclus. Aucune mesure réelle n'a été faite.
- **[FAIT]** Social : rien n'est mesurable tant qu'aucun système social n'existe.
- **[INCONNU]** La valeur affichée en jeu n'a pas été observée : aucun serveur ni client n'a été lancé.

## G. Git

- **[FAIT]** Branche `master`, HEAD `a23e44a`. Aucun commit, staging, push ni fetch.
- **[FAIT]** Modifiés : `CommandMiyabi.java`, `SimulationHandler.java`, les quatre tâches `EntityAI*`, `CompanionNetwork.java`, `MessageAck.java`, `MessageCompanionCommand.java`, `MessageOwnerIdentity.java`, `RAPPORT.md`.
- **[FAIT]** Nouveaux : `PathfindingStats.java`, `NetworkStats.java`, `PathfindingStatsTest.java`, `NetworkStatsTest.java`, `reports/INT-20261203-05.md`.
- **[INCONNU]** État réel d'`origin/master` : aucun `fetch`.

## H. Revue externe ou décision de l'utilisateur

- **[FAIT]** Aucune revue externe sollicitée ni reçue.
- **[DÉCISION]** L'utilisateur a demandé ces deux traitements et exclu le commit.

# INT-20261207-02 — P4b-04 : la fuite ne se déclenchait pas, `DECISION` était en quarantaine ; correctif et preuve en jeu

## Périmètre de revue

- **[DÉCISION]** Message utilisateur du 2026-12-07 : « Ajoute une trace temporaire et lisible des
  transitions d'intention (FLEE posé, ordre préempté, ordre mémorisé, ordre restauré) pour que je
  puisse jouer le scénario solo et t'envoyer les lignes, sans commit. lance le jeu juste avec le mod ».
- **[DÉCISION]** Après le constat « dommage ca ne marche pas il ne fuis pas », l'utilisateur a
  autorisé le diagnostic et le correctif ; puis, sur question explicite : retirer les traces
  `TRACE-FLEE`/`TRACE-DEC`, rédiger cette entrée, et **mesurer avant de corriger** la quarantaine de
  `NEEDS`/`EMOTIONS`.
- **[FAIT]** Livré : correctif de quarantaine, preuve en jeu de la fuite, traces de fuite retirées,
  cette entrée, archivage de `INT-20261203-04`.
- **[FAIT]** Non livré : mesure des coûts de `NEEDS`/`EMOTIONS` et calibration de leurs bornes. La
  trace `[TRACE-COST]` est en place, aucune session de mesure n'a encore été conduite.
- **[FAIT]** Hors périmètre respecté : aucun `commit`, `push`, `fetch`, `pull`, `merge`, `rebase`,
  `tag` ; aucune dépendance ni version modifiée ; aucun fichier du modpack, de Prism ou du serveur
  touché ; le client de dev a été lancé, pas un serveur.
- **[FAIT]** Revue demandée : la quarantaine sur mesures consécutives distingue-t-elle bien une
  dérive durable d'un pic de démarrage ou de GC, et la preuve en jeu suffit-elle à établir le
  déclenchement de `FLEE` sans établir le retour du `STAY` ?

## A. Informations générales

- **[FAIT]** Date : 2026-12-07, session du soir ; Windows ; Git Bash ; agent Freebuff (Buffy).
- **[FAIT]** Branche `master`, HEAD `b109f09` (« docs: auto-revue de la restauration d'ordre
  (A16) »), arbre modifié avant l'intervention par les traces temporaires et le correctif ; état
  distant **[INCONNU]** sans `fetch`.
- **[FAIT]** Environnement cible inchangé : Minecraft 1.7.10, Forge 10.13.4.1614, GTNH 2.9.2,
  bytecode 52, Java 8 pour le jeu. Client de dev lancé par `./gradlew runClient`, sans pack GTNH.
- **[FAIT]** Aucun serveur lancé, aucun EULA accepté, aucun déploiement.

## B. Résumé des travaux

- **[FAIT] 1 — Traces demandées** : `[TRACE-FLEE]` dans `SimulationHandler.decide` (FLEE posé avec
  ordre préempté, réflexe terminé avec ordre restauré) et dans `CompanionOrderService.installOrder`
  (ordre mémorisé), puis `[TRACE-DEC]` (distance hostile et quarantaine) ajouté pendant le
  diagnostic. Toutes marquées « à retirer avant tout commit ».
- **[FAIT] 2 — Premier test solo** : le client démarre, `stay` est accepté (`[INTENT] ORDER_STAY
  installe a 4319`), un zombie est invoqué, mais **aucune ligne `[TRACE-FLEE]`** n'apparaît. Le
  compagnon ne fuit pas.
- **[FAIT] 3 — Diagnostic** : `CostEstimator.record` mettait un type en quarantaine sur **une seule**
  mesure dépassant 2× son pire cas déclaré. Le premier `DECISION` paie le chargement des classes,
  l'interprétation et le balayage des entités ; il dépassait les 160 µs (2× 80 µs) et condamnait
  `DECISION` pour toute la session. Les besoins et émotions étaient dans le même cas.
- **[FAIT] 4 — Correctif** : quarantaine sur `QUARANTINE_STREAK = 5` mesures **consécutives**
  au-dessus du seuil, après `WARMUP_SAMPLES = 3` mesures ignorées ; `WorkKind.DECISION` passe de 80
  à 200 µs de pire cas déclaré (balayage d'entités). Une mesure isolée de GC ne coupe plus le
  travail ; une dérive durable le coupe toujours.
- **[FAIT] 5 — Preuve en jeu** : après relance, la trace montre `hostile=2`, `FLEE pose`, puis
  `ordre_memorise=ORDER_STAY` pendant le réflexe. La fuite se déclenche donc bien à 2 blocs.
- **[FAIT] 6 — Nettoyage** : `[TRACE-FLEE]` et `[TRACE-DEC]` retirées ; `isDangerNearby` restaurée
  comme méthode de production (rayon unique de `EntityAIFleeDanger`). `[TRACE-COST]` reste
  temporairement dans `CostEstimator` pour la mesure autorisée.
- **[FAIT] 7 — Archivage** : `INT-20261203-04` déplacée vers `reports/INT-20261203-04.md`
  (264 lignes, copie intégrale) ; six entrées restent dans `RAPPORT.md`.

## C. Modifications du code

- **[FAIT]** `SimulationHandler.java` : traces retirées, `nearestHostileDistance` supprimée,
  `isDangerNearby` restaurée ; aucun changement de comportement de la décision.
- **[FAIT]** `CompanionOrderService.java` : trace `[TRACE-FLEE]` retirée ; le commentaire explique
  toujours que l'ordre est mémorisé par l'arbitre pendant un réflexe.
- **[FAIT]** `CostEstimator.java` : champ `overThreshold`, constante `QUARANTINE_STREAK = 5`,
  quarantaine sur mesures brutes consécutives après chauffe, remise à zéro dans
  `clearQuarantine`/`reset` ; `[TRACE-COST]` temporaire (log `MiyabiCost`).
- **[FAIT]** `WorkKind.java` : `DECISION` 80 → 200 µs, avec justification (balayage d'entités).
- **[FAIT]** `CostEstimatorTest.java` : seuil consécutif, test « pic isolé puis coûts normaux »,
  boucles de quarantaine adaptées. `CompanionSchedulerTest.java` : helper de quarantaine adapté.
- **[FAIT]** `RAPPORT.md` : cette entrée, ligne d'index, archivage de `INT-20261203-04`.

## D. Architecture et sécurité

- **[FAIT]** Aucun changement de décision serveur : le correctif ne touche qu'un garde-fou de
  performance ; la décision `FLEE` reste prise par `SimulationHandler` côté serveur.
- **[FAIT]** Aucune classe cliente introduite, aucun paquet réseau modifié, aucune donnée client
  utilisée comme autorité.
- **[FAIT]** La quarantaine protège toujours le tick : une dérive réelle coupe le travail après cinq
  mesures au lieu d'une, soit au plus cinq exécutions pathologiques.
- **[HYPOTHÈSE]** Ce délai supplémentaire est acceptable pour `NEEDS`/`EMOTIONS` ; il reste à
  mesurer avant de fixer les bornes définitives.

## E. Tests et vérifications

| Commande | Résultat | Prouve | Ne prouve pas |
|---|---|---|---|
| `./gradlew spotlessApply test --offline` | `BUILD SUCCESSFUL` ; **326 tests** | compilation, formatage et suite unitaire verte | le comportement en jeu |
| `grep -rn "TRACE-FLEE\|TRACE-DEC" src/` | aucune sortie | traces de fuite retirées du source | qu'aucun jar ancien n'en contient |
| Lecture de `run/client/logs/fml-client-latest.log` | `hostile=2`, `FLEE pose`, `ordre_memorise=ORDER_STAY` | la décision s'exécute, voit la menace et installe le réflexe ; l'ordre est mémorisé | que le `STAY` est restauré après la fuite |
| `grep` des lignes `reflexe_termine`/`ordre_restaure` | aucune occurrence | la session observée n'a pas montré la fin du réflexe | que la restauration est cassée |

- **[FAIT]** Un premier passage de `test` a échoué sur
  `aSustainedCostBeyondTwiceTheWorstCaseQuarantinesTheKind` (décalage d'une mesure dans la fenêtre
  de chauffe) ; la condition a été corrigée (`samples > WARMUP_SAMPLES`) puis la suite est passée.
- **[FAIT]** Le jar n'a pas été reconstruit : `runClient` utilise les classes compilées.

## F. Problèmes et limites

- **[FAIT]** La preuve en jeu est une session solo, client de dev, un seul compagnon et un zombie ;
  elle ne prouve ni le serveur dédié, ni plusieurs compagnons, ni la restauration d'ordre.
- **[FAIT]** Aucune ligne `reflexe_termine`/`ordre_restaure` n'a été observée : le retour du `STAY`
  après la fuite reste **non vérifié**.
- **[FAIT]** `[TRACE-COST]` est encore présente et doit être retirée après la mesure ; elle écrit
  une ligne par mesure et par type.
- **[FAIT]** La trace du premier test montrait `quarantaine="besoins, émotions"` : les deux travaux
  étaient déjà coupés. La politique consécutive devrait l'éviter si le coût est un pic, pas si le
  coût de régime dépasse réellement les seuils.
- **[INCONNU]** Coûts réels de `NEEDS`/`EMOTIONS` : la mesure autorisée n'a pas encore été faite.

## G. Git

- **[FAIT]** Branche `master`, HEAD `b109f09`, aucun commit ni opération Git pendant cette
  intervention. État distant **[INCONNU]**.
- **[FAIT]** Fichiers modifiés (non commités) : `SimulationHandler.java`, `CompanionOrderService.java`,
  `CostEstimator.java`, `WorkKind.java`, `CostEstimatorTest.java`, `CompanionSchedulerTest.java`,
  `RAPPORT.md` ; `reports/INT-20261203-04.md` est un nouveau fichier non suivi.
- **[FAIT]** Aucun staging effectué.

## H. Revue externe ou décision de l'utilisateur

- **[DÉCISION]** L'utilisateur a demandé les traces, constaté l'absence de fuite, puis autorisé le
  diagnostic et le correctif.
- **[DÉCISION]** Sur question explicite du 2026-12-07 : retirer `TRACE-FLEE`/`TRACE-DEC` et rédiger
  cette entrée ; mesurer les coûts de `NEEDS`/`EMOTIONS` avant de corriger leurs bornes.
- **[FAIT]** Aucune revue externe sollicitée ni reçue ; CodeRabbit reste limite aux Pull Requests.
- **[PROPOSITION]** Après la mesure, fixer les bornes avec les valeurs observées, retirer
  `[TRACE-COST]`, puis committer sur ordre explicite seulement.

### Addendum A1 — 2026-12-07, après rédaction

- **[FAIT]** `CompanionOrderService.java` a été remis exactement à HEAD après le retrait de la trace :
  la ligne de debug préexistante (`[INTENT] … memorise pendant un reflexe`) est restaurée, elle
  n'était pas une trace temporaire. `SimulationHandler.java` est également identique à HEAD, les
  traces étant les seules différences qu'il portait. La liste exacte des fichiers modifiés devient :
  `CostEstimator.java`, `WorkKind.java`, `CostEstimatorTest.java`, `CompanionSchedulerTest.java`,
  `RAPPORT.md` ; `reports/INT-20261203-04.md` est non suivi. La section G ci-dessus est corrigée par
  cet addendum, sans réécriture de l'entrée.
- **[FAIT]** `git status --short` après restauration : `RAPPORT.md`, `CostEstimator.java`,
  `WorkKind.java`, `CostEstimatorTest.java`, `CompanionSchedulerTest.java` modifiés ;
  `reports/INT-20261203-04.md` non suivi.

### Addendum A2 — 2026-12-07, mesure des coûts et clôture

- **[FAIT]** Session solo de mesure, client de dev, du 23:39:04 au 23:44:00 environ, avec
  `[TRACE-COST]` actif. Échantillons analysés : **306** `NEEDS`, **206** `EMOTIONS`, **105**
  `DECISION` (les compteurs ont continué de croître après l'arrêt de la lecture).
- **[FAIT]** Coûts mesurés (µs), du 50e au 95e percentile puis maximum :

  | Type | p50 | p95 | max | Seuil de quarantaine |
  |---|---|---|---|---|
  | `NEEDS` | 26 | 85 | 1 441 | 120 |
  | `EMOTIONS` | 24 | 171 | 15 011 | 80 |
  | `DECISION` | 63 | 361 | 14 842 | 400 |

- **[FAIT]** **Aucune quarantaine pendant la mesure** : les trois types produisent encore une ligne
  à 23:44:00, après les pics de 23:39:04 et 23:39:59. Les dépassements relevés ne forment jamais
  cinq mesures consécutives ; la politique de série consécutive a donc tenu.
- **[HYPOTHÈSE]** Les pics de 1,4 ms à 15 ms sont des pauses de GC ou de sauvegarde, pas le coût
  algorithmique des travaux : les médianes (26/24/63 µs) restent sous les pires cas déclarés
  (60/40/200 µs), et les pics sont isolés.
- **[PROPOSITION]** Conserver les bornes `NEEDS` 60, `EMOTIONS` 40 et `DECISION` 200 µs : la
  mesure ne justifie pas de les relever, et la série consécutive suffit à absorber les pics. Cette
  proposition n'a pas été validée par l'utilisateur.
- **[FAIT]** La trace `[TRACE-COST]` est retirée ; plus aucune occurrence de `TRACE` dans `src/`.
- **[FAIT]** Après retrait : `./gradlew spotlessApply test --offline` → `BUILD SUCCESSFUL`.
- **[FAIT]** Limites : une seule session solo, un compagnon, client de dev ; aucun serveur dédié ni
  mesure multi-compagnons. Les percentiles incluent les pics de GC et ne représentent pas le coût
  algorithmique pur.

### Addendum A3 — 2026-12-07, auto-revue à froid (non indépendante)

> Auto-revue demandée par l'utilisateur (« relis à froid le correctif de quarantaine et ses tests,
> sans commit »). Elle ne remplace ni une revue indépendante ni une validation, et n'autorise aucune
> modification. Aucun code n'a été changé pendant cette relecture.

**Méthode** : lecture de `CostEstimator`, `WorkKind`, `CostEstimatorTest`, du helper de quarantaine de
`CompanionSchedulerTest`, du chemin d'admission de `CompanionScheduler` et des documents
`PERFORMANCE.md` / `PHASE4_PREPARATION.md`. Aucun test relancé pendant la relecture : le dernier
`spotlessApply test` était vert (326 tests).

**Constats**

- **[P2] C1 — Javadoc de `CostEstimator` contradictoire.** Le deuxième paragraphe dit encore qu'un
  type dont la **moyenne mobile** dépasse 2× son pire cas est mis en quarantaine ; l'implémentation
  juge les **mesures brutes consécutives**. Le troisième paragraphe décrit le bon comportement, mais
  le deuxième induit en erreur. Proposition : réécrire ce paragraphe, pas le code.
- **[P2] C2 — `PERFORMANCE.md` §3.2 point 3 contredit le code.** Le document promet une quarantaine
  sur **un** dépassement de `2 × pireCas`, avec « `WARN` unique ». Le code exige cinq mesures
  consécutives après trois mesures de chauffe, et n'émet aucun WARN. Il faut soit mettre le document
  à jour, soit justifier l'écart ; décision utilisateur requise.
- **[P2] C3 — Recherche d'entité dans un item budgété.** `PERFORMANCE.md` §3.2 interdit
  explicitement « recherche d'entité dans le monde » dans un item budgété ; `DECISION` appelle
  désormais `getEntitiesWithinAABB` sur 12 blocs via `isDangerNearby`. C'est une contradiction
  d'architecture, antérieure à la politique de quarantaine mais révélée par la mesure (p50 63 µs
  contre 26 µs pour `NEEDS`). Proposition : déplacer la détection de danger dans une file dédiée,
  ou documenter une exception bornée ; ne pas trancher seul.
- **[P2] C4 — Aucun avertissement de quarantaine.** `CompanionScheduler` ignore la valeur retournée
  par `CostEstimator.record` ; une quarantaine n'est visible que par `/miyabi debug perf`
  (`quarantinedSkips`, liste des types). Le « WARN unique » documenté n'existe pas. Proposition :
  journaliser une fois au premier passage à l'état quarantiné, ou corriger la documentation.
- **[P2] C5 — Le test de pic ne couvre pas le vrai scénario.** `aSingleSpikeFollowedByNormalCosts...`
  place le pic sur la **première** mesure, donc dans la fenêtre de chauffe : il prouve qu'un pic de
  démarrage ne coupe pas, pas qu'un pic de GC en régime stable ne coupe pas. Proposition : ajouter un
  test avec trois mesures normales, un pic, puis des mesures normales.
- **[P3] C6 — Remise à zéro de la série non testée.** Aucun test ne vérifie qu'une mesure normale
  remet `overThreshold` à zéro au milieu d'une série (par exemple 4 lourdes, 1 normale, 4 lourdes :
  pas de quarantaine). La logique est correcte à la lecture, la couverture manque.
- **[P3] C7 — Effet de `clearQuarantine` non testé.** `explicitClearRestoresThePrudentDefault`
  vérifie la moyenne et l'état, pas le compteur `overThreshold`. Un test comportemental
  (quarantaine, clear, 4 mesures lourdes sans quarantaine, 5e avec) prouverait la remise à zéro.
- **[P3] C8 — Risque de faux positif sur `EMOTIONS`.** Le seuil est 80 µs (2 × 40), alors que le p95
  mesuré est 171 µs et le p50 24 µs. Cinq mesures consécutives au-dessus de 80 µs peuvent survenir
  sous charge sans régression réelle. La mesure d'une minute n'a pas déclenché de quarantaine, mais
  elle ne suffit pas à garantir ce cas. Proposition : découpler la borne d'admission du seuil de
  quarantaine, ou relever prudemment ce dernier ; décision utilisateur.
- **[P4] C9 — Nommage.** `overThreshold` gagnerait à s'appeler `consecutiveOverThreshold` ; purement
  cosmétique.
- **[P4] C10 — Exposition accrue.** Un travail réellement pathologique s'exécute jusqu'à huit fois
  avant d'être coupé (3 mesures de chauffe + 5), contre une seule auparavant. C'est le prix du faux
  positif évité ; à documenter dans `PERFORMANCE.md` avec la décision.

**Points vérifiés sans anomalie**

- **[FAIT]** Décalage de la fenêtre : la première quarantaine tombe bien à la 8e mesure
  (`WARMUP_SAMPLES + QUARANTINE_STREAK`), et non à la 7e ; le test `aSustained...` l'encode.
- **[FAIT]** Une mesure normale remet le compteur à zéro ; une quarantaine acquise n'est pas levée par
  une mesure normale ; `clearQuarantine` et `reset` remettent compteur, échantillons et estimation.
- **[FAIT]** Les mesures négatives et les types nuls restent rejetés ; la classe reste pure, sans
  horloge ni appel système.
- **[FAIT]** Les helpers `quarantine(...)` échouent si la quarantaine attendue ne survient pas, ce qui
  évite un test silencieusement vide.

**Verdict d'auto-revue** : pas de défaut bloquant pour le scénario solo observé ; deux contradictions
documentaires (C1, C2), une contradiction d'architecture à arbitrer (C3), un avertissement absent
(C4) et trois trous de couverture (C5–C7) à traiter avant de considérer la quarantaine stabilisée.
Aucune de ces propositions n'est appliquée ; aucune n'autorise un commit.

### Addendum A4 — 2026-12-07, correctifs C1, C2 et C5–C7

- **[DÉCISION]** Demande utilisateur du 2026-12-07 : « Corrige les constats C1, C2 et C5–C7 de
  l'auto-revue A3 : aligne la Javadoc de CostEstimator et PERFORMANCE.md sur la quarantaine à cinq
  mesures consécutives, puis ajoute les tests manquants (pic après la chauffe, remise à zéro de la
  série, remise à zéro par clearQuarantine), sans commit. »
- **[FAIT] C1 — Javadoc de `CostEstimator`** : le deuxième paragraphe ne dit plus que la moyenne
  mobile déclenche la quarantaine. Il décrit cinq mesures **consécutives** au-dessus de 2× le pire cas
  déclaré, et précise que la moyenne mobile ne sert qu'à l'admission. Le troisième paragraphe, qui
  décrivait déjà la chauffe et les pics, est conservé.
- **[FAIT] C2 — `PERFORMANCE.md` §3.2 point 3** : la promesse d'une quarantaine sur un seul
  dépassement avec `WARN` unique est remplacée par cinq mesures consécutives après trois mesures de
  chauffe, et par l'observabilité réelle dans `/miyabi debug perf` (`quarantinedSkips` et liste des
  types). Aucun `WARN` n'existe dans le code ; le document ne le promet plus.
- **[FAIT] C5 — pic après la chauffe** : test `aSpikeAfterWarmupFollowedByNormalCostsDoesNotQuarantine`
  — trois mesures normales, un pic à 10× le seuil, cinq mesures normales ; aucune quarantaine.
- **[FAIT] C6 — série interrompue** : test `anInterruptedStreakDoesNotQuarantine` — quatre mesures
  lourdes, une normale, quatre lourdes ; aucune quarantaine.
- **[FAIT] C7 — remise à zéro par `clearQuarantine`** : test
  `clearQuarantineResetsTheConsecutiveCounter` — quarantaine acquise, levée explicite, sept mesures
  lourdes sans quarantaine, huitième avec. Si l'ancien compteur survivait, la première mesure lourde
  redéclencherait la quarantaine et le test échouerait.
- **[FAIT] Vérifications** : `./gradlew spotlessApply test --offline` → `BUILD SUCCESSFUL` ; **329
  tests, 0 échec** (326 avant les trois ajouts). Aucun test en jeu relancé : les changements sont
  documentaires ou test-only, plus l'ajout de tests ; le comportement en jeu est inchangé.
- **[FAIT] Constats A3 encore ouverts** : C3 (recherche d'entité dans un item budgété, contradiction
  avec `PERFORMANCE.md`), C4 (aucun avertissement runtime — le document ne le promet plus, mais le
  code reste muet), C8 (risque de faux positif `EMOTIONS` sous charge), C9–C10 (nommage, exposition à
  huit exécutions). Aucun n'est corrigé ici ; ils restent à arbitrer.
- **[FAIT] Git** : aucun commit ni staging. Modifiés par cet addendum : `CostEstimator.java`
  (Javadoc), `PERFORMANCE.md`, `CostEstimatorTest.java`, `RAPPORT.md` ; les modifications antérieures
  de `WorkKind.java` et `CompanionSchedulerTest.java` restent non commitées. État distant
  **[INCONNU]**.

### Addendum A5 — 2026-12-07, constat C3 : options et recommandation

- **[DÉCISION]** Demande utilisateur du 2026-12-07 : « Traite le constat C3 de l'auto-revue A3 :
  `DECISION` fait une recherche d'entité dans un item budgété alors que `PERFORMANCE.md` l'interdit.
  Présente les options avec une recommandation, sans commit. »
- **[FAIT] Le conflit** : `SimulationHandler.decide` appelle `isDangerNearby`, qui exécute
  `worldObj.getEntitiesWithinAABB(IMob.class, box 12×4×12)`. `decide` est un item de
  `WorkKind.DECISION`, donc budgété et admis par `CompanionScheduler`. `PERFORMANCE.md` §3.2
  interdit explicitement « recherche d'entité dans le monde » dans un item budgété et renvoie les
  opérations coûteuses vers des files dédiées (§3.4).
- **[FAIT] Écarts annexes** : `PERFORMANCE.md` annonce une décision « danger / combat » à **5 ticks** ;
  `LodTier` applique **20 ticks** en `FULL` et **100** en `NEAR`. `PHASE4_PREPARATION.md` item 42
  prévoit une « évaluation réflexe bon marché à chaque passe » : un balayage d'entités n'est pas bon
  marché. `EntityAIFleeDanger` refait par ailleurs un balayage à chaque tick où la tâche s'exécute.
- **[FAIT] Coût mesuré** : `DECISION` p50 63 µs, p95 361 µs, max 14 842 µs (A2) ; la part exacte du
  balayage dans ces valeurs est **[INCONNU]**. `NEEDS`, sans balayage, est à p50 26 µs.

**Options**

| # | Option | Coût de mise en œuvre | Avantages | Inconvénients |
|---|---|---|---|---|
| O1 | **Statu quo + exception documentée** : garder le balayage dans `DECISION`, modifier `PERFORMANCE.md` pour autoriser une recherche bornée 12 blocs | Nul (documentation) | Aucun code, comportement inchangé, preuve en jeu déjà faite | Contredit la séparation décision/opérations coûteuses ; coût proportionnel au nombre d'entités chargées et au nombre de compagnons ; ne règle pas l'écart des 5 ticks ; crée un précédent |
| O2 | **Senseur de danger dédié, hors budget** : file/service séquentiel à la §3.4, scan étalé par `hash(uuid) % N`, plafond par tick et quota temps, snapshot lu par `DECISION` | Moyen (nouvelle classe, cycle de vie, tests, doc) | Respecte `PERFORMANCE.md` ; coût borné et mesurable ; latence de fuite améliorable (5–10 ticks au lieu de 20/100) ; peut aussi alimenter `EntityAIFleeDanger` et supprimer son scan par tick | Nouvel état (snapshot, péremption, invalidation dimension/unload) ; politique de repli à définir quand le snapshot est absent/périmé ; tests supplémentaires |
| O3 | **Détection événementielle** : installer `FLEE` sur `LivingHurtEvent` ou `EntityJoinWorldEvent` | Moyen à élevé | Aucun scan périodique en théorie | Les mobs se déplacent sans événement ; un zombie qui approche après son apparition ne déclenche rien ; couverture incomplète et fragile |
| O4 | **Réduire la fréquence ou le rayon** : `DECISION` moins souvent, boîte plus petite | Faible | Moins de scans | Ne supprime pas la catégorie « recherche d'entité dans un item budgété » ; augmente la latence de fuite |
| O5 | **Scan uniquement dans la tâche de fuite** | Faible | Le scan quitte la décision | Impossible d'installer `FLEE` sans détection préalable ; inverserait la causalité |

- **[PROPOSITION] Recommandation : O2**, pour trois raisons. (1) Elle rétablit la règle
  d'architecture au lieu de la négocier. (2) Elle borne le pire tick par construction (plafond de
  scans et quota), ce que le balayage dans `DECISION` ne fait pas : le coût dépend du nombre d'entités
  chargées, non du budget. (3) Elle permet d'aligner la latence de danger sur les 5 ticks annoncés,
  sans mettre 64 scans dans un tick.
- **[PROPOSITION] Esquisse O2** : classe `DangerSensor` (file bornée + service) tickée sur
  `ServerTickEvent.END`, hors `CompanionScheduler` ; une demande par compagnon chargé toutes les
  `N` ticks (`N = 10` en `FULL`, `40` en `NEAR`, phase `hash(uuid) % N`) ; au plus `4` scans par tick
  et un quota indicatif de `100 µs/tick` ; résultat `ThreatSnapshot {present, distanceSq, tick,
  dimension}` conservé par UUID et invalidé au déchargement, au changement de dimension et à la mort
  du compagnon ; `DECISION` lit le snapshot et n'appelle plus le monde ; `EntityAIFleeDanger` peut
  consommer le même snapshot dans un second temps. Les valeurs `N`, `4` et `100 µs` sont des
  **[HYPOTHÈSE]** à valider par mesure, pas des décisions.
- **[PROPOSITION] Critères d'acceptation** : `grep` ne trouve plus `getEntitiesWithinAABB` dans le
  chemin budgété ; `DECISION` p95 revient sous son pire cas déclaré (200 µs) ou celui-ci est
  re-mesuré ; la latence d'installation de `FLEE` est inférieure ou égale à l'actuelle ; tests de
  file pleine, quota atteint, snapshot périmé, déchargement et changement de dimension ; compteurs
  dédiés dans `/miyabi debug perf`.
- **[PROPOSITION] Si O2 est différée** : adopter O1 **temporairement**, avec une exception écrite et
  datée dans `PERFORMANCE.md` (rayon 12 blocs, filtre `IMob`, mesure p50/p95 citée), et une échéance
  de migration vers O2. Ne pas laisser le conflit implicite.
- **[FAIT] Rectification A4** : le troisième paragraphe de la Javadoc de `CostEstimator` a été
  reformulé après A4 pour éviter la répétition avec le deuxième ; A4 le disait « conservé », la
  version finale ne l'est plus mot pour mot.
- **[FAIT] Aucune option n'est appliquée** ; aucun code, test ou document de conception modifié par
  cet addendum. Aucun commit.

### Addendum A6 — 2026-12-07, option O2 implémentée : senseur de danger et snapshot

- **[DÉCISION]** Demande utilisateur du 2026-12-07 : « Implémente l'option O2 de l'addendum A5 :
  sors la détection de danger du chemin budgété avec un senseur dédié et un snapshot lu par
  DECISION, puis mets à jour les tests et PERFORMANCE.md, sans commit. »
- **[FAIT] `DangerSensor`** (`sim/danger`) : service pur, sans Minecraft ; intervalles 5 ticks
  `FULL` / 20 `NEAR`, au plus 4 scans par tick, quota 100 µs, snapshot valide intervalle + 5 ticks,
  curseur pour l'équité, purge `retain`/`forget`/`clear`. État `UNKNOWN` si le snapshot manque ou est
  périmé. Écarts à l'esquisse A5 : 5/20 ticks au lieu de 10/40 pour respecter le tableau danger de
  `PERFORMANCE.md` ; étalement par curseur plutôt que par `hash(uuid) % N`, pour éviter une phase
  calculée et garder l'ordre des profils.
- **[FAIT] `SimulationHandler`** : champ `activeProfiles` alimenté à chaque passe ; `dangerSensor.tick`
  appelé à chaque tick hors passe et avant l'ordonnanceur pendant la passe ; `scanDanger` est le
  seul chemin de `getEntitiesWithinAABB` appelé par le senseur ; `decide` lit `DangerSensor.status`
  et ne fait plus aucun balayage. `EntityAIFleeDanger` conserve le sien à l'exécution (limite
  ci-dessous). `DANGER` installe `FLEE`, `SAFE` le libère, `UNKNOWN` conserve l'état courant
  (un réflexe actif n'est pas libéré sur une information périmée).
- **[FAIT] Tests** : `DangerSensorTest` (8 tests) — plafond de 4, fin des profils restants au tick
  suivant, expiration, distance, quota, intervalle `NEAR`, `DORMANT`/résultat absent, purge. Suite
  complète : **337 tests, 0 échec** ; `./gradlew build --offline` → `BUILD SUCCESSFUL`, checkstyle
  vert.
- **[FAIT] Documentation** : `PERFORMANCE.md` §3.2 renvoie la recherche d'entité au senseur ; nouvelle
  §3.5 décrivant plafond, quota, péremption, politique `UNKNOWN` et limites. Javadoc de
  `WorkKind.DECISION` corrigée : elle ne balaie plus les entités, la borne 200 µs reste provisoire.
- **[FAIT] Git** : aucun commit ni staging. Modifiés : `SimulationHandler.java`, `WorkKind.java`,
  `PERFORMANCE.md`, `RAPPORT.md` ; nouveaux non suivis : `sim/danger/DangerSensor.java`,
  `sim/danger/DangerSensorTest.java`, `reports/INT-20261203-04.md` ; les modifications antérieures de
  `CostEstimator.java` et des tests d'ordonnanceur restent non commitées. État distant **[INCONNU]**.
- **[INCONNU] Non vérifié en jeu** : aucun client ni serveur lancé ; la latence réelle d'installation
  de `FLEE`, le coût du scan et le comportement sous quota ne sont pas mesurés. Les valeurs 5/20, 4 et
  100 µs sont des **[HYPOTHÈSE]** à valider.
- **[FAIT] Limites** : `EntityAIFleeDanger` garde son scan à chaque tick d'exécution ; il n'est pas
  dans le chemin budgété mais n'utilise pas encore le snapshot. Les compteurs du senseur ne sont pas
  exposés dans `/miyabi debug perf`. Les constats C4, C8, C9 et C10 restent ouverts.
- **[PROPOSITION] Vérification en jeu à prévoir** : un zombie à 3 blocs, mesure du délai entre son
  apparition et `FLEE`, puis retrait du zombie et retour de l'ordre ; vérifier qu'aucune décision ne
  bloque le tick et que le snapshot passe bien à `SAFE`. Aucun lancement sans autorisation.

### Addendum A7 — 2026-12-07, péremption des snapshots : un danger périmé reste conservateur

- **[DÉCISION]** Message utilisateur du 2026-12-07 : « Corrige la péremption des snapshots du senseur :
  un DANGER périmé doit rester conservateur et un test à 64 profils doit prouver que DECISION voit
  encore la menace malgré le plafond de 4 scans/tick. Ensuite, relis l'ensemble à froid, sans commit. »
- **[FAIT] Défaut corrigé** : `DangerSensor.status` renvoyait `UNKNOWN` pour tout snapshot périmé,
  y compris un `DANGER`. Avec 64 profils et 4 scans par tick, le curseur met 16 ticks à revenir sur
  un profil dont la validité s'arrête au tick 11 : une passe de `DECISION` pouvait donc ne jamais voir
  la menace et ne pas installer `FLEE`. Le `DANGER` n'était conservé que si `FLEE` était déjà actif.
- **[FAIT] Nouvelle règle** : un `SAFE` périmé devient `UNKNOWN` ; un `DANGER` périmé reste
  `DANGER` jusqu'à un scan frais qui le démente. La décision installe ou conserve ainsi `FLEE` sur un
  danger non confirmé comme terminé, et ne le libère que sur un `SAFE` frais.
- **[FAIT] Politique extraite** : `DangerDecision` traduit l'état et la présence de `FLEE` en
  `INSTALL_FLEE`, `KEEP_FLEE`, `RELEASE_FLEE` ou `NONE` ; `SimulationHandler.decide` l'applique.
  Cette extraction rend la règle testable sans Minecraft et évite de dupliquer la table dans les tests.
- **[FAIT] Test à 64 profils** : `sixtyFourProfilesKeepTheThreatVisibleDespiteTheScanCap` scanne une
  cible dangereuse au tick 1, laisse le curseur tourner jusqu'au tick 16 (une seule visite de la
  cible, plafond de 4 scans/tick), vérifie que sa validité s'arrête au tick 11, qu'il est donc
  périmé au tick 16 mais que `status` reste `DANGER`, puis que `DangerDecision.choose(..., false)`
  renvoie `INSTALL_FLEE`. `aStaleDangerStaysConservative` couvre le cas à un profil ;
  `DangerDecisionTest` couvre toutes les branches de la politique.
- **[FAIT] Documentation** : Javadoc de `DangerSensor` et de `Status.DANGER`, `PERFORMANCE.md` §3.5
  corrigés (péremption asymétrique `SAFE`/`DANGER`, politique de libération).
- **[FAIT] Vérification** : `./gradlew build --offline` → `BUILD SUCCESSFUL`, checkstyle `Main` et
  `Test` verts, **344 tests, 0 échec**.
- **[INCONNU] Jeu** : aucune vérification en jeu de la latence réelle, du coût du scan ni du
  comportement sous quota ; aucun client ni serveur lancé.
- **[FAIT] Git** : aucun commit ni staging. Nouveaux fichiers non suivis : `sim/danger/DangerSensor.java`,
  `sim/danger/DangerDecision.java`, `sim/danger/DangerSensorTest.java`,
  `sim/danger/DangerDecisionTest.java`, `reports/INT-20261203-04.md`. État distant **[INCONNU]**.

### Addendum A8 — 2026-12-07, relecture à froid de l'ensemble O2

- **[DÉCISION]** Relecture demandée par l'utilisateur après le correctif A7, sans commit. La
  relecture n'a modifié aucun fichier ; le correctif est celui d'A7.
- **[FAIT] Périmètre relu** : `DangerSensor`, `DangerDecision`, l'intégration dans
  `SimulationHandler` (cycle de vie, tick de passe et hors passe, `scanDanger`, `decide`), les tests
  du senseur et de la politique, `PERFORMANCE.md` §3.5, `WorkKind.DECISION` et les addenda A6–A7.
- **[FAIT] Points solides** : le chemin budgété `DECISION` ne contient plus
  `getEntitiesWithinAABB` ; le plafond de 4 scans et le quota de 100 µs sont testés ; la péremption
  est asymétrique et conservatrice ; le test à 64 profils prouve la visibilité de la menace et
  l'installation de `FLEE` par la politique de production ; `UNKNOWN` ne libère jamais un réflexe.
- **[PROPOSITION] C11 — danger conservé sans limite de durée (P2)** : si un profil reste `DORMANT`
  ou n'est plus jamais scanné, un snapshot `DANGER` peut rester indéfiniment ; `FLEE` est alors
  conservé sans timeout. C'est cohérent avec la règle « ne pas libérer sur une information
  manquante », mais il faut décider si un déchargement ou une mort doit appeler `forget()` plus tôt.
- **[PROPOSITION] C12 — double scan à l'exécution (P2)** : `EntityAIFleeDanger` balaie encore les
  entités à chaque tick d'exécution. Il est hors budget de décision, mais le coût total du danger
  n'est pas encore celui du seul senseur ; le faire lire le snapshot reste l'étape suivante.
- **[PROPOSITION] C13 — cache d'entités au chargement (P3)** : `onWorldLoad` vide `activeProfiles` et
  le senseur, mais pas `entityCache`. Un chargement sans déchargement préalable pourrait laisser une
  référence d'entité d'un monde précédent ; le déchargement normal vide déjà ce cache.
- **[PROPOSITION] C14 — parcours de rétention (P3)** : `DangerSensor.retain` fait un `contains` par
  profil et par passe, soit O(n²) sur 64 profils ; négligeable à cette taille, à remplacer par un
  `Set` si la population augmente.
- **[PROPOSITION] C15 — observabilité et borne (P3)** : les compteurs du senseur ne sont toujours pas
  exposés dans `/miyabi debug perf`, et la borne `DECISION = 200 µs` reste provisoire depuis A2 ;
  aucune mesure post-O2 ne permet de la resserrer.
- **[PROPOSITION] C16 — premier tour incomplet (P3)** : avec 64 profils, le premier balayage complet
  demande 16 ticks ; un danger présent avant le premier scan peut donc installer `FLEE` avec ce
  retard, avant même la période de `DECISION`. À mesurer en jeu plutôt qu'à corriger à l'aveugle.
- **[FAIT] Verdict** : aucun défaut bloquant pour le correctif demandé ; les constats C11–C16 sont des
  décisions de conception ou des mesures, pas des régressions du test à 64 profils. Les constats C4,
  C8, C9 et C10 restent ouverts.
- **[INCONNU]** Toujours aucune vérification en jeu ; le comportement visuel de `FLEE` sous 64
  profils, le coût réel du scan et le retour à l'ordre après un `SAFE` frais ne sont pas observés.

---

# INT-20261207-01 — D3–D5 exécutés : sonde archivée et retirée, jar J1 installé, configuration restaurée ; `NOT_FOUND` toujours non observé

## Périmètre de revue

- **[DÉCISION]** Messages utilisateur du 2026-12-07 : « Lance D3–D5 : archive et retire la sonde,
  installe le jar 65cdf6d, restaure world-p3-10 et GO_HOME, et observe NOT_FOUND avant de remplacer
  le jar. Ensuite committe les documents de clôture de la 4a, sans push. » puis « Consigne dans
  RAPPORT.md l'exécution de D3–D5 avec les hashes et le fait que NOT_FOUND reste non observé.
  Prépare ensuite la campagne NOT_FOUND : procédure manuelle minimale et, si c'est réaliste, un
  harnais scriptable, sans lancer le serveur. »
- **[FAIT]** Livré : archivage §5.2 (patch, source, jar de sonde), retrait des sept insertions et du
  hook, suppression de `ChunkLoadProbe.java`, installation du jar J1 des deux côtés, restauration
  `world-p3-10` / `GO_HOME`, commit `3961e94`, cette entrée, `TICKET_P4A_NOTFOUND_01.md`.
- **[FAIT]** Non livré : **aucune observation de `NOT_FOUND`**. Aucun serveur, monde, client ni
  build lancé. La campagne est **préparée**, pas exécutée.
- **[FAIT]** Hors périmètre respecté : aucun `push`, `fetch`, `pull`, `merge`, `rebase` ; aucune
  dépendance ; aucune version ; aucun fichier du modpack hors `mods/miyabi*`, `server.properties`,
  `config/miyabicompanions.cfg`.
- **[FAIT]** Revue demandée : les hashes archivés correspondent-ils aux fichiers réellement retirés
  et installés, la configuration est-elle exactement celle d'avant la campagne, et la procédure
  `NOT_FOUND` distingue-t-elle une preuve d'une course perdue ?

## A. Informations générales

- **[FAIT]** Date : 2026-12-07 ; Windows ; Git Bash ; agent Freebuff (Buffy).
- **[FAIT]** Branche `master`, HEAD avant intervention `3961e94` (« dossier de clôture de la 4a
  versionné »), arbre **propre**, `master...origin/master [ahead 3]`.
- **[FAIT]** Environnement cible inchangé : Minecraft 1.7.10, Forge 10.13.4.1614, GTNH 2.9.2,
  bytecode 52. Aucune version ni dépendance modifiée.
- **[FAIT]** Serveur arrêté avant et après : `tasklist /FI "IMAGENAME eq java.exe"` → aucune tâche,
  aucune écoute sur 25565.

## B. Résumé des travaux

- **[FAIT] 1 — Archivage (§5.2)** dans `server-t4-t6/backups/p4a-lan-01/` (dossier non versionné) :
  - `sonde-p4a-lan-01.patch` — 5 360 o, SHA-256
    `05f3d64c78733cf49d40ff6cd2f1a36e7ce090a98f9b468a2a61e7450b086a69` (`git diff` restreint aux
    deux fichiers de la sonde) ;
  - `ChunkLoadProbe.java.txt` — 2 429 o, SHA-256
    `0e83a64f0173d5a5992c98511302dffa1960e173a966c215a47e6b810f42ad10` ;
  - `server-probe-d80ddc43.jar` — 200 041 o, SHA-256
    `d80ddc4368e32ed329ca513d113fb7ff277864e09447e40513f47572010172f9`, identique au jar de sonde
    installé pendant la campagne.
- **[FAIT] 2 — Retrait du code** : les sept insertions de `CommandMiyabi.java` (import, constante
  `SUB_CHUNKS`, usage, branche `debug`, méthode `debugChunks`, liste et branche de complétion) et le
  hook `ChunkLoadProbe.record(event.world, event.getChunk())` de `CompanionLifecycleHandler.java`
  sont retirés ; `ChunkLoadProbe.java` est supprimé.
- **[FAIT] 3 — Vérification du retrait** : `grep -rn "ChunkLoadProbe\|SUB_CHUNKS\|debug chunks"
  src/` → aucune sortie. `git diff --stat` ne liste plus aucun fichier Java : les deux fichiers sont
  **identiques à HEAD `34e5d3c`**, donc au code déjà compilé. `Locale` reste utilisé par cinq autres
  appels, l'import n'est pas devenu mort.
- **[FAIT] 4 — Jar J1 installé** : `build/libs/miyabicompanions-65cdf6d.jar`, 197 888 o, SHA-256
  `8b9d740c45278667375e6a475f2d73f50ccc3a97c0264f753e9da51205ae0e20`, `unzip -l | grep -c
  ChunkLoadProbe` = **0**. Copié dans `server-t4-t6/server/mods/` et dans
  `%APPDATA%\PrismLauncher\instances\GTNH P4A-05\.minecraft\mods\`, après retrait du jar
  `34e5d3c-…-dirty` ; un seul `miyabi*` par dossier, SHA identique des deux côtés.
- **[FAIT] 5 — Configuration restaurée** : `level-name=world-p3-10` (ligne 28) et
  `S:ownerOfflinePolicy=GO_HOME` (ligne 20 de `config/miyabicompanions.cfg`, CRLF préservé).
  `world-p4a-lan/` est conservé comme pièce de preuve, conformément au README de sauvegarde.
- **[FAIT] 6 — `NOT_FOUND` non observé** : `grep -rn "NOT_FOUND" server-t4-t6/server/logs/` → aucune
  occurrence, ni `[NET] Ordre refuse (NOT_FOUND)`, ni `Ack NOT_FOUND`. Aucune tentative en session :
  elle exigerait serveur et client lancés et un joueur aux commandes. La limite **L1** reste ouverte.
- **[FAIT] 7 — Commit `3961e94`** : `P4a-05 : dossier de clôture de la 4a versionné`, 6 fichiers,
  +2 667/−3 (`P4A_CLOTURE.md`, `TICKET_P4A_LAN_01.md`, `CHECKLIST_REPRISE_P4A_LAN_01.md` nouveaux ;
  `CURRENT_STATE.md`, `ROADMAP.md`, `RAPPORT.md` modifiés). **Aucun push** : `ahead 3`.
- **[FAIT] 8 — Campagne préparée** : `TICKET_P4A_NOTFOUND_01.md` (procédure manuelle minimale et
  deux variantes de harnais scriptable, non exécutées).
- **[FAIT] 9 — Archivage documentaire** : `INT-20261203-03` et `INT-20261203-02` déplacées vers
  `reports/`, sans réécriture ; le fichier contenait une entrée de trop au regard du mode d'emploi
  (six entrées), cette entrée ramène le total à six.

## C. Modifications du code

- **[FAIT] Aucun code de production ajouté** ; seuls des retraits : `CommandMiyabi.java` revient
  exactement à HEAD, `CompanionLifecycleHandler.java` aussi, `ChunkLoadProbe.java` (78 lignes, non
  suivi) supprimé. Aucun test ajouté, modifié ou supprimé.
- **[FAIT] Documentation** : `RAPPORT.md` (cette entrée et sa ligne d'index),
  `reports/INT-20261203-03.md` et `reports/INT-20261203-02.md` (copies intégrales),
  `TICKET_P4A_NOTFOUND_01.md` (nouveau).
- **[FAIT] Configuration hors dépôt** : `server.properties` (ligne 28), `config/miyabicompanions.cfg`
  (ligne 20) ; `mods/` des deux côtés. `server-t4-t6/` est ignoré par `.gitignore`.

## D. Architecture et sécurité

- **[FAIT]** Le code temporaire de la sonde a disparu du source **et** des jars installés
  (`grep` muet, `unzip -l` = 0) : plus aucune commande de diagnostic non documentée.
- **[FAIT]** Aucune règle server-authoritative touchée : seuls des retraits, aucun chemin de
  décision modifié. Aucune classe cliente introduite ; le jar commun reste chargé des deux côtés.
- **[FAIT]** `world-p4a-lan` conservé : la preuve M8 reste rejouable ; la configuration active
  repointe sur `world-p3-10`, monde d'avant campagne.
- **[FAIT]** Aucun secret, token ou donnée de connexion lu ou écrit.

## E. Tests et vérifications

| Commande | Résultat | Prouve | Ne prouve pas |
|---|---|---|---|
| `sha256sum` sur les trois fichiers archivés | `05f3d64c…`, `0e83a64f…`, `d80ddc43…` | identité exacte des pièces d'archive | qu'elles suffisent à rejouer M8 |
| `grep -rn "ChunkLoadProbe\|SUB_CHUNKS\|debug chunks" src/` | aucune sortie | aucun résidu de sonde dans le source | qu'aucun jar ancien n'en contient |
| `git diff --stat` | documents seulement | les fichiers Java sont revenus à HEAD | qu'ils compilent (non recompilé) |
| `sha256sum build/libs/miyabicompanions-65cdf6d.jar` | `8b9d740c…`, 197 888 o | identité du jar installé | qu'il se charge dans Forge |
| `unzip -l … \| grep -c ChunkLoadProbe` | `0` | jar sans sonde | absence d'autre code temporaire |
| `ls mods \| grep -i miyabi` (serveur et client) | un seul `miyabicompanions-65cdf6d.jar` par dossier | pas de couple mixte (A13) | que le client l'a chargé (jeu non lancé) |
| `sha256sum` du jar client | `8b9d740c…` | même octet des deux côtés | chargement effectif |
| `grep level-name` / `grep ownerOfflinePolicy` | `world-p3-10` / `GO_HOME` | configuration restaurée | comportement GO_HOME en jeu |
| `grep -rn NOT_FOUND server-t4-t6/server/logs/` | aucune sortie | `NOT_FOUND` absent des journaux existants | qu'il soit inatteignable |
| `git log --oneline -3` / `git status` | `3961e94` en tête, `ahead 3` | commit local créé, non poussé | état du distant (pas de `fetch`) |

## F. Problèmes et limites

- **[FAIT] `NOT_FOUND` reste non observé** ; L1 n'est pas levée. Aucun moyen de piloter le client
  Minecraft ni de cliquer dans la GUI : l'observation exige un joueur. Le serveur n'a pas été lancé,
  faute d'autorisation distincte dans la demande.
- **[HYPOTHÈSE]** Un rebuild donnerait un jar équivalent : les deux fichiers Java sont identiques à
  `34e5d3c`, commit dont le jar `65cdf6d` est issu, et aucune ressource n'a changé. Non vérifié par
  une compilation, volontairement : elle créerait de nouveaux artefacts `-dirty` sans rien prouver
  de plus sur le retrait, déjà prouvé par `grep` et `git diff`.
- **[INCONNU]** Le jar client `65cdf6d` n'a pas été chargé par le jeu : le chargement Forge n'est pas
  vérifié depuis l'installation.
- **[INCONNU]** État du dépôt distant : aucun `fetch`.
- **[FAIT]** `build/libs` conserve une trentaine d'artefacts `-dirty` ; non purgé (hors périmètre).
- **[FAIT]** En fin d'intervention l'arbre est **sale** : `RAPPORT.md` modifié ;
  `TICKET_P4A_NOTFOUND_01.md`, `reports/INT-20261203-03.md` et `reports/INT-20261203-02.md` non
  suivis. Aucun commit demandé pour ces quatre chemins.

## G. Git

- **[FAIT]** Avant : `master`, HEAD `3961e94`, arbre propre, `ahead 3` (commits `65cdf6d`,
  `34e5d3c`, `3961e94` non poussés).
- **[FAIT]** Pendant : un seul `git commit` (`3961e94`), staging limité aux six documents du §B.7.
  Aucun `push`, `fetch`, `pull`, `merge`, `rebase`, `tag`, changement de branche.
- **[FAIT]** Après : `master`, `ahead 3`, `M RAPPORT.md` ; non suivis
  `TICKET_P4A_NOTFOUND_01.md`, `reports/INT-20261203-03.md`, `reports/INT-20261203-02.md`.
- **[INCONNU]** `origin/master` réel : non interrogé.

## H. Revue externe ou décision de l'utilisateur

- **[FAIT]** Aucune revue externe sollicitée ni reçue ; aucune auto-revue formelle produite ici.
- **[DÉCISION]** D3–D5 et le commit des documents de clôture sont autorisés par le message du
  2026-12-07, sans push. L'observation de `NOT_FOUND` était demandée **avant** le remplacement du
  jar : elle n'a pas pu être faite, et le jar a été remplacé ensuite ; la sonde ne joue aucun rôle
  dans ce refus.
- **[PROPOSITION]** Ouvrir `P4A-NOTFOUND-01` selon `TICKET_P4A_NOTFOUND_01.md` et autoriser le
  harnais **H2** (commande de debug temporaire, ≈ 35 lignes, retirée après campagne) : il rend le
  refus **déterministe** et produit à la fois `[NET] Ordre refuse (NOT_FOUND)` et l'`Ack` client.

## Addendum A1 — 2026-12-07 — Campagne H2 exécutée : `NOT_FOUND` observé côté serveur

- **[FAIT]** Jar de harnais chargé des deux côtés : `miyabicompanions-af682f8-master+af682f8d86-dirty.jar`,
  SHA-256 `0ef9b175f245c3d90bd3b11a32601c6235060de82fb7856516e798bd6cff6c6c`. Version constatée dans
  le journal serveur (`fml-server-latest.log:12472`) et dans la liste des mods envoyée par le client
  à la connexion (`[20:47:37]`, `miyabicompanions@af682f8-master+af682f8d86-dirty`).
- **[FAIT]** Serveur démarré à 19:55:08 (`Done (17.364s)!`), monde `world-p3-10`, port 25565.
  `Dreeper160` connecté à 20:47:40 (`logged in with entity id 1156739`, source
  `/172.16.3.14:64393`).
- **[FAIT]** Identité du mod envoyée à 20:47:51 :
  `[NET] Identite envoyee a Dreeper160 : b7944779-8098-3f12-b544-82a1b32a256c`.
- **[FAIT] Preuve attendue, observée à 20:49:34** — `server-t4-t6/server/logs/fml-server-latest.log`,
  ligne 37458 :
  `[20:49:34] [Server thread/DEBUG] [miyabicompanions/]: [NET] Ordre refuse (NOT_FOUND) pour Dreeper160`.
- **[FAIT]** Cette ligne n'est écrite qu'à un seul endroit du code : `CompanionOrderService.submit`,
  branche `else` (`network/CompanionOrderService.java`, ligne 63), avec le nom du code refusé. Elle
  suppose donc que `CommandValidator.validate(checks)` a renvoyé `AckCode.NOT_FOUND`, c'est-à-dire
  que `CommandChecks.isEntityFound()` était faux : `findLoadedEntity` n'a trouvé aucune entité
  vivante pour ce profil.
- **[FAIT]** Chemin emprunté : variante **H2** — `MessageCompanionCommand.handleForTest` →
  `Handler.handle(...)` → `CompanionOrderService.submit`. Aucun contrôle n'est contourné : les
  pré-contrôles `INVALID`, `LIMIT_REACHED`, `NOT_FOUND`, `NOT_OWNER`, `OUT_OF_RANGE`, `UNLOADED`,
  `COOLDOWN` restent dans `CommandValidator`, et l'ordre des refus est inchangé.
- **[HYPOTHÈSE]** Profil visé : `4423320e-8600-4b17-8bc2-1539a63ae99c` (état `OWNER_OFFLINE`,
  dimension 0, `(-275, 67, -255)`, non chargé), c'est-à-dire l'argument fourni à la commande. La
  ligne de refus ne répète pas l'UUID ; aucun journal ne le confirme explicitement.
- **[FAIT]** Le message de confirmation du harnais part dans le chat du joueur ; il n'est pas
  journalisé côté serveur et n'a pas été relevé.
- **[FAIT]** L'`Ack` côté client (`ClientCommandFeedback.onAck`, texte « [NET] Ack recu : NOT_FOUND »)
  **n'a pas été relevé** : le journal client vit hors du dépôt (instance Prism) et n'a pas été lu.
  Le critère **OK** du ticket (§2) est néanmoins atteint — « OK si le log serveur porte
  `[NET] Ordre refuse (NOT_FOUND)` » — mais la seconde moitié de **L1** (réception de l'`Ack`)
  reste **non vérifiée**, non contredite.
- **[FAIT]** Nature de la preuve : refus **déterministe** obtenu par harnais, distinct de la course
  GUI perdue le 2026-12-06 (`TICKET_P4A_LAN_01.md` §8.5). La limite **L1** n'est **pas** levée dans
  `P4A_CLOTURE.md` : elle ne se lève que par décision utilisateur, et l'`Ack` client manque encore.
- **[FAIT]** Le harnais reste dans le source (commit `4067aa0`) ; son retrait et le rebuild propre
  sont prévus par `TICKET_P4A_NOTFOUND_01.md` §4 et **n'ont pas été demandés**.
- **[FAIT]** À la rédaction, le serveur tourne toujours (process PTY `15884`, java PID `7588`) et
  aucun `left the game` n'apparaît pour `Dreeper160` : l'arrêt propre reste à faire, sur demande.
- **[FAIT]** Aucun fichier de code modifié par cet addendum ; aucun commit ni push (arbre :
  `RAPPORT.md` et `TICKET_P4A_NOTFOUND_01.md` modifiés, `master...origin/master [ahead 5]`).

## Addendum A2 — 2026-12-07 — Harnais H2 retiré, jar propre reconstruit et installé côté serveur ; côté client bloqué par le jeu ouvert

- **[FAIT]** Serveur arrêté proprement : `stop` accepté, `Stopping server` à 20:57:50, port 25565
  libre, java PID 7588 terminé. Deux envois antérieurs avaient été rejetés (`Unknown command`) :
  le PTY gardait un `stop` non soumis dans son tampon. `list` a confirmé la console vivante avant
  de renvoyer `stop`.
- **[FAIT]** Harnais retiré, sept points : dans `CommandMiyabi.java`, constante `SUB_ORDER_PACKET`,
  `|orderpacket` de la chaîne d'usage, branche de dispatch, méthode `debugOrderPacket` et son
  javadoc, entrée de complétion de liste, branche de complétion ; dans
  `MessageCompanionCommand.java`, `handleForTest` et son javadoc. Contrôle :
  `grep -rn "orderpacket\|handleForTest\|SUB_ORDER_PACKET\|debugOrderPacket" src/` → **aucun
  résidu**. `orderNames()` est conservé : encore utilisé par la complétion de `/miyabi order`.
- **[FAIT]** `./gradlew spotlessApply build --offline` → `BUILD SUCCESSFUL in 1m 14s` ;
  **288 tests, 0 échec** (`build/test-results/test/*.xml`), `spotlessCheck` et `checkstyle` verts.
- **[FAIT]** Jar produit : `build/libs/miyabicompanions-4067aa0-master+4067aa01ab-dirty.jar`,
  SHA-256 `a6f1fda4ddb39b472cd90c7c6fc0bb8aefdfde83b84743c71df13c5affc5dec1` ;
  `unzip -l | grep -c` → **0** ; `javap` ne trouve ni `debugOrderPacket` ni `handleForTest` ;
  bytecode **major 52**. Le suffixe `-dirty` et le nom ne prouvent rien : seuls le SHA et le
  contenu comptent.
- **[FAIT]** Serveur : jar de harnais `af682f8…` déplacé vers
  `server-t4-t6/backups/h2-20261207/`, jar propre copié dans `server-t4-t6/server/mods/` ; un
  seul `miyabi*`, SHA identique au jar construit.
- **[FAIT] Blocage côté client** : l'ancien jar `af682f8…` est **verrouillé** par le client GTNH
  encore ouvert (javaw PID 6752, instance `GTNH P4A-05`) ; `mv` et `rm` échouent en
  « Device or resource busy ». Le nouveau jar avait d'abord été copié : il a été **retiré** pour
  ne pas laisser deux jars de même `modid` (FML refuserait le démarrage). Le dossier client ne
  contient donc que l'ancien jar.
- **[PROPOSITION]** Fermer le jeu, puis relancer la copie côté client ; rien d'autre n'est à faire.
- **[FAIT]** Git : `RAPPORT.md` et `TICKET_P4A_NOTFOUND_01.md` commités **sans push**, comme
  demandé ; les deux fichiers Java du harnais restent **modifiés non commités**, le commit demandé
  ne portant que les deux documents. État distant `[INCONNU]` (aucun `fetch`).

## Addendum A3 — 2026-12-07 — Retrait du harnais commité, jar propre installé aussi côté client

- **[FAIT]** Commit `dcf2ed9` « P4a-05 : retrait du harnais H2 après la campagne NOT_FOUND » :
  `CommandMiyabi.java` et `MessageCompanionCommand.java`, **+2 / −59** ; arbre propre après ce
  commit ; `master...origin/master [ahead 7]` ; **aucun push**.
- **[FAIT]** Le jeu était fermé entre-temps (aucun `javaw.exe` au contrôle) : l'ancien jar client
  `af682f8…` a été déplacé dans `.minecraft/miyabi-backups/`, le jar propre copié. Un seul
  `miyabi*` côté client, SHA-256 `a6f1fda4…`, **identique au serveur**.
- **[FAIT]** Le blocage décrit par l'addendum A2 est donc **levé** ; A2 reste inchangé
  (immuabilité des entrées).
- **[FAIT]** L'`Ack` client n'a toujours pas été relevé : la limite **L1** reste partielle, sans
  changement.
- **[PROPOSITION]** Committer cet addendum ; il est pour l'instant **modifié non commité**.

## Addendum A4 — 2026-12-07 — `Ack` client `NOT_FOUND` relevé : la limite L1 est fermée

- **[FAIT]** Preuve client dans
  `%APPDATA%\PrismLauncher\instances\GTNH P4A-05\.minecraft\logs\fml-client-latest.log`, ligne
  43918 :
  `[20:49:35] [Client thread/DEBUG] [miyabicompanions/]: [NET] Ack recu : NOT_FOUND pour 4423320e-8600-4b17-8bc2-1539a63ae99c (total 1)`.
  C'est la **seule** occurrence de « Ack recu » dans ce journal.
- **[FAIT]** Même seconde, ligne 43919, le journal de chat (`Schematica`) capte le message du
  harnais :
  `Message #11: Miyabi Companions : paquet simulé envoyé pour 4423320e-8600-4b17-8bc2-1539a63ae99c (FOLLOW).`
  — l'ordre (`FOLLOW`) et l'UUID visé sont donc confirmés par le client lui-même.
- **[FAIT]** L'hypothèse de l'addendum A1 est **confirmée** : le profil visé était bien
  `4423320e-8600-4b17-8bc2-1539a63ae99c`. A1 reste inchangé (immuabilité).
- **[FAIT]** Chronologie : refus serveur `[NET] Ordre refuse (NOT_FOUND)` à **20:49:34**
  (`fml-server-latest.log:37458`), `Ack` client à **20:49:35**. Les deux moitiés de **L1** sont
  prouvées, à une seconde d'écart.
- **[DÉCISION]** Utilisateur, 2026-12-07 : « cherche la preuve […] et consigne-la pour fermer L1 ».
  **L1 est donc fermée** : `NOT_FOUND` est prouvé de bout en bout — décision serveur et code
  renvoyé au client — par harnais, et non par la course GUI du 2026-12-06.
- **[FAIT]** Ce que la preuve ne couvre pas : l'encodage/décodage netty (le harnais appelle le
  handler directement), le clic réel dans la GUI et la reproductibilité multi-clients. Le
  codec est couvert par `CompanionNetworkCodecTest`, le clic par `P4A-LAN-01` (six ordres),
  le multi reste **N/A** (L2).
- **[FAIT]** `P4A_CLOTURE.md` §4 n'est **pas réécrit** : un addendum daté y acte la levée de L1
  (section 11 du dossier).
- **[PROPOSITION]** Committer cet addendum, `P4A_CLOTURE.md` et `TICKET_P4A_NOTFOUND_01.md`.

## Addendum A5 — 2026-12-07 — `ROADMAP.md` aligné et preuve client archivée

- **[FAIT]** `ROADMAP.md` : le bloc de décision du 6 décembre est conservé ; une mise à jour datée
  du 7 décembre y corrige trois affirmations périmées — **L1 fermée**, **D3–D5 exécutés**,
  **intégration GeckoLib faite**. Deux phrases de statut (bilan Phase 3, « Point de décision avant
  la Phase 4 ») sont repassées au passé pour ne plus laisser croire que l'intégration attend une
  autorisation ; la seule chose qui reste est la procédure d'export Blockbench appliquée au modèle
  final (Phase 9).
- **[FAIT]** Preuve client archivée hors dépôt :
  `server-t4-t6/backups/h2-20261207/PREUVES-ACK-NOTFOUND.md` — extrait ligne 43918, contrepartie
  serveur, SHA-256 du journal source (`5366a530…`), contexte d'exécution, portée et limites.
  `server-t4-t6/` est ignoré par Git : l'archive ne sera pas versionnée, comme `PREUVES-M8.md`
  et `PREUVES-REFUS-M9.md`.
- **[FAIT]** Aucun code modifié ; aucun serveur ni client lancé ; aucune configuration touchée.
- **[DÉCISION]** Utilisateur, 2026-12-07 : « et push » — autorisation explicite de pousser
  `master` vers `origin/master`, sans force. Résultat rapporté en fin d'intervention.

## Addendum A6 — 2026-12-07 — Plan d'exécution 4b rédigé, sans code

- **[FAIT]** `PHASE4B_PLAN.md` créé : point de départ, prérequis (second compte hors-ligne, seconde
  instance Prism, serveur `server-p4b` sur 25566), séquence avec **porte G1**, sept tickets
  `P4b-01` à `P4b-07` (but, contenu, dépendances, preuve, critère OK, risque, coût), matrice
  V4-01→V4-11, definition of done, checklist J0, décisions à prendre.
- **[FAIT]** Sources : `PHASE4_PREPARATION.md` §6 bis/§7/§8, `PERFORMANCE.md` §2/§3/§4,
  `NETWORK_DESIGN.md` §3.2/§3.3, `ROADMAP.md` Phase 4.
- **[FAIT]** Aucun code, aucun serveur, aucun client, aucune configuration modifiée ; aucune
  dépendance ajoutée ; aucun ticket exécuté.
- **[HYPOTHÈSE]** Deux clients + serveur sur une seule machine demandent ≈ 18–20 Go ; à vérifier
  avant la campagne (PR-7 du plan).
- **[PROPOSITION]** Autoriser le lot de code 4b, puis la campagne séparément ; trancher le placement
  du HUD et la base de performance vanilla avant P4b-01/P4b-02.

## Addendum A7 — 2026-12-07 — Tests à deux clients déclarés théoriques

- **[DÉCISION]** Utilisateur, 2026-12-07 : « impossible de faire les tests à 2 clients, on les
  considère comme théoriquement possible ». Aucun test à deux clients ne sera planifié ni exécuté.
  **V4-01** (volet 2 clients), **V4-07** (capture chez un client B) et **`NOT_OWNER`** passent en
  **théoriques, non testés** ; **L2** reste acceptée définitivement.
- **[FAIT]** `PHASE4B_PLAN.md` ajusté : PR-1/PR-2 dérogés, P4b-01 prouvé par **test unitaire du
  filtre d'émission** + revue (au lieu d'une capture à deux clients), **P4b-06 devient une campagne
  mono-client** (2,5 → 1,5 j), total ≈ 10 j-h, matrice V4 et definition of done annotées.
- **[FAIT]** `ROADMAP.md` : note datée sous la Phase 4 — le critère « 2 clients » de la 4b devient
  théorique.
- **[HYPOTHÈSE]** Le coût de P4b-06 baisse d'environ 1 j-h ; à confirmer à l'exécution.
- **[FAIT]** Aucun code modifié, aucun serveur ni client lancé.

## Addendum A8 — 2026-12-07 — Commit du plan 4b, HUD ancré et base de performance figée

- **[DÉCISION]** Utilisateur, 2026-12-07 : « Écris dans `PHASE4B_PLAN.md` et `PERFORMANCE.md` les
  deux défauts proposés (HUD en haut-gauche, base de performance vanilla figée), ajoute l'addendum
  A8 du commit `6da85b9`, puis commit sans push. » Les deux propositions deviennent des décisions.
- **[FAIT] Commit `6da85b9`** (déjà créé avant cette entrée) : « P4b-plan : plan d'exécution 4b et
  tests à deux clients dérogés ». Trois fichiers — `PHASE4B_PLAN.md` (créé), `ROADMAP.md`,
  `RAPPORT.md` — **+309 lignes**, aucun `push`. Après le commit : `master...origin/master [ahead 1]`,
  arbre propre. État distant **[INCONNU]** (dernier `push` connu : `8c58f69`).
- **[DÉCISION] HUD** : coin **supérieur gauche**, marge 4 px, panneau **92 × 64 px** en coordonnées
  GUI (mesuré sur la maquette) ; clés `hudPosition` (`TOP_LEFT` par défaut, `TOP_RIGHT`, `BOTTOM_LEFT`, `BOTTOM_RIGHT`,
  `OFF`), `hudOffsetX`, `hudOffsetY` (−64…64). Masqué sous F3 et quand un écran est ouvert.
  Compagnon affiché : le plus proche possédé à ≤ 32 blocs.
- **[DÉCISION] Base de performance** : mesurée **une seule fois**, sur `server-p4b` sans le mod,
  médiane de 5 relevés de tick moyen, consignée dans `PERFORMANCE.md` §11 ; V4-04 se juge sur le
  compteur interne, la base n'est qu'un garde-fou (invalidation au-delà de 2 ms, re-mesure si
  l'écart dépasse 10 %).
- **[FAIT]** `PHASE4B_PLAN.md` modifié : bandeau de révision, §2.2 points 1 et 3, contenu de P4b-01,
  preuve de P4b-02, §9, et étape « 1 bis » de la checklist J0.
- **[FAIT]** `PERFORMANCE.md` : nouvelle **§11** (11.1 pourquoi, 11.2 protocole, 11.3 bloc à remplir,
  11.4 règle d'usage) ; §10 item 2 renvoie à §11 au lieu du va-et-vient « mod retiré puis
  réinstallé ».
- **[FAIT]** Maquette `maquettes/hud.html` : page autonome (HTML/CSS/JS, aucune dépendance) qui
  simule l'écran 1.7.10 en coordonnées GUI, les quatre coins, les offsets, le masquage F3 et l'état
  « aucun compagnon à portée ». **Non commitée** : la demande de commit ne la couvrait pas.
- **[HYPOTHÈSE]** `/forge tps` existe sur Forge 1.7.10 ; `/cofh tps` sert de repli. Non vérifié.
- **[FAIT]** Aucun fichier de `src/` modifié, aucun serveur ni client lancé, aucune configuration
  changée, aucune dépendance ajoutée.

## Addendum A9 — 2026-12-07 — Le HUD n'apparaît que sous le réticule

- **[DÉCISION]** Utilisateur, 2026-12-07 : « selon moi il faudrait que l'HUD apparaisse seulement
  lorsqu'on regarde un compagnon » et « il faudrait pouvoir changer la position de l'HUD pour plaire
  aux goûts de l'utilisateur ».
- **[FAIT]** A8 annonçait « le plus proche compagnon possédé à ≤ 32 blocs » ; cette règle est
  **remplacée**. A8 n'est **pas réécrit** (entrée immuable) : cet addendum fait foi.
- **[DÉCISION] Déclencheur** : `Minecraft.objectMouseOver`, mis à jour par
  `EntityRenderer.getMouseOver` à chaque frame ; `entityHit` de type `EntityCompanion` ⇒ panneau
  visible, maintenu **10 ticks** après la dernière visée (anti-clignotement). Masqué sinon, sous F3,
  écran ouvert ou `hudPosition=OFF`. Pas de proximité seule, pas de raycast maison.
- **[DÉCISION] Position** : le principe est inchangé — `hudPosition` (`TOP_LEFT` par défaut) plus
  `hudOffsetX`/`hudOffsetY` (−64…64). Pas de déplacement à la souris en 4b : la configuration
  couvre le besoin exprimé, sans nouvelle interface.
- **[DÉCISION] Confidentialité** : les **jauges** n'apparaissent que si un `StateOwner` a été reçu
  pour l'UUID visé ; sinon nom et émotion dominante issus de `StatePublic`. Les `needs` d'un
  compagnon d'autrui ne sont jamais affichés (cohérent avec V4-07, dérogé côté capture).
- **[FAIT]** `PHASE4B_PLAN.md` : §2.2 point 1 et contenu de P4b-01 mis à jour ; critère OK de P4b-01
  complété (« absent sans visée, présent sous le réticule »).
- **[FAIT]** Maquette `maquettes/hud.html` : réticule et personnage visé ajoutés, case « Le réticule
  vise le compagnon », case « État propriétaire reçu » qui masque les jauges.
- **[HYPOTHÈSE]** `Minecraft.objectMouseOver.entityHit` expose bien l'entité visée en 1.7.10 ; à
  confirmer par compilation puis en jeu en P4b-01. Si l'API manquait, repli : `mc.pointedEntity`
  ou un test de visée borné à 5 blocs.
- **[FAIT] Git** : arbre `M PHASE4B_PLAN.md`, `M RAPPORT.md`, `?? maquettes/` ; **aucun commit** —
  non demandé. HEAD `156b510`, `master...origin/master [ahead 2]`.

## Addendum A10 — 2026-12-07 — Maquette : maintien de 10 ticks et compteur d'anti-clignotement

- **[DÉCISION]** Utilisateur, 2026-12-07 : « ajoute à la maquette le maintien de 10 ticks pour que
  je voie l'anti-clignotement », puis « committe `maquettes/hud.html` avec un addendum A10 qui
  consigne le maintien de 10 ticks et ses vérifications, sans push ».
- **[FAIT]** `maquettes/hud.html` : boucle à **20 ticks/s** (50 ms) qui ne dessine rien et n'avance
  que le compteur de maintien ; sélecteur de maintien **0 / 5 / 10 / 20 ticks** (10 par défaut) ;
  case **« Réticule clignotant (5 ticks sur / 5 off) »** ; compteur **« changements d'affichage »**
  avec remise à zéro ; lecture « visée / perdue depuis N ticks / changements ».
- **[FAIT] Règle simulée** : `visible = position != OFF && !F3 && (visée courante || heldTicks <=
  maintien)`. `heldTicks` repasse à 0 à chaque visée et s'incrémente d'un tick par tick sinon ;
  masquage au tick `maintien + 1`.
- **[FAIT] Vérifications** (boucle d'intervalle arrêtée, ticks avancés manuellement pour être
  déterministe) : visée sur le compagnon → `visible`, 0 tick ; juste après la perte → `visible`,
  0 tick ; après 10 ticks → `visible`, 10 ticks ; après 11 ticks → `hidden`, 11 ticks ; maintien
  0 → `visible` à la perte puis `hidden` après 1 tick ; retour de la visée → `visible`, 0 tick.
  Compteur de changements : 3 transitions sur la séquence de test.
- **[HYPOTHÈSE]** Le clignotement lui-même n'a pas été observé en vidéo : les captures sont des
  images fixes et l'onglet masqué met ses minuteries en pause. La preuve porte sur la visibilité
  calculée et sur le compteur, pas sur une perception visuelle.
- **[FAIT]** Aucun fichier de `src/` modifié, aucun serveur ni client lancé, aucune configuration
  changée ; la règle des documents (`PHASE4B_PLAN.md`, A9) est inchangée.
- **[FAIT] Git avant ce commit** : HEAD `a864328`, arbre `M maquettes/hud.html`,
  `master...origin/master [ahead 3]`. Le commit est créé avec cette entrée, **sans `push`** ;
  l'état distant reste **[INCONNU]`.

## Addendum A11 — 2026-12-07 — Coquille de A10 corrigée

- **[DÉCISION]** Utilisateur, 2026-12-07 : « Ajoute l'addendum A11 qui corrige la coquille de A10
  dans `RAPPORT.md`, puis commit sans push. »
- **[FAIT] Défaut** : la dernière ligne d'A10 (`RAPPORT.md`, ligne 430 avant cette entrée) se lit
  `l'état distant reste **[INCONNU]`.`. La seconde paire d'astérisques a été remplacée par une
  apostrophe inversée : le statut n'est pas mis en gras et la phrase se termine sur un caractère
  parasite. Le sens n'est pas ambigu, seule la forme est fausse.
- **[FAIT] Correction** : lire `**[INCONNU]**`. Le corps d'A10 reste **inchangé** (entrée immuable),
  aucune ligne réécrite, aucun `amend`, aucune réécriture d'historique.
- **[FAIT]** Aucun fichier de `src/`, aucune configuration, aucun serveur ni client touchés ; il
  s'agit d'une correction documentaire d'une ligne.
- **[FAIT] Git** : HEAD `b199558`, arbre propre avant l'entrée ; commit créé avec cette entrée,
  **sans `push`**. L'état distant reste **[INCONNU]** — dernier `push` connu : `8c58f69`.

---

---

# INT-20261205-08 — P4A-LAN-01 : sonde, jars et monde neuf prêts ; preuve en jeu non commencée

> **Titre historique** : « preuve en jeu non commencée » décrit l'état à la rédaction. Les addenda
> **A2–A11** font foi pour la session du 2026-12-06 (connexion, GUI, M0–M7, Ack client,
> refus mono-client, redémarrage M9 et point de clôture).

## Périmètre de revue

- **[DÉCISION]** Demande utilisateur du 2026-12-05 : « oui va pour ta proposition ». Interprétation
  bornée : appliquer le ticket `TICKET_P4A_LAN_01.md` avec P1–P6, sans commit ni push, et s'arrêter
  avant toute action non couverte.
- **[FAIT]** Livré : sonde `ChunkEvent.Load` appliquée et compilée, jar installé des deux côtés,
  `ownerOfflinePolicy=STAY`, monde neuf `world-p4a-lan`, serveur démarré, client chargé, sauvegardes
  et journaux copiés, ticket et présent rapport mis à jour.
- **[FAIT]** Non livré : la connexion du joueur, les six ordres, les refus atteignables, le
  redémarrage et M1. Ils exigent un joueur aux commandes ; aucun résultat n'est inventé.
- **[FAIT]** Hors périmètre : aucun commit, push, fetch, pull, merge ou rebase ; aucune dépendance ;
  aucune EULA modifiée. Dans le pack GTNH, seuls `mods/miyabi*`, `server.properties` et
  `config/miyabicompanions.cfg` ont changé. Hors pack, l'intervention a créé `world-p4a-lan` et des
  copies dans `server-t4-t6/backups/p4a-lan-01/`.
- **[FAIT]** Revue demandée : le code de sonde est-il correct et temporaire, les affirmations sont-elles
  prouvées par les logs, et la passation distingue-t-elle clairement fait, partiel et à faire ?

## A. Informations générales

- **[FAIT]** Date : 2026-12-05 (rédaction) et 2026-12-06 après minuit (logs). Agent : Freebuff (Buffy).
- **[FAIT]** Branche `master`, HEAD `34e5d3c`, arbre **sale** après l'intervention : deux fichiers
  suivis modifiés et deux fichiers non suivis (le ticket et `ChunkLoadProbe.java`).
- **[FAIT]** Environnement : Minecraft 1.7.10, Forge 10.13.4.1614, GTNH 2.9.2, Temurin 8.0.512,
  bytecode 52. Aucune version ni dépendance modifiée.
- **[FAIT]** Instance client : `%APPDATA%\PrismLauncher\instances\GTNH P4A-05` ; serveur :
  `server-t4-t6/server` ; monde : `world-p4a-lan`.

## B. Résumé des travaux

- **[FAIT] P1 — sonde** : ajout de `ChunkLoadProbe` (compteur global `AtomicLong`, journalisation
  plafonnée à 50 lignes, activation par `reset`), appel avant `lifecycle.onChunkLoad`, commande
  `/miyabi debug chunks [status|reset|off]`, usage et complétion. `./gradlew spotlessApply build
  --offline` : `BUILD SUCCESSFUL` en 1 min 11 s, tests et checkstyle compris.
- **[FAIT] P2 — jars** : jar `miyabicompanions-34e5d3c-master+34e5d3c56d-dirty.jar`, 200 041 o,
  SHA-256 `d80ddc4368e32ed329ca513d113fb7ff277864e09447e40513f47572010172f9`, bytecode 52 ;
  un seul `miyabi*` par dossier et SHA identique des deux côtés. Ancien jar A16 sauvegardé.
- **[FAIT] P3 — politique** : `S:ownerOfflinePolicy=STAY` appliqué avant le démarrage ; sauvegarde
  `.orig` dans `server-t4-t6/backups/p4a-lan-01/`.
- **[FAIT] P4 — monde** : `level-name=world-p4a-lan`, monde neuf généré (29 Mo), aucun
  `miyabi_companions.dat` ; `debug profiles` répond `0 profil(s)`.
- **[FAIT] P5 — partiel** : serveur `Done (26.165s)!` à 23:51:29, port 25565 en écoute (PID 19520) ;
  client Prism PID 18768, JVM PID 17972, `Bar Finished: Loading took 420.718s` à 00:01:21 ; aucune
  connexion (`logged in` = 0), aucune identité, aucun `[NET-THREAD]`, aucun acquittement.
- **[FAIT] P6 — journaux** : copies dans `server-t4-t6/backups/p4a-lan-01/logs/` ; le `latest.log`
  serveur a tourné à 00:02:33, donc les preuves de démarrage sont dans la copie et dans
  `fml-server-latest.log`.

## C. Modifications du code

- **[FAIT] Nouveau** : `src/main/java/com/miyabi/companions/lifecycle/ChunkLoadProbe.java`,
  78 lignes, classe finale non instanciable, aucun import client.
- **[FAIT] `CompanionLifecycleHandler.java`** : une ligne ajoutée, `ChunkLoadProbe.record(...)`,
  avant le traitement du cycle de vie ; mêmes gardes `event`/`world`/`isRemote`.
- **[FAIT] `CommandMiyabi.java`** : +45/−2 lignes — constante `SUB_CHUNKS`, branche dans `debug`,
  méthode `debugChunks`, import, usage et complétion. `spotlessApply` a reformaté la ligne de log ;
  aucun changement de logique.
- **[FAIT] Documentation** : `TICKET_P4A_LAN_01.md` (état d'exécution, §2.2 et §2.3) et cette
  entrée. Aucun test unitaire ajouté : la sonde est temporaire et sa validation reste M1 en jeu.

## D. Architecture et sécurité

- **[FAIT]** La sonde est **serveur uniquement** : elle est appelée depuis un `ChunkEvent.Load`
  serveur, ignore `world.isRemote`, et n'est référencée par aucune classe client.
- **[FAIT]** Aucune règle server-authoritative touchée : la sonde lit un compteur, ne décide rien et
  n'écrit ni monde ni profil. La commande est réservée au niveau OP 2 comme le reste de `/miyabi`.
- **[FAIT]** Le code est temporaire : il ne doit pas être commité ni laissé dans un jar de jeu après
  la campagne ; la procédure de retrait est dans le ticket §2.3.
- **[FAIT]** Aucune donnée de connexion, aucun secret, aucun token n'a été lu ou écrit.

## E. Tests et vérifications

| Commande | Résultat | Prouve | Ne prouve pas |
|---|---|---|---|
| `./gradlew spotlessApply build --offline` | `BUILD SUCCESSFUL` (1 min 11 s), exit 0 | compilation, checkstyle, tests, assemblage | le comportement en jeu |
| `sha256sum` du jar | `d80ddc43…`, 200 041 o | identité du fichier installé | que Forge le charge (vérifié côté client/serveur par la version) |
| `javap -verbose` sur `ChunkLoadProbe.class` | `major version: 52` | bytecode Java 8 | exécution sous Java 8 réel |
| `grep -ci miyabi` sur chaque dossier `mods` + SHA | 1 par côté, SHA identique | pas de doublon de `modid` | handshake FML (pas encore connecté) |
| serveur : `Done (26.165s)!`, port 25565 | écoute PID 19520 | serveur prêt | monde jouable, GUI, paquets |
| console : `debug chunks status` | `ChunkEvent.Load = 0`, `actif non` | commande enregistrée | que le hook compte (M1 non fait) |
| console : `reset` puis `status` | `actif oui`, total 0, fenêtre 3 s | activation et lecture | qu'un chunk chargeur incrémente |
| client : `Bar Finished: Loading took 420.718s` | à 00:01:21 | chargement terminé | menu réellement interactif, connexion |
| `fml-client-latest.log` : `miyabicompanions … 34e5d3c…` | version identique | même jar chargé côté client | handshake avec le serveur |
| `grep 'logged in'` serveur | 0 | aucune connexion | tout le reste de P5 |

- **[FAIT]** Une `JsonSyntaxException` non fatale apparaît dans le journal client au chargement audio
  (`Expected BEGIN_OBJECT but was STRING`) ; elle ne vient pas de `com.miyabi` et n'a pas arrêté le
  client. Elle est consignée, pas corrigée dans ce ticket.
- **[FAIT]** Aucun fichier de test n'a été ajouté ou lancé spécifiquement pour la sonde ; les tests
  existants ont été exécutés par `build`.

## F. Problèmes et limites

- **[FAIT] M1 n'est pas exécuté** : le compteur n'a jamais été observé en train d'augmenter. Sans
  M1 (marcher 32 blocs, total > 0), les zéros de M2–M9 ne sont pas concluants. C'est la limite
  bloquante de cette intervention.
- **[FAIT] Aucune connexion client-serveur** : pas d'identité `0x18`, pas de GUI peuplée, pas de
  `[NET-THREAD]`, pas d'`Ack`. Le volet LAN de 4a n'est pas prouvé.
- **[FAIT] Aucun ordre, refus ou redémarrage** exécuté ; `NOT_FOUND` reste une course non vérifiée.
- **[FAIT] État temporaire à défaire** : source modifiée non commitée, jar de sonde installé des
  deux côtés, `STAY`, `world-p4a-lan`, serveur et client laissés en fonctionnement pour la session.
- **[FAIT] Petite dette non corrigée** : `debug chunks <action inconnue>` retombe sur `status` au
  lieu de lever `WrongUsageException`. La correction est différée : elle imposerait de reconstruire
  le jar et de relancer le client (420 s de chargement) pour un défaut qui ne touche pas M0–M9 ;
  elle sera faite au retrait de la sonde, avec le nettoyage final.
- **[FAIT] Sauvegardes durables** : `server-t4-t6/backups/p4a-lan-01/` contient les deux anciens
  jars `2957fc39…`, les configurations d'origine et courantes, et les journaux de démarrage.
- **[INCONNU]** Le menu principal est-il réellement affiché et interactive ? Le log prouve la fin du
  chargement, pas le rendu ; aucune capture n'a été demandée ni prise.
- **[INCONNU]** L'état du dépôt distant : aucun `fetch`.

## G. Git

- **[FAIT]** Avant : `master`, HEAD `34e5d3c`, arbre propre (seul `TICKET_P4A_LAN_01.md` non suivi
  après sa rédaction).
- **[FAIT]** Après : `M CommandMiyabi.java`, `M CompanionLifecycleHandler.java`,
  `?? ChunkLoadProbe.java`, `?? TICKET_P4A_LAN_01.md` ; `RAPPORT.md` modifié par cette entrée.
  Aucun commit, staging, push, fetch, pull, merge, rebase ou tag.
- **[INCONNU]** `origin/master` n'est pas revérifié : aucun `fetch`.

## H. Revue externe ou décision de l'utilisateur

- **[DÉCISION]** L'utilisateur a répondu « oui va pour ta proposition » ; l'agent a interprété cela
  comme l'accord P1–P6 du ticket, avec arrêt avant toute action non couverte.
- **[FAIT]** Aucune revue externe nommée n'a été sollicitée. Un audit interne a signalé M1 non
  exécuté, la rotation de `latest.log`, l'absence d'entrée `RAPPORT` et la contradiction du §2.2 ;
  les corrections documentaires et les sauvegardes ont été faites, M1 reste à faire par le testeur.
- **[PROPOSITION]** Une fois la session jouée : remplir M0–M9, les six ordres et les refus dans le
  ticket, puis retirer la sonde, restaurer `GO_HOME`/`world-p3-10` et le jar A16, et committer
  uniquement ce qui est demandé.

## Addendum A1 — 2026-12-06 — Première exécution : P5 partiel, M1 en attente

- **[FAIT]** Le présent rapport est rédigé **avant** la connexion du joueur ; il ne doit pas être lu
  comme une preuve LAN. Les sections E et F disent explicitement ce qui manque.
- **[FAIT]** La copie `logs/server-latest-start.log` contient `Done (26.165s)!` ; le `latest.log`
  courant ne contient plus que les commandes de diagnostic, d'où l'importance de la copie.

## Addendum A2 — 2026-12-06 — Connexion LAN acquise, deux spawns morts au point de spawn

- **[FAIT]** `Dreeper160` s'est connecté à **00:14:21** (`172.16.3.14:25565`) ; le serveur a logué
  `logged in` à **00:14:27** et l'envoi d'identité à **00:14:30** ; le client a reçu l'identité à
  **00:15:01**, soit **31 s**. Le handshake FML et l'identité `0x18` sont donc acquis.
- **[FAIT]** Deux `/miyabi spawn Dreeper160` **en console** (pas `/summon`) ont créé les profils
  `dfa3e068-6f4c-4744-b4b5-85853b7d5d94` à 00:16:26 et `93b664f9-30c9-4a9b-85c6-fd52e7aba15b` à
  00:16:41, tous deux à `(286, 90, -157)`. Les deux sont passés **DEATH** : le premier à 00:16:36,
  le second avant 00:16:59 ; aucune entité vivante ne reste. Le journal ne donne pas la cause.
- **[HYPOTHÈSE]** Le point de spawn est unsafe (bloc solide, plafond d'un bloc ou à-pic) ; aucune
  lecture de bloc n'a été faite pour le prouver. Le joueur doit se déplacer vers une zone plate et
  dégagée avant de recréer deux profils neufs.
- **[FAIT]** Aucune GUI peuplée, aucun M0/M1, aucun ordre, aucun `[NET-THREAD]`, aucun `Ack` et
  aucun `[CHUNK]` n'a été observé depuis la connexion. La sonde est restée `off`.
- **[FAIT]** Les sections E/F ci-dessus et l'addendum A1 disaient « aucune connexion » : c'était
  exact avant 00:14:27, périmé depuis. Cet addendum fait foi.
- **[FAIT]** Aucun `/summon` n'a été utilisé ; les profils `DEATH` ne doivent pas être réutilisés.

## Addendum A3 — 2026-12-06 — M0/M1 : la sonde `ChunkEvent.Load` est prouvée

- **[FAIT]** Deux profils neufs ont été créés **en console** après déplacement du joueur vers une
  zone dégagée : `a87f8c68-f3c3-4fa5-8a10-8540801e2046` à 00:24:15 et
  `b2fc4883-a5c3-4e5a-95bd-ff06f6cdfef1` à 00:24:27, tous deux à `(109–110, 63, -7/-8)`, état
  `NONE`, chacun avec une entité revendiquée. Aucune nouvelle mort depuis.
- **[FAIT]** **M0 #1** : reset 00:25:14, status 00:26:20 → **14/65 s** ; **M0 #2** : reset 00:29:20,
  status 00:30:25 → **3/65 s**. Baseline non nulle mais du même ordre (3–14), non attribuable aux
  compagnons ; les deux fenêtres sont stables au sens du ticket.
- **[FAIT]** **M1 valide** : reset 00:27:39, le joueur a marché 32 blocs, status 00:28:47 →
  **118/67 s**. Le journal contient **50 lignes `[CHUNK]`** dans cette fenêtre (plafond de 50),
  toutes `dim 0`, thread `Server thread`, chunks variés. `status` donne le total 118.
- **[FAIT]** **M1 invalide** : premier essai reset 00:26:31, status 00:27:02 → 4/30 s ; le joueur a
  confirmé **ne pas avoir bougé**. Ce total est le bruit de fond, il ne valide rien ; il est conservé
  comme preuve de la nécessité du contrôle de mouvement.
- **[FAIT]** Les lignes `[CHUNK]` sont dans `fml-server-latest.log`, pas dans `latest.log` (le log
  Forge y ajoute les messages du mod). Copies figées : `logs/server-latest-m0m1.log`,
  `logs/server-fml-m0m1.log`, `logs/client-latest-m0m1.log`.
- **[FAIT]** Aucune GUI peuplée constatée, aucun ordre, aucun `Ack`, aucun `[NET-THREAD]`. La sonde
  reste active pour M2–M9. Les six ordres, les refus et le redémarrage restent à faire.
- **[HYPOTHÈSE]** Les 14 chargements de M0 #1 viennent du chargement de chunks autour du joueur
  et/ou du trafic client ; la seconde fenêtre à 3 montre que ce bruit varie. Aucune attribution à
  un compagnon n'est possible sans `[CHUNK]` proche de leurs coordonnées ; les chunks relevés sont
  génériques et tous sur le thread serveur.

## Addendum A4 — 2026-12-06 — P0.3 GUI et M2 Follow

- **[FAIT]** **GUI** : ouverte après M1, à ~32 blocs des compagnons, elle était **vide**. Revenu à
  ≤16 blocs, elle liste **exactement 2** compagnons. Le vide à 32 blocs est cohérent avec le
  chargement des entités, pas un défaut de roster ; **P0.3 est validé à portée**, et ce point de
  méthode est consigné.
- **[FAIT]** **M2 / LAN-01 Follow** : `[NET-THREAD] CompanionCommand de Dreeper160` à **00:37:30**,
  puis `[INTENT] ORDER_FOLLOW installe a 53095` pour `a87f8c68-f3c3-4fa5-8a10-8540801e2046`.
  Le compagnon est passé de `(111, 63, -7)` à `(106, 63, -8)` : Follow agit.
- **[FAIT]** Fenêtre M2 : reset 00:38:04, status 00:39:08 → **8/64 s**. Les 8 lignes `[CHUNK]` sont
  en `(0,8)`, `(8,-10)`, `(1,8)`, `(7,-10)`, `(0,8)`, `(7,-10)`, `(8,-10)`, `(0,8)` ; **aucune**
  dans le chunk du compagnon `(6,-1)`. Verdict : **0 attribuable**, Follow accepté et actif.
- **[HYPOTHÈSE / LIMITE]** Le reset de M2 a été fait **après** le clic : la fenêtre couvre le Follow
  déjà installé, pas la transition clic→IA. Le premier reset (00:35:33) précédait le clic mais
  incluait la préparation du joueur ; il n'est pas utilisé. Le critère « 0 attribuable » reste
  respecté, mais la transition n'est pas mesurée.
- **[FAIT]** Aucun `Ack` explicite dans le journal serveur ; l'acceptation est prouvée par
  `[INTENT]`. Le pied de GUI n'a pas été relevé. Aucun code modifié ; aucun commit.
- **[FAIT]** Restent : Stay, Come, Go home, Rest, Wander, les trois refus et le redémarrage M9.

## Addendum A5 — 2026-12-06 — M3 Stay validé, M4 Come partiel

- **[FAIT]** **M3 / Stay** : `[NET-THREAD] CompanionCommand` et `[INTENT] ORDER_STAY installe a
  57047` à **00:40:47** pour `a87f8c68…`. Reset 00:40:19, status 00:41:59 → **7/100 s**. Position
  `(106, 63, -8)` inchangée ; chunks `(0,8)`, `(7,-10)`, `(8,-10)`, `(1,8)` (et répétitions),
  aucun `(6,-1)` → **0 attribuable**. Stay est validé.
- **[FAIT]** **M4 / Come** : trois `[INTENT] ORDER_COME` acceptés à **00:43:12**, **00:44:15** et
  **00:44:31** (trois clics), reset 00:43:25, status 00:45:53 → **31/148 s**. La colonne de chunks
  `x=-2`, `z=-9..7` à 00:44:05 correspond à un déplacement du joueur ; le compagnon n'est passé que
  de `(106,63,-8)` à `(105,63,-8)`, soit 1 bloc. Aucun chunk `(6,-1)` : 0 attribuable au compagnon,
  mais **Come n'est pas démontré**. M4 est **PARTIEL**, à refaire avec un seul clic et une distance
  mesurée.
- **[FAIT]** Les clics répétés sont acceptés par le serveur (aucun `COOLDOWN` observé entre 00:44:15
  et 00:44:31, soit 16 s). Ce n'est pas encore le test de refus ; à rejouer proprement.
- **[FAIT]** Aucun crash, aucune exception `com.miyabi`, aucun `Ack` journalisé côté serveur. Aucun
  code modifié, aucun commit.
- **[FAIT]** Restent : Come à refaire, Go home, Rest, Wander, les trois refus et M9.

## Addendum A6 — 2026-12-06 — M4 rejoué, M5/M6/M7 validés : les six ordres sont couverts

- **[FAIT]** **M4 / Come, rejoué proprement** : le joueur se téléporte à `(118.848, 63, -7.399)` à
  **00:49:42**, **avant** le reset de **00:49:54**. Un seul `[NET-THREAD] CompanionCommand` et un
  seul `[INTENT] ORDER_COME installe a 68466` à **00:50:18** ; status 00:51:35 → **4/101 s**.
  `a87f8c68…` est passé de `(105,63,-8)` à `(116,63,-8)`, soit **11 blocs** vers le joueur, à ≈ 3
  blocs de lui. Chunks `(8,-10)`, `(1,8)`, `(7,-10)`, `(7,-10)` ; aucun `(6,-1)` ni `(7,-1)` →
  **0 attribuable**. M4 est **FAIT**. L'essai partiel de A5 reste historique et n'est plus la mesure.
- **[FAIT]** **M5 / Go home** : reset 00:51:53, `ORDER_GO_HOME` à 00:52:19, status 00:53:36 →
  **7/102 s**. `a87f8c68…` est passé de `(116,63,-8)` à `(108,63,-8)`, à ≈ 1 bloc du foyer `(109)` ;
  chunks `(1,8)`, `(7,-10)`, `(8,-10)`, `(-2,4)`, `(8,-10)`, `(-2,5)`, `(7,-10)`, aucun `(6,-1)`
  ni `(7,-1)` → **0 attribuable**.
- **[FAIT]** **M6 / Rest** : reset 00:53:44, `ORDER_REST` à 00:54:45, status 00:55:59 →
  **6/135 s**. Position `(108,63,-8)` inchangée ; chunks `(7,-10)`, `(8,-10)`, `(8,-10)`,
  `(7,-10)`, `(1,8)`, aucun `(6,-1)` → **0 attribuable**. En 4a, `ORDER_REST` est mappé sur `STAY` :
  aucune animation assise/couchée attendue, et aucune n'a été exigée.
- **[FAIT]** **M7 / Wander** : reset 00:56:18, `ORDER_WANDER` à 00:57:08, status 00:58:22 →
  **3/124 s**. `a87f8c68…` est passé de `(108,63,-8)` à `(105,62,5)` ; distance à l'ancre
  `(109,63,-8)` ≈ **13,6 blocs** (13,3 depuis `(108,-8)`), dans le rayon 16. Chunks `(16,-1)`,
  `(7,-10)`, `(7,-10)` ; aucun `(6,-1)` ni `(6,0)` → **0 attribuable**. Le compagnon est descendu
  d'un bloc (63→62), compatible avec le terrain.
- **[HYPOTHÈSE / LIMITE]** M7 ne prouve pas l'absence de dérive au-delà de 124 s ; la fenêtre
  respecte le rayon 16 à son terme, mais une observation plus longue serait nécessaire.
- **[FAIT] Fenêtres réelles** : M4 101 s (24 s avant le clic, 77 s après), M5 102 s (26/77),
  M6 135 s (61/74), M7 124 s (50/74). Le reset précède le clic et la préparation du joueur est
  incluse dans le total ; chaque fenêtre couvre **au moins 60 s après le clic**. Les chunks
  attribuables restent 0 sur les quatre.
- **[FAIT]** Les six ordres sont acceptés côté serveur (`[INTENT]` pour chacun) et leurs
  comportements sont observés : Follow approche, Stay/Rest fixent, Come approche, Go home rejoint
  le foyer, Wander bouge dans le rayon. Aucun `Ack` n'est journalisé côté serveur et le pied de
  GUI n'a pas été capturé ; l'acceptation repose sur `[INTENT]` + comportement, pas sur l'`Ack`
  visuel. Aucun crash, aucune exception `com.miyabi`, aucun code modifié, aucun commit.
- **[FAIT]** Restent : les trois refus (`OUT_OF_RANGE`, `COOLDOWN`, `NOT_FOUND`), M9 et le nettoyage.

## Addendum A7 — 2026-12-06 — Corrections après audit 1 : `Ack` client, foyer lu, §8.1–8.3 remplis

> A6 reste l'addendum historique du premier passage ; **A7 fait foi** pour le foyer et les `Ack`.

- **[FAIT]** Les six `Ack recu : OK` existent, dans `fml-client-latest.log` (copie
  `client-fml-m1m7.log`) et non dans `latest.log` : Follow 00:37:30 total **1**, Stay 00:40:47 total
  **2**, Come 00:50:18 total **7**, Go home 00:52:19 total **8**, Rest 00:54:45 total **9**, Wander
  00:57:08 total **10**. Les totaux 3–6 sont les `ORDER_COME` du premier passage (trois clics) ; ils
  n'invalident pas les six ordres retenus.
- **[FAIT]** Conséquence : P0.4 n'est plus « sans Ack ». Il est **prouvé côté acceptation/Ack**
  (`[INTENT]` + `Ack recu : OK` + comportement) ; seule la **capture littérale du pied de page
  `Server reply`** manque, ce qui laisse une réserve de forme, pas de fonction.
- **[FAIT]** Foyer lu par `debug profile` : `a87f8c68…` et `b2fc4883…` ont tous deux leur foyer à
  **`(107, 63, -8)`** (01:02:58 et 01:03:19). A6 disait « foyer 109 » par inférence : c'est une
  erreur de coordonnée, sans effet sur M5 (116→108, soit 1 bloc du foyer réel 107).
- **[FAIT]** §8.1, §8.2 et §8.3 du ticket sont remplis : identité serveur 00:14:30 et client
  00:15:01, six `[NET-THREAD]`, six `Ack` client, six lignes d'ordres avec `[INTENT]`, comportement
  et chunk. La langue et le GUI scale du client restent **[INCONNU]**.
- **[FAIT]** Fenêtres réelles après clic : M2 64 s, M3 72 s, M4 77 s, M5 77 s, M6 74 s, M7 74 s ;
  toutes ≥ 60 s. Les totaux M3–M7 incluent la préparation avant clic (respectivement 28, 24, 26,
  61 et 50 s), notée dans §8.4.
- **[FAIT]** Aucun code modifié, aucun commit ; le foyer et les `Ack` sont des lectures de logs et
  de commande, pas des reprises de test.

## Addendum A8 — 2026-12-06 — Corrections après audit 3 : quatre Come, M2 après reset, ancre M7

- **[FAIT]** Le premier passage M4 contient **quatre** `ORDER_COME` avant le propre : 00:42:46,
  00:43:12, 00:44:15 et 00:44:31 ; les `Ack` client correspondants sont les totaux 3, 4, 5 et 6.
  A5 et A7 disaient « trois clics » : correction factuelle. Le Come propre reste l'unique
  `ORDER_COME` de 00:50:18 (total 7).
- **[FAIT]** M2 : le reset de 00:38:04 suit le clic de 00:37:30. Les **64 s** sont donc la durée
  **après reset**, soit **98 s après le clic** ; la transition clic→Follow n'est pas couverte.
  A7 parlait de « 64 s après clic » : correction.
- **[FAIT]** M7 : l'ancre de Wander est la position de départ `(108,63,-8)`, capturée au démarrage
  de la tâche ; la position finale `(105,62,5)` est à **13,4 blocs** de cette ancre, dans le rayon
  16. A6 citait `(109,63,-8)` et 13,6 blocs : c'était une inférence (foyer 107, distinct de
  l'ancre). La conclusion « dans le rayon 16 » reste vraie, mais la coordonnée est corrigée.
- **[FAIT]** Les notes M2/M3 du tableau d'état du ticket portent désormais les `Ack` client totaux
  1 et 2 ; §8.2/§8.3 restent la table canonique. P0.4 reste **PARTIEL** pour la seule capture
  littérale du pied de page, pas pour l'acceptation. Aucun code modifié, aucun commit.

## Addendum A9 — 2026-12-06 — Refus mono-client : OUT_OF_RANGE et COOLDOWN observés, NOT_FOUND perdu

- **[FAIT] `OUT_OF_RANGE`** : téléport joueur à `(160.5, 63.5, -6.5)` à **01:20:40**, alors
  qu'`a87f8c68…` était en Stay ; son dernier point connu (fin de Wander), avant les trois ordres préparatoires, `(105,62,5)`, donne ≈56,7 blocs. À **01:21:16**, le serveur reçoit
  la commande puis écrit `[NET] Ordre refuse (OUT_OF_RANGE) pour Dreeper160` ; aucun `[INTENT]`
  n'est installé à 01:21:16 (les trois `[INTENT]` préparatoires sont antérieurs). Le client écrit `[NET] Ack recu : OUT_OF_RANGE pour a87f8c68… (total 14)`. Le
  pied de page fourni par le testeur est **`Server reply: Follow — too far away`**. Trois ordres
  préparatoires précèdent le refus : Follow 01:19:33 (Ack **11**), Go home 01:20:07 (Ack **12**),
  Stay 01:20:14 (Ack **13**) ; ils expliquent le total 14, ne font pas partie de la mesure et ont pu
  déplacer `a87` avant le téléport. Le point `(105,62,5)` est le dernier point connu (fin de Wander), avant les trois ordres
  préparatoires ; il n'est pas relu à 01:21:16, et la distance ≈56,7 blocs est une estimation, pas
  une mesure au moment du refus.
- **[FAIT] `COOLDOWN`** : téléport à `(118.85, 63.5, -7.4)` à **01:27:26**, puis Follow et Stay
  en moins d'une seconde. Follow est accepté à **01:27:33** : `[INTENT] ORDER_FOLLOW installe a
  113126`, Ack client `OK` total **15**. Stay est refusé à **01:27:34** : `[NET] Ordre refuse
  (COOLDOWN) pour Dreeper160`, aucun second `[INTENT]`, Ack client `COOLDOWN` total **16**. Pied
  de page **fourni par le testeur** : **`Server reply: Stay — wait a moment`** ; les journaux
  prouvent le code, pas le texte GUI. La fenêtre `MIN_INTERVAL_TICKS=20`
  explique le refus du second clic.
- **[NON VÉRIFIÉ] `NOT_FOUND`** : la course a été tentée **après M9**, comme le demande le ticket
  §5.2.3/§7. Elle a été tentée sur `a87` (compagnon **A**) alors que §7 étape 9 prévoyait le
  compagnon **B** (`b2fc4883…`) ; cette déviation est documentée et `b2fc` reste intact. `a87` est
  sélectionné dans la GUI ; la console exécute à **01:52:07**
  `miyabi debug despawn a87f8c68-f3c3-4fa5-8a10-8540801e2046` et écrit `Miyabi Companions : entité
  65 retirée ; profil a87f8c68… en état ADMIN`. Le testeur rapporte : « au moment où le compagnon a
  disparu, la ligne a immédiatement disparu » ; aucun clic n'a pu être envoyé. Journaux : aucun
  `CompanionCommand` à 01:52, aucun `[NET] Ordre refuse (NOT_FOUND)`, aucun `Ack recu : NOT_FOUND`.
  Ce n'est **pas un ÉCHEC** : la course est perdue et le code n'est pas jugé. `b2fc4883…` est
  conservé ; `a87` est `ADMIN` sans claim. Après le despawn, `stats` donne 4 profils, **1
  revendication**, `NONE=1`, `DEATH=2`, `ADMIN=1`.
- **[FAIT] Copies** : `server-fml-refus-old.log` (copie de `fml-server-3.log`) porte les lignes
  36403–36410 (préparation), 36463–36464 (`OUT_OF_RANGE`) et 36503–36506 (`COOLDOWN`) ;
  `client-fml-refus-m9.log` porte les Acks 11–16 (lignes 42921 à 42992). Le manifeste
  `server-t4-t6/backups/p4a-lan-01/logs/PREUVES-REFUS-M9.md` donne la correspondance complète.
- **[FAIT]** Ces observations ne modifient aucun code ; aucun commit, staging, push ou fetch.

## Addendum A10 — 2026-12-06 — M9 : arrêt pendant Follow, redémarrage sans doublon ni reprise

- **[FAIT] Arrêt propre** : `stop` envoyé à **01:31:30** pendant le Follow actif ; le serveur écrit
  `Stopping the server` puis `Stopping server`, sauvegarde les chunks, et le PID 19520 disparaît.
  Aucun crash. Port 25565 fermé.
- **[FAIT] Redémarrage** : même ligne de commande (Java 8, `-Xms6G -Xmx6G`, `nogui`) ; `Done
  (7.139s)!` à **01:36:10**, PID Java 10480, port 25565 en écoute. Reconnexion `Dreeper160` à
  **01:36:52**, identité reçue à **01:36:54** (2 s).
- **[FAIT] Profils et entités** : avant, 4 profils, 2 revendications, `a87` `NONE` entité
  **1328577** à `(116,63,-8)`, `b2fc` `NONE` entité **1332453** à `(109,63,-6)`, `NONE=2`,
  `DEATH=2`, `ADMIN=0`. Après, 4 profils, 2 revendications, `a87` `NONE` entité **65** à
  `(122,63,-4)`, `b2fc` `NONE` entité **59** à `(109,63,-6)`, `NONE=2`, `DEATH=2`, `ADMIN=0`.
  L'`entityId` change au rechargement du monde ; chaque profil garde une seule revendication, sans
  doublon. `debug lifecycle` de `a87` : propriétaire en ligne, entité vivante 65, chunk chargé,
  `GO_HOME` aucun, coordinateur actif, données écrivables.
- **[FAIT] Pas de reprise de Follow** : `grep -c '[INTENT]' latest.log` = **0** après le
  redémarrage ; `a87` reste à `(122,63,-4)` à 01:44:39 et 01:49:29, et ne suit pas le testeur qui
  marche 12–15 blocs (rapport utilisateur) ; `/miyabi debug nearby 32` répond **2** (rapport
  utilisateur).
- **[FAIT] Chunk et anomalies** : reset à **01:43:18**, status à **01:44:28** : `ChunkEvent.Load =
  0 | fenetre 70 s | actif oui`, aucune ligne `[CHUNK]`. Aucune exception `com.miyabi` ; dernier
  crash-report daté du **2026-12-03**, aucun nouveau. M9 est **FAIT**. Le despawn `NOT_FOUND`
  postérieur a passé `a87` `ADMIN` ; les chiffres M9 ci-dessus sont ceux d'avant ce despawn.
- **[FAIT] Copies** : `server-latest-stop-m9.log.gz` (rotation de `latest.log`) porte
  `Stopping the server`/`Stopping server` aux lignes 218–219 et la sauvegarde des chunks à partir
  de la ligne 222 ; `server-latest-m9-notfound.log` porte `Done (7.139s)!` (ligne 13), les profils
  (22–23), le cycle de vie (60–62), le chunk (68) et le despawn (101) ; `client-fml-refus-m9.log`
  porte l'identité de 01:36:54 (ligne 46737).
- **[FAIT]** Aucun code modifié ; aucun commit, staging, push ou fetch.

## Addendum A11 — 2026-12-06 — Point de clôture : PARTIEL (renvoi §9.4)

- **[FAIT] Verdict proposé : PARTIEL** ; détail, preuves, blockers et limites dans
  `TICKET_P4A_LAN_01.md` §9.4. Aucun **ÉCHEC** constaté.
- **[FAIT] État courant** : `a87` est `ADMIN` sans entité ; `b2fc` est `NONE` (entité 59), seul
  compagnon disponible pour les contrôles restants.
- **[FAIT]** Aucun code modifié, aucun test unitaire relancé, aucun commit, staging, push ou fetch.

## Addendum A12 — 2026-12-06 — Captures GUI des six ordres : preuve visuelle levée ; M8 préparé

- **[FAIT] Six captures** : PNG 854×480 pris le 2026-12-06 entre 02:43:48 et 02:44:45, dans
  l'ordre Follow, Stay, Come, Go home, Rest, Wander. Copies `p4a-01-*.png` dans
  `server-t4-t6/backups/p4a-lan-01/gui/`, SHA-256 identiques aux sources ; manifeste
  `gui/PREUVES-GUI.md`.
- **[FAIT] Pieds de page littéraux** (lus sur les captures) :
  - `Server reply: Follow — accepted`
  - `Server reply: Stay — accepted`
  - `Server reply: Come — accepted`
  - `Server reply: Go home — accepted`
  - `Server reply: Rest — accepted`
  - `Server reply: Wander — accepted`

  Chaque capture suit de 1–2 s l'acquittement `Ack recu : OK` côté client (totaux 1 à 6) et
  l'`[INTENT]` serveur correspondant ; détail dans `TICKET_P4A_LAN_01.md` §8.3, deuxième passe.
- **[FAIT] P0.5/P0.10** : la réserve de preuve visuelle est levée. Le verdict reste **PARTIEL**
  pour M8 seul ; `NOT_FOUND` et deux clients restent des limites de couverture.
- **[FAIT] Libellé** : le pied de page relève de P0.5 (six ordres acceptés) et P0.10 (preuves),
  pas de P0.4 (thread, déjà satisfait par les `[NET-THREAD]`). Les mentions « P0.4 » des addenda
  A7/A8 sont historiques et ne sont pas réécrites ; la lecture correcte est « preuve
  d'acceptation/visuelle ».
- **[FAIT] Préflight M8** : `level.dat` donne le spawn `(288,64,-156)` ; le foyer `(107,63,-8)`
  est à ≈234 blocs, donc hors de la zone ±128 blocs maintenue chargée par
  `ChunkProviderServer.unloadChunksIfNotNearSpawn` en 1.7.10. À 02:51:37, `b2fc` est vivant,
  chunk `(7,-1)` chargé, dernière position `(125,63,-6)`, foyer à ≈18 blocs : M8 n'est pas
  encore en place ; il faut reculer à ≈x=280.
- **[PROPOSITION] Contrôle du déchargement** : après la fenêtre M8, `debug chunks reset`, puis
  téléporter le joueur au foyer et lire `[CHUNK]`. Un `load (6,-1)` **après** la fenêtre prouve
  que le chunk était déchargé pendant M8 ; son absence signifie que le `0` de M8 est un faux
  positif. Le chargement de contrôle reste hors fenêtre.
- **[FAIT]** Aucun code modifié ; aucun commit, staging, push ou fetch ; serveur et client laissés
  en marche ; arbre non propre inchangé.

## Addendum A13 — 2026-12-06 — Corrections après audit du tour

- **[FAIT] Renvoi** : la procédure M8 est en `TICKET_P4A_LAN_01.md` **§2.4**, pas §6 (qui traite du
  redémarrage M9).
- **[FAIT] Direction** : depuis x≈125, **s'éloigner vers l'est** jusqu'à x≈280 ; le mot « reculer »
  employé dans A12 était ambigu et faux (le foyer est à x=107). Critère : **foyer-compagnon
  ≥140** (compagnon x≥247), **joueur-compagnon ≤48** (viser ≤16), `Miyabi Companion #59` visible
  et sélectionné dans `M`.
- **[FAIT] Contrôle** : le `load (6,-1)` après la fenêtre prouve l'état **au moment du contrôle**,
  pas pendant toute la fenêtre. La procédure exige désormais 60 s de stabilisation avant le reset,
  le `status` M8 relevé avant le reset, la vérification que le compagnon n'a pas bougé vers le
  foyer, et la lecture des 50 premières lignes. Une absence de `(6,-1)` peut aussi venir d'un
  contrôle raté (téléport refusé, plafond atteint) : dans ce cas, M8 est **NON VÉRIFIÉ**.
- **[FAIT] Délais** : A12 dit « 1–2 s après l'`[INTENT]` » ; c'est faux pour Come (02:44:13 →
  02:44:16, 3 s). Lire **1–2 s après l'`Ack`** et **1–3 s après l'`[INTENT]`**.
- **[FAIT] Plafond** : `MAX_LOG_LINES=50` ; le journal contient exactement 50 lignes, la dernière à
  02:29:55. Le silence `[CHUNK]` après cette heure n'est pas interprétable et ne constitue pas une
  fenêtre M8.
- **[FAIT] Tickets** : `world-p4a-lan/forcedchunks.dat` (22 octets) contient une `TicketList` vide ;
  aucun ticket Forge **persisté** ne retient `(6,-1)`. Un éventuel ticket en mémoire n'est pas
  couvert par ce fichier ; le contrôle tranche.
- **[FAIT] Référence M2** : les lignes `[CHUNK]` de M2 sont dans `fml-server-3.log` ligne 36033 et
  la copie `server-fml-m2.log`, pas dans le `fml-server-latest.log` courant.
- **[FAIT] Notes §8.3** : `a87` est `ADMIN` sans entité, d'où la seule ligne `#59` ; les `Ack` 1–6
  sont post-reconnexion (01:36:52) ; journaux client 46875–46881 et serveur 36385–36402.
- **[FAIT]** Aucun code modifié ; aucun commit, staging, push ou fetch ; `.tmp` supprimé avant la
  clôture.

## Addendum A14 — 2026-12-06 — M8 exécuté : 0 chargement, contrôle `(6,-1)`, verdict OK

- **[FAIT] Mise en place** : compagnon `b2fc…` à `(279, 87, 11)`, chunk `(17, 0)`, foyer
  `(107, 63, -8)` : **174,7 blocs** en 3D (173,0 horizontal) ≥ 140. L'ordre a été accepté ; la
  distance joueur-compagnon exacte n'a pas été relevée, mais l'acceptation prouve **≤ 48**
  (`MAX_COMMAND_DISTANCE`).
- **[FAIT] Préflight** : à 03:33:58, `debug profile` donne `NONE`, entité 59, chunk chargé ;
  `debug lifecycle` à 03:34:04 confirme propriétaire en ligne, entité 59 vivante, chunk
  `lastKnown` chargé, `GO_HOME` aucun. Position stable de 03:33:58 à 03:35:16 (78 s).
- **[FAIT] Mesure** : reset à 03:35:21 ; un seul clic **Go home** à 03:35:43 (`[NET-THREAD]` +
  `[INTENT] ORDER_GO_HOME installe a 260723`, `Ack recu : OK` total 9). `status` à 03:36:55 :
  **0 / 94 s**, soit **72 s après l'ordre** ; position toujours `(279, 87, 11)` à 03:37:02
  (79 s). Un premier `status` à 03:35:51 (8 s après le clic) a été écarté comme trop précoce ;
  la réponse « 60 s immobile » du testeur, arrivée elle aussi avant 60 s réelles, **n'est pas la
  preuve**. La preuve retenue est le `status` de **03:36:55 (72 s)** et **0 ligne `[CHUNK]` de
  03:35:21 à 03:37:20** (97 s après l'ordre en fin de fenêtre). La sauvegarde ServerUtilities de
  03:36:37–47 (`chunk flush`) n'a ajouté aucun `[CHUNK]`.
  Contrôle direct : **0** ligne `[CHUNK]` entre 03:35:21 et 03:37:20 dans
  `fml-server-latest.log` ; la première postérieure est `#1 (6,-1)` à 03:37:26.
- **[FAIT] Contrôle** : reset à 03:37:20, `tp Dreeper160 107 63 -8` à 03:37:26 :
  **`[CHUNK] load #1 dim 0 chunk (6,-1)`** est la première ligne après le reset ; dans la console,
  elle précède le `Teleported`, et dans les deux copies les deux événements sont horodatés
  03:37:26. Puis 188 chargements / 16 s. Le chunk du foyer était donc déchargé au moment du
  contrôle ; son chargement est hors fenêtre M8.
- **[FAIT] Après le départ** : `debug lifecycle` à 03:37:42 : `UNLOAD`, aucune revendication,
  aucune entité, chunk `lastKnown` non chargé, dernière position `(279, 87, 11)`, propriétaire
  en ligne : le compagnon n'a pas rejoint le foyer.
- **[FAIT] Preuves** : copies `server-latest-m8.log`, `server-fml-m8.log`, `client-fml-m8.log`
  dans `server-t4-t6/backups/p4a-lan-01/logs/`, SHA-256 et limites dans `PREUVES-M8.md`.
- **[FAIT] Verdict** : `TICKET_P4A_LAN_01.md` §8.4 et §9.4 passent de **NON VÉRIFIÉ/PARTIEL**
  à **FAIT/OK**. Réserves : le contrôle prouve l'état au moment du contrôle, pas pendant toute
  la fenêtre ; la distance joueur-compagnon exacte et le pied de page M8 n'ont pas été
  transcrits ; le garde ne journalise pas, l'exécution de la tâche est inférée de l'absence de
  déplacement et de chargement. `NOT_FOUND` et deux clients restent des limites de couverture,
  pas des blockers.
- **[FAIT]** Aucun code modifié ; aucun commit, staging, push ou fetch ; serveur et client
  laissés en marche ; `.tmp` absent.

## Addendum A15 — 2026-12-06 — Arrêt du serveur après clôture

- **[DÉCISION]** Demande utilisateur : « coupe le serveur on reprendra plus tard ».
- **[FAIT] Arrêt** : commande console `stop` à **03:57:51** ; `Stopping the server` et
  `Stopping server` (`latest.log` 275–276) ; sauvegarde des joueurs et des mondes ;
  `FMLServerStoppedEvent` jusqu'à 03:57:58 ; session PTY terminée avec **exitCode 0**
  (transcript console ; preuve durable : PID absent, port libre, copie ci-dessous).
- **[FAIT] Vérifications** : PID **10480 absent** (wrapper 17336 absent) ; aucun socket
  **LISTENING** sur **25565** ; au moment du contrôle, seules des connexions `TIME_WAIT` côté
  client, depuis expirées (aucune connexion 25565). Aucune **exception** `com.miyabi` après
  `Stopping the server` ; les événements Forge normaux `FMLServerStoppingEvent`,
  `FMLModIdMappingEvent` et `FMLServerStoppedEvent` sont reçus par `miyabicompanions`
  (03:57:51–58), sans erreur. Aucune exception horodatée pendant l'arrêt ; seule une ligne
  **DEBUG** EndlessIDs à 03:57:58 dit « not explicitly an error ». Les `ClassNotFoundException` /
  `LoaderException` GalaxySpace/MoreFunQuicksand/Galacticraft du journal FML datent du
  **démarrage** (01:33–01:35), pas de l'arrêt.
- **[FAIT] Sauvegardes** : `latest.log` 277 (`Saving players`), 278 (`Saving worlds`),
  **279–332 : 54** lignes `Saving chunks for level`. Copie figée
  `server-t4-t6/backups/p4a-lan-01/logs/server-latest-stop-0357.log` (58 lignes), SHA-256
  `3909b6033bd6592c05bf9f43eb7909b4263ef9115524c4e874c4a5b91514cb72`.
  `data/miyabi_companions.dat` : gzip valide, **583 o** (1677 o décompressés), **4 profils**
  (dont `a87f8c68…` et `b2fc4883…`), dernière écriture **03:37:32** — aucun changement après.
- **[FAIT] Conséquence** : session `Dreeper160` terminée ; le client GTNH s'est fermé après
  l'arrêt (journal client jusqu'à 03:58:03), sans que l'agent le ferme ; aucune ligne
  `lost connection` côté serveur (l'arrêt ferme la session avant). `PrismLauncher` reste ouvert
  (PID 18768). La reprise n'est pas exécutée ici (redémarrage ultérieur à autoriser).
- **[FAIT] Réserve** : `session.lock` (8 o) n'a pas été réécrit (mtime 01:36:05) ; aucun
  processus serveur ne le détient. À vérifier au prochain démarrage si le monde se prétend déjà
  utilisé ; ce n'est pas une corruption observée.
- **[FAIT]** Aucun code modifié ; aucun commit, staging, push ou fetch ; la sonde temporaire et
  l'arbre non propre restent inchangés.

## Addendum A16 — 2026-12-06 — Checklist de reprise préparée, sans rien lancer

- **[DÉCISION]** Demande utilisateur : « Prépare une courte checklist de reprise pour
  P4A-LAN-01 (session.lock, 4 profils, état des compagnons) et propose les suites les plus
  utiles pour la prochaine session, sans rien lancer. »
- **[FAIT] Livrable** : `CHECKLIST_REPRISE_P4A_LAN_01.md` — état figé, contrôles avant
  démarrage (`session.lock`, `.dat`, configuration/jars), contrôles après démarrage
  (`debug stats` / `debug profiles`), état attendu des compagnons (`a87` **ADMIN**,
  `b2fc` **UNLOAD**, 2 **DEATH**) et suites classées. La checklist est la source de référence
  pour les valeurs ; cet addendum en résume les preuves.
- **[FAIT] Contrôles en lecture seule** : aucun `java.exe` ; aucune écoute sur 25565 ;
  `session.lock` **8 o**, mtime **01:36:05** ; `.dat` **583 o**, SHA-256
  `d4789015c8d906aee0cfb4b5adbf99f96d228aeea8ff4fbd2aa362d1e6e39d80`, mtime **03:37:32**,
  gzip valide ; `server.properties` (`world-p4a-lan`, 25565, `online-mode=false`) ;
  `S:ownerOfflinePolicy=STAY` ; un seul jar serveur `d80ddc43…`. **Aucun serveur, client,
  monde ni build lancé.**
- **[FAIT] Interprétation** : les 4 profils viennent de A15 ; `a87` **ADMIN** du despawn de
  01:52:07 (A9) ; les deux **DEATH** du `debug profiles` de 01:53:06 ; `b2fc` **UNLOAD** du relevé
  de 03:37:42. Le SHA du `.dat` est nouveau. `b2fc` reste `UNLOAD` tant que le chunk `(17,0)`
  n'est pas chargé ; `a87` est terminal `ADMIN`. Aucun test de reprise n'a été exécuté ; le
  chemin de recréation de `b2fc` après redémarrage reste une **[HYPOTHÈSE]**. Détail des
  contrôles dans `CHECKLIST_REPRISE_P4A_LAN_01.md`.
- **[PROPOSITION] Suites proposées** : reprise de contrôle ; décision sur la sonde temporaire ;
  fermeture de `NOT_FOUND` par harnais ; campagne deux clients/4b ; finitions M8 optionnelles ;
  décision configuration/monde. Aucune n'est engagée.
- **[FAIT] Git** : branche `master`, HEAD `34e5d3c` ; arbre non propre avant et après :
  `RAPPORT.md` modifié ; `TICKET_P4A_LAN_01.md`, `CHECKLIST_REPRISE_P4A_LAN_01.md` et
  `src/main/java/com/miyabi/companions/lifecycle/ChunkLoadProbe.java` non suivis ;
  `CommandMiyabi.java` et `CompanionLifecycleHandler.java` modifiés par la sonde antérieure.
  Aucun commit, staging, push ou fetch ; état distant **[INCONNU]**.
- **[FAIT]** Aucun code modifié **par cette préparation** ; l'arbre reste non propre
  (sonde temporaire). Le verdict P4A-LAN-01 reste **OK** avec les mêmes limites.

## Addendum A17 — 2026-12-06 — Dossier de décision de clôture 4a préparé

- **[DÉCISION]** Demande utilisateur : « Prépare la décision de clôture de la phase 4a : liste
  les limites à accepter et le plan de retrait de la sonde avec remise en état de la
  configuration, sans rien exécuter pour l'instant. »
- **[FAIT] Livrable** : `P4A_CLOTURE.md` — décision proposée (confirmation de A11 + levée de la
  dérogation LAN mono-client), limites **L1–L9**, plan de retrait de la sonde en huit étapes
  (P0–P8), choix de jar **J1/J2**, restauration `world-p3-10` / `GO_HOME` et retour arrière.
- **[FAIT] Constat historique** : **A11** (2026-12-03, commit `69d3250`) a **déjà clos 4a avec
  dérogations** ; le volet **LAN** y était une dérogation **à prononcer**. `P4A-LAN-01` couvre ce
  volet pour un **serveur dédié mono-joueur**. La décision proposée est donc une **confirmation**
  avec acceptation des limites, pas une réouverture.
- **[FAIT] Limites listées** : `NOT_FOUND` non vérifié ; deux clients/`NOT_OWNER`/4b N/A par
  dérogation ; interprétation LAN mono-client (§0.3) ; GUI validée à ≤16 blocs ; preuve chunk
  datée par une sonde temporaire ; un seul cycle de redémarrage ; aucune mesure de performance ;
  M8 prouvé au contrôle ; latence/pertes d'un vrai réseau non mesurées. `b2fc` reste `UNLOAD`
  sans perte, recréation après redémarrage non observée.
- **[FAIT] Vérifications en lecture seule** : `git diff 65cdf6d 34e5d3c` ne change que
  `RAPPORT.md` et `TEST_PROTOCOL_P4A_05.md` (code identique) ; `build/libs/miyabicompanions-65cdf6d.jar`
  = **197 888 o**, SHA `8b9d740c45278667375e6a475f2d73f50ccc3a97c0264f753e9da51205ae0e20`,
  **0** `ChunkLoadProbe` ; configuration actuelle `world-p4a-lan` / `STAY`, sauvegardes `.orig`
  `world-p3-10` / `GO_HOME`.
- **[PROPOSITION] Décisions attendues** : D1 clôture + L1–L9 ; D2 LAN mono-client ; D3 jar J1
  (recommandé) ou J2 ; D4 périmètre serveur ; D5 instance client ; D6 Git (non suivis par défaut).
- **[FAIT] Aucune exécution** : aucun serveur, client, monde ni build lancé ; aucun code,
  configuration ou monde modifié. Git : `master`, HEAD `34e5d3c` ; `RAPPORT.md` modifié ;
  `P4A_CLOTURE.md`, `TICKET_P4A_LAN_01.md`, `CHECKLIST_REPRISE_P4A_LAN_01.md` et
  `ChunkLoadProbe.java` non suivis ; `CommandMiyabi.java` et `CompanionLifecycleHandler.java`
  modifiés par la sonde antérieure ; jar serveur `d80ddc43…`. Aucun commit, staging, push ou
  fetch ; état distant **[INCONNU]**.

## Addendum A18 — 2026-12-06 — Clôture de la phase 4a signée : L1–L9 acceptées

- **[DÉCISION]** Utilisateur, 2026-12-06 : « Cloturons cxette paertie en acceptant les limites
  eventuelles. » Interprétation retenue : **option A** de `P4A_CLOTURE.md` §3.1 ; D1 et D2 sont
  décidées, **D3–D5 ne sont pas autorisées** par ce message.
- **[FAIT] Décision** : la clôture **A11** du 2026-12-03 est confirmée ; le **volet LAN** est
  couvert pour un **serveur dédié mono-joueur** (`P4A-LAN-01`, verdict OK) ; les limites
  **L1–L9** sont acceptées comme limites de couverture ; la **4b n'est pas ouverte**.
- **[FAIT] Détail des limites acceptées** : `NOT_FOUND` non vérifié ; deux clients/`NOT_OWNER`/4b
  N/A ; LAN mono-client ; GUI à ≤16 blocs ; sonde temporaire ; un seul cycle de redémarrage ;
  aucune mesure de performance ; M8 prouvé au contrôle ; latence/pertes non mesurées.
- **[FAIT] Documents mis à jour** : `P4A_CLOTURE.md` (statut, §0, §3, §4, §8, §10),
  `TICKET_P4A_LAN_01.md` (§9.3 et §9.4) et cet addendum ; index `INT-20261205-08` passé à
  « addenda A12–A18 ».
- **[FAIT] Aucune exécution** : aucun serveur, client, monde ni build lancé ; aucun code,
  configuration ou monde modifié. La sonde est **toujours** dans `src/` et dans le jar
  `d80ddc43…` ; `level-name=world-p4a-lan` et `S:ownerOfflinePolicy=STAY` restent en place.
- **[FAIT] Git** : `master`, HEAD `34e5d3c` ; `RAPPORT.md` modifié ; `P4A_CLOTURE.md`,
  `TICKET_P4A_LAN_01.md`, `CHECKLIST_REPRISE_P4A_LAN_01.md` et `ChunkLoadProbe.java` non suivis ;
  `CommandMiyabi.java` et `CompanionLifecycleHandler.java` modifiés par la sonde antérieure.
  Aucun commit, staging, push ou fetch ; état distant **[INCONNU]**.
- **[PROPOSITION] Reste à faire, non autorisé** : D3 (jar **J1** recommandé), D4 (serveur),
  D5 (client), archivage de la sonde, restauration `world-p3-10` / `GO_HOME`. Aucune n'est
  engagée par la clôture.

---

---

# INT-20261203-07 — P4a-05 : protocole armé, cas 00 exécuté, session de jeu non conduite

## Périmètre de revue

- **[DÉCISION]** Demande utilisateur du 2026-12-03 : « Exécute le protocole P4A-05 en session solo avec le jar courant, remplis la fiche §9 et dis-moi ce qui reste non vérifié. Dis-moi d'abord ce qu'il faut lancer sur mon poste. »
- **[FAIT]** Livré : build propre sur `90204cc`, jar daté et empreinté, cas **P4A-05-00** exécuté et consigné **OK**, fiche §9.1 renseignée pour les **neuf champs sur seize** vérifiables sans jouer, procédure de lancement §2.4, cette entrée.
- **[FAIT]** Non livré : la session de jeu elle-même. Aucun cas P4A-05-01 à -10 n'a été exécuté. Motif en §F : elle exige un joueur aux commandes.
- **[FAIT]** Hors périmètre respecté : aucun lancement de client, monde ou serveur ; aucune installation dans Prism ; aucune modification du dossier de l'instance ; aucun commit, push ni fetch.
- **[FAIT]** Revue demandée : la fiche §9 distingue-t-elle clairement le prouvé du non vérifié, et les instructions de lancement sont-elles exécutables telles quelles ?

## A. Informations générales

- **[FAIT]** Date : 2026-12-03, build à 18:31 (Git Bash, Windows). Agent : Freebuff (Buffy).
- **[FAIT]** Branche `master`, HEAD `90204ccd3e1501d4a57d2a33dbaac42197225ea9`, arbre propre avant l'intervention.
- **[FAIT]** Environnement cible : Minecraft 1.7.10, Forge 10.13.4.1614, GTNH 2.9.2, Temurin 8.0.512, bytecode 52. Aucune version ni dépendance modifiée.
- **[FAIT]** Instance repérée en lecture seule : `%APPDATA%\PrismLauncher\instances\GT New Horizons 2.9.2\.minecraft\mods` existe (249 fichiers). Aucun fichier y a été ajouté, retiré ou ouvert.

## B. Résumé des travaux

- **[FAIT] 1. Build propre** : `./gradlew build --offline` sur arbre propre → `BUILD SUCCESSFUL` (21 s), **274 tests, 31 suites, 0 échec, 0 erreur, 0 ignoré**. Le jar produit est `build/libs/miyabicompanions-90204cc.jar` ; le précédent (`…7c702b4-master+7c702b4315-dirty.jar`) datait d'un arbre modifié et ne correspondait plus au HEAD.
- **[FAIT] 2. Empreinte** : 189 800 octets, SHA-256 `c14f7fd9ec3e571747003b20b28c542736459dd942b223ef007840d63cba45c4`, 135 entrées, bytecode **52** vérifié sur `GuiCompanionOrders` et `NearestCompanion`.
- **[FAIT] 3. Cas P4A-05-00** : seul cas du protocole exécutable sans lancer le jeu. Consigné **OK** dans §9.2 avec commandes, sorties et horodatage.
- **[FAIT] 4. Fiche §9.1** : renseignée pour branche, HEAD, état de l'arbre, nom du jar, SHA-256, bytecode, versions documentées et mode ; les sept champs qui dépendent de la session (testeur, monde, langue, GUI scale, résolution, nombre de compagnons, second compte) restent marqués **à remplir**.
- **[FAIT] 5. Procédure §2.4** : ajoutée au protocole — empreinte, copie d'instance, ajout du jar, sauvegarde du monde, lancement, déroulé.

## C. Modifications du code

- **[FAIT] Aucun fichier de `src/`** modifié : ni production, ni test.
- **[FAIT] `TEST_PROTOCOL_P4A_05.md`** : §2.4 nouvelle (procédure de lancement), §9.1 renseignée, ligne P4A-05-00 de §9.2 passée à **OK** avec ses preuves.
- **[FAIT] `RAPPORT.md`** : cette entrée, index mis à jour, archivage de `INT-20261203-01` vers `reports/INT-20261203-01.md`.

## D. Architecture et sécurité

- **[FAIT]** Aucune règle d'architecture touchée : le protocole n'exécute aucun code du mod.
- **[FAIT]** Aucune opération sur l'instance Prism : seuls deux noms de dossiers ont été lus pour rendre la procédure exacte. Aucune sauvegarde, aucun log, aucune configuration ouverte.
- **[FAIT]** Aucun lancement de client, de monde ou de serveur, aucune acceptation d'EULA, aucun déploiement.

## E. Tests et vérifications

| Commande | Résultat | Prouve | Ne prouve pas |
|---|---|---|---|
| `git status --short` | aucune sortie | arbre propre avant build | — |
| `./gradlew build --offline` | `BUILD SUCCESSFUL` (21 s), exit 0 | compilation, checkstyle, 274 tests, assemblage | tout comportement en jeu |
| comptage des XML de tests | 274 / 31 suites / 0/0/0 | non-régression sur l'arbre `90204cc` | aucune classe cliente testée |
| `sha256sum` sur le jar | `c14f7fd9…` | identité exacte du fichier à installer | que ce fichier charge dans Forge |
| `javap -verbose` | `major version: 52` sur deux classes | bytecode Java 8 | exécution sous Java 8 réel |
| `unzip -l` | 135 entrées, 189 800 o | jar complet et non tronqué | contenu fonctionnel |
| `test -d` sur l'instance | `.minecraft/mods` existe, 249 fichiers | la procédure §2.4 vise le bon dossier | que le jar y soit installé (non fait) |

## F. Problèmes et limites

- **[FAIT] La session de jeu n'a pas été exécutée et ne peut pas l'être par l'agent.** Les cas P4A-05-01 à -10 demandent de cliquer dans une interface, de lire des textes affichés et de déplacer un personnage ; cela suppose un joueur. Piloter la souris et le clavier de l'utilisateur est exclu par les règles du poste, et aucun rendu de jeu n'est observable depuis l'agent.
- **[FAIT]** En conséquence, la fiche §9.2 ne contient qu'une ligne remplie (P4A-05-00) ; les dix autres sont **non vérifiées**, pas « à faire par l'agent ».
- **[HYPOTHÈSE]** L'instance `GT New Horizons 2.9.2` présente sur le poste est bien celle visée par le protocole ; non confirmé par l'utilisateur.
- **[INCONNU]** Le jar n'a pas été chargé : on ne sait pas s'il apparaît dans la liste des mods, ni si Forge le refuse (signature, `mcmod.info`).
- **[INCONNU]** Deux cas restent conditionnés à un second compte (P4A-05-07 partiellement, P4A-05-10) et un autre à une perte d'acquittement (P4A-05-06, N/A par défaut).

## G. Git

- **[FAIT]** Avant : `master`, HEAD `90204cc`, arbre propre, `origin/master` = `90204cc`.
- **[FAIT]** Après cette intervention, **non commité** : `RAPPORT.md` modifié, `TEST_PROTOCOL_P4A_05.md` modifié, `reports/INT-20261203-01.md` nouveau. Aucun commit, staging, push, fetch, pull, merge ou rebase dans cette intervention.
- **[INCONNU]** État réel du distant : non revérifié par `fetch`.

## H. Revue externe ou décision de l'utilisateur

- **[FAIT]** Aucune revue externe sollicitée ni reçue.
- **[DÉCISION]** L'utilisateur a demandé l'exécution ; l'agent a livré tout ce qui précède la session et **demande explicitement** la conduite de celle-ci par l'utilisateur, ou son accord pour l'assister pas à pas pendant qu'il joue.
- **[PROPOSITION]** Commiter `RAPPORT.md`, `TEST_PROTOCOL_P4A_05.md` et l'archivage après relecture ; remplir §9.2 au fil des observations transmises.

## Addendum A1 — 2026-12-03 — Audit du tour : un ancien jar occupait déjà l'instance

- **[FAIT] Constat manqué avant l'audit** : `%APPDATA%\PrismLauncher\instances\GT New Horizons 2.9.2\.minecraft\mods` contient déjà **`miyabicompanions-p3-10.jar`** — un seul fichier `miyabicompanions*`, mais un build antérieur (`p3-10`), pas celui du protocole. Le §2.4 initial se contentait de « vérifier qu'aucune autre version n'est présente », sans dire de la retirer.
- **[FAIT] Conséquence** : suivie à la lettre, la procédure aurait laissé **deux jars de même `modid`** dans `mods/` — résultats non concluants pour les cas P4A-05-01 à -10, même avec un code correct. C'est le faux négatif que le protocole doit éviter.
- **[FAIT] Correction du §2.4** : l'étape 3 devient « retirer l'ancien jar, puis ajouter le nouveau », dans la **copie** d'instance, avec vérification qu'il ne reste qu'un seul fichier `miyabicompanions*`. Le jar d'origine n'a **pas** été touché : l'instance n'est pas modifiée par l'agent.
- **[FAIT] Empreintes divergentes** : l'en-tête du protocole citait encore le jar `7c702b4` (SHA-256 `2059c875…`) alors que §2.4 et §9.1 citent `90204cc` (`c14f7fd9…`) ; le cas 00 renvoyait à `INT-20261203-05` §E. En-tête et cas 00 renvoient désormais au **§9.1**, seule source du nom, de la taille et du SHA-256.
- **[FAIT] `§9.1`** : la ligne « arbre propre » précise « au moment du build », l'arbre étant modifié ensuite par la documentation de cette entrée.
- **[FAIT] Aucune écriture dans l'instance** : lecture d'une liste de fichiers (`ls | grep -i miyabi`) uniquement. Aucun lancement, aucune EULA, aucun serveur.
- **[FAIT] Git** : toujours aucun commit ni push dans cette intervention ; trois chemins modifiés/nouveaux (`RAPPORT.md`, `TEST_PROTOCOL_P4A_05.md`, `reports/INT-20261203-01.md`).

## Addendum A2 — 2026-12-03 — Second audit : la session n'aurait pas pu démarrer

- **[FAIT] Constat** : le protocole supposait des compagnons déjà présents et une commande accessible, sans jamais dire comment les obtenir. Vérifié dans le code : `/miyabi` exige **le niveau de permission 2** (`CommandMiyabi.getRequiredPermissionLevel`, l.127-130), la sous-commande est `/miyabi spawn [joueur]`, et la touche par défaut est `Keyboard.KEY_M` (`CompanionKeyHandler`, l.30-33). Un monde solo neuf sans triches refuse la commande, et rien ne demandait de vérifier que le mod est chargé ni que `M` n'est pas déjà pris par GTNH.
- **[FAIT] Deuxième piège** : `build/libs/` contient `miyabicompanions-90204cc.jar` (réobfusqué) **et** `miyabicompanions-90204cc-dev.jar` (noms MCP, non réobfusqué). Le second casse au chargement ; le protocole ne le signalait pas.
- **[FAIT] Correction** : ajout d'un **§2.5 « Préparer la session »** (cinq étapes : bon jar, chargement vérifié, touche, permission 2, `/miyabi spawn` × `visibleRows + 1`).
- **[FAIT] Correction de forme** : le §D de cette entrée affirmait « seuls deux noms de dossiers ont été lus » ; c'est inexact — un `test -d` sur deux sous-dossiers **et** un `ls | grep -i miyabi` filtré ont été exécutés. C'est la formulation d'A1 (« lecture d'une liste de fichiers ») qui décrit les faits ; §D reste tel quel (entrée non commitée, mais déjà écrite) et cet addendum fait foi sur ce point.
- **[FAIT]** Aucun fichier de `src/` touché, aucun test lancé à nouveau (aucun code modifié), aucun commit ni push.
- **[INCONNU]** La liste des touches occupées par GTNH n'est pas connue : le protocole demande de constater, pas de supposer.

## Addendum A3 — 2026-12-03 — Troisième audit : trois formulations surévaluées

- **[FAIT]** Trois affirmations du protocole n'étaient pas soutenues et sont corrigées :
  - le `-dev.jar` était dit « casse au chargement » — non testé ; il est maintenant décrit comme prévu pour `runClient`, à ne pas installer, sans prétendre connaître son mode d'échec ;
  - « sans OP, les cas 08 et 09 sont bloqués » était faux : `/miyabi spawn` exige aussi le niveau 2, donc **tous** les cas en jeu sont bloqués ;
  - §2.1 proposait `sha256sum build/libs/miyabicompanions-*.jar`, qui produit **deux** empreintes (release et dev) ; le nom exact est désormais écrit, et l'archive à décompresser aussi.
- **[FAIT]** §2.4 étape 1 ne répète plus le SHA-256 : elle renvoie au §9.1, conformément à l'en-tête qui promet une source unique.
- **[FAIT]** Aucun code modifié, aucun test relancé, aucun commit ni push. Les trois audits de ce tour n'ont produit que des corrections documentaires ; le vivier identifié (fusion de §4 et §9.2 dans §5) reste une [PROPOSITION].

## Addendum A4 — 2026-12-03 — Instance de test préparée pour la session

- **[DÉCISION]** Demande utilisateur du 2026-12-03 : « tu peux préparer ma session si oui fait le ».
- **[FAIT] Instance créée** : `%APPDATA%\PrismLauncher\instances\GTNH P4A-05`, copie de `GT New Horizons 2.9.2` par `robocopy /E /MT:8` — code 1, **0 erreur**, **1 175 Mo**, **249** fichiers dans `mods/` de part et d'autre, `instance.cfg` (renommé `name=GTNH P4A-05`), `mmc-pack.json` et `gtnh_icon.png` présents.
- **[FAIT] Échange de jar dans la copie seulement** : `miyabicompanions-p3-10.jar` retiré, `miyabicompanions-90204cc.jar` ajouté (189 800 o, SHA-256 `c14f7fd9…`) — seul fichier `miyabi*` du dossier. Contrôle inverse : l'instance d'origine contient toujours `p3-10` **et** aucun `90204cc`.
- **[FAIT] Relevés sur disque** : Forge `10.13.4.1614` et LWJGL `2.9.4-nightly-20150209` (`mmc-pack.json`), JVM `Temurin 8.0.512.9` (`JavaPath`), mémoire 2 048–6 144 Mo, `guiScale:2`, `lang:en_US`, `fullscreen:false`, `overrideWidth/Height:0`.
- **[FAIT] Prérequis de commande** : `allowCommands = 1` sur les trois mondes copiés (`New World`, `test phase 2`, `test phase 2(2)`), lu dans `level.dat` (décompression gzip, recherche de la balise `allowCommands`). Le niveau de permission 2 exigé par `/miyabi` devrait donc être disponible.
- **[FAIT] Conflit de touche** : `options.txt` contient 280 lignes `key_` et **aucune** n'utilise `key.keyboard.m` ; le libellé anglais à chercher est « Open companion orders » (`en_US.lang`).
- **[FAIT] `TEST_PROTOCOL_P4A_05.md` §9.1** renseigné avec ces valeurs (instance, langue, GUI scale, Forge/JVM, note sur HEAD `33fceec`). Aucun cas §9.2 n'est renseigné : rien n'a été observé en jeu.
- **[INCONNU]** Le chargement du jar n'est pas observé ; deux `java.exe` tournaient pendant la copie (identité non établie) — la copie est complète, mais un fichier réécrit pendant l'écriture ne serait pas à jour.
- **[FAIT]** Aucun lancement de client, de monde ou de serveur, aucune EULA, aucune écriture dans l'instance d'origine, aucun fichier de `src/` touché, aucun test relancé.
- **[HYPOTHÈSE]** `robocopy` préserve les fichiers sans recompresser ni réécrire les mondes : la copie est fidèle octet pour octet, ce que les 249/249 et l'absence d'erreur soutiennent sans le prouver fichier par fichier.

## Addendum A5 — 2026-12-03 — Crash `FMLServerStoppedEvent`, vitesse de suivi, jar corrigé installé et relancé

- **[DÉCISION]** Demandes utilisateur successives du 2026-12-03 : « est-ce que tu peux lancer mon instance et me dire quoi faire » ; après le crash, « corriger, reconstruire, réinstaller dans la copie et relancer » ; après le signalement de vitesse, « installe le nouveau jar dans l'instance GTNH P4A-05 et relance-la… mets aussi à jour le §9.1 et le §9.3 » ; enfin « ajoute l'addendum A5… puis commit le correctif et le protocole sans pousser ».
- **[FAIT] Crash du 2026-12-03 à 19:27:49** : au démarrage du client (`Description: Initializing game`), `IllegalArgumentException: Method public void com.miyabi.companions.network.CommandQuotaHandler.onServerStopped(cpw.mods.fml.common.event.FMLServerStoppedEvent) has @SubscribeEvent annotation, but takes a argument that is not an Event class`, levée par `EventBus.register` ; pile `CommandQuotaHandler.register(:39)` → `CommonProxy.init(:91)` → `MiyabiCompanions.init(:40)`. Rapport `crash-reports/crash-2026-12-03_19.27.49-client.txt` conservé tel quel. Le code fautif vient de `9bf1138` (P4a-01) et n'existe pas dans `p3-10`.
- **[FAIT] Cause** : `FMLServerStoppedEvent` est un événement de cycle de vie FML, traité par `@Mod.EventHandler` ; le bus `@SubscribeEvent` refuse tout argument qui n'est pas une classe d'événement.
- **[FAIT] Correctif (3 fichiers)** : `CommandQuotaHandler.onServerStopped(FMLServerStoppedEvent)` devient `onServerStopped()` sans paramètre ; `MiyabiCompanions.serverStopped(FMLServerStoppedEvent)`, annotée `@Mod.EventHandler`, délègue à `proxy.serverStopped(event)` ; `CommonProxy.serverStopped(FMLServerStoppedEvent)` appelle `CommandQuotaHandler.onServerStopped()`. `BUILD SUCCESSFUL` (44 s), **274 tests, 31 suites, 0 échec** ; jar **189 948 octets**, SHA-256 `e4718a247377f77850cefe1181551b9770b8f0db8ef0f40d36509fa26d387b28`, bytecode 52 ; installé à 19:32, relance à 19:34 : `I am MiyabiCompanions at version 4d83388-master+4d8338833f-dirty` à 19:36:23, aucun écran d'erreur d'initialisation.
- **[FAIT] Anomalie de vitesse** : à l'ordre « Suivre » donné depuis la GUI, le compagnon se déplace très vite, « comme s'il se téléportait presque » ; l'acquittement est `OK`. Cause : `EntityCompanion extends EntityCreature` et **aucune** classe de la hiérarchie ne fixe `SharedMonsterAttributes.movementSpeed`, resté au défaut **0,7** ; `EntityMoveHelper` multiplie la vitesse demandée par la tâche (1,0) par cet attribut, puis `Entity.moveFlying` re-multiplie la direction par la même valeur, d'où `v ≈ 44 × attr²` blocs/s, soit **~21,6 blocs/s**. Modèle contrôlé sur les vitesses joueur : marche (0,1) → 4,4 ; sprint (0,13) → 5,7.
- **[FAIT] Correctif de vitesse** : `EntityCompanion.MOVE_SPEED = 0.35D` (~5,4 blocs/s, entre la marche et le sprint), écrit par un point unique `applyMoveSpeed()` appelé par `applyEntityAttributes()` (construction) **et** en fin de `readEntityFromNBT` — `EntityLivingBase` sauvegarde et restaure tous les attributs, donc un compagnon déjà enregistré serait revenu à 0,7. Deux commentaires faux corrigés au passage : `EntityAIGoToPoint` (« 600 ticks (10 s) » → 30 s) et `BehaviorExecutor.WALK_SPEED` (1,0 est un multiplicateur neutre, pas une vitesse). Nouveau `CompanionMovementSpeedTest` (2 tests : valeur à la construction, réapplication après lecture NBT).
- **[FAIT] Build final** : `BUILD SUCCESSFUL` (22 s), **276 tests, 32 suites, 0 échec, 0 erreur** ; jar `miyabicompanions-4d83388-master+4d8338833f-dirty.jar`, **190 188 octets**, SHA-256 `4ae23e8db53e99d0c493bf500d96e9ba0e61181a097fccae5f2ad372594c6d66`, bytecode 52 ; `javap` sur le jar `-dev` : `ldc2_w 0.35d` → `setBaseValue` dans `applyEntityAttributes` **et** dans `readEntityFromNBT` (noms SRG sur le jar réobfusqué).
- **[FAIT] Installation et relance** : ancien jar retiré, nouveau copié le 2026-12-03 à **20:32** dans `%APPDATA%\PrismLauncher\instances\GTNH P4A-05\.minecraft\mods\` — un seul fichier `miyabi*`, SHA-256 identique à celui de `build/libs/`. Relance par `prismlauncher.exe --launch "GTNH P4A-05"` (Prism déjà ouvert) : client **PID 15664**, monde chargé à **20:38:36**, mod présent dans la liste des 326 mods, aucun `displayInitErrorScreen`, aucune exception `com.miyabi`, aucun nouveau rapport de crash.
- **[FAIT] Protocole P4A-05** : §9.1 mis à jour (session ouverte à 19:24:44, relances de 19:34 et 20:32, jar installé et sa taille, SHA-256, bytecode, HEAD `4d83388`, arbre sale, langue confirmée, 2 compagnons) ; §9.3 complété de deux lignes (crash du 19:27:49 ; anomalie de vitesse, avec les empreintes des deux builds).
- **[FAIT] Hors demande stricte, pour lever une contradiction** : en-tête du protocole (« aucun fichier de `src/` n'a changé depuis `751d6a0` », devenu faux), seconde ligne `P4A-05-00` datée 20:26 sans toucher celle de 18:31, `P4A-05-04` en **PARTIEL** d'après les journaux, et §2.1/§2.4/§2.5 qui renvoient désormais au §9.1 — l'ancienne commande `sha256sum build/libs/miyabicompanions-90204cc.jar` **réussissait encore** (ce fichier restait dans `build/libs/`) et validait donc un jar périmé.
- **[FAIT] Observation en jeu** : le 2026-12-03, après les ordres de 20:40:28 et 20:40:37, l'utilisateur confirme que « le correctif de vitesse marche ». C'est une **observation visuelle** du testeur, pas une mesure : aucune vitesse en blocs/s n'est relevée, et les seuils (démarrage 6 blocs, arrêt 3, abandon 48) ne sont pas instrumentés.
- **[INCONNU]** Aucun test en serveur dédié ; l'identité *runtime* du build n'est pas démontrable autrement que par le SHA du fichier, l'unicité du jar et le chargement FML (nom de fichier et chaîne de version identiques entre les deux builds) ; sur les deux ordres acquittés, l'origine (compagnon existant ou `/miyabi spawn` neuf) n'est pas établie par les journaux.
- **[FAIT] Git** : commit `00a239b` (2026-12-03) — 9 fichiers, 208 insertions, 32 suppressions : correctif (6 fichiers de `src/` et 1 test), protocole et cet addendum —, **sans push**. `origin/master` n'est pas revérifié (pas de `fetch`).

## Addendum A6 — 2026-12-03 — Push des cinq commits sur `origin/master`

- **[DÉCISION]** Demande utilisateur du 2026-12-03 : « Pousse les cinq commits de master sur origin/master et indique l'état Git après le push. » Le reflog distant `origin/master` porte de nombreuses transitions le même jour (dont `a068fe3 → 90204cc`, `90204cc → 33fceec`, puis `33fceec → 32a3175` à 21:00:20, la dernière entrée) : c'est le seul push de ce tour.
- **[FAIT] Push** : `git push origin master` → `33fceec..32a3175  master -> master`, code de sortie **0**, distant `https://github.com/Dreeper160/MOD-MIYABI.git`, à **21:00:20** (entrée `update by push` du reflog distant `origin/master`, horodatage `1796328020 +0100`).
- **[FAIT] Contenu poussé**, cinq commits en **avance simple** (fast-forward, aucune réécriture) : `4d83388` §9.1 renseigné depuis l'instance ; `00a239b` correctif de vitesse et du crash, protocole et A5 ; `477be1e` code de référence et §9.1 alignés ; `f32f0a2` fiche §9 (testeur, clôture partielle) ; `32a3175` §9.3/§9.1 sans affirmation périmée.
- **[FAIT] Vérification indépendante du distant** : `git ls-remote origin refs/heads/master` → `32a3175cbf26418d3b8ba74949b52b8bcba04480` ; `git status -sb` → `## master...origin/master` sans divergence, `git rev-list --left-right --count origin/master...HEAD` → `0  0`, arbre propre **à cet instant, avant la rédaction du présent addendum**.
- **[FAIT] A5 corrigé par addendum** : sa puce Git dit le commit « sans push » ; c'était exact quand A5 a été rédigé (avant le commit `00a239b`, 20:52:11), plus depuis 21:00. A5 n'est **pas** réécrit (entrée immuable, `AGENTS.md` §9) : cet addendum fait foi sur ce point.
- **[FAIT] Aucune autre opération Git** : ni tag, ni branche, ni `--force`, ni `fetch`, ni `pull`, ni `merge` ; le push n'écrit que `refs/heads/master` en avance simple.
- **[FAIT] Cet addendum n'est pas commité** : l'autorisation du tour portait sur le push des cinq commits existants, pas sur un sixième. `RAPPORT.md` est donc modifié dans l'arbre **après** le push ; le committer puis le pousser demande un mot de l'utilisateur.
- **[INCONNU]** Aucun `fetch` : l'état des autres branches distantes n'est pas revérifié ; seul `master` l'est, par `ls-remote`.

## Addendum A7 — 2026-12-03 — `P4A-05-07` est exécutable en solo ; §9.4 corrigé

- **[FAIT] Erreur corrigée** : le §9.4 (commit `f32f0a2`) classait `-07` avec les cas exigeant un second compte. Sa fiche (l. 218-235) n'en demande aucun : `OUT_OF_RANGE` à 49–60 blocs depuis la GUI, `COOLDOWN` sur deux ordres à moins d'une seconde, et deux tailles de fenêtre. Seul `-10` (compagnon d'un autre joueur) exige un second compte.
- **[FAIT] Correction** : la cellule « Cas non vérifiés (motif) » du §9.4 dit désormais « -07 est exécutable en solo (49–60 blocs, cooldown) ; -10 exige un second compte ». Le protocole est un document de travail, pas une entrée immuable ; la correction est tracée ici. Nuance : `-07` prévoit un repli **N/A** si le compagnon sort de la liste (dépendance à `EntityTracker`, non vérifiée) — il est exécutable, pas garanti observable.
- **[FAIT] Statuts inchangés** : `2 / 11` cas **distincts** (le cas `00` porte deux lignes, builds de 18:31 et 20:26), `P4A-05-00` OK, `P4A-05-04` PARTIEL.
- **[FAIT]** Cet addendum n'est pas commité : l'arbre porte A6, A7 et la retouche du §9.4, en attente d'un mot de l'utilisateur.

## Addendum A8 — 2026-12-03 — Session solo conduite : 7 OK, 2 partiels, 2 N/A

- **[DÉCISION]** L'utilisateur déclare le 2026-12-03, après la session : « tous les cas sont validés, tout marche comme prévu ». C'est un **rapport global**, sans détail par cas.
- **[FAIT] Session** : monde `P4` en pause à 20:45:03, ordres entre **21:36 et 21:39** (deux autres à 20:40), sauvegarde à 21:39:47 ; jar `4ae23e8d…` (190 188 o), client PID 15664, aucun nouveau rapport de crash.
- **[FAIT] Preuves tirées des journaux** (`fml-client-latest.log`) : **27** lignes `[NET-THREAD] … "Server thread"` (dont 25 entre 21:36 et 21:39 ; volet serveur de la preuve 3), **24** `[INTENT] ORDER_FOLLOW` (dont 22 dans cette fenêtre), **27** `Ack recu` : 24 `OK` et 3 `COOLDOWN` (21:37:32, 21:38:40 ×2), avec 3 `[NET] Ordre refuse` — un refus réel observé.
- **[FAIT] §9.2 et §9.4 remplis** : **7 cas OK** (`00`, `01`, `02`, `03`, `04`, `07`, `08`), **2 partiels** (`05` et `09`, comportements déclarés mais non tracés) et **2 N/A** (`06` faute de perte d'acquittement, `10` par dérogation §10.1). Les cas visuels portent « OK sur rapport utilisateur » et citent la phrase exacte du testeur, pas une observation inventée.
- **[FAIT] Réserves consignées** : seuls des ordres `FOLLOW` sont tracés — `stay`, `come`, `go_home`, `rest`, `wander` n'apparaissent pas dans le journal ; `OUT_OF_RANGE` non tracé ; texte du pied de page non transcrit ; preuves 4 (chunks) et 6 (redémarrage) de §10 toujours **non vérifiées**.
- **[INCONNU]** Le déroulé exact de la session (quels cas, dans quel ordre, avec quels compagnons) n'est connu que par la déclaration de l'utilisateur ; les journaux ne le reconstituent pas.
- **[PROPOSITION]** Clore la 4a « avec dérogation deux clients » une fois les preuves 4 et 6 faites ou explicitement dérogées ; committer alors §9.2, §9.4 et cet addendum.
- **[FAIT]** Non commité à ce stade : `RAPPORT.md` et `TEST_PROTOCOL_P4A_05.md` sont modifiés dans l'arbre.

## Addendum A9 — 2026-12-03 — Journaux rafraîchis : trois ordres tracés sur six

- **[FAIT] Péremption d'A8** : la session a continué après 21:39. `fml-client-latest.log` porte désormais **39** `[NET-THREAD]`, **36** `[INTENT]`, **36** `Ack recu : OK` et **3** `COOLDOWN`, la dernière activité datant de **21:48:50**.
- **[FAIT] Ordres réellement tracés** : `FOLLOW` **24**, `GO_HOME` **10** (21:47:41 → 21:48:47) et `COME` **2** (21:48:48 et 21:48:50). `STAY`, `REST` et `WANDER` restent absents des journaux.
- **[FAIT] Conséquences** : la preuve 1 de §10.2 passe de « OK sur rapport utilisateur » à **PARTIEL** (trois ordres prouvés, trois seulement déclarés) ; les compteurs de §9.2 et §9.4 sont rafraîchis ; les cas `05` (aucun `ORDER_REST`) et `09` (aucun `OUT_OF_RANGE`) restent **PARTIEL**.
- **[FAIT]** Les chiffres d'A8 (27/24/24, fenêtre 21:36–21:39) sont périmés : A8 n'est pas réécrit, cet addendum fait foi.
- **[INCONNU]** Le déroulé des essais de `GO_HOME` et `COME` (ce qui a été vu) n'est connu que par la déclaration du testeur.
- **[PROPOSITION]** Si `STAY`, `REST` et `WANDER` ont aussi été essayés, le dire suffira à passer la preuve 1 en OK sur rapport.

## Addendum A10 — 2026-12-03 — Preuve 6 : OK, et un `FOLLOW` ne survit pas au rechargement

- **[FAIT] Preuve 6 exécutée** (rapport utilisateur, 2026-12-03) : un `FOLLOW`, la sortie du monde pendant que le compagnon suit, puis le rechargement — aucun doublon d'entité, aucun crash.
- **[FAIT] Comportement observé** : au retour dans le monde, les compagnons qui étaient en `FOLLOW` ne suivent plus ; ils restent sur place.
- **[DÉCISION] Utilisateur** : garder ce comportement — « je trouve que c'est une bonne chose donc on laisse ça comme ça ». Consigné comme attendu de la 4a, pas comme un défaut.
- **[HYPOTHÈSE]** La cause est l'absence de persistance d'intention, pas la politique hors-ligne : `config/miyabicompanions.cfg` porte `ownerOfflinePolicy=GO_HOME`, et cette politique ne fait rien sans foyer enregistré. À confirmer par `/miyabi debug profile <uuid>`.
- **[PROPOSITION]** L'inscrire dans la 4b comme règle explicite — « un ordre ne traverse pas un rechargement » — plutôt que de la laisser dépendre d'un effet de bord.
- **[FAIT]** Preuve 6 passe de « non vérifié » à **OK sur rapport utilisateur** dans §10.2 du protocole.

## Addendum A11 — 2026-12-03 — Clôture de la phase 4a

- **[DÉCISION] Utilisateur** : la phase 4a est close avec les dérogations ci-dessous — demande du 2026-12-03 : « applique dans `TEST_PROTOCOL_P4A_05.md` et `RAPPORT.md` le texte de clôture ».
- **[FAIT] Prouvé** : `onMessage` sur le thread serveur ; refus `COOLDOWN` et `OUT_OF_RANGE` observés, ces derniers sans `[INTENT]` ; redémarrage pendant `FOLLOW` sans doublon ni perte (A10) ; vitesse `0.35D` confirmée visuellement ; 276 tests, 0 échec ; jar 190 188 o, SHA `4ae23e8d…`, bytecode 52.
- **[FAIT] Non prouvé** : preuve 4 (chunks) ; preuve 5 (spam) ; cas `10` (second compte) ; volet client du thread.
- **[FAIT]** Les six ordres sont tracés : `STAY` l'est dans `fml-client-3.log`, session 19:33–20:12, à **20:00:47** et **20:00:48** (deux profils), sur le **build de 19:32** (`189 948 o`, SHA `e4718a24…`, établi en §9.3) ; les autres dans l'instantané de §9.4. La preuve 1 passe de partielle à **OK sur rapport utilisateur**. Les deux jars portent le même nom (`4d83388…-dirty`), donc la même base de commit ; **[HYPOTHÈSE]** le chemin d'ordre (paquet → `CommandValidator` → `CompanionOrderService` → `BehaviorExecutor`) est inchangé, le correctif de vitesse ne touchant qu'`EntityCompanion`.
- **[DÉCISION] Dérogations prononcées** : deux clients (§10.1), preuve 4, preuve 5, cas `10`.
- **[PROPOSITION] Dérogation à prononcer** : **volet LAN** — seul le solo est mesuré, alors que `ROADMAP.md` exige les six ordres en solo *et* en LAN.
- **[FAIT]** Les compteurs d'A9 (`FOLLOW` 24, 39 `[NET-THREAD]`) décrivaient l'arrêt de 21:48 ; l'instantané de référence est celui de §9.4, arrêté à **22:24:47**.
- **[INCONNU]** : la voie employée pour les deux `OUT_OF_RANGE` ; le déroulé visuel de `GO_HOME` et `COME` au-delà de l'acquittement.
- **[PROPOSITION]** 4b : compteur `ChunkEvent.Load` dans `CompanionLifecycleHandler.onChunkLoad` pour la preuve 4, et test sur serveur dédié (volet LAN).

## Addendum A12 — 2026-12-03 — Test LAN : serveur relancé, mod chargé, aucun ordre encore tracé

- **[DÉCISION]** Demande utilisateur du 2026-12-03 : « Lance le serveur de test et guide-moi pour le test LAN : je me connecte en localhost:25565, je te décris ce que je vois et je rejoue les six ordres, et tu consignes les preuves depuis `fml-server-latest.log`. »
- **[FAIT] Dépendance manquante** : le serveur GTNH 2.9.2 n'embarque pas GeckoLib ; le premier lancement a été refusé par `MissingModsException: geckolib3 : any` (**sortie console du premier lancement, non conservée** : aucun journal ne la porte plus), conséquence de `dependencies = "required-after:geckolib3"` (`MiyabiCompanions.java:21`). `geckolib-unofficial-1.7.10-1.0.4.jar` (4 238 778 o) et `spikegecko.jar` (8 470 o, présent côté client) ont été copiés dans `server-t4-t6/server/mods/` ; l'ancien jar `miyabicompanions-p3-10.jar` (128 555 o) a été déplacé dans `server-t4-t6/jars/`, et `world-p3-10/data/miyabi_companions.dat` sauvegardé sous `.bak-20261204` (3 525 o) avant le lancement.
- **[FAIT] Serveur prêt** : `Done (7.550s)!` à **23:20:40** (`logs/latest.log`), port **25565** en écoute (PID 16356, racine PTY 13280), **298** mods identifiés, `I am MiyabiCompanions at version 4d83388-master+4d8338833f-dirty` à **23:19:25** ; jar du serveur **190 188 o**, SHA-256 `4ae23e8db53e99d0c493bf500d96e9ba0e61181a097fccae5f2ad372594c6d66`, identique au §9.1.
- **[FAIT] Configuration** : `online-mode=false`, `level-name=world-p3-10`, `view-distance=8`, `spawn-protection=0`, `white-list=false` ; `ops.json` porte `Dreeper160` (UUID hors-ligne `b7944779-8098-3f12-b544-82a1b32a256c`) au niveau **2**. Aucun joueur connecté : `joined the game` = 0, `[NET-THREAD]` = 0.
- **[FAIT] Console** : une commande n'est exécutée qu'à la réception d'un **CR** ; un envoi terminé par LF s'accumule. Preuve : `[23:24:26] [Server thread/INFO]: [Server] MIYABI_LAN_READYhelpsave-allsave-all` (`logs/latest.log`). L'arrêt propre reste possible par `stop` + CR.
- **[FAIT] Faux positif écarté** : les deux lignes `Attempting connection with missing mods […] at CLIENT` / `at SERVER` apparaissent à **23:17:39**, soit **avant** l'ouverture du port (`Starting Minecraft server on *:25565`, 23:19:28) et **sans aucun joueur** ; elles ne peuvent donc pas être un refus de connexion. **[HYPOTHÈSE]** auto-contrôle de FML au démarrage ; le mécanisme exact n'est pas établi.
- **[FAIT] Où lire quoi** : `logs/latest.log` porte le `Done`, l'ouverture du port et les connexions (`joined the game`) ; `logs/fml-server-latest.log` porte les lignes du mod (`[NET-THREAD]` et `[INTENT]` en INFO, refus en DEBUG) et **aucun** `joined the game` (0). La **trace** `Ack recu` n'existe que côté client, en DEBUG (`ClientCommandFeedback.java:45`) ; le serveur envoie bien l'acquittement mais ne le journalise pas : il ne sera pas dans le journal serveur.
- **[HYPOTHÈSE]** La ligne DEBUG `The world 101aef50 (world-p3-10) may have leaked: seen N times` (environ toutes les 50 s) est un diagnostic interne de FML ; le thread serveur continue (sauvegardes à 23:21:44 et 23:23:59) et aucun effet n'a été constaté.
- **[FAIT] Guide préparé** : instance `GTNH P4A-05`, compte `Dreeper160`, Multijoueur → `localhost:25565`, `/miyabi spawn` (le foyer est enregistré à la position du joueur, `CompanionSpawn.java:96-101`), touche `M`, six ordres espacés d'au moins 2 s, puis `/miyabi order stay` (voie exigée par `TEST_PROTOCOL_P4A_05.md` §10.2.1). Aucun ordre n'a encore été reçu, aucune preuve LAN n'est donc consignée.
- **[INCONNU]** Handshake, apparition des compagnons et les six ordres restent non vérifiés tant que le testeur ne s'est pas connecté.
- **[FAIT]** Aucun commit, staging ou push ; `server-t4-t6/` reste ignoré par Git.

## Addendum A13 — 2026-12-03 — Premier essai LAN refusé : instance principale, ancien jar

- **[FAIT] Essai refusé à 23:32:14** : `logs/latest.log` — `Dreeper160 lost connection: … Mod rejections [FMLMod:miyabicompanions{4d83388-master+4d8338833f-dirty}]` ; `logs/fml-server-latest.log:37268-37271` — `$ModList:326 mods`, `Attempting connection with missing mods [JourneyMapServer] at CLIENT`, `Rejecting connection CLIENT: [FMLMod:miyabicompanions{4d83388…}]`. Aucun `joined the game` : la connexion n'a jamais abouti.
- **[FAIT] Cause** : l'essai venait de l'instance **principale** `GT New Horizons 2.9.2`, qui porte `miyabicompanions-p3-10.jar` et a chargé `1b07957-master+1b079575e0-dirty` (relevé par l'audit dans le `fml-client-latest.log` de cette instance à 23:08:16 ; son journal à 23:32:00 porte `Rejecting connection SERVER: [FMLMod:miyabicompanions{1b07957…}]`). FML rejette une **version différente** du même mod, pas une absence.
- **[FAIT] Instance correcte** : `GTNH P4A-05` lancée à 23:32:36 ; `I am MiyabiCompanions at version 4d83388…` à 23:38:06 (journal client, relevé par l'audit). Au dernier contrôle (23:39:57), le serveur n'a toujours aucun `joined the game`.
- **[FAIT]** A12 reste exact sur `joined the game` = 0 ; il ne pouvait pas prévoir cet essai. Cet addendum fait foi sur la connexion refusée.
- **[HYPOTHÈSE]** `JourneyMapServer` manquant côté client n'est pas la cause du refus : le seul rejet listé est le mod Miyabi.
- **[FAIT] Correction sur A12** : « l'arrêt propre reste possible par `stop` + CR » est une **inférence** ; seul `say` a prouvé qu'un CR termine une commande, aucun `stop` n'a été envoyé.
- **[FAIT]** Aucun commit.

## Addendum A14 — 2026-12-03 — Crash du client à l'initialisation d'OpenAL, test LAN bloqué

- **[DÉCISION]** Demande utilisateur du 2026-12-03 : « mon jeu a crash ». Diagnostic demandé ; aucune correction appliquée.
- **[FAIT] Crash à 23:38** : `GTNH P4A-05/.minecraft/hs_err_pid16092.log` — `EXCEPTION_ACCESS_VIOLATION (0xc0000005)`, `Problematic frame: C [OpenAL64.dll+0x11066]`, thread `Thread-23`. Pile (l. 79-93) : `paulscode…LibraryLWJGLOpenAL.init()` → `org.lwjgl.openal.AL.create()` → `ALC10.alcCreateContext`. Dernier journal client : `Initializing LWJGL OpenAL` à 23:38:17. **Aucune frame ni chaîne `miyabi` dans le fichier** (`grep -c -i miyabi` = 0) : le crash est dans le moteur audio natif. Le `latest.log` courant n'a pas de `Sound engine started` (cette ligne vit dans les rotations de `latest.log`, pas dans le journal FML) ; **[HYPOTHÈSE]** le client n'avait pas atteint l'écran de titre, le dernier repère étant `Bar Finished: PreInitialization` à 23:38:16.
- **[FAIT] Crash préexistant** : les mêmes frames `OpenAL64.dll+0x11066` / `+0x1248f` figurent dans `hs_err_pid8696.log`, daté du **2026-11-28 02:20**, dans l'instance source `GT New Horizons 2.9.2`. Le défaut n'est donc pas propre au jar `4d83388` ni à l'instance de test ; **[HYPOTHÈSE]** il est lié à la bibliothèque OpenAL et/ou au pilote audio de la machine.
- **[FAIT] Crash intermittent** : 17 rotations de `latest.log` contiennent `Sound engine started` (toutes dates confondues, journaux copiés de l'instance source inclus) ; pour la même instance, `2026-12-03-5.log.gz` (session 20:32–22:42, dernier ordre à 22:24) en contient une, et `fml-client-3.log` court de 20:32:18 à 22:42:43 sans crash OpenAL. Une relance peut donc réussir sans aucun changement.
- **[FAIT] Environnement** : Temurin 8.0.512.9, LWJGL 2.9.4, `-Xms2048m -Xmx6144m` ; Hodgepodge 2.7.227 enregistre `LibraryHodgepodgeOpenAL` (sous-classe de `LibraryLWJGLOpenAL` ; **aucune DLL dans le jar**), donc OpenAL reste la bibliothèque native fournie par LWJGL. `hodgepodge.cfg` : `outputDevice=` vide ; `outputdevicemanagement` exige lwjgl3ify, absent de l'instance.
- **[HYPOTHÈSE] Déclencheur** : l'état du périphérique audio. `Win32_SoundDevice` relève `FxSound Audio Enhancer` en `Error` alors que l'endpoint PnP correspondant est `Unknown` ; aucun processus FxSound n'était lancé. Deux endpoints sont `OK` (`2 - Odyssey G50SF (AMD)` et `Haut-parleur (Realtek)`), les autres `Unknown`. Le crash a lieu dans `alcCreateContext`, à l'ouverture du périphérique par OpenAL ; le périphérique par défaut au moment du crash n'est pas établi.
- **[FAIT] Conséquence** : aucun ordre LAN joué ; le test est interrompu après le refus de 23:32 (A13) puis le crash de 23:38. Serveur intact (port 25565, 0 `joined the game`, 0 `[NET-THREAD]`).
- **[PROPOSITION] Correctifs par ordre de risque** : (0) relancer le client tel quel — aucun changement, le crash est intermittent ; (1) si le crash revient, choisir l'autre périphérique de sortie par défaut (Realtek ou Odyssey) dans Windows → Son ; (2) désactiver/désinstaller FxSound (périphérique signalé en erreur, processus non observé) et redémarrer le service audio ; (3) en dernier recours, remplacer la DLL OpenAL : le `hs_err` (l. 453) montre que la DLL chargée est `GTNH P4A-05/natives/OpenAL64.dll` ; **[HYPOTHÈSE]** ce dossier est recréé au lancement, et il est absent après le crash — un dépôt manuel n'est donc pas garanti de survivre. Procédure à préparer après accord : sauvegarder le jar `lwjgl-platform-2.9.4-nightly-20150209-natives-windows.jar`, y remplacer `OpenAL64.dll` par un OpenAL Soft officiel (SHA-256 vérifié), avec retour arrière. Modification de l'instance, autorisation requise.
- **[FAIT] DLL d'origine** : le jar de natives LWJGL contient `OpenAL64.dll` (382 464 o, daté **2013-04-07**), la bibliothèque Creative historique ; c'est la même adresse (`+0x11066`) que le crash OpenAL documenté par Oracle en 2020, sans que cela établisse que cette DLL de 2013 en soit la cause précise.
- **[INCONNU]** Le périphérique par défaut exact au moment du crash ; l'effet d'un changement de périphérique ; l'effet d'un OpenAL Soft récent sur cette machine ; la reproductibilité (un crash dans cette instance, un autre le 28/11).
- **[FAIT]** Aucun fichier de l'instance modifié, aucun code, aucun commit.

## Addendum A15 — 2026-12-03 — Test LAN : connexion réussie, compagnons absents de la GUI (filtre d'UUID)

- **[DÉCISION]** Demande utilisateur du 2026-12-03 : « on a un bug les companions n'apparaissent plus dans l'interface ». Diagnostic demandé ; **aucune correction appliquée**.
- **[FAIT] Connexion LAN réussie** : `Dreeper160[/172.16.3.14:52214] logged in with entity id 1156288 at (737.3, 64.0, 684.6)` puis `joined the game` à 00:10:34 — première connexion depuis le démarrage du serveur (23:17:04, PID 16356) ; la seule tentative entre-temps était le refus de 23:32 (A13). Aucune nouvelle rejection FML. Déconnexion et reconnexion à 00:40:12 / 00:40:17.
- **[FAIT] Client** : instance `GTNH P4A-05`, jar `4ae23e8d…` (§9.1) ; le serveur a reçu `miyabicompanions@4d83388-master+4d8338833f-dirty`. `Dreeper160` OP niveau 2.
- **[FAIT] Companions présents côté serveur** : 63 profils dans `world-p3-10` ; trois réclamés à 00:46:02 — `ad8b120d…` (entité 1514472, profil à 734/64/684), `e1f6f19b…` (entité 1514620, 737/64/689), `0d626e40…` (entité 1514471, 251/114/−344). Les deux premiers sont à 2–4 blocs du joueur.
- **[FAIT] Cause du symptôme** : la GUI ne garde que les entités dont `getOwnerUuid()` égale `mc.thePlayer.getUniqueID()` (`GuiCompanionOrders.java:267` et `:276`), seul filtre de la liste. En solo, le compagnon portait `propriétaire=d91d3518-bedc-4733-9a6e-96ea45969ec0` (`fml-client-2.log`, 22:24:01), l'UUID de session du client. Sur le serveur `online-mode=false`, les profils portent `b7944779-8098-3f12-b544-82a1b32a256c`, l'UUID hors-ligne de `Dreeper160` (`usercache.json`, `ops.json`, MD5 de `OfflinePlayer:Dreeper160`). Le client ne remplace pas son UUID de session : les deux valeurs diffèrent, toutes les lignes sont rejetées. En solo, serveur intégré et client partagent le même profil, d'où la liste remplie le 2026-12-03.
- **[FAIT]** Aucun rejet de données de spawn côté client, aucune entité inconnue ; aucun ordre envoyé (0 `[NET-THREAD]`, 0 `[INTENT]`). Le test LAN reste **bloqué** sur son critère GUI (§10.2.1).
- **[FAIT] Voie client-only écartée** : en 1.7.10, la liste des joueurs ne transporte aucun UUID — `S38PacketPlayerListItem` ne porte que nom/online/ping et `GuiPlayerInfo` n'a que `name` et `responseTime` (vérifié au `javap` sur `build/rfg/recompiled_minecraft-1.7.10.jar`) ; le client ne peut donc pas déduire son UUID serveur sans un paquet dédié.
- **[FAIT] Défaut latent découvert au bytecode** : `SimpleNetworkWrapper.registerMessage` appelle `addDiscriminator` **inconditionnellement** (vérifié au `javap` sur `forge-1.7.10-10.13.4.1614-1.7.10-universal.jar`), mais `CompanionNetwork.register()` n'enregistre `MessageAck` que sous `if (isClient())` (`CompanionNetwork.java:75-79`). Sur un serveur dédié, la map du codec ne connaît pas la classe : `TObjectByteHashMap.get` rend 0 (valeur « absent » de Trove) et l'acquittement part avec le discriminant 0, que le client ne décode pas. Conséquence : une fois la liste réparée, chaque ordre LAN afficherait `No reply for order` après 5 s. Non exercé jusqu'ici (0 ordre sur le dédié) ; à corriger dans la même passe.
- **[PROPOSITION] Correctif, non appliqué** : (a) enregistrer les discriminateurs des deux messages serveur→client **des deux côtés**, les handlers restant côté client ; (b) paquet `MessageOwnerIdentity` (UUID) envoyé dans `CompanionLifecycleHandler.onPlayerLoggedIn` (l. 104) avec `player.getUniqueID()`, stocké via un sink (motif `AckSink`, aucune classe client dans le code commun) dans un `ClientIdentity` unique (champ `volatile`, remise à zéro à la déconnexion), utilisé par `GuiCompanionOrders:267` avec repli sur `player.getUniqueID()`. Tests : codec dans `CompanionNetworkCodecTest`, repli, invariant d'enregistrement des discriminateurs. Rebuild et **jar identique des deux côtés** (instance et `server-t4-t6/server/mods/`), remplacement atomique et redémarrage du serveur : un client ancien face à un serveur neuf échouerait sur le discriminant inconnu. En attente de l'accord de l'utilisateur.
- **[FAIT] Correction de la citation du §9.4** : les **66** `[NET-THREAD]` de la session S2 sont dans `fml-client-2.log` (20:32:18–22:42:43) ; `fml-client-latest.log` a été réécrit au lancement du client de 00:10 et n'en contient plus aucun.
- **[FAIT]** Aucun code, aucun jar, aucun fichier de l'instance modifié ; serveur laissé en marche (PID 16356) ; aucun commit.

## Addendum A16 — 2026-12-04 — Correctif appliqué : acquittements des deux côtés et identité du propriétaire

> **Périmètre de revue** : le correctif ferme-t-il les deux défauts d'A15 sans introduire de classe cliente dans le code commun ; les tests couvrent-ils l'invariant d'enregistrement et la logique de repli ; les limites sont-elles annoncées sans prétendre à une preuve en jeu ?

- **[DÉCISION]** Demande utilisateur du 2026-12-04 : « Vas-y, applique le correctif complet (acquittements + identité du propriétaire) avec les tests, reconstruis le jar et dis-moi quoi remplacer des deux côtés. » Périmètre : code, tests, build, mode opératoire. **Aucune** installation dans l'instance ou sur le serveur, aucun redémarrage : ils restent à faire par l'utilisateur.
- **[FAIT] Cause de l'acquittement, établie dans la source Forge** (`.../forge/1.7.10-10.13.4.1614-1.7.10/unpacked/src/main/java/cpw/mods/fml/common/network/`) : `SimpleNetworkWrapper.registerMessage` appelle `packetCodec.addDiscriminator(discriminator, requestMessageType)` **sans condition de côté** ; `FMLIndexedMessageToMessageCodec.encode` lit ensuite `types.get(clazz)` dans un `TObjectByteHashMap`, qui rend `0` pour une clé absente. Un message non déclaré côté serveur partait donc avec le discriminant `0` ; au décodage, `discriminators.get(0)` rend `null` et le codec lève `NullPointerException("Undefined message for discriminator 0 in channel …")`. L'acquittement n'était pas seulement perdu : il produisait une exception dans la chaîne du client. Aucune reproduction en jeu : le serveur dédié n'a jamais reçu d'ordre (0 `[NET-THREAD]`, A15).
- **[FAIT] Enregistrement des deux côtés sûr** : `NetworkRegistry.newChannel` crée un `FMLEmbeddedChannel` pour **chaque** valeur de `Side` sur les deux côtés physiques (boucle `for (Side side : Side.values())`), et `SimpleChannelHandlerWrapper` ne fait que conserver le côté dans `MessageContext`. Enregistrer un paquet `Side.CLIENT` sur un serveur dédié est donc valide : le handler est ajouté au canal client, qui n'y reçoit rien.
- **[FAIT] Point d'envoi** : dans `ServerConfigurationManager.initializeConnectionToPlayer`, `player.playerNetServerHandler` est affecté (l. 147) bien avant `FMLCommonHandler.instance().firePlayerLoggedIn(player)` (l. 189) : le paquet d'identité peut partir de `PlayerLoggedInEvent`, canal FML déjà ouvert.

### B. Résumé des travaux

- **[FAIT] Défaut 1 — acquittements** : `CompanionNetwork.register()` (l. 116) n'a plus de condition `isClient()`. Les trois paquets sont décrits dans une table unique `PACKETS` (l. 55) que `registerAll(Registrar)` (l. 136) parcourt ; `MessageAck` et `MessageOwnerIdentity` sont donc enregistrés sur un serveur dédié, et le codec d'encodage connaît leur discriminant. Le `javap -c` du `CompanionNetwork.class` **extrait du jar** ne contient plus aucun appel à `getSide`/`FMLCommonHandler` (0 occurrence).
- **[FAIT] Défaut 2 — identité** : nouveau paquet `MessageOwnerIdentity` (discriminant `0x18`, 16 octets), envoyé au joueur à sa connexion (`CompanionLifecycleHandler.onPlayerLoggedIn`, l. 117 → `CompanionNetwork.sendOwnerIdentity`, l. 251), reçu côté client dans un store `ClientIdentity`, et utilisé par la GUI à la place de l'UUID de session (`GuiCompanionOrders.java:270`), avec repli sur ce dernier.
- **[FAIT] Effet second corrigé** : `ClientCommandFeedback.reset()` existait mais n'était **jamais** appelé avant ce correctif (aucun appel dans `src/`) ; il l'est désormais à la déconnexion (`ClientNetworkHandler.java:45`), ce que le commentaire de `GuiCompanionOrders.syncAck` supposait déjà.

### C. Modifications du code

- **[FAIT] Créés** : `network/OwnerIdentitySink.java` (interface, motif de `AckSink` : le handler commun ne référence aucune classe cliente) ; `network/MessageOwnerIdentity.java` (119 l. : codec défensif, UUID nul rejeté, handler qui journalise puis transmet au sink) ; `client/state/ClientIdentity.java` (70 l. : `volatile UUID`, `effectiveOwnerUuid(repli)`, `reset()`) ; `client/ClientNetworkHandler.java` (47 l. : `ClientDisconnectionFromServerEvent` → remise à zéro de l'identité et des acquittements).
- **[FAIT] Modifiés** : `network/CompanionNetwork.java` (table `PACKETS` l. 55, `register()` l. 116, `registerAll` l. 136, sink d'identité l. 94 et `setIdentitySink` l. 203, `sendOwnerIdentity` l. 251) ; `ClientProxy.java` (l. 30 `setIdentitySink`, l. 33 `ClientNetworkHandler.register`) ; `client/gui/GuiCompanionOrders.java` (l. 270) ; `lifecycle/CompanionLifecycleHandler.java` (l. 117, avec `instanceof EntityPlayerMP`) ; `ClientCommandFeedback` inchangé.
- **[FAIT] Testabilité de l'enregistrement** : `register()` ne fait plus que créer le canal et déléguer à `registerAll(Registrar)`, où vit la décision (quels paquets, quel côté). Un test rejoue cette boucle avec un collecteur, sans FML ; c'est ce découpage qui rend le défaut d'origine détectable par un test.
- **[FAIT] Discriminant `0x18`** : libre dans le catalogue de `NETWORK_DESIGN.md` §3, qui réserve `0x01-0x05` au client vers serveur et `0x10-0x17` au serveur vers client. Aucun discriminant existant n'est modifié.
- **[FAIT] Java 8 / bytecode 52** : aucun type ni API postérieur à Java 8 ; `volatile`, interface fonctionnelle implicite et `instanceof` seulement. `javap -verbose` sur `MessageOwnerIdentity.class` extrait du jar : `major version: 52`.

### D. Architecture et sécurité

- **[FAIT]** Le serveur reste seul juge : le paquet d'identité est purement informatif (S→C), le client ne renvoie rien et ne peut pas le provoquer. Aucune donnée client n'est crue davantage qu'avant.
- **[FAIT]** Aucune classe `client.*` n'est référencée par le code commun : `MessageOwnerIdentity.Handler` ne touche qu'à `CompanionNetwork.identitySink()` et à un `UUID`. `CompanionNetwork` reste chargeable sur un serveur dédié (vérifié par la compilation et par la table, pas par un lancement de serveur).
- **[FAIT]** Le décodage est défensif : tampon court ou UUID nul → message marqué `damaged`, ignoré, aucune exception (testé).
- **[HYPOTHÈSE]** Un client qui ouvrirait la GUI avant l'arrivée du paquet afficherait une liste vide pendant moins d'une seconde (rafraîchissement à 20 ticks) ; le repli local s'applique entre-temps. Non observé.

### E. Tests et vérifications

- **[FAIT]** `./gradlew test --offline --tests 'com.miyabi.companions.network.*' --tests 'com.miyabi.companions.client.state.*'` → `BUILD SUCCESSFUL` (13 tests de codec, 3 d'enregistrement, 4 d'identité) ; le test de câblage, ajouté ensuite, est passé avec le build complet (2 tests).
- **[FAIT]** `./gradlew build --offline` → un premier essai avait **échoué** sur `spotlessJavaCheck` (une ligne de log coupée en deux) ; après `spotlessApply`, `BUILD SUCCESSFUL in 13s`, **288 tests, 35 suites, 0 échec, 0 erreur, 0 ignoré** (276 avant l'intervention, +12).
- **[FAIT] Nouveaux tests** : codec de `MessageOwnerIdentity` (aller-retour 16 octets, troncature, UUID nul) ; enregistrement rejoué via `registerAll` (chaque paquet une fois, discriminants uniques et figés à `0x01`/`0x14`/`0x18`, côté de traitement, handler non nul) ; câblage `Handler.onMessage` → sink (l'UUID arrive au sink ; un message tronqué n'y arrive pas) ; `ClientIdentity` (repli avant tout paquet, priorité au serveur, `null` ignoré, remise à zéro).
- **[FAIT] Test de mutation** : avec une condition `if (!getSide().isClient()) return;` réintroduite dans `registerAll`, les **3** tests d'enregistrement échouent (`3 tests completed, 3 failed`) ; fichier restauré, SHA-256 source identique avant/après. Le test garde donc bien la décision, pas seulement la table.
- **[FAIT] Empreinte du jar** : `build/libs/miyabicompanions-7fdba1b-master+7fdba1ba40-dirty.jar`, **197 950 o**, SHA-256 `2957fc3907d0be9044ba69fa6c45951db3ebb7d1df309c31dfe3c544c25587e5`, bytecode 52 ; les classes du correctif sont dans l'archive (`unzip -l`) : `CompanionNetwork`, `CompanionNetwork$Packet`, `CompanionNetwork$Registrar`, `CompanionNetwork$1`/`$2` (sinks anonymes), `MessageOwnerIdentity`, `MessageOwnerIdentity$Handler`, `OwnerIdentitySink`, `ClientIdentity`, `ClientNetworkHandler`.
- **[FAIT] Traces de vérification** : les deux lignes d'identité sont en **INFO** (une par session), donc visibles quel que soit le niveau de journalisation configuré — `[NET] Identite envoyee a <joueur> : <uuid>` côté serveur, `[NET] Identite du proprietaire recue du serveur : <uuid>` côté client.
- **[FAIT] Ce que ces tests ne prouvent pas** : que le serveur dédié encode réellement `0x14`, que le client reçoit `0x18`, ni que la liste se remplit. Aucun serveur, monde ni client n'a été lancé (AGENTS §11) ; **la correction n'est pas vérifiée en jeu**.

### F. Problèmes et limites

- **[FAIT]** Les deux jars installés (`GTNH P4A-05` et `server-t4-t6/server/mods/`, même nom, 190 188 o, SHA `4ae23e8d…`) sont l'ancienne version : tant qu'ils ne sont pas remplacés, le bug persiste.
- **[FAIT]** Les deux côtés doivent être mis à jour **ensemble** : FML refuse déjà une version différente du mod (`Mod rejections [FMLMod:miyabicompanions{…}]`, A13), et un client ancien ne connaîtrait pas le discriminant `0x18`. Un serveur neuf avec un client ancien n'est pas un cas supporté.
- **[FAIT]** `NETWORK_DESIGN.md` §3 (« la Phase 4a n'implémente que `CompanionCommand` (0x01) et `Ack` (0x14) ») n'est plus exact ; le paquet `0x18` n'y figure pas. Document technique : **[PROPOSITION]** l'ajouter au catalogue dans une intervention dédiée, sans réécrire la décision A37.
- **[HYPOTHÈSE]** L'identité n'est envoyée qu'à la connexion ; un changement de dimension ou un respawn ne la renvoie pas. La connexion et l'UUID ne changent pas dans ces cas, donc rien ne devrait manquer — non vérifié.
- **[INCONNU]** Le comportement d'un client qui se connecterait à un serveur en mode en ligne après avoir reçu une identité hors-ligne : la remise à zéro à la déconnexion doit l'éviter, non observé.

### G. Git

- **[FAIT]** Branche `master` ; aucun commit, aucun staging, aucun push, aucun fetch. `git status --short` : 7 fichiers suivis modifiés (`RAPPORT.md` dont A12–A16, `ClientProxy`, `GuiCompanionOrders`, `CompanionLifecycleHandler`, `CompanionNetwork`, `CompanionNetworkCodecTest`, `TEST_PROTOCOL_P4A_05.md`) et 7 fichiers non suivis (`OwnerIdentitySink`, `MessageOwnerIdentity`, `ClientIdentity`, `ClientNetworkHandler`, `CompanionNetworkRegistrationTest`, `MessageOwnerIdentityHandlerTest`, `ClientIdentityTest`).
- **[FAIT] `TEST_PROTOCOL_P4A_05.md`** : §9.1.1 ajouté (empreinte du jar de la session LAN, contenu, double installation, preuve attendue) et §2.1/§2.4/§2.5 ajustées pour renvoyer à « la ligne §9.1 de la session ». Sans cela, le `sha256sum` de contrôle aurait déclaré « mauvais jar » sur une installation correcte, puisque le §9.1 fige le jar du 2026-12-03.
- **[FAIT]** `server-t4-t6/` et `build/` restent ignorés ; aucun fichier de l'instance Prism n'a été touché.

### H. Décision de l'utilisateur et suite

- **[PROPOSITION] Remplacements** (non faits par l'agent : AGENTS §11) — source : `build/libs/miyabicompanions-7fdba1b-master+7fdba1ba40-dirty.jar` (197 950 o, SHA `2957fc39…`).
  1. Client : `%APPDATA%\PrismLauncher\instances\GTNH P4A-05\.minecraft\mods\` — supprimer `miyabicompanions-4d83388-master+4d8338833f-dirty.jar` (190 188 o, SHA `4ae23e8d…`) puis y copier le nouveau jar ; vérifier qu'il ne reste **qu'un** fichier `miyabi*` (`ls mods | grep -ci miyabi` → `1`).
  2. Serveur : `server-t4-t6/server/mods/` — même suppression (même ancien nom, même taille) et même copie ; un seul `miyabi*` également.
  3. Redémarrer le serveur (arrêt propre `stop` + CR), puis lancer le client : FML refuse deux versions différentes du mod, donc les deux côtés doivent être remplacés **avant** de reconnecter.
- **[PROPOSITION] Vérifications attendues** : `M` liste deux lignes ; un ordre acquitte (`Server reply: … — accepted`) ; côté client `[NET] Identite du proprietaire recue du serveur : <uuid>` ; côté serveur `[NET] Identite envoyee a Dreeper160 : <uuid>` ; les deux UUID doivent être identiques et valoir `b7944779-8098-3f12-b544-82a1b32a256c` en mode hors-ligne. Un addendum A17 consignera les preuves, ou l'absence de preuve.
- **[FAIT]** Tant que ce test n'a pas eu lieu, la clôture LAN d'A15 reste bloquée sur son critère GUI.

## Addendum A17 — 2026-12-04 — Correctif `7fdba1b` installé des deux côtés et relances effectuées

> **Périmètre de revue** : le remplacement est-il borné aux deux dossiers `mods/`, les empreintes sont-elles contrôlées **après** copie, l'ancien jar est-il réellement absent, et les relances n'ont-elles rien cassé ? Le titre de l'entrée (« session de jeu non conduite ») et A16 §F décrivent l'état d'avant le remplacement ; A17–A18 font foi pour la suite.

### A. Informations générales

- **[DÉCISION]** Demande utilisateur du 2026-12-04 : « Copie-les : je t'autorise nommément à remplacer le jar dans l'instance GTNH P4A-05 et dans server-t4-t6/server/mods, vérifie les empreintes après copie et relance le client et le serveur et dis moi quoi faire ». Périmètre : deux copies, contrôles d'empreinte, deux relances ; aucun commit, et aucune modification **persistante** hors de ces dossiers **hormis ce rapport** — le script temporaire d'arrêt du serveur (`codebuff-ctrlc-server.ps1`) a été créé puis supprimé au tour précédent. Les addenda A17–A18 sont rédigés au titre d'AGENTS.md §9 (rapport obligatoire), sans valeur d'autorisation pour la suite.
- **[FAIT]** Branche `master`, HEAD `7fdba1b` ; arbre non propre (correctif A16 non commité) ; état relevé à la rédaction : 7 fichiers suivis modifiés et 7 non suivis (détail en §G).
- **[FAIT]** Fichiers installés datés du **2026-12-04 23:39** ; client lancé à **23:44:57** (`javaw` PID 10844), serveur à **2026-12-05 00:02:33** (`java` PID 2128) — PIDs relevés pendant la session. Environnement inchangé : GTNH 2.9.2, Forge 10.13.4.1614, Temurin 8.0.512.9, bytecode 52.

### B. Résumé des travaux

- **[FAIT] Source** : `build/libs/miyabicompanions-7fdba1b-master+7fdba1ba40-dirty.jar`, **197 950 octets**, SHA-256 `2957fc3907d0be9044ba69fa6c45951db3ebb7d1df309c31dfe3c544c25587e5` (A16 §E).
- **[FAIT] Client** : `%APPDATA%\PrismLauncher\instances\GTNH P4A-05\.minecraft\mods\` — ancien `miyabicompanions-4d83388-master+4d8338833f-dirty.jar` (190 188 o, SHA `4ae23e8d…`) retiré, nouveau copié, puis contrôles : **un seul** `miyabi*`, 197 950 o, SHA `2957fc39…`.
- **[FAIT] Serveur** : `server-t4-t6/server/mods/` — même retrait, même copie, mêmes contrôles : **un seul** `miyabi*`, 197 950 o, SHA `2957fc39…`.
- **[FAIT] Ancien jar** : absent des deux dossiers `mods/` ; il ne subsiste que dans `build/libs/` (190 188 o) — source de retour arrière, pas copie installée.
- **[FAIT] Serveur prêt** : `I am MiyabiCompanions at version 7fdba1b-master+7fdba1ba40-dirty` à **00:04:14**, `Done (6.416s)!` à **00:05:25** (`server-t4-t6/server/logs/latest.log`), port **25565** en écoute sur le PID 2128.
- **[FAIT] Client chargé** : `I am MiyabiCompanions … 7fdba1b…` à **23:48:38**, `Forge Mod Loader has successfully loaded 326 mods` à **23:51:43** ; `displayInitErrorScreen` et exception fatale : **0** occurrence dans le journal client.
- **[FAIT] Migration du monde** : une session serveur antérieure a chargé le monde avec `7fdba1b` (FML a signalé la migration à **23:42:45**, `logs/fml-server-3.log`) ; détail et réserve de retour en §F. Dans la session définitive : `Fixed item id mismatch miyabicompanions:debugger: 10566 -> 11440` à 00:05:21, sans conséquence observée.
- **[FAIT] Aucun nouveau crash depuis l'installation** : le dernier rapport de `GTNH P4A-05/.minecraft/crash-reports/` date du **2026-12-03 19:27** ; le `hs_err_pid16092.log` du **2026-12-03 23:38** (OpenAL, A14) est antérieur et sans lien avec cette installation.

### C. Modifications du code

- **[FAIT]** Aucun fichier de `src/` modifié par cette intervention. Deux `.jar` remplacés dans des dossiers `mods/` ; `RAPPORT.md` reçoit A17–A18.

### D. Architecture et sécurité

- **[FAIT]** Le **même jar** (empreinte identique) est installé des deux côtés : FML refuse deux versions différentes du même mod (A13), ce cas est donc évité.
- **[FAIT]** Aucun changement de dépendance, de version ou de configuration ; aucune modification volontaire du monde, que le serveur a chargé et sauvegardé normalement. `server-t4-t6/` et `build/` restent ignorés par Git.
- **[FAIT]** Le correctif A16 ne change pas l'autorité serveur : identité S→C informative, aucun retour client, acquittements enregistrés des deux côtés (A16 §D).

### E. Tests et vérifications

| Commande | Résultat | Prouve | Ne prouve pas |
|---|---|---|---|
| `sha256sum` sur les deux copies installées | `2957fc39…` de part et d'autre | les copies sont identiques à la source | que Forge charge cette copie |
| `ls mods \| grep -ci miyabi` (client, serveur) | `1` / `1` | aucun doublon de `modid` | — |
| `grep "I am MiyabiCompanions"` (deux journaux) | `7fdba1b…` des deux côtés | le jar chargé est celui du correctif | le comportement en jeu |
| `grep "Done ("` + `netstat` | `Done (6.416s)!` ; `25565` LISTENING (PID 2128) | serveur prêt et joignable | les ordres |
| `ls crash-reports` | dernier rapport 2026-12-03 19:27 | aucun **nouveau rapport** de crash pendant les relances | l'absence de tout défaut |

### F. Problèmes et limites

- **[FAIT]** Le monde a été **chargé** par `7fdba1b` à 23:42:45 ; FML a alors signalé la migration (`This world was saved with … 4d83388 … now at version 7fdba1b …`), et le `.dat` a été réécrit ensuite, à plusieurs reprises.
- **[HYPOTHÈSE]** Un retour au jar `4d83388` n'est pas garanti compatible avec le `.dat` déjà migré ; la sauvegarde `server-t4-t6/server/backups/2026-12-04-00-51-05.zip` (38 314 486 o, 37 Mo) reste le recours.
- **[FAIT]** Aucune preuve en jeu à la clôture de l'installation ; elle est consignée en **A18**.
- **[INCONNU]** L'état réel du dépôt distant : aucun `fetch` n'a été fait (AGENTS §7).

### G. Git

- **[FAIT]** Aucun commit, staging, push, fetch, pull, merge, rebase ou tag. `git status --short` : 7 fichiers suivis modifiés (`RAPPORT.md` avec A17–A18, `TEST_PROTOCOL_P4A_05.md`, `ClientProxy`, `GuiCompanionOrders`, `CompanionLifecycleHandler`, `CompanionNetwork`, `CompanionNetworkCodecTest`) et 7 non suivis (`OwnerIdentitySink`, `MessageOwnerIdentity`, `ClientIdentity`, `ClientNetworkHandler`, `CompanionNetworkRegistrationTest`, `MessageOwnerIdentityHandlerTest`, dossier `src/test/java/com/miyabi/companions/client/`).
- **[FAIT]** `server-t4-t6/` et `build/` sont ignorés ; aucun fichier de l'instance Prism n'est suivi par Git.

### H. Décision de l'utilisateur et suite

- **[DÉCISION]** L'utilisateur a autorisé nominativement les deux remplacements et les relances ; il a ensuite déclaré la session réussie (A18), qui consigne les preuves annoncées en A16 §H.
- **[PROPOSITION]** Committer le correctif A16, le protocole et A17–A18 après relecture, puis pousser : **non fait**, aucune autorisation de commit ou de push dans ce tour.

## Addendum A18 — 2026-12-05 — Session LAN : identité concordante, GUI peuplée (rapport utilisateur), deux `FOLLOW` acceptés et acquittés

> **Périmètre de revue** : les journaux établissent-ils les deux volets du correctif A16 (identité serveur reçue par le client, acquittement décodé) sans transformer le rapport visuel de l'utilisateur en observation de l'agent ?

### A. Informations générales

- **[FAIT]** Date : 2026-12-05 ; connexion à **00:19:53**, déconnexion **00:21:01**, reconnexion **00:21:11**. Joueur `Dreeper160`, serveur `172.16.3.14:25565`, mode hors-ligne (`online-mode=false`).
- **[FAIT]** Jars installés : A17 §B (même empreinte des deux côtés) ; client PID 10844, serveur PID 2128, connexion `ESTABLISHED` sur 25565 au moment du relevé.
- **[DÉCISION]** L'utilisateur déclare le 2026-12-05 : « c'est bon les mob appraisse dans l'interface et le follow marche aussi ». C'est une **observation visuelle du testeur**, citée telle quelle ; l'agent ne l'a pas observée.

### B. Résumé des travaux

- **[FAIT] Identité** : serveur `[NET] Identite envoyee a Dreeper160 : b7944779-8098-3f12-b544-82a1b32a256c` à **00:19:58** et **00:21:14** ; client `[NET] Identite du proprietaire recue du serveur : b7944779-8098-3f12-b544-82a1b32a256c` à **00:20:22** et **00:21:15**. Même UUID, celui de `Dreeper160` en mode hors-ligne (`ops.json`).
- **[FAIT] Serveur** : 2 `[NET-THREAD] CompanionCommand de Dreeper160 recu sur le thread "Server thread"` (00:21:48, 00:21:50) et 2 `[INTENT] ORDER_FOLLOW installe a 1112791` (profil `ad8b120d-3d1b-4f66-86d7-8c9b52bf4211`) / `1112867` (profil `e1f6f19b-2b8d-4f34-94da-c1398a960214`). L'ordre est reçu et installé sur le thread serveur.
- **[FAIT] Client** : 2 `[NET] Ack recu : OK pour … (total 1)` / `(total 2)` à 00:21:48 et 00:21:50 ; **0** `[NET] Ordre refuse` ; **0** frame `at com.miyabi` dans les deux journaux.
- **[FAIT]** `/miyabi debug stats` (lecture seule) à **00:21:43** : « cycle de vie actif | données écrivables oui | migration legacy activée », « profils 63 | legacy 0 | revendications 3 | file 0 », « propriétaires en ligne 1 | rangements GO_HOME en attente 0 », « états NONE=3 | UNLOAD=5 | OWNER_OFFLINE=0 | DEATH=31 | ADMIN=24 ».
- **[FAIT] Rapport utilisateur** : l'interface des compagnons (touche `M` par défaut) affiche les compagnons et le suivi fonctionne visuellement ; aucun crash.
- **[FAIT]** Le délai entre l'envoi serveur et la réception client est de **24 s** à la première connexion (00:19:58 → 00:20:22) et de **1 s** à la seconde (00:21:14 → 00:21:15). **[HYPOTHÈSE]** le premier délai correspond au thread client occupé à l'arrivée : le handler journalise depuis `Client thread`, et le serveur signale `Can't keep up` à 00:20:02 et 00:20:22.
- **[FAIT]** Pendant ce délai, le repli de la GUI ne couvre pas l'écart : `GuiCompanionOrders` filtre sur `ClientIdentity.effectiveOwnerUuid(...)`, qui retombe sur l'UUID de session du client, différent de l'UUID hors-ligne du serveur (A15). Une GUI ouverte avant réception afficherait une liste vide ; ce cas n'a pas été observé.

### C. Modifications du code

- **[FAIT]** Aucune modification de code dans cette session ; seuls des fichiers existants ont été lus (journaux, fichiers de code, dossiers `mods/` et `build/libs/`, `crash-reports/`, `.dat`), aucun n'a été modifié.

### D. Architecture et sécurité

- **[FAIT]** L'identité vient du serveur (S→C), le client la stocke et ne la renvoie pas ; aucune donnée cliente n'est crue (A16 §D).
- **[FAIT]** Le volet réseau des deux défauts d'A15 est exercé en conditions réelles : le client décode `0x18` (ligne d'identité) et `0x14` (ligne `Ack recu`), alors qu'avant A16 le serveur n'enregistrait pas `MessageAck` (discriminant 0). La liste peuplée, elle, est rapportée par l'utilisateur (§F).
- **[FAIT]** Les commandes reçues sont traitées sur le thread serveur (`[NET-THREAD]`), conformément à `NETWORK_DESIGN.md` §5.

### E. Tests et vérifications

| Commande | Résultat | Prouve | Ne prouve pas |
|---|---|---|---|
| `grep -a "Identite"` dans les deux journaux | 2 + 2 lignes, UUID `b7944779…` identiques | le paquet `0x18` traverse le réseau et est décodé | que la GUI filtre avec cette valeur |
| `grep -a "ORDER_FOLLOW"` (serveur) | 2 ordres installés (`ad8b120d…`, `e1f6f19b…`) | l'ordre est reçu et accepté côté serveur | le déplacement visible |
| `grep -a "Ack recu"` (client) | 2 `OK`, `total 1` puis `total 2` | l'acquittement `0x14` est encodé et décodé | que le serveur le journalise (il ne le fait pas) |
| `grep -a "at com.miyabi"` + `[NET] Ordre refuse` | 0 / 0 | aucune exception du mod, aucun refus | l'absence de tout défaut visuel |
| `cat latest.log` (client) | chat à 00:20:26 ; sortie de `/miyabi debug stats` à 00:21:43 | session active, notification et commande de diagnostic | le rendu de la GUI |
| `Get-Process`, `netstat` | PID 10844 ↔ 2128, `ESTABLISHED` sur 25565 | la session est bien client↔serveur | — |

- **[FAIT]** Ce que ces vérifications ne prouvent pas : le texte exact du pied de page, la vitesse de déplacement, les six ordres en LAN (seuls deux `FOLLOW` sont tracés), ni les cas `P4A-05-06`/`-10`.

### F. Problèmes et limites

- **[FAIT]** La GUI peuplée et le suivi visuel reposent sur le rapport de l'utilisateur ; l'agent n'a ni capture ni observation directe. Aucune ligne de `TEST_PROTOCOL_P4A_05.md` §9.2 n'est reclassée sur cette base ; seul le critère GUI d'A15 est levé, sur rapport utilisateur.
- **[FAIT]** Seuls deux ordres `FOLLOW` sont tracés ; `STAY`, `REST`, `WANDER`, `COME`, `GO_HOME` ne sont pas rejoués dans cette session LAN. La clôture LAN de `ROADMAP.md` (six ordres) reste **non mesurée** (`TEST_PROTOCOL_P4A_05.md` §9.4).
- **[FAIT]** Avertissements `Can't keep up!` à répétition, relevés entre 00:20:02 et 00:35:53 (dont 00:24:38 et 00:24:56) : le serveur prend du retard ; rien n'établit qu'ils viennent du mod, et aucune mesure de performance n'est faite.
- **[HYPOTHÈSE]** Le délai de 24 s de la première identité est un effet de charge du thread client ; non instrumenté.
- **[INCONNU]** L'état du monde après la session n'est pas interprété ; la persistance n'est pas l'objet de cette preuve.

### G. Git

- **[FAIT]** Aucun commit, staging, push, fetch ; état Git détaillé en A17 §G. `RAPPORT.md` modifié (A17–A18) ; `origin/master` non revérifié.
- **[FAIT]** Aucun fichier de l'instance Prism modifié par cette lecture ; seuls des fichiers existants ont été lus, aucun n'a été modifié.

### H. Décision de l'utilisateur et suite

- **[DÉCISION]** L'utilisateur a déclaré le test réussi ; le critère GUI du test LAN (A15) est satisfait sur rapport, et le volet réseau des deux défauts d'A15 est prouvé par les journaux.
- **[PROPOSITION]** Consigner la session comme **preuve partielle** dans `TEST_PROTOCOL_P4A_05.md` (identité, deux `FOLLOW`, GUI sur rapport), **sans changer le statut LAN** — le critère des six ordres n'est pas joué — puis committer l'ensemble après relecture : **non fait**, faute d'autorisation de modifier le protocole et de commit dans ce tour.
- **[PROPOSITION]** Réduire la fenêtre où la GUI peut être vide avant réception de l'identité (24 s observés) : non fait, à arbitrer en 4b.
- **[INCONNU]** La suite : les six ordres en LAN restent non joués ; `P4A-05-06` et `-10` restent **N/A** (perte d'acquittement non provoquée ; second compte indisponible).

## Addendum A19 — 2026-12-05 — Commit du correctif, de ses tests, du rapport et du protocole (non poussé)

> **Périmètre de revue** : le commit contient-il exactement le correctif A16, ses trois nouveaux tests, `RAPPORT.md` et `TEST_PROTOCOL_P4A_05.md`, sans fichier hors périmètre ni push ? Les vérifications consignées portent-elles sur l'arbre réellement commité ?

### A. Informations générales

- **[DÉCISION]** Demande utilisateur du 2026-12-05 : « Commite le correctif des acquittements et de l'identité avec ses tests, RAPPORT.md et TEST_PROTOCOL_P4A_05.md, sans pousser, puis indique l'état Git. »
- **[FAIT]** Date : 2026-12-05, commit à **01:09:51 +0100**. Branche `master`, HEAD avant `7fdba1b`, HEAD après `65cdf6dc7376c852d6510c815a551a92f182bd00`.

### B. Résumé des travaux

- **[FAIT] Commit `65cdf6d`** : 14 fichiers, **+976 / −26** — 7 suivis modifiés (`RAPPORT.md`, `TEST_PROTOCOL_P4A_05.md`, `ClientProxy`, `GuiCompanionOrders`, `CompanionLifecycleHandler`, `CompanionNetwork`, `CompanionNetworkCodecTest`) et 7 ajoutés (`ClientNetworkHandler`, `ClientIdentity`, `MessageOwnerIdentity`, `OwnerIdentitySink`, `ClientIdentityTest`, `CompanionNetworkRegistrationTest`, `MessageOwnerIdentityHandlerTest`). Message : « P4a-05 : acquittements et identité du propriétaire corrigés (A16) ».
- **[FAIT]** Aucun fichier hors périmètre stagé ; `git status --porcelain -uall` après staging ne listait que ces 14 entrées. `git diff --check` propre avant le commit.
- **[FAIT]** Aucun `push`, `fetch`, `pull`, `merge`, `rebase` ni `tag`. L'état du dépôt distant reste **[INCONNU]** ; `origin/master` local pointe encore sur `7fdba1b`.

### C. Modifications du code

- **[FAIT] Aucun code modifié dans cette intervention** : le commit fige le correctif A16 déjà construit et testé (`7fdba1b`, jar 197 950 o, SHA `2957fc39…`).
- **[FAIT] `RAPPORT.md`** : cet addendum A19 et ligne d'index `INT-20261203-07` mise à jour (A17–A19, commit `65cdf6d`). A17 §H et A18 §G/H décrivent l'état d'**avant** le commit et restent inchangés (entrées immuables, §9).
- **[FAIT] `TEST_PROTOCOL_P4A_05.md`** : titre §9.1.1 précisé en « nuit du 4 au 5 décembre 2026 » — la connexion, les identités et les acquittements datent du 2026-12-05 à 00:19–00:21, même si le jar a été construit et installé le 4 au soir. Aucun changement de statut des cas.

### D. Architecture et sécurité

- **[FAIT]** Le commit ne change aucune règle : il fige le code A16 déjà en jeu (enregistrement inconditionnel des paquets, identité serveur S→C, filtre de la GUI) et ses tests. Aucune dépendance, version ou configuration modifiée.
- **[FAIT]** Aucun fichier de l'instance Prism, du serveur ou des journaux n'a été touché par l'opération Git.

### E. Tests et vérifications

| Commande | Résultat | Prouve | Ne prouve pas |
|---|---|---|---|
| `./gradlew cleanTest test --offline` | `BUILD SUCCESSFUL` (23 s) ; **288 tests, 35 suites, 0 suite en échec** (comptés dans `build/test-results/test/*.xml`) | les tests passent sur l'arbre commité, sans cache Gradle (`test` réexécuté) | le comportement en jeu ni la GUI |
| `git show --stat HEAD` | 14 fichiers, +976 / −26 | le contenu du commit | la justesse du code |
| `git status -sb` après commit | `## master...origin/master [ahead 1]`, aucune autre ligne | arbre propre, un commit d'avance sur la référence locale | la position réelle du dépôt distant, non récupérée |
| `git diff --check` (avant commit) | aucune sortie | pas d'erreur d'espacement | — |

- **[FAIT]** Ce que ces vérifications ne prouvent pas : la GUI peuplée et le suivi visuel restent des observations de l'utilisateur (A18) ; la fenêtre de 24 s avant réception de l'identité subsiste (A18 §B/F).

### F. Problèmes et limites

- **[FAIT]** `A17 §H` et `A18 §G/H` disent « aucun commit » : c'est l'état constaté lors de leur rédaction. A19 fait foi pour la suite ; les entrées antérieures ne sont pas réécrites.
- **[FAIT]** Le corps du message de commit résume le rapport en « A16 à A18 », alors que le diff de `RAPPORT.md` inclut aussi A12–A15, restés non commités jusqu'ici. Le contenu du commit est exact ; seul le résumé est incomplet. Pas d'amendement (§7).
- **[HYPOTHÈSE]** `ClientCommandFeedback.reset()` est appelé depuis le thread netty par `ClientDisconnectionFromServerEvent`, alors que ses champs ne sont pas `volatile` ; `ClientIdentity.ownerUuid`, lui, l'est. Aucun impact observé ; correctif à arbitrer en 4b (rendre les champs volatiles ou replanifier la remise à zéro sur le thread client).
- **[FAIT]** Deux câblages n'ont pas de test : l'appel `CompanionNetwork.sendOwnerIdentity(...)` dans `onPlayerLoggedIn` et la remise à zéro de `ClientNetworkHandler.onDisconnect`. De même, `CompanionNetworkRegistrationTest` exerce `registerAll`, pas le point d'appel de `register()` : une garde de côté réintroduite dans `register()` échapperait aux 288 tests. Constat d'auto-revue, non corrigé dans ce périmètre.
- **[FAIT]** `NETWORK_DESIGN.md` §3 ne catalogue pas encore `0x18` ; A16 §F le signale déjà en **[PROPOSITION]**. Aucune modification documentaire hors périmètre.
- **[FAIT]** A18 §E cite `cat latest.log` pour la session ; ce fichier a depuis été réécrit. Les preuves citées restent lisibles dans `logs/fml-client-latest.log` (2 identités, 2 acquittements, 0 refus, 0 pile `com.miyabi`).

### G. Git

- **[FAIT]** `master` : `65cdf6dc7376c852d6510c815a551a92f182bd00`, 14 fichiers, +976 / −26. Arbre propre après commit. `origin/master` local = `7fdba1b`, **aucun push** ; sans `fetch`, la synchronisation avec le distant est **[INCONNU]**.
- **[FAIT]** Ce second commit documentaire (A19 + titre §9.1.1) suit le premier ; aucun amendement, aucune réécriture d'historique.

### H. Décision de l'utilisateur et suite

- **[DÉCISION]** L'utilisateur a autorisé le commit du correctif, de ses tests, de `RAPPORT.md` et de `TEST_PROTOCOL_P4A_05.md`, **sans push**. C'est la seule opération Git autorisée dans ce tour.
- **[PROPOSITION]** Pousser `master` quand l'utilisateur le décidera ; vérifier d'abord `origin/master` par un `fetch` autorisé.
- **[PROPOSITION]** Traiter en 4b les points ci-dessus : fenêtre d'identité de 24 s, test du point d'appel `register()`, visibilité de `ClientCommandFeedback.reset()`, catalogue `0x18` dans `NETWORK_DESIGN.md`.

---

# INT-20261203-06 — P4a-05 : push, relecture à froid de `NearestCompanion` et protocole de test en jeu

## Périmètre de revue

- **[DÉCISION]** Demande utilisateur du 2026-12-03 : « Pousse le commit P4a-05, puis relis à froid l'extraction de NearestCompanion et son intégration dans nearestOwned pour vérifier qu'il n'y a aucune régression par rapport à l'ancienne boucle. et prepare le test ».
- **[FAIT]** Périmètre livré : `git push` du commit `751d6a0`, relecture différentielle ancienne boucle / nouvelle implémentation, protocole `TEST_PROTOCOL_P4A_05.md`.
- **[FAIT]** Hors périmètre : aucun code de production modifié, aucun test en jeu lancé, aucun serveur, monde, EULA, Prism ou installation.
- **[FAIT]** Question posée à la relecture : la nouvelle implémentation retient-elle exactement la même entité que l'ancienne boucle, pour tout état atteignable ?

## A. Informations générales

- **[FAIT]** Date : 2026-12-03. Agent : Freebuff (Buffy). Branche `master`, HEAD `7c702b4` → `751d6a0` après le push.
- **[FAIT]** `git push origin master` : `7c702b4..751d6a0`, exit 0. `git status -sb` après push : `## master...origin/master`, ni ahead ni behind.
- **[FAIT]** Environnement : Minecraft 1.7.10 / Forge 10.13.4.1614, GTNHGradle, Jabel, bytecode 52. Aucune version ni dépendance modifiée.

## B. Résumé des travaux

- **[FAIT] 1. Push** : `751d6a0` publié, arbre propre, distant localement à jour.
- **[FAIT] 2. Relecture à froid** : comparaison ligne à ligne de `nearestOwned` à `7c702b4` et de la version `751d6a0` (`git show 7c702b4:…` contre le fichier courant). **Aucune régression trouvée** ; une différence réelle, sans effet observable, est documentée en C.
- **[FAIT] 3. Protocole** : `TEST_PROTOCOL_P4A_05.md` créé — 11 cas (P0/P1), prérequis, conventions de preuve, critères d'arrêt, limites explicites.
- **[FAIT]** Aucun code modifié : cette entrée ne change que la documentation.

## C. Modifications du code

- **[FAIT]** Aucune modification de `src/main` ni de `src/test`. Le code relu est exactement celui du commit `751d6a0` déjà poussé.
- **[FAIT] `TEST_PROTOCOL_P4A_05.md`** (nouveau) : cas P4A-05-00 à -10, ordre d'exécution, ce que le protocole ne pourra pas conclure.
- **[FAIT] `RAPPORT.md`** : cette entrée, index mis à jour, archivage de `INT-20261201-06` vers `reports/INT-20261201-06.md`.

### C.1 Comparaison ancienne boucle / nouvelle implémentation

| Point | `7c702b4` (boucle) | `751d6a0` (`NearestCompanion`) | Verdict |
|---|---|---|---|
| Filtres (instance, vivante, propriétaire, dimension) | mêmes quatre tests, même ordre | identiques, recopiés dans la collecte | identique |
| Ordre de parcours | `loadedEntityList` | même liste, même ordre de collecte | identique |
| Borne de distance | `distanceSq <= maxDistanceSq` | `distanceSq > maxDistanceSq` → ignoré | identique (inclusive) |
| Égalité | `< bestDistanceSq` → premier vu | `>= bestDistanceSq` → premier rang | identique |
| `NaN` | `NaN <= x` faux → ignoré | `Double.isNaN` → ignoré | identique, désormais explicite |
| Distance négative | acceptée si la plus petite | **ignorée** (`< 0.0D`) | **différence** (voir F) |
| Aucun candidat | `null` | `-1` → `null` | identique |
| Objet retourné | l'entité elle-même | `candidates.get(nearest)` | même objet |
| Appels `getDistanceSqToEntity` | un par candidat éligible | un par candidat éligible | identique |
| Coût mémoire | aucun | un `ArrayList` + un `double[]` par appel | sans effet mesurable attendu (voir F) |

## D. Architecture et sécurité

- **[FAIT]** La relecture ne change aucune règle : sélection serveur uniquement, sur des entités déjà filtrées par propriétaire et dimension ; le service d'ordre revalide ensuite (`CompanionOrderService.submit`).
- **[FAIT]** Aucun type client chargé côté serveur ; `NearestCompanion` est dans `command`, sans import Minecraft.
- **[FAIT]** Aucun appel réseau, aucune dépendance, aucun fichier de configuration touché.

## E. Tests et vérifications

| Commande | Résultat | Prouve | Ne prouve pas |
|---|---|---|---|
| `git push origin master` | `7c702b4..751d6a0`, exit 0 | le commit est publié | que la CI ou une protection de branche a validé |
| `git status -sb` | `## master...origin/master` | local et référence distante alignés | l'état réel du distant sans `fetch` |
| comparaison `git show 7c702b4:…` / fichier courant | tableau C.1 | équivalence des règles atteignables | le comportement en jeu |
| `./gradlew build --offline` (exécuté en `INT-20261203-05`) | `BUILD SUCCESSFUL`, 274 tests, 0 échec | non-régression mesurée du code poussé | le gameplay |

- **[FAIT]** Aucun build n'a été relancé : cette intervention ne touche aucun fichier compilé. **Limite** : les 274 tests restent ceux du commit `751d6a0`, qui est bien l'état poussé.
- **[INCONNU]** Aucun test en jeu : la sélection du plus proche et le pied de page n'ont jamais été observés.

## F. Problèmes et limites

- **[FAIT] Différence unique** : une distance **négative** était acceptée par l'ancienne boucle (elle satisfaisait `<= max` et `< best`) et ne l'est plus. `getDistanceSqToEntity` renvoie une somme de carrés, donc aucune entrée réelle n'est négative : la différence est inatteignable, et la garde est une ceinture de sécurité, pas un changement de comportement.
- **[FAIT]** `NaN` est désormais filtré **explicitement** alors qu'il l'était par accident de comparaison : même résultat, intention lisible.
- **[HYPOTHÈSE]** Coût : un `ArrayList` et un `double[]` par appel de `/miyabi order`. Commande OP de test, appelée à la main ; aucun impact mesuré ni mesurable sur la boucle de jeu. Aucune affirmation de performance n'est faite.
- **[FAIT]** Le protocole dépend d'un second compte pour deux cas (P4A-05-07 et -10) : ils seront **N/A** sans lui, jamais « réussis par déduction ».
- **[INCONNU]** L'expiration à 5 s ne se reproduit pas naturellement sans perte d'acquittement : le protocole la contourne par un désaccord d'ordre (P4A-05-05 → -06), ce qui teste bien la non-clôture, pas la perte réseau.

## G. Git

- **[FAIT]** Avant : `master`, HEAD `7c702b4`, arbre propre, `origin/master` = `7c702b4`.
- **[FAIT]** Après push : HEAD `751d6a0`, `origin/master` = `751d6a0` (`7c702b4..751d6a0`), `git status -sb` sans marqueur ahead/behind.
- **[FAIT]** Modifications de cette intervention, **non commitées** : `RAPPORT.md` modifié ; `TEST_PROTOCOL_P4A_05.md` et `reports/INT-20261201-06.md` nouveaux. Aucun commit, staging, fetch, pull, merge, rebase ou tag.
- **[INCONNU]** État réel du distant après ce push : non revérifié par `fetch`, seule la référence locale est connue.

## H. Revue externe ou décision de l'utilisateur

- **[FAIT]** Aucune revue externe sollicitée ni reçue.
- **[DÉCISION]** L'utilisateur a demandé le push et la relecture ; le protocole est préparé, **son exécution n'est pas autorisée** par cette demande (elle exige un lancement de client/monde).
- **[PROPOSITION]** Commiter `RAPPORT.md`, `TEST_PROTOCOL_P4A_05.md` et l'archivage après relecture utilisateur ; exécuter le protocole en session solo quand l'utilisateur l'autorise.

## Addendum A1 — 2026-12-03 — Commit `dbc19d6` de l'entrée et du protocole

- **[DÉCISION]** Demande utilisateur du 2026-12-03 : « Commit RAPPORT.md, TEST_PROTOCOL_P4A_05.md et reports/INT-20261201-06.md, puis indique l'état Git et prépare une fiche de preuve à remplir pour le protocole P4A-05. »
- **[FAIT] Commit `dbc19d6`** — « P4a-05 : relecture à froid du plus proche et protocole de test en jeu », parent `751d6a0`, sur `master`. Contenu exact (`git show --numstat`) :
  - `RAPPORT.md` : **+86 / −656** (entrée `INT-20261203-06`, index, retrait de l'entrée archivée) ;
  - `TEST_PROTOCOL_P4A_05.md` : **+193 / −0** (création) ;
  - `reports/INT-20261201-06.md` : **+655 / −0** (création, contenu repris tel quel) ;
  - total : **3 fichiers, +934 / −656**.
- **[FAIT]** Aucun fichier de `src/` dans ce commit : ni code de production, ni test. Aucun build relancé, ce qui est cohérent — les 274 tests restent ceux de `751d6a0`, état inchangé depuis.
- **[FAIT]** `git diff --check` avant commit : exit 0. Aucun staging hors périmètre.
- **[FAIT]** Au moment de la rédaction de cet addendum, `dbc19d6` **n'est pas poussé** : `origin/master` vaut `751d6a0`, `git status -sb` affiche `[ahead 1]`. Le push est demandé dans la même intervention utilisateur.
- **[FAIT]** La fiche de preuve (§9 du protocole, ajoutée après ce commit) est commitée avec cet addendum ; son hash est indiqué dans le compte rendu de l'intervention, pas ici — un addendum ne peut pas citer le commit qui le contient.
- **[PROPOSITION]** Reste à exécuter le protocole en session de jeu ; la fiche §9 est prête et vide, aucune cellule n'est préremplie.

## Addendum A2 — 2026-12-03 — Audit du protocole : trois cas étaient inexécutables, corrigés

- **[DÉCISION]** Audit de fin d'intervention demandé par la procédure du tour, puis vérification de chaque constat dans le code avant correction.
- **[FAIT] Constat 1 — l'expiration à 5 s ne se déclenche pas par deux clics.** `MessageCompanionCommand.Handler.handle` termine **toujours** par `sendAck(player, new MessageAck(message.getProfileUuid(), message.getCommandId(), code))`, y compris pour un refus. Un second clic remplace la demande en attente (`actionPerformed`) ; l'acquittement qui suit porte le **même type** et **le même profil** que cette nouvelle demande, et la clôt. Le pied de page n'affiche donc jamais « Pas de réponse » après un clic normal : la recette précédente produisait un faux positif. L'expiration n'est atteignable que sur **perte d'acquittement** (déconnexion entre réception et envoi : `sendAck` n'envoie rien si `playerNetServerHandler` est nul ; paquet perdu ; serveur figé).
- **[FAIT] Constat 2 — `NOT_OWNER` est inatteignable depuis la GUI.** `refreshCompanions` ne retient que les compagnons dont `getOwnerUuid()` égale l'UUID du joueur : le refus « ce n'est pas votre compagnon » ne peut pas arriver par l'interface. Et `/miyabi order` n'émet **aucun** acquittement : `CommandMiyabi.order` appelle `CompanionOrderService.submit` puis écrit un message de chat. Le pied de page n'est alimenté que par `ClientCommandFeedback`, lui-même alimenté par `MessageAck.Handler`.
- **[FAIT] Conséquence sur A3/A4** : le repli `miyabi.gui.ack_code` conserve un intérêt défensif (motifs plus longs dans une autre langue) mais **n'a aucun déclencheur atteignable** depuis l'interface. La borne de 48 caractères reste vraie comme borne de l'ensemble fermé des motifs ; elle ne décrit pas un cas de jeu réel.
- **[FAIT] Constat 3 — seuil de défilement faux.** `visibleRows = (listBottom - listTop) / 22` avec `listBottom = height - 58` et `listTop = 52`, soit `(height - 110) / 22` : **5** lignes en 427×240, **7** en 480×270, **11** en 640×360. « Au moins 6 compagnons » ne fait donc pas déborder la liste dans les deux derniers cas ; il faut `visibleRows + 1`.
- **[FAIT] Constat 4 — `commandId` n'est pas un numéro de séquence.** `MessageCompanionCommand.getCommandId()` renvoie `type.getId()` : l'acquittement ne permet pas de distinguer deux ordres de même type et de même profil. La corrélation repose donc sur profil + type + postériorité, ce qui reste suffisant en pratique (l'acquittement du dernier clic arrive toujours) mais ne protège pas d'un acquittement **en retard du même type** à forte latence. `NETWORK_DESIGN.md` §3.1 décrit un champ `commandId (1)` sans préciser qu'il porte le type ; écart de documentation, non tranché.
- **[FAIT] Corrections appliquées à `TEST_PROTOCOL_P4A_05.md`** : en-tête (code de référence au lieu d'un HEAD courant), matrice §4 (priorités 05/06/07), cas 03 (formule `visibleRows`), cas 05 (nomme l'ordre cliqué, dit ce qu'il ne teste pas), cas 06 (N/A par défaut, procédure de suspension du serveur), cas 07 (`OUT_OF_RANGE` et `COOLDOWN` au lieu de `NOT_OWNER`), §8 (deux limites corrigées), §9.2 (trois lignes de fiche alignées).
- **[FAIT] Aucun code de production ni test modifié** : la demande de ce tour portait sur la documentation et le push. Les 274 tests restent ceux de `751d6a0`, état inchangé depuis.
- **[FAIT] `§F` de cette entrée est partiellement périmé** : il décrit l'expiration à 5 s comme observable par un « désaccord d'ordre ». Le constat 1 ci-dessus l'invalide : l'acquittement porte toujours le type du dernier clic et clôt l'attente. A2 prévaut sur ce point ; §F reste tel quel (entrée immuable).
- **[FAIT] Second audit, même tour** : deux cas portaient encore l'attente d'un état transitoire invisible (P4A-05-04 et -05) et le cas 07 affirmait une portée de suivi non vérifiée. Corrigés dans le même commit : l'attente d'un tick n'est plus exigée, le cas 07 demande de vérifier que le compagnon reste listé (sinon **N/A**), et la fiche §9.2 renvoie aux fiches §5 en cas d'écart.
- **[PROPOSITION]** Extraire de `syncAck` le prédicat « même profil + même type + postérieur » en classe pure et le couvrir de tests (même découpe que `NearestCompanion`), puis, si une corrélation exacte devient nécessaire, ajouter un véritable numéro de séquence au message et à l'acquittement — décision d'architecture à prendre, hors de cette intervention.

## Addendum A3 — 2026-12-03 — Troisième audit : deux affirmations fausses d'A2 corrigées

- **[DÉCISION]** Troisième et dernier audit du tour ; application de ses constats, sans toucher au code.
- **[FAIT] Erreur d'A2, 1/2** : la puce « Corrections appliquées » affirmait « §9.2 (trois lignes de fiche alignées) ». C'est faux : quatre lignes avaient changé dans `3132c6e`, et deux — `P4A-05-04` et `P4A-05-05` — restaient périmées, exigeant encore l'attente d'un tick que §5 venait de déclarer non exigée. Un audit ultérieur l'a relevé.
- **[FAIT] Erreur d'A2, 2/2** : la puce « Second audit, même tour » situait les corrections 04/05/07 « dans le même commit ». C'est faux : elles sont dans `a068fe3`, alors que `3132c6e` porte A2. Les quatre constats vérifiés sur le code dans A2 ne sont pas concernés et restent exacts.
- **[FAIT] Corrections de ce commit** : §1 (la « réponse non corrélée » n'est plus annoncée comme cas couvert), matrice §4 ligne 04 (attente d'un tick non exigée), §9.2 lignes 04 et 05 alignées sur les fiches, renvoi « les fiches §5 font foi » ajouté sous la matrice.
- **[FAIT]** Aucun code de production ni test modifié ; 274 tests inchangés depuis `751d6a0` ; aucun test en jeu.
- **[PROPOSITION]** La liste des cas vit en trois endroits (§4, §5, §9.2) et la duplication a causé deux désynchronisations successives. Réduire §4 et §9.2 à des renvois vers §5 supprimerait la cause — hors périmètre de ce tour.


---

## Addendum A20 — 2026-12-08 — Vérification solo du senseur : `DANGER` détecté, `DECISION` refusée à l'admission, aucun `FLEE`

### A. Informations générales

- **[FAIT]** Date de la session : 8 décembre 2026, client solo de développement lancé par `./gradlew runClient --offline --username=Developer`.
- **[FAIT]** Monde chargé par l'utilisateur : `New World--` ; profil suivi `68359add-0fd0-4409-80e7-2673d3504c51` ; un seul compagnon (`suivis=1`, `FULL=1`) pendant toute l'observation utile.
- **[FAIT]** Branche `master`, HEAD `b109f09`, arbre modifié et non stagé ; aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche.
- **[DÉCISION]** L'utilisateur a autorisé cette session de vérification et interdit tout commit.

### B. Résumé des travaux

- **[FAIT]** Le senseur a bien vu le danger : `zombie_apparu` au tick de simulation 196, position `(141.5, 67.0, 246.5)`, `senseur_danger` avec `distance2=3.2617893417441977`, soit environ 1,806 bloc — sous le rayon de 8 blocs de `EntityAIFleeDanger`.
- **[FAIT]** Aucun `FLEE_pose` ni `FLEE_termine` n'a été observé.
- **[FAIT]** Une seule décision a été exécutée : `run_decision` et `decide_entree` au tick 20, avec `statut=SAFE courant=null`, avant l'apparition du zombie. Aucune autre trace `run_decision`/`work_entree kind=DECISION` n'apparaît ensuite, jusqu'au tick 200 inclus.
- **[FAIT]** Les passes montrent pourtant un travail dû refusé : au tick 60, `work_entree` ne contient que `NEEDS` et `EMOTIONS`, tandis que `passe` affiche `runs=5 differes=2 quarantaine=aucune`. Avec un seul profil et trois travaux planifiés, le travail dû non exécuté et non mis en quarantaine est `DECISION` ; son admission budgétaire a donc échoué.
- **[HYPOTHÈSE]** La cause probable est le coût de démarrage à froid de la première `DECISION` : `CostEstimator` enregistre cette première mesure, l'estimation reste supérieure au budget restant, et la starvation n'est forcée qu'après `STARVATION_LIMIT_TICKS=100` tentatives. Le log de session ne contient ni `estimate` ni `remainingMicros` ; cette chaîne n'est pas prouvée.
- **[FAIT]** Aucun délai `DANGER → FLEE` n'a donc pu être mesuré, et le retrait du zombie n'a pas pu produire un `SAFE` ni une libération de `FLEE` : le scénario demandé s'arrête avant ces étapes.

### C. Modifications du code

- **[FAIT]** Instrumentation temporaire ajoutée puis retirée : `onEntityJoin` (`zombie_apparu`), traces `passe`, `work_entree`, `work_absent`, `work_sans_entite`, `run_decision`, `decide_entree`, `FLEE_pose`, `FLEE_termine`, `senseur_danger` dans `SimulationHandler.java`.
- **[FAIT]** Contrôle final : `grep -n "TRACE-FLEE\|TRACE TEMPORAIRE\|EntityZombie\|EntityJoinWorld" src/main/java/com/miyabi/companions/lifecycle/SimulationHandler.java` ne renvoie aucune ligne.
- **[FAIT]** Aucun changement de comportement permanent n'a été appliqué : le correctif A7, `DangerDecision` et les tests restent ceux de l'état antérieur. Aucun correctif de l'ordonnanceur n'a été tenté, faute d'autorisation.

### D. Architecture et sécurité

- **[FAIT]** Toutes les traces étaient côté serveur (`Server thread`) ; aucune classe cliente n'a été ajoutée ou référencée par le code commun.
- **[FAIT]** Aucun paquet, aucune validation réseau, aucune sauvegarde de profil et aucune décision de propriété n'ont été modifiés.
- **[FAIT]** Aucun appel réseau sortant, aucune dépendance et aucun fichier du pack GTNH n'ont été touchés.

### E. Tests et vérifications

| Commande | Résultat | Prouve | Ne prouve pas |
|---|---|---|---|
| `./gradlew spotlessApply build --offline` | `BUILD SUCCESSFUL` (9 s), exit 0 | compilation, checkstyle, assemblage du jar après retrait des traces | comportement en jeu |
| `./gradlew test --rerun-tasks --offline --console=plain` | `BUILD SUCCESSFUL` (58 s), exit 0 ; **344 tests, 344 réussis, 0 échec, 0 erreur, 0 ignoré** | non-régression des tests unitaires | scénario solo |
| lecture de `run/client/logs/fml-client-latest.log` | `zombie_apparu` tick 196, `senseur_danger distance2=3.2617893417441977`, aucun `FLEE_pose` | détection du danger et absence d'installation de `FLEE` | délai réel, retour d'ordre |
| lecture des traces de passes | `runs=3→18`, `differes=0→9`, `quarantaine=aucune` puis `besoins` ; `FULL=1` | famine de `DECISION`, pas une quarantaine de `DECISION` | cause exacte de l'estimation |

- **[FAIT]** La session a été arrêtée proprement (`taskkill` sur le PID client identifié), puis le wrapper Gradle arrêté ; aucun serveur dédié n'a été lancé.
- **[INCONNU]** Aucune vérification en jeu n'a été refaite après le retrait des traces ; les 344 tests ne prouvent pas le scénario solo.
- **[FAIT]** Les traces temporaires pouvaient elles-mêmes modifier les mesures de coût (journalisation dans `runWork`) ; les chiffres de performance de cette session ne sont pas une mesure propre.

### F. Problèmes et limites

- **[FAIT]** Le scénario demandé n'est pas validé : `FLEE` ne s'installe pas dans les 10 secondes observées, le délai d'apparition est non mesuré, et le retour de l'ordre après retrait du zombie n'a pas été testé.
- **[FAIT]** Le senseur n'est pas en cause dans cette session : il a produit `senseur_danger` à ~1,8 bloc, avec `SAFE` initial puis `DANGER` détecté ; le blocage est en aval, dans l'admission de `DECISION`.
- **[HYPOTHÈSE]** La première `DECISION` à froid a un coût très supérieur au budget et gonfle l'estimation ; la starvation différée à 100 tentatives explique l'absence de nouvelle décision pendant la fenêtre.
- **[PROPOSITION]** Avant toute correction : instrumenter `estimateMicros` et `remainingMicros` pour `DECISION`, ou ajouter une période de chauffe/plafonnement de l'estimation ; puis rejouer le scénario avec le zombie maintenu et mesurer `DANGER → FLEE` et `retrait → SAFE → ordre restauré`.
- **[DÉCISION]** Aucun correctif n'est appliqué : il modifierait le comportement de l'ordonnanceur et n'a pas été autorisé.

### G. Git

- **[FAIT]** Branche `master`, HEAD `b109f09` ; arbre modifié, rien de stagé.
- **[FAIT]** Fichiers modifiés au moment du rapport : `PERFORMANCE.md`, `RAPPORT.md`, `SimulationHandler.java`, `CostEstimator.java`, `WorkKind.java`, `CompanionSchedulerTest.java`, `CostEstimatorTest.java` ; non suivis : `reports/INT-20261203-04.md`, `src/main/java/com/miyabi/companions/sim/danger/`, `src/test/java/com/miyabi/companions/sim/danger/`.
- **[FAIT]** Aucun commit, staging, push, fetch, pull, merge, rebase, tag ou changement de branche.
- **[INCONNU]** État de `origin/master` : aucun `fetch` effectué.

### H. Revue externe ou décision de l'utilisateur

- **[FAIT]** Aucune revue externe sollicitée ni reçue ; l'auto-revue de l'agent ne vaut pas validation indépendante.
- **[DÉCISION]** L'utilisateur a demandé une session de vérification sans commit ; le résultat est un blocage documenté, pas une validation du retour d'ordre.
- **[PROPOSITION]** Demander l'autorisation d'instrumenter l'admission de `DECISION`, puis de rejouer le scénario avant toute correction de comportement.

## Addendum A21 — 2026-12-08 — Admission de `DECISION` : estimation froide mesurée, famine de 100 tentatives, `FLEE` posé puis levé

### A. Informations générales

- **[FAIT]** Session solo de développement lancée par `./gradlew runClient --offline --username=Developer`, monde `New World--`, profil `68359add-0fd0-4409-80e7-2673d3504c51`, un seul compagnon suivi.
- **[FAIT]** Budget nominal mesuré : `tickBudgetMicros=2000` µs (configuration du client) ; `CoûtEstimator` initialise `DECISION` à `max(1, 200/4) = 50` µs.
- **[FAIT]** Branche `master`, HEAD `b109f09`, arbre modifié et non stagé ; aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche.
- **[DÉCISION]** L'utilisateur a autorisé l'instrumentation temporaire de l'admission de `DECISION`, puis une session avec zombie maintenu ; il a interdit tout changement de comportement et tout commit.

### B. Mesures brutes

- **[FAIT]** Première admission : `worldTick=18769`, `estimation=50`, `restantAvant=517`, `admis=true`, `famine=0`.
- **[FAIT]** Première exécution : `statut=SAFE courant=null tick=20` ; `cout=26128` µs ; `estimationApres=26128` ; `restantApres=-25611`. Le coût est **13,06 fois** le budget nominal (26 128 / 2 000) et **522,56 fois** l'estimation initiale (26 128 / 50).
- **[FAIT]** Refus : **100** tentatives, de `worldTick=18809` à `worldTick=20789`, toutes avec `estimation=26128` et `restantAvant` entre **1 888 et 1 961** µs ; `famine` passe de 1/100 à 100/100.
- **[FAIT]** Aucune quarantaine de `DECISION` n'a été observée ; le refus vient bien de `tryAdmit` (estimation supérieure au restant), pas de l'échéancier `nextTicks` : une tentative a lieu toutes les 20 ticks.
- **[FAIT]** Famine forcée à `worldTick=20789`, `estimation=26128`, `restantAvant=1961` : coût réel **146 µs**, estimation après **19 633 µs**. Dix exécutions forcées suivent (famine 100 à 109) ; à `worldTick=21009`, `estimation=1669`, `restantAvant=1957`, `admis=true`, famine remise à 0.
- **[FAIT]** Le compteur de famine n'est pas remis à zéro lors d'une exécution forcée : les traces montrent `famine=101`, `102`, …, `109` après le premier forçage. Dix décisions ont donc été forcées avant que l'estimation ne redescende sous le budget.
- **[FAIT]** Danger : premier `DANGER` à `tick=1085` (22:33:39), `distance2=142.21189746936537`, soit **11,92 blocs** ; le zombie s'est ensuite rapproché. Au forçage, `tick=2040` (22:37:34), `distance2=4.598969470973694`, soit **2,14 blocs**.
- **[FAIT]** `FLEE_pose` à `tick=2040`, avec `statut=DANGER courant=REST`. Délai depuis le premier `DANGER` : **955 ticks**, soit **47,75 s** (mesure en temps de jeu, hors pauses de la fenêtre).
- **[FAIT]** `FLEE` reste actif de `tick=2040` à `tick=2100`, soit **60 ticks (3 s)**. Dernier `DANGER` observé à `tick=2095` ; à `tick=2100`, `statut=SAFE courant=FLEE`, puis `FLEE_termine` avec `ordre=null`. La libération survient donc au plus 5 ticks après la dernière trace de danger ; l'instant exact du retrait du zombie n'est pas instrumenté.
- **[FAIT]** Aucun ordre explicite (`ORDER_STAY` ou autre) n'était actif : l'intention avant `FLEE` était `REST`, et après libération `null` puis `REST`. Le retour à un ordre du gardien n'a donc pas été démontré ; seul le retour à `SAFE` et la levée de `FLEE` le sont.
- **[FAIT]** Le zombie est resté détecté pendant plus de 300 ticks : les traces `DANGER` couvrent les ticks 1085 à 2095, soit **1 010 ticks (50,5 s)**.

### C. Conclusion sur la cause

- **[FAIT]** La `DECISION` est refusée à l'admission à cause d'une **estimation trop haute** : 26 128 µs contre environ 1 950 µs disponibles. Ce n'est ni le senseur (danger détecté), ni la quarantaine (aucune), ni un échéancier absent (refus toutes les 20 ticks).
- **[FAIT]** Cette estimation vient de la **première mesure à froid** : le premier `decide(...)` coûte 26 128 µs (chargement de classes et interprétation), alors que les exécutions suivantes coûtent 146, 54, 167, 139 et 89 µs. `CoûtEstimator.record` remplace l'estimation initiale par cette première mesure ; l'EWMA ne peut plus redescendre tant que le travail n'est pas admis.
- **[HYPOTHÈSE]** Le coût de 26 128 µs est dominé par le chargement des classes de `IntentDirector`, `IntentArbiter`, `DangerDecision` et `DecisionInput` à la première décision ; la mesure ne permet pas de séparer ces coûts.
- **[FAIT]** Le forçage prouve que le travail lui-même est sain : une fois exécuté, il coûte 146 µs et l'estimation redescend. Le problème est donc bien l'admission, pas `decide`.
- **[FAIT]** Un second défaut est visible : après un forçage, `entry.starved` n'est pas remis à zéro. La décision reste forcée à chaque échéance (famine 101 à 109) jusqu'à ce que l'estimation passe sous le budget.

### D. Correction recommandée, non appliquée

- **[PROPOSITION] Priorité 1 — période de chauffe sur l'estimation d'admission** : pendant les `WARMUP_SAMPLES = 3` premières mesures, ne pas remplacer l'estimation par la mesure brute ; garder l'estimation prudente (50 µs) ou la borne `worstCaseMicros = 200` µs, puis démarrer l'EWMA sur les mesures suivantes. Avec 200 µs contre 1 961 µs disponibles, la décision serait admise immédiatement ; avec 50 µs, elle le serait aussi. Le premier travail dépasserait encore le budget une fois (26 ms), mais la dette serait absorbée au tick suivant et la famine de 100 tentatives disparaîtrait.
- **[PROPOSITION] Priorité 2 — plafond d'admission** : utiliser `min(estimation, worstCaseMicros)` pour `tryAdmit`, tout en gardant l'EWMA complète pour le diagnostic et la quarantaine. Cela protège aussi contre un pic tardif : après la reprise, une estimation de 3 393 µs a de nouveau bloqué les décisions à partir de `worldTick=21989`. Un plafond à 200 µs ne masque pas une pathologie durable : la quarantaine reste fondée sur les mesures réelles.
- **[PROPOSITION] Priorité 3 — remise à zéro de la famine après forçage** : après une exécution forcée, remettre `entry.starved[kind]` à 0. Sans cela, les dix exécutions suivantes sont forcées et le budget subit une rafale de dépassements.
- **[PROPOSITION] Test de non-régression** : injecter une première mesure de 26 128 µs, puis des mesures de 146 µs, et vérifier que la décision est admise au tick suivant avec 1 961 µs restants, que le premier dépassement est borné à un travail et que la famine ne compte pas 100 tentatives.
- **[DÉCISION]** Aucune de ces corrections n'a été appliquée : elles modifieraient le comportement de jeu, ce que l'utilisateur a interdit dans cette session.

### E. Tests et vérifications

| Commande | Résultat | Prouve | Ne prouve pas |
|---|---|---|---|
| `./gradlew spotlessApply build --offline` | `BUILD SUCCESSFUL` (22 s), exit 0 | compilation, checkstyle, assemblage après retrait des traces | comportement en jeu |
| `./gradlew test --rerun-tasks --offline --console=plain` | `BUILD SUCCESSFUL` (1 min 35 s), exit 0 ; **344 tests, 0 échec, 0 erreur, 0 ignoré** | non-régression unitaire | scénario solo |
| lecture de `run/client/logs/fml-client-latest.log` | `cout=26128`, `estimation=26128`, `restantAvant=1953` à la première tentative refusée ; `famine_forcee` à 100/100 ; `FLEE_pose` tick 2040 ; `FLEE_termine` tick 2100 | cause de l'admission et séquence `FLEE` | délai exact du retrait du zombie |

- **[FAIT]** Toutes les traces `[TRACE-DECISION]` et `TRACE TEMPORAIRE` ont été retirées ; le contrôle sur `CompanionScheduler.java` et `SimulationHandler.java` ne renvoie aucune ligne.
- **[FAIT]** Le client a été arrêté (PID `15660`) ; aucun serveur dédié n'a été lancé.
- **[FAIT]** `git diff --check` est propre (exit 0).
- **[INCONNU]** Aucune vérification en jeu n'a été refaite après le retrait des traces ; les 344 tests ne prouvent pas le scénario solo.

### F. Problèmes et limites

- **[FAIT]** La mesure `DANGER → FLEE` de 47,75 s inclut une phase où le zombie était à 11,9 blocs, puis s'est rapproché ; elle ne représente pas un zombie maintenu à 3 blocs dès le départ.
- **[FAIT]** Le retrait du zombie n'a pas d'horodatage explicite ; la levée de `FLEE` est prouvée à `tick=2100`, cinq ticks après le dernier `DANGER`, mais l'instant exact du retrait est inconnu.
- **[FAIT]** Aucun ordre explicite n'était actif : `ordre=null` après `FLEE_termine`. Le « retour de l'ordre » n'est pas validé.
- **[FAIT]** Les traces `System.err` et `MiyabiCompanions.LOG` ajoutaient du travail de journalisation ; les coûts mesurés restent utiles pour l'ordre de grandeur, pas pour une mesure de performance propre.
- **[INCONNU]** La cause exacte du pic tardif de 3 393 µs après la reprise n'est pas isolée.

### G. Git

- **[FAIT]** Branche `master`, HEAD `b109f09` ; arbre modifié, rien de stagé.
- **[FAIT]** Fichiers modifiés : `PERFORMANCE.md`, `RAPPORT.md`, `SimulationHandler.java`, `CostEstimator.java`, `WorkKind.java`, `CompanionSchedulerTest.java`, `CostEstimatorTest.java` ; non suivis : `reports/INT-20261203-04.md`, `src/main/java/com/miyabi/companions/sim/danger/`, `src/test/java/com/miyabi/companions/sim/danger/`.
- **[FAIT]** Aucun commit, staging, push, fetch, pull, merge, rebase, tag ou changement de branche.
- **[INCONNU]** État de `origin/master` : aucun `fetch` effectué.

### H. Revue externe ou décision de l'utilisateur

- **[FAIT]** Aucune revue externe sollicitée ni reçue ; l'auto-revue de l'agent ne vaut pas validation indépendante.
- **[DÉCISION]** L'utilisateur a autorisé l'instrumentation et la session, sans changement de comportement et sans commit.
- **[PROPOSITION]** Appliquer la chauffe de l'estimation et le plafond d'admission après autorisation explicite, puis rejouer le scénario avec un ordre explicite pour vérifier la restauration de l'ordre.

## Addendum A22 — 2026-12-08 — Chauffe, plafond d'admission et remise à zéro de la famine : correctifs appliqués et session `STAY`

### A. Informations générales

- **[FAIT]** Branche `master`, HEAD `b109f09`, arbre modifié et non stagé ; aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche.
- **[DÉCISION]** L'utilisateur a autorisé les trois correctifs de A21 et une nouvelle session solo, avec ordre `STAY`, sans autre changement de comportement et sans commit.
- **[FAIT]** Le client de développement a été lancé par `./gradlew runClient --offline --username=Developer` ; monde `New World--`, profil `68359add-0fd0-4409-80e7-2673d3504c51`.

### B. Correctifs appliqués

- **[FAIT]** `CostEstimator.record` ne remplace plus l'estimation par la première mesure. Pendant les `WARMUP_SAMPLES = 3` premières mesures, l'estimation prudente (`worstCaseMicros / 4`) reste inchangée et la quarantaine est ignorée ; la moyenne mobile et la quarantaine ne démarrent qu'à partir de la quatrième mesure. Le cas spécial `observed == 0` a été supprimé.
- **[FAIT]** `CompanionScheduler` plafonne l'estimation d'admission à `kind.worstCaseMicros()` : `estimate = min(estimator.estimateMicros(kind), kind.worstCaseMicros())`. Pour `DECISION`, le plafond est **200 µs**.
- **[FAIT]** `CompanionScheduler` remet `entry.starved[kind]` à zéro après une exécution forcée, comme après une admission normale. Une famine consommée ne reste donc plus collée à l'échéance suivante.
- **[FAIT]** Aucun autre comportement n'a été modifié : pas de changement de rayon, de seuil de danger, d'intervalle, de priorité, de réseau, de persistance ou de valeurs de configuration.
- **[FAIT]** Les traces temporaires de la session (`statut`, `danger`, `FLEE_pose`, `FLEE_termine`) ont été retirées ; `grep` sur `src/main/java` et `src/test/java` ne renvoie aucune trace.

### C. Tests ajoutés ou adaptés

- **[FAIT]** `CostEstimatorTest.warmupKeepsThePrudentEstimate` : une mesure froide de 20 µs ne remplace pas l'estimation de 15 µs.
- **[FAIT]** `CostEstimatorTest.coldMeasurementsDoNotPoisonTheDecisionEstimate` : trois mesures de **26 128 µs** laissent l'estimation de `DECISION` à **50 µs** ; la quatrième mesure de 146 µs donne **74 µs**. C'est la preuve directe de la chauffe.
- **[FAIT]** `CostEstimatorTest.ewmaMovesGraduallyAfterTheWarmup` : la moyenne ne bouge qu'après les trois mesures de chauffe ; quatrième mesure 100 µs sur une base de 15 µs → **37 µs**.
- **[FAIT]** `CompanionSchedulerTest.admissionEstimateIsCappedAtTheWorstCase` : une estimation de **288 µs** est plafonnée à **200 µs** ; avec un budget de **250 µs**, `DECISION` est admise. Sans plafond, elle serait refusée.
- **[FAIT]** `CompanionSchedulerTest.forcedWorkResetsTheStarvationCounter` : après le forçage à 100/100, la tentative suivante est refusée normalement ; `forced` reste à **1** au lieu de passer à 2.
- **[FAIT]** Le test existant `starvationForcesTheWorkAfterTheLimit` a été adapté pour produire une estimation au-dessus du budget après la chauffe ; il continue de vérifier le forçage à 100/100.

### D. Session solo `STAY`

- **[FAIT]** Ordre installé : `[INTENT] ORDER_STAY installe a 23007 (profil 68359add-…)` à 23:05:29 ; les décisions suivantes affichent `courant=ORDER_STAY`.
- **[FAIT]** Cycle représentatif : premier `DANGER` au tick **905**, `distance2=1.1141136578267035` (**1,06 bloc**), puis `FLEE_pose` au tick **920**, soit **15 ticks (0,75 s)**.
- **[FAIT]** Retrait du zombie : dernier `DANGER` au tick **985** ; `SAFE` et `FLEE_termine` au tick **1000**, avec `ordre=ORDER_STAY`. L'ordre du gardien est donc restauré.
- **[FAIT]** Autres cycles : `DANGER` tick 1275 → `FLEE` tick 1280 = **5 ticks (0,25 s)** ; `DANGER` tick 745 → `FLEE` tick 760 = **15 ticks**. La plage mesurée est **5 à 15 ticks (0,25 à 0,75 s)**.
- **[FAIT]** Avant correction, le délai mesuré était de **955 ticks (47,75 s)**, avec un premier `DANGER` à 11,92 blocs et un `FLEE` à 2,14 blocs. La réduction est de **940 ticks (98,4 %)** pour le cycle à 15 ticks, et de **950 ticks (99,5 %)** pour le cycle à 5 ticks.
- **[FAIT]** Chaque cycle après `STAY` s'est terminé par `SAFE`, `FLEE_termine` et `ordre=ORDER_STAY` ; aucun cycle n'est resté bloqué en `FLEE`.
- **[INCONNU]** Le scénario exact demandé — un seul zombie maintenu à **3 blocs pendant au moins 300 ticks** — n'a pas été reproduit. Les premiers `DANGER` des cycles propres étaient à **1,0–1,25 bloc**, et aucun cycle unique n'a été maintenu 300 ticks. La mesure de 5–15 ticks reste valable pour ces distances, mais elle ne remplace pas la mesure exacte à 3 blocs.

### E. Tests et vérifications

| Commande | Résultat | Prouve | Ne prouve pas |
|---|---|---|---|
| `./gradlew spotlessApply build --offline` | `BUILD SUCCESSFUL` (16 s), exit 0 | compilation, checkstyle, assemblage après retrait des traces | comportement en jeu |
| `./gradlew test --rerun-tasks --offline --console=plain` | `BUILD SUCCESSFUL` (47 s), exit 0 ; **347 tests, 0 échec, 0 erreur, 0 ignoré** | non-régression complète et nouveaux tests | serveur dédié, rendu visuel |
| lecture de `run/client/logs/fml-client-latest.log` | `ORDER_STAY installe`, `DANGER` → `FLEE_pose` en 5–15 ticks, `FLEE_termine ordre=ORDER_STAY` | comportement corrigé en solo, sur les cycles observés | scénario exact à 3 blocs / 300 ticks |

- **[FAIT]** `git diff --check` est propre (exit 0).
- **[FAIT]** Le client a été arrêté (PID `18244`) ; aucun serveur dédié n'a été lancé.
- **[INCONNU]** Aucune vérification visuelle de l'écran n'a été faite ; les preuves sont les lignes de log.

### F. Limites restantes

- **[FAIT]** La mesure exacte à 3 blocs et 300 ticks reste à faire ; les cycles observés étaient à 1,0–1,25 bloc.
- **[INCONNU]** La stabilité sur une longue session et sur un serveur dédié n'est pas testée ; les 347 tests sont unitaires.
- **[INCONNU]** Le délai de 5–15 ticks dépend du quota de scan du `DangerSensor` et de l'échéance de `DECISION` à 20 ticks ; la mesure ne sépare pas ces deux composantes.
- **[FAIT]** La chauffe ignore les trois premières mesures ; si un travail est lent au-delà de la chauffe, la quarantaine reste le filet prévu.
- **[PROPOSITION]** Rejouer un cycle unique à 3 blocs, avec un seul zombie bloqué ou sans déplacement, pour obtenir la comparaison stricte demandée.

### G. Git

- **[FAIT]** Branche `master`, HEAD `b109f09` ; arbre modifié, rien de stagé.
- **[FAIT]** Fichiers modifiés : `PERFORMANCE.md`, `RAPPORT.md`, `SimulationHandler.java`, `CompanionScheduler.java`, `CostEstimator.java`, `WorkKind.java`, `CompanionSchedulerTest.java`, `CostEstimatorTest.java` ; non suivis : `reports/INT-20261203-04.md`, `src/main/java/com/miyabi/companions/sim/danger/`, `src/test/java/com/miyabi/companions/sim/danger/`.
- **[FAIT]** Aucun commit, staging, push, fetch, pull, merge, rebase, tag ou changement de branche.
- **[INCONNU]** État de `origin/master` : aucun `fetch` effectué.

### H. Revue externe ou décision de l'utilisateur

- **[FAIT]** Aucune revue externe sollicitée ni reçue ; l'auto-revue de l'agent ne vaut pas validation indépendante.
- **[DÉCISION]** L'utilisateur a autorisé les trois correctifs et la session, avec interdiction de commit et de changement de comportement hors périmètre.
- **[PROPOSITION]** Refaire la mesure exacte à 3 blocs / 300 ticks avant de considérer la vérification en jeu comme complète.

## Addendum A23 — 2026-12-08 — Observation utilisateur à 3 blocs : fuite correcte, délai non chiffré

### A. Informations générales

- **[FAIT]** Addendum documentaire : aucun code, aucun test et aucune session en jeu n'ont été exécutés par l'agent pour cette entrée.
- **[FAIT]** L'utilisateur a effectué lui-même un test en jeu pendant la session, avec un zombie à **3 blocs** ; il rapporte que le compagnon fuit correctement.
- **[DÉCISION]** L'utilisateur déclare que son observation vaut vérification en conditions réelles. Elle est enregistrée comme telle, avec sa source distincte des logs instrumentés.
- **[FAIT]** Branche `master`, HEAD `b109f09` ; aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche.

### B. Observation de l'utilisateur

- **[FAIT — témoignage utilisateur, non instrumenté]** Distance du zombie : **3 blocs**, valeur **rapportée par l'utilisateur**, pas mesurée par l'agent.
- **[FAIT — témoignage utilisateur, non instrumenté]** Comportement observé : le compagnon fuit correctement.
- **[FAIT — témoignage utilisateur, non instrumenté]** Aucun délai chiffré n'a été fourni ; l'agent n'en déduit aucun.
- **[FAIT]** Cette observation clôt le point « test à 3 blocs » qui restait ouvert dans A21/A22. Elle ne fournit pas la latence exacte à cette distance.
- **[FAIT]** A22 n'est pas réécrit : A23 le complète et précise la portée de la vérification.

### C. Mesures instrumentées de l'agent

- **[FAIT]** Les logs de la session instrumentée donnent **5 à 15 ticks (0,25 à 0,75 s)** entre le premier `DANGER` et `FLEE`, mais pour des distances initiales de **1,0 à 1,25 bloc**, pas 3 blocs.
- **[FAIT]** Avant correction, la mesure instrumentée était de **955 ticks (47,75 s)** ; la comparaison avec 5–15 ticks reste indicative et n'est pas une mesure à 3 blocs.
- **[FAIT]** Les logs instrumentés montrent `FLEE_termine` avec `ordre=ORDER_STAY` ; l'utilisateur n'a pas rapporté ce détail pour son test à 3 blocs.
- **[INCONNU]** Le délai exact `DANGER → FLEE` à 3 blocs n'a pas été mesuré ; aucun horodatage instrumenté à cette distance n'existe.

### D. Points non vérifiés après A23

- **[FAIT]** Le test fonctionnel à 3 blocs n'est **plus ouvert** : il est couvert par l'observation de l'utilisateur.
- **[INCONNU]** Le **délai exact à 3 blocs** reste non mesuré ; seule la fuite correcte est rapportée.
- **[INCONNU]** Le test sur serveur dédié, une session longue et plusieurs compagnons n'est pas couvert par cette observation solo.
- **[INCONNU]** La restauration de `ORDER_STAY` dans le test à 3 blocs de l'utilisateur n'est pas explicitement rapportée ; elle est prouvée dans les logs à 1,0–1,25 bloc.
- **[INCONNU]** Aucune vérification visuelle n'a été faite par l'agent ; l'observation visuelle vient de l'utilisateur.

### E. Tests et vérifications

- **[FAIT]** Aucune commande de build ou de test n'a été lancée pour A23 : c'est une mise à jour documentaire uniquement.
- **[FAIT]** Les résultats de A22 restent valides : **347 tests, 0 échec, 0 erreur, 0 ignoré** après les trois correctifs.
- **[FAIT]** Aucune trace temporaire n'a été ajoutée ou retirée par A23.

### F. Limites

- **[FAIT]** Le témoignage utilisateur ne contient ni tick, ni horodatage, ni distance mesurée : la valeur de 3 blocs est déclarative.
- **[HYPOTHÈSE]** La fuite observée correspond au chemin `DangerDecision.INSTALL_FLEE` déjà vérifié dans les logs ; l'utilisateur n'a pas fourni de trace permettant de l'affirmer.
- **[FAIT]** Aucun changement de code n'est associé à A23.

### G. Git

- **[FAIT]** Branche `master`, HEAD `b109f09` ; arbre modifié, rien de stagé.
- **[FAIT]** A23 ne modifie que `RAPPORT.md` ; les autres fichiers modifiés et non suivis sont ceux de A22.
- **[FAIT]** Aucun commit, staging, push, fetch, pull, merge, rebase, tag ou changement de branche.
- **[INCONNU]** État de `origin/master` : aucun `fetch` effectué.

### H. Revue externe ou décision de l'utilisateur

- **[DÉCISION]** L'utilisateur demande d'enregistrer son observation à 3 blocs comme vérification en conditions réelles et de la distinguer des mesures instrumentées.
- **[FAIT]** Cette observation est acceptée pour le comportement fonctionnel, sans chiffre de délai et sans mesure de distance par l'agent.
- **[PROPOSITION]** Si un chiffre à 3 blocs est requis, refaire une session instrumentée avec un zombie maintenu à 3 blocs et relever les ticks ; aucune session n'a été relancée pour A23.

## Addendum A24 — 2026-12-09 — C12/C15 : l'IA de fuite lit le snapshot et le senseur expose ses compteurs

### A. Informations générales

- **[DÉCISION]** Demande utilisateur du 2026-12-09 : traiter uniquement C12 (scan résiduel de `EntityAIFleeDanger`) et C15 (compteurs du senseur dans `/miyabi debug perf`), sans commit ni push.
- **[FAIT]** Branche `master`, HEAD `508957c`, arbre propre au départ. Aucune session en jeu, aucun client ni serveur lancé par l'agent.
- **[FAIT]** Périmètre modifié : `DangerSensor`, `EntityAIFleeDanger`, `BehaviorExecutor`, `SimulationHandler`, `CommandMiyabi`, `DangerSensorTest`, `PERFORMANCE.md` et cet addendum. Aucun autre comportement de jeu n'est modifié.

### B. Changements

- **[FAIT] C12 — cible partagée.** `DangerSensor.ScanResult` et `Snapshot` portent maintenant la position de la menace la plus proche (`threatX/Y/Z`) et le nombre d'entités examinées. `SimulationHandler.scanDanger` remplit ces champs pendant le seul parcours `getEntitiesWithinAABB` du danger.
- **[FAIT] C12 — l'IA ne rescanne plus.** `EntityAIFleeDanger` reçoit une source de snapshot fournie par `BehaviorExecutor` (`SimulationHandler.dangerSnapshot`). `shouldExecute` et `continueExecuting` lisent ce snapshot ; `flee()` utilise la position mémorisée. Aucun appel à `getEntitiesWithinAABB` ne subsiste dans le chemin normal de la tâche.
- **[FAIT] C12 — chemin de secours.** Le constructeur public à deux arguments garde l'ancien scan. Il n'est appelé nulle part dans `src/main/java` : `BehaviorExecutor` utilise le constructeur à trois arguments. Le secours sert donc à un appel direct hors du flux normal, pas au jeu courant.
- **[FAIT] C12 — constat de lecture.** Avant le correctif, le scan de l'IA avait lieu dans `shouldExecute`, à l'installation de la tâche (ou à chaque tentative de démarrage), et non dans `updateTask`. La formulation « à chaque tick d'exécution » de C12 était donc trop large ; le doublon à l'installation était réel.
- **[FAIT] C15 — compteurs.** `DangerSensor.Stats` expose les scans, les entités examinées, les résultats stockés, les résultats réutilisés, la durée du dernier scan, le pic de durée et les pics par tick. `resetCounters()` remet ces valeurs à zéro sans toucher aux snapshots ; `/miyabi debug perf reset` remet aussi le senseur à zéro.
- **[FAIT] C15 — sortie.** `/miyabi debug perf` ajoute trois lignes stables, au même format que l'ordonnanceur :
  `danger : scans N | entités N | dernier N µs | pic N µs`
  `danger cache : stockés N | réutilisés N`
  `danger pics : N scan(s)/tick | N entité(s)/scan | N entité(s)/tick`
- **[FAIT] Documentation.** `PERFORMANCE.md` §3.5c décrit désormais la lecture du snapshot par l'IA et l'exposition des compteurs ; la limite « l'IA garde son scan » est retirée.

### C. Résultats chiffrés

| Mesure | Avant (`508957c`) | Après |
|---|---|---|
| Scan d'entités par l'IA de fuite | 1 à l'installation d'une tâche `FLEE` ; 0 pendant `updateTask` | 0, le snapshot est lu |
| Scans du senseur | 0 à 4 par tick, selon l'échéance et le quota | 0 à 4 par tick, inchangé |
| Scans IA pour 4 compagnons qui fuient | 4, un par installation | 0 |
| Durée du dernier scan | non mesurée | exposée par `dernier ... µs` ; valeur réelle en jeu **[INCONNU]** |

- **[FAIT]** Une seule passe du senseur a lieu par tick ; elle peut scanner jusqu'à 4 profils. L'IA de fuite n'ajoute aucun scan. Le nombre de 4 après correction est donc le plafond du senseur, pas un scan par compagnon en fuite.
- **[FAIT]** Le test de compteurs utilise une horloge synthétique à **2 µs par scan** et **3 entités par scan** : 4 scans, 12 entités, pic de 4 scans/tick, pic de 3 entités/scan et 12 entités/tick. Ces valeurs prouvent le câblage des compteurs, pas une performance réelle.
- **[INCONNU]** Aucune durée réelle de scan, avant ou après, n'a été mesurée. Aucun test en jeu n'a été exécuté.

### D. Tests

- **[FAIT]** `DangerSensorTest` : le test de position vérifie `threatX/Y/Z`; `severalFleeConsumersReuseSnapshotsWithoutScanning` fait 104 lectures de snapshots pour 4 profils et vérifie que le nombre de scans reste 4 ; `countersReportScansEntitiesDurationCacheAndPeaks` vérifie les totaux, les pics, les réutilisations et les lignes de sortie ; `repeatedTickDoesNotScanTheSameCompanionTwice` vérifie qu'un second appel au même tick ne rescane pas.
- **[FAIT]** Les tests existants du senseur (plafond, quota, expiration, 64 profils, `DORMANT`, purge) passent sans modification de leurs attentes.
- **[FAIT]** `./gradlew spotlessApply build --offline` → `BUILD SUCCESSFUL` (1 min 2 s), checkstyle `Main` et `Test` verts.
- **[FAIT]** `./gradlew test --rerun-tasks --offline --console=plain` → `BUILD SUCCESSFUL` (1 min 30 s), **350 tests, 0 échec, 0 erreur, 0 ignoré** (347 avant, +3).

### E. Limites et points non vérifiés

- **[INCONNU] Jeu** : aucune fuite, aucun `FLEE` et aucune restauration de `ORDER_STAY` n'ont été observés après ce correctif. Le code de libération et de restauration n'a pas été modifié, mais il n'est pas prouvé en conditions réelles ici.
- **[INCONNU] Durée réelle** : le compteur de durée existe et est testé avec une horloge synthétique ; aucune valeur issue de `getEntitiesWithinAABB` en jeu n'est disponible.
- **[INCONNU] Secours** : le constructeur à deux arguments n'est pas exercé par les tests unitaires ni par le jeu ; son comportement est celui d'avant, avec un scan à l'installation.
- **[INCONNU] Snapshot périmé** : l'IA utilise la dernière position connue, qui peut avoir jusqu'à cinq ticks de retard en `FULL` (davantage en `NEAR`). La cible est rafraîchie au scan suivant ; aucun test en jeu ne mesure l'effet visuel.
- **[FAIT]** La borne `DECISION = 200 µs` reste provisoire ; C15 ne la resserre pas.
- **[FAIT]** Le plafond de 4 scans/tick et les intervalles 5/20 ticks restent inchangés.
- **[INCONNU]** Aucune vérification sur serveur dédié, longue session ou plusieurs compagnons en jeu.

### F. Git

- **[FAIT]** Branche `master`, HEAD `508957c` avant les modifications ; aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche.
- **[FAIT]** Fichiers modifiés : `CommandMiyabi.java`, `BehaviorExecutor.java`, `EntityAIFleeDanger.java`, `SimulationHandler.java`, `DangerSensor.java`, `DangerSensorTest.java`, `PERFORMANCE.md`, `RAPPORT.md`.
- **[FAIT]** Aucun fichier temporaire, journal, trace ou artefact de build ajouté au suivi.

### G. Revue externe ou décision de l'utilisateur

- **[DÉCISION]** L'utilisateur exécutera lui-même le test en jeu s'il le souhaite ; l'agent n'a pas lancé de session.
- **[PROPOSITION]** Lire `/miyabi debug perf` avant et après une fuite pour comparer les scans, les entités et la durée réelle, puis vérifier `FLEE` et le retour à `ORDER_STAY`.
- **[FAIT]** Aucun commit n'a été fait sans autorisation explicite.

## Addendum A25 — 2026-12-09 — C11 : péremption du danger consommé par l'IA de fuite

### A. Informations générales

- **[DÉCISION]** Demande utilisateur du 2026-12-09 : borner la durée de vie du danger, invalider une menace morte, retirée ou sortie d'un rayon, sans autre changement de comportement et sans commit ni push.
- **[FAIT]** Branche `master`, HEAD `038a955`, arbre propre au départ. Le client de développement n'a été ni relancé ni arrêté ; aucune tâche Gradle n'a échoué sur un fichier verrouillé.
- **[FAIT]** Périmètre modifié : `DangerSensor`, `EntityAIFleeDanger`, `BehaviorExecutor`, `SimulationHandler`, `DangerSensorTest` et cet addendum.

### B. Règle retenue

- **[FAIT] Règle.** Un snapshot est utilisable par l'IA de fuite si et seulement si les quatre conditions tiennent : c'est un `DANGER` avec position de menace, la menace est encore vivante et chargée, l'âge du scan est d'au plus `MAX_DANGER_AGE_TICKS`, et la menace est à `MAX_DANGER_DISTANCE_BLOCKS` blocs au plus du compagnon. La règle est la méthode pure `DangerSensor.isUsable`.
- **[FAIT] Âge maximal : `MAX_DANGER_AGE_TICKS = 50` ticks (2,5 s).** Deux cycles `NEAR` complets avec leur marge (2 × (20 + 5)) : un scan retardé par le quota ne périme pas un danger réel, et une fuite qui ne se confirme plus s'arrête au plus tard après 2,5 s.
- **[FAIT] Distance maximale : `MAX_DANGER_DISTANCE_BLOCKS = 24,0` blocs.** Le double du rayon de détection (12) ; c'est aussi plus que la distance d'arrêt de la fuite (20), donc une fuite normale ne se coupe pas elle-même, et une menace vraiment partie n'est plus suivie.
- **[FAIT] Menace morte ou retirée.** `ScanResult` et `Snapshot` portent `threatEntityId`. L'IA lit `worldObj.getEntityByID(id)` et refuse si l'entité est absente, morte ou `isDead`. C'est une lecture par identifiant, sans parcours d'entités : aucun scan ajouté.
- **[FAIT] Horloge commune.** Le snapshot mémorise son tick de scan (`scannedAtTick`), daté par `SimulationHandler.ticks`. `BehaviorExecutor` fournit `SimulationHandler.currentTicks()` comme source de tick : les deux valeurs viennent du même compteur. Un âge négatif (horloge remise en arrière) est refusé.
- **[FAIT] Application.** `EntityAIFleeDanger.shouldExecute` et `continueExecuting` passent par `usable(snapshot)` : un danger périmé ne démarre pas et arrête la fuite. Quand le danger est frais, la position mémorisée, la distance de fuite et le recalcul de chemin sont inchangés.
- **[FAIT] Pas d'autre changement.** `DangerSensor.status`, `DangerDecision` et l'arbitre ne changent pas : l'état `DANGER` reste conservateur pour la décision. Le plafond de 4 scans/tick et les intervalles 5/20 ticks sont inchangés.

### C. Tests

- **[FAIT]** Six tests ajoutés à `DangerSensorTest` : danger frais accepté (y compris à l'âge limite exact), danger trop vieux rejeté (un tick après la limite), menace morte rejetée avec un tick frais, menace hors rayon rejetée (bord à 24 blocs accepté, 25 rejeté), snapshot rafraîchi juste à temps accepté au tick qui rejette l'ancien, snapshot absent rejeté et identifiant de menace conservé.
- **[FAIT]** `./gradlew spotlessApply build --offline` → `BUILD SUCCESSFUL` (1 min 22 s), checkstyle `Main` et `Test` verts.
- **[FAIT]** `./gradlew test --rerun-tasks --offline --console=plain` → `BUILD SUCCESSFUL` (1 min 23 s), **356 tests, 0 échec, 0 erreur, 0 ignoré** (350 avant, +6).

### D. Limites et points non vérifiés

- **[FAIT — témoignage utilisateur, non instrumenté] Jeu** : le scénario C11 a été testé par l'utilisateur sur le build `7d57128` (clôture en fin d'addendum). Sont couverts : fuite à environ 3 blocs, arrêt sur menace disparue, retour `ORDER_STAY`, menace à plus de 24 blocs. Ne sont pas couverts : aucun délai chiffré, aucun compteur `debug perf`, aucune mesure de la fenêtre `FLEE` ; une seule session, un seul client, pas de serveur dédié, pas de multi-compagnons.
- **[FAIT] Fenêtre d'intention.** `DangerDecision` n'est pas modifié : après péremption, le réflexe `FLEE` peut rester dans l'arbitre jusqu'au prochain `SAFE` frais, alors que la tâche ne s'installe plus. La fenêtre est bornée par un intervalle de scan (5 ou 20 ticks plus marge), mais elle n'est pas mesurée en jeu. La libérer demanderait de changer la politique, hors périmètre de C11.
- **[INCONNU] Snapshot sans identifiant** : un scan sans `threatEntityId` (constructeur de secours, tests) n'est pas filtré par le contrôle de vivacité ; seuls l'âge et la distance s'appliquent. Aucun test ne couvre ce mélange.
- **[INCONNU]** Aucune vérification sur serveur dédié, avec plusieurs compagnons ou sur une longue session.
- **[FAIT]** La distance et l'âge sont vérifiés par calcul pur ; aucune mesure de temps réel n'est ajoutée.

### E. Git

- **[FAIT]** Branche `master`, HEAD `038a955` avant les modifications ; aucun staging, fetch, pull, merge, rebase ou changement de branche avant l'accord de l'utilisateur.
- **[FAIT]** Fichiers du commit : `DangerSensor.java`, `EntityAIFleeDanger.java`, `BehaviorExecutor.java`, `SimulationHandler.java`, `DangerSensorTest.java`, `RAPPORT.md`.
- **[FAIT]** Aucun fichier temporaire ni artefact de build ajouté au suivi : `git status` ne montre que ces six fichiers.
- **[DÉCISION]** Commit et push autorisés le 2026-12-09 : un seul commit, message `fix(danger): périmer le snapshot de fuite`, sur `origin/master`. Le préfixe `fix` remplace `perf` : ce commit corrige une fuite sur donnée périmée, il n'accélère rien. Le hash est celui de ce commit (`git log -1`).

### F. Revue externe ou décision de l'utilisateur

- **[DÉCISION]** L'utilisateur a autorisé le commit et le push de C11 le 2026-12-09.
- **[FAIT]** Aucun commit n'a été fait avant cette autorisation. Aucun push forcé, aucune réécriture d'historique.
- **[FAIT — témoignage utilisateur, non instrumenté] Clôture C11.** Test en jeu du build `7d57128` rapporté par l'utilisateur le 2026-12-09 : avec un zombie à 3 blocs, la fuite se déclenche comme avant ; quand la menace disparaît, la fuite s'arrête et `ORDER_STAY` revient ; avec un zombie qui s'éloigne à plus de 24 blocs, même résultat. Aucun délai chiffré, aucun compteur et aucun log n'ont été fournis : l'arrêt est décrit comme rapide et sous le plafond de 2,5 s, mais il n'est pas mesuré par l'agent.

## Addendum A26 — 2026-12-09 — C4 : WARN unique à la quarantaine ; C8 : risque de faux positif `EMOTIONS` examiné

### A. Informations générales

- **[DÉCISION]** Demande utilisateur du 2026-12-09 : traiter C4 (quarantaine silencieuse) puis C8 (faux positif `EMOTIONS`), un seul chantier à la fois, avec tests complets et documentation, sans commit.
- **[FAIT]** Branche `master`, HEAD `d48a26e`, arbre propre au départ. Aucune session en jeu, aucun client ni serveur lancé par l'agent. État distant **[INCONNU]** sans `fetch`.
- **[FAIT]** Périmètre modifié : `CompanionScheduler.java`, `SimulationHandler.java`, `CompanionSchedulerTest.java`, `PERFORMANCE.md`, `RAPPORT.md`. Aucun autre fichier, aucun test existant modifié, aucun commit.

### B. Changements

- **[FAIT] C4 — notification à la source.** `CompanionScheduler` expose une interface `QuarantineListener` et un constructeur à quatre arguments. `CostEstimator.record` ne rend vrai qu'au **passage** à l'état quarantiné ; l'ordonnanceur appelle le receveur à ce moment seulement. Un épisode produit donc une notification, pas une par tick ni une par mesure au-dessus du seuil.
- **[FAIT] C4 — constructeur compatible.** Le constructeur à trois arguments est conservé et délègue avec un receveur nul : les tests et les appelants existants restent valides, et l'ordonnanceur reste sans dépendance Minecraft.
- **[FAIT] C4 — ligne de journal.** `SimulationHandler` passe `this::warnQuarantine` et écrit un `WARN` unique par épisode : type de travail, nombre de mesures consécutives, seuil (2 × pire cas), dernière mesure, et rappel de `/miyabi debug perf`. Le texte n'est construit qu'à cet instant : aucun formatage ni allocation quand la quarantaine ne change pas.
- **[FAIT] C4 — compteurs inchangés.** `quarantinedSkips`, la liste des types de `snapshot()` et les lignes de `/miyabi debug perf` gardent leur sens et leur nom. Aucun compteur n'est ajouté ni retiré.
- **[FAIT] C4 — épisode et relance.** Un type quarantiné n'est plus exécuté, donc plus mesuré ; il ne peut pas notifier une seconde fois. `clearQuarantine` (non appelé en jeu) ouvre un nouvel épisode ; une relance du monde recrée l'ordonnanceur et réarme le premier `WARN`.
- **[FAIT] C8 — risque examiné, non corrigé.** Le seuil de quarantaine d'`EMOTIONS` est 80 µs, sous le p95 mesuré de 171 µs (addendum A2, 206 mesures). Le déclencheur réel est une série de **cinq mesures consécutives** après trois mesures de chauffe, et cette série n'a jamais été observée. Aucune mesure par type ni compteur de série n'existe aujourd'hui : relever le seuil ou changer la politique sans données serait un réglage à l'aveugle. Le risque et les données manquantes sont documentés dans `PERFORMANCE.md` §3.2 point 3 et §9 ; aucun code de C8 n'est modifié.

### C. Explication du code

- **[FAIT] Interface et rappel.** `QuarantineListener` est un contrat : une méthode `onQuarantine(WorkKind, long)`. Java appelle l'implémentation fournie (`this::warnQuarantine`, une référence de méthode) au moment du passage en quarantaine. C'est l'équivalent d'un pointeur de fonction en C ou d'un `callback` en Python, mais vérifié par le compilateur.
- **[FAIT] Booléen de transition.** `record` rend `true` uniquement quand cette mesure met le type en quarantaine. L'ordonnanceur teste ce booléen ; la comparaison `&&` évite tout travail quand rien ne change. Le coût en régime normal est un test de booléen, sans chaîne ni objet.
- **[FAIT] Pourquoi pas le journal dans l'ordonnanceur.** La classe reste pure et testable sans monde ; le journal du mod (`MiyabiCompanions.LOG`, log4j/Forge) est utilisé là où il existe déjà, côté serveur (`SimulationHandler`).

### D. Tests et vérifications

- **[FAIT]** `CompanionSchedulerTest.quarantineNotifiesOncePerEpisode` : 200 ticks, 10 passes d'émotions à 100 µs ; le receveur est appelé **une** fois, avec `EMOTIONS` et 100 µs ; la liste de `snapshot()` contient `émotions`. Les besoins et décisions sont pré-quarantinés pour isoler le type observé.
- **[FAIT]** `CompanionSchedulerTest.anIsolatedOvershootDoesNotNotify` : trois mesures à 20 µs, une à 100 µs, puis retour à 20 µs ; aucune notification, aucun saut compté, aucune quarantaine.
- **[FAIT]** `./gradlew test --tests 'com.miyabi.companions.sim.scheduler.CompanionSchedulerTest' --offline` → `BUILD SUCCESSFUL`.
- **[FAIT]** `./gradlew spotlessApply build --offline` → `BUILD SUCCESSFUL` (9 s), checkstyle `Main` et `Test` inclus.
- **[FAIT]** `./gradlew test --rerun-tasks --offline --console=plain` → `BUILD SUCCESSFUL` (29 s), **358 tests, 0 échec, 0 erreur, 0 ignoré** (356 avant, +2).
- **[FAIT]** Le premier passage a échoué sur une attente trop large du test isolé (`quarantinedSkips` lisait aussi les deux types pré-quarantinés) ; le test a été corrigé, pas le code de production.

### E. Limites et points non vérifiés

- **[INCONNU] Jeu** : aucun `WARN` réel n'a été observé, aucune session lancée. Le test vérifie la notification unique ; `SimulationHandler` la traduit en une ligne `WARN`, mais la ligne de journal elle-même n'est pas capturée par un test.
- **[INCONNU] C8** : la fréquence réelle des séries de cinq mesures au-dessus de 80 µs, la part de GC et le comportement sur serveur dédié ou avec plusieurs compagnons ne sont pas mesurés. `/miyabi debug perf` n'expose ni coût par type ni série courante ; l'instrumentation nécessaire n'est pas ajoutée.
- **[FAIT]** Aucune commande en jeu ne lève une quarantaine : une relance du monde est le seul réarmement. Une quarantaine à tort coupe le type jusqu'à cette relance, mais le `WARN` la rend visible.
- **[FAIT]** Le receveur est appelé depuis le fil serveur, dans le bloc `finally` de la mesure ; une exception du receveur remonterait au `catch` de `pass()` et interromprait le tick. Le journal ne lève pas en pratique.

### F. Git

- **[FAIT]** Branche `master`, HEAD `d48a26e` ; aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche.
- **[FAIT]** Fichiers modifiés : `CompanionScheduler.java`, `SimulationHandler.java`, `CompanionSchedulerTest.java`, `PERFORMANCE.md`, `RAPPORT.md`.
- **[FAIT]** Aucun fichier temporaire, journal ou artefact de build ajouté au suivi.

### G. Revue externe ou décision de l'utilisateur

- **[DÉCISION]** L'utilisateur a demandé C4 puis C8 le 2026-12-09, sans commit.
- **[FAIT]** Aucune revue externe sollicitée ni reçue.
- **[PROPOSITION]** Pour C8, si l'utilisateur veut trancher : soit conserver le seuil actuel et collecter d'abord les données listées dans `PERFORMANCE.md` §9, soit relever le seuil de `EMOTIONS` — cette seconde option est une décision de performance, pas une correction démontrée.

## Addendum A27 — 2026-12-09 — C9 : renommage du compteur de série ; C10 : règle des huit exécutions écrite

### A. Informations générales

- **[DÉCISION]** Demande utilisateur du 2026-12-09 : traiter C9 (nommage) puis C10 (règle non écrite), sans changement de comportement et sans commit.
- **[FAIT]** Branche `master`, HEAD `8a49967`, arbre propre au départ. Aucune session en jeu, aucun client ni serveur lancé. État distant **[INCONNU]** sans `fetch`.
- **[FAIT]** Périmètre modifié : `CostEstimator.java`, `PERFORMANCE.md`, `RAPPORT.md`. Aucun test modifié, aucune constante modifiée.

### B. Changements

- **[FAIT] C9 — ce que la valeur compte.** `overThreshold` comptait les mesures **consécutives** au-dessus du seuil de quarantaine, remises à zéro par toute mesure sous le seuil ; le nom ne disait ni « consécutives » ni « compteur ». Il devient `consecutiveOverThreshold`, champ privé de `CostEstimator`, dans les six usages du fichier.
- **[FAIT] C9 — rien d'autre renommé.** Aucune constante, méthode, commande ou clé de configuration ne change. Le champ est privé, non sérialisé, absent de `/miyabi debug perf` (qui expose `quarantinedSkips` et la liste des types) et absent des tests : aucune compatibilité n'est cassée.
- **[FAIT] C10 — règle écrite près de la constante.** La Javadoc de `QUARANTINE_STREAK` dit maintenant qu'avec les `WARMUP_SAMPLES` mesures de chauffe, un type pathologique s'exécute au plus huit fois (3 + 5) avant la quarantaine, puis n'est plus ordonné.
- **[FAIT] C10 — règle écrite dans `PERFORMANCE.md`.** §3.2 point 3 ajoute que l'épisode s'exécute au plus huit fois, puis que le type est coupé, plus mesuré, et le reste jusqu'à investigation. La valeur `5` et la valeur `3` ne changent pas.

### C. Explication du code

- **[FAIT] Série, pas total.** Le compteur repart de zéro dès qu'une mesure repasse sous le seuil : c'est une série consécutive, pas un cumul. Le renommage rend cette propriété lisible sans changer l'algorithme.
- **[FAIT] Champ privé.** `consecutiveOverThreshold` n'est lu que dans `record`, `clearQuarantine` et `reset`. Un renommage de champ privé ne touche ni le bytecode public, ni la sauvegarde NBT, ni les paquets.
- **[FAIT] Huit, d'où vient le chiffre.** Trois mesures sont ignorées (chauffe), puis cinq dépassements consécutifs déclenchent la quarantaine : 3 + 5 = 8 exécutions au plus. La neuvième n'a pas lieu : le type est déjà coupé et le scheduler le saute avant de l'exécuter.

### D. Tests et vérifications

- **[FAIT]** `grep -rn "\boverThreshold\b" --include=*.java .` → aucune occurrence hors `RAPPORT.md` historique.
- **[FAIT]** `./gradlew test --rerun-tasks --offline --console=plain` → `BUILD SUCCESSFUL` (29 s), **358 tests, 0 échec, 0 erreur, 0 ignoré** (aucun test ajouté ni modifié).
- **[FAIT]** `git diff --stat` : `CostEstimator.java` (+16/−9, renommage et Javadoc) et `PERFORMANCE.md` (+2/−1). Aucun autre changement.

### E. Limites et points non vérifiés

- **[FAIT]** Aucun changement de comportement : le renommage est interne et la règle documentée décrit le code existant.
- **[INCONNU] Jeu** : aucune session lancée ; la règle des huit exécutions n'a pas été observée en conditions réelles.
- **[FAIT]** Les mentions de `overThreshold` dans l'entrée `INT-20261207-02` (section C et addendum A3) restent telles quelles : le rapport est immuable, le nouveau nom vaut pour le code courant.

### F. Git

- **[FAIT]** Branche `master`, HEAD `8a49967` ; aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche.
- **[FAIT]** Fichiers modifiés : `CostEstimator.java`, `PERFORMANCE.md`, `RAPPORT.md`. Aucun fichier non suivi, aucun journal ni artefact de build.

### G. Revue externe ou décision de l'utilisateur

- **[DÉCISION]** L'utilisateur a demandé C9 puis C10 sans commit le 2026-12-09.
- **[FAIT]** Aucune revue externe sollicitée ni reçue.

## Addendum A28 — 2026-12-09 — Instrumentation de mesure et protocole de session unique

### A. Informations générales

- **[DÉCISION]** Demande utilisateur du 2026-12-09 : exposer par type le p95 et la plus longue série au-dessus du seuil, compter les `WARN` de quarantaine, écrire une session de test unique couvrant les points non vérifiés (serveur dédié, 4 compagnons, quarantaine, délai à 3 blocs), sans commit.
- **[FAIT]** Branche `master`, HEAD `2ceeefb`, arbre propre au départ. Aucune session en jeu, aucun serveur ni client lancé. État distant **[INCONNU]** sans `fetch`.
- **[FAIT]** Fichiers touchés : `CostEstimator.java`, `CompanionScheduler.java`, `PerfSnapshot.java`, `SimulationHandler.java`, `CommandMiyabi.java`, `CostEstimatorTest.java`, `CompanionSchedulerTest.java`, `PERFORMANCE.md`, `docs/TEST_SESSION.md` (nouveau), `RAPPORT.md`.

### B. Nouveaux compteurs

- **[FAIT] p95 par type.** `CostEstimator` tient un histogramme borné, 128 seaux de 16 µs plus un seau de débordement, par type. Seules les mesures **après la chauffe** et **après un reset explicite** sont comptées. `p95Micros` rend la borne haute du seau du 95e percentile ; au-delà de 2 048 µs, l'affichage précède la valeur de `≥`.
- **[FAIT] Plus longue série.** `longestStreak` retient le maximum de `consecutiveOverThreshold` observé dans la fenêtre. Une mesure sous le seuil remet la série courante à zéro, pas le maximum.
- **[FAIT] Compteur de WARN.** `CompanionScheduler` compte les notifications effectivement émises, donc les lignes `WARN`, depuis le dernier reset. Le compteur n'augmente pas si un type est déjà en quarantaine.
- **[FAIT] Fenêtre fermée au départ.** Tant qu'aucun `/miyabi debug perf reset` n'a eu lieu, les quatre lignes affichent `n/d (reset requis)` : aucune valeur n'est collectée ni montrée. Le reset ouvre la fenêtre, remet les compteurs à zéro **et lève les quarantaines** ; le message du chat le dit.
- **[FAIT] Coût nul sans reset.** Hors fenêtre, `record` ne paie qu'un test de booléen ; aucune chaîne, aucun objet, aucun appel d'horloge supplémentaire. Le formatage des lignes n'a lieu qu'à l'affichage de la commande.
- **[FAIT] Sortie stable.** Les lignes existantes (`profils suivis`, `ticks`, `plafond`, `budget`, `quarantaine`) et `quarantinedSkips` gardent leur nom. Les nouvelles lignes s'ajoutent à la suite : une par type, puis `quarantaine WARN`.

### C. Diagnostic en jeu

- **[FAIT] Quarantaine forcée.** `/miyabi debug quarantine <besoins|émotions|décision>` coupe un type et émet un seul `WARN`. Un second appel répond « déjà en quarantaine » et n'émet rien. Le retour à l'état sain passe par `/miyabi debug perf reset`.
- **[FAIT] Délai de fuite au tick.** `SimulationHandler` mémorise le tick d'installation du réflexe et le tick du scan qui a vu la menace, puis le tick de levée et le tick du premier scan sûr. `/miyabi debug perf` affiche `installée au tick I (scan D, +N tick(s)) | levée au tick R (scan sûr S, +M tick(s))`. Aucune sonde temporaire, aucune horloge murale.
- **[FAIT] Remise à zéro.** `resetPerfCounters` efface aussi ces quatre ticks : une mesure de délai commence toujours après un reset.

### D. Protocole

- **[FAIT]** `docs/TEST_SESSION.md` décrit une session unique, ordonnée, avec les commandes exactes et ce qu'il faut lire : état propre et verrou, quatre compagnons, quatre menaces et plafond de scans, quarantaine forcée et `WARN` unique, délai à 3 blocs au tick, p95 C8, nettoyage.
- **[FAIT]** Durée annoncée : **10 à 12 minutes de jeu**, 15 minutes avec le démarrage. Serveur dédié `./gradlew runServer --offline`, client `./gradlew runClient --offline`, connexion `127.0.0.1`, `op <pseudo>` dans la console.
- **[FAIT]** La famine n'est pas couverte par la session : avec quatre compagnons et 2 000 µs de budget, elle ne peut pas se produire (il faut 100 refus consécutifs). Le document le dit et renvoie au test unitaire `forcedWorkResetsTheStarvationCounter`.
- **[FAIT]** `EULA` : `run/server/eula.txt` contient déjà `eula=true`, accepté par l'utilisateur lors d'une session antérieure ; l'agent ne l'a pas modifié.

### E. Tests et vérifications

- **[FAIT]** Quatre tests ajoutés : `windowStatsStayUnavailableBeforeReset`, `p95AndLongestStreakAreMeasuredInsideTheWindow`, `workStatsAreHiddenUntilReset`, `forcedQuarantineWarnsOnceAndResetClearsIt`.
- **[FAIT]** Premier passage : deux échecs de test, causes identifiées et corrigées dans les tests, pas dans le code de production — les 100 mesures à 100 µs déclenchaient la quarantaine et coupaient la collecte ; la quarantaine forcée était lue avant l'ouverture de la fenêtre.
- **[FAIT]** `./gradlew spotlessApply build --offline` → `BUILD SUCCESSFUL` (12 s), checkstyle `Main` et `Test` inclus.
- **[FAIT]** `./gradlew test --rerun-tasks --offline --console=plain` → `BUILD SUCCESSFUL` (24 s), **362 tests, 0 échec, 0 erreur, 0 ignoré** (358 avant, +4).

### F. Limites et points non vérifiés

- **[INCONNU] Jeu** : aucun compteur, aucun `WARN`, aucun délai n'a été observé en jeu. Le protocole n'a pas été exécuté ; il est écrit pour une session à venir.
- **[FAIT] Précision du p95.** La valeur est la borne haute d'un seau de 16 µs, pas une valeur exacte ; elle suffit à comparer 171 µs à 80 µs, pas à mesurer une différence de quelques microsecondes. Le p95 est celui de la fenêtre, pas de la session entière.
- **[FAIT] Famine et remise après forçage** : non observables dans la session prévue ; couvertes par le test unitaire uniquement.
- **[FAIT] Plateau de scans** : le pic de 4 scans/tick est attendu parce que quatre profils créés ensemble ont la même échéance ; le protocole demande de noter toute valeur inférieure au lieu de la supposer.
- **[INCONNU] Serveur dédié, quatre compagnons, plusieurs joueurs, longue durée** : aucune mesure réelle avant la session.

### G. Git

- **[FAIT]** Branche `master`, HEAD `2ceeefb` ; aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche.
- **[FAIT]** Aucun journal, monde de test ou artefact de build ajouté au suivi ; `docs/TEST_SESSION.md` est le seul fichier nouveau.

### H. Revue externe ou décision de l'utilisateur

- **[DÉCISION]** L'utilisateur a demandé l'instrumentation et le protocole le 2026-12-09, sans commit.
- **[FAIT]** Aucune revue externe sollicitée ni reçue.
- **[PROPOSITION]** Après la session, consigner les chiffres (p95, séries, délais) dans un addendum daté ; ne rien modifier avant lecture des résultats.

## Addendum A29 — 2026-12-09 — `/miyabi debug perf` journalisé ; horloge du délai de fuite unifiée

### A. Informations générales

- **[DÉCISION]** Demande utilisateur du 2026-12-09 : journaliser chaque exécution de `/miyabi debug perf` avec un préfixe stable, corriger le mélange d'horloges du délai de fuite avec un test, puis redémarrer serveur et client. Sans commit.
- **[FAIT]** Branche `master`, HEAD `e731b38`, arbre propre au départ. Le serveur et le client de la session précédente tournaient encore pendant la modification ; ils ont été arrêtés et relancés après les tests.
- **[FAIT]** Fichiers touchés : `CommandMiyabi.java`, `SimulationHandler.java`, `FleeTiming.java` (nouveau), `FleeTimingTest.java` (nouveau), `RAPPORT.md`.

### B. Journalisation de la commande

- **[FAIT] En-tête stable.** Chaque exécution écrit d'abord `[PERF] tick <n>`, où `<n>` est `SimulationHandler.currentTicks()`. Un `grep '\[PERF\]'` isole le bloc ; l'en-tête le sépare de l'exécution suivante.
- **[FAIT] Une ligne par valeur.** Toutes les lignes affichées au joueur sont aussi écrites une par une avec le préfixe `[PERF] ` : ordonnanceur, moyenne, profils, plafond, budget, quarantaine, les trois lignes par type, les trois lignes de danger et la ligne de fuite.
- **[FAIT] Même logger, niveau INFO.** `MiyabiCompanions.LOG.info`, le logger des autres messages du mod. Le reset écrit `[PERF] tick <n> | reset`.
- **[FAIT] Coût.** Le chemin n'est pris que dans `debugPerf`, appelée par la commande. Aucun travail ajouté au tick ni au chemin chaud.

### C. Correction de l'horloge

- **[FAIT] Cause du `+8773`.** L'installation et la levée prenaient `worldTick` (âge du monde, 22 171), tandis que le tick de scan venait du senseur alimenté par `ticks` (compteur de session, 13 398). L'écart affiché était le décalage entre les deux horloges, pas un délai.
- **[FAIT] Une seule source.** Nouvelle classe pure `FleeTiming`, construite avec `this::currentTicks`. `install(scanTick)` et `release(scanTick)` lisent tous deux cette horloge ; le senseur reçoit déjà ce même `ticks`. `SimulationHandler` ne passe plus `worldTick`.
- **[FAIT] Affichage.** `fleeTimingLine()` délègue à `FleeTiming.line()` ; les écarts `+N` et `+M` sont maintenant calculés dans une seule unité. `clear()` est appelé au chargement, au déchargement et par `/miyabi debug perf reset`.
- **[FAIT] Test.** `FleeTimingTest.installAndReleaseReadTheSameInjectedClock` utilise une horloge mutable : installation lue à 1 002 avec scan 1 000 (écart 2), levée lue à 1 042 avec scan sûr 1 040 (écart 2). Si une borne venait d'une autre horloge, ces valeurs seraient fausses. Deux autres tests couvrent la levée sans installation et l'horloge nulle.

### D. Tests et vérifications

- **[FAIT]** `./gradlew spotlessApply build --offline` → `BUILD SUCCESSFUL` (1 min 43 s), checkstyle `Main` et `Test` inclus.
- **[FAIT]** **365 tests, 0 échec, 0 erreur, 0 ignoré** (362 avant, +3).

### E. Limites et points non vérifiés

- **[INCONNU] Jeu** : la ligne `[PERF]` n'a pas encore été lue dans un journal réel ; elle le sera à la première commande de la prochaine session.
- **[FAIT] Précision** : `currentTicks()` est un compteur de session, pas l'âge du monde ; il repart de zéro à chaque chargement. Les écarts restent valides tant que le serveur ne recharge pas le monde entre deux bornes.
- **[FAIT] Anciennes valeurs** : les `+8773` et `+8774` lus à 01:04 et 01:05 sont faux et ne doivent pas être consignés comme délais.

### F. Git

- **[FAIT]** Branche `master`, HEAD `e731b38` ; aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche.
- **[FAIT]** Aucun journal, monde de test ou artefact de build ajouté au suivi.

### G. Revue externe ou décision de l'utilisateur

- **[DÉCISION]** L'utilisateur a demandé les deux corrections et le redémarrage le 2026-12-09.
- **[FAIT]** Aucune revue externe sollicitée ni reçue.

## Addendum A30 — 2026-12-09 — Session de mesure en jeu : C8, scans et délai de fuite

### A. Informations générales

- **[DÉCISION]** Demande utilisateur du 2026-12-09 : consigner la session en jeu comme témoignage, puis commiter et pousser l'instrumentation et la correction d'horloge.
- **[FAIT]** Session sur serveur dédié réel (`./gradlew runServer`), client `./gradlew runClient`, connexion `127.0.0.1`, monde `world`, mod `e731b38-master+e731b38907-dirty`. Journaux : `/tmp/miyabi-server-session2.log` et `/tmp/miyabi-client-session2.log`.
- **[FAIT — témoignage utilisateur]** Ulrich a joué la session : quatre compagnons, des zombies placés près d'eux, puis `/miyabi debug perf`. La distance exacte des zombies n'est pas journalisée ; elle reste déclarative.
- **[FAIT]** Les chiffres ci-dessous sont lus dans le journal du serveur, pas recopiés d'un écran.

### B. Fenêtre de mesure

- **[FAIT]** Reset au tick **6731** (01:23:33), lectures aux ticks **10521** (01:26:43) et **10813** (01:26:57).
- **[FAIT]** Fenêtre : 3 790 ticks, soit **3 min 10 s**. **711 mesures** par type à la première lecture, **767** à la seconde.
- **[FAIT]** Profils suivis : 8 (FULL **4** | NEAR 0 | DORMANT 4). Les quatre compagnons chargés sont `FULL` ; les quatre `DORMANT` sont d'anciens profils non chargés. `NEAR` reste 0, faute de compagnon chargé loin du joueur.

| Type | p95 | Série max | Mesures | Seuil |
|---|---|---|---|---|
| besoins | 64 µs | 2 | 711 → 767 | 120 µs |
| émotions | 48 µs puis 32 µs | 1 | 711 → 767 | 80 µs |
| décision | 80 µs | 1 | 710 → 766 | 400 µs |

- **[FAIT]** `quarantaine WARN : 0 (depuis le dernier reset)`, `quarantaine : aucune`, aucune ligne `WARN` de quarantaine. Aucune quarantaine naturelle ni forcée.
- **[FAIT]** Budget 2000 µs/tick ; dette 0 ; refusés 2 ; forcés 0 ; dépassements 4. Moyenne 238 puis 226 µs/tick.

### C. Scans et délai de fuite

- **[FAIT]** `danger pics : 3 scan(s)/tick | 2 entité(s)/scan | 4 entité(s)/tick` aux deux lectures. Le plafond de 4 est respecté ; il n'est jamais atteint exactement.
- **[FAIT]** Scans cumulés : 2 858 puis 3 092 ; entités examinées : 577 puis 652 ; cache : 1 540 puis 1 880 réutilisations.
- **[FAIT]** Fuite 1 : installation au tick **8740** (scan **8737**, **+3 tick(s)**) ; levée au tick **8760** (scan sûr **8757**, **+3 tick(s)**).
- **[FAIT]** Fuite 2 : installation au tick **10620** (scan **10620**, **+0 tick(s)**) ; levée au tick **10700** (scan sûr **10697**, **+3 tick(s)**).
- **[FAIT]** Les deux bornes viennent maintenant de la même horloge : les `+N` sont valides. Installation → levée : **20 ticks** puis **80 ticks**. Le moment où la menace a disparu n'est pas journalisé.

### D. Conclusion C8

- **[FAIT]** Avec 4 compagnons `FULL`, des zombies et 767 mesures, la série maximale d'`émotions` reste à **1**, contre **5** nécessaires. Le p95 est de **32 à 48 µs**, sous le seuil de **80 µs**. Aucun `WARN`.
- **[FAIT]** Le risque de faux positif **n'est pas réalisé** dans ce scénario. Le seuil de 80 µs est conservé : la marge observée est large (1 contre 5).
- **[FAIT]** Ce résultat ne se compare pas directement au p95 de 171 µs de l'addendum A2 : cette mesure ancienne incluait le démarrage à froid et des pics de GC, alors que la fenêtre actuelle commence après reset et après chauffe.

### E. Point à surveiller

- **[FAIT]** Un tick a coûté **10 858 µs** et un travail isolé **8 339 µs** juste après le chargement du monde ; 4 dépassements, maximum 8 858 µs.
- **[HYPOTHÈSE]** Génération de chunks, chargement de classes ou pause de GC au démarrage. Aucun profileur n'a été lancé : la cause reste inconnue.
- **[PROPOSITION]** Relever ce point lors d'une session longue, avec la même fenêtre de mesure, avant de conclure à une régression.

### F. Limites

- **[INCONNU]** Un seul joueur, quatre compagnons, une fenêtre de 3 min 10 s : pas de charge lourde, pas de longue session, pas de serveur chargé.
- **[INCONNU]** Aucune quarantaine naturelle observée : le seuil n'a pas été éprouvé par une vraie pathologie.
- **[INCONNU]** Le retour de `ORDER_STAY` après la fuite n'a pas été observé ni journalisé.
- **[INCONNU]** La distance exacte des zombies (3 blocs) vient du témoignage, pas du journal.
- **[FAIT]** `NEAR` reste à 0 ; le niveau n'a pas été exercé dans cette session.

### G. Git

- **[FAIT]** Aucun commit pendant la session. Les trois commits de l'instrumentation, de l'horloge et de cette documentation sont faits ensuite, sur `master`, sans force.
- **[FAIT]** Fichiers concernés : `CommandMiyabi.java`, `SimulationHandler.java`, `FleeTiming.java` (nouveau), `FleeTimingTest.java` (nouveau), `RAPPORT.md`.

### H. Revue externe ou décision de l'utilisateur

- **[DÉCISION]** L'utilisateur a autorisé la consignation de la session et le commit le 2026-12-09.
- **[FAIT]** Aucune revue externe sollicitée ni reçue.

## Addendum A31 — 2026-12-10 — Retour de l'ordre `FOLLOW` après une fuite, observé par l'utilisateur

### A. Informations générales

- **[DÉCISION]** Demande utilisateur du 2026-12-10 : consigner une observation de jeu, sans code, sans test et sans commit.
- **[FAIT]** A30 est déjà commité (`7a817c3`). Une entrée est immuable : cette observation prend donc la forme d'un addendum daté, et non d'une réécriture de A30.

### B. Résumé des travaux

- **[FAIT — témoignage utilisateur, non instrumenté]** En mode `FOLLOW`, Ulrich a vu un compagnon fuir à cause d'un zombie, puis revenir à sa position de suivi.
- **[INCONNU]** Aucun tick, aucune distance, aucun nombre de zombies et aucune ligne de journal n'accompagnent cette observation : elle est visuelle et déclarative.

### C. Modifications du code

- **[FAIT]** Aucune. Aucun test ajouté, aucun serveur ni client relancé.

### D. Architecture et sécurité

- **[FAIT]** L'observation ne met en cause ni l'autorité serveur ni les transitions de cycle de vie : elle porte sur le comportement de l'ordre `FOLLOW` après une fuite.
- **[HYPOTHÈSE]** Le retour visuel correspond à la reprise de l'ordre par l'IA ; aucun compteur ne le prouve.

### E. Tests et vérifications

- **[FAIT]** Aucune vérification exécutée pour cet addendum.
- **[INCONNU]** Le retour n'est pas journalisé : impossible de dater l'événement ou de mesurer le délai.

### F. Problèmes et limites

- **[FAIT]** A30·F notait : « Le retour de `ORDER_STAY` après la fuite n'a pas été observé ni journalisé ». Cette observation concerne `FOLLOW`, pas `ORDER_STAY`.
- **[FAIT]** Le retour en `FOLLOW` est désormais **observé** ; le retour de `ORDER_STAY` après une fuite reste **non observé**.
- **[INCONNU]** Un seul cas visuel ne prouve pas que le retour est systématique.

### G. Git

- **[FAIT]** Seul `RAPPORT.md` est modifié ; aucun commit.

### H. Revue externe ou décision de l'utilisateur

- **[DÉCISION]** Témoignage fourni par l'utilisateur le 2026-12-10.
- **[FAIT]** Aucune revue externe sollicitée ni reçue.

**Périmètre de revue** : la ligne de témoignage en B, sa portée exacte en F, et l'absence de mesure ou de code.

## Addendum A32 — 2026-12-10 — Retour de l'ordre `STAY` après une fuite, observé par l'utilisateur

### A. Informations générales

- **[DÉCISION]** Demande utilisateur du 2026-12-10 : consigner une seconde observation de jeu, sans code, sans test et sans commit.
- **[FAIT]** A31 est déjà commité (`570775e`). Une entrée est immuable : cette observation prend la forme d'un addendum daté, distinct de A31.

### B. Résumé des travaux

- **[FAIT — témoignage utilisateur, non instrumenté]** En mode `STAY`, Ulrich a vu un compagnon fuir à cause d'un zombie, puis revenir à sa position d'attente.
- **[INCONNU]** Aucun tick, aucune distance, aucun nombre de zombies et aucune ligne de journal n'accompagnent cette observation : elle est visuelle et déclarative.

### C. Modifications du code

- **[FAIT]** Aucune. Aucun test ajouté, aucun serveur ni client relancé.

### D. Architecture et sécurité

- **[FAIT]** L'observation ne met en cause ni l'autorité serveur ni les transitions de cycle de vie : elle porte sur le comportement de l'ordre `STAY` après une fuite.
- **[HYPOTHÈSE]** Le retour visuel correspond à la reprise de l'ordre par l'IA ; aucun compteur ne le prouve.

### E. Tests et vérifications

- **[FAIT]** Aucune vérification exécutée pour cet addendum.
- **[INCONNU]** Le retour n'est pas journalisé : impossible de dater l'événement ou de mesurer le délai.

### F. Problèmes et limites

- **[FAIT]** A31 notait : « le retour de `ORDER_STAY` après une fuite reste non observé ». Cette observation concerne `STAY` et le rend **observé**.
- **[FAIT]** `FOLLOW` (A31) et `STAY` (A32) sont deux modes, deux observations distinctes ; elles ne sont pas fusionnées.
- **[INCONNU]** Un seul cas visuel par mode ne prouve pas que le retour est systématique.

### G. Git

- **[FAIT]** Seul `RAPPORT.md` est modifié ; aucun commit.

### H. Revue externe ou décision de l'utilisateur

- **[DÉCISION]** Témoignage fourni par l'utilisateur le 2026-12-10.
- **[FAIT]** Aucune revue externe sollicitée ni reçue.

**Périmètre de revue** : la ligne de témoignage en B, sa portée exacte en F, et l'absence de mesure ou de code.
