# Miyabi Companions — Registre des risques

> Phase 0. Chaque risque a un identifiant, une probabilité, un impact et une parade ** vérifiable**. Un risque sans test de vérification n'est pas géré : il est seulement espéré.

Échelle : Probabilité (P) et Impact (I) de 1 (faible) à 3 (élevé). Score = P × I.

## A. Risques de conception et d'ampleur

| ID | Risque | P | I | Score | Parade | Vérification |
|---|---|---|---|---|---|---|
| R-1 | **Ampleur fonctionnelle** : besoins + IA + social + dialogue + métiers + GT + art est un projet de plusieurs mois, pas de quelques jours. | 3 | 3 | 9 | Découpage strict en phases livrables (voir `ROADMAP.md`) ; périmètre v1 validé et borné (compagnons, besoins, émotions, personnalité, IA autonome, ordres, dialogue local, persistance, multijoueur) ; métiers et GT hors v1 | Revue de fin de phase : chaque phase est jouable/testable seule |
| R-2 | **Dérive vers « armée de robots »** : la demande d'utilité industrielle pousse à automatiser, ce qui contredit l'identité « compagnon » et l'équilibre GTNH. | 2 | 3 | 6 | Les métiers sont des **activités** (avec fatigue, erreurs, préférences), pas des automates ; pas de téléportation d'items ; pas de production autonome | Revue de game design à chaque phase métier ; test « le compagnon refuse/échoue parfois » |
| R-3 | **Perte d'entité 1.7.10** : une entité sortie de `entityLists` (téléportation lointaine, vitesse excessive) n'est plus sauvegardée et disparaît. | 2 | 3 | 6 | Le profil persistant rend la perte non destructive ; déplacement uniquement par `setPosition` + tick ; jamais de téléportation hors simulation | Test : téléportation du joueur, `/tp` du compagnon, redémarrage → profil intact |
| R-4 | **Modèle de données trop rigide** : ajouter un besoin/émotion plus tard casse les sauvegardes. | 2 | 2 | 4 | `schemaVersion` + migrations testées ; champs optionnels ; jamais de réutilisation d'un id | Test de migration sur un `.dat` de référence à chaque changement |
| R-5 | **Dialogue répétitif ou incohérent** : sans LLM, la qualité perçue peut décevoir. | 3 | 2 | 6 | Banque large + composition multi-clauses + anti-répétition + cooldowns par catégorie ; itération avec l'utilisateur ; option IA externe **non requise** | Test : 200 tirages, taux de répétition, revue d'échantillons |
| R-6 | **Sur-promesse de « vie »** : des systèmes qui *semblent* vivants mais dont les décisions sont incohérentes (ex. manger alors qu'il fuit un zombie). | 2 | 3 | 6 | Ordre de priorité strict + hystérésis + tests de scénarios (danger > survie > ordre > travail) | Tests unitaires de l'arbitre avec scénarios adverses |

## B. Risques techniques (environnement 1.7.10)

| ID | Risque | P | I | Score | Parade | Vérification |
|---|---|---|---|---|---|---|
| R-7 | **Threading réseau mal compris** : croire qu'un hand-off est nécessaire (et ajouter une file inutile), ou toucher au monde depuis un chemin réellement hors thread (paquet prioritaire, canal de handshake, intégration tierce). | 1 | 2 | 2 | Vérifié dans le code 1.7.10 : les paquets `SimpleImpl` ordinaires sont traités sur le thread de jeu. Parade = handler court + garde défensif (`Minecraft.func_152344_a` / GTNHLib `ServerThreadUtil`) seulement si un chemin hors thread est introduit | Log du nom de thread dans `onMessage` (solo + serveur dédié, Phase 4) ; 500 ordres sans `ConcurrentModificationException` |
| R-8 | **Chargement de chunk non voulu** : `getBlock`/`getTileEntity` chargent le chunk → lag, génération de terrain, exploit client. | 3 | 2 | 6 | `world.blockExists` avant toute lecture non chargeante ; validation des coordonnées de paquet ; interdiction de `getTileEntity` sur une cible non vérifiée | Test : ordre vers un chunk non chargé → aucun chargement (log + `/debug`) |
| R-9 | **Instabilité de l'API GT5U** : renommages et changements de signatures entre versions du pack (ex. `GT_Utility` → `GTUtility`). | 3 | 2 | 6 | Isolation dans `integration.gregtech` ; tag GT5U épinglé ; compilation `compileOnly` ; rien d'autre ne dépend de GT | Rebuild à chaque mise à jour de GTNH ; échec de compilation localisé dans un seul paquet |
| R-10 | **Bytecode Java 8 ≠ compatibilité Java 8** : appel d'une API Java 9+ (invisible pour Jabel, qui ne traduit que la syntaxe) ou dépendance absente du modset Java 8 → `NoSuchMethodError` / `NoClassDefFoundError` à l'exécution. | 3 | 3 | 9 | `options.release = 8` (déjà appliqué par GTNHGradle en mode Jabel, vérifié dans le source) ; toutes les campagnes sur JVM Java 8 ; vérifier `javap -v` (major 52) **et** l'exécution | Lancer client + serveur Java 8 à chaque phase ; test unitaire de recherche d'API interdites ; `jdeps` en complément |
| R-11 | **Classes client sur serveur dédié** : un import mal placé provoque un crash au démarrage du serveur. | 2 | 3 | 6 | `@SidedProxy`, paquet `client` isolé, aucun type client dans une signature commune ; test serveur dédié à chaque phase | Démarrage serveur dédié sans client = test de non-régression obligatoire |
| R-12 | **Taille de paquet** : Forge 1.7.10 gère mal les gros paquets C→S ; un profil trop gros envoyé d'un coup peut être tronqué. | 2 | 2 | 4 | Batchs petits, plafonds de taille, découpage manuel, `ProfileDetail` ≤ 4 Ko | Test avec un profil « maximal » (48 souvenirs, 32 relations) |
| R-13 | **Pas de test automatisé du rendu** : impossible de valider une animation sans œil humain, et la cible ≤ 1 ms ne peut pas être validée avec une entité de test. | 3 | 1 | 3 | Captures/revue visuelle avec l'utilisateur ; checklist d'animations ; mesure en Phase 9 avec les ressources finales dans le pack complet (`PERFORMANCE.md` §10.6) | Revue manuelle + mesure de rendu documentée |
| R-14 | **Mixin/AT nécessaires plus tard** : un accès protégé peut l'exiger, avec un risque de conflit de pack. | 2 | 2 | 4 | Concevoir sans ; si indispensable, AT ciblé plutôt que mixin ; documenter | Test de coexistence avec les mods de perf GTNH |
| R-33 | **JVM Java 8 lente / GC par défaut inadapté** : GTNH recommande 17+ ; au-delà de 8 Go alloués, le wiki signale des saccades dues au GC Java 8. | 3 | 2 | 6 | Budgets mesurés sur Java 8 ; LOD et limites plus stricts ; documenter des arguments GC adaptés et demander à l'hébergeur lesquels sont appliqués | Mesure du TPS sur `GT_New_Horizons_2.9.2_Server_Java_8.zip` + le mod, 4 h, 64 compagnons |
| R-34 | **Mauvais appariement archive ↔ JVM** : lancer l'archive 2.9.2 « Java 17-26 » sur un hébergeur Java 8 (ou l'inverse) empêche le serveur de démarrer. | 2 | 3 | 6 | Archives figées dans `TOOLS.md` ; serveur de test en `..._Server_Java_8.zip` ; vérifier `java -version` du process avant chaque campagne | Test de démarrage Phase 1 ; contrôle du script `startserver` et du log |
| R-35 | **Validation sur la mauvaise JVM** : 6 tâches de run coexistent — `runClient`/`runServer` demandent Java 8 + LWJGL2 (vérifié dans le template) et `runClient17/21/25` Java moderne + LWJGL3 — valider une campagne sur une tâche moderne en croyant tester la cible. | 3 | 3 | 9 | Cible = `runClient`/`runServer` (`TOOLS.md` §6.1 A) ou le jar dans l'instance Prism Java 8 ; contrôle systématique de `java.version` | Lecture de `java.version` à chaque première campagne ; la précédence convention RFG / toolchain 17 reste à constater (`TOOLS.md` §6.1 B.1) |
| R-36 | **Double entité au rechargement** : l'entité restaurée par vanilla et celle recréée depuis le profil coexistent. | 2 | 3 | 6 | Revendication unique (`CompanionRuntimeRegistry`), spawn différé en fin de tick, adoption avant spawn, balayage de sûreté (`ARCHITECTURE.md` §4.1) | Monde de test avec deux entités au même `uuid` ; 100 cycles chargement/déchargement |
| R-38 | **Déploiement sur le serveur hébergé (TickHosting)** : partie existante exposée à un jar défectueux, ancien jar resté en place, sauvegarde oubliée, ou pack imposé par l'hébergeur en 2.9.1 / Java 17-26. | 2 | 3 | 6 | Sauvegarde complète avant chaque déploiement, suppression de l'ancien jar avant upload, monde de test ou second serveur, version du pack et JVM vérifiées avant toute conclusion (`COMPATIBILITY.md` §1.1) | Test sur monde jetable ; retour arrière avec le jar précédent ; contrôle du `java.version` et du pack dans le panneau (`TOOLS.md` §2) |

## C. Risques de performance

| ID | Risque | P | I | Score | Parade | Vérification |
|---|---|---|---|---|---|---|
| R-15 | **Coût CPU par tick** : 64 compagnons × IA + pathfinding sur un serveur GTNH déjà chargé, **sous JVM Java 8** (moins performante que 17+). | 3 | 3 | 9 | Scheduler budgété, LOD, peu de tâches actives, pathfinding throttlé (`PERFORMANCE.md`) | Mesure `/miyabi debug perf` avec 64 compagnons sur la JVM Java 8 ; comparaison avant/après |
| R-16 | **Pics de pathfinding** : plusieurs recalculs A* sur le même tick (création en série, rechargement, ordre global). | 2 | 3 | 6 | File dédiée à 1 calcul/tick (2 en réflexe), quota 0,15 ms/tick, étalement `pathPhase`, déduplication et cache LRU (`PERFORMANCE.md` §3.4) | Profilage sur 1200 ticks : `pathComputes/s` et pire tick, y compris après un rechargement massif |
| R-17 | **Bloat de sauvegarde** : souvenirs/relations illimités. | 2 | 2 | 4 | Anneaux bornés, éviction pondérée, budget mesuré (≤ 6 Ko/profil) | 500 cycles save/load, taille stable |
| R-18 | **Synchronisation excessive** : un paquet par changement d'état. | 2 | 2 | 4 | Batch 2 Hz + révision + envoi uniquement aux trackers | Capture réseau ; cible ≤ 1,5 Ko/s/joueur **sur le fil** (charge utile + encapsulation, `PERFORMANCE.md` §7.1) |
| R-19 | **Force-loading de chunks** (hors v1) : si la fonctionnalité revenait sans quota, 16 tickets mettraient le serveur à genoux. | 1 | 3 | 3 | **Aucune API `ForgeChunkManager` dans la v1** (`PERFORMANCE.md` §5) ; toute réintroduction exige une décision explicite et un quota de 1 ticket/joueur | Compteur `ChunkEvent.Load` avec et sans compagnons : écart nul attendu |
| R-37 | **Chargement de chunk accidentel** : `getBlock`/`getTileEntity` ou un A* hors zone provoquent le chargement d'une zone, sans ticket explicite. | 3 | 3 | 9 | `world.blockExists` avant toute lecture, cibles de pathfinding bornées à des positions déjà chargées, revue des appels (`grep` de `getBlock`/`getTileEntity` hors garde), aucune API `ChunkProviderServer.loadChunk` | Compteur de `ChunkEvent.Load` en jeu avec et sans compagnons ; test d'une tâche dont la cible sort du chunk chargé |

## D. Risques multijoueurs et de sécurité

| ID | Risque | P | I | Score | Parade | Vérification |
|---|---|---|---|---|---|---|
| R-20 | **Usurpation d'ordre** : un client envoie un ordre pour le compagnon d'un autre joueur. | 3 | 2 | 6 | Vérification de propriété côté serveur, systématique, sans exception | Test avec 2 clients |
| R-21 | **Déni de service par spam** : milliers de paquets. | 2 | 3 | 6 | Token bucket, plafond de file, rejet silencieux + log debug | Test de spam 500 paquets |
| R-22 | **Décodage malveillant** : chaîne de 10 Mo, liste de 2³¹ éléments → OOM. | 2 | 3 | 6 | Bornes **pendant** `fromBytes`, jamais après ; taille de paquet vérifiée en premier | Tests unitaires de codec avec charges hostiles |
| R-23 | **Dupe/perte d'objets** via le transport d'items | 2 | 3 | 6 | Comptabilité transactionnelle (retrait → transport → insertion, rollback si échec), inventaire borné, pas de « dépôt au sol » silencieux | Test de 100 transferts avec interruption (mort, déconnexion, chunk unload) |
| R-24 | **Fuite d'information** : un client reçoit les besoins, souvenirs ou relations d'un compagnon qui ne lui appartient pas (y compris via un texte de bulle). | 2 | 3 | 6 | Trois niveaux de visibilité explicites (`NETWORK_DESIGN.md` §3.3) : `StatePublic` sans besoins vers tous les trackers, `StateOwner`/`ProfileDetail` au propriétaire seul, composeur de dialogue restreint à `PublicContext` pour les bulles ; filtrage à l'émission ; défaut fermé (champ non classé = interne) | Test avec 2 clients + capture des paquets et du texte des bulles ; revue des champs à chaque nouveau paquet |
| R-25 | **Réutilisation de session** : cache client obsolète après reconnexion. | 2 | 2 | 4 | Reconstruction complète à la connexion, `revision` monotone | Test déconnexion/reconnexion |

## E. Risques de maintenance et de suivi

| ID | Risque | P | I | Score | Parade | Vérification |
|---|---|---|---|---|---|---|
| R-26 | **Dérive de version GTNH** : le pack évolue (2.9.2 → 2.10+), les dépendances bougent ; or la cible est **figée** par la contrainte Java 8 de l'hébergeur. | 3 | 2 | 6 | Cible **2.9.2 Java 8** documentée et figée ; archives conservées localement ; pas de dépendance à une classe interne instable | Test de non-régression sur la version figée à chaque phase ; veille sur les releases Java 8 de GTNH |
| R-27 | **Documentation obsolète** dès la première implémentation. | 3 | 2 | 6 | Les docs de Phase 0 sont mises à jour à chaque décision ; une décision non documentée est un défaut de revue | Revue de fin de phase |
| R-28 | **Faux « c'est fini »** : une compilation réussie, ou une source amont lue, présentée comme une validation. | 2 | 3 | 6 | Règle explicite : build ≠ test, source amont ≠ configuration locale ; chaque phase liste ce qui est testé et ce qui ne l'est pas | Rapport de phase |
| R-29 | **Dépendance à un service externe** introduite par inadvertance (IA, télémétrie). | 1 | 3 | 3 | Aucun appel réseau sortant par défaut ; revue des imports (`java.net` interdit hors module optionnel) | Grep de contrôle + test hors ligne (pare-feu) |

## F. Risques produit / utilisateur

| ID | Risque | P | I | Score | Parade | Vérification |
|---|---|---|---|---|---|---|
| R-30 | **Friction des besoins** : le joueur ressent le mod comme une corvée (nourrir, coucher, distraire 16 compagnons). | 3 | 2 | 6 | Décroissance lente, autonomie réelle (ils mangent seuls s'ils peuvent), aucun échec définitif, options de confort | Test de jeu « 30 minutes sans s'en occuper » : aucun compagnon en crise |
| R-31 | **Perte d'attachement** : les compagnons sont interchangeables. | 2 | 3 | 6 | Identité persistante, personnalité visible, mémoire des événements, réactions au retour | Revue qualitative avec l'utilisateur |
| R-32 | **Attentes visuelles** : « chibi Miyabi » est un standard artistique élevé. | 3 | 2 | 6 | Itérations avec l'utilisateur ; variantes ; direction artistique validée avant la modélisation finale | Revue visuelle à chaque itération |

## G. Risques de la préparation Phase 3

| ID | Risque | P | I | Score | Parade | Vérification |
|---|---|---|---|---|---|---|
| R-39 | **Migration `schemaVersion 1 → 2` incomplète** : constante changée sans étape réelle, defaults qui écrasent les profils, ou fichier réécrit sans sauvegarde. | 2 | 3 | 6 | Étape unique branchée dans `ProfileMigrations`, sentinelle `lastNeedsTick = 0`, migration sur copie de `world-t4`, sauvegarde avant. | 11 profils conservés, aucun champ perdu, aller-retour NBT, refus d'une version future (P3-02, V3-J9). |
| R-40 | **Décision GeckoLib/Blockbench repoussée après le début de la Phase 4** : les hooks d'animation sont écrits pour un pipeline finalement rejeté. | 3 | 2 | 6 | Gate `P3-DEC-01` obligatoire avant `P4-01` ; spike jetable ; aucune dépendance avant verdict. | Décision écrite, version épinglée, test serveur/client GTNH, fallback documenté. |
| R-41 | **Validation Phase 3 sans action de nourrissage naturelle** : le critère « compagnon nourri » n'est pas testable comme gameplay avant la Phase 4. | 3 | 2 | 6 | Restauration définie par événements ; validation headless + injection debug en Phase 3 ; test de gameplay naturel en Phase 4 ; limite documentée. | Simulation 3 jours, commandes `debug needs restore/event/simulate`, rapport de phase. |
| R-43 | **Restauration absente ou déséquilibrée** : `FED`/`SLEPT` ne remontent pas les besoins, ou les remontent trop, rendant le test « suivi » impossible ou trivial. | 3 | 3 | 9 | Table d'effets unique (`PHASE3_PREPARATION.md` §5.2.1), API `restore`, restauration passive plafonnée, tests V3-17 à V3-19 et simulation de 3 jours. | Vérifier la remontée de satiété/énergie/confort/attention et l'absence de dépassement. |
| R-42 | **HUD Phase 3 hors périmètre réseau** : le HUD exige un paquet `StateOwner` qui n'arrive qu'en Phase 4. | 2 | 2 | 4 | HUD reporté en Phase 4 ; fiche de debug serveur en Phase 3 ; décision D-P3-1. | Revue de périmètre, aucun paquet ajouté en Phase 3. |

### G.1 État à la clôture de la Phase 3 — 2 décembre 2026

P3-10 et P3-11 sont clos (A19, A20) ; 180 tests verts, 20 suites, 0 échec.

| Risque | État | Preuve ou limite |
|---|---|---|
| **R-39** — migration v1→v2 | **Couvert** | Migration réelle 11/11 sur une copie (`world-t4` → `world-p3-12`, A12) ; refus contrôlé d'un schéma futur par un jar ancien, `.dat` intact (A15) ; tests `CompanionProfileNbtTest`, `CompanionWorldDataTest`, `LegacyMigrationPolicyTest`. Reste à acter formellement **STAB-02** dans `ROADMAP.md`. |
| **R-40** — décision GeckoLib tardive | **Couvert** | Option **A (GeckoLib Unofficial 1.0.4)** retenue (A22) puis **validée par le spike : GO** (A26, `P3_DEC_01_DECISION.md` §6.4) — serveur sans conflit, modèle et animation confirmés côté client, 16 entités à 242 FPS, MIT. Réserves portées : export Blockbench non exercé sur le vrai modèle, et distribution du jar client + serveur à documenter. |
| **R-41** — validation sans nourrissage naturel | **Couvert avec limite** | `LongRunSimulationTest` (72 000 ticks, 0 échec, A13) ; injection `debug needs restore/event` ; P3-10 clos (A19). Le gameplay naturel reste à valider en Phase 4. |
| **R-42** — HUD hors périmètre | **Couvert** | Aucun paquet ajouté en Phase 3 ; HUD reporté (D-P3-1) ; fiche de debug serveur livrée. |
| **R-43** — restauration absente ou déséquilibrée | **Couvert** | Table d'effets unique, V3-17 à V3-19 verts, saturation observée (A2/A3), restauration passive plafonnée, simulation de 3 jours. |
| **R-30 / R-31 / R-32** — friction, attachement, attentes visuelles | **Non évaluables en Phase 3** | Exigent du gameplay (Phase 4) et un rendu (Phase 9) : restent des risques de phase ultérieure, à ne pas considérer comme levés. |

**Conséquence pour la revue** : la Phase 3 ne lègue qu'un risque bloquant (R-40) et un risque de procédure (STAB-02 à acter) ; tout le reste est couvert par des preuves ou explicitement reporté.

## Top 5 des risques à traiter en priorité

1. **R-15 (coût CPU)** — un mod de compagnons qui fait tomber un serveur GTNH est un échec, quelle que soit sa qualité.
2. **R-1 (ampleur)** — la principale cause d'abandon ; la feuille de route est le garde-fou.
3. **R-3 / R-4 (persistance)** — la promesse « personnages persistants » est centrale ; une perte de données la détruit.
4. **R-9 / R-26 (GT5U et versions du pack)** — l'intégration industrielle est la partie la plus fragile dans le temps.
5. **R-20 / R-21 / R-22 (sécurité réseau)** — usurpation, spam, décodage hostile : la validation reste la vraie protection, indépendamment du thread.

R-7 (threading réseau) passe de risque majeur à risque résiduel : le chemin 1.7.10 a été établi sur le code source (voir `NETWORK_DESIGN.md` §5 et `TECHNICAL_RESEARCH.md` §3.2). Le risque restant est de réintroduire un appel hors thread, ou de « re-corriger » le design vers une file inutile.

**R-35 (validation sur la vraie JVM) entre au Top 5** : le template officiel vérifié le 28 novembre 2026 fait de `runClient`/`runServer` les tâches Java 8 + LWJGL2 et réserve Java moderne + LWJGL3 à `runClient17/21/25`. Le risque change donc de nature : la cible n'est plus « mal connue », mais une campagne peut être lancée sur la mauvaise tâche — et la précédence entre la convention RFG (Java 8) et la toolchain 17 de GTNHGradle ne sera levée qu'au premier `java.version = 1.8.0_…`.

## Décisions de l'utilisateur

**Tranchées (27 nov. 2026)** :
- **Version GTNH cible** : 2.9.2 sur JVM Java 8 (client et serveur), contrainte d'hébergement — renforce R-33, R-34, R-35 ; rend R-10 non négociable.
- **Périmètre v1** : compagnons, besoins, émotions, personnalité, IA autonome, ordres, dialogue local, persistance, multijoueur. Métiers (R-2) et GT hors v1.
- **Identité visuelle** : un archétype « Mini Miyabi » + variantes (réduit R-32 sans le supprimer, R-13 inchangé).

**Ouvertes** :
- **Licence et publication** : volontairement non tranchée (impacte R-27, R-28) — aucune licence choisie sans accord.
- Acceptation ou refus d'une dépendance runtime supplémentaire (impacte R-9, R-11).
