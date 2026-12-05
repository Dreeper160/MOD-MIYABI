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

# INT-20261203-05 — P4a-05 : sélection du compagnon le plus proche, tests unitaires et pied de page sans troncature morte

## Périmètre de revue

- **[DÉCISION]** Demande utilisateur du 2026-12-03 : « Relis le repli du pied de page : si la troncature avec « … » ne peut pas se déclencher une fois le motif seul retenu, supprime ce niveau. Ensuite passe à P4a-05 avec les tests unitaires du choix du compagnon le plus proche, build et entrée RAPPORT, sans commiter. »
- **[FAIT]** Périmètre livré : revue du pied de page (un niveau retiré), extraction de la règle « plus proche dans la limite » en classe pure, 8 tests unitaires, build, cette entrée, archivage de `INT-20261201-05`.
- **[FAIT]** Hors périmètre : commit, staging, push, fetch, Prism, serveur de test, dépendances, versions, tests en jeu.
- **[FAIT]** Questions pour la revue : la règle de sélection est-elle juste à ses bornes (limite inclusive, égalité, valeurs non finies) ? Le pied de page garde-t-il une garantie suffisante contre le débordement après le retrait ?

## A. Informations générales

- **[FAIT]** Date : 2026-12-03. Agent : Freebuff (Buffy). Branche `master`, HEAD `7c702b4` au début de l'intervention, arbre propre.
- **[FAIT]** Autorisation : message utilisateur cité dans le périmètre ci-dessus ; elle borne l'intervention aux deux points demandés et exclut explicitement le commit.
- **[FAIT]** Environnement : Minecraft 1.7.10 / Forge 10.13.4.1614, GTNHGradle, Jabel, cible bytecode 52. Aucune version, dépendance ou configuration modifiée.

## B. Résumé des travaux

- **[FAIT] 1. Revue du repli du pied de page.** Le repli « nom + motif → motif seul » reste ; le troisième niveau (troncature `trimStringToWidth` + « … ») a été **supprimé** : une fois le repli appliqué, il ne peut plus se déclencher (voir C et F).
- **[FAIT] 2. Sélection du plus proche.** La boucle de `CommandMiyabi.nearestOwned` mêlait filtres de monde et choix du minimum : impossible à tester hors jeu. Le choix est extrait dans `NearestCompanion.indexOfNearest(double[], double)`, pur, et couvert par **8 tests** (`NearestCompanionTest`).
- **[FAIT]** Aucun comportement de jeu modifié : `nearestOwned` applique les mêmes filtres (chargée, vivante, propriétaire, même dimension) et la même limite `MAX_COMMAND_DISTANCE = 48` blocs.

## C. Modifications du code

- **[FAIT] `client/gui/GuiCompanionOrders.java`** : `drawStatusLine()` supprimée ; `drawScreen` dessine directement `statusLine()`, avec un commentaire sur l'invariant ; commentaire ajouté au repli `ack_code` (48 caractères au plus en français). `footerWidth()` conservée : elle sert à la mesure du repli.
- **[FAIT] `command/NearestCompanion.java`** (nouveau, package `command`) : `static int indexOfNearest(double[] distancesSq, double maxDistanceSq)` — rang du plus proche dans la limite, `-1` si aucun ; borne **inclusive** comme `CompanionOrderService` (`distanceSq <= max²`) ; égalité → premier rang ; `NaN` et distances négatives ignorées (sans filtre, `NaN` serait élu, toute comparaison avec `NaN` étant fausse).
- **[FAIT] `command/CommandMiyabi.java`** : `nearestOwned` collecte les candidats valides, construit leurs distances au carré, puis délègue le choix à `NearestCompanion` ; import `java.util.ArrayList` ajouté.
- **[FAIT] `command/NearestCompanionTest.java`** (nouveau) : 8 tests — liste vide, candidat unique, plus proche parmi plusieurs (ordre mélangé), hors limite ignoré, borne exacte acceptée, égalité → premier, `NaN`/négatif ignorés, plus proche retenu malgré des candidats invalides avant lui.
- **[FAIT] `RAPPORT.md`** : cette entrée, index mis à jour, addendum A4 sous `INT-20261203-04`, archivage de `INT-20261201-05` vers `reports/INT-20261201-05.md` (214 lignes, contenu inchangé).

## D. Architecture et sécurité

- **[FAIT]** La règle extraite ne dépend d'aucune classe Minecraft/Forge : elle reste utilisable côté serveur et ne charge aucun type client.
- **[FAIT]** Aucune décision déplacée vers le client : la sélection du plus proche concerne `/miyabi order` (outil de test OP côté serveur) ; le réseau et `CompanionOrderService` sont inchangés.
- **[FAIT]** La validation serveur reste l'unique juge : `nearestOwned` ne fait que choisir une cible parmi des entités déjà validées par le service au moment de l'envoi.
- **[FAIT]** Aucun appel réseau, aucune dépendance, aucune modification de `.coderabbit.yaml`, de Prism ou du serveur de test.

## E. Tests et vérifications

| Commande | Résultat | Prouve | Ne prouve pas |
|---|---|---|---|
| `./gradlew spotlessApply --offline -q` | exit 0 | format conforme | comportement |
| `./gradlew build --offline --console=plain` | `BUILD SUCCESSFUL` (46 s), exit 0 | compilation, checkstyle, tests, assemblage | rendu à l'écran |
| comptage des `build/test-results/test/*.xml` | **274 tests, 31 suites, 0 échec, 0 erreur, 0 ignoré** | non-régression des 266 tests existants + 8 nouveaux passés | aucune classe cliente testée |
| `javap -verbose` sur `GuiCompanionOrders.class` du jar | `major version: 52` | bytecode Java 8 conservé | fonctionnement |

- **[FAIT]** `NearestCompanionTest` : `tests="8"` dans son XML, 0 échec.
- **[FAIT]** Jar : `build/libs/miyabicompanions-7c702b4-master+7c702b4315-dirty.jar`, **189 863 octets**, SHA-256 `2059c875a7ff21a1b5204d10f4017bddf7d08416971f5b5dcba09ac6ce9c4064`.
- **[HYPOTHÈSE]** Les 8 tests couvrent la règle, pas son intégration : `nearestOwned` lui-même (filtres de monde, collecte) n'est couvert par aucun test — il faudrait une entité et un monde.

## F. Problèmes et limites

- **[FAIT] Pourquoi la troncature était morte** : après le repli, les variantes possibles du pied de page sont bornées par les fichiers de langue — `miyabi.gui.ack_code` avec un motif parmi 10 (48 caractères au plus en `fr_FR`), `pending`/`timeout` avec un ordre parmi 6 (48 et 41 au plus), `no_ack` (28). Largeur utile minimale : `panelWidth = min(352, width - 20)`, soit 288 px à la largeur GUI de référence de 320 px. Le niveau ne pouvait donc se déclencher que sous une fenêtre hors des dimensions usuelles ; le garder laissait croire à une protection réelle.
- **[HYPOTHÈSE]** Cette borne repose sur un comptage de caractères : la largeur rendue (48 caractères ≈ 230 px estimés) n'a pas été mesurée avec `FontRenderer`. Si un texte de langue s'allonge, la mesure du repli doit être refaite — c'est écrit en commentaire dans le code.
- **[INCONNU]** Aucun test en jeu : ni le pied de page, ni `/miyabi order` sans UUID n'ont été observés. Le repli et la sélection ne sont prouvés que par le raisonnement et les tests unitaires.
- **[FAIT]** Archiver `INT-20261201-05` était nécessaire pour respecter la règle des six entrées : sept entrées auraient figuré dans `RAPPORT.md`. Le déplacement n'a rien réécrit (214 lignes reprises telles quelles).
- **[FAIT]** Dette inchangée : messages de chat de `/miyabi` en français codé en dur.

## G. Git

- **[FAIT]** Branche `master`, HEAD `7c702b4` (`7c702b43155dc41be30dc89e4cae0e90f925aa7d`).
- **[FAIT]** Arbre modifié, rien de stagé : `GuiCompanionOrders.java`, `CommandMiyabi.java`, `RAPPORT.md` modifiés ; `NearestCompanion.java`, `NearestCompanionTest.java` et `reports/INT-20261201-05.md` nouveaux.
- **[FAIT]** Aucun commit, staging, push, fetch, pull, merge, rebase, tag, changement de branche, conformément à la demande.
- **[FAIT]** Au dernier `push` connu (intervention précédente), `origin/master` valait `7c702b4` ; aucun `fetch` depuis. État distant réel après cette date **[INCONNU]**.

## H. Revue externe ou décision de l'utilisateur

- **[FAIT]** Aucune revue externe sollicitée ni reçue pour cette intervention (CodeRabbit : PR uniquement ; aucun reviewer nommé actif).
- **[DÉCISION]** L'utilisateur a demandé cette intervention et exclu le commit. Commiter les fichiers ci-dessus reste une décision à prendre explicitement.


---

# INT-20261203-04 — P4a-04 : GUI en liste, keybind, `/miyabi order` et textes

## Périmètre de revue

- **[DÉCISION]** Demande utilisateur du 2026-12-03 : « Passe à P4a-04 : GUI en liste, keybind, commande /miyabi order et textes, sans toucher à Prism ni au serveur de test. »
- **[FAIT]** Périmètre livré : service d'ordre partagé réseau/commande, `/miyabi order`, GUI cliente en liste, keybind, textes `en_US`/`fr_FR` de la GUI et de la touche.
- **[FAIT]** Hors périmètre : clips `sit`/`sleep`, HUD et synchronisation d'état (`StatePublic`/`StateOwner`, 4b), pathfinding dédié (4b), Prism, serveur de test, dépendances, versions, commit/push/fetch.
- **[FAIT]** Revue demandée : client passif (aucune décision), aucun type client chargé côté serveur, un seul chemin de validation, liste bornée aux entités connues, textes localisés.

## A. Informations générales

- **[FAIT]** Date : 2026-12-03 ; Windows ; cible Java 8 / GTNH 2.9.2 ; build hors ligne ; Gradle 9.7.1.
- **[FAIT]** Branche `master`, HEAD `71091aa` avant intervention ; arbre modifié, rien d'indexé avant la rédaction.
- **[FAIT]** Aucun serveur, monde, client, EULA, Prism, modpack ou serveur de test lancé ou modifié. Aucune opération Git.

## B. Résumé des travaux

- **[FAIT]** `CompanionOrderService.submit(...)` extrait de `MessageCompanionCommand.Handler` : vérifications monde, arbitrage, cooldown et trace `[INTENT]` en un seul endroit. Le handler réseau ne garde que la structure du paquet et le token bucket.
- **[FAIT]** `/miyabi order <follow|stay|come|go_home|rest|wander> [uuid]` : outil de test OP qui passe par le même service ; sans UUID, prend le compagnon chargé possédé le plus proche dans la limite de 48 blocs.
- **[FAIT]** GUI `GuiCompanionOrders` : liste des compagnons chargés possédés par le joueur, sélection à la souris, six boutons d'ordre, pied de page affichant le dernier acquittement, rafraîchissement toutes les 20 ticks, ne met pas le jeu en pause.
- **[FAIT]** Keybind `M` (catégorie « Miyabi Companions »), enregistrée par `ClientProxy`, ouvre la GUI depuis le HUD uniquement.
- **[FAIT]** Textes `en_US` et `fr_FR` : touche, catégorie, titres, ordres et états des dix codes `AckCode`.
- **[FAIT]** `./gradlew build --offline` : `BUILD SUCCESSFUL`, **266 tests, 30 suites, 0 échec** ; jar `miyabicompanions-71091aa-master+71091aa409-dirty.jar`, **187373 octets**, SHA-256 `af5fbff9bf3571b5634f71f86d66644be1ca53bd70640107fefe2d11147adf04`, bytecode major **52**.
- **[FAIT]** Aucun test unitaire ajouté : les classes client exigent Minecraft et `CompanionOrderService` exige un `EntityPlayerMP`. Les preuves en jeu relèvent de P4a-05 (session solo).

## C. Modifications du code

| Fichier | Nature |
|---|---|
| `network/CompanionOrderService.java` | nouveau ; validation, arbitrage et cooldown partagés |
| `network/MessageCompanionCommand.java` | handler allégé ; appelle le service ; refus d'arbitre non `BUSY` → `DENIED` |
| `command/CommandMiyabi.java` | sous-commande `order`, compagnon le plus proche, complétion |
| `client/gui/GuiCompanionOrders.java` | nouveau ; liste, sélection, six boutons, pied de page |
| `client/input/CompanionKeyHandler.java` | nouveau ; touche et ouverture de la GUI |
| `ClientProxy.java` | enregistrement de la touche et de l'écouteur |
| `lang/en_US.lang`, `lang/fr_FR.lang` | textes de la GUI, des ordres et des acquittements |

## D. Architecture et sécurité

- **[FAIT]** Le client reste passif : la GUI lit `loadedEntityList` et envoie `MessageCompanionCommand` ; elle n'installe aucune intention et n'écrit aucun état.
- **[FAIT]** La liste ne contient que des entités déjà connues du client, dont le propriétaire et l'UUID de profil viennent des données de spawn (`writeSpawnData`, 32 octets). Aucune donnée serveur supplémentaire n'est demandée.
- **[FAIT]** Le serveur reste seul juge : validation inchangée (`INVALID` → `LIMIT_REACHED` → `NOT_FOUND` → `NOT_OWNER` → `OUT_OF_RANGE` → `UNLOADED` → `COOLDOWN` → `OK`), cooldown marqué uniquement sur `OK`.
- **[FAIT]** Un seul chemin de validation : réseau et commande passent par `CompanionOrderService`. La commande ne peut pas accepter ce que le paquet refuse.
- **[FAIT]** Aucune classe cliente dans le code commun : `GuiCompanionOrders` et `CompanionKeyHandler` ne sont référencés que par `ClientProxy`. Un serveur dédié ne les charge pas.
- **[FAIT]** Aucun chunk n'est chargé : la GUI et `nearestOwned` parcourent `loadedEntityList` ; la commande réutilise les contrôles existants (`chunkLoaded` seulement pour un ordre avec position).
- **[FAIT]** La commande reste de niveau OP 2 : c'est un outil de test, pas le chemin joueur. Le chemin joueur est la GUI, dont l'ordre est validé côté serveur.
- **[FAIT]** Portée de la liste : le suivi d'entité est de 80 blocs, la commande de 48 ; tout compagnon commandable est donc affichable s'il est chargé.

## E. Tests et vérifications

| Commande | Résultat | Ce que cela prouve | Ce que cela ne prouve pas |
|---|---|---|---|
| `./gradlew spotlessApply --offline` | exit 0 | formatage conforme | rien sur le comportement |
| `./gradlew build --offline` | `BUILD SUCCESSFUL`, 25 s | compilation, checkstyle, tests, assemblage | rendu, touche, commande, réseau |
| `:test` | **266 tests, 30 suites, 0 échec** | non-régression du domaine et du réseau | aucune classe cliente testée |
| lecture du jar | `miyabicompanions-71091aa-master+71091aa409-dirty.jar`, 187373 octets, major 52 | artefact reconstruit, Java 8 | chargement en jeu |

- **[FAIT]** Le build couvre `compileJava` (client compris), `spotlessCheck`, `checkstyleMain/Test`, `:test` et `:assemble`.
- **[INCONNU]** Aucune GUI affichée, aucune touche pressée, aucun ordre envoyé depuis l'interface, aucune commande exécutée en jeu. Les textes ne sont pas rendus.
- **[INCONNU]** Aucun test à deux joueurs, aucun test de permission non-OP, aucun test de conflit de touche.

## F. Problèmes et limites

- **[FAIT]** La GUI n'affiche que les compagnons chargés et connus du client ; un compagnon non suivi n'apparaît pas, même s'il existe côté serveur.
- **[FAIT]** `/miyabi order` reste réservé aux OP (niveau 2) ; un joueur non-OP doit passer par la GUI.
- **[FAIT]** Le cooldown de 20 ticks par compagnon s'applique aussi à la commande : six ordres sur le même compagnon en moins d'une seconde donnent `COOLDOWN`. Espacer les essais.
- **[FAIT]** Les messages de chat existants de `/miyabi` restent en français codé en dur ; seuls la GUI, la touche et les acquittements sont localisés. Dette documentée, non corrigée ici.
- **[HYPOTHÈSE]** La touche `M` peut entrer en conflit avec un autre mod ; elle est modifiable dans Options → Commandes.
- **[PROPOSITION]** Ajouter en P4a-05 un test de la sélection (plus proche compagnon possédé) sous forme de fonction pure, et une session solo de bout en bout.

## G. Git

- **[FAIT]** Branche `master`, HEAD `71091aa` avant l'intervention ; arbre non propre.
- **[FAIT]** Fichiers modifiés : `ClientProxy`, `CommandMiyabi`, `MessageCompanionCommand`, `en_US.lang`, `fr_FR.lang`. Nouveaux : `client/gui/`, `client/input/`, `CompanionOrderService`.
- **[FAIT]** Aucun commit, push, fetch, merge, rebase ou staging. État distant **[INCONNU]** sans `fetch`.

## H. Revue externe ou décision de l'utilisateur

- **[DÉCISION]** L'utilisateur autorise P4a-04 sans Prism ni serveur de test.
- **[INCONNU]** Aucune revue externe ni auto-revue demandée pour cette entrée.
- **[PROPOSITION]** Commit de P4a-04 après validation ; aucune opération Git n'est faite sans ordre explicite.

## Addendum A1 — 2026-12-03 — Pied de page sur l'acquittement réel et défilement de la liste

- **[DÉCISION]** Demande utilisateur : « Corrige le pied de page de la GUI pour afficher la vraie réponse du serveur et ajoute un défilement au-delà de six compagnons, puis relance le build et commite P4a-04 avec son entrée RAPPORT. »
- **[FAIT] Défaut corrigé** : après un clic, le pied de page affichait indéfiniment `miyabi.gui.sent` (« Ordre envoyé : %s ») — un texte composé par le client, qui présentait l'ordre comme parti et masquait l'acquittement. Le serveur répondait bien, mais sa réponse n'était jamais affichée.
- **[FAIT]** `GuiCompanionOrders` mémorise désormais `sentType` et `sentAtMillis` à l'envoi. Tant qu'aucun acquittement postérieur à cet envoi n'est arrivé, la ligne affiche `miyabi.gui.pending` (« Ordre envoyé : X (en attente du serveur) ») ; dès qu'il arrive, elle affiche `miyabi.gui.ack` avec le type d'ordre lu dans `MessageAck.getCommandId()` et le code `AckCode` reçu, soit « Réponse du serveur : Suivre — trop loin ». Aucun texte d'acceptation n'est produit par le client.
- **[FAIT]** Le type acquitté vient du paquet (`CompanionCommandType.fromId(byte)`), jamais de la sélection courante : changer de compagnon entre l'envoi et la réponse ne peut pas attribuer la réponse au mauvais ordre. Identifiant inconnu → `miyabi.gui.ack_code` (code seul).
- **[FAIT] Défilement** : `visibleRows = (listBottom - listTop) / 22` est calculé à l'ouverture (`listBottom = height - 58`, au-dessus du pied de page et du bouton Fermer) ; `scrollIndex` décale l'affichage et `handleMouseInput` fait défiler d'une ligne par cran de molette (`Mouse.getDWheel()`), sans dépasser la dernière ligne. Une barre fine n'apparaît que si la liste déborde. La sélection au clic passe par le rang affiché (`scrollIndex + row`).
- **[FAIT] Textes** : `miyabi.gui.sent` et `miyabi.gui.ack` (un argument) remplacés dans `en_US.lang` et `fr_FR.lang` par `miyabi.gui.pending`, `miyabi.gui.ack` (deux arguments) et `miyabi.gui.ack_code`.
- **[FAIT]** `./gradlew spotlessApply --offline` → exit 0 ; `./gradlew build --offline` → `BUILD SUCCESSFUL` (11 s), **266 tests, 30 suites, 0 échec** (inchangé : aucune classe cliente n'est testable sans Minecraft). Jar `miyabicompanions-71091aa-master+71091aa409-dirty.jar`, **188408 octets**, SHA-256 `299640b62fff4b4d321e06eb5cd155a18f000b49050f60a48dd513445e8acc4b`, bytecode 52.
- **[FAIT] Commit** : P4a-04 commité avec cette entrée.
- **[INCONNU]** Toujours aucun test en jeu : le pied de page, l'attente, l'affichage d'un refus et le défilement n'ont pas été vus à l'écran.
- **[HYPOTHÈSE]** À six compagnons chargés la liste tient sans barre ; au septième, elle défile. Non observé.


## Addendum A2 — 2026-12-03 — Relecture à froid de P4a-04 : corrélation envoi/acquittement, clic hors liste

- **[DÉCISION]** Demande utilisateur : « Relis P4a-04 avec un œil neuf : le pied de page de GuiCompanionOrders, la corrélation envoi/acquittement et le défilement de la liste. Simplifie et corrige ce qui mérite de l'être, puis relance le build. » Aucun commit demandé ; l'arbre reste modifié.
- **[FAIT] Défaut 1 — la réponse d'un autre ordre clôt l'attente.** A1 comparait seulement `ClientCommandFeedback.getLastUpdateMillis()` à `sentAtMillis`. Un acquittement venu d'un autre compagnon, ou d'un ordre envoyé par `/miyabi order`, satisfaisait ce test : l'attente s'arrêtait et le pied de page affichait une réponse qui ne correspondait pas à la demande en cours.
- **[FAIT] Correction 1** : `syncAck()` ne clôt l'attente que si la réponse désigne **le même profil** (`getLastProfileUuid()`), **le même type** (`CompanionCommandType.fromId(getLastCommandId())`) et qu'elle est postérieure à l'envoi. Sinon elle est seulement conservée pour l'affichage. La réponse est désormais mémorisée dans la GUI (`replyType`, `replyCode`) au lieu d'être relue du singleton à chaque image.
- **[FAIT] Défaut 2 — acquittements perdus à l'écran.** L'état exposé est un singleton écrasé à chaque réception : une lecture par image pouvait manquer une réponse suivie d'une autre. La GUI lit maintenant chaque acquittement une seule fois, repérée par le couple (horodatage, compteur), ce qui couvre aussi la remise à zéro du compteur à la déconnexion.
- **[FAIT] Défaut 3 — attente sans fin.** Un acquittement perdu (déconnexion entre l'envoi et la réponse) laissait « en attente » indéfiniment. Après `ACK_TIMEOUT_MILLIS` (5 000 ms), la ligne affiche la nouvelle clé `miyabi.gui.timeout` (« Pas de réponse pour l'ordre : X ») au lieu de prétendre attendre encore.
- **[FAIT] Défaut 4 — clic sous la dernière ligne.** `selectAt` acceptait toute la marge sous la dernière ligne visible ; quand la liste déborde, `scrollIndex + row` désignait alors une ligne **non affichée** et la sélectionnait. La ligne calculée est maintenant bornée à `visibleRows` et à la taille de la liste.
- **[FAIT] Simplifications** : `maxScroll()` extrait et réutilisé par `clampScroll` et `drawScrollBar` ; `find(UUID)` et `firstProfile()` remplacent la double boucle de `refreshCompanions` ; `drawCompanions()` sorti de `drawScreen` ; `handleMouseInput` réduit à un `if` ; champs `sentType`/`sentAtMillis` remplacés par la demande explicite (`pendingType`, `pendingProfileUuid`, `pendingSinceMillis`).
- **[FAIT] Inchangé volontairement** : envoi par paquet, `doesGuiPauseGame() == false`, rafraîchissement 20 ticks, molette d'une ligne par cran, barre dessinée seulement si la liste déborde, pas de Page↑/↓ ni de glisser de barre, type acquitté lu dans le paquet.
- **[FAIT] Fichiers** : `client/gui/GuiCompanionOrders.java` (réécrit, +132/−74 au diff), `en_US.lang` et `fr_FR.lang` (`miyabi.gui.timeout`).
- **[FAIT] Vérifications** : `./gradlew spotlessApply --offline` → exit 0 ; `./gradlew build --offline` → `BUILD SUCCESSFUL` (14 s) ; **266 tests, 30 suites, 0 échec, 0 erreur, 0 ignoré** ; `git diff --check` → exit 0. Jar `miyabicompanions-bdb33ba-master+bdb33ba53f-dirty.jar`, **188868 octets**, SHA-256 `964e1dc64c98d982c6b537b15025e4f24c2352bf7e5fb79cc2780c8289f07959`, `GuiCompanionOrders.class` en `major version: 52`.
- **[INCONNU]** Toujours aucun test en jeu : l'attente, la réponse corrélée, l'expiration et le défilement n'ont pas été observés à l'écran. Aucune classe cliente n'est couverte par les tests unitaires ; les 266 tests ne prouvent que l'absence de régression du domaine et du réseau.
- **[INCONNU]** Le texte du pied de page peut dépasser la largeur du panneau avec un libellé de refus long en français ; non mesuré, non corrigé.
- **[HYPOTHÈSE]** Le cooldown de 20 ticks par profil rend improbable la présence simultanée de deux demandes ; deux ordres sur deux compagnons différents restent corrélés séparément par (profil, type).
- **[FAIT] Git** : branche `master`, HEAD `bdb33ba`, arbre modifié (3 fichiers), aucun staging ni commit. État distant **[INCONNU]** sans `fetch`.

### Périmètre de revue (A2)

- Corrélation : la réponse affichée correspond-elle toujours à la demande retenue ? Un acquittement d'un autre ordre peut-il clore l'attente ?
- Affichage : les trois cas (`pending`, `timeout`, réponse) sont-ils mutuellement exclusifs et sans texte inventé ?
- Défilement : le clic ne peut-il sélectionner qu'une ligne réellement dessinée ? Les bornes de `scrollIndex` tiennent-elles après un rafraîchissement qui réduit la liste ?
- Architecture : aucune classe cliente référencée depuis `network/` ou le code commun ? Aucun état de jeu modifié côté client ?


## Addendum A3 — 2026-12-03 — Pied de page borné à la largeur du panneau, commit de la relecture

- **[DÉCISION]** Demande utilisateur : « Corrige le débordement possible du pied de page avec un libellé de refus long, puis commit la relecture de P4a-04 avec l'addendum A2 et indique l'état Git. »
- **[FAIT] Défaut** : A2 signalait en limite que la ligne « Réponse du serveur : X — Y » était dessinée à `panelLeft + 6` sans borne de largeur. Un nom d'ordre long plus un motif de refus long (français) pouvaient dépasser le bord droit du panneau, sur un fond qui s'arrête là.
- **[FAIT] Correction en trois niveaux** :
  1. `footerWidth()` = `panelRight - panelLeft - 12` : largeur utile, marges intérieures comprises.
  2. `statusLine()` ne renvoie la ligne complète (`miyabi.gui.ack`) que si `getStringWidth(full) <= footerWidth()` ; sinon elle retombe sur `miyabi.gui.ack_code`, qui donne le motif sans le nom de l'ordre — le motif est l'information utile, le nom vient d'être cliqué, et la clé existait déjà (aucun texte nouveau).
  3. `drawStatusLine()` : dernier filet, si même cette variante dépasse (très petite fenêtre), `trimStringToWidth(text, footerWidth() - 6)` suivi de « … ». Une coupure visible vaut mieux qu'un débordement silencieux.
- **[FAIT] Inchangé** : hauteur et position de la ligne (`height - 52`), `listBottom`, `visibleRows`, aucune clé de langue ajoutée, aucun changement de mise en page.
- **[FAIT] Vérifications** : `./gradlew spotlessApply --offline` → exit 0 ; `./gradlew build --offline` → `BUILD SUCCESSFUL` (11 s) ; **266 tests, 30 suites, 0 échec, 0 erreur, 0 ignoré**. Jar `miyabicompanions-bdb33ba-master+bdb33ba53f-dirty.jar`, **189105 octets**, SHA-256 `8146fd965d92ae2d843d29f67d2a1fc4e7f2dd12d09dc5f077e32b1bb6740293`.
- **[FAIT]** La compilation prouve que `FontRenderer.getStringWidth(String)` et `trimStringToWidth(String, int)` existent dans la distribution 1.7.10 utilisée ; elle ne prouve pas le rendu.
- **[HYPOTHÈSE]** En français, la ligne complète la plus longue (« Réponse du serveur : Se reposer — ce n'est pas votre compagnon ») dépasse la largeur utile du panneau et prend donc le repli sur le motif seul. Non mesuré à l'écran.
- **[INCONNU]** Aucun test en jeu : le repli, la troncature et l'absence de débordement n'ont pas été observés.
- **[FAIT] Git** : branche `master`, HEAD `bdb33ba` avant le commit ; commit de relecture créé avec cette entrée et les fichiers de A2/A3, sans `push` ni `fetch`. État distant **[INCONNU]**.


## Addendum A4 — 2026-12-03 — Retrait de la troncature du pied de page, devenue inatteignable

- **[DÉCISION]** Demande utilisateur du 2026-12-03 : « Relis le repli du pied de page : si la troncature avec « … » ne peut pas se déclencher une fois le motif seul retenu, supprime ce niveau. »
- **[FAIT] Constat** : A3 avait ajouté trois niveaux. Le troisième (`trimStringToWidth` + « … ») ne protégeait plus rien : le repli sur `miyabi.gui.ack_code` s'applique dès que la ligne complète dépasse la largeur, et cette variante est la plus longue possible du pied de page.
- **[FAIT] Bornes** : motif parmi 10, ordre parmi 6, ensembles fermés des fichiers de langue. Plus longues variantes en `fr_FR` : `ack_code` 48 caractères, `pending` 48, `timeout` 41, `no_ack` 28. Largeur utile : `panelWidth - 12`, soit **288 px** à la largeur GUI de référence (320 px).
- **[FAIT] Correction** : `drawStatusLine()` supprimée ; `drawScreen` appelle directement `drawString(this.statusLine(), …)`. `footerWidth()` est conservée, elle sert à la mesure du repli. Deux commentaires expliquent l'invariant et renvoient à `statusLine()` si un texte s'allonge.
- **[HYPOTHÈSE]** 48 caractères tiennent dans 288 px ; non mesuré avec `FontRenderer`. La suppression repose sur ce comptage, pas sur une mesure.
- **[INCONNU]** Aucun test en jeu : le pied de page n'a pas été observé après le changement. Aucune classe cliente n'est couverte par les tests.
- **[FAIT]** Vérifications et valeurs de build : voir `INT-20261203-05` §E (même build, 274 tests, jar 189 863 octets, bytecode 52).
- **[FAIT]** Git : aucun commit pour ce retrait ; l'arbre est décrit dans `INT-20261203-05` §G.


# INT-20261203-03 — P4a-03 : exécuteur et quatre tâches

## Périmètre de revue

- **[DÉCISION]** Demande utilisateur : passer à P4a-03 (exécuteur et quatre tâches — suivre, aller à un point, rester, flâner) en consommant les intentions de l'arbitre, sans toucher à Prism ni au serveur de test.
- **[FAIT]** Périmètre livré : `BehaviorAction` (mapping pur), quatre tâches `EntityAIBase`, `BehaviorExecutor`, branchement dans `EntityCompanion.onLivingUpdate`, 7 tests.
- **[FAIT]** Hors périmètre : clips `sit`/`sleep` du placeholder (D-P4-2), `EAT`/`FLEE`, scheduler budgété, GUI, pathfinding dédié, HUD, Prism, serveur, dépendances.
- **[FAIT]** Revue demandée : une seule tâche active, aucun choix de cible dans la tâche, aucune lecture de chunk non chargé, aucune classe cliente, arrêt propre au changement d'intention.

## A. Informations générales

- **[FAIT]** Date : 2026-12-03 ; Windows ; cible Minecraft 1.7.10, Forge 10.13.4.1614, GTNH 2.9.2, Java 8.
- **[FAIT]** Branche `master`, HEAD `b0b96e5`, arbre non propre (P4a-03 non commité).
- **[FAIT]** `./gradlew spotlessApply --offline` → exit 0 ; `./gradlew build --offline` → `BUILD SUCCESSFUL` (41 s), `spotlessCheck`, `checkstyleMain`, `checkstyleTest` verts.
- **[FAIT]** Tests : **253 tests, 29 suites, 0 échec, 0 erreur, 0 ignoré** (+7).
- **[FAIT]** Jar : `miyabicompanions-b0b96e5-master+b0b96e5994-dirty.jar`, **175891 octets**, SHA-256 `fc1c3be3aa2fe83b9caf11e174c2b7447f50a227a078352c5465f7f4b2eb556c`, bytecode `major 52`.
- **[INCONNU]** Aucun client ni serveur lancé : déplacement, arrêt, pathfinding et changement d'intention non observés en jeu.

## B. Résumé des travaux

- **[FAIT]** `BehaviorAction` : mapping pur intention → action (`NONE`, `FOLLOW`, `GO_TO_POINT`, `STAY`, `WANDER`), testé pour les 14 intentions.
- **[FAIT]** `EntityAIFollowGuardian` : suivi avec démarrage à 6 blocs, arrêt à 3, abandon au-delà de 32, recalcul toutes les 20 ticks seulement si l'écart dépasse 4 blocs.
- **[FAIT]** `EntityAIGoToPoint` : cible fournie par l'exécuteur, arrivée à 2 blocs, abandon après 600 ticks, recalcul toutes les 20 ticks.
- **[FAIT]** `EntityAIStay` : aucun déplacement, annule seulement le chemin en cours ; aucune manipulation de `motionX`/`motionZ`.
- **[FAIT]** `EntityAIWanderAroundAnchor` : ancre capturée au démarrage, rayon 16 blocs, destination toutes les 60 à 120 ticks via `world.rand`.
- **[FAIT]** `BehaviorExecutor` : lit `IntentArbiter.INSTANCE.current(...)`, installe au plus une tâche, gère `shouldExecute`/`startExecuting`/`continueExecuting`/`updateTask`/`resetTask` sans passer par `EntityAITasks`.
- **[FAIT]** `EntityCompanion.onLivingUpdate` appelle l'exécuteur après `super`, côté serveur uniquement ; le chemin posé s'applique au tick suivant.
- **[FAIT]** `GO_TO_POINT` : `ORDER_COME` vise la position du gardien ; `ORDER_GO_HOME` lit le foyer du profil dans `CompanionWorldData` (Overworld) et échoue proprement si le foyer est dans une autre dimension.

## C. Modifications du code

- **[FAIT]** Nouveaux : `sim/behavior/BehaviorAction`, `entity/ai/EntityAIFollowGuardian`, `EntityAIGoToPoint`, `EntityAIStay`, `EntityAIWanderAroundAnchor`, `BehaviorExecutor`.
- **[FAIT]** Modifié : `entity/EntityCompanion` (champ `behavior`, accesseur `getBehavior()`, appel dans `onLivingUpdate`).
- **[FAIT]** Test : `sim/behavior/BehaviorActionTest` (7).
- **[FAIT]** Point de mapping : `World.getPlayerEntityByUUID` n'existe pas dans cette distribution ; `func_152378_a(UUID)` a été confirmé par `javap` et utilisé avec un commentaire.

## D. Architecture et sécurité

- **[FAIT]** Aucune classe client ; les tâches vivent dans `entity/ai` et ne touchent qu'au serveur (`tick()` sort si `worldObj.isRemote`).
- **[FAIT]** Une seule tâche active : les mutex sont triviaux, aucun conflit de pathfinding possible entre deux tâches.
- **[FAIT]** Les tâches ne décident pas de la cible : `EntityAIGoToPoint` reçoit des coordonnées, l'exécuteur les résout.
- **[FAIT]** `PathNavigate` vanilla uniquement (D-P4-9) ; aucune file de chemins, aucun calcul hors tick.
- **[FAIT]** Le foyer est lu dans les données du monde, jamais depuis le client.

## E. Tests et vérifications

- **[FAIT]** `./gradlew build --offline` → `BUILD SUCCESSFUL`, **253 tests, 29 suites**, 0 échec.
- **[FAIT]** `everyIntentMapsToAnAction` : les 14 intentions ont une action non nulle.
- **[FAIT]** `noIntentMeansNoAction`, `followFamilySharesOneTask`, `comeAndHomeUseThePointTask`, `stayFamilyIncludesRestForNow`, `wanderFamilySharesOneTask`, `autonomousBehavioursOfPhase4bHaveNoTaskYet`.
- **[FAIT]** Ce que ces tests prouvent : la couverture et les regroupements d'actions. Ce qu'ils ne prouvent pas : le déplacement réel, l'arrêt, le pathfinding, l'absence de saccade, ni le changement d'intention en jeu.

## F. Problèmes et limites

- **[INCONNU]** Aucun test en jeu : les quatre tâches ne sont validées que par compilation et par le mapping testé.
- **[FAIT]** `func_152378_a` est un nom non mappé : une mise à jour des mappings casserait la compilation, pas le comportement. À remplacer si le nom devient disponible.
- **[FAIT]** `REST` et `ORDER_REST` réutilisent `STAY` : aucune animation `sleep`, conforme au report de D-P4-2.
- **[FAIT]** `EAT`, `FLEE`, `IDLE` n'ont aucune tâche en 4a (comportements autonomes en 4b).
- **[FAIT]** `GO_HOME` dépend de `CompanionWorldData` ; si les données ne sont pas chargées, la tâche n'est pas installée et le compagnon reste sur place — échec silencieux, à instrumenter en 4b.
- **[INCONNU]** L'ordre d'appel relatif au scheduler n'existe pas encore : l'exécuteur lit l'arbitre à chaque tick, sans budget ni LOD.
- **[FAIT]** Aucune mesure de coût : pas de `getBlock`, mais `PathNavigate` calcule des chemins et n'est pas instrumenté à ce stade.

## G. Git

- **[FAIT]** Branche `master`, HEAD `b0b96e5`, arbre non propre : 6 fichiers non suivis, `EntityCompanion` et `RAPPORT.md` modifiés.
- **[FAIT]** Aucun staging, commit, push, fetch, pull, merge, rebase, tag ou changement de branche.
- **[INCONNU]** État distant sans `fetch`.

## H. Revue externe ou décision de l'utilisateur

- **[DÉCISION]** L'utilisateur autorise P4a-03 sans Prism ni serveur de test.
- **[INCONNU]** Aucune revue externe ; aucune auto-revue demandée.

---

## Addendum A1 — 2026-12-03 — Cible non recalculée entre deux ordres `GO_TO_POINT`, purge de l'arbitre

- **[FAIT] Défaut corrigé** : l'exécuteur ne comparait que `BehaviorAction`. `ORDER_COME` puis `ORDER_GO_HOME` partagent `GO_TO_POINT` ; la tâche n'était donc pas réinstallée et la cible du premier ordre restait active.
- **[FAIT]** `BehaviorExecutor` mémorise désormais `activeIntent` et décide avec `requiresRestart(action courante, intention courante, action suivante, intention suivante)` : réinstallation si l'une **ou** l'autre change.
- **[FAIT]** `BehaviorExecutorTest` (5 tests) : même intention et même action → pas de redémarrage ; `ORDER_COME` → `ORDER_GO_HOME` → redémarrage ; action différente, perte d'intention et première intention → redémarrage.
- **[FAIT]** `CommandQuotaHandler.onServerStopped` purge aussi `IntentArbiter.INSTANCE` ; la Javadoc de la classe couvre maintenant les états runtime de session.
- **[FAIT]** `./gradlew build --offline` → `BUILD SUCCESSFUL` (41 s), **258 tests, 30 suites, 0 échec** ; jar `miyabicompanions-b0b96e5-master+b0b96e5994-dirty.jar`, **176056 octets**, SHA-256 `1dd32477cff316d87d7c3e82ad3d56d57ad85f033c6323e37e27496070452251`, bytecode 52.
- **[INCONNU]** Toujours aucun test en jeu : le redémarrage de tâche n'est prouvé que par la méthode pure, pas par un déplacement observé.

## Addendum A2 — 2026-12-03 — Installation retentée à chaque tick

- **[FAIT] Défaut corrigé** : l'installation n'était tentée qu'au changement d'intention. Un refus de `shouldExecute()` (gardien à moins de 6 blocs pour « suivre », cible absente pour « venir » ou « rentrer ») restait donc définitif jusqu'au prochain ordre : le compagnon ne suivait jamais le gardien qui s'éloignait ensuite.
- **[FAIT]** `BehaviorExecutor.tick` retente désormais l'installation à chaque tick tant qu'aucune tâche n'est active, via `shouldAttemptStart(action, hasActiveTask)`. L'échec est sans effet de bord : l'action et l'intention mémorisées ne changent pas, seule la tentative est répétée.
- **[FAIT]** Coût : un `shouldExecute()` par tick et par compagnon sans tâche active, soit un test de distance et une recherche de joueur par UUID. Aucun pathfinding n'est calculé tant que la tâche ne démarre pas.
- **[FAIT]** `BehaviorExecutorTest` : 3 tests ajoutés (`aPendingActionIsRetriedWhileNoTaskRuns`, `noRetryWhileATaskIsActive`, `nothingToAttemptWithoutAction`), 8 au total dans la classe.
- **[FAIT]** `./gradlew build --offline` → `BUILD SUCCESSFUL` (43 s), **261 tests, 30 suites, 0 échec** ; jar `miyabicompanions-b0b96e5-master+b0b96e5994-dirty.jar`, **176165 octets**, SHA-256 `dfe8d45878d6f7e4c19c6618d19feb260dbde10f0f6d5874259b03623c26b424`, bytecode 52.
- **[FAIT] Effet de bord assumé** : un ordre reste installé jusqu'à remplacement. Une fois « venir » terminé, si le gardien s'éloigne de nouveau de plus de 2 blocs, la tâche repart. C'est cohérent avec « l'ordre reste actif », mais à confirmer en jeu ; un ordre ponctuel nécessiterait un marqueur d'achèvement (P4a-04/P4b).
- **[INCONNU]** Toujours aucun test en jeu : la reprise est prouvée par la condition testée, pas par un déplacement observé.

## Addendum A3 — 2026-12-03 — Relecture à froid de P4a-03 et foyer via le cycle de vie

- **[FAIT] Relecture** : audit réalisé par un agent distinct (`freebuff-auditor`), en lecture seule sur l'arbre non commité (HEAD `b0b96e5`). Ce n'est **pas** une revue humaine indépendante et il ne vaut ni validation ni autorisation.
- **[FAIT] Constats rendus** : (1) lecture directe du foyer hors du cycle de vie ; (2) « aller à un point » se ré-arme sans fin après arrivée ou abandon ; (3) seuils incohérents 32 blocs (suivi) contre 48 (réseau) ; (4) `PathNavigate` peut charger des chunks faute de `blockExists` ; (5) tests limités à deux prédicats ; (6) qualité mineure (getter mort, `floor` maison, ambiguïté de `getActiveAction`).
- **[DÉCISION]** L'utilisateur demande la correction du seul point (1), la lecture du foyer passant par le cycle de vie. Les autres constats sont consignés sans modification.
- **[FAIT]** `CompanionLifecycle.findHome(UUID, int dimension)` ajouté : gaté par `isActive()` (donc fail-closed sur fichier illisible), vérifie la dimension, renvoie un `HomeLocation` immuable ou `null`. Exposition par `CompanionLifecycleHandler.findHome`.
- **[FAIT]** `BehaviorExecutor.prepareGoToPoint` n'importe plus `MinecraftServer`, `World`, `CompanionProfile` ni `CompanionWorldData` ; il appelle `CompanionLifecycleHandler.INSTANCE.findHome(uuid, dimension)`.
- **[FAIT]** `./gradlew build --offline` → `BUILD SUCCESSFUL` (39 s), **261 tests, 30 suites, 0 échec** ; jar `miyabicompanions-b0b96e5-master+b0b96e5994-dirty.jar`, **176867 octets**, SHA-256 `c664857b79c31be19da15af63558807d14295bccd63e2e4a346ee1d484a28b83`, bytecode 52.
- **[PROPOSITION]** Constat (2) à traiter en priorité : résoudre la cible une seule fois au changement d'intention, conserver un état terminal (arrivé/abandonné) et ne retenter que l'installation ; sinon un `GO_HOME` injoignable recalcule un chemin toutes les 10 s indéfiniment. Aucune correction appliquée sans accord.
- **[PROPOSITION]** Constats (3) et (4) : aligner le seuil de suivi sur la distance réseau (48) ou refuser explicitement au-delà de 32 ; vérifier `world.blockExists` avant `tryMoveToXYZ` et borner `GO_HOME`.
- **[INCONNU]** Aucun test en jeu ; la résolution du foyer n'a pas de test unitaire (elle dépend d'un monde ouvert).

## Addendum A4 — 2026-12-03 — GO_TO_POINT terminal, seuil de suivi 48, garde `blockExists`

- **[FAIT] Ré-armement supprimé** : la cible de « aller à un point » est résolue **une seule fois**, au changement d'intention (`armGoToPoint`). Elle n'est plus recalculée à chaque tentative d'installation. Un ordre est terminal dans trois cas : arrivé, cible absente (gardien introuvable, foyer d'une autre dimension, stockage inactif) ou abandon après 600 ticks.
- **[FAIT]** `BehaviorExecutor.goToPointFinished` : drapeau terminal par intention, remis à faux au changement d'intention ; `shouldAttemptStart(action, hasActiveTask, goToPointFinished)` refuse toute réinstallation tant qu'il est vrai. Le retry par tick ne concerne plus que les tâches installables plus tard (« suivre », gardien trop proche).
- **[FAIT]** `EntityAIGoToPoint` : `hasTarget()` est désormais utilisé par l'exécuteur ; la tâche n'est installée que si la cible armée existe encore.
- **[FAIT] Seuils alignés** : `EntityAIFollowGuardian.MAX_DISTANCE_BLOCKS` passe de 32 à **48**, égal à `MessageCompanionCommand.MAX_COMMAND_DISTANCE` (commentaire croisé dans les deux fichiers). Un ordre « suivre » accepté entre 32 et 48 blocs produit maintenant un déplacement.
- **[FAIT] Chunks** : garde `worldObj.blockExists` avant chaque `tryMoveToXYZ` / `tryMoveToEntityLiving` dans `EntityAIGoToPoint`, `EntityAIWanderAroundAnchor` et `EntityAIFollowGuardian`. Chunk non chargé → aucun chemin, donc aucun chargement de terrain ; la flânerie saute le tour et retentera après son cooldown.
- **[FAIT]** `BehaviorExecutorTest` : 3 tests ajoutés (GO_TO_POINT terminal non réarmé, GO_TO_POINT en attente installé, drapeau sans effet sur les autres actions), 11 au total dans la classe.
- **[FAIT]** `./gradlew build --offline` → `BUILD SUCCESSFUL` (32 s), **264 tests, 30 suites, 0 échec** ; jar `miyabicompanions-b0b96e5-master+b0b96e5994-dirty.jar`, **177399 octets**, SHA-256 `427b75fd5d3b4bf9bc29f15ee7fe4d119aaaa4d273acb1bf2ca40e9424abf817`, bytecode 52.
- **[INCONNU]** Aucun test en jeu : ni l'arrêt après arrivée, ni le refus de navigation sur chunk absent ne sont observés ; seul le comportement des prédicats est testé.
- **[PROPOSITION]** Restent ouverts : test d'intégration de l'exécuteur avec un double de tâche ; choix d'un ordre ponctuel vs continu pour « venir » (désormais ponctuel par construction).

## Addendum A5 — 2026-12-03 — Ordre identique réémis : numéro d'ordre

- **[FAIT] Défaut corrigé** : depuis que GO_TO_POINT est terminal, un second ordre identique (« viens » deux fois) ne redémarrait pas : `requiresRestart` ne comparait que l'action et le type d'intention. Le drapeau terminal du premier ordre absorbait le second.
- **[FAIT]** `IntentArbiter.submitOrder` attribue désormais un numéro monotone (`ActiveIntent.orderSequence`) à chaque ordre accepté, même identique au précédent ; les intentions autonomes et les réflexes portent 0.
- **[FAIT]** `BehaviorExecutor` mémorise `activeOrderSequence` et compare action, type **et** numéro : un ordre réémis réinitialise la cible, l'état terminal et l'installation. Le numéro n'est pas remis à zéro par `clear()` : il reste monotone sur la vie du processus.
- **[FAIT]** `BehaviorExecutorTest` : `aReissuedIdenticalOrderRestarts` et `anUnchangedAutonomousIntentKeepsTheTask` ajoutés ; les cinq tests existants passent à la signature à six paramètres. 13 tests dans la classe.
- **[FAIT]** `./gradlew build --offline` → `BUILD SUCCESSFUL` (15 s), **266 tests, 30 suites, 0 échec** ; jar `miyabicompanions-b0b96e5-master+b0b96e5994-dirty.jar`, **177703 octets**, SHA-256 `a64c2bdeb2c05d3b2ae6545b49730dba15677df0cdef080546336393c3aafcc4`, bytecode 52.
- **[FAIT] Commit** : P4a-03 commité avec les addenda A1–A5 ; l'entrée archivée `INT-20261201-03` est incluse dans le même commit, sinon la suppression correspondante dans `RAPPORT.md` perdrait son contenu.
- **[INCONNU]** Aucun test en jeu : la réémission est prouvée par le prédicat, pas par deux ordres observés.

# INT-20261203-02 — P4a-02 : arbitre d'intentions serveur

## Périmètre de revue

- **[DÉCISION]** Demande utilisateur : passer à P4a-02, l'arbitre d'intentions côté serveur, en consommant les ordres validés de P4a-01, sans toucher à Prism ni au serveur de test.
- **[FAIT]** Périmètre livré : 8 nouvelles classes dans `sim/intent`, la correspondance ordre → intention dans `CompanionCommandType`, l'installation de l'ordre par le handler réseau, 23 tests.
- **[FAIT]** Hors périmètre : exécuteur et tâches (P4a-03), GUI (P4a-04), scheduler budgété, persistance de l'intention, synchronisation client, `ServerCommandQueue` (non modifiée), Prism, serveur, dépendances.
- **[FAIT]** Revue demandée : vérifier que l'arbitre ne dépend ni du réseau concret ni du monde, que les priorités réflexe > ordre > autonomie sont respectées, que l'hystérésis empêche l'oscillation, et que la trace de décision est exploitable.

## A. Informations générales

- **[FAIT]** Date : 2026-12-03 ; Windows ; cible Minecraft 1.7.10, Forge 10.13.4.1614, GTNH 2.9.2, Java 8.
- **[FAIT]** Branche `master`, HEAD `9bf1138`, arbre non propre : 2 fichiers suivis modifiés et 3 ensembles non suivis (P4a-02), `RAPPORT.md` mis à jour par la présente entrée.
- **[FAIT]** `./gradlew spotlessApply --offline` → exit 0 ; `./gradlew build --offline` → `BUILD SUCCESSFUL` (40 s), `spotlessCheck`, `checkstyleMain`, `checkstyleTest` verts.
- **[FAIT]** Tests : **246 tests, 28 suites, 0 échec, 0 erreur, 0 ignoré** (XML `build/test-results/test`), soit +23.
- **[FAIT]** Jar : `build/libs/miyabicompanions-9bf1138-master+9bf11387de-dirty.jar`, **167 675 octets**, SHA-256 `d0e1a2895989fbde71f1d2438dd10fcce45280ace4d67e44319f22e0dfcb351e`, bytecode `major 52`.
- **[INCONNU]** Aucun client ni serveur lancé : un ordre réel, sa trace `[INTENT]` et le `Ack` ne sont pas observés en jeu.

## B. Résumé des travaux

- **[FAIT]** `IntentKind` : six intentions autonomes (`IDLE`, `FOLLOW`, `STAY`, `GO_HOME`, `REST`, `EAT`, `WANDER`), un réflexe (`FLEE`) et six intentions d'ordre (`ORDER_*`), chacune portant sa `IntentPriority`.
- **[FAIT]** `IntentDirector` : scores d'utilité en 0–1 à partir des besoins normalisés, de la personnalité et du contexte ; danger → `FLEE` immédiat ; hystérésis de 0,10 pour conserver une intention proche du meilleur score.
- **[FAIT]** `DecisionInput` : entrées bornées (satiété, énergie, attention, sécurité, personnalité, distance au gardien, danger, nuit), aucune référence au monde.
- **[FAIT]** `IntentDecision` : intention retenue, score, second, raison (`danger`, `hysteresis`, `meilleur score`), plus `describe()` pour la trace.
- **[FAIT]** `IntentArbiter` : un ordre remplace toute intention non réflexe (y compris un ordre précédent) ; un réflexe bloque l'ordre (`REFUSED_BUSY`) et interrompt un ordre ; une intention autonome ne remplace qu'une autonome de priorité strictement inférieure.
- **[FAIT]** `CompanionCommandType.toIntent()` : table de correspondance des six ordres vers `ORDER_*`, placée dans le paquet réseau pour que `sim.intent` ne dépende pas du protocole.
- **[FAIT]** Handler `MessageCompanionCommand` : après validation, soumission à l'arbitre ; `BUSY` si un réflexe est en cours, sinon `OK` et ligne `[INTENT]` de trace ; le cooldown n'est marqué que sur `OK`.

## C. Modifications du code

- **[FAIT]** Nouveaux : `sim/intent/IntentPriority`, `IntentKind`, `DecisionInput`, `IntentDecision`, `IntentDirector`, `ActiveIntent`, `ArbitrationResult`, `IntentArbiter`.
- **[FAIT]** Modifiés : `network/CompanionCommandType` (méthode `toIntent`), `network/MessageCompanionCommand` (soumission à l'arbitre, `BUSY`, trace).
- **[FAIT]** Tests : `sim/intent/IntentDirectorTest` (10), `sim/intent/IntentArbiterTest` (11), `network/CompanionCommandTypeIntentTest` (2).

## D. Architecture et sécurité

- **[FAIT]** `sim.intent` n'importe ni le paquet réseau, ni le client, ni Minecraft : l'arbitre reçoit une `IntentKind` déjà traduite, le directeur ne lit que des nombres et une `Personality`.
- **[FAIT]** Aucune référence à une entité ou à un monde dans l'arbitre : la map est indexée par UUID de profil et ne retient que type, tick, score.
- **[FAIT]** Une intention d'ordre est non interruptible par l'autonomie ; seul un réflexe la remplace. Un nouvel ordre du gardien remplace l'ancien : l'autorité reste au propriétaire.
- **[FAIT]** Aucun effet de gameplay : l'intention est mémorisée, aucune tâche n'est installée avant P4a-03.
- **[FAIT]** Aucune dépendance nouvelle, aucun changement de version, aucun état persistant.

## E. Tests et vérifications

- **[FAIT]** `./gradlew build --offline` → `BUILD SUCCESSFUL`, **246 tests, 28 suites**, 0 échec.
- **[FAIT]** Directeur : faim → `EAT` ; nuit + fatigue → `REST` ; danger → `FLEE` sans score ; curiosité haute → `WANDER` ; curiosité basse → `FOLLOW` ; deux personnalités → deux choix ; hystérésis conserve `FOLLOW` ; un écart net remplace `STAY` ; déterminisme sur deux appels identiques ; 0 oscillation sur 1 000 ticks.
- **[FAIT]** Arbitre : ordre accepté, ordre sur autonomie, ordre le plus récent gagne, `BUSY` pendant un réflexe, réflexe sur ordre, autonomie refusée pendant un ordre, même priorité refusée, ordre nul refusé, `offerReflex` refuse un non-réflexe, `forget`, durée en ticks.
- **[FAIT]** Correspondance : les six ordres donnent une intention `ORDER_*`.
- **[FAIT]** Ce que ces tests prouvent : les règles de priorité, d'hystérésis et de déterminisme. Ce qu'ils ne prouvent pas : l'effet en jeu (aucune tâche), la valeur de calibration du barème, ni l'intégration avec un scheduler.

## F. Problèmes et limites

- **[FAIT] Contradiction signalée, non tranchée.** `NETWORK_DESIGN.md` §5 affirme : « Fait vérifié dans le code 1.7.10 (pas dans la documentation 1.8+) : un handler `SimpleImpl` s'exécute sur le thread de jeu » et « Conséquence : aucune file de hand-off n'est nécessaire, et aucune n'est prévue ». L'entrée `INT-20261203-01` §D et le code de P4a-01 (`ServerCommandQueue`) retiennent l'inverse (thread réseau). Conformément à `AGENTS.md` §3, la contradiction est signalée avec ses passages exacts et laissée à l'arbitrage de l'utilisateur : `ServerCommandQueue` n'a pas été modifiée.
- **[FAIT]** Le barème du directeur est une calibration 4a lisible, non mesurée ; les poids seront révisés en 4b.
- **[FAIT]** L'arbitre n'est encore alimenté que par les ordres ; `IntentDirector` n'est appelé par aucun code de production avant P4a-03. Ses tests sont donc sa seule preuve.
- **[INCONNU]** Aucun test en solo ni en serveur dédié ; la ligne `[INTENT]` et le code `BUSY` ne sont pas observés en jeu.
- **[FAIT]** Une intention active survit à un changement de dimension ou à un rechargement de chunk ; elle ne porte aucune référence de monde, donc rien ne fuit, mais sa validité spatiale n'est pas revérifiée avant P4a-03.

## G. Git

- **[FAIT]** Branche `master`, HEAD `9bf1138`, arbre non propre : `CompanionCommandType` et `MessageCompanionCommand` modifiés, `sim/intent/` et deux tests non suivis, `RAPPORT.md` modifié.
- **[FAIT]** Aucun staging, commit, push, fetch, pull, merge, rebase, tag ou changement de branche : la demande ne l'autorisait pas.
- **[INCONNU]** État distant sans `fetch`.

## H. Revue externe ou décision de l'utilisateur

- **[DÉCISION]** L'utilisateur autorise P4a-02 sans Prism ni serveur de test.
- **[INCONNU]** Aucune revue externe ; aucune auto-revue demandée. L'arbitrage sur la contradiction de thread est en attente.

## Addendum A1 — 2026-12-03 — Vérification du thread du handler `SimpleImpl`

- **[FAIT]** Vérification statique sur le bytecode réellement compilé, sans lancer de serveur : `javap -p -c` sur `build/rfg/recompiled_minecraft-1.7.10.jar` et sur `p3-dec-01-spike/server/forge-1.7.10-10.13.4.1614-1.7.10-universal.jar`.
- **[FAIT]** Chaîne constatée : `MinecraftServer.updateTimeLightAndEntities()` → `NetworkSystem.networkTick()` → `NetworkManager.processReceivedPackets()` → `receivedPacketsQueue.poll()` → `Packet.processPacket(...)` → `FMLProxyPacket.processPacket` → `EmbeddedChannel.writeInbound(...)` → `SimpleChannelHandlerWrapper.channelRead0` → `IMessageHandler.onMessage(...)`.
- **[FAIT]** `NetworkManager.channelRead0` n'appelle `Packet.processPacket` en ligne que si `Packet.hasPriority()` est vrai ; sinon il exécute `receivedPacketsQueue.add`. `Packet.hasPriority()` compile en `iconst_0; ireturn`, et `FMLProxyPacket` ne déclare aucune méthode `hasPriority`.
- **[FAIT]** Conclusion : côté serveur, `onMessage` s'exécute sur le thread qui exécute `updateTimeLightAndEntities`, c'est-à-dire le thread serveur. `NETWORK_DESIGN.md` §5 est exact ; l'hypothèse « thread réseau » retenue dans `INT-20261203-01` §D est **infirmée**.
- **[PROPOSITION]** Correction, **non appliquée** : supprimer `ServerCommandQueue` (fichier, enregistrement dans `CommonProxy`, appel dans le handler) et appeler `handle(...)` directement ; conserver le log `[NET-THREAD]` jusqu'à observation en jeu ; consigner l'infirmation dans `INT-20261203-01`. Gain : un tick de latence en moins, environ 136 lignes supprimées. En attente de l'accord de l'utilisateur.
- **[FAIT]** La file reste en place dans le commit P4a-02, conformément à la consigne de ne pas appliquer la correction avant accord.
