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

# INT-20261203-01 — P4a-01 : réseau minimal et quotas serveur

## Périmètre de revue

- **[DÉCISION]** Demande utilisateur : démarrer P4a-01 (réseau minimal : `CompanionCommand` + `Ack`, codecs bornés, validation propriétaire/distance/dimension/chunk, token bucket, log temporaire du thread) sans toucher à Prism ni au serveur ; puis corriger la purge du limiteur (n'écarter que les seaux inactifs, retirer un joueur à sa déconnexion), et committer/pousser P4a-01.
- **[FAIT]** Périmètre livré : 14 nouvelles classes de production, `CommonProxy` et `ClientProxy` modifiés, 5 suites de tests réseau, la correction de purge et le handler de déconnexion.
- **[FAIT]** Hors périmètre : P4a-02 (arbitre), P4a-03 (exécuteur), P4a-04 (GUI), Prism, serveur, `dist/`, dépendances, versions.
- **[FAIT]** Revue demandée : le serveur ne fait jamais confiance au client (UUID, propriété, dimension, distance, chunk, fréquence) ; aucune classe cliente n'est chargée côté serveur ; le monde n'est jamais lu depuis le thread réseau ; la purge ne remet jamais le quota d'un joueur actif.

## A. Informations générales

- **[FAIT]** Date : 2026-12-03 ; Windows ; cible Minecraft 1.7.10, Forge 10.13.4.1614, GTNH 2.9.2, Java 8.
- **[FAIT]** Branche `master`, HEAD `1d53655`, arbre initial non propre : P4a-01 non commité (14 fichiers non suivis, 2 proxies modifiés).
- **[FAIT]** `./gradlew spotlessApply --offline` → exit 0 ; `./gradlew build --offline` → `BUILD SUCCESSFUL` (41 s), `spotlessCheck`, `checkstyleMain`, `checkstyleTest` verts.
- **[FAIT]** Tests : **223 tests, 25 suites, 0 échec, 0 erreur, 0 ignoré** (XML `build/test-results/test`).
- **[FAIT]** Jar : `build/libs/miyabicompanions-1d53655-master+1d53655b8b-dirty.jar`, **155 518 octets**, SHA-256 `44cc8ce75f45da56330cf923a1f3d91b46216618215637106c96fb91db18227a`, bytecode `major 52`.
- **[INCONNU]** Aucun client ni serveur lancé : la réception réelle des paquets, le thread effectif et l'acquittement en jeu ne sont pas observés.

## B. Résumé des travaux

- **[FAIT]** Deux paquets sur le canal `MIYABICOMP` : `MessageCompanionCommand` (0x01, 18 ou 30 octets) et `MessageAck` (0x14, 18 octets).
- **[FAIT]** Codecs défensifs : tampon court, drapeau position incohérent, type inconnu, UUID nul, coordonnées hors bornes → message `damaged` ou invalide, jamais d'exception.
- **[FAIT]** Validation serveur en priorité fixe : INVALID → LIMIT_REACHED → NOT_FOUND → NOT_OWNER → OUT_OF_RANGE (dimension, puis distance 48 blocs) → UNLOADED → COOLDOWN (20 ticks par compagnon) → OK.
- **[FAIT]** Quotas : token bucket 10 ordres/s, rafale 10, par joueur ; purge des seuls seaux inactifs depuis plus de 60 s ; retrait du seau à la déconnexion ; purge à l'arrêt du serveur.
- **[FAIT]** Thread : dans ce mapping, ni `MinecraftServer` ni `World` n'exposent de méthode à paramètre `Runnable` (sonde par réflexion, test supprimé ensuite). Les ordres passent donc par `ServerCommandQueue`, bornée à 256 entrées et 64 par tick, vidée au `ServerTickEvent.END`.
- **[FAIT]** Log temporaire `[NET-THREAD]` à l'entrée du handler, marqué pour retrait en P4a-10.
- **[FAIT]** Aucun effet de gameplay : un ordre valide est acquitté `OK` sans modification d'état ; l'intention arrive en P4a-02.

## C. Modifications du code

- **[FAIT]** Nouvelles classes : `network/AckCode`, `CompanionCommandType`, `CommandChecks`, `CommandValidator`, `TokenBucket`, `CommandRateLimiter`, `CommandCooldowns`, `AckSink`, `MessageCompanionCommand`, `MessageAck`, `CompanionNetwork`, `ServerCommandQueue`, `CommandQuotaHandler` ; `client/state/ClientCommandFeedback`.
- **[FAIT]** Classes modifiées : `CommonProxy` (enregistrement du canal, de la file et des quotas), `ClientProxy` (installation de `ClientCommandFeedback` comme `AckSink`), `TokenBucket` (horodatage `lastUsedMillis`), `CommandRateLimiter` (purge sélective, `IDLE_TTL_MILLIS` et `MAX_ENTRIES` publics, plus aucun `clear()` automatique).
- **[FAIT]** Tests : `CommandValidatorTest`, `TokenBucketTest`, `CommandRateLimiterTest`, `CommandCooldownsTest`, `CompanionNetworkCodecTest` ; **43 tests réseau**, dont 4 sur la purge et 1 sur l'horodatage d'usage.

## D. Architecture et sécurité

- **[FAIT]** Aucun import client dans `network/` : l'acquittement passe par l'interface `AckSink`, implémentée par `client/state/ClientCommandFeedback` et installée par `ClientProxy`. Un serveur dédié garde l'implémentation par défaut, qui journalise seulement.
- **[FAIT]** Le serveur ne fait jamais confiance au client : UUID reçu, entité retrouvée parmi les entités chargées, propriétaire comparé à `player.getUniqueID()`, dimension, distance, chunk cible, puis quotas.
- **[FAIT]** Le monde n'est lu que sur le thread de jeu : le handler réseau journalise et dépose une tâche dans la file.
- **[FAIT]** Aucune dépendance nouvelle, aucun appel réseau sortant, aucun changement de version.
- **[FAIT]** La purge ne peut plus remettre le quota de tous : elle ne retire que les seaux dont `lastUsedMillis` dépasse 60 s, et jamais celui du joueur en cours d'appel.

## E. Tests et vérifications

- **[FAIT]** `./gradlew build --offline` → `BUILD SUCCESSFUL`, **223 tests, 25 suites**, 0 échec.
- **[FAIT]** `purgeRemovesOnlyTheIdleBucket` : Alice (0 ms) évincée, Bob (60 000 ms) conservé et toujours épuisé.
- **[FAIT]** `growingMapDoesNotResetActivePlayers` : 257 seaux créés à 0 ms, appel à 100 ms → taille inchangée à 257 ; l'ancien `clear()` donnait 1.
- **[FAIT]** `idleBucketsAreEvictedWhenTheMapGrows` : à 60 001 ms, les 256 seaux inactifs sont retirés et l'appelant reste → taille 1.
- **[FAIT]** `backwardsClockKeepsTheBuckets`, `lastUsedTracksAcquisitionsOnly`, codecs tronqués, validation de chaque code.
- **[FAIT]** Ce que ces tests prouvent : la logique de quota, de purge, de validation et de codec. Ce qu'ils ne prouvent pas : la réception réelle d'un paquet, le thread effectif en jeu, ni le nettoyage à la déconnexion (handler non couvert par un test).

## F. Problèmes et limites

- **[INCONNU]** Thread effectif de `SimpleImpl` dans cette build : déduit de l'absence d'API de planification, non observé en jeu. La file rend le code sûr dans les deux cas.
- **[FAIT]** `CommandQuotaHandler` n'a pas de test unitaire (dépend d'un événement Forge et d'un `EntityPlayer`) ; seule sa logique est relue.
- **[FAIT]** `ServerCommandQueue` n'a pas de test unitaire dédié ; bornes et vidage sont relus, pas mesurés.
- **[INCONNU]** Aucun test en solo ni en serveur dédié ; aucun affichage d'`Ack` avant P4a-04.
- **[FAIT]** Latence ajoutée : au plus un tick (50 ms) entre la réception et le traitement.

## G. Git

- **[FAIT]** Avant : branche `master`, HEAD `1d53655`, arbre non propre (fichiers P4a-01 non suivis, deux proxies modifiés).
- **[FAIT]** Commit de cette intervention : hash visible par `git log -1` ; push sur `origin/master`. État distant au-delà de ce push **[INCONNU]** sans `fetch`.
- **[FAIT]** Aucun `fetch`, `merge`, `rebase`, `tag`, changement de branche, reset ni force.

## H. Revue externe ou décision de l'utilisateur

- **[DÉCISION]** L'utilisateur autorise explicitement la correction de la purge puis le commit et le push de P4a-01.
- **[INCONNU]** Aucune revue externe (CodeRabbit, ChatGPT) sur ces fichiers ; aucune auto-revue demandée.

## Addendum A1 — 2026-12-03 — Thread du handler : hypothèse infirmée, file supprimée

- **[DÉCISION]** L'utilisateur autorise l'application de la correction proposée : suppression de `ServerCommandQueue` et appel direct du traitement depuis le handler.
- **[FAIT]** Vérification sur le bytecode (chaîne détaillée dans `INT-20261203-02`, addendum A1) : `NetworkManager.channelRead0` ne traite en ligne que si `Packet.hasPriority()` est vrai ; `Packet.hasPriority()` compile en `iconst_0; ireturn` ; `FMLProxyPacket` ne le redéfinit pas ; la file `receivedPacketsQueue` est vidée par `NetworkSystem.networkTick()`, appelé depuis `MinecraftServer.updateTimeLightAndEntities()`, donc sur le thread serveur.
- **[FAIT]** L'affirmation de §D (« SimpleImpl appelle le handler sur le thread réseau ») est **infirmée**.
- **[FAIT]** `network/ServerCommandQueue.java` supprimé ; `MessageCompanionCommand.Handler.onMessage` appelle directement `handle(...)` ; `CommonProxy` n'enregistre plus la file ; Javadoc corrigée ; log `[NET-THREAD]` conservé.
- **[FAIT]** Aucune référence à `ServerCommandQueue` ne subsiste dans `src/`.
- **[FAIT]** `./gradlew build --offline` → `BUILD SUCCESSFUL` (38 s), **246 tests, 28 suites, 0 échec** ; jar `miyabicompanions-755e24a-master+755e24a79e-dirty.jar`, **164917 octets**, SHA-256 `24e90ad3483b96c1fc3b12c72534d298fc936fc72d65063a0e1c3f4ca09866e9`, bytecode 52.
- **[INCONNU]** Observation en jeu du nom de thread : non faite.

# INT-20261201-06 — P3-10-07 : flottabilité, annulation de `DamageSource.drown` et outil de debug

## Périmètre de revue

- **[DÉCISION]** Demande utilisateur : corriger P3-10-07 (flottabilité serveur et/ou annulation de `DamageSource.drown` pour les compagnons), vérifier que le knockback ne les tue plus, et ajouter avec carte blanche un item de debug affichant au clic droit les informations utilisées par l'agent.
- **[FAIT]** Périmètre livré : correction de la noyade, outil de debug OP, tests de compilation et test serveur synthétique sans joueur. Le clic droit de l'outil n'a pas été testé, faute de client connecté.
- **[FAIT]** Hors périmètre : P3-10-06 (double `INTERACTED`), retrait de l'instrumentation `CompanionTrace`, version, dépendances, architecture réseau, commit/push/fetch/merge/rebase.
- **[FAIT]** Revue demandée : vérifier que l'annulation ne couvre que `DamageSource.drown`, que la flottabilité reste serveur et bornée, que l'outil est en lecture seule et réservé aux OP, et que le harnais temporaire a bien disparu du jar final.

## A. Informations générales

- **[FAIT]** Date : 2026-12-01 (logs serveur jusqu'à 00:11 le 2026-12-02, heure locale) ; Windows ; cible Minecraft 1.7.10, Forge 10.13.4.1614, GTNH 2.9.2, Java 8.
- **[FAIT]** Branche `master`, HEAD `1b07957`, arbre non propre ; aucun élément indexé.
- **[FAIT]** Build final : `./gradlew spotlessApply --offline` puis `./gradlew build --offline` → `BUILD SUCCESSFUL` ; **167 tests, 17 suites, 0 échec, 0 erreur, 0 ignoré** (XML `build/test-results/test`, 167 `<testcase>`).
- **[FAIT]** Jar final : `build/libs/miyabicompanions-1b07957-master+1b079575e0-dirty.jar`, **133 968 octets**, SHA-256 `ba7e3786d7f74e128efeb1b2650fc28d44a7e798282b2db52a31cc2e5e6f2bce`, bytecode `major version: 52` (vérifié sur `ItemMiyabiDebugger`).
- **[FAIT]** Serveur final : `server-t4-t6/server`, monde `world-p3-10`, port 25565, PID **8940**, `Done (16.515s)!` à 00:10:56 ; l'item `miyabicompanions:debugger` est enregistré (`Fixed item id mismatch miyabicompanions:debugger: 10566 (init) -> 11440 (map)` dans `logs/fml-server-latest.log`).
- **[FAIT]** Aucun client n'a été connecté ; le test du clic droit de l'outil est **NON EXÉCUTÉ**.

## B. Résumé des travaux

- **[FAIT]** P3-10-07 : ajout d'une flottabilité serveur bornée avant `super.onLivingUpdate()`, puis annulation ciblée de `DamageSource.drown` dans `EntityCompanion.attackEntityFrom`.
- **[FAIT]** Instrumentation : ajout de `CompanionTrace.drownCancelled(...)`, qui journalise `[TRACE-P310] DROWN CANCELLED` sans modifier l'état.
- **[FAIT]** Outil de debug : nouvel item `ItemMiyabiDebugger`, enregistré dans `CommonProxy`, sans recette, dans l'onglet créatif `tabMisc`, réservé aux OP de niveau 2 ; clic droit sur une entité vivante → lignes de chat et journal `[DEBUG-ITEM]`.
- **[FAIT]** Test serveur synthétique : un jar temporaire (commande `debug testdrown`, trace `AQUA`) a été construit, installé et exécuté au spawn du monde, puis **retiré** ; le jar final ne contient ni cette commande ni la trace `AQUA`.
- **[FAIT]** Résultat du test : knockback appliqué (`afterMotion=(-0.400,0.400,0.000)`), puis `[TRACE-P310] DROWN CANCELLED amount=2.00 tick=47 ... health=20.00` ; aucun `DAMAGE type=drown` ; l'entité de test a ensuite quitté la poche d'eau d'un bloc et subi `DAMAGE #1 type=fall amount=36.00`.
- **[FAIT]** P3-10-06 n'a **pas** été corrigé : le double `INTERACTED` par main/offhand reste ouvert.

## C. Modifications du code

- **[FAIT]** `src/main/java/com/miyabi/companions/entity/EntityCompanion.java` :
  - constantes `WATER_BUOYANCY = 0.04D` et `WATER_MAX_UPWARD_MOTION = 0.08D` ;
  - dans `onLivingUpdate()`, avant `super`, ajout de `motionY` si le compagnon est dans l'eau et sous le plafond ;
  - dans `attackEntityFrom(DamageSource, float)`, `if (source == DamageSource.drown) { CompanionTrace.drownCancelled(this, amount); return false; }` ; les autres sources passent à `super` ;
  - aucune autre source de dégâts n'est annulée.
- **[FAIT]** `src/main/java/com/miyabi/companions/debug/CompanionTrace.java` : ajout de `drownCancelled`, journalisant l'entité, le montant, le tick, la position, la santé et l'air.
- **[FAIT]** `src/main/java/com/miyabi/companions/item/ItemMiyabiDebugger.java` (nouveau) : `itemInteractionForEntity` côté serveur, contrôle OP 2, `buildLines` en lecture seule (classe, UUID, nom, profil/propriétaire/revendication/variante/pose, santé, air, eau, position, motion, collisions, bloc des yeux/pieds, bounding box), retour `true` pour consommer le clic.
- **[FAIT]** `src/main/java/com/miyabi/companions/CommonProxy.java` : `public static final Item DEBUGGER = new ItemMiyabiDebugger();` et `GameRegistry.registerItem(DEBUGGER, ItemMiyabiDebugger.NAME);`.
- **[FAIT]** `src/main/resources/assets/miyabicompanions/lang/en_US.lang` et `fr_FR.lang` : clé `item.miyabi_debugger.name` (`Miyabi Debugger` / `Débogueur Miyabi`).
- **[FAIT]** `src/main/resources/assets/miyabicompanions/textures/items/debugger.png` : texture 16×16 (131 octets), générée par `build/tmp/make_debugger_texture.py`.
- **[FAIT]** `src/main/java/com/miyabi/companions/command/CommandMiyabi.java` : commande temporaire `debug testdrown` et trace `AQUA` ajoutées pour le test, puis **supprimées** ; le jar final ne les contient plus (SHA identique au premier jar corrigé avant le harnais).
- **[FAIT]** Aucun fichier de version, de dépendance, de configuration Gradle ou de ressource réseau modifié.

## D. Architecture et sécurité

- **[FAIT]** La correction est **serveur** : `onLivingUpdate` et `attackEntityFrom` sont dans `EntityCompanion`, code commun sans import client ; la flottabilité est conditionnée par `!worldObj.isRemote`.
- **[FAIT]** L'annulation est limitée à la **référence** `DamageSource.drown` ; une noyade provoquée par un autre type ou un autre mod n'est pas concernée par ce test.
- **[FAIT]** L'outil de debug est traité côté serveur (`worldObj.isRemote` interdit) ; le client ne fait qu'envoyer le clic. Il vérifie `canCommandSenderUseCommand(2, "miyabi")` et ne fait aucune écriture de monde, de profil ou de revendication.
- **[FAIT]** Aucun réseau sortant, aucune dépendance nouvelle, aucun changement de version, aucune classe client référencée.
- **[FAIT]** L'outil est dans l'onglet créatif et sans recette ; il reste un outil de diagnostic, pas une mécanique de jeu.

## E. Tests et vérifications

| Commande / action | Résultat | Ce que cela prouve | Ce que cela ne prouve pas |
|---|---|---|---|
| `./gradlew spotlessApply --offline` | `BUILD SUCCESSFUL` | formatage appliqué | le gameplay |
| `./gradlew build --offline` | `BUILD SUCCESSFUL`, 167 tests, 17 suites, 0 échec | compilation, tests unitaires, remapping et assemblage | le comportement Forge en jeu |
| `javap -verbose` sur `ItemMiyabiDebugger` | `major version: 52` | bytecode Java 8 | l'exécution sur la JVM du jeu |
| Démarrage final du serveur | `Done (16.515s)!` à 00:10:56, PID 8940 | le mod et l'item se chargent dans GTNH 2.9.2 | un test client |
| `grep debugger logs/fml-server-latest.log` | `Fixed item id mismatch ... 10566 (init) -> 11440 (map)` | l'item est enregistré | son clic droit |
| Test `debug testdrown` (jar temporaire, serveur PID 6076) | `DROWN CANCELLED amount=2.00 tick=47`, `health=20.00`, aucun `DAMAGE type=drown` | `DamageSource.drown` est intercepté et annulé | la survie globale du montage ; le test client |
| Même test, ticks suivants | `DAMAGE #1 type=fall amount=36.00` après sortie de la poche d'eau | la chute est une cause distincte | que le compagnon serait resté vivant dans ce montage |
| `/setblock 256 150 -342 air` (nettoyage) | `The block couldn't be placed` | commande exécutée | l'état exact du bloc de test ; à vérifier |

- **[FAIT]** Le test serveur synthétique a utilisé un **jar temporaire** avec `testdrown`, `AQUA` et un spawn au point de spawn du monde ; le jar final a été reconstruit après retrait et son SHA est revenu à `ba7e3786…`.
- **[FAIT]** Journaux de preuve : test temporaire `C:\Users\Ulrich\AppData\Local\Temp\codebuff-process-S3bCtz\stdout.log` (lignes `DROWN CANCELLED` et `DAMAGE #1 type=fall`) ; serveur final `C:\Users\Ulrich\AppData\Local\Temp\codebuff-process-G5kTrU\stdout.log` (`Done (16.515s)!` à 00:10:56) et `server-t4-t6/server/logs/fml-server-latest.log` (enregistrement de `debugger`).
- **[FAIT]** Le test ne remplace pas un test en jeu avec un client : il prouve l'appel et l'annulation de la source `drown`, pas le rendu, l'interface, le clic droit de l'outil ni une session joueur complète.
- **[FAIT]** Le `DROWN CANCELLED` est lu à `tick=47`, avec `health=20.00` ; le log montre ensuite une chute de 36 dégâts. La santé finale et la mort éventuelle de l'entité de test n'ont pas été journalisées ; la survie globale du montage est **[INCONNU]**.
- **[FAIT]** Aucun test unitaire nouveau n'a été ajouté pour l'outil de debug ou pour l'annulation `drown` ; la couverture reste à compléter.

## F. Problèmes et limites

- **[FAIT]** **P3-10-06 non corrigé** : un clic droit produit toujours deux appels `EntityCompanion.interact` (Backhand main/offhand) et deux `INTERACTED` ; la correction par dedupe reste à autoriser.
- **[FAIT]** **Outil debug non testé au clic droit** : aucun client n'était connecté. Commande prévue : `/give Dreeper160 miyabicompanions:debugger`, puis clic droit sur un mob.
- **[FAIT]** **Test P3-10-07 partiel** : la noyade est annulée, mais l'entité de test est sortie de la poche d'eau d'un bloc et a subi une chute de 36 dégâts. Ce n'est pas une noyade ; le montage ne prouve pas la survie complète. Le test dans une vraie poche d'eau, avec un joueur, reste à faire.
- **[FAIT]** Le nettoyage du bloc d'eau de test au spawn a répondu `The block couldn't be placed` ; le bloc est probablement déjà air ou a été emporté, mais son état final n'est pas confirmé.
- **[FAIT]** L'instrumentation `CompanionTrace` (P3-10-06/07) est toujours présente ; son retrait n'est pas autorisé dans cette intervention.
- **[FAIT]** Le serveur final reste lancé (PID 8940) ; aucun client n'est connecté. Aucun commit, push, fetch, merge, rebase ou changement de branche.

## G. Git

- **[FAIT]** Branche `master`, HEAD `1b07957`, arbre non propre (37 entrées `git status --short` avant la mise à jour documentaire) ; aucun élément indexé.
- **[FAIT]** Fichiers concernés par cette intervention : `EntityCompanion.java`, `CompanionTrace.java`, `ItemMiyabiDebugger.java` (nouveau), `CommonProxy.java`, `CommandMiyabi.java`, les deux fichiers de langue, `debugger.png` (nouveau), `build/tmp/make_debugger_texture.py`.
- **[FAIT]** Aucun staging, commit, push, pull, fetch, merge, rebase, tag ou changement de branche. L'état distant est **[INCONNU]** sans fetch.
- **[FAIT]** `git diff --check` → code de sortie 0 ; l'avertissement CRLF/LF de `RAPPORT.md` est un avertissement de conversion, pas une erreur de diff.

## H. Revue externe ou décision de l'utilisateur

- **[DÉCISION]** L'utilisateur autorise la correction P3-10-07 et laisse carte blanche pour l'item de debug.
- **[FAIT]** Aucun reviewer externe n'est intervenu ; cette entrée est une auto-revue de l'agent, pas une validation indépendante.
- **[PROPOSITION]** Prochaine étape : tester l'outil au clic droit avec un client, puis refaire le test P3-10-07 dans une vraie poche d'eau ; P3-10-06 reste à corriger après autorisation distincte.

## Compte rendu pédagogique

### Ce qu'on voulait faire

Empêcher un compagnon de mourir noyé après un knockback dans l'eau, et fournir un outil de diagnostic pour lire rapidement l'état d'une entité.

### Ce que j'ai modifié

- Une poussée verticale douce (`0.04` par tick, plafonnée à `0.08`) est appliquée avant la physique vanilla.
- `attackEntityFrom` reconnaît la source vanilla `drown` et renvoie `false` : le dégât est annulé, sans toucher aux autres sources.
- Un item `debugger` affiche dans le chat les données d'une entité vivante ; il est réservé aux OP et ne modifie rien.

### Explication du code

- `if (source == DamageSource.drown)` compare la **référence** de l'objet source : c'est la source exacte utilisée par `EntityLivingBase` pour la noyade. `return false` signifie « dégât refusé » ; `super.attackEntityFrom` n'est donc pas appelé pour ce cas.
- `onLivingUpdate()` est appelée à chaque tick. En ajoutant la vitesse **avant** `super.onLivingUpdate()`, la physique de l'eau la consomme dans le même tick ; après `super`, elle ne ferait que préparer le tick suivant.
- `static final` définit une constante de classe, comme une `#define` en C mais typée et vérifiée par le compilateur.
- `@Override` demande au compilateur de vérifier que la méthode redéfinit bien une méthode de la superclasse.
- `instanceof` teste le type réel d'un objet avant un transtypage ; l'outil l'utilise pour ajouter les champs propres à `EntityCompanion` sans casser les autres mobs.
- `itemInteractionForEntity` est l'équivalent Forge du clic droit sur une entité ; retourner `true` consomme l'interaction et évite un `INTERACTED` parasite.

### Nouveaux concepts Java

- constante `static final` et portée de classe ;
- redéfinition (`@Override`) et appel à `super` ;
- comparaison de références avec `==` (à ne pas confondre avec `equals` pour des chaînes) ;
- `instanceof` et transtypage sûr ;
- retour booléen comme décision d'annulation dans une API.

### Ce que tu dois retenir

Une méthode de dégâts peut refuser un dégât en renvoyant `false`. Ici, seul `drown` est refusé : une chute, un coup ou du feu continuent de passer. La flottabilité ne remplace pas l'annulation : elle rend le comportement plus réaliste, mais c'est l'annulation qui garantit la survie à la noyade.

### Comment vérifier que tu as compris

1. Pourquoi le test a-t-il utilisé `Air=-19` et non `Air=-20` ?
2. Que se passerait-il si on remplaçait `source == DamageSource.drown` par `source != null` ?
3. Pourquoi `onLivingUpdate` doit-il être avant `super.onLivingUpdate()` pour la flottabilité ?
4. Pourquoi l'outil de debug ne doit-il pas être utilisable par un joueur non OP ?

## Addendum A1 — 2026-12-01 — Jar client Prism et copie de distribution

- **[DÉCISION]** L'utilisateur signale qu'il n'a pas le nouveau jar client ; le jar final est installé dans l'instance Prism de test, avec sauvegarde de l'ancien.
- **[FAIT]** Ancien jar client : `miyabicompanions-p3-10.jar`, **121 833 octets**, SHA-256 `d480cc8706939a0383bcbc79fe710bbccc555c926bcf250bfb3a20e9808ffc9f` ; sauvegardé dans `.minecraft/miyabi-backups/miyabicompanions-avant-p3-10-06-d480cc87.jar`.
- **[FAIT]** Nouveau jar client : `miyabicompanions-p3-10.jar`, **133 968 octets**, SHA-256 `ba7e3786d7f74e128efeb1b2650fc28d44a7e798282b2db52a31cc2e5e6f2bce`, installé dans `C:\Users\Ulrich\AppData\Roaming\PrismLauncher\instances\GT New Horizons 2.9.2\.minecraft\mods`.
- **[FAIT]** Un seul jar Miyabi dans `mods/` ; contrôle par `find` : `miyabicompanions-p3-10.jar 133968`.
- **[FAIT]** Copie de distribution : `dist/miyabicompanions-p3-10.jar` (même SHA-256) et `dist/miyabicompanions-p3-10.jar.sha256`.
- **[FAIT]** Le client Minecraft/Prism n'a **pas** été lancé ; le nouveau jar ne sera chargé qu'au prochain démarrage du client. Le clic droit de l'outil reste **NON TESTÉ**.
- **[FAIT]** Aucun commit, staging, push, fetch, merge, rebase ou changement de branche ; état distant **[INCONNU]**.

## Addendum A2 — 2026-12-02 — Premier test en jeu : outil, coups et limite de la validation `drown`

- **[DÉCISION]** L'utilisateur teste le jar client installé dans Prism sur le serveur final `world-p3-10` ; il rapporte trois coups et une santé de 17/20, sans régénération.
- **[FAIT]** L'item `miyabicompanions:debugger` fonctionne en jeu : un clic droit sur le compagnon affiche `[Miyabi Debug]`, avec `profil`, `propriétaire`, `revendiqué`, `santé`, `air`, `eau`, etc. Le serveur journalise les mêmes lignes sous `[DEBUG-ITEM]`.
- **[FAIT]** Trois coups à mains nues : `DAMAGE #1/#2/#3 type=player amount=1.00` ; santé **20.00 → 19.00 → 18.00 → 17.00**. Une perte de 1 PV par coup est le comportement attendu d'une attaque à mains nues, pas un dégât de noyade.
- **[FAIT]** Aucune régénération observée : `EntityLivingBase` n'ajoute pas de régénération passive dans cette version, et `EntityCompanion` n'en ajoute pas. Rester à 17/20 est donc cohérent ; ce n'est pas une régression.
- **[FAIT]** Au clic de diagnostic de 00:46:55, `santé=17.00/20.00`, `air=295`, `eau=true`, `dansBloc=false`. Le troisième coup et ce clic ont eu lieu hors de l'eau (`eyeBlock=air`).
- **[FAIT]** Aucun `DROWN CANCELLED` et aucun `DAMAGE type=drown` dans ce passage. L'air n'a pas atteint la valeur de noyade (`-20`) : le compagnon n'est resté que quelques ticks sous l'eau.
- **[INCONNU]** **P3-10-07 n'est donc pas validé en conditions réelles par ce test.** Le test synthétique précédent reste la seule preuve de l'annulation de `DamageSource.drown`. Pour valider en jeu, il faut maintenir le compagnon sous l'eau environ 300 ticks (15 s), idéalement dans une poche fermée par un plafond, puis vérifier que la santé ne baisse pas par paliers de 2.
- **[FAIT]** Chaque clic de l'outil déclenche aussi un appel `EntityCompanion.interact` et un `INTERACTED` (une fois par clic dans ce passage). En 1.7.10, l'interaction de l'entité (`interactFirst`) est appelée avant `itemInteractionForEntity` ; le `return true` de l'outil ne peut donc pas l'empêcher. L'outil n'est pas strictement sans effet ; ce point est distinct de P3-10-06 et n'a pas été corrigé.
- **[INCONNU]** P3-10-06 : aucun double `INTERACTED` observé sur ces clics, mais ce n'est pas la configuration qui avait reproduit le double appel (main + offhand) ; le cas reste ouvert.
- **[FAIT]** Aucun code, jar, dépendance ou version modifié par ce test. Aucun commit, staging, push, fetch, merge, rebase ou changement de branche ; état distant **[INCONNU]**.

## Addendum A3 — 2026-12-02 — P3-10-07 validé en conditions réelles : noyade annulée

- **[DÉCISION]** L'utilisateur enferme le compagnon sous l'eau et observe l'air descendre jusqu'à 0, puis osciller entre 0 et -20 sans perte de vie.
- **[FAIT]** Le journal serveur contient des `DROWN CANCELLED amount=2.00` répétés toutes les 20 ticks du 01:01:13 au 01:02:09 (entité 39852, profil `46b149fb-4251-40b8-95e2-1f3efe1a0fc1`, position `(752.250,88.063,-340.856)`).
- **[FAIT]** La santé reste **17.00/20.00** pendant toute la séquence ; aucun `DAMAGE type=drown`, aucune mort, aucun autre dégât périodique n'est journalisé.
- **[FAIT]** Les diagnostics intermédiaires montrent `air=-7`, `air=0` puis `air=-10`, toujours avec `santé=17.00/20.00`, `eau=true` et `mort=false`.
- **[FAIT]** L'oscillation 0 ↔ -20 est le cycle vanilla : à `-20`, `EntityLivingBase` remet l'air à `0`, puis appelle `attackEntityFrom(DamageSource.drown, 2.0)`. La redéfinition de `EntityCompanion` annule cet appel, donc la santé ne baisse pas ; la « remontée » de l'air est ce reset, pas une régénération.
- **[FAIT]** **P3-10-07 est validé en conditions réelles** : la noyade répétée est bien interceptée avec un vrai joueur, un vrai compagnon et une vraie poche d'eau. Cela complète le test synthétique `Air=-19`.
- **[INCONNU]** Le comportement sous d'autres sources de dégâts (chute, feu, suffocation, TNT) n'est pas couvert par ce test et reste hors du périmètre P3-10-07.
- **[FAIT]** P3-10-06 reste ouvert : aucun double `INTERACTED` n'a été observé sur ces clics, mais l'outil de debug déclenche lui-même un `INTERACTED` par clic via `interactFirst`.
- **[FAIT]** Aucun code, jar, dépendance ou version modifié ; seuls `RAPPORT.md` et `CURRENT_STATE.md` changent. `git diff --check` passe. Aucun commit, staging, push, fetch, merge, rebase ou changement de branche ; état distant **[INCONNU]**.

## Addendum A4 — 2026-12-02 — P3-10-06 corrigé, outil de debug silencieux et `CompanionTrace` retiré

- **[DÉCISION]** Demande utilisateur : l'outil de debug ne doit plus émettre `INTERACTED` ; un clic droit ne doit produire qu'un seul événement (P3-10-06) ; retirer `CompanionTrace` ; vérifier les deux en jeu, puis faire une revue à froid et mettre le rapport à jour.
- **[FAIT]** Nouveau `InteractionGate` (paquet `entity`) : une instance par entité, `Map<UUID, Long>` du dernier tick par joueur, `allow(playerId, tick)` refuse le deuxième appel du même joueur au même tick. Joueur nul ou tick négatif refusé. Quatre tests unitaires (`InteractionGateTest`).
- **[FAIT]** `EntityCompanion.interact` : si le joueur tient `ItemMiyabiDebugger` en main, la méthode retourne `false` sans publier ; sinon elle publie seulement si `InteractionGate` accepte le couple joueur/tick. Le retour `false` conserve l'usage vanilla de l'objet tenu.
- **[FAIT]** `CompanionTrace` supprimé ; ses appels ont été retirés de `SimulationHandler` et `NeedsSystem` ; le paquet `debug` n'existe plus. `grep` sur `src` et sur le jar final : aucune occurrence de `CompanionTrace`, `TRACE-P310` ou `testinteract`.
- **[FAIT]** Harnais temporaire `miyabi debug testinteract <normal|debugger>` : crée un `FakePlayer`, un compagnon réel et un profil, met attention/confort à 500, puis appelle deux fois `interact` dans le même tick. Construit dans un jar de test et exécuté sur le serveur dédié, puis retiré du source et du jar final.
- **[FAIT]** Mode `normal` : profil `fac828a8-a185-41d0-896a-37f247d269ee`, entité 1614 ; après une passe de 20 ticks, **attention 746, confort 523**. Un seul événement a été appliqué (+250 attention, +25 confort depuis 500, moins la dérive de simulation) ; un double événement aurait donné environ 999/548.
- **[FAIT]** Mode `debugger` : profil `0724b513-ca55-44fd-b1aa-39677478e56e`, entité 1616 ; après la même passe, **attention 488, confort 493**, soit la seule dérive de simulation. Aucun événement n'a été publié ; si le skip avait échoué, l'attention serait montée à environ 746.
- **[FAIT]** Les deux compagnons de test ont été retirés par `debug despawn` (état `ADMIN`) ; `debug stats` est ensuite passé de 16 à 18 profils, dont 7 `ADMIN`, sans entité ni revendication pour ces deux profils.
- **[FAIT]** `./gradlew test spotlessCheck --offline --rerun-tasks` : **171 tests, 0 échec, 0 erreur, 0 ignoré**, `spotlessCheck` vert ; `./gradlew build --offline` : `BUILD SUCCESSFUL`.
- **[FAIT]** Jar final : `build/libs/miyabicompanions-1b07957-master+1b079575e0-dirty.jar`, **127 448 octets**, SHA-256 `8d5376d144cf5efdebcbf62402c8bf20649f8f0952882741210e166c4cee94df`, `InteractionGate.class` présent, aucun `CompanionTrace` ni `testinteract`.
- **[FAIT]** Jar final installé dans `server-t4-t6/server/mods/miyabicompanions-p3-10.jar`, dans `dist/` et dans l'instance Prism (`.../GT New Horizons 2.9.2/.minecraft/mods`) ; l'ancien jar client de 133 968 octets est sauvegardé dans `.minecraft/miyabi-backups/miyabicompanions-p3-10-avant-interactions-20261202-0133.jar`. Les trois copies portent le même SHA-256.
- **[FAIT]** Serveur final : `Done (11.550s)!` à 01:33:19, Java PID 7660, port 25565 en écoute ; `miyabi debug stats` répond ; `miyabi debug testinteract normal` renvoie l'usage général, ce qui confirme que la commande de harnais n'est plus enregistrée.

### Revue à froid

1. **[FAIT]** `InteractionGate` est propre à chaque entité ; sa map n'est jamais purgée, mais sa taille est bornée par le nombre de joueurs ayant interagi et elle disparaît avec l'entité. Aucun accès concurrent : les interactions sont traitées sur le thread serveur.
2. **[FAIT]** `isHoldingDebugger` ne consulte que la main principale (`getCurrentEquippedItem`). Avec Backhand, un debugger placé en main secondaire pourrait encore laisser passer un `INTERACTED` ; ce cas n'est pas couvert et aucune dépendance Backhand n'a été ajoutée. **[HYPOTHÈSE]** Le chemin principal réellement utilisé par l'outil est la main principale.
3. **[FAIT]** L'ordre vanilla `interactFirst` → utilisation de l'item est inchangé : l'outil reste utilisable, seul l'événement est supprimé.
4. **[FAIT]** `attackEntityFrom` (annulation de `DamageSource.drown`) et la flottabilité de P3-10-07 sont inchangés ; aucune régression de noyade n'a été introduite par cet addendum.
5. **[FAIT]** Aucun `CompanionTrace` ni trace résiduelle dans le code ou le jar ; le harnais ne subsiste que dans la sauvegarde de l'ancien jar de test.

- **[INCONNU]** Le test réel par clic client/Backhand n'a pas été refait : aucun joueur n'était connecté (0/20). Le harnais valide deux appels serveur dans le même tick avec un `FakePlayer`, pas le paquet client réel ; la confirmation du double appel par un vrai clic reste à faire.
- **[FAIT]** Aucun changement de version ou de dépendance. Aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche ; branche `master`, HEAD `1b07957`, arbre non propre ; état distant **[INCONNU]**.

## Addendum A5 — 2026-12-02 — Rejet client du compteur de chunks corrigé, tests reportés, serveur arrêté

- **[DÉCISION]** Demande utilisateur : « on me dit mod rejections miyabi chunk counter ; règle ça et coupe le serveur ; c'est pas grave on fera les tests plus tard, consigne tout cela dans les fichiers. »
- **[FAIT]** Symptôme : `Dreeper160` est déconnecté à 01:53:55, 01:54:02 et 02:07:19. Journal serveur : `Attempting connection with missing mods [JourneyMapServer, miyabichunkcounter] at CLIENT`, puis `Rejecting connection CLIENT: [FMLMod:miyabichunkcounter{1.0}]` et `lost connection: ... Mod rejections [FMLMod:miyabichunkcounter{1.0}]`.
- **[FAIT]** Cause : `miyabi-chunk-counter.jar` est un `@Mod` enregistré sur le serveur mais absent du client. En 1.7.10, FML compare les deux listes de mods à la connexion ; un mod serveur absent côté client est un rejet tant que le mod n'accepte pas de version distante différente. Le jar installé (2 147 octets, SHA-256 `e05887d597a23e483b16d9df7573fcf4b4a618a86edc887da8ca3a57412ccb11`) ne déclarait que `modid`, `name` et `version`.
- **[FAIT]** Correctif : `@Mod(modid = "miyabichunkcounter", name = "Miyabi Chunk Counter", version = "1.0", acceptableRemoteVersions = "*")` dans `build/tmp/p3-10-chunk-counter/src/com/miyabi/diag/ChunkCounterMod.java`. `acceptableRemoteVersions = "*"` indique à `FMLNetworkHandler` que ce mod tolère un client dont la liste ne le contient pas : c'est l'équivalent 1.7.10 d'un « mod serveur uniquement ». `serverSideOnly` n'existe pas dans l'annotation de Forge 10.13.4.1614 (vérifié par `javap`), d'où ce choix.
- **[FAIT]** Recompilé avec JDK 8 (`javac 1.8.0_512`), classpath `forge-1.7.10-10.13.4.1614-1.7.10-universal.jar` + `minecraft_server.1.7.10.jar` (séparateur `;` sous Windows), `-source 8 -target 8`, puis `jar cfm` avec `mcmod.info`. Nouveau jar **2 171 octets**, SHA-256 `4d3dc75d16d856999bc34e81b20298934ec5afcc561b5b2e8b3ae676584fd271`. `javap -v` confirme la présence de `acceptableRemoteVersions` dans le bytecode.
- **[FAIT]** Le jar corrigé n'a pas été réinstallé : le compteur a été retiré de `server-t4-t6/server/mods/` (seul `miyabicompanions-p3-10.jar` y reste). Il est conservé dans `build/tmp/p3-10-chunk-counter/miyabi-chunk-counter.jar` pour la campagne ultérieure.
- **[INCONNU]** L'absence effective de rejet n'a pas été rejouée : aucun client ne s'est reconnecté après la correction. La preuve s'arrête à l'annotation présente dans le bytecode et au jar retiré du serveur.
- **[FAIT]** `JourneyMapServer` figurait aussi dans la liste `missing mods` mais n'apparaît pas dans la ligne `Rejecting` ; il n'appartient pas à ce projet et n'a pas été modifié.
- **[DÉCISION]** Tests reportés : P3-10-06 (clic droit réel, main + offhand) et P3-10-10 (deux fenêtres de 5 minutes) ne sont **pas exécutés** dans cette intervention ; l'utilisateur les fera plus tard.
- **[FAIT]** Compteur : `[CHUNK-COUNTER] ready` puis total **630** atteint à 01:52:09 ; les heartbeats de 01:52:23 à 02:10:23 affichent tous `total=630`, soit **aucun chargement de chunk pendant environ 18 minutes** sans joueur ni déplacement. Ce n'est pas une mesure P3-10-10 : la fenêtre active (téléportation puis compagnon) n'a pas eu lieu.
- **[FAIT]** Arrêt du serveur : la console du processus n'était pas reliée à l'entrée standard (`stop` et `list` ont été recopiés dans le log sans être exécutés, `enable-rcon=false`). Le processus Java 15716 a été arrêté par l'outil de processus du chat ; plus aucun `java` 15716, port 25565 libre. Aucune ligne `Stopping server` ni `Saving worlds` : ce n'est **pas** un arrêt propre par la console. Le monde n'avait plus de joueur depuis 02:07 et aucune sauvegarde en attente n'était identifiable ; le risque résiduel est **[HYPOTHÈSE]** faible.
- **[FAIT]** Aucun code de `src/main` modifié, aucune dépendance, aucune version. Seuls `RAPPORT.md`, `CURRENT_STATE.md` et le dossier de diagnostic `build/tmp/p3-10-chunk-counter/` changent.
- **[FAIT]** Git : branche `master`, HEAD `1b07957`, arbre non propre ; aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche ; état distant **[INCONNU]**.

## Addendum A6 — 2026-12-02 — P3-10-06 validé en jeu, P3-10-10 partiel (chunk de spawn)

- **[DÉCISION]** L'utilisateur exécute les deux cas demandés sur le serveur `world-p3-10` avec le jar `8d5376d1…` : P3-10-06 (clic droit réel) et P3-10-10 (compteur de chunks). Il rapporte le premier concluant — l'attention et le confort montent comme prévu — et avoir déplacé son personnage à environ 500 blocs du compagnon, puis attendu 5 minutes.
- **[FAIT]** P3-10-06, rapport utilisateur : un clic droit à mains vides fait monter l'attention et le confort, sans crash ni double événement signalé. Le delta attendu est **+250 attention / +25 confort** ; le harnais A4 avait mesuré **746/523** depuis 500/500. **Limite** : aucune valeur avant/après n'a été transmise et le relevé tardif ne permet pas de reconstituer le delta (décroissance). Le cas est **OK sur rapport utilisateur**, pas sur relevé chiffré.
- **[FAIT]** Client : un seul jar Miyabi dans l'instance Prism, `miyabicompanions-p3-10.jar`, SHA-256 `8d5376d144cf5efdebcbf62402c8bf20649f8f0952882741210e166c4cee94df`, identique au serveur et à `dist/`. Aucun compteur côté client.
- **[FAIT]** P3-10-10, méthode : compteur `miyabichunkcounter` (`acceptableRemoteVersions="*"`, jar 2 171 octets, SHA-256 `4d3dc75d…`) installé côté serveur uniquement ; heartbeat toutes les 1 200 ticks (60 s) et log tous les 100 chargements. Aucun chunk loader utilisé.
- **[FAIT]** P3-10-10, relevés : `total=630` à 12:42:16 avant connexion ; 700/800/900 à 12:42:38-39 (chunks autour du joueur qui se connecte) ; 1 138 à 12:46:00 → 1 157 à 12:52:00, soit **+19 en 6 min** près du compagnon ; à 12:52:06 la téléportation du joueur vers `675.698, 70.0, 71.449` porte le total de 1 157 à 1 500 en 16 s (**environ +343**, clairement imputables au déplacement) ; 1 521 à 12:53:01 → 1 539 à 13:01:01, soit **+18 en 8 min** à environ 594 blocs du compagnon ; prolongé jusqu'à 13:05:01, le total atteint 1 549, soit **+28 en 12 min**, toujours sans pic.
- **[FAIT]** P3-10-10, simulation active pendant la fenêtre éloignée : `lastNeedsTick` passe de **614 895** (13:00:40) à **615 715** (13:01:21), soit **+820 ticks en 41 s** (20 ticks/s). Le compteur ne montre aucun chargement supplémentaire attribuable à `SimulationHandler` ou `SimulationPilot`.
- **[FAIT]** Contrôle direct à 13:05:51 : `miyabi debug lifecycle 0d626e40-…` affiche `entité vivante : entité 1431 dim 0`, `chunk lastKnown : chargé` et `lastNeedsTick 621 095`. Le chunk du compagnon est donc bien chargé alors que le propriétaire est à environ 594 blocs.
- **[HYPOTHÈSE]** Le compagnon est au foyer `(251, 114, -344)`, chunk `(15, -22)`, qui correspond au **chunk de spawn** du monde. Le serveur vanilla garde ce chunk chargé, ce qui explique l'activité continue de la simulation alors que le propriétaire est à 594 blocs ; aucun chunk loader n'a été utilisé.
- **[FAIT]** Conséquence : l'étape 4 du protocole (« éloigner le propriétaire pour décharger le chunk ») **n'est pas remplie**. Le compteur ne montre aucun chargement imputable au mod, mais le chunk du compagnon est resté chargé ; **P3-10-10 est PARTIEL / NON CONCLUANT** pour la moitié « chunk déchargé » et ne peut pas être déclaré OK.
- **[PROPOSITION]** Pour clore P3-10-10 : invoquer un compagnon **hors du chunk de spawn** (par exemple à la position actuelle du joueur), vérifier que `lastNeedsTick` avance, déplacer le propriétaire à plus de 128 blocs, attendre 5 min, vérifier que `lastNeedsTick` se fige et que le compteur reste au bruit de fond. Aucun code ni redémarrage supplémentaire n'est nécessaire ; le compteur est déjà en place.
- **[FAIT]** Aucun code de `src/main`, aucune dépendance, aucune version modifiés par ces tests. Seuls `RAPPORT.md`, `CURRENT_STATE.md` et `TEST_PROTOCOL_P3_10.md` changent (consignation). Le compteur de diagnostic reste dans `server-t4-t6/server/mods/` pour la fenêtre complémentaire ; il devra être retiré ensuite.
- **[FAIT]** Le serveur est toujours en cours d'exécution ; `Dreeper160` est en ligne (`There are 1/20 players online` à 13:00:40). Il n'a pas été arrêté pour ne pas déconnecter le joueur.
- **[FAIT]** Git : branche `master`, HEAD `1b07957`, arbre non propre ; aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche ; état distant **[INCONNU]**.

## Addendum A7 — 2026-12-02 — P3-10-10 clos : simulation inactive hors chunk, compteur au bruit de fond

- **[DÉCISION]** Demande utilisateur du 2026-12-02 : exécuter la fenêtre complémentaire de P3-10-10 avec un compagnon **hors du chunk de spawn**, après la fenêtre non concluante de 12:42–13:01 (A6), puis consigner le résultat. Aucun jar à modifier : le comportement à valider est déjà dans le jar `8d5376d1…`.
- **[FAIT]** Reprise de session : le serveur `world-p3-10` s'était arrêté brutalement vers 14:40 (`Can't keep up! Did the system time change, or is the server overloaded? ... skipping 72601 tick(s)`), sans ligne `Stopping server`, sans `crash-reports`, `session.lock` présent. Redémarrage à **19:02:50**, `Done (8.389s)!`, port 25565 en écoute, PID Java 16492, JVM 1.8.0_512, options `-Xms6G -Xmx6G` inchangées. Aucun code, jar, configuration ni monde modifiés par ce redémarrage ; il prolonge la session de test déjà autorisée.
- **[FAIT]** Client : `Dreeper160` se connecte à **19:25:42** (entité 18151) à `(672.234, 73.0, 75.872)`. Journal : `Attempting connection with missing mods [JourneyMapServer, miyabichunkcounter] at CLIENT` — attendu, le compteur reste côté serveur ; **aucune** ligne `Rejecting` cette fois.
- **[FAIT]** Jar : trois copies identiques — client Prism `GT New Horizons 2.9.2`, `server-t4-t6/server/mods` et `dist/` — `miyabicompanions-p3-10.jar`, **127 448 octets**, SHA-256 `8d5376d144cf5efdebcbf62402c8bf20649f8f0952882741210e166c4cee94df`. **Aucune modification de jar n'a été nécessaire.**
- **[HYPOTHÈSE]** `dist/miyabicompanions-p3-10.jar.sha256` est périmé : il contient `ba7e3786…` (build du 00:18) alors que le jar en place est `8d5376d1…` (01:32). Ce n'est pas une divergence client/serveur ; le fichier de contrôle reste à régénérer.
- **[FAIT]** Invocation à **19:26:30** : `miyabi spawn Dreeper160` → `Miyabi Companions : compagnon invoqué pour Dreeper160`. Nouveau profil `ae1ebde8-49a5-46d5-90de-f715464c873c`, propriétaire `b7944779-8098-3f12-b544-82a1b32a256c`, foyer `(672, 73, 75)`, chunk `(42, 4)`, entité 21242, état `NONE`.
- **[FAIT]** Simulation active dans le chunk chargé : `lastNeedsTick` **651 717** à 19:26:56 → **652 077** à 19:27:14, soit **+360 ticks en 18 s** (20 ticks/s).
- **[FAIT]** Déplacement du joueur d'environ 500 blocs, **sans téléportation et sans chunk loader**, en restant en ligne.
- **[FAIT]** Relevé d'arrivée à **19:30:00** : `état UNLOAD`, `revendication : aucune`, `entité vivante : aucune`, `chunk lastKnown : non chargé`, `lastNeedsTick` **654 057**.
- **[FAIT]** Relevé à **19:35:17**, après **5 min 17 s** : valeurs identiques — `UNLOAD`, aucune revendication, aucune entité, chunk non chargé, `lastNeedsTick` toujours **654 057**. Le tick de simulation n'a pas avancé d'une unité.
- **[FAIT]** Compteur `[CHUNK-COUNTER]` : **1 214** (19:26:58), 1 231 (19:29:09), 1 300 (19:29:45), 1 600 (19:30:49), **1 617** (19:30:53), 1 653 (19:31:52), 1 655 (19:32:53), 1 658 (19:33:55), **1 660** (19:34:55). Après la traîne de fin de déplacement (1 617 → 1 653), le rythme tombe à **+2 / +3 / +2 par minute**, sans pic.
- **[FAIT]** Le chunk du compagnon `(42, 4)` est à environ **600 blocs** du foyer de spawn `(251, 114, -344)` = chunk `(15, -22)`. La condition « chunk déchargé » est donc réellement remplie, contrairement à la fenêtre de A6.
- **[FAIT]** L'ancien compagnon `0d626e40-5f1c-40b5-a826-d13e4837df6d` est réapparu à `(251, 114, -344)` avec la revendication de l'entité 18154 ; son chunk est le chunk de spawn, resté chargé. Il n'est pas le sujet du test et n'ajoute aucun chargement (chunk déjà en mémoire).
- **[FAIT]** Conclusion : **P3-10-10 est OK**. La simulation ne charge pas de chunk et ne tick plus hors chunk ; les chargements observés s'expliquent par le joueur, le chunk de spawn et le bruit de fond.
- **[FAIT]** **P3-10-06 reste OK sur rapport utilisateur** (A6), sans valeurs chiffrées avant/après ; cet addendum ne le modifie pas.
- **[HYPOTHÈSE]** Le bruit de fond de 2–3 chunks/min vient de l'activité ambiante du monde (spawn, entités, autres mods). Le compteur n'identifie pas le chunk chargé : l'attribution repose sur `chunk lastKnown : non chargé` et sur le gel de `lastNeedsTick`, pas sur le compteur seul.
- **[INCONNU]** Le comportement au-delà de 5 minutes, après reconnexion du propriétaire loin du foyer, ou avec plusieurs compagnons déchargés simultanément, n'est pas mesuré ici.
- **[FAIT]** Aucun code de `src/main`, aucune dépendance, aucune version modifiés. Seuls `RAPPORT.md`, `CURRENT_STATE.md` et `TEST_PROTOCOL_P3_10.md` changent (A7 et fiche de preuve §11).
- **[FAIT]** Le compteur de diagnostic reste installé dans `server-t4-t6/server/mods/` pour les cas suivants ; il devra être retiré avant la mesure de performance P3-10-11 pour ne pas polluer la mesure, donc avant un redémarrage qui déconnectera le joueur.
- **[FAIT]** Le serveur est toujours en cours d'exécution, `Dreeper160` en ligne. Aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche ; branche `master`, HEAD `1b07957`, arbre non propre ; état distant **[INCONNU]**.

### Revue à froid

1. **[FAIT]** Le gel de `lastNeedsTick` est la preuve directe : `SimulationHandler.pass` ne visite que les entités chargées (`findLoadedEntity`), donc une entité absente du monde chargé n'est jamais simulée.
2. **[FAIT]** Le compteur ne mesure que le nombre de chargements, pas leur origine ; la conclusion ne s'appuie pas sur lui seul, mais sur le couple « profil `UNLOAD` + tick figé + `chunkExists` faux ».
3. **[HYPOTHÈSE]** Le chunk de spawn reste un cas particulier documenté en A6 : un compagnon qui s'y trouve continue de ticker, ce qui n'infirme pas le résultat pour un chunk ordinaire.

## Addendum A8 — 2026-12-02 — P3-10-11 mesuré sur 16 compagnons ; cramming écarté, invocation groupée identifiée

- **[DÉCISION]** Demande utilisateur : consigner P3-10-11, en précisant la limite des trois échantillons, puis enchaîner sur P3-10-13.
- **[FAIT] Contexte** : lors de la première tentative (19:51:29), 16 commandes `miyabi spawn Dreeper160` envoyées dans **le même tick** ont produit 16 entités (280921–280936), toutes vivantes à 19:51:33 (`NONE=17`) et toutes retirées à **19:51:34** avec `entité … retirée : profil dans l'état DEATH ; aucune projection vivante attendue`.
- **[FAIT] Chaîne de la mort** : `EntityCompanion.attackEntityFrom` (`EntityCompanion.java:218-226`) n'annule que `DamageSource.drown` ; toute autre source passe à `super`. La mort déclenche `LivingDeathEvent` → `CompanionLifecycle.onDeath` → `markDormant(DEATH)` (`CompanionLifecycle.java:337-355`), puis `reconcile` retire l'entité au tour suivant (`CompanionLifecycle.java:600-607`).
- **[FAIT] Cramming écarté** : la console répond `[20:11:10] No game rule called 'maxEntityCramming' is available` ; aucune occurrence de `cram` dans `config/hodgepodge.cfg`, `config/archaicfix.cfg` ni `config/hodgepodgeEarly.properties`. La règle n'existe qu'à partir de 1.11 et n'est pas rétroportée par ce pack.
- **[FAIT] Ce n'est pas la position** : les 8 survivants du lot précédent étaient tous à `y=64`, répartis sur `x 736→741` et `z 681→685` ; aucun foyer ni aucune dernière position en contrebas. Le compagnon isolé invoqué au même endroit (`71819f8f…`) était à `sécurité 800 / peur 15` après 60 s.
- **[FAIT] Dépendance au tick, pas au nombre** : 16 dans un tick → 16 morts ; 4 par tick → lots 1 et 4 vivants, lots 2 et 3 morts (8 retraits à 20:07:47, entités 474143–474146 et 477574–477577) ; **1 par tick** (8 invocations de 20:12:03 à 20:13:09) → **aucune mort** et les 16 compagnons ont tenu toute la fenêtre de mesure.
- **[HYPOTHÈSE]** Les entités créées au même point dans le même tick se repoussent avant que la physique ne les sépare ; celles qui se retrouvent dans un bloc subissent `inWall` en boucle et perdent leurs 20 PV. L'annulation de `drown` ne couvre pas cette source.
- **[INCONNU]** La source exacte des dégâts : `CompanionTrace`, qui journalisait `DAMAGE type=… amount=…`, a été retiré en A4 ; aucun log de dégâts n'existe plus. Un jar de diagnostic séparé serait nécessaire pour la prouver.
- **[FAIT] Méthode de mesure** : `/forge tps` (moyenne des 100 derniers ticks), 3 échantillons par phase à ~2 min 30 d'intervalle, sans déplacement du joueur.
- **[FAIT] Référence** (0 compagnon à proximité, 20:01:37 → 20:06:48) : `Dim 0` **9.071 / 7.263 / 9.145 ms** ; `Overall` **15.001 / 9.493 / 12.033 ms** ; TPS 20.000. Moyennes : **8,20 ms** (`Dim 0`) et **10,76 ms** (`Overall`).
- **[FAIT] Avec 16 compagnons** (20:13:09 → 20:18:43) : 20:13:33 `Dim 0` 23.322 / `Overall` 27.870 ms ; 20:16:07 7.050 / 9.174 ms ; 20:18:43 9.084 / 11.678 ms ; TPS 20.000 partout. Moyennes hors pic : **8,07 ms** (`Dim 0`) et **10,43 ms** (`Overall`).
- **[FAIT]** Le premier échantillon est **exclu** : il est pris pendant le burst d'invocation, concomitant d'un `Can't keep up! Did the system time change, or is the server overloaded? Running 11458ms behind, skipping 229 tick(s)` vers 20:13.
- **[FAIT] Les 16 étaient réellement simulés** : pour `2585688d-db01-4d64-a2ae-a2b041e50f12`, `lastNeedsTick` passe de **701 777** (20:09:46) à **712 477** (20:19:03), soit **+10 700 ticks**.
- **[FAIT]** Aucune dégradation mesurable avec 16 compagnons : les moyennes stabilisées sont identiques à la référence à la précision de la mesure ; le TPS n'est jamais descendu de 20.000.
- **[HYPOTHÈSE] Limites** : **3 échantillons par phase**, chacun portant sur les 100 derniers ticks (≈ 5 s) — la résolution est grossière et ne capture pas un pic court ; un compagnon reste chargé au chunk de spawn dans les deux phases (conservateur) ; mesure limitée à 5 min ; les 16 compagnons étaient répartis sur ~6 blocs, pas empilés.
- **[FAIT] Conclusion : P3-10-11 est OK**, avec les réserves ci-dessus.
- **[FAIT] Nettoyage** : les 16 compagnons ont été retirés par `miyabi debug despawn` (un par un). Après retrait : `revendications 1`, `NONE=1` (`0d626e40…` au chunk de spawn), `ADMIN=24`, `DEATH=31`, `profils 61`.
- **[FAIT]** Aucun code de `src/main`, aucune dépendance, aucune version modifiés. Seuls `RAPPORT.md`, `CURRENT_STATE.md` et `TEST_PROTOCOL_P3_10.md` changent (consignation).
- **[FAIT]** Serveur toujours en cours, `Dreeper160` en ligne. Aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche ; branche `master`, HEAD `1b07957`, arbre non propre ; état distant **[INCONNU]**.

## Addendum A9 — 2026-12-02 — P3-10-13 : permissions et configuration vérifiées (hors bornes sauté)

- **[DÉCISION]** Demande utilisateur : `deop` de `Dreeper160` immédiat, puis les deux variantes de configuration avec redémarrage, **en sautant le test de valeur hors bornes** qui coûtait un redémarrage supplémentaire. Conséquence acceptée : le point « valeur hors bornes normalisée par Forge » du protocole reste **non vérifié**.
- **[FAIT] Permission exigée par le code** : `CommandMiyabi.getRequiredPermissionLevel()` retourne **2** (`CommandMiyabi.java:116-120`), avec le commentaire « 2 = OP : la commande crée ou retire des entités, donc elle modifie le monde ».
- **[FAIT] `deop` effectif** : commande console vers 20:26 ; `server-t4-t6/server/ops.json` ne contient alors plus que `dreeper160friend` (`ab617a78-…`, niveau 2). `Dreeper160` (`b7944779-…`) en est absent.
- **[FAIT] Refus non-OP** : après reconnexion, le joueur tape `/miyabi debug stats` et reçoit, mot pour mot, `you do not have the permission to execute this command` (libellé client anglais de `commands.generic.permission`).
- **[FAIT] Console** : les commandes `miyabi debug lifecycle …`, `miyabi debug stats`, `miyabi debug despawn …` et `miyabi spawn …` ont toutes été exécutées depuis la console pendant la session. `miyabi debug nearby` envoyé depuis la console répond `[20:23:00] Miyabi Companions : commande réservée à un joueur.`
- **[FAIT] Variante 1 — `enableNeedWarnings=false`** : fichier réécrit, `I:needWarningIntervalTicks` laissé à `6000`. Arrêt propre à **20:26:39** (dernier journal : désenregistrement des dimensions Galacticraft), relance à **20:27:07** avec la ligne de lancement relevée par WMI sur l'instance précédente, **`Done (10.077s)!` à 20:31:47**. Config chargée : `enableNeedWarnings=false`, intervalle `6000`.
- **[FAIT] Conditions réunies pendant la variante 1** : `miyabi debug lifecycle 0d626e40-…` donne `attention 0` à **20:26:11** puis à **20:45:43**, et `lastNeedsTick` progresse de **721 037** à **737 368** ; le propriétaire est en ligne. Aucun message `Miyabi : … réclame votre attention.` reçu par le joueur pendant la fenêtre de 6 minutes (rapport utilisateur).
- **[FAIT] Variante 2 — `enableNeedWarnings=true` + `needWarningIntervalTicks=0`** : arrêt propre à **20:46:00**, relance à **20:46:40**, **`Done (10.072s)!` à 20:50:51**. Config chargée : `true` / `0`. Compagnon `0d626e40-…` à `attention 0` à 20:51:17. Rapport utilisateur : « un message quasi toutes les secondes ».
- **[FAIT] Sémantique confirmée** : `SimulationHandler.java:263-265` appelle `notifyOwner` dès que `attention <= NeedType.CRITICAL_THRESHOLD` ; la garde `if (!Config.enableNeedWarnings) return;` est la **première instruction** de `notifyOwner` (`SimulationHandler.java:303-305`), donc la variante 1 coupe l'envoi **avant** toute réservation d'intervalle. `NeedNotificationService.shouldNotify` (`NeedNotificationService.java:78-86`) refuse quand `0 <= elapsed < intervalTicks` : avec `intervalTicks = 0`, la condition est toujours fausse et **chaque passe** autorise un message. La valeur `0` **désactive donc l'anti-rafale**, elle ne le règle pas.
- **[FAIT] Retour aux défauts** : `enableNeedWarnings=true`, `needWarningIntervalTicks=6000` réécrits ; arrêt demandé vers 21:03:50, processus Java terminé avant 21:04:55, relance vers 21:05:00, **`Done (12.828s)!` à 21:09:16**.
- **[FAIT] `op` restauré** : `[21:09:44] Opped Dreeper160` ; `ops.json` contient de nouveau `Dreeper160` (`b7944779-…`, niveau 2) et `dreeper160friend`.
- **[INCONNU] OP en jeu non encore observé dans cette session** : le joueur était OP avant le `deop`, mais aucune commande tapée en jeu avec le statut OP n'a été relevée ici. Un `/miyabi debug stats` après la restauration reste à confirmer.
- **[FAIT] Effet de bord du redémarrage** : le lancement a journalisé des erreurs de chargement de mods (`ClassNotFoundException: gregtech.common.blocks.BlockOres`, une `NullPointerException`) ; le serveur atteint `Done` et exécute les commandes. **[INCONNU]** leur origine et leur présence dans les démarrages antérieurs (lignes du journal repliées, comparaison textuelle non fiable).
- **[FAIT]** Aucun code de `src/main`, aucune dépendance, aucune version modifiés ; seule la configuration du serveur de test a été changée puis restaurée.
- **[FAIT]** Aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche ; branche `master`, HEAD `1b07957`, arbre non propre ; état distant **[INCONNU]**.

## Addendum A10 — 2026-12-02 — OP en jeu confirmé, P3-10-13 clos

- **[FAIT]** Après `op Dreeper160` (`[21:09:44] Opped Dreeper160`, `ops.json` à niveau 2), le joueur signale que `/miyabi debug stats` **fonctionne de nouveau** en jeu. Le point laissé **[INCONNU]** en A9 est donc levé.
- **[FAIT]** Les deux côtés de la permission sont désormais observés : refus non-OP (A9) et acceptation OP (ci-dessus), sur le même serveur, la même commande, le même joueur.
- **[FAIT] P3-10-13 est clos et OK**, à une réserve près : le point « valeur hors bornes dans le `.cfg` normalisée par Forge » n'a **pas** été testé (sauté sur décision utilisateur, A9) et reste **non vérifié**.
- **[FAIT]** Configuration du serveur de test laissée aux défauts (`enableNeedWarnings=true`, `needWarningIntervalTicks=6000`) ; `Dreeper160` OP niveau 2.
- **[FAIT]** Aucun code modifié ; aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche ; branche `master`, HEAD `1b07957`, arbre non propre ; état distant **[INCONNU]**.

## Addendum A11 — 2026-12-02 — Les journaux console capturés sont plafonnés à ~50 Ko (correction de A9)

- **[FAIT]** Les trois journaux de console de la session (`codebuff-process-JXuRZv`, `-8iQk3B`, `-VSsfwN` sous `C:/Users/Ulrich/AppData/Local/Temp/`) atteignent tous exactement **50 027 octets** : la capture ne conserve que la **fin** du flux.
- **[FAIT] Conséquence** : les lignes du démarrage (`ClassNotFoundException: gregtech.common.blocks.BlockOres`, la `NullPointerException`, les `Can't keep up` de 20:13) disparaissent du fichier en quelques minutes. Un `grep` négatif sur ce journal **ne prouve pas** l'absence d'une ligne.
- **[FAIT] Correction de A9** : la « comparaison impossible » invoquée en A9 n'a pas pour cause le repli des lignes à ~100 colonnes, mais ce **plafonnement**. Le repli existe aussi, mais il n'empêche pas un `grep` sur un mot court.
- **[PROPOSITION]** Pour les mesures à venir : copier l'extrait utile dans un fichier conservé **au moment où il apparaît**, ou limiter la fenêtre observée, plutôt que de compter sur le journal après coup.
- **[FAIT] Serveur actif au moment de cet addendum** : processus Java PID **11940** (démarré 21:04:58), port 25565 en écoute, `Dreeper160` connecté à **21:21:47**, configuration aux défauts.
- **[FAIT] Compteur de diagnostic encore installé** : `server-t4-t6/server/mods/miyabi-chunk-counter.jar` est toujours présent et journalise (`[21:22:46] [CHUNK-COUNTER] heartbeat total=920`). Il devra être retiré à l'arrêt suivant, avec accord de l'utilisateur.
- **[FAIT]** Aucun code modifié ; aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche ; branche `master`, HEAD `1b07957`, arbre non propre ; état distant **[INCONNU]**.

## Addendum A12 — 2026-12-02 — P3-10-12 : migration 11/11 OK, refus du schéma 2 non observable avec f78ad5d

- **[DÉCISION]** Demande utilisateur : arrêter le serveur, retirer le compteur de chunks, puis enchaîner sur P3-10-12 (copies du monde et des `.dat`, ancien jar `f78ad5d`, second port, « test de la déconnexion du joueur »).
- **[FAIT] Contradiction signalée** : dans `TEST_PROTOCOL_P3_10.md`, **P3-10-12 s'intitule « Migration et retour arrière »** (V3-J9 / V3-J10) et sa procédure ne contient **aucune** étape de déconnexion du joueur. La déconnexion n'est donc pas un point de ce cas et **n'a pas été testée ici**.
- **[FAIT] Compteur retiré** : `server-t4-t6/server/mods/miyabi-chunk-counter.jar` déplacé vers `build/tmp/p3-10-chunk-counter/removed/` ; `mods/` ne contient plus que `miyabicompanions-p3-10.jar`.
- **[FAIT] Copie de migration** : `world-t4` (58 Mo) → `world-p3-12`, `session.lock` retiré. `.dat` de référence : **673 octets**, SHA-256 `ec20cafa…`. `server.properties` passé à `server-port=25566` / `level-name=world-p3-12` (sauvegarde `server.properties.bak-p3-12`).
- **[FAIT] Démarrage sur la copie avec le jar courant** (`miyabicompanions-p3-10.jar`, SHA-256 `8d5376d1…`) : **`Done (25.312s)!` à 21:50:15**.
- **[FAIT] `miyabi debug stats`** : `profils 11 | legacy 0 | revendications 1 | file 0`, `NONE=1 | UNLOAD=2 | DEATH=5 | ADMIN=3` (11 au total).
- **[FAIT] `miyabi debug profiles`** : **11 profils**, tous possédés par `b7944779-8098-3f12-b544-82a1b32a256c` (`Dreeper160`), `legacy non`, `claim` conservée pour `0d626e40…` (entité 353). Aucun profil perdu.
- **[FAIT] Valeurs par défaut d'un profil migré** (`4423320e-…`) : `schéma 2`, `variante 0`, `état UNLOAD`, `drapeaux 0x00000000`, besoins **800 / 800 / 700 / 600 / 800**, humeur par défaut (`calme 50`, `curiosité 40`), `lastNeedsTick 0 | lastMoodTick 0`, foyer et dernière position **conservés** (`-275, 67, -255`).
- **[FAIT] Écriture après arrêt** : le `.dat` passe de **673 à 923 octets** (mtime 21:52:08, SHA-256 `df370cdf…`) — migration effectivement persistée en schéma 2.
- **[FAIT] Retour arrière** : copie `world-p3-12b` (même `.dat`, 923 o, `df370cdf…`), jar **`f78ad5d`** installé (SHA-256 `8facba39…`, 19 236 o), toujours sur `server-port=25566`, `level-name=world-p3-12b`.
- **[FAIT] FML a bloqué le démarrage** : `Found a missing id from the world miyabicompanions:debugger` (bloc/objet absent de l'ancien jar). `/fml confirm` envoyé ; FML a créé la sauvegarde `world-p3-12b-20261202-220725.zip` puis a continué. **`Done (407.472s)!` à 22:11:42**. Le journal note aussi `This world was saved with mod miyabicompanions version 1b07957… and it is now at version f78ad5d`.
- **[FAIT] Aucun écrasement du `.dat`** : après démarrage complet, exécution de commande et arrêt propre, le fichier est **inchangé** (923 octets, SHA-256 `df370cdf…`, mtime 21:52) — l'ancien jar n'y a pas touché.
- **[FAIT] Mais aucun refus contrôlé n'a été observé** : `f78ad5d` ne contient que **11 classes**, sans `CompanionProfile`, `CompanionProfileNbt` ni `ProfileMigrations` ; sa commande est réduite à `/miyabi <spawn [joueur] | despawn [rayon]>`, sans sous-commande `debug`. Il est **antérieur à la persistance des profils** : il n'ouvre donc jamais le fichier, et le « refus proprement le schéma 2 » attendu par le protocole ne peut pas se produire. **La prémisse du protocole est fausse pour ce jar.**
- **[PROPOSITION]** Le plus ancien jar disponible qui connaît les profils est `miyabicompanions-76c9301-…jar` (**28 classes**, dont `CompanionProfile`, `CompanionProfileNbt`, `ProfileMigrations`). C'est lui qui pourrait porter le test « ancien lecteur face à un schéma 2 ». Il n'est pas nommé par le protocole : **décision utilisateur requise** avant de le tester.
- **[FAIT] Restauration** : `mods/` ne contient plus que `miyabicompanions-p3-10.jar` (SHA-256 `8d5376d1…`), `server.properties` restauré depuis `server.properties.bak-p3-12` (`server-port=25565`, `level-name=world-p3-10`, `online-mode=false`), serveur principal redémarré.
- **[FAIT] Éléments conservés** : `world-p3-12`, `world-p3-12b` et la sauvegarde FML `world-p3-12b-20261202-220725.zip` (≈ 176 Mo au total) restent en place comme preuves.
- **[FAIT]** Aucun code de `src/main` modifié ; aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche ; branche `master`, HEAD `1b07957`, arbre non propre ; état distant **[INCONNU]**.

## Addendum A13 — 2026-12-02 — P3-10-14 : test headless de 3 jours ajouté et vert

- **[DÉCISION]** Autorisation utilisateur explicite d'écrire le test JUnit headless de P3-10-14 (72 000 ticks, deux profils suivi/ignoré, `FED` et `SLEPT` à t=0 puis toutes les 24 000 ticks, `INTERACTED` toutes les 6 000 ticks).
- **[FAIT] Fichier ajouté** : `src/test/java/com/miyabi/companions/sim/LongRunSimulationTest.java` (nouveau, **4 tests**). Aucun fichier de `src/main` modifié, aucune dépendance ajoutée.
- **[FAIT] Scénario** : pas de **20 ticks** (`NeedsSystem.PASS_TICKS`), `t` de 0 à **72 000** inclus, soit **3 601 passes** par profil. Profil **suivi** : `ownerUuid` fixe, `ownerNearby = true`, `FED` + `SLEPT` aux ticks 0 / 24 000 / 48 000 / 72 000, `INTERACTED` tous les 6 000 ticks. Profil **ignoré** : mêmes besoins initiaux, aucun événement, `ownerNearby = false`.
- **[FAIT] Invariants vérifiés à chaque passe** : besoins dans `0–1000`, intensités d'émotion dans `0–100`, valence dans `−100–100`, arousal dans `0–100`.
- **[FAIT] Effets ciblés vérifiés à chaque événement** : `FED` fait remonter la satiété d'au moins **+300** (nominal +400), `SLEPT` l'énergie d'au moins **+500** (nominal +600), `INTERACTED` l'attention d'au moins **+150** (nominal +250). La tolérance de **2 points** couvre la décroissance appliquée dans la même passe, l'événement étant traité avant elle.
- **[FAIT] Résultats** : profil suivi — les **cinq** besoins terminent **≥ 350** ; zéro `IGNORED_LONG_TIME`. Profil ignoré — **exactement un** `IGNORED_LONG_TIME`, besoins finaux **0 / 0 / 0 / 0 / 800** (sécurité intacte), donc `pollIgnoredLongTime` n'a pas produit de rafale.
- **[FAIT] Dominance et déterminisme** : l'émotion dominante porte bien l'intensité maximale pour les deux profils ; deux exécutions successives à séquence fixe donnent des tableaux de besoins et d'émotions **identiques** (`assertArrayEquals`), même dominante et même nombre d'alertes.
- **[FAIT] Exécution** : `./gradlew --console=plain test --tests "com.miyabi.companions.sim.LongRunSimulationTest"` → **BUILD SUCCESSFUL**, `tests="4" skipped="0" failures="0" errors="0" time="0.418"` (`build/test-results/test/TEST-com.miyabi.companions.sim.LongRunSimulationTest.xml`).
- **[FAIT] Suite complète** : `./gradlew --console=plain test` → **BUILD SUCCESSFUL in 16s**, **19 suites**, **175 tests**, **0 échec**, **0 erreur**. Le protocole mentionnait 167 tests à sa rédaction ; la suite a grossi depuis, dont ces 4.
- **[HYPOTHÈSE] Limites** : le test est purement headless (c'est son objet) et ne prouve ni le rendu, ni la persistance NBT (couverts par `CompanionProfileNbtTest`), ni le comportement en jeu ; il ne mesure pas de TPS. Il ne teste qu'un pas de 20 ticks, pas d'autres cadences.
- **[FAIT]** Le jar distribué (`dist/`) **n'est pas reconstruit** : seule la suite de tests change.
- **[FAIT]** Aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche ; branche `master`, HEAD `1b07957`, arbre non propre ; état distant **[INCONNU]**.

## Addendum A14 — 2026-12-02 — P3-10-15 traité, fiche de clôture rédigée, P3-10 non clos

- **[DÉCISION]** Demande utilisateur : préparer la fiche de clôture de P3-10, traiter P3-10-15 (journaux, absence de spam, arrêt propre) et lister les constats R3-01 à R3-09 encore ouverts avec ce qui manque.
- **[FAIT] Fiche créée** : `P3_10_CLOTURE.md` — synthèse des 16 cas, traitement de P3-10-15, tableau des neuf constats avec leur état et leurs manques, état des six critères du §8, six réserves, et cinq décisions nécessaires.
- **[FAIT] P3-10-15 — journaux** : `server-t4-t6/server/logs/fml-server-latest.log` (5 289 137 o) contient **49** lignes avec `Exception`, **aucune** ne cite `com.miyabi` ; **une seule** occurrence de `com.miyabi` dans tout le journal, hors erreur ; aucun fichier dans `crash-reports/`. Le chargement du mod est tracé (`ServerStarting - Miyabi Companions took 0.022s`).
- **[FAIT] Trace attendue** : `[22:18:12] ERROR [fml.ModTracker]: This world was saved with mod miyabichunkcounter which appears to be missing` — conséquence du retrait du compteur (A12), référence résiduelle dans `level.dat`, sans effet constaté.
- **[FAIT] P3-10-15 — spam** : mécanisme `SimulationHandler.notifyOwner` (garde `enableNeedWarnings`, ligne 303) + `NeedNotificationService.shouldNotify` (1 message par propriétaire et par besoin toutes les 6 000 ticks). Preuve différentielle de P3-10-13 : intervalle `0` → ~1 message/s, défaut `6000` → aucun message en 6 min avec `attention 0`. **Limite** : les messages de chat ne sont pas journalisés, donc pas de comptage instrumental.
- **[FAIT] P3-10-15 — arrêt propre** : `stop` envoyé vers 22:40:55, `exit.json` = **`{"exitCode":0}`**, fin de journal = désenregistrement des dimensions Galacticraft, **aucune exception après le `stop`**. Serveur relancé ensuite.
- **[INCONNU] R3-02 — mesure non concluante** : le `.dat` de `world-p3-10` est resté à **3 490 o / mtime 21:27:02** pendant les 23 minutes d'exécution (22:18 → 22:41) **et après l'arrêt**, alors que la sauvegarde automatique est à 900 ticks par défaut. Mais **aucun joueur n'était connecté** pendant cette fenêtre : la simulation a pu ne pas tourner. Une mesure avec joueur en ligne reste nécessaire.
- **[FAIT] Constats — état** : **R3-01 fermé** (D-P3-3, A2) ; **R3-02 accepté** comme coût connu ; **R3-03 accepté** (interaction sociale, Phase 3) ; **R3-06 N/A** (aucun moyen d'annulation). **Restent ouverts : R3-04** (message de `debug event`), **R3-05** (`debug simulate`), **R3-07** (purge des tampons), **R3-08** (politique de tampon plein), **R3-09** (réservation du throttle avant envoi).
- **[FAIT] Critères du §8** : 2 et 3 satisfaits ; 1 **non satisfait** (P3-10-12 partiel) ; 4 **non satisfait** (5 constats ouverts) ; 5 satisfait avec réserve (journaux plafonnés à 50 Ko, empreintes consignées) ; 6 satisfait (aucun commit, tests sur copies).
- **[FAIT] Conclusion : P3-10 n'est pas clos.** Cinq décisions sont demandées dans `P3_10_CLOTURE.md` §6 : tester `76c9301` ou acter le partiel de P3-10-12 ; mesurer R3-02 joueur en ligne ; statuer sur R3-04, R3-05, R3-07, R3-08 et R3-09.
- **[FAIT]** Aucun code de `src/main`, aucune dépendance, aucune version modifiés ; seul un document est ajouté (`P3_10_CLOTURE.md`).
- **[FAIT]** Aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche ; branche `master`, HEAD `1b07957`, arbre non propre ; état distant **[INCONNU]**.

## Addendum A15 — 2026-12-02 — P3-10-12 complété : refus contrôlé du schéma 2 par `76c9301`

- **[DÉCISION]** Demande utilisateur : tester le jar `76c9301` sur une copie de `world-p3-12`, port 25566, pour vérifier qu'il refuse proprement le schéma 2 sans écraser le `.dat`, puis restaurer le serveur principal et consigner.
- **[FAIT] Copie** : `world-p3-12` → `world-p3-12c` ; `.dat` de départ **923 octets**, SHA-256 `df370cdf…`, mtime 22:51:02. `session.lock` retiré.
- **[FAIT] Jar testé** : `miyabicompanions-76c9301-feat-phase1-entity-lang+76c93014d2-dirty.jar`, SHA-256 `8a9f7d12…`, **28 classes**, avec `CompanionProfile`, `CompanionProfileNbt` et `ProfileMigrations` — le plus ancien jar disponible qui sait lire les profils.
- **[FAIT]** `server.properties` passé à `server-port=25566` / `level-name=world-p3-12c` (sauvegarde `server.properties.bak-p3-12` conservée).
- **[FAIT]** FML a de nouveau demandé `/fml confirm` pour `miyabicompanions:debugger` (bloc absent de `76c9301`) ; confirmation envoyée sur cette copie jetable.
- **[FAIT] Refus contrôlé obtenu** :
  - `java.lang.IllegalArgumentException: unsupported schema version: …` levée dans `CompanionProfileNbt.readData` (`CompanionProfileNbt.java:186`) ;
  - rattrapée par `CompanionWorldData`, qui journalise `[22:55:22] ERROR [miyabicompanions]: Miyabi Companions : CompanionWorldData n'est pas lisible ; cycle de vie désactivé pour ne pas écraser le fichier.` ;
  - le serveur **démarre quand même** : `Done (102.496s)!` à 22:55:24. Ce n'est donc ni un crash ni une perte silencieuse.
- **[FAIT] Aucun écrasement** : après arrêt propre, le `.dat` de `world-p3-12c` est **identique** — 923 octets, SHA-256 `df370cdf…`, mtime 22:51:02 (heure de la copie) ; `exit.json` = **`{"exitCode":0}`**.
- **[FAIT] Conclusion : P3-10-12 est désormais complet** — migration 11/11 avec le jar courant (A12) **et** refus contrôlé du schéma 2 par un jar antérieur (ci-dessus), sans écrasement. La réserve d'A12 est levée.
- **[FAIT] Restauration** : `mods/` ne contient plus que `miyabicompanions-p3-10.jar` (SHA-256 `8d5376d1…`), `server.properties` restauré (`server-port=25565`, `level-name=world-p3-10`), serveur principal relancé.
- **[HYPOTHÈSE] Limite** : le refus est porté par `76c9301`, **pas** par `f78ad5d` (11 classes, sans lecteur de profils — A12). Le protocole nommait `f78ad5d` ; la preuve existe, mais avec un autre jar que celui qu'il cite.
- **[FAIT]** Aucun code de `src/main` modifié ; aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche ; branche `master`, HEAD `1b07957`, arbre non propre ; état distant **[INCONNU]**.

## Addendum A38 — 2026-12-03 — Mise à jour documentaire poussée ; `ARCHITECTURE.md` §9 aligné

- **[DÉCISION]** Utilisateur : committer et pousser la mise à jour documentaire, puis aligner `ARCHITECTURE.md` §9 sur la distinction **plafond 2 000 µs / cible 500 µs**.
- **[FAIT] Commit `ff1fa7f`** (« Documente la Phase 4 validée et son découpage 4a / 4b ») : **6 fichiers**, +538 / −13, dont `PHASE4_PREPARATION.md` créé. Poussé : `7dcc16a..ff1fa7f master -> master`, code de sortie **0**.
- **[FAIT] `ARCHITECTURE.md` §9** : encadré daté ajouté sous le tableau de configuration — `tickBudgetMicros = 2000` est le **plafond dur** (pire tick), la cible **≤ 0,5 ms/tick** est la **moyenne** sur 1 200 ticks (`PERFORMANCE.md` §2) ; les deux se mesurent séparément dans `/miyabi debug perf`. Précision de portée : le plafond n'entre en vigueur qu'avec le scheduler budgété de **4b** ; en **4a**, seul `maxDecisionsPerTick` s'applique, et `enableLod` / `pathBudgetMicros` sont inactifs.
- **[FAIT]** Aucun code, aucune valeur de configuration, aucune dépendance modifiés : le document ne contredit plus `PERFORMANCE.md` §2 ni `PHASE4_PREPARATION.md` §6 bis.
- **[FAIT] Commit et push de cet alignement** : même intervention, sur `origin/master` (hash visible par `git log -1` ; non cité ici pour ne pas créer un troisième commit de consignation). Arbre propre après le push.
- **[FAIT] Git** : branche `master`, aucun `reset`, `rebase` ou `force` ; état distant au dernier push connu : à jour ; tout changement ultérieur reste **[INCONNU]**.

## Addendum A37 — 2026-12-03 — Décisions de Phase 4 adoptées et documents alignés sur le découpage 4a / 4b

- **[DÉCISION]** Utilisateur : valide **les douze décisions D-P4-1 à D-P4-12 telles que recommandées**, et demande la mise à jour de `ROADMAP.md`, `PERFORMANCE.md` et `NETWORK_DESIGN.md` pour refléter ces choix et le découpage 4a / 4b, **sans écrire de code**.
- **[FAIT] `PHASE4_PREPARATION.md` → version 3** : statut passé à **[DÉCISION]**, convention `j-h` ajoutée, §5 marqué « adoptées », **§6 bis** ajouté (P4a-00 à P4a-05 ≈ 6,25 j-h ; P4b-01 à P4b-07 ≈ 11 j-h, réductible à 6–8 selon mesures), §6 précisé comme inventaire de référence, §12 transformé en tableau des décisions prises et de leur phase d'application.
- **[FAIT] `ROADMAP.md`** (section Phase 4) : bloc daté de décision ; livrables et critères d'acceptation annotés **(4a)** / **(4b)** ; « 8 ordres » devient **6 ordres joueur + `manger`/`fuir` autonomes** (D-P4-4) ; `NEAR`, budget 16 compagnons et multi 2 clients déplacés en **4b** ; tests scindés.
- **[FAIT] `PERFORMANCE.md`** : §2 — budget explicité (**2 000 µs plafond dur / 500 µs moyenne visée**, D-P4-11) ; §3 — scheduler budgété livré en **4b**, 4a = ordonnanceur simplifié sans les garanties du §3.2 ; §4 — LOD `NEAR` en **4b**, 4a = `FULL` + `DORMANT`.
- **[FAIT] `NETWORK_DESIGN.md`** : §3 — 4a n'implémente que `CompanionCommand` (0x01) et `Ack` (0x14), le reste en 4b ; §8 — **aucun `protocolVersion` explicite** (D-P4-8) ; §10 question 1 marquée tranchée.
- **[FAIT]** Aucun fichier de `src/`, aucune dépendance, aucune configuration modifiés ; aucun test exécuté (documentation seule).
- **[FAIT] Limite** : `ARCHITECTURE.md` §9 (`tickBudgetMicros = 2000`, §10.2 « dépendance runtime ») n'a **pas** été modifié : la valeur reste compatible avec D-P4-11 (plafond), mais la distinction plafond/cible n'y figure pas encore. À aligner lors d'une prochaine passe documentaire.
- **[FAIT] Git** : branche `master`, HEAD `7dcc16a`, arbre **non propre** (`PHASE4_PREPARATION.md` non suivi ; `ROADMAP.md`, `PERFORMANCE.md`, `NETWORK_DESIGN.md`, `RAPPORT.md`, `CURRENT_STATE.md` modifiés). **Aucun commit ni push** — non demandés. État distant au dernier push connu : `7dcc16a` ; tout changement ultérieur reste **[INCONNU]**.

## Addendum A36 — 2026-12-03 — Plan de Phase 4 détaillé (version 2)

- **[DÉCISION]** Utilisateur : refaire le plan de Phase 4 en détaillant davantage, pour voir **tout** ce qu'il y a à faire. Toujours **sans écrire de code**.
- **[FAIT] `PHASE4_PREPARATION.md` réécrit (version 2)** — même date, document de planification (non immuable, contrairement aux entrées du rapport) :
  - **definition of done** en 7 affirmations vérifiables ;
  - **inventaire de 106 items** répartis en 11 domaines : A environnement (3), B réseau (13), C état/synchronisation (8), D `CompanionScheduler` (11), E `IntentDirector` (10), F exécuteur et tâches (14), G pathfinding (8), H ordres/GUI/clavier (12), I administration et diagnostic (7), J tests (11), K documentation (6) ;
  - **architecture détaillée** : arborescence de packages prévue (`network`, `runtime`, `ai.scheduler`, `ai.intent`, `ai.behavior`, `ai.path`, `client.gui`, `client.input`, `client.state`), cycle d'une décision en 8 étapes et cycle d'un ordre en 9 étapes ;
  - **12 tickets détaillés** (P4-00 à P4-11) avec sous-tâches, dépendances, preuves et coût ; total **≈ 17 j**, majoré à **≈ 20 j** avec 20 % d'aléas **[HYPOTHÈSE]** ;
  - **critères V4-01 à V4-11** avec procédure exacte et preuve attendue ;
  - risques, questions techniques, ce que la phase ne prouvera pas, décisions demandées.
- **[FAIT]** Les **12 décisions D-P4-1 à D-P4-12** sont inchangées dans leur fond ; la version 2 ajoute leur conséquence concrète (« si A, alors… »). Deux contradictions restent signalées et non tranchées : budget 2 000 µs vs 0,5 ms/tick (D-P4-11) et 8 ordres dont `fuir`/`manger` (D-P4-4).
- **[FAIT]** Aucun fichier de `src/`, aucune dépendance, aucune configuration modifiés ; aucun test lancé (documentation seule).
- **[FAIT] Git** : branche `master`, HEAD `7dcc16a`, arbre **non propre** (`PHASE4_PREPARATION.md` non suivi ; `RAPPORT.md`, `CURRENT_STATE.md` modifiés). **Aucun commit ni push** — non demandés. État distant au dernier push connu : `7dcc16a` ; tout changement ultérieur reste **[INCONNU]**.

## Addendum A35 — 2026-12-03 — Dépendance GeckoLib vérifiée par FML ; plan de Phase 4 rédigé

- **[DÉCISION]** Utilisateur : lancer `runClient` pour vérifier que FML charge le mod avec `required-after:geckolib3`, puis rédiger le plan de Phase 4 avec les décisions à trancher, **sans écrire de code**.
- **[FAIT] `runClient`** (14:48, jar du commit `7dcc16a`) :
  - `geckolib3` → `(GeckoLib 3.0.40)` listé dans les mods chargés ;
  - journal du mod : `I am MiyabiCompanions at version 7dcc16a` ;
  - **`Forge Mod Loader has successfully loaded 5 mods`** à 14:48:51 ;
  - **aucune** ligne `Missing mods`, `Missing Mods` ou `Exception` dans `run/client/logs/latest.log` ni `fml-client-latest.log`.
- **[FAIT] Portée de la preuve** : FML construit son graphe de dépendances avant `preInit` et **aurait refusé** le chargement avec `Missing Mods: geckolib3` si le modid n'avait pas été résolu ; le chargement complet prouve donc la résolution. Cela ne prouve **pas** l'ordre effectif d'initialisation (non journalisé en clair) ni le comportement en multijoueur.
- **[FAIT]** Le client a été **arrêté** par l'outil de processus après vérification : aucune session de jeu laissée ouverte.
- **[FAIT] `PHASE4_PREPARATION.md` créé** — plan complet, **aucun code** : but, 8 livrables, hors périmètre, architecture cible, **12 décisions D-P4-1 à D-P4-12** (options, recommandation, ticket bloqué), **12 tickets P4-00 à P4-11** (contenu, dépendances, preuves, coût), jalons J1–J4, **critères V4-01 à V4-11**, risques et questions ouvertes. Total indicatif ≈ **16,5 jours** **[HYPOTHÈSE]**, hors attente de décisions.
- **[FAIT] Contradictions signalées dans le plan** : (a) `PERFORMANCE.md` §2 vise ≤ 0,5 ms/tick alors que `ARCHITECTURE.md` §9 propose `tickBudgetMicros = 2000` (2 ms) → **D-P4-11** ; (b) `ROADMAP.md` annonce **8 ordres** joueur, dont `fuir` et `manger` qui ne sont pas des ordres crédibles → **D-P4-4**. Aucune n'a été tranchée.
- **[FAIT]** Aucune dépendance, aucun fichier de `src/`, aucune configuration, aucun paquet réseau modifiés par cette intervention.
- **[FAIT] Git** : branche `master`, HEAD `7dcc16a`, arbre **non propre** (`PHASE4_PREPARATION.md` non suivi ; `RAPPORT.md` et `CURRENT_STATE.md` modifiés). **Aucun commit ni push** : la demande ne les autorisait pas. État distant au dernier push connu : `7dcc16a` sur `origin/master` ; tout changement ultérieur reste **[INCONNU]**.

## Addendum A34 — 2026-12-03 — GeckoLib déclaré obligatoire, distribution `dist/` et procédure d'installation

- **[DÉCISION]** Utilisateur : déclarer GeckoLib comme dépendance obligatoire dans `@Mod`, déposer le jar et son sha256 dans `dist/` avec la procédure d'installation client/serveur, puis commit, push et merge dans « main ».
- **[FAIT] `MiyabiCompanions.java`** : ajout de `dependencies = "required-after:geckolib3"` à l'annotation `@Mod`, avec un commentaire expliquant la conséquence (refus explicite de FML au lieu d'un `NoClassDefFoundError` au chargement de `EntityCompanion`). Aucun autre changement dans le fichier.
- **[FAIT] modid vérifié** : `mcmod.info` du jar GeckoLib — `modid = geckolib3`, version interne `v3.0.0-master.25+9af9be15e0`, licence MIT.
- **[FAIT] Déclaration vérifiée dans le binaire** : `javap -v` sur le `MiyabiCompanions.class` **extrait du jar produit** donne `#13 = Utf8 dependencies` et `#14 = Utf8 required-after:geckolib3`, rattachés à `Lcpw/mods/fml/common/Mod;`. La chaîne est donc bien dans l'annotation effectivement publiée.
- **[FAIT] `dist/`** :
  - `geckolib-unofficial-1.7.10-1.0.4.jar` — **4 238 778 o**, sha1 `49df2514bc0a58f4e8781d7484730d38615d67ae` (identique au jar validé par le spike), sha256 `36d9d0471bfb55271f0d6649b586fe99608dad61261fac4065c008276021fe23` ;
  - `miyabicompanions-1b07957.jar` — **131 656 o**, sha1 `b686ad2ad088a65d5dacd1c39a2f1774ee1ee58c`, sha256 `1c1f65e46a1c3ba23ce30dcdf6ab0547078e76fd786319dc842480562a718263`, 90 entrées ;
  - un fichier `.sha256` par jar, au format `sha256sum -c` ;
  - **`dist/INSTALLATION.md`** : cible, table des deux jars et de leurs empreintes, procédures client et serveur, vérification d'intégrité, symptômes/causes, règle de mise à jour, notes (GeckoLib non embarqué, `p3-10` obsolète, licence).
- **[FAIT]** L'ancien `miyabicompanions-p3-10.jar` (127 448 o) est **conservé** dans `dist/` mais explicitement marqué **obsolète** dans `INSTALLATION.md` : il est antérieur à l'intégration GeckoLib.
- **[FAIT] Build** : `./gradlew build --offline` après modification → **`BUILD SUCCESSFUL in 56s`**, 27 tâches, `:spotlessCheck`, `:checkstyle*`, `:test` (180 tests) et `:assemble` verts.
- **[FAIT] Non vérifié** : l'effet réel de `required-after:geckolib3` au chargement par FML (aucun `runClient` ni `runServer` lancé pour ce changement) ; le jar `dist/` n'a **pas** été installé dans l'instance Prism ni sur le serveur 25565. La preuve est statique (bytecode + `mcmod.info`), pas comportementale.
- **[FAIT] Contradiction signalée** : le dépôt **n'a pas de branche `main`** — branches locales et distantes : `master` (HEAD distant), `chore/review-tooling`, `feat/phase1-entity-lang`, `pre-alpha/phase2-2026-11-30`, toutes déjà fusionnées dans `master`. Le « merge avec main » demandé est donc interprété comme **master**, branche par défaut du dépôt ; aucune branche `main` n'a été créée.
- **[FAIT] Git** : commit **`3c7c483`** (« Intègre GeckoLib comme dépendance obligatoire et prépare la distribution », 75 fichiers, +9 231 / −867) poussé sur `origin/master` — `1b07957..3c7c483 master -> master`, code de sortie **0**. Aucune branche `main` n'existe : les quatre branches (`master`, `chore/review-tooling`, `feat/phase1-entity-lang`, `pre-alpha/phase2-2026-11-30`) étaient **déjà fusionnées** dans `master`, il n'y avait donc rien à fusionner. **État distant au moment du push** : à jour ; aucun `fetch` postérieur, donc l'état distant ultérieur reste **[INCONNU]**. Aucun `reset`, `rebase`, `force` ni nettoyage destructif.

## Addendum A33 — 2026-12-03 — Rendu placeholder vérifié en `runClient` ; `spotlessApply` et `build` verts

- **[DÉCISION]** Utilisateur : lancer `runClient` pour vérifier le rendu du compagnon avec le modèle placeholder (face, ombre, `idle`/`walk`), puis corriger le formatage `spotless` pour que `./gradlew build` passe au vert.
- **[FAIT] Formatage** : `./gradlew spotlessApply --offline` → code de sortie **0**. Les deux fichiers signalés en A32 (`CommandMessages.java`, `LongRunSimulationTest.java`) sont désormais conformes ; aucune autre modification.
- **[FAIT] Build** : `./gradlew build --offline` → **`BUILD SUCCESSFUL in 1m 2s`**, 27 tâches (10 exécutées) ; `:spotlessCheck`, `:checkstyleMain`, `:checkstyleTest`, `:test` et `:assemble` passent. Les **180 tests** sont rejoués dans ce build : le reformatage n'a rien cassé.
- **[FAIT] Jar** : `build/libs/miyabicompanions-1b07957-master+1b079575e0-dirty.jar`, **131 620 o**, sha1 **`ea366a958ae08e363ae00f451cece5c1014c99c5`**. Il perd **10 octets** par rapport à A32 (`55eb4e9a…`, 131 630 o) : les `LineNumberTable` des `.class` se décalent au reformatage ; aucune sémantique modifiée, ce que confirment les tests.
- **[FAIT] `runClient`** : lancé à **14:20** sur `run/client`, **5 mods** (`FML`, `Forge`, `Minecraft`, `Miyabi Companions`, `GeckoLib`), ressources rechargées, `OpenAL initialized` ; monde **« New World »** chargé à 14:22:50 ; deux `/summon` réussis (`Object successfully summoned`, 14:25:13 et 14:25:26) ; **aucune** `Exception` ni `Caused by` dans `run/client/logs/latest.log` jusqu'à 14:26:46.
- **[FAIT] Observations utilisateur** (rapport direct, **aucune capture d'écran**) :
  - **`idle`** : « il bouge légèrement comme s'il respirait » → le JSON d'animation est lu et joué sur le vrai `EntityCompanion` ;
  - **visage** : du **bon côté**, les yeux suivent le regard → la convention −Z de Bedrock/Blockbench est correcte, aucune rotation corrective n'est nécessaire ;
  - **ombre** : visible sous le compagnon (cercle sombre) ;
  - **`walk`** : les jambes balancent au déplacement (poussée ou coup) puis retour au calme → contrôleur `movement` et fondu de 4 ticks fonctionnels.
- **[CORRECTION d'A32]** L'**[HYPOTHÈSE]** d'A32 — « `GeoEntityRenderer` ne dessine pas d'ombre, `shadowSize` pourrait être sans effet » — est **infirmée par l'observation**. Le `doRender` de GeckoLib n'appelle ni `RendererLivingEntity.doRender` ni aucune méthode d'ombre (vérifié par `javap`) : le **chemin exact** qui produit l'ombre reste **[INCONNU]**. Aucune action nécessaire : le résultat attendu est là.
- **[FAIT]** Aucun fichier de `src/main` modifié par la vérification elle-même (seul `spotlessApply` a reformaté deux fichiers) ; aucune dépendance, aucune version, aucun changement d'architecture.
- **[FAIT] Non vérifié** : rendu dans **GTNH 2.9.2** (client de dev à 5 mods seulement) ; coût de rendu ; comportement sur un serveur dédié avec un joueur réel ; export Blockbench sur le vrai modèle.
- **[FAIT] Git** : branche `master`, HEAD `1b07957`, arbre non propre ; aucun commit, staging, push, fetch, pull, merge, rebase ou tag ; état distant **[INCONNU]**.

## Addendum A32 — 2026-12-03 — Rendu GeckoLib branché avec un modèle placeholder

- **[DÉCISION]** Utilisateur : le modèle Blockbench n'est pas terminé ; **on utilise en attendant un modèle placeholder** rendu par GeckoLib. La cible reste le modèle définitif : il suffira de remplacer les fichiers d'assets.
- **[FAIT] Assets créés** (aucun n'existait) :
  - `src/main/resources/assets/miyabicompanions/geo/entity/companion.geo.json` — Bedrock `1.12.0`, 7 os (`root`, `body`, `head`, `arm_left`/`arm_right`, `leg_left`/`leg_right`), 6 cubes, **mêmes UV que l'ancien `ModelBase`** (texture 64 × 32) et `mirror` sur les membres gauches ;
  - `src/main/resources/assets/miyabicompanions/animations/entity/companion.animation.json` — Bedrock `1.8.0`, `idle` (4 s : respiration + balancement des bras) et `walk` (1 s : opposition bras/jambes) ;
  - texture **inchangée** : `src/main/resources/assets/miyabicompanions/textures/entity/companion.png` (64 × 32, 225 o).
- **[FAIT] `EntityCompanion` (code commun)** : `implements IAnimatable`, champ `AnimationFactory`, un contrôleur `movement` (transition 4 ticks) qui joue `walk` si `AnimationEvent.isMoving()`, sinon `idle`. Aucun import client, conformément à AGENTS §6.
- **[FAIT] `ModelCompanion` (client)** : `extends AnimatedGeoModel<EntityCompanion>`, trois `ResourceLocation` vers les assets ci-dessus, et suivi du regard de l'os `head` dans `setLivingAnimations` (après `super`, donc non écrasé par le tick ; `netHeadYaw`/`headPitch` convertis en radians, unité de `GeoBone`). L'os `head` n'est volontairement pas animé dans le JSON.
- **[FAIT] `RenderCompanion` (client)** : `extends GeoEntityRenderer<EntityCompanion>` ; `shadowSize = 0,35` ; **échelle 0,75 appliquée dans `renderEarly`** via le `GlStateManager` du paquet interne `net.geckominecraft`, car `GeoEntityRenderer` redéfinit `doRender` et **n'appelle pas `preRenderCallback`** (vérifié par `javap`). Hitbox inchangée : 0,5 × 0,9375.
- **[FAIT] `dependencies.gradle`** : `devOnlyNonPublishable` inchangé ; ajout de `testImplementation(rfg.deobf(...))` **du même artefact** (pas une nouvelle dépendance), car `:compileTestJava` échouait : `cannot access IAnimatable — class file for software.bernie.geckolib3.core.IAnimatable not found` (`CompanionLifecycleStateTest` instancie `EntityCompanion`).
- **[FAIT] Vérifications** : `python -m json.tool` OK sur les deux JSON ; `./gradlew compileJava` → `BUILD SUCCESSFUL` ; `./gradlew test --offline` → **180 tests, 0 échec, 0 erreur, 0 ignoré** ; `./gradlew assemble` → `BUILD SUCCESSFUL`, jar `miyabicompanions-1b07957-master+1b079575e0-dirty.jar`, **131 630 o**, sha1 **`55eb4e9a74c405ec35dcfad41cf6f96ed9f1cffe`**, 90 entrées, les trois assets présents, **0 classe `software/bernie`** embarquée.
- **[FAIT] `spotlessCheck`** : les deux fichiers modifiés cette fois sont conformes. **Restent deux violations préexistantes**, hors périmètre et non corrigées : `src/main/java/com/miyabi/companions/command/CommandMessages.java` et `src/test/java/com/miyabi/companions/sim/LongRunSimulationTest.java` (formatage seul, aucune sémantique). `./gradlew build` reste donc rouge tant que `spotlessApply` n'a pas été passé sur ces deux fichiers.
- **[FAIT] Non vérifié** : `runClient` **n'a pas été lancé** ; le modèle n'a **pas** été vu en jeu, `idle`/`walk` **pas** observées, la direction du regard **pas** confirmée visuellement.
- **[HYPOTHÈSE]** Le modèle regarde vers **-Z** (convention Bedrock/Blockbench, identique au modèle Java) : la face de la texture doit apparaître côté regard. Si elle se retrouve dans le dos, une seule valeur à changer (rotation de `root` à 180°).
- **[HYPOTHÈSE]** `GeoEntityRenderer` ne dessine pas d'ombre (`renderShadow` absent de son `doRender`) : `shadowSize` est renseigné, mais l'ombre au sol pourrait avoir disparu par rapport à l'ancien rendu.
- **[FAIT]** Aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche ; branche `master`, HEAD `1b07957`, arbre non propre ; état distant **[INCONNU]**.

## Addendum A31 — 2026-12-03 — Procédure d'export Blockbench → GeckoLib 1.7.10

- **[FAIT] Nouveau document `BLOCKBENCH_EXPORT.md`** (10 sections) : formats de fichier, chemins d'assets, texture, nommage des os, squelette de branchement code, vérification en `runClient`, symptômes/causes, configuration Blockbench. **Aucun modèle créé, aucun fichier Java ajouté.**
- **[FAIT] Signatures vérifiées par `javap`** sur le jar 1.0.4 : `AnimatedGeoModel<T extends IAnimatable> extends GeoModelProvider<T>` (méthodes abstraites `getModelLocation(T)`, `getTextureLocation(T)`), `IAnimatableModelProvider<E>.getAnimationFileLocation(E)`, renderer `software.bernie.geckolib3.renderers.geo.GeoEntityRenderer`, `AnimationData.addAnimationController(AnimationController)`, `AnimationBuilder.addAnimation(String, Boolean)`.
- **[FAIT] Formats confirmés** : géométrie `format_version` **1.12.0** (`minecraft:geometry` → `description` + `bones`), animations **1.8.0** (`animations` → clés de temps en secondes, `loop`). Ces deux versions sont celles écrites par Blockbench et celles qui ont rendu au spike (A25).
- **[FAIT] Chemins validés au spike** : `assets/miyabicompanions/geo/…`, `…/animations/…`, `…/textures/entity/…`. Les sous-dossiers `geo/entity/` sont marqués **[HYPOTHÈSE]** : GeckoLib 3 utilise le chemin renvoyé par `getModelLocation`, pas une convention de dossier.
- **[HYPOTHÈSE]** Hotswap par **F3+T** après correction d'un modèle (annoncé par 1.0.4, non testé au spike).
- **[FAIT] Contradiction documentaire signalée** : `TOOLS.md` §2.1 affirmait encore « GeckoLib écarté, animations à écrire à la main ». Ce texte date du 28 novembre ; il a reçu un encadré daté renvoyant vers `BLOCKBENCH_EXPORT.md`, **sans réécriture du passage d'origine**.
- **[FAIT] Git** : branche `master`, HEAD `1b07957`, arbre non propre ; `BLOCKBENCH_EXPORT.md` non suivi, `TOOLS.md` et `RAPPORT.md` modifiés. Aucun commit, staging, push, fetch, pull, merge, rebase ou tag ; état distant **[INCONNU]**.

## Addendum A30 — 2026-12-03 — Preuve de compilation contre l'API GeckoLib, runClient de dev, arrêt du serveur 25565

- **[FAIT] Sonde temporaire** : `src/main/java/com/miyabi/companions/debug/GeckoLibProbe.java` créée, important `IAnimatable`, `AnimationBuilder`, `AnimationController`, `AnimationData` et instanciant `new AnimationBuilder().addAnimation("idle", true)`.
- **[FAIT] Compilation** : `./gradlew compileJava` → **BUILD SUCCESSFUL in 12s**, EXIT=0, tâche `:compileJava` **réellement exécutée** (pas UP-TO-DATE), classe `build/classes/java/main/com/miyabi/companions/debug/GeckoLibProbe.class` produite. L'API GeckoLib est donc **résolue et compilable depuis le code de Miyabi** — la réserve de A29 sur le classpath est levée.
- **[FAIT] Sonde supprimée** : fichier et paquet `debug/` retirés, `./gradlew assemble` → BUILD SUCCESSFUL, aucune classe `Probe` restante dans `build/classes`, et jar produit `miyabicompanions-1b07957-master+1b079575e0-dirty.jar` de sha1 **`29a9c2a181945d6ad0424d4e43bfe45cc8ad30eb`** — **identique** à l'état sans sonde : aucun résidu livré.
- **[FAIT] `./gradlew runClient`** (client de dev, Java 8, 01:12:48 → 01:13) : démarrage complet jusqu'au menu principal (`Sound engine started`), `miyabicompanions` initialisé (`Hello World`, version `1b07957-master+1b079575e0-dirty`), `geckolib3` présent dans la liste de mods de FML, et **`run/client/config/geckolib3.cfg` créé à 01:13** — preuve que le `preInit` de GeckoLib s'exécute réellement dans l'environnement de dev, donc que la dépendance Gradle est sur le classpath d'exécution.
- **[FAIT] Client de dev arrêté** après vérification des logs : `process_stop` n'a terminé que le shell `gradlew` ; les deux JVM enfants ont ensuite été arrêtées (PID 16900 = client FML, PID 14612 = wrapper), vérifié par `Get-CimInstance Win32_Process`. Aucun crash, aucune `Exception` fatale dans `/tmp/runclient.log`. Les daemons Gradle sont laissés en place.
- **[FAIT] Serveur principal arrêté** (demande utilisateur) : PID 18980 sur le port 25565. `taskkill /PID` (non forcé) a envoyé un signal de fin resté sans effet après ~65 s (JVM console, aucun handler) ; `taskkill /F /PID 18980` a terminé le processus, **port 25565 libéré**. ⚠️ **Limite** : `TerminateProcess` ne déclenche pas les shutdown hooks — la sauvegarde finale du monde `world-p3-10` n'a **pas** été exécutée ; seul l'autosave périodique est garanti. Backups disponibles dans `server-t4-t6/backups*`.
- **[FAIT]** Aucun fichier Java du mod conservé, `dependencies.gradle` inchangé depuis A29.
- **[FAIT] Git** : branche `master`, HEAD `1b07957`, arbre non propre ; aucun commit, staging, push, fetch, pull, merge, rebase ou tag ; état distant **[INCONNU]**.

## Addendum A29 — 2026-12-03 — Intégration GeckoLib via CurseMaven et documentation de distribution

- **[FAIT] `dependencies.gradle`** : une ligne ajoutée, avec commentaires —
  `devOnlyNonPublishable(rfg.deobf("curse.maven:geckolib-unofficial-1-7-10-989311:7074949"))`.
  Aucun jar dans `libs/` ; `repositories.gradle` **non modifié** (vide) car GTNHGradle fournit CurseMaven via `includeWellKnownRepositories = true` (`gradle.properties`).
- **[FAIT] Résolution** : `./gradlew dependencies --configuration compileClasspath` (EXIT=0) affiche `+--- curse.maven:geckolib-unofficial-1-7-10-989311:7074949`. L'artefact est mis en cache dans `~/.gradle/caches/modules-2/files-2.1/curse.maven/geckolib-unofficial-1-7-10-989311/7074949/`.
- **[FAIT] sha1 vérifié** : `sha1sum` du jar résolu = **`49df2514bc0a58f4e8781d7484730d38615d67ae`**, taille **4 238 778 octets** — identiques au jar utilisé pendant le spike (A25). Le binaire validé et le binaire de build sont le même fichier.
- **[FAIT] Compilation** : `./gradlew assemble --console=plain` → **BUILD SUCCESSFUL in 17s**, EXIT=0 (`compileJava` et `jar` UP-TO-DATE : aucune source modifiée, seule la classe de compilation change).
- **[FAIT] Non-embarquement** : jar produit `build/libs/miyabicompanions-1b07957-master+1b079575e0-dirty.jar`, sha1 **`29a9c2a181945d6ad0424d4e43bfe45cc8ad30eb`**, 84 entrées, **0 entrée `software/bernie`**, **0 entrée `geckolib`**. Ce sha1 est **identique** à celui du jar distribué avant l'ajout de la dépendance : la modification ne change pas un octet du livrable.
- **[FAIT] `COMPATIBILITY.md`** : §2.3 (ligne GeckoLib Unofficial → spike GO), §3.4 (renvoi vers la distribution) et **nouvelle §3.5 « GeckoLib Unofficial 1.7.10 — distribution client + serveur »** : coordonnées, sha1, taille, licence MIT, origine, installation client et serveur, commande de vérification `sha1sum`, repli hors-ligne (`libs/`), preuve de non-embarquement, interdits (ne pas modifier le pack GTNH, ne pas republier).
- **[NON VÉRIFIÉ]** : aucun code de `src/main` n'importe encore GeckoLib — la compilation ne prouve donc pas que le vrai code utilisera l'API du jar (le spike l'a prouvé dans un projet séparé, A25). `./gradlew test` **n'a pas été relancé** : le jar produit est bit-identique à celui du build précédent (même sha1), aucune classe n'a changé.
- **[HYPOTHÈSE]** Le build dépend désormais du réseau pour résoudre la dépendance (CurseMaven). Non testé hors ligne ; repli documenté en `COMPATIBILITY.md` §3.5.
- **[FAIT] Git** : branche `master`, HEAD `1b07957`, arbre non propre ; `dependencies.gradle` et `COMPATIBILITY.md` modifiés par cette intervention. Aucun commit, staging, push, fetch, pull, merge, rebase ou tag ; état distant **[INCONNU]**.

## Addendum A28 — 2026-12-03 — P3-DEC-01 : plafond 130 FPS tenu avec 16 entités

- **[FAIT]** Précision utilisateur : avec **vsync activé et max framerate à 130**, le client restait à **130 FPS stables** avec les 16 entités GeckoLib rendues. Complément de A27, qui avait établi que 130 et 242 n'étaient pas comparables.
- **[FAIT] Interprétation** : un plafond tenu en permanence signifie que le client ne descend **jamais** sous 130 FPS, soit une frame **≤ 7,7 ms** ; en illimité il atteint **242 FPS** (≈ 4,1 ms). Aucune chute perceptible n'a donc été observée dans la scène de test.
- **[FAIT] Critère go « aucune régression visible » satisfait** au sens de l'expérience utilisateur : le plafond n'est jamais abandonné. Le **coût marginal exact** du rendu GeckoLib reste **[INCONNU]** (pas de mesure à 0 entité dans les mêmes réglages) — ce n'est pas bloquant, la cible chiffrée « ≤ 1 ms pour 16 compagnons » étant prévue en Phase 9 sur le vrai modèle.
- **[FAIT] Documentation** : `P3_DEC_01_DECISION.md` §6.3 (ligne performance avec les deux réglages) et §6.4 (critère passé à « OK (plafond tenu) — coût marginal non chiffré », conclusion à trois réserves reformulée) ; `CURRENT_STATE.md`.
- **[FAIT]** Aucun commit, staging, push, fetch, merge ou rebase ; branche `master`, HEAD `1b07957`, arbre non propre ; état distant **[INCONNU]**.

## Addendum A27 — 2026-12-03 — Correction de A26 : les mesures FPS ne sont pas comparables

- **[CORRECTION]** L'utilisateur précise que la mesure de **130 FPS** avait été prise **vsync activé avec un maximum de 130 FPS**, et la mesure de **242 FPS** **vsync désactivé, FPS illimités**. Les deux chiffres ne sont donc **pas comparables**, et A26 a eu tort de les présenter comme une progression ni comme « 2 entités à 130 / 16 entités à 242 ».
- **[FAIT]** Ce qui reste vrai : avec 16 entités GeckoLib rendues, le client atteint **242 FPS illimités**, soit ≈ **4,1 ms par frame** — un budget confortable pour ce contenu.
- **[INCONNU]** Le **coût marginal** du rendu GeckoLib n'est pas chiffré : aucune mesure n'a été faite à conditions égales (même réglage vsync/limite, scène sans entité puis avec 16). Un delta reste à mesurer pour satisfaire pleinement le critère « aucune régression de performance ».
- **[FAIT] Documentation corrigée** : `P3_DEC_01_DECISION.md` §6.3 et §6.4 — la ligne performance passe de « OK » à **« Partiel — GO avec réserve »**, et la conclusion porte désormais **trois** réserves (export Blockbench non exercé, distribution à documenter, coût de rendu non chiffré). Le **verdict GO** est maintenu : aucun des critères n'est invalidé, mais la performance est un go **sous réserve de mesure**.
- **[PROPOSITION]** Mesure propre : serveur de spike relancé, entités tuées, client en **vsync off / illimité**, relever les FPS **sans entité** puis **avec 16**, et consigner le delta.
- **[FAIT]** Aucun commit, staging, push, fetch, merge ou rebase ; branche `master`, HEAD `1b07957`, arbre non propre ; état distant **[INCONNU]**.

## Addendum A26 — 2026-12-03 — P3-DEC-01 : spike GO (animation et performance confirmées)

- **[FAIT]** Retour utilisateur en jeu : « en regardant de près la tête bouge effectivement » → **animation `idle` confirmée** (rotation de l'os `head`).
- **[FAIT] Performance** : **242 FPS** avec **16 entités** `spikegecko.spike` rendues simultanément (référence antérieure : 130 FPS avec 2 entités, mesure prise pendant une phase de chargement). Aucune régression visible ; critère go du §10.5 satisfait.
- **[FAIT] Verdict P3-DEC-01 : GO** — consigné dans `P3_DEC_01_DECISION.md` §6.4, avec le tableau des six critères : serveur OK, rendu OK, animation OK, performance OK, licence OK, fallback OK ; **une réserve** : la chaîne d'export Blockbench n'a pas été exercée (les JSON ont été écrits à la main dans les formats Blockbench).
- **[FAIT] Documentation** : `RISKS.md` R-40 passe à **couvert** ; `ROADMAP.md` (point de décision Phase 4 et bloc d'état Phase 3) ; `CURRENT_STATE.md`.
- **[FAIT] Ce que le spike n'a pas fait** : aucun ajout à `dependencies.gradle` du projet Miyabi, aucune modification de `src/main` hors du projet jetable. L'intégration au projet (dépendance, distribution client + serveur, procédure d'export) reste **à autoriser**.
- **[FAIT]** Serveur de spike arrêté proprement après le test ; serveur principal (25565) intact.
- **[FAIT]** Aucun commit, staging, push, fetch, pull, merge ou rebase ; branche `master`, HEAD `1b07957`, arbre non propre ; état distant **[INCONNU]**.

## Addendum A25 — 2026-12-03 — Spike P3-DEC-01 : rendu GeckoLib confirmé en jeu

- **[FAIT]** Test sur le serveur de spike (25567), client GTNH 2.9.2 de l'utilisateur. Deux entités `spikegecko.spike` invoquées en (2, 71, 0) : `Object successfully summoned` à 00:44:00 et 00:46:09.
- **[FAIT] Mods chargés côté client** : `config/geckolib3.cfg` créé par GeckoLib dans l'instance ; connexion acceptée par un serveur qui exige `spikegecko` (FML 1.7.10 refuse un client sans le mod).
- **[FAIT] Modèle rendu** : captures d'écran fournies par l'utilisateur — corps et tête visibles, texture appliquée (damier rouge/beige), hitbox en F3+B, **plaque de nom « Spike »** et ligne WAILA « Spike GeckoLib ». La géométrie à deux os (`body`, `head`) est donc interprétée correctement par GeckoLib 1.7.10.
- **[FAIT] Incidents sans rapport** : le joueur a été tué par un `Giant Zombie` à 00:43:06 (monde en Easy, mobs GTNH) ; l'instance a été mise en créative et le joueur opéré (`Opped Dreeper160`, 00:43:29) pour permettre les tests.
- **[HYPOTHÈSE] Animation `idle`** : non vérifiée — une capture fixe ne prouve pas une rotation de la tête. À confirmer visuellement ou par deux captures à des instants différents.
- **[INCONNU] Performance 16 entités** : non mesurée, alors que le critère go du §10.5 de `PHASE3_PREPARATION.md` l'exige.
- **[FAIT]** Aucun fichier du dépôt modifié hormis la documentation (`P3_DEC_01_DECISION.md` §6.3, `RAPPORT.md`). Serveur principal (25565) intact.
- **[FAIT]** Aucun commit, staging, push, fetch, merge ou rebase ; branche `master`, HEAD `1b07957`, arbre non propre ; état distant **[INCONNU]**.

## Addendum A24 — 2026-12-03 — .gitignore, étape 3 préparée (mod jetable hors dépôt), GeckoLib installé côté client

- **[AUTORISATION]** Utilisateur : ajouter `p3-dec-01-spike/` au `.gitignore`, préparer l'étape 3 (projet Gradle jetable **hors dépôt**, entité minimale, modèle Blockbench 2 os, animation idle, sans toucher au projet Miyabi), et installer GeckoLib dans son instance Prism.
- **[FAIT] `.gitignore`** : entrée `p3-dec-01-spike/` ajoutée ; `git status` ne montre plus ce répertoire (810 Mo).
- **[FAIT] Instance Prism** : GeckoLib copié dans `…/instances/GT New Horizons 2.9.2/.minecraft/mods/geckolib-unofficial-1.7.10-1.0.4.jar` (sha1 `49df2514…`, 4 238 778 o) — l'instance contenait 247 fichiers dans `mods/` avant ajout. **Aucun autre fichier de l'instance modifié.**
- **[FAIT] Projet jetable** : `C:/Users/Ulrich/Documents/Projet par défaut/p3-dec-01-spike-mod`, **hors du dépôt** — conventions GTNH copiées (`build.gradle.kts`, `settings.gradle.kts`, `repositories.gradle`, `gradle.properties` adapté : modid `spikegecko`, modGroup `com.miyabi.spike`), GeckoLib locale en `devOnlyNonPublishable(rfg.deobf(...))`. **Aucun fichier du projet Miyabi modifié** pour cette étape.
- **[FAIT] Code du spike** : `SpikeMod`, `SpikeEntity extends EntityMob implements IAnimatable` (AnimationFactory + AnimationController, `idle` en boucle, transition 2 ticks), `SpikeModel extends AnimatedGeoModel`, `SpikeRenderer extends GeoEntityRenderer`, `ClientProxy`/`CommonProxy`. API vérifiée par `javap` sur le jar GeckoLib (pas de `GeoEntity` dans ce port 1.7.10).
- **[FAIT] Ressources** : `geo/spike.geo.json` (os `body` + `head`), `animations/spike.animation.json` (`idle` 2 s, tête 0°→15°→0°), texture PNG 64×64 générée par script local sans dépendance, `mcmod.info`, `lang/en_US.lang`.
- **[FAIT] Build** : `./gradlew assemble -x spotlessCheck -x checkstyleMain` → **BUILD SUCCESSFUL in 2m 47s** ; jar `spikegecko-NO-GIT-TAG-SET.jar` **8 470 o**, 25 entrées (classes `SpikeMod`, `SpikeEntity`, `SpikeModel`, `SpikeRenderer`, proxies, `Tags` + assets `geo`, `animations`, `textures`, `lang`, `mcmod.info`).
- **[FAIT] Installation** : jar copié dans `p3-dec-01-spike/server/mods/spikegecko.jar` et dans l'instance Prism `mods/spikegecko.jar`, sha1 **`3184d8c2…`** identique des deux côtés.
- **[INCONNU] Test visuel non exécuté** : il faut lancer le client GTNH, charger un monde et `/summon spikegecko.spike`. **Aucune preuve de rendu n'est revendiquée.**
- **[FAIT]** Aucun commit, staging, push, fetch, pull, merge ou rebase ; branche `master`, HEAD `1b07957`, arbre non propre ; état distant **[INCONNU]**.

## Addendum A23 — 2026-12-02/03 — COMPATIBILITY.md et spike P3-DEC-01 étape 1 : GO serveur

- **[AUTORISATION]** Utilisateur : mettre `COMPATIBILITY.md` à jour (GeckoLib officiel rejeté / Unofficial retenu sous réserve de spike) puis lancer l'étape 1 du spike.
- **[FAIT] `COMPATIBILITY.md`** : §2.3 distingue désormais **GeckoLib (officiel) — Rejeté** et **GeckoLib Unofficial 1.7.10 — retenu sous réserve du spike** (1.0.4, 6 oct. 2025, MIT, client + serveur, 4 238 778 o, absent de GTNH 2.9.2, serveur vérifié, client non testé) ; §3.4 corrigé en conséquence.
- **[FAIT] Jar** : `geckolib-unofficial-1.7.10-1.0.4.jar`, **4 238 778 o**, sha1 **`49df2514bc0a58f4e8781d7484730d38615d67ae`**, récupéré depuis le CDN CurseForge (Modrinth n'héberge que 1.0.3). `mcmod.info` : modid `geckolib3`, version `v3.0.0-master.25+9af9be15e0` ; **aucun mixin**, un Access Transformer `META-INF/geckolib_at.cfg` (2 règles).
- **[FAIT] Dispositif** : copie jetable `p3-dec-01-spike/server` (735 Mo, mods + config + libraries, **hors** `world*`, `logs`, `backups`), monde neuf `world-spike`, **port 25567**, 4 Go de tas, `eula.txt` copié depuis le serveur existant (pas de nouvelle acceptation). Le serveur principal (port 25565, PID 18980) n'a **pas** été arrêté ni modifié ; son `mods/` ne contient toujours pas GeckoLib.
- **[FAIT] Chargement** : FML identifie **297 mods** contre **296** sur le serveur principal ; `Identified a mod of type ... (software.bernie.example.GeckoLibMod)`, `Located mcmod.info`, `Enabling mod geckolib3`, Access Transformer appliqué (2 règles), `geckolib3` présent dans la liste `LoadedMods` de GTNHMixins.
- **[FAIT] Absence de conflit** : zéro erreur ou avertissement rattaché à `geckolib3` ; aucune trace de mixin GeckoLib. Les avertissements `mixin` observés (`RenderBlocks`, `Minecraft`, `TextureAtlasSprite`) sont **préexistants** et normaux côté serveur (classes client). L'avertissement `org.joml-joml-1.10.8.jar failed to read` est lui aussi présent sur le serveur principal (témoin vérifié).
- **[FAIT] Démarrage** : **`Done (43.819s)!`** à **00:04:52**, port 25567 en écoute. Arrêt propre à 00:05:48 (`Stopping server`, `Saving worlds`), port libéré.
- **[FAIT] Verdict étape 1** : **GO** — consigné dans `P3_DEC_01_DECISION.md` §6.1. **Ce qui n'est pas prouvé** : rendu client, lecture d'animation, coût par frame, conflits côté client.
- **[FAIT]** Aucune dépendance ajoutée au projet, `dependencies.gradle` intact, aucun fichier de `src/main` modifié.
- **[FAIT]** Aucun commit, staging, push, fetch, pull, merge ou rebase ; branche `master`, HEAD `1b07957`, arbre non propre ; état distant **[INCONNU]**. `p3-dec-01-spike/` (≈ 735 Mo + jar) est **non suivi** et n'est pas ignoré par Git.

## Addendum A22 — 2026-12-02 — P3-DEC-01 tranché : option A (GeckoLib Unofficial)

- **[DÉCISION]** Utilisateur : « allons-y pour A si cela semble plus efficace ». **Option A retenue** : GeckoLib Unofficial **1.0.4** devient le pipeline de modèle et d'animation visé, **sous réserve du spike go/no-go**.
- **[FAIT] Documentation** : `P3_DEC_01_DECISION.md` — statut passé à **[DÉCISION]**, §8 coché et complété par le motif et les conséquences (§8.1) ; `RISKS.md` §G.1 — R-40 passe de « ouvert » à « décision prise, verrou maintenu jusqu'au spike » ; `ROADMAP.md` — statut du point de décision Phase 4 et bloc d'état Phase 3 ; `CURRENT_STATE.md` mis à jour.
- **[FAIT] Aucune installation** : aucun jar téléchargé, aucun ajout à `dependencies.gradle`, aucun fichier de `src/main` modifié, aucun spike lancé. La décision est une intention documentée, pas une intégration.
- **[FAIT] Conséquence** : le **spike du §6** devient la prochaine étape obligatoire ; sans go, aucune ligne de Phase 4 n'est écrite et le repli automatique est **C+** (maison + convertisseur Bedrock → `AnimationClip`).
- **[FAIT] Distribution à prévoir au go** : `geckolib-unofficial-1.7.10-1.0.4.jar`, **4 238 778 o**, MIT, client **et** serveur, version épinglée par sha1.
- **[FAIT]** Aucun commit, staging, push, fetch, pull, merge ou rebase ; branche `master`, HEAD `1b07957`, arbre non propre ; état distant **[INCONNU]**.

## Addendum A21 — 2026-12-02 — STAB-02 clos, synthèse et recommandation ajustée P3-DEC-01

- **[DÉCISION]** Utilisateur : synthèse courte des trois options (coût 3 ans, risque, effort immédiat), **STAB-02 clos** dans `ROADMAP.md`, et recommandation tenant compte du fait que le modèle 3D existe déjà et que les animations restent à définir.
- **[FAIT] STAB-02 CLOS** (`ROADMAP.md` §« Tickets de stabilisation — Phase 2 ») : critère rempli — schéma 2 livré (P3-02), migration réelle **11/11** sur copie (A12), refus contrôlé d'un schéma futur sans écrasement (A15), et cinq tests de migration dans `CompanionProfileNbtTest` (`schemaOneProfileIsMigratedWithDefaultsAndPreservedFields`, `elevenProfilesSurviveSchemaOneMigration`, `migrationDoesNotOverwriteExistingSchemaTwoFields`, `syntheticMigrationFrom1To2RunsAndBumpsSchema`, `malformedProfilesListIsRejectedBeforeMigration`).
- **[FAIT] `P3_DEC_01_DECISION.md`** : nouvelle **§0 Synthèse** (effort immédiat / coût 3 ans / risque principal, avec la variante **C+**) et **§5 ter Ajustement** — le fait que Blockbench soit de toute façon dans la chaîne déplace le choix sur le **format d'animation** (Bedrock JSON vs `AnimationClip`).
- **[FAIT] Recommandation ajustée** : **A (GeckoLib Unofficial)** pour un mod privé à ~5 joueurs, sous réserve du spike ; **C+ (maison + convertisseur Bedrock→AnimationClip)** si distribution publique ou exigence zéro dépendance ; **C** si les animations restent simples. La recommandation du §5 (C) reste au dossier comme position initiale, explicitement remplacée par le §5 ter.
- **[FAIT]** Aucune dépendance, aucun téléchargement, aucun fichier de `src/main` modifié.
- **[FAIT]** Aucun commit, staging, push, fetch, pull, merge ou rebase ; branche `master`, HEAD `1b07957`, arbre non propre ; état distant **[INCONNU]**.

## Addendum A20 — 2026-12-02 — P3-11 clos, `RISKS.md` à jour, chiffrage P3-DEC-01

- **[DÉCISION]** Utilisateur : marquer P3-11 clos, mettre `RISKS.md` à jour, et chiffrer le coût de distribution et de maintenance de chaque option de `P3_DEC_01_DECISION.md`.
- **[FAIT] P3-11 clos** : `PHASE3_PREPARATION.md` §9 ligne P3-11 → « Clos le 2 déc. 2026 (A20) » ; mention dans le bloc d'état Phase 3 de `ROADMAP.md`. La documentation de fin de Phase 3 est cohérente : fiche de clôture P3-10, `RISKS.md` §G.1, `ROADMAP.md`, `CURRENT_STATE.md`.
- **[FAIT] `RISKS.md` §G.1** (nouvelle sous-section) : état à la clôture des risques R-39 à R-43 et R-30/R-31/R-32. Couverts : R-39 (migration réelle + refus contrôlé), R-41 (72 000 ticks), R-42 (aucun paquet), R-43 (table d'effets unique, saturation vérifiée). **Ouvert et bloquant : R-40** (verdict GeckoLib non rendu). Non évaluables avant les Phases 4 et 9 : R-30, R-31, R-32.
- **[FAIT] Chiffrage P3-DEC-01** (§5 bis, avec sources) : jar **4 238 778 o**, MIT, client + serveur ; version **1.0.4 du 6 octobre 2025** ; historique 1.0.1 → 1.0.4 (4 versions en 19 mois, 18 mois entre 1.0.3 et 1.0.4) ; dépôt de 68 commits, un seul mainteneur ; 185 633 téléchargements CurseForge. Coûts estimés **[HYPOTHÈSE]**, hypothèses explicites (5 joueurs, 2 mises à jour de pack/an, 1 de la bibliothèque/an).
- **[FAIT] Résultat du chiffrage** : sur trois ans, A ≈ 5–5,5 j, B ≈ 7 j, C ≈ 7,5 j. **A est plus rapide de 1 à 2 jours en année 1** ; l'option C coûte ce délai en échange de 4 Mio et 25 min d'installation par joueur en moins, d'aucune dépendance non contrôlée et d'aucun risque de conflit de mixins. La recommandation C a donc été explicitement requalifiée : elle ne repose **pas** sur le coût.
- **[FAIT]** Aucune dépendance Gradle, aucun téléchargement de jar, aucun spike, aucun fichier de `src/main` modifié.
- **[FAIT]** Aucun commit, staging, push, fetch, pull, merge ou rebase ; branche `master`, HEAD `1b07957`, arbre non propre ; état distant **[INCONNU]**.

## Addendum A19 — 2026-12-02 — R3-02 accepté, P3-10 clos, fiche P3-DEC-01

- **[DÉCISION]** Utilisateur : accepter R3-02 tel quel, clore P3-10 dans les documents, préparer la fiche de décision P3-DEC-01 **sans rien installer**.
- **[DÉCISION] R3-02 accepté tel quel** : le `.dat` est réécrit à chaque sauvegarde automatique (900 ticks) quand un joueur est connecté — mesure A16 : 6 réécritures en 3 min 41 s, 3 490–3 493 o, intervalles 41/45/47/43/45 s, aucune corruption. Coût assumé : environ 1 900 écritures de 3,5 Ko par jour de jeu. Aucune optimisation n'est entreprise : le gain n'est pas démontré et le risque de régression sur la persistance serait introduit sans nécessité. **À rouvrir** si STAB-01 révèle une croissance du `.dat` ou si le nombre de profils actifs augmente fortement.
- **[FAIT] P3-10 CLOS** : `P3_10_CLOTURE.md` passe à **CLOS le 2 décembre 2026**, critère 4 du §8 **SATISFAIT** (8 constats tranchés, 1 N/A), §6 entièrement soldé, nouvelle section « 7. Clôture » ; `ROADMAP.md` (Phase 3) ; `PHASE3_PREPARATION.md` §9 ligne P3-10.
- **[FAIT] Fiche P3-DEC-01** : `P3_DEC_01_DECISION.md` (nouvelle) — contraintes, quatre options (GeckoLib Unofficial, pipeline maison, maison + Blockbench, LLibrary/AnimationAPI écarté), coûts estimés, coût caché de la distribution, tableau avantages/inconvénients, recommandation **[PROPOSITION] option C** (conserver `ModelBase` + `AnimationClip`, Blockbench seulement comme outil d'export), protocole de spike go/no-go si l'option A est choisie, hiérarchie d'os proposée et liste des 12 clips à produire plus tard.
- **[FAIT]** Aucune dépendance Gradle, aucun téléchargement, aucun jar installé, aucun spike lancé, aucun fichier de `src/main` modifié pour la fiche.
- **[FAIT] État d'exécution** : le serveur de test reste lancé avec le jar A18 (`29a9c2a1…`) sur le port 25565 ; il n'a pas été redémarré pendant cette intervention.
- **[FAIT]** Aucun commit, staging, push, fetch, pull, merge ou rebase ; branche `master`, HEAD `1b07957`, arbre non propre ; état distant **[INCONNU]**.

## Addendum A18 — 2026-12-02 — Jar reconstruit et messages vérifiés sur serveur

- **[AUTORISATION]** Demande utilisateur : reconstruire le jar, redémarrer le serveur, vérifier en jeu les nouveaux messages de `debug event` et `debug simulate`, puis consigner.
- **[FAIT] Arrêt propre** : `stop` consigné, port 25565 libre à **23:21:27**.
- **[FAIT] Reconstruction** : `./gradlew --console=plain assemble` → `BUILD SUCCESSFUL` ; jar `build/libs/miyabicompanions-1b07957-master+1b079575e0-dirty.jar`, **128 555 o**. Le jar précédent (`6c56da33…`) est conservé dans `build/tmp/p3-17-jar-backup/`. Installé dans `mods/miyabicompanions-p3-10.jar`, **sha1 `29a9c2a1…`**.
- **[FAIT] Redémarrage** : `Done (12.082s)!` à **23:26:48**, port 25565 en écoute, aucun `/fml confirm` demandé (le jar contient le bloc `debugger`).
- **[FAIT] Message R3-04 — variante sans entité chargée** (console, 23:27:53, profil `968e92de…`) :
  `Miyabi Companions : événement FED (1) publié ; en attente du chargement d'une entité revendiquée (aucune passe avant).`
  L'ancien jar annonçait « appliqué à la prochaine passe (≤ 20 ticks) » : le défaut est bien corrigé en exécution.
- **[FAIT] Message R3-05** (console, 23:27:56, même profil, 6 000 ticks) :
  `Miyabi Companions : 6000 tick(s) simulés (avance directe, sans passe ni restauration passive) ; profil modifié.`
- **[FAIT] État du monde pendant le test** : `list` → **0/20 joueurs** ; `debug profiles` → **61 profils, tous « claim aucune »**. La variante « entité chargée » (« appliqué à la prochaine passe ≤ 20 ticks ») **n'a donc pas pu être observée** : elle demande un joueur à portée d'un compagnon.
- **[HYPOTHÈSE]** L'affichage console montre les accents en mojibake (`ÚvÚnement`) : artefact de la page de codes du terminal Windows, pas du mod. Non vérifié côté client, aucun joueur connecté.
- **[FAIT] Preuve** : `C:/Users/Ulrich/AppData/Local/Temp/codebuff-process-JCurkg/stdout.log`, lignes 23:27:53 et 23:27:56.
- **[FAIT]** Aucun commit, staging, push, fetch, pull, merge ou rebase ; branche `master`, HEAD `1b07957` ; état distant **[INCONNU]**.

## Addendum A17 — 2026-12-02 — Constats R3 tranchés et corrigés

- **[AUTORISATION]** Demande utilisateur explicite : appliquer les recommandations de `R3_DECISIONS.md` (R3-04 A, R3-05 B, R3-08 B **avec leurs tests**, R3-07 C et R3-09 B consignés), puis mettre à jour `ROADMAP.md` et la fiche de clôture.
- **[FAIT] R3-04 (option A)** : nouveau `CommandMessages` (pur, sans Minecraft) ; `debug event` n'annonce une passe que si `SimulationHandler.isEntityLoaded(profileUuid)` est vrai, sinon « en attente du chargement d'une entité revendiquée (aucune passe avant) ». `SimulationHandler.isEntityLoaded` s'appuie sur `findClaimedEntity`.
- **[FAIT] R3-05 (option B)** : `debug simulate` répond désormais « N tick(s) simulés (avance directe, sans passe ni restauration passive) ; … » (`CommandMessages.simulated`). La commande est conservée ; le test headless de 3 jours reste la référence pour une vraie passe.
- **[FAIT] R3-08 (option B)** : `SimulationPilot.buffer` abandonne l'événement **le plus ancien** quand le tampon de 256 est plein, et conserve le plus récent ; `onEventOverflow` reçoit l'événement **abandonné** (javadoc corrigée).
- **[FAIT] R3-07 (option C)** et **R3-09 (option B)** : acceptés sans code. La purge des tampons devient un **prérequis de la commande de suppression de profil (Phase 4)** ; le créneau de throttle reste réservé avant l'envoi (échec non observé, 5 min de silence au pire).
- **[FAIT] Tests** : `CommandMessagesTest` (4 tests : message avec entité, sans entité, simulation explicite, profil inchangé) et `SimulationPilotTest.fullBufferDropsTheOldestEventAndKeepsTheNewest` (256 `INTERACTED` puis un `DANGER` : 1 abandon, `DANGER` appliqué, sécurité 800 → 400).
- **[FAIT] Résultat** : `./gradlew --console=plain test` → **180 tests, 20 suites, 0 échec** (`BUILD SUCCESSFUL`).
- **[FAIT] Documentation** : `R3_DECISIONS.md` reçoit le tableau des décisions prises ; `ROADMAP.md` (Phase 3) reçoit l'état au 2 décembre 2026 ; `P3_10_CLOTURE.md` passe à **PRÊT À CLORE** (critère 4 satisfait sauf R3-02, seul arbitrage restant) ; `CURRENT_STATE.md` mis à jour.
- **[FAIT]** Aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche ; branche `master`, HEAD `1b07957`, arbre non propre ; état distant **[INCONNU]**.

## Addendum A16 — 2026-12-02 — Fiche de décision R3 et mesure de R3-02

- **[DÉCISION]** Demande utilisateur : préparer une fiche de décision pour R3-04, R3-05, R3-07, R3-08 et R3-09 (options, coût, recommandation, sans rien modifier) et mesurer R3-02 en relevant le mtime du `.dat` autour d'une sauvegarde automatique.
- **[FAIT] Fiche créée** : `R3_DECISIONS.md` — pour chaque constat : rappel du constat, tableau d'options avec coût et effet, recommandation motivée, ligne de décision à cocher. Aucun code, aucune configuration modifiés.
- **[FAIT] Recommandations proposées** : **R3-04 → A** (message de `debug event` conditionné à l'entité revendiquée chargée, ~30 min) ; **R3-05 → B** (documenter la portée de `debug simulate`, ~25 min) ; **R3-07 → C maintenant**, purge explicitement reportée en prérequis de la Phase 4 (0 puis ~1 h) ; **R3-08 → B** (jeter l'événement le plus ancien, ~30 min) ; **R3-09 → B** (accepter et documenter, 0). Total des recommandations : environ **1 h 25**.
- **[FAIT] Mesure R3-02** : échantillonnage du fichier `world-p3-10/data/miyabi_companions.dat` toutes les 5 s pendant 10 min, joueur connecté à **23:06:33**. Réécritures observées : **23:07:30, 23:08:11, 23:08:56, 23:09:43, 23:10:26, 23:11:11** — intervalles **41 / 45 / 47 / 43 / 45 s**, soit la sauvegarde automatique de **900 ticks**. Taille constante **3 490 o**.
- **[FAIT] R3-02 est donc confirmé par la mesure** : le `WorldSavedData` est marqué dirty à chaque passe (horodatages), et le fichier est réécrit à chaque sauvegarde automatique — environ **1 900 écritures de 3,5 Ko par jour** de jeu avec un joueur en ligne. Aucune corruption, aucune croissance anormale.
- **[FAIT]** Avant la connexion du joueur, le même fichier est resté à `mtime 21:27:02` pendant plus de deux minutes de serveur : sans joueur, la simulation ne produit pas de modification persistée (ou pas de passe). C'est cohérent avec le comportement attendu.
- **[PROPOSITION]** Deux suites possibles, à trancher : accepter ce coût comme limite v1 documentée, ou cesser de marquer dirty lorsque seuls `lastNeedsTick`/`lastMoodTick` changent (purge périodique des horodatages). La seconde option demande une mesure de gain avant revendication.
- **[FAIT]** Aucun code de `src/main` modifié ; seule la documentation change (`R3_DECISIONS.md` créé, `P3_10_CLOTURE.md` mis à jour).
- **[FAIT]** Aucun commit, staging, push, fetch, pull, merge, rebase ou changement de branche ; branche `master`, HEAD `1b07957`, arbre non propre ; état distant **[INCONNU]**.

# INT-20261201-05 — Revue à froid du Lot 3 et protocole P3-10

## Périmètre de revue

- **[DÉCISION]** Demande utilisateur du 2026-12-01 : revue à froid du Lot 3 **avant** les tests en jeu, puis préparation du protocole P3-10, avec autorisation demandée avant tout lancement de monde ou de serveur.
- **[DÉCISION]** L'utilisateur indique que **Cline est retiré du projet** et ne fera plus de revue. Cette décision remplace les attentes de `AGENTS.md` §1 et §10 pour la suite ; `AGENTS.md` n'a pas été modifié dans cette intervention.
- **[FAIT]** Fichiers relus : `SimulationPilot`, `NeedNotificationService`, `SimulationHandler`, `CompanionEventBus`, `NeedsSystem`, `EmotionSystem`, `CommandMiyabi`, `ProfileDump`, `Config`, `EntityCompanion`, `CommonProxy`, les tests `sim` et `ProfileDumpTest`, `PHASE3_PREPARATION.md` (§5.5, §5.6, §7, tickets P3-07 à P3-10), `CURRENT_STATE.md` et `TEST_PROTOCOL_LOTS_3_6.md` (format).
- **[FAIT]** Aucun fichier Java, ressource, dépendance ou build n'est modifié par cette revue. Seuls `TEST_PROTOCOL_P3_10.md`, `RAPPORT.md`, `CURRENT_STATE.md` et l'archive `reports/INT-20261130-03.md` changent.
- **[FAIT]** Hors périmètre : correction des constats, installation du jar, serveur, monde, client, EULA, tests en jeu, commit/push/fetch/staging.
- **[FAIT]** Cette revue est une **auto-revue** : l'agent est l'auteur du code. Elle ne remplace pas une revue indépendante, désormais non planifiée après le retrait de Cline.

## A. Informations générales

- **[FAIT]** Date : 2026-12-01 ; Windows ; cible Java 8 / GTNH 2.9.2 ; Gradle 9.7.1 ; build hors ligne.
- **[FAIT]** Branche `master`, HEAD `1b07957`, arbre non propre ; aucun élément indexé.
- **[FAIT]** `./gradlew test spotlessCheck --rerun-tasks --offline` : **167 tests, 17 suites, 0 échec, 0 erreur, 0 ignoré**, `BUILD SUCCESSFUL`.
- **[FAIT]** `./gradlew build --offline` : `BUILD SUCCESSFUL`, 27 tâches à jour.
- **[FAIT]** Jar de référence : `build/libs/miyabicompanions-1b07957-master+1b079575e0-dirty.jar`, 121 833 octets, SHA-256 `d480cc8706939a0383bcbc79fe710bbccc555c926bcf250bfb3a20e9808ffc9f`, `major version: 52`.
- **[FAIT]** Aucun serveur, monde, client, EULA, installation de jar, commit, push, fetch, merge, rebase ou changement de branche.

## B. Résumé des travaux

- **[FAIT]** Relecture statique complète des composants du Lot 3 et de leurs tests, avec vérification des chemins réels : producteurs, bus, tampon, passe, marquage dirty, notification, commandes, persistance et arrêt.
- **[FAIT]** Vérification des imports : aucun `net.minecraft.client` ni `cpw.mods.fml.client` dans `sim`, `data`, `persistence`, `lifecycle` ou `entity`. Aucun paquet réseau, aucun `loadChunk`/`ChunkEvent` dans `sim` ou `SimulationHandler`.
- **[FAIT]** La suite hors ligne reste verte : les constats ci-dessous ne sont pas des régressions de compilation ou de tests purs, mais des points d'acceptation, de sécurité ou de couverture.
- **[FAIT]** Aucun défaut bloquant de compilation, de bytecode ou d'enregistrement Forge n'a été trouvé par lecture. **La campagne P3-10 peut être préparée**, mais trois points P1 doivent être arbitrés avant de clore P3-07/P3-09 : portée de la notification, écriture dirty à chaque passe, contrôle du propriétaire sur `INTERACTED`.
- **[FAIT]** Le protocole `TEST_PROTOCOL_P3_10.md` est créé : préflight, 15 cas, matrice V3-J, harnais chunk/performance, test headless de 3 jours à ajouter, critères d'arrêt et porte d'autorisation. Il n'exécute aucun test.

## C. Modifications du code

Aucune modification de code Java, de ressource, de build ou de dépendance. Les changements sont documentaires :

- `TEST_PROTOCOL_P3_10.md` : nouveau protocole de validation du Lot 3.
- `RAPPORT.md` : présente entrée ; archivage verbatim de `INT-20261130-03` dans `reports/INT-20261130-03.md`.
- `CURRENT_STATE.md` : bandeau et état de la Phase 3.

## D. Architecture et sécurité

- **[FAIT]** Le pilote, le service de notification et le bus restent dans `sim` et ne référencent aucun type Minecraft, Forge, client, réseau ou chargement de chunk.
- **[FAIT]** `SimulationHandler` est le seul adaptateur Forge ; il ne lit que des entités déjà chargées (`findLoadedEntity`), le temps du monde et la liste des joueurs. Il n'appelle aucun chargement de chunk et n'écrit aucun paquet.
- **[FAIT]** La notification est adressée par UUID de propriétaire ; aucun message n'est envoyé à un autre joueur.
- **[FAIT]** Le serveur reste décideur : les commandes sont OP 2, les valeurs sont bornées, et une donnée de simulation n'est pas acceptée depuis le client.
- **[FAIT]** Les constats R3-01 à R3-09 sont documentés en F ; aucun correctif n'est appliqué sans autorisation.

## E. Tests et vérifications

| Commande | Résultat | Ce que cela prouve | Ce que cela ne prouve pas |
|---|---|---|---|
| `./gradlew test spotlessCheck --rerun-tasks --offline` | `BUILD SUCCESSFUL`, 167 tests, 17 suites, 0 échec | les systèmes purs et les tests existants passent sur l'arbre courant | le comportement Forge en jeu |
| `./gradlew build --offline` | `BUILD SUCCESSFUL`, 27 tâches | le jar se remappe et s'assemble | le chargement dans GTNH |
| `javap -verbose` sur `SimulationPilot` | `major version: 52` | bytecode Java 8 | l'exécution sur la JVM du jeu |
| `grep` des imports client dans `sim`/`data`/`persistence`/`lifecycle`/`entity` | aucun résultat | absence statique de dépendance client directe | les dépendances transitives et le runtime |
| `git diff --check` | exit 0 | pas d'erreur d'espacement dans le diff | la sémantique |

- **[FAIT]** Le jar est celui décrit en A ; son empreinte a été calculée pendant la revue.
- **[FAIT]** Non exécuté : serveur, monde, client, commandes en jeu, notification réelle, clic droit, dégâts, compteur de chunks, performance 16 compagnons, simulation de 3 jours, migration sur copie. Le protocole les décrit ; ils restent **NON TESTÉS**.
- **[FAIT]** Aucun test unitaire ne couvre `SimulationHandler`, `EntityCompanion.interact` ou le parsing des nouvelles commandes. C'est un trou de couverture à combler en P3-10 ou par des tests dédiés.

## F. Problèmes et limites

### Constats P1 — à arbitrer avant clôture

1. **R3-01 — Notification limitée à l'attention, alors que P3-09 parle « par besoin ».** **[FAIT]** `SimulationHandler.pass` n'appelle `notifyOwner` que si `ATTENTION <= 200`, et `notifyOwner` construit toujours un message d'attention. `NeedNotificationService` est pourtant générique. D-P3-3 dit « notification d'attention » ; le tableau des tickets P3-09 dit « 1 notification / besoin / 5 min ». **Décision nécessaire** : attention seule (conforme à D-P3-3) ou tous les besoins (élargissement). Le protocole P3-10-08 E consigne le comportement actuel sans le déclarer conforme.
2. **R3-02 — Dirty à chaque passe à cause des horodatages.** **[FAIT]** `NeedsSystem.advance` et `EmotionSystem.advance` retournent `changed || timestampChanged` ; `SimulationPilot.tick` combine les deux ; `SimulationHandler.pass` appelle `markChanged` dès que le résultat est vrai. Comme `lastNeedsTick` et `lastMoodTick` changent à chaque passe, `markChanged` est appelé toutes les 20 ticks, ce qui marque le `WorldSavedData` dirty et peut provoquer une réécriture du `.dat` à chaque sauvegarde automatique. Le plan P3-07 demandait « seulement si une valeur a changé » ; F3-05 n'est donc pas refermé. Ce n'est pas un crash, mais un point d'I/O et d'acceptation. À mesurer en P3-10-09 (mtime du `.dat`).
3. **R3-03 — `INTERACTED` accepté de n'importe quel joueur.** **[FAIT]** `EntityCompanion.interact(EntityPlayer)` ignore l'identité du joueur et `SimulationHandler.publishInteracted` ne vérifie pas le propriétaire. Un non-propriétaire peut donc restaurer attention/confort. Si l'interaction doit être réservée au propriétaire, c'est un défaut d'autorité ; sinon, le documenter comme interaction sociale. Le protocole P3-10-06 le teste si un second compte est disponible.

### Constats P2 — à documenter ou corriger plus tard

4. **R3-04 — `debug event` annonce « prochaine passe ≤ 20 ticks » même sans entité chargée.** **[FAIT]** `publish` vérifie seulement les données et le profil ; le tampon accepte l'événement, mais `pass` ignore les profils sans entité revendiquée. L'événement peut donc attendre indéfiniment. Le message devrait être conditionné à une entité chargée, ou préciser « dès qu'une entité revendiquée sera chargée ».
5. **R3-05 — `debug simulate` n'est pas une passe réelle.** **[FAIT]** `SimulationPilot.simulate` appelle `needs.advance` et `emotions.advance` avec une liste vide ; il n'applique ni `pass`, ni restauration passive, ni événements en attente, ni notification. Près du début du monde, `start=1` peut réappliquer la même fenêtre si la commande est répétée. Il ne remplace donc pas la simulation de 3 jours ; un test headless dédié reste à écrire (P3-10-14).
6. **R3-06 — Dégâts annulés et `DANGER`.** **[FAIT]** `SimulationHandler.onLivingHurt` ne consulte pas `event.isCanceled()` ; **[HYPOTHÈSE]** un autre mod peut annuler le dégât après notre handler, mais l'événement `DANGER` est déjà publié. Risque de baisse de sécurité sans dégât réel. À vérifier si un moyen d'annulation est disponible.
7. **R3-07 — Nettoyage des états transitoires.** **[FAIT]** `SimulationPilot.pending` et `NeedsSystem.ignoredAlerted` ne sont pas purgés quand un profil est supprimé ; `reset` n'est appelé qu'au déchargement du monde. Sur une longue session avec des spawns/despawns, les entrées peuvent s'accumuler. Impact faible, mais à prévoir.
8. **R3-08 — Le tampon plein refuse l'événement le plus récent.** **[FAIT]** `buffer` vérifie `size >= 256` avant d'ajouter et ignore le nouvel événement. Sous flood, un `DANGER` récent peut être perdu alors qu'un ancien `FED` reste en file. Politique à trancher (drop oldest, priorité danger, ou refus global).
9. **R3-09 — Réservation du throttle avant l'envoi.** **[FAIT]** `NeedNotificationService.shouldNotify` enregistre `now` avant que `SimulationHandler` n'appelle `addChatMessage`. Si l'envoi échoue, le créneau est consommé et le message est bloqué 6 000 ticks. Impact faible ; journalisé. `needWarningIntervalTicks=0` signifie « aucune limitation », pas « désactivé » ; utiliser `enableNeedWarnings=false` pour désactiver.

### Couverture et documentation

- **[FAIT]** Aucun test unitaire de `SimulationHandler`, des commandes `debug needs/event/simulate` ou du clic droit. La campagne P3-10 doit les couvrir.
- **[FAIT]** Le test headless de 3 jours du §7.2 n'existe pas encore ; le protocole le décrit comme P3-10-14 et rappelle qu'il exige une autorisation de code distincte.
- **[FAIT]** `CommandMiyabi.getCommandUsage` liste `needs|event|simulate` mais pas la syntaxe `needs restore` ; défaut de découvrabilité mineur.
- **[FAIT]** Le retrait de Cline laisse `AGENTS.md` §1/§10 et les sections H historiques inchangés ; aucune revue externe n'est planifiée. L'utilisateur arbitre.

## G. Git

- **[FAIT]** Branche `master`, HEAD `1b07957` ; arbre non propre ; aucun élément indexé.
- **[FAIT]** Fichiers touchés : `TEST_PROTOCOL_P3_10.md` (nouveau, non suivi), `RAPPORT.md`, `CURRENT_STATE.md`, `reports/INT-20261130-03.md` (nouvelle archive). Aucun fichier Java.
- **[FAIT]** Aucun staging, commit, push, fetch, pull, merge, rebase, tag ou changement de branche. État distant **[INCONNU]** sans fetch.

## H. Revue externe

- **[DÉCISION]** Cline est **retiré** du projet par l'utilisateur le 2026-12-01 ; aucune revue Cline ne sera attendue pour P3-10. Les sections H des entrées antérieures restent des traces historiques et ne sont pas réécrites.
- **[INCONNU]** Aucune revue indépendante de remplacement n'est planifiée. `AGENTS.md` cite encore Cline ; il n'a pas été modifié sans demande explicite.
- **Questions à trancher avant clôture** :
  1. Notification d'attention seule (D-P3-3) ou tous les besoins (P3-09) ?
  2. `INTERACTED` réservé au propriétaire ou ouvert à tous ?
  3. Le dirty à chaque passe est-il accepté comme coût de persistance, ou faut-il le corriger avant P3-10 ?
  4. `debug simulate` reste-t-il un outil de diagnostic, ou doit-il refléter une passe réelle ?
  5. Faut-il mettre à jour `AGENTS.md` pour retirer Cline et définir le nouveau circuit de revue ?

### Addendum A1 — 2026-12-01 — Arbitrage des constats P1 et retrait de Cline

- **[DÉCISION]** L'utilisateur autorise l'exécution de P3-10 après arbitrage des constats P1, et demande la mise à jour de `AGENTS.md` pour retirer Cline.
- **[DÉCISION] R3-01** : pour la Phase 3, la notification reste **limitée à l'attention**, conformément à D-P3-3. La formule « 1 notification / besoin / 5 min » du ticket P3-09 est interprétée comme la clé de throttle, pas comme l'obligation de notifier les cinq besoins. Aucun élargissement avant la Phase 4.
- **[DÉCISION] R3-02** : le dirty à chaque passe est **accepté comme coût de persistance connu** pour P3-10 ; les horodatages sont des données persistantes et la sauvegarde reste bornée par le mécanisme vanilla. La fréquence réelle sera mesurée en P3-10-09 ; une correction ne sera faite qu'après mesure et autorisation.
- **[DÉCISION] R3-03** : `INTERACTED` reste **ouvert à tout joueur** en Phase 3 ; il s'agit d'une interaction sociale, sans transfert de propriété. Un contrôle propriétaire pourra être décidé en Phase 4.
- **[DÉCISION]** Les constats R3-04 à R3-09 restent des limites P2/P3 documentées ; le protocole les vérifie lorsqu'il le peut, sans correction avant la campagne.
- **[FAIT]** `AGENTS.md` est mis à jour : Cline est retiré des sections 1, 2, 3, 9 et 10 ; l'auto-revue est explicitement non indépendante ; CodeRabbit/ChatGPT restent en lecture seule et l'utilisateur décide.
- **[FAIT]** Le protocole P3-10 est complété par les décisions ci-dessus ; aucun code Java n'est modifié par cet arbitrage.

### Addendum A2 — 2026-12-01 — Démarrage de P3-10

- **[FAIT]** Préflight : serveur GTNH 2.9.2 Java 8 dans `server-t4-t6/server`, port 25565 libre, EULA déjà acceptée, 6 Go alloués.
- **[FAIT]** Ancien jar serveur `miyabicompanions-i9.jar` sauvegardé dans `server-t4-t6/backups-p3-10/` ; `server.properties` sauvegardé ; monde `world-t4` copié en `world-p3-10` (58 Mo, `session.lock` retiré) ; `level-name=world-p3-10`.
- **[FAIT]** Jar du Lot 3 installé : `mods/miyabicompanions-p3-10.jar`, 121 833 octets, SHA-256 `d480cc8706939a0383bcbc79fe710bbccc555c926bcf250bfb3a20e9808ffc9f`.
- **[FAIT]** Démarrage : `Forge Mod Loader has successfully loaded 296 mods`, version `1b07957-master+1b079575e0-dirty`, puis `Done (10.310s)!` ; port 25565 en écoute (PID Java 9148). Avertissement initial `Can't keep up ... 2350ms behind` consigné, non interprété comme un échec.
- **[FAIT]** Configuration effective : `enableNeedWarnings=true`, `needWarningIntervalTicks=6000`, `ownerOfflinePolicy=GO_HOME`.
- **[FAIT]** `/miyabi debug stats` répond : 11 profils, 0 legacy, 1 revendication, 0 file, 0 propriétaire en ligne, états `NONE=1 | UNLOAD=2 | OWNER_OFFLINE=0 | DEATH=5 | ADMIN=3`. `/miyabi debug profiles` répond ; `.dat` de `world-p3-10` présent (923 octets).
- **[FAIT]** Aucune exception `ERROR`/`FATAL` du mod dans le journal de démarrage consulté.
- **[FAIT]** Jar client remplacé dans l'instance Prism `GT New Horizons 2.9.2` : ancien `miyabicompanions-i9.jar` (SHA-256 `8a9f7d12…`) déplacé dans `.minecraft/miyabi-backups/miyabicompanions-avant-p3-10-8a9f7d12.jar` ; `miyabicompanions-p3-10.jar` installé (121 833 octets, SHA-256 `d480cc87…`, identique au serveur). Un seul jar Miyabi dans `mods/`. Prism était ouvert mais Minecraft n'était pas lancé ; le nouveau jar sera chargé au prochain démarrage du client.
- **[INCONNU]** Aucun client n'est connecté à l'heure de cet addendum : les cas P3-10-03 à P3-10-12 et P3-10-14 ne sont ni exécutés ni validés. Le serveur reste en attente de connexion.

### Addendum A3 — 2026-12-01 — P3-10 partiel : deux KO P0 et incident de téléport

- **[FAIT]** Connexion du client avec le jar `d480cc87…` : `Dreeper160` se connecte à 20:28:44, `joined the game` ; `/list` répond **1/20**. Le serveur subit des avertissements `Can't keep up` répétés (2,0 s à 92,3 s de retard), ainsi qu'une sauvegarde ServerUtilities de 16,2 s à 20:38:37 ; les mesures de temps sont donc à interpréter avec cette réserve.
- **[FAIT]** P3-10-01 et P3-10-02 **OK** : `debug stats` donne `cycle de vie actif | données écrivables oui`, 11 puis 12 profils ; un compagnon neuf est créé pour `Dreeper160` (profil `47f42174-4d7f-4190-af74-a802f8967bac`, entité 1217056). La fiche complète affiche les cinq besoins, les huit émotions, les neuf traits, `lastNeedsTick`/`lastMoodTick` non négatifs, le schéma 2 et la revendication cohérente, sans `null`.
- **[FAIT]** P3-10-03 **OK** : `satiety 500` accepté ; `1001` et `-1` refusés par les bornes (`at most 1000`, `at least 0`) ; `restore +100` donne 600 ; `restore -2000` refusé par la borne de la commande (`at least -1000`) ; `restore -1000` depuis 500 donne **0** sans exception. Les autres besoins n'ont pas été modifiés par la restauration ciblée, mais leur décroissance et la sécurité passive continuent entre deux lectures.
- **[FAIT]** P3-10-04 **OK pour les six événements testés** : `FED` (satiété 500→898, confort 500→548), `SLEPT` (énergie 500→996, confort 500→698), `INTERACTED` (attention 500→748, confort 500→523), `SOCIALIZED` (attention 500→647), `RETURNED_HOME` (confort 500→647, attention 500→595, sécurité 500→713), `DANGER` (sécurité 500→107, peur 28→71). Les écarts de quelques points sont dus à la décroissance et à la restauration passive entre les commandes ; aucun second comptage n'a été observé. Pour le profil non chargé `4423320e-…`, l'événement `FED` est accepté par la commande (« prochaine passe ») mais le profil reste inchangé (`lastNeedsTick 0`, aucune revendication) : **R3-04 confirmé**.
- **[FAIT]** P3-10-05 **OK avec réserve** : à 900/800, l'attention reste à 900 et la sécurité à 800 ; la sécurité passive augmente bien de +1 par passe hors danger. La mesure de l'attention passive a été perturbée par la chute du compagnon et les téléports ; elle n'est pas isolée proprement. Satiété, énergie et confort continuent de décroître, sans restauration passive.
- **[KO] [P0] P3-10-06 — un clic court produit deux `INTERACTED`.** Après remise à `attention 0 / confort 0`, un clic bref donne à 20:41:51 `attention 539 / confort 47` : deux applications de +250/+25, moins la décroissance. Le premier essai (500/500 → 993/995) était compatible avec un clic maintenu ou plusieurs clics. Une injection `debug event INTERACTED` unique n'ajoute qu'une fois +250/+25 : le tampon et `SimulationPilot` ne sont pas en cause. Cause probable : `EntityCompanion.interact` appelé deux fois par le client/serveur ou deux paquets de clic ; **non instrumenté**, donc **[HYPOTHÈSE]** à confirmer par un compteur temporaire ou une trace.
- **[KO] [P0] P3-10-07 — dégâts et collision.** Un coup de poing avec `safety 500 / peur 32` amène la sécurité à **74** et la peur à **83** ; le compagnon passe de `y=73` à `y=72`, reste vivant mais subit des dégâts de suffocation répétés. Il a été retiré par `debug despawn` à 20:44:31 (profil `47f42174-…` en `ADMIN`) pour arrêter les dégâts. La cause exacte (knockback dans un plafond bas, position dans un bloc, taille 0,5×0,9375) n'est pas déterminée ; **à instrumenter avant correction**. Le cas ne prouve pas à lui seul un défaut du mod, mais le comportement observé est bloquant pour P3-10.
- **[FAIT] Incident opérateur — décès du joueur.** Pour revenir près du compagnon, l'agent a exécuté `/tp Dreeper160 750 87 -342` à 20:44:51. Le point était hors de la plateforme : `Dreeper160` a chuté et est mort à 20:45:09 (`fell from a high place`), tombe OpenBlocks à **(750, 60, -343)**. Le joueur s'est déconnecté à 20:45:36 ; le `/tell` de prévenance a échoué (`That player cannot be found`). **Cet incident est une erreur de l'agent, pas un défaut du mod.** Le serveur reste allumé et le monde `world-p3-10` est conservé ; l'inventaire est dans la tombe, à récupérer après reconnexion.
- **[FAIT]** Un second compagnon `524a82cc-e26d-4f4c-8ef1-4491ca29d262`, créé à 20:44:51 près du joueur, est passé `DEATH` à 20:45:01 (entité 1394433 retirée). Sa mort coïncide avec la chute du joueur et n'est pas diagnostiquée séparément ; elle ne doit pas être comptée comme un test de dégâts.
- **[FAIT]** `Dreeper160` s'est reconnecté à 20:45:47 à `(248.5, 117.0, -344.5)` ; le message d'excuse et les coordonnées de la tombe lui ont été envoyés à 20:47:19 (`You whisper to Dreeper160: ...`). Le serveur est à **1/20** joueur. La tombe n'a pas encore été récupérée.
- **[FAIT]** État final observé : 13 profils, **0 revendication**, **0 propriétaire en ligne**, états `NONE=0 | UNLOAD=0 | OWNER_OFFLINE=3 | DEATH=6 | ADMIN=4` ; `.dat` de `world-p3-10` : 1 103 octets, SHA-256 `fa26cffd85d23898cc8992d0d035c9dd83f1a64c4604a7b072e4e8a4ea2ee644`. Aucune exception `com.miyabi` ni crash-report relevé pendant la session.
- **[FAIT]** Cas non exécutés : P3-10-08 à P3-10-15, y compris la persistance/redémarrage, le compteur de chunks, la performance 16 compagnons, la migration et le headless. P3-10-14 exige toujours une autorisation de code distincte.
- **[FAIT]** Aucun fichier Java, ressource, build ou dépendance modifié pendant cette session ; seuls `RAPPORT.md` et `CURRENT_STATE.md` sont mis à jour. Branche `master`, HEAD `1b07957`, arbre non propre ; aucun staging, commit, push, fetch, merge ou rebase.

**Périmètre de revue** : confirmer le double appel de `EntityCompanion.interact` (compteur temporaire ou trace), qualifier la collision/suffocation après knockback, puis décider si P3-10-06 et P3-10-07 sont corrigés avant de reprendre les cas restants. L'incident de téléport est opérateur et ne relève pas du code du mod.

### Addendum A4 — 2026-12-01 — P3-10-08 (anti-rafale) et P3-10-09 (persistance) : OK

- **[FAIT]** `Dreeper160` se reconnecte à **21:09:12** ; `/list` répond **1/20** à 21:15:12. Le compagnon `0d626e40-…` est rechargé et revendiqué automatiquement : entité **428**, dimension 0, profil `NONE`, propriétaire en ligne, `revendications 1`, `file 0`.
- **[FAIT] P3-10-08, procédure B (anti-rafale) : OK.** Deux messages reçus par le joueur, le premier vers **21:09** (peu après la connexion) et le second vers **21:14**, soit **5 minutes**, sans message intermédiaire. La cadence serveur est mesurée à **20,0 ticks/s** (`lastNeedsTick` 326 636 à 21:15:12 → 329 036 à 21:17:12, soit 2 400 ticks en 120 s) : **6 000 ticks = 300 s = 5 min**. L'écart observé correspond donc exactement à la fenêtre de `NeedNotificationService`. Message diffusé : `Miyabi : Votre compagnon réclame votre attention.` (nom de profil vide).
- **[FAIT]** Procédure C cohérente sans test dédié : aucun message n'a pu partir avant la connexion (propriétaire hors ligne, `notifyOwner` sort avant `shouldNotify`), et le premier message part dès la connexion — le throttle n'a donc pas été réservé hors ligne. Procédures A (partielle : contenu et destinataire observés), D (deux compagnons) et E (autres besoins) **non exécutées** ; l'absence de message à un autre joueur n'est pas testable avec un seul compte.
- **[FAIT] P3-10-09 (persistance) : OK.** Avant l'arrêt, à 20:58:08 : satiété 14 / énergie 0 / confort 113 / attention 193 / sécurité 800, `lastNeedsTick` 314 901. Après redémarrage, à 21:05:31 : 8 / 0 / 108 / 185 / 800, `lastNeedsTick` 315 341. L'écart de **440 ticks** explique la décroissance (139 / 208 / 104 / 167 points par 10 000 ticks) ; aucune valeur n'est revenue à un défaut, le schéma reste 2, le propriétaire, le foyer `(251,114,-344)` et l'humeur sont conservés. Après reconnexion, `lastNeedsTick` 326 636 puis 329 036 : la continuité se poursuit sans remise à zéro. Aucun doublon de profil (13 profils, états `NONE=1 | UNLOAD=2 | OWNER_OFFLINE=0 | DEATH=6 | ADMIN=4`).
- **[FAIT]** `.dat` : 1 106 octets / SHA-256 `475bd3f5…` après l'arrêt ; 1 099 octets après redémarrage, réécrit à **21:15:35** (`b9f3eedc…`) puis à **21:16:20** (`42d7da22…`), à taille constante, alors que le joueur est AFK depuis 21:14:18 et qu'aucun besoin ne peut plus décroître : **R3-02 confirmé et mesuré** (dirty à chaque passe, réécriture à chaque sauvegarde automatique de 900 ticks), coût accepté par la décision du 2026-12-01.
- **[FAIT]** Observation : à 21:17:12, besoins **0 / 0 / 0 / 0 / 800**, humeur dominante TRISTESSE (56). Le compagnon est au foyer, à environ 500 blocs du joueur : aucune restauration passive d'attention (proximité 16 blocs) et, l'attention restant à 0, un message repart **toutes les 5 minutes**. C'est le comportement prévu par D-P3-3 et le throttle ; ce n'est pas un KO, mais une limite d'usage à réévaluer en Phase 4.
- **[FAIT]** Deux KO P0 restent ouverts : **P3-10-06** (double `INTERACTED` pour un clic) et **P3-10-07** (suffocation après knockback). Aucune correction n'a été tentée ; elle exige une autorisation distincte.
- **[FAIT]** Aucun fichier Java, ressource, build ou dépendance modifié ; seuls `RAPPORT.md` et `CURRENT_STATE.md` sont touchés. Branche `master`, HEAD `1b07957`, arbre non propre ; aucun staging, commit, push, fetch, merge ou rebase ; état distant **[INCONNU]**.

**Périmètre de revue** : vérifier la déduction « 6 000 ticks = 5 min » à 20,0 ticks/s, la continuité des valeurs entre 20:58:08, 21:05:31 et 21:17:12, et que la réécriture du `.dat` observée correspond bien à la sauvegarde automatique et non à une action. Les cas 06 et 07 restent à instrumenter avant toute correction.

### Addendum A5 — 2026-12-01 — Instrumentation P3-10-06/07 : causes établies, aucune correction appliquée

**A. Informations générales**

- **[FAIT]** Date : 2026-12-01. Demande : instrumenter le double `INTERACTED` (P3-10-06) et la suffocation après knockback (P3-10-07), puis proposer la correction sans l'appliquer. Autorisation de code limitée à l'instrumentation temporaire.
- **[FAIT]** Branche `master`, HEAD `1b07957`, arbre non propre ; aucun staging, commit, push, fetch, merge ou rebase ; état distant **[INCONNU]**.
- **[FAIT]** Serveur dédié GTNH 2.9.2, Forge 10.13.4.1614, Java 8, monde `world-p3-10`, joueur `Dreeper160`.

**B. Résumé des travaux**

- **[FAIT]** Instrumentation temporaire `src/main/java/com/miyabi/companions/debug/CompanionTrace.java` : traces de `interact` (avec pile), `publish`/`apply`, `attackEntityFrom`, `knockBack`, `onLivingUpdate`, `setPositionAndUpdate`, état des blocs autour de l'entité.
- **[FAIT]** Build `./gradlew spotlessApply --offline` puis `./gradlew build --offline` : **BUILD SUCCESSFUL**, 167 tests, bytecode 52. Jar instrumenté `miyabicompanions-1b07957-master+1b079575e0-dirty.jar`, 129 487 octets, SHA-256 `a4f4758d579358499d950a0d5dd17aaaf7c2489df237fc1154efb79e6db33a88` ; ancien jar sauvegardé dans `server-t4-t6/jars/miyabicompanions-p3-10-before-trace.jar`, jar instrumenté dans `server-t4-t6/server/mods/miyabicompanions-p3-10.jar`.
- **[FAIT] P3-10-06 — cause exacte.** Un clic droit à 22:37:33 produit **deux** `EntityCompanion.interact` au tick 413457, même entité 20469, même joueur, même position : deux `PUBLISH INTERACTED` et quatre `APPLY` (attention 610→860 puis 860→1000, confort 698→723 puis 723→748). Les deux piles passent par `NetHandlerPlayServer.func_147340_a` et par Backhand 1.8.18 `wrapOperation$zdp000$backhand$checkOffhandInteract`, aux lignes **1995** (main hand) puis **1991** (off hand). Backhand 1.8.18 est présent dans GTNH 2.9.2 ; son client parcourt les deux mains sur un clic d'entité. **[HYPOTHÈSE]** deux paquets `C02PacketUseEntity` (main puis off), le nombre exact de paquets n'a pas été tracé ; le changement de branche prouve le changement d'état de main. Ce n'est pas un défaut du tampon ni de `SimulationPilot`.
- **[FAIT] P3-10-07 — cause exacte.** Le second test, à 22:56:20–22:56:29, donne **`DamageSource.drown` (noyade)**, `amount=2.00`, `sourceEntity=null`, `eyeBlock=id=9,name=tile.water,meta=3`, `inside=false`, `collH=true collV=true`, position `(752.250,87.000,-340.250)`, profil `232335ff-d951-4c74-8321-ac22dcf695d9`, entité 290571. Santé 20→18→16→…→2 ; mort à 22:56:32 (`entité 290571 retirée : profil dans l'état DEATH`). Chaque dégât publie `DANGER` d'intensité 20 ; sécurité 800→640→480→320→160→0. **La qualification « suffocation » du A3 n'est pas confirmée : le test reproductible donne `drown` ; pour l'incident initial, le bloc d'origine n'est plus présent, donc le type exact reste [HYPOTHÈSE] (noyade probable).** Le compagnon n'a pas d'IA de natation, reste immergé et l'air s'épuise.
- **[FAIT]** Le premier test, en air libre à `(752.5,87,-342.5)`, n'a pas reproduit : `DAMAGE type=player`, `KNOCKBACK afterMotion=(-0.400,0.361,0.017)`, `inside=false`, aucun `inWall`/`drown` ; il prouve seulement que le KO dépend du milieu.
- **[FAIT]** Profil d'incident `47f42174-4d7f-4190-af74-a802f8967bac` : dernière position `(708,72,-351)`, foyer `(709,93,-352)`, besoins confort 13 / sécurité 87 / peur 83, état `ADMIN`. Inspection lecture seule de `r.1.-1.mca`, chunk (44,-22), section Y=4 : à `(708,72,-351)` le bloc est **air**, herbe en y=71, feuilles en y=74-75. La sauvegarde a été écrite à 22:44, après l'incident ; le bloc/fluide d'origine (probablement de l'eau) n'y est plus. **[HYPOTHÈSE]** le compagnon était dans une poche d'eau à y=72, d'où la noyade, puis l'eau a été retirée ou a changé.
- **[FAIT]** Le compagnon de test `37b0d4ab-bcea-44d1-8854-95551123c4dd` (entité 20469) a été retiré à 22:49:05 (`entité 20469 retirée ; profil ... ADMIN`). Le compagnon `232335ff...` est mort par noyade ; son profil est `DEATH`. L'instrumentation est **toujours installée** sur le serveur.

**C. Modifications du code**

- **[FAIT]** Nouveau : `src/main/java/com/miyabi/companions/debug/CompanionTrace.java` (instrumentation temporaire, à retirer).
- **[FAIT]** Modifiés : `EntityCompanion.java` (appels de trace et overrides temporaires `attackEntityFrom`, `knockBack`, `onLivingUpdate`, `setPositionAndUpdate`), `SimulationHandler.java` (`reset` au chargement, trace `publish`), `NeedsSystem.java` (traces avant/après pour `INTERACTED` et `DANGER`).
- **[FAIT]** Aucune correction fonctionnelle ; aucune logique de jeu changée. `CompanionTrace` ne modifie aucun état et journalise uniquement des faits.

**D. Architecture et sécurité**

- **[FAIT]** Instrumentation uniquement serveur (`!worldObj.isRemote`) ; aucune classe client, aucun paquet réseau, aucune dépendance nouvelle, aucun appel sortant.
- **[FAIT]** Les traces contiennent identifiants, positions, blocs, ticks et piles ; aucun secret. Elles vont dans `logs/fml-server-latest.log`, pas dans `latest.log`.
- **[FAIT]** La compatibilité Backhand est constatée ; aucune dépendance à Backhand n'est ajoutée au mod.

**E. Tests et vérifications**

- **[FAIT]** `./gradlew spotlessApply --offline` puis `./gradlew build --offline` : BUILD SUCCESSFUL, 167 tests, bytecode 52 ; jar instrumenté de 129 487 octets, SHA-256 `a4f4758d...`, contenant `CompanionTrace.class`.
- **[FAIT]** Serveur arrêté proprement, redémarré avec le jar instrumenté : `Done (9.631s)!`, port 25565 en écoute ; traces dans `logs/fml-server-latest.log`.
- **[FAIT]** Double clic : deux `INTERACT` au tick 413457, deux `PUBLISH`, quatre `APPLY` ; preuve du doublon.
- **[FAIT]** P3-10-07 : lignes `DAMAGE #1/#2/#3/#5/#10 type=drown amount=2.00` (les autres sont filtrées par `DAMAGE_LOG_EVERY=5`), `eyeBlock=water`, mort à 22:56:32 ; preuve du type exact.
- **[FAIT]** Ce que ces tests prouvent : le double appel et le type `drown`. Ce qu'ils ne prouvent pas : le nombre exact de paquets, le bloc/fluide exact de l'incident initial (sauvegarde modifiée), l'absence de régression (aucune correction appliquée).

**F. Problèmes et limites**

- **[PROPOSITION] P3-10-06** : ajouter dans `EntityCompanion.interact` un garde transitoire par couple (UUID du joueur, `worldObj.getTotalWorldTime()`), conserver `return false`, ne rien persister en NBT. Non appliqué ; autorisation distincte requise.
- **[PROPOSITION] P3-10-07** : le type exact étant `drown`, ajouter une flottabilité serveur (remontée douce en eau) et/ou annuler `DamageSource.drown` dans `attackEntityFrom` pour les compagnons. Choix de conception à valider ; non appliqué.
- **[FAIT]** L'instrumentation doit être retirée après accord ; le jar instrumenté est encore installé. Le profil `232335ff...` est `DEATH` ; le profil `47f42174` reste `ADMIN`.
- **[FAIT]** Aucun test de non-régression après correction, puisque aucune correction n'est appliquée.

**G. Git**

- **[FAIT]** Branche `master`, HEAD `1b07957`, arbre non propre ; fichiers d'instrumentation modifiés/non suivis ; aucun staging, commit, push, fetch, merge, rebase ; état distant **[INCONNU]**. `RAPPORT.md` et `CURRENT_STATE.md` modifiés par cet addendum, non commités.

**H. Revue externe ou décision de l'utilisateur**

- **[FAIT]** Aucun reviewer externe actif ; l'utilisateur est le décideur final. Aucune autorisation de correction fonctionnelle n'a été donnée. Les corrections P3-10-06 et P3-10-07 restent **[PROPOSITION]**.

**Compte rendu pédagogique Java**

- **[FAIT]** `DamageSource.drown` est un singleton statique de `DamageSource` ; dans `EntityLivingBase`, l'air (300 ticks = 15 s) se vide, puis `attackEntityFrom(DamageSource.drown, 2.0F)` est appelé toutes les 20 ticks. `isInWater()` et `eyeBlock=water` expliquent le cas ; `inside=false` écarte `inWall`.
- **[FAIT]** La correction doit rester serveur (`!worldObj.isRemote`) ; `motionY` est un `double` ; le dedupe utilise `UUID` et `long`, disponibles en Java 8 ; aucun NBT, aucune dépendance nouvelle. Backhand 1.8.18 est un mod GTNH existant ; le double appel vient du client main/offhand.
- **[FAIT]** Build Java 8 (`bytecode 52`), 167 tests, GTNH 2.9.2 ; aucune correction fonctionnelle appliquée.

**Périmètre de revue**

- Vérifier les deux piles Backhand et l'absence de dédoublonnage ; vérifier les lignes `DAMAGE type=drown`, la position et l'eau ; confirmer que la qualification « suffocation » du A3 doit être remplacée par `drown` pour le mécanisme reproduit, l'incident initial restant [HYPOTHÈSE] ; statuer sur le dedupe P3-10-06 et sur la flottabilité/immunité `drown` P3-10-07 avant toute application.
