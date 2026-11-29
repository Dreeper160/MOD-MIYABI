# RAPPORT — Miyabi Companions

> Rapport d'intervention rédigé par l'agent développeur (Freebuff) à destination de la revue technique indépendante
> (Cline, CodeRabbit). Ce fichier décrit ce qui a été fait, prouvé, non vérifié ou laissé en suspens.
> Il ne constitue ni une validation, ni une autorisation de modifier le dépôt.

## Mode d'emploi

- Les **six interventions les plus récentes** figurent dans ce fichier, de la plus récente à la plus ancienne.
- Les interventions plus anciennes sont archivées dans `reports/INT-AAAAMMJJ-NN.md`, sans suppression ni réécriture.
- Le dossier `reports/` est créé lors de la **première intervention nécessitant un archivage**, c'est-à-dire à partir de la **septième** intervention conservée dans l'historique ; aucune entrée n'est supprimée ni réécrite.
- Chaque entrée est **immuable** : une correction ultérieure se fait par **addendum daté** dans l'entrée concernée.
- Statuts utilisés : **[FAIT]** (vérifié, preuve citée), **[HYPOTHÈSE]**, **[PROPOSITION]**, **[DÉCISION]**, **[INCONNU]**.
- Un rapport relu ne vaut pas autorisation : seule une décision explicite de l'utilisateur autorise la suite.
- Sections obligatoires : **A** Informations générales · **B** Résumé des travaux · **C** Modifications du code ·
  **D** Architecture et sécurité · **E** Tests et vérifications · **F** Problèmes et limites · **G** Git · **H** Revue externe (Cline),
  précédées d'un **périmètre de revue**.

## Index des interventions

| ID | Date | Objet | Revue |
|---|---|---|---|
| `INT-20261129-07` | 2026-11-29 16:40 | Test GTNH 2.9.2 réussi, formatage Spotless des 7 fichiers et clarification de l'ancienne IA ; archivage de `INT-20261129-01` | en attente |
| `INT-20261129-06` | 2026-11-29 15:18 → 15:27 | Premier `runServer` : chargement du mod côté serveur, EULA acceptée ; archivage de `INT-20261128-04` | en attente |
| `INT-20261129-05` | 2026-11-29 | `pack.mcmeta` et nom d'entité traduit (`en_US` / `fr_FR`) ; archivage de `INT-20261128-03` | en attente |
| `INT-20261129-04` | 2026-11-29 03:30 → 04:10 | Hitbox alignée sur le modèle, objet « Miyabi Keepsake », commande `/miyabi spawn` avec complétion ; archivage de `INT-20261128-02` | en attente |
| `INT-20261129-03` | 2026-11-29 02:47 → 03:25 | Test A en client de développement : chargement, rendu, spawn par `/summon`, nametag persistant ; `WARN` de premier spawn passé en `DEBUG` ; archivage de `INT-20261128-01` | en attente |
| `INT-20261129-02` | 2026-11-29 02:45 → 03:10 | Modèle, rendu et texture placeholder du compagnon ; archivage de `INT-20261128-00` | en attente |

---

# INT-20261129-07 — Test GTNH 2.9.2, formatage Spotless et ancienne IA

## Périmètre de revue

- **Objet** : consigner (1) le test du jar `0077023` dans GTNH 2.9.2, (2) le formatage Spotless des 7 fichiers en violation, (3) l'analyse du mouvement résiduel du compagnon et la correction de l'affirmation « pas d'IA ».
- **Fichiers modifiés** : `RAPPORT.md` (index, présente entrée, retrait de l'entrée archivée) ; `reports/INT-20261129-01.md` (archive créée par déplacement, sans réécriture).
- **Fichiers déjà modifiés, non committés** : 7 fichiers Java sous `src/main/java/com/miyabi/companions/` (formatage seul).
- **Lecture seule** : sources décompilées par RFG (`build/rfg/minecraft-src`, généré, hors dépôt), journaux de l'instance Prism, `git status`, `git diff`.
- **Hors périmètre** : aucune correction de l'IA, aucun commit, aucun push, aucune modification du jar installé ni du pack GTNH.

## A. Informations générales

| Élément | Valeur |
|---|---|
| Date / heure | 2026-11-29, clôture à 16:40 (horodatage du terminal) |
| Objectif | Clore la vérification Phase 1 dans le pack réel, remettre le code au format GTNH, expliquer le mouvement résiduel du compagnon |
| Branche Git | `feat/phase1-entity-lang`, HEAD `0077023` |
| État Git avant | 7 fichiers Java modifiés par Spotless (non committés) ; `RAPPORT.md` propre ; aucun staging |
| État Git après | + `RAPPORT.md` modifié, `reports/INT-20261129-01.md` non suivi ; aucun staging, aucun commit |
| Autorisation | explicite et bornée : (1) `spotlessApply`, `spotlessCheck`, `build` complet, sans commit ni modification du jar installé ; (2) consigner le test GTNH et l'explication de l'ancienne IA, archiver `INT-20261129-01`, montrer le diff sans committer |
| Environnement | Temurin 1.8.0_512 (jeu), Gradle 9.7.1, Forge 10.13.4.1614, GTNH 2.9.2, Prism Launcher (Windows) |

## B. Résumé des travaux

1. **Formatage** : `spotlessApply` corrige les 7 fichiers signalés ; `spotlessCheck` passe (exit 0) ; `build` complet passe (exit 0, 51 s, 24 tâches). Aucune sémantique modifiée : le jar reconstruit est bit-à-bit identique au jar installé (`sha256 30aedf67…aaf64595f`), grâce au build reproductible de GTNHGradle.
2. **Test GTNH 2.9.2** (rapport utilisateur) : 324 mods, jar `0077023` chargé, WAILA affiche le nom traduit du compagnon, `/miyabi` et `/miyabi despawn` fonctionnent, mod visible dans l'onglet Mods, aucun crash.
3. **Mouvement résiduel** : contrairement à l'affirmation antérieure « pas d'IA », `EntityCompanion` exécute l'**ancienne IA** de `EntityCreature` (`updateEntityActionState`), car `isAIEnabled()` renvoie `false` ; les `tasks` vides ne sont jamais consultées. Trois causes documentées : errance de l'ancienne IA, physique vanilla (gravité, eau), poussée par les entités.
4. **Aucune correction appliquée** : trois options (A, B, C) sont proposées ; l'utilisateur n'a pas encore tranché.
5. **Archivage** : `INT-20261129-01` déplacée vers `reports/INT-20261129-01.md`, sans réécriture (`cmp` identique).

## C. Modifications du code

| Chemin | Nature | Portée |
|---|---|---|
| `CommonProxy.java` | formaté | appel long coupé, Javadoc |
| `client/model/ModelCompanion.java` | formaté | Javadoc, retours à la ligne |
| `client/render/RenderCompanion.java` | formaté | imports, Javadoc, alignement |
| `command/CommandMiyabi.java` | formaté | retours à la ligne, alignement |
| `entity/EntityCompanion.java` | formaté | Javadoc, blanks, alignement |
| `item/ItemKeepsake.java` | formaté | imports, retours à la ligne |
| `util/CompanionSpawn.java` | formaté | retours à la ligne, alignement |
| `RAPPORT.md` | modifié | index, présente entrée, retrait de l'entrée archivée |
| `reports/INT-20261129-01.md` | créé | archive verbatim de l'entrée déplacée |

Différentiel du formatage : **+120 / −70 lignes**. Aucune instruction, signature, valeur, constante ou ressource modifiée. Preuve : hash du jar identique avant et après (section E).

## D. Architecture et sécurité

| Domaine | Conséquence |
|---|---|
| Frontière client / serveur | Inchangée : `EntityCompanion` reste dans le code commun, aucune classe `...client` importée. |
| Autorité serveur | L'ancienne IA s'exécute **côté serveur** : `isClientWorld()` renvoie `!worldObj.isRemote` (`EntityLivingBase.java:2224`), donc `true` sur le serveur ; le client ne reçoit que les positions. Le mouvement observé est donc décidé par le serveur, pas par le rendu. |
| Physique | Gravité, collisions et poussée par les entités sont vanilla ; aucune donnée client n'est utilisée. |
| Réseau | Aucun paquet ajouté, aucun service externe. `DataWatcher` 12/13 inchangé. |
| Persistance | Aucun changement NBT. Risque distinct, non traité : `canDespawn()` n'est pas redéfini, donc un despawn naturel au-delà de 128 blocs reste possible **[HYPOTHÈSE]**. |
| Dérogations | Aucune : pas de classe client côté serveur, pas de confiance aux données client, pas de nouvelle dépendance. |

**Preuves source de l'ancienne IA** (sources RFG décompilées, non versionnées) :

| Fait | Référence |
|---|---|
| `isAIEnabled()` renvoie `false` | `EntityLivingBase.java:1725`, `EntityLiving.java:538` |
| La branche serveur appelle alors `updateEntityActionState()` | `EntityLivingBase.java:1978-1994`, appel `:1989` |
| `EntityCreature` redéfinit cette méthode (errance, chemin, attaque) | `EntityCreature.java:47` |
| Destination aléatoire ±6 blocs, marche via `moveForward` | `EntityCreature.java:94`, `:134`, `:204+` |
| Saut si montée ou blocage horizontal | `EntityCreature.java:159-161`, `:172` |
| 80 % de chance de `isJumping` dans l'eau pendant un chemin | `EntityCreature.java:175-177` |
| En eau : `motionY += 0.04` si `isJumping` | `EntityLivingBase.java:2004` |
| En eau : `motionY = 0.3` si bloqué horizontalement | `EntityLivingBase.java:1592-1595` |
| Gravité terrestre `motionY -= 0.08`, friction ×0,91 | `EntityLivingBase.java:1700` |
| Poussée par les entités (0,05) | `EntityLivingBase.java:2029`, `Entity.java:1346` |

## E. Tests et vérifications

| # | Commande / observation | Résultat | Ce que cela démontre | Ce que cela ne démontre pas |
|---|---|---|---|---|
| 1 | `./gradlew spotlessApply --console=plain` | `BUILD SUCCESSFUL in 15s`, exit 0 ; 7 fichiers, +120 / −70 | Les violations sont corrigées | Leur innocuité fonctionnelle |
| 2 | `./gradlew spotlessCheck --console=plain` | `BUILD SUCCESSFUL in 12s`, exit 0 | Le formateur GTNH accepte les 7 fichiers | Le comportement en jeu |
| 3 | `./gradlew build --console=plain` | `BUILD SUCCESSFUL in 51s`, exit 0, 24 tâches | Compilation, ressources, `check` et `reobfJar` passent | Le gameplay |
| 4 | `sha256sum` du jar reconstruit et du jar installé | identiques : `30aedf67…aaf64595f` | Aucun changement de bytecode ; le jar testé est exactement celui produit | Le rendu visuel |
| 5 | `javap` / inspection du jar | `major version: 52` ; `mcmod.info`, `pack.mcmeta`, 2 `.lang`, 2 `.png` présents | Cible Java 8 et ressources intactes | — |
| 6 | Lecture des journaux Prism (session précédente) | 324 mods, jar `0077023` identifié, aucun crash-report | Le mod se charge dans GTNH 2.9.2 | Le jeu effectif |
| 7 | Test en jeu (rapport utilisateur) | WAILA affiche le nom traduit du compagnon ; `/miyabi` et `despawn` fonctionnent ; onglet Mods présent | Le nom traduit, les commandes et le chargement fonctionnent dans le pack | Non observé par l'agent ; `/miyabi spawn <joueur>` non testé |
| 8 | Lecture des sources RFG (`EntityLivingBase`, `EntityCreature`, `EntityLiving`, `Entity`) | Comportement de l'ancienne IA et de la physique relevé | L'explication du mouvement est fondée sur le code 1.7.10 | Le comportement dans GTNH avec 324 mods |

`spotlessApply` n'a modifié aucun autre fichier (`git status` : 7 `M` Java, puis `RAPPORT.md`).

## F. Problèmes et limites

- **Test GTNH non observé par l'agent** : le compte rendu utilisateur fait foi ; les journaux de la session de test finale n'ont pas été relus après les manipulations.
- **Mouvement résiduel non corrigé** : l'ancienne IA erre encore, et les sauts dans l'eau restent possibles ; aucune option A/B/C n'a été appliquée.
- **`isJumping` persistant** : il n'est remis à `false` que dans la branche « suivi de chemin » ; un état vrai peut survivre et provoquer des sauts hors de l'eau. Comportement vanilla, non testé spécifiquement.
- **Despawn naturel** : `canDespawn()` n'est pas redéfini ; un compagnon peut disparaître au-delà de 128 blocs **[HYPOTHÈSE]**, non vérifié.
- **`/miyabi spawn <joueur>`** reste non testé (aucun second joueur).
- **Formatage non committé** : 7 fichiers Java modifiés dans l'arbre, en attente d'autorisation.
- **Synchronisation distante [INCONNU]** : aucun `fetch` exécuté ; dernier push connu `0077023`.

## G. Git

| | Avant | Après |
|---|---|---|
| Branche | `feat/phase1-entity-lang` | inchangée |
| HEAD | `0077023` | `0077023` |
| Fichiers suivis modifiés | 7 Java (Spotless) | 7 Java + `RAPPORT.md` |
| Non suivis | aucun | `reports/INT-20261129-01.md` |
| Staging | vide | vide |

- Commits : **aucun**. Push, pull, fetch, merge, rebase, changement de branche : **aucun**.
- `origin/feat/phase1-entity-lang` : **[INCONNU]** sans `fetch` ; dernier push connu `0077023`.

## H. Revue externe (Cline)

**Statut : en attente.** Points à vérifier en priorité :

1. Pour neutraliser l'ancienne IA, l'option A (`isAIEnabled()` → `true`, donc nouvelle IA avec zéro objectif) est-elle préférable à B (`isMovementCeased()` → `true`) ou C (`updateEntityActionState()` vide) ?
2. Faut-il redéfinir `canDespawn()` → `false` dès la Phase 1 pour éviter la disparition au-delà de 128 blocs, ou réserver ce point à la Phase 2 (profil persistant) ?
3. Le saut automatique en eau (`motionY = 0.3`, `EntityLivingBase.java:1592`) doit-il être accepté comme comportement vanilla, ou neutralisé dans un compagnon ?
4. Le formatage Spotless doit-il être committé séparément du prochain changement fonctionnel, pour ne pas polluer la revue ?
5. Le test GTNH 2.9.2 (utilisateur) suffit-il à clore la Phase 1, sachant que `/miyabi spawn <joueur>` reste non testé ?

### Addendum A1 — 2026-11-29, ~16:50 — Option A appliquée, commit, push et fusion

**Décision utilisateur.** Appliquer l'option A, puis créer un commit, pousser et fusionner dans `master`. Cette décision tranche les questions 1 et 2 de la section H : la nouvelle IA est activée avec zéro objectif, et le despawn naturel est neutralisé.

**Modification.** `EntityCompanion` redéfinit deux méthodes protégées :

| Méthode | Valeur | Effet |
|---|---|---|
| `isAIEnabled()` | `true` | Le moteur appelle `EntityLiving.updateAITasks()` (liste `tasks` vide) au lieu de `EntityCreature.updateEntityActionState()` : plus d'errance, de chemin ni de saut d'ancienne IA. |
| `canDespawn()` | `false` | `updateAITasks()` appelle `despawnEntity()` à chaque tick ; le compagnon ne disparaît plus au-delà de 128 blocs. |

Aucun autre fichier Java modifié par cette étape. La physique vanilla (gravité, collisions, poussée par les entités) reste active ; le saut automatique en eau (`motionY = 0.3`, `EntityLivingBase.java:1592`) subsiste.

**Vérification.** `./gradlew spotlessCheck build --console=plain` → `BUILD SUCCESSFUL in 1m 7s`, exit 0, 24 tâches. Jar de travail `miyabicompanions-0077023-feat-phase1-entity-lang+0077023547-dirty.jar` : 19 348 octets, `sha256 2f1e2267…d87fc694`, `major 52` ; `javap` confirme `isAIEnabled()` et `canDespawn()`. Ce que cela ne prouve pas : l'absence d'errance en jeu et le comportement dans GTNH, qui restent à tester avec le nouveau jar.

**Git.** Un commit unique contient le formatage des 7 fichiers, l'entrée `INT-20261129-07`, cet addendum et l'archive `reports/INT-20261129-01.md`. Il est poussé sur `feat/phase1-entity-lang`, puis la branche est fusionnée dans `master` (aligné au préalable sur `origin/master` = `ed8d3ae`) et `master` est poussé. Le hash du commit est consigné dans le compte rendu de session, faute de pouvoir figurer dans l'entrée qu'il contient.

---

# INT-20261129-06 — Premier `runServer` : chargement du mod côté serveur

## Périmètre de revue

- **Objet** : accepter l'EULA du serveur de développement et lancer `runServer` pour vérifier que le mod se charge côté serveur dédié, sans classe client.
- **Fichiers du dépôt** : `RAPPORT.md` (index, présente entrée) et `reports/INT-20261128-04.md` (archivage). Aucun code, aucune ressource.
- **Créé hors dépôt** : `run/server/eula.txt` (`eula=true`), `run/server/world/` (monde de test), `run/server/logs/`, `run/server/config/`. Le dossier `run/` est ignoré par Git.
- **Hors périmètre** : aucune modification de `server.properties` (déjà `online-mode=false`), aucun joueur connecté, aucun test avec le pack GTNH 2.9.2, aucun commit ni push.
- **Point d'attention** : le serveur a été arrêté par terminaison du processus Gradle, pas par la commande `stop`, faute de console interactive.

## A. Informations générales

| Élément | Valeur |
|---|---|
| Date / heure | 2026-11-29, de ~15:18 à ~15:27 (horodatage issu des journaux du serveur) |
| Objectif | Valider le chargement du mod sur un serveur dédié Forge 1.7.10 |
| Branche Git | `feat/phase1-entity-lang`, HEAD `7959bb6` |
| État Git avant | arbre propre |
| État Git après | `RAPPORT.md` modifié, `reports/INT-20261128-04.md` non suivi ; aucun staging, aucun commit |
| Autorisation | explicite et bornée : acceptation de l'EULA + lancement de `runServer` |
| Environnement | Temurin 1.8.0_512, Forge 10.13.4.1614, FML 7.99.40.1614, Gradle 9.7.1 |

## B. Résumé des travaux

1. **EULA** : création de `run/server/eula.txt` contenant `eula=true` (format 1.7.10), en lieu et place de l'acceptation qui aurait été demandée au premier démarrage.
2. **Premier lancement** : `./gradlew runServer --console=plain`. FML identifie le jar `miyabicompanions-7959bb6-dev.jar`, active le mod, charge 4 mods, et le serveur atteint `Done (21,958s)!`.
3. **Tentative de commandes console** : les lignes saisies (`miyabi`, `summon …`, `miyabi despawn 128`, `stop`, `help`) sont affichées par le terminal mais **ne parviennent pas au serveur** : aucune trace dans les journaux. Gradle ne transmet pas `System.in` au processus Java.
4. **Arrêt** : terminaison du processus via l'outil d'exécution, faute de console ; aucun crash-report produit.
5. **Deuxième lancement** avec `--no-daemon` : même résultat (`Done (2,437s)!`), même absence de transmission du clavier ; arrêt identique.
6. **Consignation** : présente entrée ; archivage de `INT-20261128-04`.

## C. Modifications du code

Aucun fichier Java, Gradle ou ressource modifié.

| Chemin | Nature | Portée |
|---|---|---|
| `run/server/eula.txt` | créé, hors dépôt | Acceptation de l'EULA (`eula=true`) |
| `run/server/world/` | généré, hors dépôt | Monde de test jetable |
| `RAPPORT.md` | modifié | Index + présente entrée |
| `reports/INT-20261128-04.md` | créé | Archive déplacée sans réécriture |

## D. Architecture et sécurité

| Domaine | Conséquence |
|---|---|
| Séparation client / serveur | Le serveur dédié démarre complètement ; aucun `NoClassDefFoundError` ni `ClassNotFoundException`, donc aucune classe réservée au client n'a été chargée. Preuve indirecte mais forte de la séparation. |
| Autorité serveur | Aucun paquet, aucune interaction joueur : rien à valider à ce stade. |
| Persistance et cycle de vie | Aucun test de reconnexion ni de duplication ; entité jamais invoquée en jeu. |
| Compatibilité | Forge 1.7.10 / FML 7.99.40 démarrent normalement sous Java 8 ; bytecode non modifié. |
| Sécurité | Serveur en `online-mode=false` (valeur du template), écoute sur `*:25565` ; aucun joueur connecté. Aucun service externe sollicité par le mod. |
| Réseau sortant | Le serveur a tenté sa vérification de version Forge habituelle : réponse JSON inattendue, erreur non bloquante, sans lien avec le mod. |

## E. Tests et vérifications

| # | Commande / observation | Résultat | Ce que cela démontre | Ce que cela ne démontre pas |
|---|---|---|---|---|
| 1 | `run/server/eula.txt` avec `eula=true` | Le serveur démarre sans s'arrêter sur l'EULA | L'acceptation est effective | Rien sur le mod |
| 2 | `./gradlew runServer --console=plain` (daemon) | `Forge Mod Loader has successfully loaded 4 mods`, `Done (21,958s)!` | Le mod se charge côté serveur dédié | Le gameplay, les commandes, les entités |
| 3 | `fml-server-latest.log` l. 286-287 | `[miyabicompanions] Hello World`, `I am MiyabiCompanions at version 7959bb6` | `preInit` du mod exécuté sur le serveur | Idem |
| 4 | `fml-server-latest.log` l. 221-232 | jar identifié, `Enabling mod miyabicompanions`, `Found translations … [en_US, fr_FR]` | `mcmod.info` et les fichiers de langue sont lus depuis le jar | Le rendu du nom d'entité |
| 5 | `fml-server-latest.log` | aucune `NoClassDefFoundError`, aucun `ClassNotFoundException` | Aucune classe client chargée | La robustesse sur tous les chemins |
| 6 | `run/server/crash-reports/` | absent | Aucun crash au démarrage | — |
| 7 | Saisie `help` dans le terminal Gradle | texte affiché côté Gradle, absent du journal | Gradle ne transmet pas `System.in` | — |
| 8 | `--no-daemon` + `help` | même comportement | Le daemon n'est pas la cause | — |

Avertissements non bloquants observés : `The binary patch set is missing` et `FML appears to be missing any signature data` (environnement de développement), échec de la vérification de version Forge (JSON inattendu).

## F. Problèmes et limites

- **Aucune commande exécutée côté serveur** : `/miyabi`, `/summon` et `/miyabi despawn` restent **non vérifiés** sur serveur dédié.
- **Arrêt non gracieux** : `stop` n'a pas pu être envoyé ; la sauvegarde du monde de test n'est pas garantie. Monde jetable, aucune donnée utilisateur.
- **Une seule session** : ni reconnexion, ni changement de dimension, ni duplication.
- **Pack GTNH non testé** : seul l'environnement de développement a été lancé.
- **`spotlessCheck` toujours non exécuté**.
- **Nom d'entité toujours non observé en jeu**.

## G. Git

| | Avant | Après |
|---|---|---|
| Branche | `feat/phase1-entity-lang` | inchangée |
| HEAD | `7959bb6` | `7959bb6` |
| Fichiers suivis modifiés | aucun | `RAPPORT.md` |
| Non suivis | aucun | `reports/INT-20261128-04.md` |
| Staging | vide | vide |

- Commits : **aucun**. Push, merge, rebase, changement de branche : aucun.
- Synchronisation distante : `origin/feat/phase1-entity-lang` = `7959bb6` au moment de l'intervention (dernier `push` de l'addendum A1).

## H. Revue externe (Cline)

**Statut : en attente.** Points à vérifier en priorité :

1. Le démarrage complet du serveur suffit-il à prouver l'absence de classe client sur serveur dédié, ou faut-il une invocation d'entité pour conclure ?
2. Comment piloter la console d'un `runServer` RFG (RCON, `standardInput`, tâche dédiée) pour tester `/miyabi` sans client ?
3. L'arrêt par terminaison du processus est-il acceptable pour ce type de test, ou faut-il documenter une procédure `stop` ?
4. Faut-il activer `enable-rcon` dans `run/server` uniquement, ou ajouter un script de test hors dépôt ?
5. Le `online-mode=false` du template doit-il être signalé comme risque de sécurité dans `server.properties` du run de développement ?

### Addendum A1 — 2026-11-29, 15:30 → 15:46 — Commit de l'entrée, RCON et tests réels des commandes

**Commit.** L'entrée a été committée en `a7abc17` puis poussée sur `feat/phase1-entity-lang` ; `git status` vide après l'opération. Ceci corrige la section G ci-dessus, rédigée avant les opérations Git.

**RCON : impasse documentée.** `enable-rcon=true`, `rcon.password` et `rcon.port=25575` ont été ajoutés à `run/server/server.properties` (sauvegarde préalable). L'authentification réussit, puis le serveur lève une `NullPointerException` dans `RConThreadClient.run` (l. 57). Cause [FAIT, source lue] : le bloc `finally` (l. 130-133) appelle `closeSocket()` à chaque itération, **y compris après les `continue`** des cas 2 et 3 ; `closeSocket()` met `clientSocket` à `null` (l. 197). La boucle reprend avec une socket nulle → NPE. **Le RCON de 1.7.10 ne permet donc aucune commande** : l'implémentation vanilla est inutilisable, ce n'est pas un défaut du mod. `server.properties` a été restauré (RCON désactivé).

**Contournement retenu.** Gradle ne transmet pas `System.in` au serveur : vérifié avec et sans daemon, et avec `standardInput = System.in` injecté par un script d'init (le build est forké dans un JVM « single-use »). Solution : capture de la ligne de commande exacte du JVM serveur (`Get-CimInstance Win32_Process`) puis lancement direct de cette commande depuis un terminal interactif, avec `run/server` comme répertoire de travail. Aucun fichier du dépôt n'a été modifié pour cela.

**Tests exécutés**, sur serveur propre (`run/server/logs/latest.log`) :

| Commande | Réponse du serveur | Conclusion |
|---|---|---|
| `miyabi` | `/miyabi <spawn [joueur] \| despawn [rayon]>` | commande enregistrée et exécutable côté serveur |
| `summon miyabicompanions.MiyabiCompanion 0 64 0` | `Object successfully summoned` | entité enregistrée, spawn serveur fonctionnel |
| `miyabi despawn 128` | `Miyabi Companions : 1 compagnon(s) retiré(s) dans un rayon de 128 blocs.` | filtre de classe et `setDead()` effectifs |
| `miyabi spawn` (console) | message d'usage | garde « aucun joueur » respectée |
| `miyabi despawn 0` | `The number you have entered (0) is too small, it must be at least 1` | `parseIntBounded` effectif |
| `stop` | `Stopping server` → `Saving worlds` → arrêt | arrêt propre, sauvegarde effectuée |
| — | aucun crash-report | — |

**Préalable de test.** Le chunk (0,0) n'était pas chargé : le spawn initial était en (219, 64, 273). `setworldspawn 0 64 0` a été exécuté, puis le serveur redémarré pour charger la zone. Monde de test jetable, dans `run/` (ignoré).

**Limites.** `/miyabi spawn <joueur>` non testé (aucun joueur connecté) ; `despawn` testé uniquement pour un rayon couvrant l'origine ; aucune persistance/reconnexion testée ; RCON reste inutilisable en 1.7.10 et aucune correction n'a été apportée au mod.

---

# INT-20261129-05 — `pack.mcmeta` et nom d'entité traduit (`en_US` / `fr_FR`)

## Périmètre de revue

- **Objet** : étape E de la Phase 1 — fournir un descripteur de pack de ressources (`pack.mcmeta`) et les clés de traduction du nom d'affichage de `EntityCompanion`, en anglais et en français.
- **Fichier créé** : `src/main/resources/pack.mcmeta`.
- **Fichiers modifiés** : `assets/miyabicompanions/lang/en_US.lang`, `assets/miyabicompanions/lang/fr_FR.lang` (une ligne chacun), `RAPPORT.md` (index, présente entrée, archivage).
- **Fichier créé par archivage** : `reports/INT-20261128-03.md` (texte déplacé sans réécriture).
- **Hors périmètre** : aucun code Java, aucun `mcmod.info`, aucune texture, aucune dépendance, aucun lancement de client ou de serveur, aucun commit ni push.
- **Point d'attention** : la clé de traduction dépend du nom d'enregistrement FML de l'entité ; une faute de casse laisserait le nom brut à l'écran.

## A. Informations générales

| Élément | Valeur |
|---|---|
| Date / heure | 2026-11-29, heure non relevée (horodatage non instrumenté) |
| Objectif | Étape E : `pack.mcmeta` + nom d'entité traduit ; compilation de contrôle |
| Branche Git | `feat/phase1-entity-lang`, créée depuis `master` (`abc1b4f`) |
| État Git avant | `chore/review-tooling` à `d6b7073`, arbre propre ; `master` locale à `bdfc589`, en retard de 2 commits sur `origin/master` |
| État Git après | `feat/phase1-entity-lang` sur `abc1b4f` ; deux fichiers suivis modifiés, un non suivi ; aucun staging, aucun commit |
| Autorisation | Explicite : mise à jour de la branche depuis `master`, création d'une branche dédiée, étape E, compilation |

## B. Résumé des travaux

1. **Synchronisation** : `git fetch origin --prune` ; `git switch master` ; `git pull --ff-only` → `abc1b4f` (merge de la PR #1).
2. **Branche de travail** : `feat/phase1-entity-lang`, créée depuis `master`.
3. **`pack.mcmeta`** : `pack_format` 1, description « Miyabi Companions resources ».
4. **Traductions** : `entity.miyabicompanions.MiyabiCompanion.name` ajouté dans `en_US` (« Miyabi Companion ») et `fr_FR` (« Compagnon Miyabi »).
5. **Contrôle** : `./gradlew compileJava processResources` réussi, ressources copiées, JSON valide.

**Clé retenue** [FAIT, source lue] : `Entity.getCommandSenderName()` (`Entity.java`, l. 2276-2287) construit `"entity." + EntityList.getEntityString(this) + ".name"`. `EntityLivingBase` ne redéfinit pas cette méthode. Le nom d'enregistrement FML `miyabicompanions.MiyabiCompanion` est prouvé par le test A (`INT-20261129-03`) : `/summon miyabicompanions.MiyabiCompanion` a réussi.

**Effet du `pack.mcmeta`** [HYPOTHÈSE] : le journal du test A montre déjà `FMLFileResourcePack:Miyabi Companions`, donc FML chargeait les ressources du mod sans descripteur. Le fichier rend le pack explicite et déclare son format ; aucun effet observable n'a encore été mesuré.

**Retour utilisateur consigné** : l'objet « Miyabi Keepsake » a été testé en jeu et se comporte comme prévu.

## C. Modifications du code

| Chemin | Nature | Lignes | Comportement ajouté ou modifié | Interactions |
|---|---|---|---|---|
| `src/main/resources/pack.mcmeta` | créé | 6 | Décrit le pack de ressources du mod (`pack_format` 1) | Chargement des ressources par FML |
| `assets/miyabicompanions/lang/en_US.lang` | modifié | +1 | `entity.miyabicompanions.MiyabiCompanion.name=Miyabi Companion` | `Entity.getCommandSenderName()` |
| `assets/miyabicompanions/lang/fr_FR.lang` | modifié | +1 | `…=Compagnon Miyabi` | idem |
| `RAPPORT.md` | modifié | index + entrée | Traçabilité ; archivage de `INT-20261128-03` | — |
| `reports/INT-20261128-03.md` | créé | — | Archive de l'entrée retirée, texte inchangé | — |

Aucun fichier Java ni Gradle touché. `mcmod.info` inchangé.

## D. Architecture et sécurité

| Domaine | Conséquence |
|---|---|
| Autorité serveur / client | **Non concerné** : ressources purement client, aucun import client ajouté au code commun. |
| Paquets réseau et autorisations | **Non concerné**. |
| Persistance et cycle de vie | **Non concerné**. |
| Compatibilité Forge 1.7.10 / GTNH 2.9.2 / Java 8 | `pack_format` 1 est le format de 1.7.10 ; aucun bytecode modifié. |
| Sécurité | Aucune donnée, aucun accès réseau. |

## E. Tests et vérifications

| # | Commande / observation | Environnement | Résultat | Ce que cela démontre | Ce que cela ne démontre pas |
|---|---|---|---|---|---|
| 1 | `git fetch origin --prune`, `git pull --ff-only` | Git Bash, dépôt local | `abc1b4f`, fast-forward | `master` locale à jour | L'état distant futur |
| 2 | `git switch -c feat/phase1-entity-lang` | idem | branche créée | Base de travail isolée | — |
| 3 | `./gradlew compileJava processResources --console=plain` | JDK du projet, Gradle wrapper | `BUILD SUCCESSFUL in 1m 8s`, exit 0 | Compilation et copie des ressources | Le rendu du nom en jeu |
| 4 | `python -m json.tool src/main/resources/pack.mcmeta` | Git Bash | JSON valide | Syntaxe correcte | Que FML l'accepte |
| 5 | `cmp` source ↔ `build/resources/main` (3 fichiers) | idem | identiques | Ressources réellement empaquetées | — |
| 6 | `grep -c $'\r'` sur les 3 fichiers | idem | 0 | Fins de ligne LF | — |
| 7 | Retour utilisateur sur l'objet | Jeu réel, client de développement | « comportement comme espéré » | L'objet fonctionne | Le détail exact des points testés |

Aucun lancement de client ou de serveur pour cette étape : la résolution des clés n'est **pas** vérifiée en jeu.

## F. Problèmes et limites

- **Nom d'entité non vérifié en jeu** : la clé est déduite de la source et du nom d'enregistrement ; seule une observation en jeu la confirmera.
- **`pack.mcmeta` sans effet mesuré** : FML chargeait déjà les ressources du mod.
- **`mcmod.info` non traduit** : hors périmètre.
- **`d6b7073` absent de `master`** : l'addendum A2 et la règle `.gitignore` ne vivent que sur `chore/review-tooling` ; la présente branche ne les contient pas. Cherry-pick ou PR dédiée à décider (opération Git non autorisée ici).
- **`spotlessCheck` toujours non exécuté**.

## G. Git

| | Avant | Après |
|---|---|---|
| Branche | `chore/review-tooling` | `feat/phase1-entity-lang` |
| HEAD | `d6b7073` | `abc1b4f` |
| Fichiers suivis modifiés | aucun | `lang/en_US.lang`, `lang/fr_FR.lang` |
| Non suivis | aucun | `src/main/resources/pack.mcmeta` |
| Staging | vide | vide |

- Opérations exécutées, toutes autorisées par la demande : `fetch`, `switch master`, `pull --ff-only`, `switch -c feat/phase1-entity-lang`.
- Commits : **aucun**. Push : **aucun**. Merge, rebase, tag : aucun.
- Synchronisation distante : vérifiée pendant l'intervention (`origin/master` = `abc1b4f`), non garantie ensuite.

## H. Revue externe (Cline)

**Statut : en attente.** Points à vérifier en priorité :

1. `entity.miyabicompanions.MiyabiCompanion.name` est-elle la clé exacte pour une entité FML en 1.7.10 (casse et séparateur compris) ?
2. `pack_format: 1` est-il correct pour 1.7.10, et quelles conséquences en cas d'erreur ?
3. L'ajout d'un `pack.mcmeta` peut-il modifier la priorité des packs et masquer une ressource d'un autre mod ?
4. Faut-il traduire `mcmod.info` dans la même étape ?
5. L'absence de `d6b7073` dans `master` doit-elle être corrigée avant la suite ?

### Addendum A1 — 2026-11-29 — Commit, fusion et publication

**Contexte.** Cette entrée a été rédigée avant les opérations Git ; sa section G indique « aucun commit ». Complément daté, sans réécriture du corps.

- Commit `14931e9` « Ajoute pack.mcmeta et le nom d'entité traduit » : 5 fichiers, +247 / −135.
- Fusion de `origin/master` (`ed8d3ae`, merge de la PR #2) dans `feat/phase1-entity-lang` : commit de fusion `c6f9dff` ; auto-merge de `RAPPORT.md` (hunks disjoints, aucun conflit) ; `.gitignore` repris de `master`.
- Push de `feat/phase1-entity-lang` vers `origin`, upstream configuré ; PR restant à ouvrir.
- Vérifications après fusion : 6 entrées `# INT-` dans `RAPPORT.md`, addendum A2 présent (l. 255), entrée 05 en tête, `git status` propre, aucun fichier non suivi.
- Aucune recompilation : la fusion ne touche ni le code ni les ressources ; la dernière compilation reste `BUILD SUCCESSFUL in 1m 8s` sur `14931e9`.

**Limites** : PR non ouverte au moment de la rédaction ; `spotlessCheck` toujours non exécuté ; résolution en jeu du nom d'entité toujours non observée.

---

# INT-20261129-04 — Hitbox, objet de création et commande /miyabi

## Périmètre de revue

- **Fichiers modifiés** : `entity/EntityCompanion.java` (taille de collision), `CommonProxy.java` (enregistrement de l'objet, enregistrement de la commande).
- **Fichiers créés** : `item/ItemKeepsake.java`, `command/CommandMiyabi.java`, `util/CompanionSpawn.java`, `assets/miyabicompanions/textures/items/keepsake.png` (16 × 16), `assets/miyabicompanions/lang/en_US.lang`, `assets/miyabicompanions/lang/fr_FR.lang`, `reports/INT-20261128-02.md` (archivage).
- **Hors périmètre** : aucun changement de rendu, de modèle, de `ClientProxy` ni de `MiyabiCompanions`.
- **Point d'attention** : la commande est le premier code du mod qui s'exécute côté serveur à la demande d'un joueur ; vérifier qu'aucun import client n'y a été introduit.

## A. Informations générales

| Élément | Valeur |
|---|---|
| Date / heure | 2026-11-29, de ~03:30 à ~04:10 |
| Branche / HEAD | `chore/review-tooling` @ `bdfc589` |
| Autorisation | Explicite : hitbox `setSize(0.5F, 0.9375F)`, livrables C (objet) et D (commande), compilation |
| Bytecode produit | major 52 (vérifié sur les cinq classes concernées) |

## B. Résumé des travaux

1. **Hitbox** : `setSize(0.5F, 0.9375F)` dans le constructeur d'`EntityCompanion`, alignée sur 20 unités de modèle × 0,75.
2. **Objet** : `ItemKeepsake`, enregistré comme `miyabicompanions:keepsake`, clic droit → invoque un compagnon devant le joueur, propriétaire = joueur, consommé hors créatif.
3. **Commande** : `/miyabi spawn [joueur]`, niveau OP 2, avec complétion des sous-commandes et des noms de joueurs — ce que `/summon` vanilla n'offre pas en 1.7.10.
4. **Facteur commun** : `CompanionSpawn.spawnFor(EntityPlayer)` évite de dupliquer le positionnement et l'attribution de propriétaire.
5. **Ressources** : texture d'objet 16 × 16 et traductions `en_US` / `fr_FR`.
6. **Incident traité** : une normalisation de fins de ligne (`sed`) a été appliquée par erreur aux deux PNG ; ils ont été régénérés depuis leurs scripts et comparés au build (`cmp`).

## C. Modifications du code

| Chemin | Nature | Comportement | Interactions |
|---|---|---|---|
| `entity/EntityCompanion.java` | modifié | `setSize(0.5F, 0.9375F)` après `super(world)` | `boundingBox`, `getEyeHeight` (≈ 0,797), collisions |
| `item/ItemKeepsake.java` | créé | Clic droit → `CompanionSpawn.spawnFor`, côté serveur uniquement | `CreativeTabs.tabMisc`, texture `keepsake` |
| `command/CommandMiyabi.java` | créé | `/miyabi spawn [joueur]`, permission 2, complétion | `CompanionSpawn`, `MinecraftServer.getAllUsernames()` |
| `util/CompanionSpawn.java` | créé | 1,5 bloc devant le joueur, yaw du joueur, propriétaire | Entité, monde |
| `CommonProxy.java` | modifié | `GameRegistry.registerItem`, `registerServerCommand` | `FMLServerStartingEvent` déjà délégué |
| `assets/.../lang/*.lang` | créés | `item.miyabi_keepsake.name` | Affichage de l'objet |
| `assets/.../textures/items/keepsake.png` | créé | Plaque de bois, cordon, gemme | `setTextureName` |

## D. Architecture et sécurité

| Domaine | Constat |
|---|---|
| Frontière client/serveur | Les trois classes ajoutées sont communes ; `grep` ne trouve aucun `net.minecraft.client` hors de `.../client/`. |
| Autorité | Spawn protégé par `!world.isRemote` côté objet ; commande enregistrée sur `FMLServerStartingEvent`, donc serveur uniquement. |
| Permissions | `/miyabi` exige le niveau 2 (OP) ; la console doit nommer un joueur. |
| Données client | Seul un nom de joueur transite ; il est résolu par le serveur. |
| Collisions | Largeur 0,5 : passe une ouverture d'un bloc. Hauteur 0,9375 < 1 : tient sous un plafond d'un bloc. `getEyeHeight()` = 0,9375 × 0,85 ≈ 0,797. |
| Persistance | Propriétaire toujours écrit en NBT et dans les données de spawn. |

## E. Tests et vérifications

| # | Commande | Résultat | Ce que cela prouve | Ce que cela ne prouve pas |
|---|---|---|---|---|
| 1 | `./gradlew compileJava processResources` | `BUILD SUCCESSFUL` | Les trois classes et les deux fichiers modifiés compilent | Le comportement en jeu |
| 2 | `javap -v` sur `EntityCompanion`, `ItemKeepsake`, `CommandMiyabi`, `CompanionSpawn`, `CommonProxy` | `major version: 52` ×5 | Cible Java 8 | — |
| 3 | `find build/resources/main/assets -type f` | 4 fichiers (2 textures, 2 langues) | Ressources empaquetées au bon chemin | Le rendu de l'objet |
| 4 | `grep -rln "net.minecraft.client"` hors `client/` | aucun résultat | Séparation client/serveur | — |
| 5 | `file` sur les fichiers Java | texte UTF-8, 0 CR | Fins de ligne LF | — |
| 6 | Décodage PNG | entité 64 × 32 (ct 6, 1024/1024 inutilisés transparents) ; objet 16 × 16 (ct 6, 104/256 opaques) | PNG valides | Le rendu visuel |
| 7 | `cmp` source ↔ `build/resources/main` | identiques | Copie Gradle fidèle | — |
| 8 | `git status --short` | `M CommonProxy.java`, `M ClientProxy.java`, `D LICENSE`, nouveaux `command/`, `item/`, `util/`, `assets/` | Périmètre respecté | — |

## F. Problèmes et limites

1. **Aucun test en jeu** de la hitbox, de l'objet ou de la commande ; la compilation ne prouve rien du comportement.
2. **Effets de la hitbox non mesurés** : collisions, ouvertures, dégâts de chute, caméra.
3. **Objet** : clic droit non exécuté ; texture non vue ; consommation hors créatif non vérifiée.
4. **Commande** : non exécutée ; complétion et usage console non testés.
5. **Incident PNG** : `sed` appliqué par erreur aux binaires ; textures régénérées et vérifiées, risque d'outillage consigné.
6. **`pack.mcmeta` et nom d'entité traduit** : hors périmètre de cette entrée.
7. **`spotlessCheck` non exécuté**.

## G. Git

| | Avant | Après |
|---|---|---|
| Branche / HEAD | `chore/review-tooling` @ `bdfc589` | inchangés |
| Suivi modifié | `ClientProxy.java`, `CommonProxy.java`, `LICENSE` supprimé | identiques |
| Non suivis | `entity/`, `client/`, `assets/`, `reports/`, `RAPPORT.md`… | + `command/`, `item/`, `util/` |
| Staging | vide | vide |

- Commits, push, fetch, pull, merge, rebase, changement de branche : **aucun**.
- Synchronisation distante : **[INCONNU]**.

## H. Revue externe (Cline)

**Statut : en attente.** Points à vérifier :

1. `setSize(0.5F, 0.9375F)` est-il cohérent avec `ARCHITECTURE.md` et sans effet de bord sur `getEyeHeight`, les dégâts de chute et le pathfinding ?
2. `CompanionSpawn` ne vérifie pas le côté : la garde `!world.isRemote` est-elle suffisante pour tous les appelants futurs ?
3. La commande doit-elle accepter un joueur cible (usage OP) ou se limiter à l'expéditeur ?
4. La complétion via `MinecraftServer.getServer().getAllUsernames()` est-elle correcte en solo et en serveur dédié ?
5. L'incident PNG doit-il conduire à une règle d'outillage (jamais de traitement texte sur un binaire) ?

### Addendum A1 — 2026-11-29, ~04:30 — Validation en jeu (utilisateur) et `/miyabi despawn`

**Contexte.** Tests manuels de l'utilisateur après la rédaction de cette entrée : hitbox, commandes, `/kill`.

| # | Observation rapportée par l'utilisateur | Statut |
|---|---|---|
| 1 | Hitbox corrigée, cohérente avec le modèle | **[FAIT]** (observation en jeu, non instrumentée) |
| 2 | `/miyabi spawn` fonctionnelle | **[FAIT]** |
| 3 | `/kill @e[type=miyabicompanions.MiyabiCompanion]` tue le joueur au lieu des compagnons | **[FAIT]** ; cause identifiée |
| 4 | Objet « Miyabi Keepsake » (icône, consommation) | **non testé** (non mentionné par l'utilisateur) |

**Cause du point 3** [FAIT, source lue] : `net/minecraft/command/CommandKill.processCommand` ne lit jamais `args` et exécute `getCommandSenderAsPlayer(sender).attackEntityFrom(DamageSource.outOfWorld, Float.MAX_VALUE)`. En 1.7.10, `/kill` n'accepte aucune cible ; les sélecteurs `@e` datent de 1.8. Ce n'est pas un défaut du mod.

**Décision (utilisateur, 2026-11-29)** : ajouter `/miyabi despawn [rayon]` — rayon 16 par défaut, 128 maximum, permission 2, **uniquement** `EntityCompanion`, suppression immédiate par `setDead()`.

**Correction documentaire** : `ROADMAP.md` l. 42 (critère d'acceptation de la Phase 1) ne demande plus `/kill` mais `/miyabi despawn`, avec la justification.

**Vérifications exécutées** : `./gradlew compileJava` → `BUILD SUCCESSFUL` ; `javap -v CommandMiyabi` → `major version: 52`.

**Limites** : `/miyabi despawn` n'a pas été exécutée en jeu ; la console (expéditeur sans position) agit à l'origine du monde ; l'objet reste non testé ; les observations 1 à 3 ne sont pas instrumentées (aucun log analysé pour ces manipulations).

### Addendum A2 — 2026-11-29 — Commit, push et fusion de la branche

**Périmètre** : publication du travail de la Phase 1, puis nettoyage de l'index de travail.

- Commit `2dd9a45` « Phase 1 : entité, rendu, objet de création et commandes /miyabi » : 25 fichiers, +2 619 / −23 lignes.
- Push de `chore/review-tooling` vers `origin`, upstream créé ; `master` locale inchangée à ce moment (`bdfc589`).
- Pull request **#1** fusionnée dans `master`, branche par défaut du dépôt (il n'existe **pas** de branche `main`) : merge commit `abc1b4f`. La protection de `master` a donc bien imposé le passage par une PR.
- Fichiers volontairement exclus du commit : `runserver.err`, `runserver.out` (journaux d'exécution). Ils sont désormais inscrits dans `.gitignore` et supprimés du disque.

**Vérifications** : `git branch -r --contains 2dd9a45` → `origin/master` ; `origin/master` pointe sur `abc1b4f` ; `git status --porcelain` vide après ce nettoyage.

**Limites** : aucun test en jeu supplémentaire ; l'objet, le serveur dédié et le jar GTNH restent non vérifiés. La branche locale `chore/review-tooling` ne contient pas le merge commit `abc1b4f` ; elle doit être rebasée ou abandonnée au profit de `master` avant la suite.

---

# INT-20261129-03 — Test A : premier spawn réel du compagnon en client de développement

## Périmètre de revue

- **Objet** : exécution réelle du mod dans le client de développement (`runClient`), invocation par `/summon`, analyse du log, correction du niveau de log au premier spawn.
- **Fichiers modifiés** : `entity/EntityCompanion.java` (une ligne : `warn` → `debug`), `RAPPORT.md` (index, présente entrée), `reports/INT-20261128-01.md` (archivage).
- **Fichiers créés par l'exécution, hors dépôt** : `run/client/` (config, logs, sauvegarde du monde « New World »).
- **Hors périmètre** : aucune modification du rendu, du modèle, de la texture, de `CommonProxy` ou de `ClientProxy` ; aucun test de serveur dédié ; aucun jar installé dans GTNH.
- **Point d'attention** : la hitbox (0,6 × 1,8, héritée d'`Entity`) est incohérente avec la taille visuelle ; défaut identifié, **non corrigé** faute d'autorisation.

## A. Informations générales

| Élément | Valeur |
|---|---|
| Date / heure | 2026-11-29, de ~02:47 à ~03:25 |
| Branche / HEAD | `chore/review-tooling` @ `bdfc589` |
| Autorisation | Explicite : lancer `runClient`, analyser le log, passer le `WARN` en `DEBUG`, rédiger la présente entrée |
| Commande | `./gradlew runClient --console=plain` (sortie capturée hors dépôt) |
| JVM du jeu constatée | `Java Version: 1.8.0_512, Temurin`, `-Xms1G -Xmx6G` |
| Forge constaté | `Forge Mod Loader version 7.99.40.1614`, `MinecraftForge v10.13.4.1614` |
| GPU / OpenGL | `AMD Radeon RX 6650 XT`, `4.6.0 Compatibility Profile` |
| Monde | `New World`, créatif, cheats activés |

## B. Résumé des travaux

1. Lancement du client de développement ; le mod se charge (`successfully loaded 4 mods`), `ClientProxy.preInit` s'exécute sans exception.
2. Création d'un monde créatif avec cheats par l'utilisateur, puis `/summon miyabicompanions.MiyabiCompanion ~ ~ ~3`.
3. Spawn réussi (`Object successfully summoned`) ; entité rendue, sans texture manquante ni exception de rendu.
4. Observations utilisateur : **nametag conservé après renommage et reconnexion** ; modèle jugé correct, aucun défaut visuel remarqué ; **hitbox identique à celle d'un joueur**, trop grande pour un modèle de 0,9375 bloc.
5. Correction du niveau de log : le message « profil absent » au premier spawn passe de `WARN` à `DEBUG`.
6. Archivage de `INT-20261128-01` (règle de rétention : septième entrée).

## C. Modifications du code

| Chemin | Nature | Comportement | Interactions |
|---|---|---|---|
| `entity/EntityCompanion.java` (`readEntityFromNBT`) | `LOG.warn` → `LOG.debug` (message aussi précisé : « absent » et non « absent ou invalide ») | Un premier spawn ne produit plus d'avertissement | Aucune : même branche, même UUID aléatoire conservé |
| `RAPPORT.md`, `reports/INT-20261128-01.md` | documentation | Traçabilité et archivage | Entrée archivée déplacée sans réécriture |

## D. Architecture et sécurité

| Domaine | Constat |
|---|---|
| Frontière client/serveur | Le spawn se produit **côté serveur intégré** (`[Server thread/INFO]`) ; le rendu côté client ne produit aucune exception. Aucun appel client depuis le code commun. |
| Persistance | Le nom personnalisé survit à la reconnexion : `CustomName` est écrit et relu par `EntityLiving`, ce qui valide la voie vanilla prévue. |
| Hitbox | `Entity` fixe `width = 0.6F`, `height = 1.8F` ; le modèle mesure 0,9375 bloc après échelle 0,75. La hitbox est donc ~2× trop haute. **Défaut réel, non corrigé.** |
| Autorité | La commande est exécutée par le serveur intégré (niveau 2), pas par le client. |

## E. Tests et vérifications

| # | Preuve (fichier, ligne) | Résultat | Ce que cela prouve | Ce que cela ne prouve pas |
|---|---|---|---|---|
| 1 | `fml-client-latest.log` : `Java Version: 1.8.0_512, Temurin` | conforme | La JVM du jeu est bien Java 8 | — |
| 2 | `fml-client-latest.log` : `Forge Mod Loader has successfully loaded 4 mods` | conforme | Le mod se charge avec Forge 10.13.4.1614 | Le comportement en pack GTNH |
| 3 | `fml-client-latest.log` : `[miyabicompanions]: I am MiyabiCompanions at version bdfc589…-dirty` | conforme | `MiyabiCompanions.preInit` a été appelé | Que le rendu soit correct |
| 4 | `latest.log` : `[02:54:07] [Server thread/INFO] [Developer: Object successfully summoned]` et `[CHAT] Object successfully summoned` | succès | La commande résout le nom `miyabicompanions.MiyabiCompanion`, crée et fait apparaître l'entité | — |
| 5 | `fml-client-latest.log` : aucune ligne `missing texture`, `missingno`, `Couldn't render`, `GL error`, exception | négatif | Le rendu ne signale aucune erreur | Que les proportions soient exactes |
| 6 | Capture d'écran fournie par l'utilisateur | entité visible, palette attendue | La texture est trouvée et mappée (pas de damier magenta) | Les yeux, les bras, l'ombre : non jugeables à cette résolution |
| 7 | Observation utilisateur : renommage + reconnexion | nametag conservé | `CustomName` est persisté et relu | Le cas multi-joueurs ou serveur dédié |
| 8 | `fml-client-latest.log` : `[02:54:07] [Server thread/WARN] [miyabicompanions/]: profil absent…` | observé | Le chemin nominal passait par `WARN` | — (corrigé depuis) |
| 9 | `./gradlew compileJava` après correction | `BUILD SUCCESSFUL`, exit 0 | La correction compile | Que le log ne contient plus le message : **non rejoué en jeu** |
| 10 | `javap -v` sur `EntityCompanion.class` | `major version: 52` | Bytecode Java 8 | — |

Messages non bloquants relevés : `Can't keep up! Running 4799ms behind` (génération de chunks), `Only one OpenAL context…` (double initialisation audio du client de dev), `missing a pack.mcmeta file, substituting a dummy one` (Forge et FML ont le même).

## F. Problèmes et limites

1. **Hitbox trop grande** : 0,6 × 1,8 contre un modèle de 0,9375 bloc de haut. Correction proposée (non appliquée) : `setSize(0.5F, 0.9375F)` dans le constructeur, à valider en jeu (collisions, passage de portes, dégâts de chute).
2. **Rendu partiellement vérifié** : la capture est ré-encodée et l'entité y fait ~30 px ; yeux, bras et ombre n'ont pas été examinés par l'agent. L'utilisateur ne signale aucun défaut visuel.
3. **Animation non observable** : `EntityCompanion` n'a aucune IA de déplacement ; `limbSwing` reste à zéro et la pose reste neutre. Ce n'est pas un défaut de rendu.
4. **`/kill` et chute non testés** : l'utilisateur n'en a pas eu le temps. Les critères de la Phase 1 ne sont donc pas tous couverts.
5. **Correction du log non rejouée** : seule la compilation est vérifiée ; l'absence du message en jeu reste à constater.
6. **Aucun test serveur dédié** : `runServer` exige une acceptation d'EULA, non autorisée.
7. **Aucun test en pack GTNH** : le jar n'a pas été reconstruit ni installé ; `runClient` ne reproduit pas GTNH 2.9.2.
8. **Nom affiché** : pas de fichier de langue ; le nom reste une clé brute. Le message vanilla « Object successfully summoned » est générique et n'indique pas un défaut de nommage.

## G. Git

| | Avant | Après |
|---|---|---|
| Branche / HEAD | `chore/review-tooling` @ `bdfc589` | inchangés |
| Suivi modifié | `ClientProxy.java`, `CommonProxy.java` (hérités), `LICENSE` supprimé | identiques |
| Non suivis | `entity/`, `client/`, `assets/`, `reports/`, `RAPPORT.md`, `AGENTS.md`, `.clinerules/`, `.coderabbit.yaml`, `runserver.*` | + `run/` (logs et sauvegarde du monde de test) |
| Staging | vide | vide |

- Commits, push, fetch, pull, merge, rebase, changement de branche : **aucun**.
- Synchronisation distante : **[INCONNU]**.
- `run/` n'est pas versionné et n'a pas été ajouté au dépôt.

## H. Revue externe (Cline)

**Statut : en attente.** Points à vérifier :

1. La taille de hitbox proposée (0,5 × 0,9375) est-elle cohérente avec `ARCHITECTURE.md` et sans effet de bord (pathfinding, dégâts de chute, `getEyeHeight`) ?
2. La persistance du nametag observée valide-t-elle réellement `setCustomNameTag` + `readEntityFromNBT`, ou faut-il un test supplémentaire (mort/respawn, changement de dimension) ?
3. Le passage de `WARN` à `DEBUG` est-il le bon niveau pour un premier spawn ?
4. Les critères de la Phase 1 restants (`/kill`, chute, rechargement) sont-ils suffisamment couverts par ce test pour être considérés comme validés ?

---

# INT-20261129-02 — Modèle, rendu et texture placeholder du compagnon

## Périmètre de revue

- **Fichiers créés** : `client/model/ModelCompanion.java`, `client/render/RenderCompanion.java`, `assets/miyabicompanions/textures/entity/companion.png` (64 × 32), `reports/INT-20261128-00.md` (archivage).
- **Fichiers modifiés** : `ClientProxy.java` (surcharge `preInit`), `RAPPORT.md` (index, présente entrée, retrait de l'entrée archivée).
- **Lecture seule** : sources MCP 1.7.10, `git status`, `git diff`, `javap`.
- **Hors périmètre, volontairement** : `EntityCompanion.java`, `CommonProxy.java`, toute autre classe ; aucun lancement de Minecraft ou de serveur.

## A. Informations générales

| Élément | Valeur |
|---|---|
| Date / heure | 2026-11-29, de ~02:45 à ~03:10 |
| Objectif | Première version visible du compagnon : modèle placeholder, rendu, texture, câblage client |
| Branche Git | `chore/review-tooling`, HEAD `bdfc589` |
| État Git avant | `M CommonProxy.java`, `D LICENSE`, `?? entity/`, `?? client/` (deux classes), `?? RAPPORT.md`, `?? AGENTS.md`, `?? .clinerules/`, `?? .coderabbit.yaml`, `?? runserver.*` |
| État Git après | `M src/main/java/com/miyabi/companions/ClientProxy.java` (suivi, modifié) ; ajout de `?? client/model/`, `?? client/render/`, `?? assets/` et `?? reports/` ; aucun staging |
| Autorisation | Explicite : texture, `ClientProxy`, rapport et archivage |

## B. Résumé des travaux

1. **Modèle** : `ModelCompanion extends ModelBase`, six `ModelRenderer` (tête, torse, deux bras, deux jambes), proportions chibi conformes à `ARCHITECTURE.md` §7 : 20 unités de haut, tête 8 unités (40 %), pieds à `y = 24` (repère de `RendererLivingEntity`).
2. **Rendu** : `RenderCompanion extends RenderLiving`, ombre 0,35, échelle 0,75 dans `preRenderCallback` (0,9375 bloc de haut), texture `miyabicompanions:textures/entity/companion.png`, `register()` statique.
3. **Texture** : PNG 64 × 32 généré par script local, régions UV conformes aux boîtes (`tête 0,0`, `torse 32,0`, `bras 32,10`, `jambe 44,10`), zones inutilisées transparentes.
4. **Câblage** : `ClientProxy.preInit` appelle `super.preInit(event)` **puis** `RenderCompanion.register()`. Sans le `super`, l'entité ne serait pas enregistrée et le rendu n'aurait rien à associer.
5. **Archivage** : l'ajout d'une septième entrée impose la règle de rétention ; `INT-20261128-00` a été déplacé **sans modification** dans `reports/INT-20261128-00.md` (117 lignes), puis retiré de `RAPPORT.md` avec sa ligne d'index.

## C. Modifications du code

| Chemin | Nature | Comportement | Interactions |
|---|---|---|---|
| `client/model/ModelCompanion.java` | créé | Géométrie et animation de marche | Aucun import commun ; `@SideOnly(CLIENT)` |
| `client/render/RenderCompanion.java` | créé | Texture, échelle, ombre, enregistrement | Référence `EntityCompanion` (commun) et `ModelCompanion` |
| `ClientProxy.java` | modifié | `preInit` → `super` puis `register()` | Hérite de `CommonProxy` |
| `assets/miyabicompanions/textures/entity/companion.png` | créé | Texture 64 × 32 | Référencée par `ResourceLocation` |
| `RAPPORT.md` / `reports/INT-20261128-00.md` | modifié / créé | Traçabilité et archivage | Entrée archivée inchangée |

## D. Architecture et sécurité

| Domaine | Conséquence |
|---|---|
| Frontière client/serveur | `ModelCompanion` et `RenderCompanion` sont `@SideOnly(CLIENT)` et vivent dans `...client` ; aucune classe commune ne les importe. Seul `ClientProxy`, chargé par `@SidedProxy` côté client, les référence. |
| Serveur dédié | Aucune classe de rendu ne peut être chargée : le proxy serveur est `CommonProxy`, qui n'en dépend pas. |
| Ressources | La texture est une donnée, pas du code ; un serveur dédié l'ignore. |
| Performance | Six `ModelRenderer`, aucun `new` dans `render`/`setRotationAngles` ; aucun tick serveur ajouté. |
| Autorité | Le rendu ne lit que des données déjà décidées côté serveur. |

## E. Tests et vérifications

| # | Commande | Résultat | Ce que cela démontre | Ce que cela ne démontre pas |
|---|---|---|---|---|
| 1 | `./gradlew compileJava` | `BUILD SUCCESSFUL`, exit 0 | Le modèle, le rendu et le proxy compilent | Le rendu à l'écran |
| 2 | `javap -v` sur `ModelCompanion`, `RenderCompanion`, `ClientProxy` | `major version: 52` | Cible Java 8 respectée | — |
| 3 | `processResources` puis inspection de `build/resources/main/assets/...` | Texture présente dans les ressources compilées | Le chemin d'asset est correct | Le chargement par le moteur de textures |
| 4 | Script de vérification PNG (signature, IHDR, IDAT, filtres, alpha) | 64 × 32, RGBA 8 bits, zones inutilisées transparentes | Le PNG est valide et conforme au modèle | Le rendu visuel |
| 5 | `grep` des imports client hors `...client` | Aucun résultat | Séparation client/serveur respectée | — |
| 6 | `git status --short` | Périmètre attendu | Aucun fichier hors autorisation | — |

## F. Problèmes et limites

- **Aucun rendu observé** : ni lancement, ni capture ; l'échelle et la géométrie sont vérifiées par le calcul, pas à l'écran.
- **Modèle et texture placeholders** : le modèle est un assemblage de boîtes, la texture un aplat de couleurs. Ils sont destinés à être remplacés par un modèle personnalisé en Phase 9 (`ROADMAP.md`), sans changer le contrat du rendu.
- **Pas de `passSpecialRender`** : le nom reste affiché par le label vanilla lorsque le joueur vise l'entité, conformément à la décision antérieure (`setAlwaysRenderNameTag(false)`).
- **`spotlessCheck` non exécuté** : la mise en forme peut différer du formateur GTNH.
- **Textures par variante** : une seule texture est fournie ; la sélection par variante appartient à une étape ultérieure.

## G. Git

| | Avant | Après |
|---|---|---|
| Branche | `chore/review-tooling` | inchangée |
| HEAD | `bdfc589` | `bdfc589` |
| Fichiers suivis modifiés | `CommonProxy.java` (hérité), `LICENSE` supprimé (hérité) | + `ClientProxy.java` (modifié) |
| Non suivis | `entity/`, `client/` (2 classes), `RAPPORT.md`, `AGENTS.md`, `.clinerules/`, `.coderabbit.yaml`, `runserver.*` | ajout de `assets/` et `reports/` |
| Staging | vide | vide |

- Commits : **aucun**. Push / pull / fetch / merge / rebase / changement de branche : **aucun**.
- Synchronisation distante : **[INCONNU]**.

## H. Revue externe (Cline)

**Statut : en attente.** Points à vérifier en priorité :

1. Le repère de modèle (pieds à `y = 24`) et l'échelle 0,75 sont-ils corrects pour `RendererLivingEntity` en 1.7.10 ?
2. Les régions UV de la texture correspondent-elles exactement aux boîtes déclarées (tête 8×8×8, torse 8×6×4, membres 3×6×3) ?
3. La redéfinition de `preInit` dans `ClientProxy` respecte-t-elle l'ordre `super` puis enregistrement, sans dupliquer la configuration ?
4. L'archivage de `INT-20261128-00` est-il conforme à la règle de rétention (entrée déplacée sans réécriture) ?
5. Le modèle placeholder est-il suffisamment isolé pour être remplacé par un modèle personnalisé sans toucher au rendu ?
