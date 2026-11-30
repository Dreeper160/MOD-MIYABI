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
| `INT-20261130-04` | 2026-11-30 | Relecture B1/B3, correction déconnexion et doublons, build et installation T4 ; archivage de `INT-20261129-18` | en attente |
| `INT-20261130-03` | 2026-11-30 | Corrections B1 (position du compagnon) et B3 (configuration) ; tests ciblés ; archivage de `INT-20261129-17` | en attente |
| `INT-20261130-02` | 2026-11-30 (phase C) | Passage en `STORE`, chunk claiming ServerUtilities activé, redémarrage `Done (9.389s)!`, profil `b01d3675` préparé (`NONE`, entité `47` au foyer) ; archivage de `INT-20261129-16` | en attente |
| `INT-20261130-01` | 2026-11-30 (session ouverte le 29) | Campagne T4 sur serveur GTNH 2.9.2 Java 8 hors-ligne : T4-01 et T4-02 validés, T4-03 validé avec compte à rebours observé et chunk loader Railcraft ; archivage de `INT-20261129-15` | en attente |
| `INT-20261129-20` | 2026-11-29 après l'autorisation EULA | Serveur GTNH 2.9.2 Java 8 lancé en mode hors-ligne pour T4 : EULA acceptée, `online-mode=false`, `ops.json` prérempli pour les deux pseudos, démarrage `Done (44.152s)!` ; archivage de `INT-20261129-14` | en attente |
| `INT-20261129-19` | 2026-11-29 après le runbook T4 | Serveur GTNH 2.9.2 Java 8 préparé pour T4/T6 : pack officiel, jar, configuration `STAY`, `server.properties`, EULA laissée à `false` ; archivage de `INT-20261129-13` | en attente |

---

# INT-20261130-04 — Relecture B1/B3, déconnexion et doublons, installation T4

## Périmètre de revue

- **[DÉCISION]** Demande utilisateur : relire B1/B3, notamment le chemin réel de déconnexion et les doublons ; corriger les problèmes trouvés, construire le jar, l'installer sur le serveur T4 et guider les retests GO_HOME / T4-09.
- **[FAIT]** Code : `src/main/java/com/miyabi/companions/lifecycle/CompanionLifecycle.java`. Tests : `src/test/java/com/miyabi/companions/lifecycle/CompanionLifecycleStateTest.java`. B3 a été relu dans `Config.java` et `OwnerOfflinePolicyTest.java` sans modification supplémentaire. Documentation : `RAPPORT.md`, `CURRENT_STATE.md`, archivage de `INT-20261129-18`.
- **[FAIT]** Jar construit dans `build/libs/`, puis remplacé dans `server-t4-t6/server/mods/`. L'ancien jar est sauvegardé dans `server-t4-t6/`, hors `mods/`. Aucun jar client installé, aucun serveur ni monde lancé, aucune configuration de test modifiée.

## A. Informations générales

- **[FAIT]** Date : 2026-11-30 ; Windows 11 ; Java lanceur Temurin `1.8.0_512` ; daemon Gradle configuré Java 25 ; Gradle 9.7.1 (`java -version`, `./gradlew --version`).
- **[FAIT]** Avant : branche `feat/phase1-entity-lang`, HEAD `76c9301`, arbre non propre ; notamment code et tests du cycle de vie non suivis, `Config.java`, `CURRENT_STATE.md` et `RAPPORT.md` déjà modifiés ; aucun changement indexé (`git status --short --branch`, `git diff --cached --stat`).

## B. Résumé des travaux

- **[FAIT]** Lecture des sources locales Minecraft/Forge : `NetHandlerPlayServer.onDisconnect` appelle `ServerConfigurationManager.playerLoggedOut`, lequel émet `FMLCommonHandler.firePlayerLoggedOut` avant le retrait du joueur ; le handler Miyabi enregistré sur le bus FML appelle `onOwnerLoggedOut` avec `player.getUniqueID()`. Cette lecture ne prouve pas un événement réellement observé pendant cette intervention.
- **[FAIT]** Risque découvert : sans revendication, l'ancienne déconnexion prenait la première entité chargée, possiblement un doublon non choisi par le tick. À l'échéance, `findLoadedEntity` pouvait désigner un doublon au lieu de l'entité revendiquée ; `storeAtHome` ne retirait que l'entité désignée et ne libérait la revendication que si elle correspondait.
- **[FAIT]** B3 : la normalisation et la réécriture Forge sont vérifiées par le test de fichier temporaire déjà présent ; aucun nouveau défaut n'a été identifié dans ce chemin. Le test en serveur reste à faire.

## C. Modifications du code

- **[FAIT]** À la déconnexion, sélection prioritaire de la revendication valide ; en son absence, sélection selon l'ordre des dimensions chargées et le plus petit `entityId` de la dimension, en excluant les entités marquées en déchargement. La position de cette entité sert à la décision `GO_HOME`.
- **[FAIT]** Le rangement immédiat ou différé passe à `OWNER_OFFLINE`, remet la position au foyer, libère la revendication et marque mortes les projections chargées du profil. La méthode n'efface pas les entités non chargées ; la garde existante les retire si elles réapparaissent pendant que le profil est `OWNER_OFFLINE`.
- **[FAIT]** Un profil déjà `OWNER_OFFLINE` n'est pas réévalué à une nouvelle déconnexion. Les tests couvrent revendication officielle et doublon, rangement différé, absence de revendication, annulation à la connexion, rangement immédiat, revendication périmée et `STAY`. Les doubles Minecraft sont alloués par réflexion avec `sun.misc.Unsafe` uniquement dans les tests, sans constructeur ni serveur réel.

## D. Architecture et sécurité

- **[FAIT]** Les changements de logique sont côté serveur. Aucune dépendance, API client, communication sortante ou persistance d'échéance ajoutée.
- **[FAIT]** La classe `CompanionLifecycle` du jar a l'en-tête `ca fe ba be 00 00 00 34` : bytecode major 52, vérifié par `unzip -p ... | od -An -tx1 -N8`. Ceci ne prouve pas le chargement de toutes les classes en Java 8.
- **[INCONNU]** Impact réel des parcours des entités au rangement et répercussions avec d'autres mods non mesurés. Les classes Minecraft de test contournent leurs constructeurs et ne reproduisent pas les événements du monde.

## E. Tests et vérifications

- **[FAIT]** Première commande `./gradlew spotlessApply test --tests com.miyabi.companions.lifecycle.CompanionLifecycleStateTest --tests com.miyabi.companions.lifecycle.OwnerOfflinePolicyTest --tests com.miyabi.companions.lifecycle.CompanionRuntimeRegistryTest build -x test --offline` : échec de compilation du test, affectation directe interdite au champ `final` `World.provider`. Le test est corrigé par réflexion ; aucune réussite de test n'est attribuée à cette commande.
- **[FAIT]** Commande finale après les dernières modifications de code et tests : `./gradlew spotlessJavaApply test --tests com.miyabi.companions.lifecycle.CompanionLifecycleStateTest --tests com.miyabi.companions.lifecycle.OwnerOfflinePolicyTest --tests com.miyabi.companions.lifecycle.CompanionRuntimeRegistryTest build --offline` ; `BUILD SUCCESSFUL`, 26 tests ciblés (10 + 7 + 9), zéro échec ou test sauté, `spotlessCheck` et Checkstyle exécutés. Le filtre limite les tests ; ce n'est pas une campagne complète.
- **[FAIT]** Jar compilé et installé : `miyabicompanions-76c9301-feat-phase1-entity-lang+76c93014d2-dirty.jar`, 70 092 octets, SHA-256 `d9594cb0cdd2d1ebdc1d522a47f109f92b683b0924678fe40fd2ec78897f76ab` aux deux emplacements (`sha256sum`, `cmp`). Ancien jar sauvegardé : `server-t4-t6/miyabicompanions-before-INT-20261130-04.jar`, 69 106 octets, SHA-256 `826b8a549f727c4bc01c008cd8de2bf6e055c426561f24fda535d50b8282b4ff`.
- **[FAIT]** `netstat -ano -p tcp` ne montre aucun listener sur 25565 avant copie ; ce contrôle ne détecte pas nécessairement un serveur arrêté ou actif sur un autre port. Aucun serveur démarré, aucun événement Forge réel, aucune connexion, aucun retest T4 effectués ici.

## F. Problèmes et limites

- **[FAIT]** La configuration T4 reste `STAY`, délai 200. T4-09 nécessite `BOGUS` et un démarrage ; l'écriture attendue est `GO_HOME`. Le retest GO_HOME nécessite une entité chargée à plus de quatre blocs et un chunk maintenu chargé.
- **[FAIT]** Le jar client n'a pas été installé ; même nom ne signifie pas même contenu. L'utilisateur doit utiliser le jar construit correspondant côté client pour les retests.
- **[INCONNU]** Source du ticket Forge `Teleport` B2 et comportement B5 à `stop` ; T4-08 conserve sa limite de délai non persisté. Aucun de ces sujets n'a été modifié.
- **[INCONNU]** État réel du monde, résidus de doublons déchargés et absence globale de régressions. Les doubles n'établissent pas le comportement réel Forge ni la compatibilité avec le modpack.

## G. Git

- **[FAIT]** Après : branche `feat/phase1-entity-lang`, HEAD `76c9301`, arbre toujours non propre ; les travaux préexistants sont conservés. Fichiers de l'intervention : `CompanionLifecycle.java`, `CompanionLifecycleStateTest.java`, `RAPPORT.md`, `CURRENT_STATE.md`, archive `reports/INT-20261129-18.md` ; jar et sauvegarde dans `server-t4-t6/` ignoré.
- **[FAIT]** Aucun staging, commit, push, fetch, merge, rebase ni changement de branche ; aucun changement indexé. Synchronisation distante **[INCONNU]** sans fetch.

## H. Revue externe (Cline)

- **[INCONNU]** Revue indépendante en attente : vérifier l'ordre des événements et des dimensions, la sélection en présence de revendications/doublons et entités en déchargement, le rangement immédiat/différé et les doubles non chargés, la faisabilité des tests avec `Unsafe`, ainsi que B3 et les retests réels T4.

## Addendum A1 — 2026-11-30 — T4-09 et préparation GO_HOME

- **[DÉCISION]** Après l'intervention ci-dessus, l'utilisateur confirme la copie du jar client et autorise l'écriture temporaire de `BOGUS` et le démarrage du serveur T4 pour T4-09 puis la préparation de GO_HOME.
- **[FAIT]** Avant lancement, la configuration serveur contenait `STAY`, délai 200, et `sha256sum server-t4-t6/server/mods/*miyabicompanions*.jar` donnait `d9594cb0cdd2d1ebdc1d522a47f109f92b683b0924678fe40fd2ec78897f76ab` ; aucun listener 25565 vu par `netstat -ano -p tcp`. Branche `feat/phase1-entity-lang`, HEAD `76c9301`, arbre déjà non propre.
- **[FAIT]** Configuration changée en `BOGUS`, puis serveur GTNH lancé dans `server-t4-t6/server` avec `java -Xms6G -Xmx6G -XX:+UseStringDeduplication -XX:+UseCompressedOops -XX:+UseCodeCacheFlushing -Dfml.readTimeout=180 -Duser.language=en -jar forge-1.7.10-10.13.4.1614-1.7.10-universal.jar nogui` ; journal : Java Temurin `1.8.0_512`, Forge `10.13.4.1614`, 296 mods chargés, `Done (7.574s)!` à 18:14:40. Le listener observé est `0.0.0.0:25565`, PID Java 8120 ; serveur en `online-mode=false`, non sécurisé hors réseau de confiance.
- **[FAIT]** `grep -E 'ownerOfflinePolicy|ownerOfflineGoHomeDelayTicks' server-t4-t6/server/config/miyabicompanions.cfg` : `S:ownerOfflinePolicy=GO_HOME` et délai 200 après le preInit Miyabi. `miyabi debug stats` depuis la console à 18:16:55 : cycle actif, données écrivables oui, 6 profils, 2 revendications, 0 propriétaire en ligne, 0 rangement en attente ; T4-09 validé pour ces critères. Aucun dossier `server/crash-reports` présent au contrôle ; le journal comprend des erreurs de mods tiers pendant le chargement, sans preuve ici d'un lien Miyabi.
- **[FAIT]** `miyabi debug lifecycle b01d3675-9e2c-4467-9446-28af70f16017` à 18:17:11 : `NONE`, foyer dim 0 `(550,168,-343)`, position `(550,161,-343)`, entité 47 revendiquée, chunk chargé, propriétaire hors ligne, aucune échéance. La distance enregistrée est de 7 blocs ; aucune déconnexion GO_HOME ni observation de compte à rebours n'a encore eu lieu dans cette reprise.
- **[FAIT]** Aucun code ni dépendance modifié pendant cet addendum ; seuls `server/config/miyabicompanions.cfg` (puis réécriture Forge) et les données/logs produits par l'exécution du serveur sont concernés, ainsi que ce rapport. Aucun commit, staging, fetch ou changement de branche ; état distant **[INCONNU]**. Serveur laissé en fonctionnement pour la suite de T4.
- **[INCONNU]** T4-03 sur le nouveau jar et absence de doublons réels restent à vérifier après connexion puis déconnexion. Les échéances ne sont pas persistées ; B2 et B5 restent ouverts.

## Addendum A2 — 2026-11-30 — Vérification du jar client en lecture seule

- **[DÉCISION]** L'utilisateur demande si le jar utilisé jusque-là suffit et propose de vérifier son instance Prism.
- **[FAIT]** `sha256sum` sur les fichiers Miyabi du dossier `C:/Users/Ulrich/AppData/Roaming/PrismLauncher/instances/GT New Horizons 2.9.2/.minecraft/mods` et de `server-t4-t6/server/mods` : un jar trouvé dans chaque dossier, de même nom `miyabicompanions-76c9301-feat-phase1-entity-lang+76c93014d2-dirty.jar` ; empreinte client `826b8a549f727c4bc01c008cd8de2bf6e055c426561f24fda535d50b8282b4ff` et serveur `d9594cb0cdd2d1ebdc1d522a47f109f92b683b0924678fe40fd2ec78897f76ab`. Le jar client trouvé correspond à l'empreinte de l'ancien jar indiquée en E ; son nom identique ne garantit pas le même contenu.
- **[FAIT]** `sha256sum` sur `build/libs/miyabicompanions*.jar` : le jar sans suffixe `-dev` ni `-sources` de même nom que ci-dessus a l'empreinte `d9594cb0cdd2d1ebdc1d522a47f109f92b683b0924678fe40fd2ec78897f76ab`, identique au serveur. Aucun fichier de l'instance client n'a été modifié ; aucun nouveau test en jeu n'a été effectué.
- **[FAIT]** `process_list` et `process_read` : le processus serveur PTY `d42bc623-e9c1-4b95-9d42-629f63ee3cf7` n'est pas terminé, sans nouvelle sortie depuis le curseur 351093. Cela ne vérifie pas l'état du joueur ni le fonctionnement en jeu.
- **[FAIT]** Branche `feat/phase1-entity-lang`, arbre déjà non propre avant cet addendum ; `git diff --cached --stat` vide. Seul `RAPPORT.md` est modifié pour consigner cette vérification ; aucune opération Git modifiante. État distant **[INCONNU]**.
- **[INCONNU]** Copie du nouveau jar et redémarrage du client non constatés ; T4-03 et l'unicité réelle restent à vérifier après préparation du client.

## Addendum A3 — 2026-11-30 — Préconditions du retest GO_HOME

- **[DÉCISION]** L'utilisateur indique être connecté ; préparation du retest T4-03 déjà autorisé, sans demander sa déconnexion avant vérification des préconditions.
- **[FAIT]** Dans l'instance Prism `GT New Horizons 2.9.2`, `sha256sum` sur le jar Miyabi trouvé dans `.minecraft/mods` indique `d9594cb0cdd2d1ebdc1d522a47f109f92b683b0924678fe40fd2ec78897f76ab`, empreinte identique au jar serveur et au build indiqués en E. Aucun fichier client modifié par l'agent ; cela ne prouve pas à lui seul quel fichier a été chargé au lancement du client.
- **[FAIT]** Console serveur : `Dreeper160 joined the game` à 18:38:56. Fichier de configuration serveur : `S:ownerOfflinePolicy=GO_HOME`, `I:ownerOfflineGoHomeDelayTicks=200`. `miyabi debug lifecycle b01d3675-9e2c-4467-9446-28af70f16017` à 18:39:54–56 : propriétaire en ligne, état `NONE`, foyer dim 0 `(550,168,-343)`, dernière position `(550,161,-343)`, entité vivante et revendiquée 47, chunk `(34,-22)` chargé, aucun rangement en attente. Distance entre les positions affichées : 7 blocs.
- **[FAIT]** `dump_chunkloaders 0` à 18:40:44 : ticket `Teleport` `[33,-21] (size: 9)`, déjà identifié comme recouvrant le chunk `(34,-22)` à l'addendum de l'intervention `INT-20261130-02` ; le ticket de taille 1 ServerUtilities observé historiquement ne figure pas dans cette sortie. La source et la persistance du ticket `Teleport` sont **[INCONNU]** ; le maintien effectif du chunk après déconnexion n'est pas encore établi. La console signale à 18:40:45 un retard de 43 410 ms ; la durée murale des 200 ticks peut donc différer des 10 secondes théoriques à 20 TPS.
- **[FAIT]** `miyabi debug stats` à 18:40:54 : cycle actif, données écrivables, un propriétaire en ligne, zéro rangement en attente. Aucun code ou fichier de configuration modifié durant cette vérification ; seul `RAPPORT.md` est mis à jour. La branche est `feat/phase1-entity-lang`, l'arbre était déjà non propre avant l'addendum ; aucune opération Git modifiante, état distant **[INCONNU]**.
- **[INCONNU]** Déconnexion réelle et observations post-déconnexion non effectuées ; les échéances intermédiaires ne peuvent être considérées comme observées sans relevé effectif. Revue externe indépendante toujours en attente.

## Addendum A4 — 2026-11-30 — Retest T4-03 `GO_HOME` sur le nouveau jar

- **[DÉCISION]** L'utilisateur confirme sa déconnexion ; relevé des états par la console serveur, sans action en jeu de l'agent.
- **[FAIT]** Journal serveur : `Dreeper160 lost connection: … Disconnected` puis `Dreeper160 left the game` à 18:42:23.
- **[FAIT]** `miyabi debug lifecycle b01d3675-9e2c-4467-9446-28af70f16017` à 18:42:30 : état `NONE`, propriétaire hors ligne, entité 47 vivante et revendiquée, chunk `(34,-22)` chargé, dernière position `(550,161,-343)`, foyer `(550,168,-343)`, `rangement GO_HOME : dans 54 tick(s)`. Le compte à rebours est donc bien déclenché à la déconnexion et déjà entamé au premier relevé.
- **[FAIT]** Même commande à 18:42:54 : état `OWNER_OFFLINE`, dernière position `(550,168,-343)` égale au foyer, `revendication: aucune`, `entité vivante : aucune`, `rangement GO_HOME : aucun`, chunk toujours chargé. Le rangement différé s'est donc exécuté ; aucune entité n'est restée dans le chunk chargé. L'intervalle entre la déconnexion (18:42:23) et la fin du délai est d'environ 24 s, cohérent avec un serveur en retard (`Running 43410ms behind` à 18:40:45) : 200 ticks ne valent pas 10 s réelles à TPS dégradé.
- **[FAIT]** `miyabi debug stats` à 18:43:02 : profils 6, revendications 0, file 0, propriétaires en ligne 0, rangements en attente 0, états `NONE=0 | UNLOAD=0 | OWNER_OFFLINE=3 | DEATH=3 | ADMIN=0`. À 18:40:54, avant la déconnexion, les mêmes statistiques donnaient `NONE=2 | UNLOAD=1 | OWNER_OFFLINE=0`. Deux profils d'autres propriétaires sont donc passés à `OWNER_OFFLINE` pendant la session ; la cause exacte est **[INCONNU]** (déchargement de chunk ou balayage périodique non instrumenté) et ce point mérite une revue indépendante.
- **[FAIT]** `dump_chunkloaders 0` à 18:43:16 : seul le ticket `Teleport` `[33,-21] (size: 9)` est listé ; le ticket ServerUtilities `[34,-22] (size: 1)` observé lors de l'intervention `INT-20261130-02` n'apparaît pas. Le chunk du foyer reste néanmoins chargé (champ `chunk lastKnown : chargé` du relevé de 18:42:54), ce qui établit que l'absence d'entité n'est pas due à un déchargement.
- **[FAIT]** `grep -nE 'miyabi|Miyabi|Exception|ERROR' latest.log` : aucune exception ni erreur ; seules les sorties INFO des commandes Miyabi ressortent. Ceci ne couvre pas les erreurs des autres mods au chargement, déjà signalées.
- **[FAIT]** Aucun code ni configuration modifié pendant ce relevé ; seul `RAPPORT.md` est mis à jour. Branche `feat/phase1-entity-lang`, arbre déjà non propre ; aucune opération Git ; état distant **[INCONNU]**.
- **[INCONNU]** Unicité après reconnexion non vérifiée à ce stade : elle exige un retour en jeu et `miyabi debug nearby`/`scan` côté joueur. T4-09 avait été validé à l'addendum A1 ; T4-03 est validé ici pour les états observés sur le nouveau jar.

## Addendum A5 — 2026-11-30 — Reconnexion après GO_HOME et correction de A4

- **[FAIT]** Correction de l'addendum A4 : `miyabi debug owner Dreeper160` à 18:47:38 liste les **six** profils du monde comme appartenant tous à `b7944779-8098-3f12-b544-82a1b32a256c`. L'affirmation « deux profils d'autres propriétaires » était donc erronée ; il s'agissait de deux autres profils du même joueur. Le passage de `OWNER_OFFLINE=3` à `OWNER_OFFLINE=0` après reconnexion est cohérent avec une restauration des profils du propriétaire, mais le mécanisme exact reste **[INCONNU]** faute d'instrumentation.
- **[FAIT]** Journal serveur : `Dreeper160 joined the game` à 18:45:43, position de connexion `(5550.5, 79.0, 100.5)`, soit à plusieurs milliers de blocs du foyer `(550, 168, -343)`. Les commandes `miyabi debug nearby` et `scan` exécutées à cette position portent sur un rayon autour du joueur et ne peuvent donc pas voir le compagnon du foyer ; leur sortie exacte n'a pas été transmise et n'est pas visible dans le journal serveur.
- **[FAIT]** `miyabi debug lifecycle b01d3675-9e2c-4467-9446-28af70f16017` à 18:47:21 : état `NONE`, propriétaire en ligne, `revendication: entité 56206, dim 0`, `entité vivante : entité 56206 dim 0`, dernière position `(550, 161, -343)`, chunk chargé, aucun rangement. L'entité 47 supprimée par `GO_HOME` n'existe plus ; une entité unique a été recréée depuis le profil à la reconnexion.
- **[FAIT]** `miyabi debug stats` à 18:47:22 : profils 6, revendications 2, file 0, propriétaires en ligne 1, rangements en attente 0, états `NONE=2 | UNLOAD=1 | OWNER_OFFLINE=0 | DEATH=3 | ADMIN=0`. `miyabi debug owner Dreeper160` à 18:47:38 : une revendication par profil vivant (`56205` pour `0d626e40…` en `(251, 114, -344)`, `56206` pour `b01d3675…` en `(550, 161, -343)`), les quatre autres profils sans revendication.
- **[INCONNU]** Unicité absolue non établie : une entité en double non revendiquée ne serait pas visible dans `debug lifecycle` ni dans `debug owner`. La vérification exige `miyabi debug nearby`/`scan` à proximité du compagnon, donc près de `(550, 168, -343)`. Aucun test de déplacement ni de changement de dimension effectué ici.
- **[FAIT]** Aucun code ni configuration modifié ; seul `RAPPORT.md` est mis à jour. Branche `feat/phase1-entity-lang`, arbre déjà non propre ; aucune opération Git ; état distant **[INCONNU]**.

## Addendum A6 — 2026-11-30 — Clôture du retest : unicité observée

- **[FAIT]** Journal serveur à 18:50:36 : `[Dreeper160: Teleported Dreeper160 to 550.5,168.5,-342.5]`, à côté du foyer du compagnon.
- **[FAIT] (rapport utilisateur, non recoupé par un journal)** `miyabi debug nearby 32` exécuté à cette position répond **1 compagnon**. La sortie des commandes de joueur n'est pas écrite dans `latest.log` (`grep` sur `issued server command` et `miyabi` ne montre que les commandes console) ; cette observation n'a donc pas pu être vérifiée indépendamment par l'agent et repose sur le compte rendu de l'utilisateur.
- **[FAIT]** `miyabi debug lifecycle b01d3675…` à 18:52:03 après l'arrivée du joueur : état `NONE`, `revendication: entité 56206`, `entité vivante : entité 56206`, inchangé depuis 18:47:21 — aucun respawn supplémentaire déclenché par le chargement du chunk autour du joueur. `miyabi debug stats` à 18:52:04 : revendications 2, rangements en attente 0, états `NONE=2 | UNLOAD=1 | OWNER_OFFLINE=0 | DEATH=3`.
- **[FAIT]** Bilan des retests sur le jar `d9594cb…` : T4-09 validé (addendum A1), T4-03 validé (addendum A4), unicité au foyer observée après reconnexion (présent addendum). Le jar client de l'instance Prism porte la même empreinte que le jar serveur (addendum A3).
- **[INCONNU]** T4-08 (échéances non persistées) reste non concluant par conception ; B2 (ticket `Teleport` de taille 9, source inconnue) et B5 (comportement à `stop`) restent ouverts ; aucun test à deux joueurs simultanés, aucun changement de dimension, aucun crash provoqué, aucune mesure de performance.
- **[FAIT]** Seul `RAPPORT.md` est modifié ; aucun code, aucune configuration, aucun fichier client. Branche `feat/phase1-entity-lang`, arbre déjà non propre ; aucune opération Git ; état distant **[INCONNU]**. Serveur toujours en fonctionnement, à arrêter sur décision de l'utilisateur.

## Addendum A7 — 2026-11-30 — T5-02, T5-07 et faisabilité de T6-01

- **[DÉCISION]** L'utilisateur demande d'exécuter T5-02 et T5-07 depuis la console, de consigner les résultats, puis de vérifier si le monde `test phase 2` contient encore des entités Phase 1 non migrées.
- **[FAIT]** T5-02 : `miyabi debug owner Dreeper160` à 18:47:38 liste 6 profils avec leurs résumés ; `miyabi debug owner JoueurInconnu` à 18:56:52 répond `That player cannot be found` (message vanilla), sans crash.
- **[FAIT]** T5-07, cinq commandes à 18:56:52 : `debug profile 00000000-…` → `profil inconnu 00000000-0000-0000-0000-000000000000` ; `debug profile pas-un-uuid` → erreur d'usage ; `debug lifecycle 00000000-…` → `profil inconnu` ; `debug despawn 00000000-…` → `profil inconnu` ; `debug profile` sans argument → erreur d'usage. Aucune création de profil : `miyabi debug stats` à 18:57:29 affiche toujours `profils 6 | legacy 0 | revendications 2`. `grep` sur `latest.log` depuis 18:56 : aucune exception ; aucun dossier `crash-reports`. T5-02 et T5-07 sont **OK** pour ces critères.
- **[FAIT]** Analyse hors jeu, en lecture seule, des deux mondes avec un script Python temporaire hors dépôt (`%TEMP%/miyabi_scan_phase1.py`, parseur NBT minimal) : `test phase 2` → 3 741 chunks, 199 entités, **1** entité `miyabicompanions.MiyabiCompanion` en `(-40.1, 4.0, -72.4)`, UUID `0d0e567e-020d-4a59-9092-0168cf246009` ; `.dat` = 1 profil, celui de cet UUID, `drapeaux 0`. `test phase 2(2)` → 3 303 chunks, 227 entités, **2** entités en `(2009.5, 4.0, 2008.5)` et `(2007.5, 4.0, 2006.5)`, UUID `33f5d4e1-…` et `a6e4433e-…` ; `.dat` = 3 profils (dont `38a22870-…`, état 4 = `ADMIN`), `drapeaux 0` partout.
- **[FAIT]** Conclusion : chaque entité Miyabi sauvegardée possède un profil existant, et aucun profil ne porte le drapeau `LEGACY_ADOPTED` (`0x1`) exigé par T6-01. **Aucun candidat de migration** dans ces deux mondes ; T6-01 n'est pas réalisable tel quel.
- **[FAIT]** Deux défauts du script ont été corrigés avant de conclure : l'offset de région se lit sur 3 octets et non 4 (0 chunk lu au premier essai), et la liste `profiles` est sous la clé `data` écrite par `MapStorage`. Le premier résultat « 0 entité » a donc été écarté et non publié comme constat.
- **[INCONNU]** Le scan ne voit que les chunks sauvegardés sur disque ; une entité d'un chunk jamais sauvegardé ne serait pas détectée. Aucun fichier de monde n'a été modifié : lecture seule, hors du dépôt.
- **[PROPOSITION]** Pour rendre T6-01 possible : créer un monde Phase 1 avec `build/libs/miyabicompanions-f78ad5d.jar` (protocole §4.2), y invoquer un compagnon, sauvegarder, copier le monde, puis restaurer le jar courant. Cela remplace temporairement le jar dans `mods/` de l'instance Prism et exige une décision explicite de l'utilisateur.
- **[FAIT]** Aucun code ni configuration modifiés ; seuls `RAPPORT.md` et `CURRENT_STATE.md` sont mis à jour. Branche `feat/phase1-entity-lang`, arbre déjà non propre ; aucune opération Git ; état distant **[INCONNU]**.

## Addendum A8 — 2026-11-30 — T3-05 mort du compagnon (serveur T4)

- **[DÉCISION]** L'utilisateur autorise la séquence T5-05, T3-05, T3-07, T6-04 sur le serveur T4 avec vérifications console, puis signale la mort du compagnon en jeu.
- **[FAIT]** Journal serveur : `Set own game mode to Survival Mode` à 19:12:28, puis à 19:12:39 le WARN `[miyabicompanions]: Miyabi Companions : entité 56206 retirée : profil dans l'état DEATH ; aucune projection vivante attendue`.
- **[FAIT]** `miyabi debug lifecycle b01d3675-9e2c-4467-9446-28af70f16017` à 19:13:24 : état `DEATH`, `revendication: aucune`, `entité vivante : aucune`, `chunk lastKnown : chargé`, `rangement GO_HOME : aucun`, dernière position `(549, 161, -343)`, foyer inchangé `(550, 168, -343)`.
- **[FAIT]** `miyabi debug stats` à 19:13:24 : `profils 6 | legacy 0 | revendications 1`, états `NONE=1 | UNLOAD=1 | OWNER_OFFLINE=0 | DEATH=4 | ADMIN=0`. La revendication est passée de 2 à 1 et `DEATH` de 3 à 4 : le profil a bien basculé, sans doublon ni entité résiduelle.
- **[FAIT]** Environ 45 s après la mort, avec le chunk du foyer toujours chargé, aucune réapparition n'est observée (`entité vivante : aucune`).
- **[INCONNU]** La persistance de `DEATH` après redémarrage du serveur, exigée par T3-05, n'a pas encore été vérifiée : elle le sera au prochain arrêt/relance.
- **[FAIT]** T5-05 (`debug scan`) reste **non vérifié** : sa sortie s'affiche uniquement dans le chat du joueur, elle n'est pas écrite dans `latest.log` et n'a pas été transmise. Aucune réussite ne lui est attribuée.
- **[FAIT]** Aucun code ni configuration modifiés ; serveur toujours en fonctionnement avec `S:ownerOfflinePolicy=GO_HOME`. Branche `feat/phase1-entity-lang`, arbre déjà non propre ; aucune opération Git ; état distant **[INCONNU]**.

## Addendum A9 — 2026-11-30 — T3-07 despawn par rayon (vérification console)

- **[DÉCISION]** L'utilisateur exécute `/miyabi spawn` puis `/miyabi despawn 16` sur le serveur T4 et demande une vérification console seule ; il signale en outre avoir invoqué un compagnon mort de chute, d'où une donnée supplémentaire attendue.
- **[FAIT]** Journal serveur à 19:14:48 : WARN `[miyabicompanions]: Miyabi Companions : entité 553265 retirée : profil dans l'état DEATH ; aucune projection vivante attendue`. `Set own game mode to Creative Mode` à 19:14:50.
- **[FAIT]** `miyabi debug stats` à 19:16:23 : `profils 8 | legacy 0 | revendications 1`, `propriétaires en ligne 1`, `rangements GO_HOME en attente 0`, états `NONE=1 | UNLOAD=1 | OWNER_OFFLINE=0 | DEATH=5 | ADMIN=1`. Par rapport à 19:13:24 (`profils 6 | DEATH=4 | ADMIN=0`), deux profils ont été créés : un `DEATH` et un `ADMIN`.
- **[FAIT]** `miyabi debug owner Dreeper160` à 19:16:24 : `3e3c15c3-7a41-4c76-9db6-2379c7e7039f` en état `ADMIN`, position `(550, 161, -342)`, `claim aucune` ; `e3c360be-0452-416f-8dba-911471e44ca2` en état `DEATH`, position `(548, 161, -343)`, `claim aucune`. Les six autres profils sont inchangés ; seule `0d626e40-…` conserve une revendication (entité 56205).
- **[FAIT]** Le profil `ADMIN` est nécessairement celui retiré par `/miyabi despawn 16` : dans le code, seul le despawn administratif écrit cet état. La revendication est bien retombée à 1 et aucune entité ne reste associée à ce profil.
- **[HYPOTHÈSE]** Le profil `DEATH` `e3c360be-…` est celui du compagnon mort de chute signalé par l'utilisateur : il est apparu entre 19:13:24 et 19:16:23, et le WARN de 19:14:48 confirme un retrait pour état `DEATH`. Le lien entre l'entité 553265 et cet UUID n'est pas prouvé par le journal.
- **[INCONNU]** Trois critères de T3-07 ne sont pas vérifiables en console : le message `1 compagnon(s) retiré(s) dans un rayon de 16 blocs` (chat joueur uniquement), l'absence d'entité à proximité (`debug nearby` est réservé à un joueur) et l'absence de réapparition après rechargement de chunk. T3-07 est donc **partiellement vérifié** : `ADMIN` et libération de la revendication observés, le reste non observé.
- **[FAIT]** Aucun code ni configuration modifiés ; `RAPPORT.md` et `CURRENT_STATE.md` mis à jour. Branche `feat/phase1-entity-lang`, arbre déjà non propre ; aucune opération Git ; état distant **[INCONNU]**.

## Addendum A10 — 2026-11-30 — T6-04, arrêt propre et persistance des états DEATH/ADMIN

- **[DÉCISION]** L'utilisateur demande de lancer T6-04 depuis la console, d'arrêter proprement le serveur, de vérifier que les états `DEATH` et `ADMIN` survivent au redémarrage, puis de consigner le résultat.
- **[FAIT]** T6-04, première invocation : `/summon miyabicompanions.MiyabiCompanion 552 162 -345` à 19:18:57, réponse `Object successfully summoned`. Aucun WARN `sans profil après 100 ticks` avant l'arrêt de 19:22:05, soit plus de trois minutes de jeu.
- **[FAIT]** Arrêt n° 1 : `stop` à 19:22:05, sauvegarde des chunks, port 25565 libéré et processus terminé.
- **[FAIT]** Analyse en lecture seule de `world-t4` après cet arrêt : 8 profils dans `data/miyabi_companions.dat`, dont 5 en état 3 (`DEATH`) et 1 en état 4 (`ADMIN`) ; 4 038 chunks lus, 2 entités Miyabi seulement (`4423320e-…` en `UNLOAD`, `0d626e40-…` en `NONE`), aucune trace de l'entité invoquée.
- **[FAIT]** Redémarrage : `Done (13.227s)!` à 19:28:41.
- **[FAIT]** `miyabi debug stats` à 19:29:13 : `profils 8 | legacy 0 | revendications 0 | file 1`, `propriétaires en ligne 0`, états `NONE=1 | UNLOAD=1 | OWNER_OFFLINE=0 | DEATH=5 | ADMIN=1`.
- **[FAIT]** `miyabi debug lifecycle b01d3675-9e2c-4467-9446-28af70f16017` → état `DEATH`, `revendication: aucune`, `entité vivante : aucune`, `chunk lastKnown : chargé` ; `miyabi debug lifecycle 3e3c15c3-7a41-4c76-9db6-2379c7e7039f` → état `ADMIN`, aucune revendication, aucune entité. Les états `DEATH` et `ADMIN` **survivent au redémarrage**.
- **[FAIT]** Les cinq profils `DEATH` du fichier sont `261d8bfc-…`, `968e92de-…`, `b01d3675-…`, `d072f0cd-…` et `e3c360be-…` ; le profil `ADMIN` est `3e3c15c3-…`.
- **[FAIT]** T6-04, seconde invocation, cette fois dans le chunk de spawn : `/summon miyabicompanions.MiyabiCompanion 256 70 -343` à 19:30:21, réponse `Object successfully summoned`. Aucun WARN dans les passages suivants ; `miyabi debug stats` à 19:32:03 affiche toujours `profils 8 | legacy 0 | revendications 1 | file 0`.
- **[FAIT]** Arrêt n° 2 : `stop` traité à 19:32:53 (`Stopping the server`, `Stopping server`, `Saving worlds`, sauvegarde de toutes les dimensions), processus sorti avec le code 0 et plus aucun écouteur sur le port 25565.
- **[FAIT]** Analyse du monde après le second arrêt : toujours 8 profils, `DEATH`=5 et `ADMIN`=1 inchangés ; 4 038 chunks, toujours 2 entités Miyabi, **aucune** trace des deux entités invoquées ; 0 candidat de migration. La persistance des états terminaux est donc vérifiée sur deux arrêts successifs.
- **[FAIT]** Lecture du code : `CompanionLifecycle.processLoadedCompanions` ignore les entités dont `getProfileUuid()` est nul ; pour une entité invoquée, l'UUID aléatoire du constructeur est non nul, `canMigrateLegacy` renvoie faux (`storedProfileUuid == false`) et `handleMissingProfile` devrait donc écrire le WARN puis appeler `setDead()` au 100ᵉ passage. `getProfileUuid()` renvoie bien cet UUID aléatoire.
- **[HYPOTHÈSE]** L'absence de WARN et de trace en sauvegarde indique que l'entité invoquée n'était pas dans `world.loadedEntityList` d'un monde tické pendant les passages du balayage : chunk non chargé ou non tické, ou entité retirée par vanilla avant le 100ᵉ tick. Le mécanisme exact n'est pas prouvé.
- **[FAIT]** `miyabi debug scan` depuis la console répond `commande réservée à un joueur` (19:32:32) : les entités chargées restent inobservables sans joueur, ce qui confirme le blocage de T5-05.
- **[FAIT]** **T6-04 n'est pas concluant** : le retrait automatique après 100 ticks n'a été observé ni sur le chunk du foyer ni sur celui du spawn, et aucune entité invoquée n'a été persistée. Aucun succès ne lui est attribué.
- **[FAIT]** Point de revue : `EntityCompanion.writeEntityToNBT` écrit toujours `MiyabiProfileUuidMost/Least`, y compris pour un UUID venu du constructeur ; si une telle entité était sauvegardée, `readEntityFromNBT` poserait `storedProfileUuid = true` et `canMigrateLegacy` créerait un profil au rechargement, donc un profil orphelin possible. Aucune correction n'a été faite sans autorisation.
- **[HYPOTHÈSE]** La revendication apparue entre 19:29:13 (0) et 19:32:03 (1) correspond à l'entité `0d626e40-…` (profil `NONE`) sortie de la file de réconciliation (`file 1` → `0`) ; le lien n'est pas prouvé par le journal.
- **[FAIT]** Serveur arrêté à la demande ; aucun code ni configuration modifiés ; `RAPPORT.md` et `CURRENT_STATE.md` mis à jour. Branche `feat/phase1-entity-lang`, arbre déjà non propre ; aucune opération Git ; état distant **[INCONNU]**.

## Addendum A11 — 2026-11-30 — Règle de propriété obligatoire consignée (documentation seule)

- **[DÉCISION]** L'utilisateur retient la règle « tout compagnon appartient obligatoirement à un joueur » et demande de la consigner dans `ARCHITECTURE.md` et `ROADMAP.md`, avec les points restant à trancher, sans toucher au code.
- **[FAIT]** `ARCHITECTURE.md` : la ligne `ownerUuid` du tableau §3.1 passe de « `null` = compagnon sauvage/abandonné » à « **obligatoire** » ; ajout de l'invariant **I9** (§4) ; ajout d'un paragraphe « Point à trancher — migration Phase 1 sans propriétaire » après la description de la migration (§4.1) ; nouvelle décision n° 6 dans §10.1 ; deux nouvelles lignes dans le tableau §10.2 (migration sans propriétaire, validation au chargement).
- **[FAIT]** `ROADMAP.md`, Phase 2 : ajout du livrable « invariant de propriété I9 », du critère d'acceptation « aucun profil sans propriétaire ; une création sans joueur est refusée sans crash » et d'un bloc « Points à trancher avant d'implémenter I9 » (migration Phase 1, validation au chargement, obtention du keepsake en survie).
- **[FAIT]** État du code, inchangé : `CompanionSpawn.spawnFor` lie déjà le joueur (`profile.setOwnerUuid(player.getUniqueID())`), et l'objet Miyabi Keepsake comme `/miyabi spawn` passent par cette méthode. Aucun `addSpawn`, `spawnableCreatureList`, `setEgg` ni recette d'artisanat dans `src/main/java` : aucune apparition naturelle n'est possible aujourd'hui.
- **[FAIT]** La règle n'est **pas** encore appliquée par le code : `CompanionProfile.setOwnerUuid(null)` est accepté, `LegacyProfileFactory` documente un propriétaire « éventuel, ou `null` », `ProfileRepository` entretient un index `unowned`, et `CompanionProfileNbt` n'écrit le propriétaire que s'il existe. Un profil sans propriétaire reste donc lisible.
- **[FAIT]** Données existantes : les 8 profils de `world-t4` portent tous `ownerMost`/`ownerLeast` (0 profil sans propriétaire, relevé par script en lecture seule sur `data/miyabi_companions.dat`).
- **[INCONNU]** Les profils des mondes `test phase 2` et `test phase 2(2)` n'ont pas été relus pour leur propriétaire ; leur compatibilité avec I9 n'est pas établie.
- **[FAIT]** Aucun fichier Java, ressource, configuration ou monde modifié ; aucun serveur lancé. Documentation : `ARCHITECTURE.md`, `ROADMAP.md`, `RAPPORT.md`, `CURRENT_STATE.md`. Branche `feat/phase1-entity-lang`, arbre déjà non propre ; aucune opération Git ; état distant **[INCONNU]**.
- **[PROPOSITION]** Prochaine étape, à autoriser séparément : trancher les options (a) refus, (b) attribution administrative ou (c) exception `FLAG_LEGACY_ADOPTED` pour la migration Phase 1, choisir la politique de chargement, puis implémenter I9 avec tests unitaires.

## Addendum A12 — 2026-11-30 — Contrôle des propriétaires et proposition (a) + schéma strict

- **[DÉCISION]** L'utilisateur demande de vérifier en lecture seule les profils des mondes `test phase 2` et `test phase 2(2)`, puis de consigner la recommandation révisée « (a) + schéma strict » comme **proposition à valider**, sans toucher au code.
- **[FAIT]** Contrôle en lecture seule avec un script temporaire hors dépôt (`%TEMP%/miyabi_owners.py`, parseur NBT existant, aucune écriture) : `test phase 2` contient 1 profil (`0d0e567e…`, `NONE`, drapeaux 0) et `test phase 2(2)` en contient 3 (`38a22870…` `ADMIN`, `33f5d4e1…` `NONE`, `a6e4433e…` `NONE`, drapeaux 0). Les **quatre** portent le propriétaire `d91d3518-bedc-4733-9a6e-96ea45969ec0` ; **0 profil sans propriétaire**.
- **[FAIT]** Avec les 8 profils de `world-t4` déjà contrôlés (tous avec propriétaire), le total est de **12 profils contrôlés, 0 sans propriétaire**. Aucun `.dat` connu ne serait invalidé par un propriétaire obligatoire au chargement.
- **[INCONNU]** Le monde `New World` possède aussi un `miyabi_companions.dat` ; il n'a pas été contrôlé (hors demande).
- **[FAIT]** `ARCHITECTURE.md` : le paragraphe « Point à trancher — migration Phase 1 sans propriétaire » (§4.1) porte désormais la **[PROPOSITION]** « (a) + schéma strict », avec la justification (propriétaire écrit au spawn depuis `2dd9a45`), le contrôle 12/12 et les alternatives (b)/(c) écartées ; les deux lignes du tableau §10.2 sont reformulées en « décision à valider ». La règle elle-même reste une **[DÉCISION]** (§10.1, n° 6).
- **[FAIT]** `ROADMAP.md` Phase 2 : le bloc « Points à trancher » devient « Proposition à valider avant d'implémenter I9 » et cite le contrôle 12/12.
- **[FAIT]** Aucun fichier Java, ressource, configuration ou monde modifié ; aucun serveur lancé ; aucune écriture dans les mondes de test (lecture seule des `.dat`).
- **[FAIT]** Documentation mise à jour : `ARCHITECTURE.md`, `ROADMAP.md`, `RAPPORT.md`, `CURRENT_STATE.md`. Branche `feat/phase1-entity-lang`, arbre déjà non propre ; aucune opération Git ; état distant **[INCONNU]**.
- **[PROPOSITION]** Prochaine étape, à autoriser séparément : valider la proposition, puis implémenter (a) + schéma strict avec tests unitaires (`canMigrateLegacy`, lecture/écriture NBT), sans migration de données.

## Addendum A13 — 2026-11-30 — Validation de (a) + schéma strict et état réel de la Phase 2

- **[DÉCISION]** L'utilisateur valide la proposition (a) « refus de migration sans propriétaire » complétée par le schéma NBT strict, et demande si le cas en cours (T6-04) est bien le dernier test de la Phase 2.
- **[FAIT]** `ARCHITECTURE.md` §4.1 déclare désormais une **[DÉCISION]** du 30 nov. 2026, avec le contrôle 12/12 à l'appui ; §10.2 indique « décidée le 30 nov. 2026 ; implémentation à autoriser ». `ROADMAP.md` Phase 2 renomme le bloc en « Décision validée le 30 novembre 2026 — à implémenter ».
- **[FAIT]** **Non, T6-04 n'est pas le dernier test de la Phase 2.** Cas P0 encore ouverts : **T4-04** (reconnexion avant l'échéance ; aucune preuve d'exécution dans `RAPPORT.md`), **T6-01**, **T6-02** et **T6-03** (migration Phase 1, bloqués par l'absence d'un monde Phase 1 créé avec `f78ad5d`), et **T6-04** lui-même, non concluant. Cas P1/P2 ouverts : T3-07 (partiel), T3-08, T4-08 (limite par conception), T5-05, T5-08, T6-05, T6-06, T6-07 et T6-08.
- **[FAIT]** Les critères d'acceptation de la Phase 2 (`ROADMAP.md`) ne sont pas tous démontrés : 100 cycles chargement/déchargement avec `.dat` stable, monde à deux entités de même UUID, et surtout « la migration Phase 1 a été observée sur un vrai monde Phase 1 » (`TEST_PROTOCOL_LOTS_3_6.md` §9.2, point 4).
- **[FAIT]** Contradiction à arbitrer : **T6-06** (P2, protocole ligne 892) attend aujourd'hui « `propriétaire : aucun` » et « l'entité migrée reste vivante et revendiquée ». C'est l'inverse de I9 et de la décision (a). Ce cas devra être marqué **N/A au titre de I9** ou réécrit pour attendre le retrait de l'entité et l'absence de profil. Aucune modification du protocole n'a été faite.
- **[FAIT]** Le lot I9 n'est donc pas « le dernier test » : c'est un ajout de périmètre à la Phase 2 (invariant de persistance), qui demande aussi une mise à jour du protocole et ne dispense d'aucun cas P0 restant.
- **[FAIT]** Aucun fichier Java, ressource, configuration ou monde modifié ; aucun serveur lancé. Documentation : `ARCHITECTURE.md`, `ROADMAP.md`, `RAPPORT.md`, `CURRENT_STATE.md`. Branche `feat/phase1-entity-lang`, arbre déjà non propre ; aucune opération Git ; état distant **[INCONNU]**.
- **[PROPOSITION]** Ordre conseillé : (1) implémenter (a) + schéma strict avec ses tests unitaires, sur autorisation ; (2) mettre à jour le protocole (T6-06 en N/A ou réécrit, T6-04 reformulé en « entité sans propriétaire ») ; (3) reprendre la campagne de clôture P0 (T4-04 puis T6-01/02/03 avec un monde Phase 1), avant de déclarer la Phase 2 terminée.

## Addendum A14 — 2026-11-30 — Campagne sans code : T4-04, T5-05, T3-07 et T6-08

- **[DÉCISION]** L'utilisateur demande de terminer les tests qui ne nécessitent aucune modification de code, puis de garder l'implémentation de I9 pour la fin.
- **[FAIT]** Serveur T4 relancé pour la session (`Done (11.720s)!` à 20:22:38, port 25565), avec `ownerOfflineGoHomeDelayTicks` temporairement porté de 200 à **2400 ticks** pour rendre `T4-04` testable ; valeur restaurée à 200 en fin de session.
- **[FAIT]** **T4-04 validé.** Compagnon `8f12fd02-ea2e-4cd2-a755-e1eb0b9e5589` créé en l'air au-dessus du chunk du foyer, foyer `(550,178,-343)`, dernière position `(551,161,-342)` (17 blocs, hors rayon de 4). `kick Dreeper160` à 20:37:04 ; à 20:37:17 : `rangement GO_HOME : dans 2156 tick(s)`, état `NONE`, entité `97000` vivante et revendiquée, `propriétaires en ligne 0`. Reconnexion avant l'échéance ; à 20:38:32 : `rangement GO_HOME : aucun`, état `NONE`, entité `97000` toujours vivante et revendiquée, `OWNER_OFFLINE=0`. Le rangement est bien annulé.
- **[FAIT]** **T5-05 validé** (sortie chat transmise par capture) : `scan de 1 entité(s) (rayon 16)`, `8f12fd02-… | profil connu (NONE)`, puis `bilan 1 connu(s), 0 migrable(s), 0 sans UUID persisté.`
- **[FAIT]** **T3-07 validé en entier.** À 20:41:00, le profil `8f12fd02-…` est `ADMIN`, sans revendication ni entité (revendications 2 → 1). Message chat observé : `1 compagnon(s) retiré(s) dans un rayon de 16 blocs` puis `0 compagnon(s) à proximité (rayon 16)`. Le premier emplacement étant maintenu chargé par le ticket ServerUtilities `[34,-22]`, le critère « pas de réapparition après rechargement » a été retesté à `(750,70,-343)` : profil `8b37b279-4476-475a-8eef-8f93a80d57da` en `ADMIN`, sans entité ni revendication, et toujours `ADMIN` après `/tp` à 1 000 blocs puis retour (`chunk (46,-22)` rechargé).
- **[FAIT]** **T6-08 : le risque de quarantaine est confirmé, l'attendu fail-closed n'est pas observé.** Sur une copie jetable `world-t6test` (58 Mo) et un `.dat` tronqué à 100 octets : au démarrage, `MapStorage` imprime `ReportedException: Loading NBT data` (pile : `MapStorage.func_75742_a` → `CompanionWorldData.get` ligne 99 → `CompanionLifecycle.open` ligne 111), puis renvoie `null`. `CompanionWorldData.get` crée alors une instance **vide** avec `safeToWrite = true` : `debug stats` à 20:54:24 affiche `cycle de vie actif | données écrivables oui | profils 0`. La migration a immédiatement adopté l'entité `628` comme profil `0d626e40-…` (`LEGACY_ADOPTED`, drapeaux 1). `save-all` a **réécrit** le fichier (100 → 253 octets, 1 profil, 20:54:59) : les autres profils sont perdus.
- **[FAIT]** Cause précise : `safeToWrite` ne protège que les erreurs survenant **après** la construction de l'objet. Ici l'exception est levée dans `CompressedStreamTools.read` à l'intérieur de `MapStorage`, avant que le mod ne voie le fichier ; le `null` de retour est indiscernable d'un monde neuf.
- **[PROPOSITION]** Correctif à intégrer au lot I9 (non appliqué) : dans `CompanionWorldData.get`, si `data/miyabi_companions.dat` existe sur disque et que `loadData` renvoie `null`, marquer les données non réinscriptibles (ou refuser l'activation du cycle de vie) au lieu de créer une instance vide.
- **[FAIT]** `T3-08` (doublon d'entité dans une région) reste **NON TESTÉ** : il exige une duplication de compound NBT dans un `.mca`, outillage non maîtrisé ici ; le protocole autorise explicitement ce statut (P2).
- **[INCONNU]** Restent hors de cette session : `T5-08` (second compte non OP), `T6-01/02/03/05/06/07` (monde Phase 1 avec `f78ad5d`), et l'arbitrage de `T6-06` incompatible avec I9.
- **[FAIT]** Nettoyage : serveur de test arrêté, `server.properties` restauré (`level-name=world-t4`), copie `world-t6test` supprimée, délai `GO_HOME` restauré à 200. Aucun code modifié ; aucun monde réel altéré. Documentation : `RAPPORT.md`, `CURRENT_STATE.md`. Branche `feat/phase1-entity-lang`, arbre déjà non propre ; aucune opération Git ; état distant **[INCONNU]**.

## Addendum A15 — 2026-11-30 — Lot I9 et correctif de quarantaine T6-08 (code + tests)

- **[DÉCISION]** L'utilisateur autorise le lot I9 avec le correctif de quarantaine de T6-08, en commençant par les tests unitaires. Il précise aussi que les fonctionnalités multijoueur non testables faute de second compte sont à considérer comme **théoriques**.
- **[FAIT]** Tests écrits d'abord, avant le code : `LegacyMigrationPolicyTest` (propriétaire requis), `CompanionProfileNbtTest` (écriture refusée sans propriétaire, lecture stricte refusée si les clés manquent), `CompanionWorldDataTest` (`existingUnreadableFileIsQuarantined`, `absentFileCreatesWritableData`), `LegacyProfileFactoryTest` (propriétaire requis). Premier passage : **échec de compilation attendu**, 9 erreurs (signature `canMigrateLegacy` à 5 arguments et surcharge `get(MapStorage, File)` absentes).
- **[FAIT]** Implémentation :
  - `CompanionProfileNbt.write` refuse un propriétaire nul ; `readStrict` exige `ownerMost` et `ownerLeast`.
  - `CompanionLifecycle.canMigrateLegacy(..., UUID ownerUuid)` renvoie faux sans propriétaire ; `tryMigrateLegacy` transmet l'UUID de l'entité.
  - `LegacyProfileFactory.create` refuse un propriétaire nul.
  - `CompanionWorldData.get(World)` transmet le fichier (`world.getSaveHandler().getMapFileFromName`) ; nouvelle surcharge `get(MapStorage, File)`. Un champ `nbtReadAttempted` distingue une instance rendue par `MapStorage` **sans lecture NBT** (cas exact observé en T6-08) d'un monde neuf : si le `.dat` existe, l'instance est marquée non réinscriptible et une erreur est journalisée.
  - `CommandMiyabi.debugScan` transmet le propriétaire, affiche `sans propriétaire : migration impossible` et compte ces cas dans le bilan.
- **[FAIT]** Vérifications : `./gradlew test` → **88 tests, 0 échec** ; `spotlessApply` puis `spotlessCheck test` → `BUILD SUCCESSFUL in 21s`. Le test `existingUnreadableFileIsQuarantined` couvre le correctif : fichier invalide de 4 octets, `isSafeToWrite()` faux, `writeToNBT` lève, `saveAllData` laisse le fichier intact.
- **[FAIT]** Conséquence sur les cas de test : une entité sans propriétaire n'est plus migrée, donc `T6-06` (qui attendait une migration sans propriétaire vivante et revendiquée) devient incompatible ; il doit être marqué **N/A au titre de I9** ou réécrit. Le protocole n'a pas été modifié ici.
- **[DÉCISION]** Multijoueur théorique : `T5-08` (permissions avec un second compte non OP) et les variantes à deux joueurs de `T4-01`/`T4-03` (maintien de chunk par un second joueur) sont classées **théoriques, non bloquantes** ; elles restent NON TESTÉES et ne conditionnent pas la clôture.
- **[FAIT]** Fichiers modifiés : `CompanionProfileNbt.java`, `CompanionLifecycle.java`, `LegacyProfileFactory.java`, `CompanionWorldData.java`, `CommandMiyabi.java`, plus les quatre fichiers de tests cités. Aucun fichier de configuration ou monde modifié. Arbre déjà non propre ; aucun commit, staging ni opération Git ; état distant **[INCONNU]**.
- **[PROPOSITION]** Reste à faire, sur autorisation séparée : mettre à jour le protocole (T6-06 en N/A, formulation de T6-04), puis la campagne Phase 1 (`T6-01/02/03/05/07`) avec un monde créé par `f78ad5d`.

## Addendum A16 — 2026-11-30 — Revue à froid I9/quarantaine et retest T6-08 en jeu

- **[DÉCISION]** Demande utilisateur : revue à œil neuf du changement I9/quarantaine, puis relance du serveur T4 et retest de T6-08 avec un `.dat` tronqué, résultat consigné ici. Le lancement du serveur est autorisé pour ce test.
- **[FAIT]** Revue (lecture seule) — `MapStorage.loadData` instancie la classe **avant** de lire le flux (`build/rfg/minecraft-src/java/net/minecraft/world/storage/MapStorage.java`, lignes 48-70) et met l'instance en cache même si la lecture échoue : l'instance « non lue » est donc bien celle que voit le mod. Le correctif `nbtReadAttempted` est adapté ; le cas `loaded == null` reste couvert par la branche existante.
- **[FAIT]** Revue — `MapStorage.saveData` appelle `writeToNBT` **avant** `new FileOutputStream` (lignes 128-152) : le garde empêche la troncature à zéro, pas seulement la réécriture ; le `catch (Exception)` empêche la propagation et la boucle `saveAllData` continue avec les autres données.
- **[FAIT]** Revue — `CompanionWorldData.get(World)` se limite à la dimension 0 ; le log du test cite `.\world-t4\data\miyabi_companions.dat`, chemin attendu.
- **[FAIT]** Revue — cycle de vie inactif (`isActive()` faux) : aucun claim, aucune migration, aucun despawn ; `CompanionSpawn` refuse la création. Le mod ne peut donc pas marquer les données `dirty` dans cet état.
- **[FAIT]** Revue — résidu n°1 : `CompanionProfile.setOwnerUuid(null)` et `ProfileRepository` acceptent encore un propriétaire nul **en mémoire** (`CompanionProfileTest`, `ProfileRepositoryTest`), alors que l'écriture le refuse. **[PROPOSITION]** ajouter la garde à `ProfileRepository.add` ou au setter, hors périmètre de cette intervention.
- **[FAIT]** Revue — résidu n°2 : chaque `CompanionWorldData.get(World)` re-journalise l'erreur (observé à 21:20:15 et 21:22:21), sans conséquence fonctionnelle. **[PROPOSITION]** journaliser une fois par instance si le bruit gêne.
- **[HYPOTHÈSE]** Le chemin `getSaveHandler().getMapFileFromName` coïncide avec le fichier du `MapStorage` partagé de l'Overworld ; confirmé indirectement par le log et le déclenchement de la quarantaine, pas par une assertion de code.
- **[FAIT]** Build : `./gradlew build` → `BUILD SUCCESSFUL in 32s` ; jar `miyabicompanions-76c9301-feat-phase1-entity-lang+76c93014d2-dirty.jar`, 70 648 octets ; `javap` confirme le champ `nbtReadAttempted` et la surcharge `get(MapStorage, File)`. L'ancien jar (70 092 octets) est conservé dans `server-t4-t6/backups-t6-08/`.
- **[FAIT]** `.dat` original : 673 octets, SHA-256 `ec20cafaa88e4b7c450786ecd5d7e3ca718369a65f43e7b3db9655568e4f3814` ; tronqué à 100 octets, SHA-256 `10807e1a63b87d65e8077a8a73fb6c8fa991dee52e75de43b44cac1082b263c8`.
- **[FAIT]** Serveur : `Done (15.663s)!` à 21:20:18. À 21:20:15, `ReportedException: Loading NBT data` / `EOFException: Unexpected end of ZLIB input stream`, puis `miyabi_companions.dat existe mais n'a pas été lu (NBT illisible) ; écriture refusée` et `cycle de vie désactivé`.
- **[FAIT]** `miyabi debug stats` à 21:22:21 : `cycle de vie inactif | données écrivables non | migration legacy activée`, `profils 0 | legacy 0 | revendications 0 | file 0`.
- **[FAIT]** `save-all` à 21:22:00 : `Saving...` puis `Saved the world` ; fichier **100 octets, SHA-256 inchangé** `10807e1a…`. Après `stop` et arrêt complet : toujours 100 octets et même SHA-256 ; port 25565 libre.
- **[FAIT]** Limite du test : `save-all` n'a pas exercé `writeToNBT`, car le cycle de vie inactif ne marque aucune donnée `dirty` ; le refus d'écriture est prouvé par le test unitaire `existingUnreadableFileIsQuarantined`, le test en jeu prouve le critère « fichier non écrasé ».
- **[FAIT]** Restauration : le `.dat` original (673 octets, `ec20caf…`) a été remis en place ; la version tronquée à 100 octets est conservée dans `backups-t6-08/` avec l'ancien jar.
- **[FAIT]** Git : branche `feat/phase1-entity-lang`, HEAD `76c9301`, arbre non propre (36 entrées) ; aucun commit, staging, fetch ni changement de branche ; état distant **[INCONNU]**.
- **[PROPOSITION]** Suite : marquer T6-06 N/A au titre de I9 et lancer la campagne Phase 1 sur un monde créé par `f78ad5d`, sur autorisation séparée.

## Addendum A17 — 2026-11-30 — Chargement valide et T6-06 marqué N/A

- **[DÉCISION]** Demande utilisateur : redémarrer le serveur T4 avec le `.dat` restauré pour confirmer le chargement sans quarantaine, puis l'arrêter ; mettre à jour le protocole pour marquer T6-06 **N/A au titre de I9**.
- **[FAIT]** `.dat` restauré : 673 octets, SHA-256 `ec20cafaa88e4b7c450786ecd5d7e3ca718369a65f43e7b3db9655568e4f3814`. Dump hors ligne : `profiles : liste (11 éléments)`, `schemaVersion 1`. **Le fichier contient 11 profils, pas 8** : le chiffre 8 datait du contrôle A12, avant l'ajout des profils `0d75d661`, `8f12fd02` et `8b37b279` par les tests ultérieurs. Aucun profil n'a été créé pendant ce démarrage (`legacy 0`).
- **[FAIT]** Démarrage à 21:32:20 : `Done (15.897s)!` ; **aucune** quarantaine (`existe mais n'a pas` : 0 occurrence), aucune `Loading NBT data`.
- **[FAIT]** `miyabi debug stats` à 21:33:58 : `cycle de vie actif | données écrivables oui | migration legacy activée`, `profils 11 | legacy 0 | revendications 1 | file 0`, `états NONE=1 | UNLOAD=2 | OWNER_OFFLINE=0 | DEATH=5 | ADMIN=3`.
- **[FAIT]** `miyabi debug profiles` à 21:34:22 : 11 lignes, toutes avec le propriétaire `b7944779-8098-3f12-b544-82a1b32a256c`, `legacy non` ; revendication unique : `0d626e40-…` → entité 372.
- **[FAIT]** Arrêt à 21:34:40 (`Stopping server`, `Saving worlds`) ; après arrêt : fichier 673 octets, même SHA-256 `ec20caf…`, port 25565 libre. Aucun profil créé, modifié ou perdu.
- **[FAIT]** Protocole : `TEST_PROTOCOL_LOTS_3_6.md` §T6-06 renommé « **N/A au titre de I9** », statut et justification ajoutés, ancienne attente conservée comme historique non applicable, attente actuelle précisée (aucun profil créé, entité non revendiquée puis retirée) ; §12 point 6 mis à jour (`T6-07` et `T6-08`, T6-06 N/A).
- **[FAIT]** Git : branche `feat/phase1-entity-lang`, HEAD `76c9301`, arbre non propre ; aucun commit, staging ni opération réseau ; état distant **[INCONNU]**.
- **[PROPOSITION]** Suite : campagne Phase 1 (`T6-01/02/03/05/07`) avec un monde créé par `f78ad5d`, sur autorisation séparée.

## Addendum A18 — 2026-11-30 — Monde Phase 1 `f78ad5d` et cas T6 sans joueur

- **[DÉCISION]** Demande utilisateur : préparer un mode opératoire précis pour créer un monde Phase 1 avec `f78ad5d`, exécuter tous les tests restants ne nécessitant pas de joueur, garder les autres pour la fin ; **les 100 cycles chargement/déchargement ne sont pas exécutés** (trop longs).
- **[FAIT]** Mode opératoire créé : `RUNBOOK_PHASE1_F78AD5D.md` (sauvegardes, échange de jar, monde neuf, `/summon` console avec NBT, campagne T6, restauration, pièges).
- **[FAIT]** Monde Phase 1 créé avec le jar `f78ad5d` (19 236 octets) : `level-name=world-phase1`, `Done (31.994s)!` à 21:55:41 ; deux entités invoquées **depuis la console** à 21:58:03 avec `miyabicompanions.MiyabiCompanion` et un tag NBT (`MiyabiProfileUuidMost/Least`, `MiyabiOwnerUuidMost/Least`), puis `save-all` à 21:58:18. **Aucun `miyabi_companions.dat`** n'existe dans ce monde. Dump de région : profil `1111…` / propriétaire `2222…` pour l'entité à `(8.5, 70.3, 8.5)`, profil `3333…` pour celle à `(-7.5, 70.3, -7.5)`.
- **[FAIT]** **T6-01 OK** — jar I9, même monde : `Done (77.776s)!` à 22:19:04, migrations à 22:20:04 (`entité 226 → profil 11111111-…`, `entité 201 → profil 33333333-…`, propriétaire `22222222-…`). `debug stats` à 22:20:13 : `profils 2 | legacy 2 | revendications 2`, `propriétaires en ligne 0 | GO_HOME en attente 0`, `NONE=2`. `debug lifecycle` : `legacy oui`, `LEGACY_ADOPTED`, foyer `(8, 70, 8)` / `(-8, 70, -8)`, dernière position `(8, 65, 8)` / `(-8, 66, -8)`, revendications des entités 226 et 201, chunk chargé, `rangement GO_HOME : aucun`.
- **[FAIT]** **T6-02 OK** — redémarrage à 22:25:19 (`Done (8.252s)!`), aucune nouvelle ligne « migrée vers le profil », `debug stats` à 22:27:05 : `profils 2 | legacy 2 | revendications 2`, `NONE=2` ; aucun doublon.
- **[FAIT]** **T6-05 partiel** — propriétaire hors ligne pendant T6-01/02 : `propriétaire en ligne : non`, `rangement GO_HOME : aucun`, aucune politique appliquée avant reconnexion. La partie « reconnexion puis application à cette déconnexion » exige un joueur et reste à faire.
- **[FAIT]** **T6-03 OK** — copie `world-phase1-t603` dont le `.dat` a été supprimé (les entités gardent leur UUID), `legacyMigrationEnabled=false` : deux `WARN` à 22:44:08 (`entité 204` et `entité 231 sans profil après 100 ticks ; retrait`), `debug stats` à 22:45:00 : `profils 0 | legacy 0 | revendications 0`, migration désactivée. Une première copie, déjà migrée, a été écartée comme invalide avant ce test.
- **[FAIT]** **T6-04 OK** — copie `world-phase1-t604`, clés `MiyabiProfileUuidMost/Least` retirées des deux entités du `.mca` (dump : `profileMost None`), aucun `.dat`, migration **activée** : deux `WARN` à 22:51:18 (`entité 200`, `entité 228`), `debug stats` à 22:53:09 : `profils 0 | legacy 0 | revendications 0`. Aucune migration n'a été tentée.
- **[FAIT]** **T6-07 OK** — copie `world-phase1-t607` avec le profil `1111…` retiré du `.dat` (le profil `3333…` reste) : migration à 22:58:44 (`entité 228 → profil 11111111-…`), `debug stats` à 22:59:52 : `profils 2 | legacy 2 | revendications 2` ; `debug lifecycle` confirme `legacy oui` et la revendication de l'entité 228.
- **[FAIT]** Restauration : `server.properties` remis à `level-name=world-t4`, `legacyMigrationEnabled=true`, jar I9 seul dans `mods/`, `world-t4/data/miyabi_companions.dat` inchangé (673 octets, SHA-256 `ec20caf…`), port 25565 libre. Les mondes `world-phase1*` et les sauvegardes `server-t4-t6/backups-phase1/` sont conservés ; l'ancien jar `f78ad5d` y est archivé.
- **[FAIT]** 100 cycles chargement/déchargement **non exécutés** sur décision utilisateur ; `T3-08` (duplication NBT) reste NON TESTÉ ; `T4-08` reste une limite par conception (B2).
- **[FAIT]** Tests restants exigeant un joueur : `T6-05` (reconnexion), `T5-08` (théorique), variantes à deux joueurs de `T4-01`/`T4-03`, et éventuellement `T6-04` observé via `debug scan`.
- **[FAIT]** Git : branche `feat/phase1-entity-lang`, HEAD `76c9301`, arbre non propre (37 entrées, dont `RUNBOOK_PHASE1_F78AD5D.md`) ; aucun commit, staging ni opération réseau ; état distant **[INCONNU]**.
- **[PROPOSITION]** Suite : session joueur pour T6-05/reconnexion, puis décision sur T3-08 et sur le critère `schemaVersion 1 → 2`, avant clôture de la Phase 2.

## Addendum A19 — 2026-11-30 — T3-08 (doublon de profil) et jar client Prism

- **[DÉCISION]** Demande utilisateur : terminer T3-08 sans joueur avec l'outil NBT déjà écrit (deux entités au même UUID de profil sur une copie, une seule survit avec un `WARN`), consigner dans `RAPPORT.md` et le protocole, ne pas refaire les 100 cycles. L'utilisateur autorise aussi le remplacement du jar dans son instance GTNH si un autre jar a été généré.
- **[FAIT]** Préparation sur copie jetable : `world-phase1` (2 profils, 2 entités) copié en `world-phase1-t308`. L'outil NBT hors ligne a dupliqué le compound de l'entité du profil `11111111-…` dans le chunk 0 de `r.0.0.mca`, avec un **nouvel UUID vanilla d'entité** (`0x4444…`/`0x5555…`), une position décalée (`9.5, 65, 8.5` contre `8.5, 65, 8.5`) et le **même** `MiyabiProfileUuidMost/Least` (`1111…`). Dump après édition : deux entités `miyabicompanions.MiyabiCompanion` avec le profil `1111…` ; `.dat` : 2 profils (`1111…`, `3333…`).
- **[FAIT]** **T3-08 OK** — démarrage à 23:15:00 (`Done (11.893s)!`). À 23:15:27 : `Miyabi Companions : doublon pour le profil 11111111-1111-1111-1111-111111111111 ; entité 229 retirée, revendication conservée par l'entité 228`. Une seule entité survit, avec le `WARN` attendu.
- **[FAIT]** `miyabi debug stats` à 23:17:40 : `profils 2 | legacy 2 | revendications 2 | file 0`, `NONE=2` — deux revendications au total (une par profil), pas trois. `debug lifecycle 11111111-…` : `revendication: entité 228, dim 0` uniquement. Aucun crash, aucune entité orpheline.
- **[FAIT]** Restauration : serveur arrêté, port 25565 libre, `level-name=world-t4`, `world-t4/data/miyabi_companions.dat` inchangé (673 octets, SHA-256 `ec20caf…`). Le monde de test `world-phase1-t308` est conservé comme preuve.
- **[FAIT]** Jar client : l'instance Prism `GT New Horizons 2.9.2` contenait l'ancien jar `d9594cb…` (70 092 octets, SHA-256 `d9594cb0…`). Il a été sauvegardé dans `.minecraft/miyabi-backups/miyabicompanions-avant-i9-d9594cb.jar`, puis remplacé par `miyabicompanions-i9.jar` (70 648 octets, SHA-256 `8a9f7d12…`), identique au jar serveur. Un seul jar Miyabi reste dans `mods/`. Le client n'a pas été lancé : redémarrage nécessaire pour charger le nouveau jar.
- **[FAIT]** Git : branche `feat/phase1-entity-lang`, HEAD `76c9301`, arbre non propre ; aucun commit, staging ni opération réseau ; état distant **[INCONNU]**.
- **[PROPOSITION]** Reste : T6-05 (reconnexion joueur), T5-08 et variantes à deux joueurs (théoriques), décision sur les 100 cycles et sur `schemaVersion 1 → 2` ; T4-08 reste une limite par conception.

## Addendum A20 — 2026-11-30 — T6-05 : reconnexion du propriétaire et `GO_HOME`

- **[DÉCISION]** Demande utilisateur : lancer le serveur T4, guider la reconnexion du propriétaire hors ligne pour T6-05, vérifier que la politique s'applique, puis restaurer `world-t4` et consigner.
- **[FAIT]** Préparation sur copie jetable `world-t6-05`, issue de `world-phase1` : `.dat` supprimé, entité du profil `1111…` conservée avec `MiyabiOwnerUuidMost/Least` = `b7944779-8098-3f12-b544-82a1b32a256c` (Dreeper160 ; l'UUID hors-ligne de ce nom est bien `b7944779-…`). Configuration : `ownerOfflinePolicy=GO_HOME`, délai 200 ticks, migration activée, `online-mode=false`, `level-name=world-t6-05`.
- **[FAIT]** Migration à 23:40:14 : `entité 228 migrée vers le profil 11111111-… (propriétaire b7944779-…)`. Un second profil `3333…` (propriétaire factice `2222…`, entité dans `r.-1.-1.mca`) migre aussi ; il n'appartient pas à Dreeper160 et reste `NONE`.
- **[FAIT]** Avant connexion, à 23:40:29 : `état NONE`, `legacy oui`, `propriétaire en ligne : non`, revendication de l'entité 228, `rangement GO_HOME : aucun` ; `stats` : `profils 2 | legacy 2 | revendications 2`, `propriétaires en ligne 0`, `GO_HOME en attente 0`. **Aucune politique appliquée rétroactivement.**
- **[FAIT]** Connexion du propriétaire à 23:43:36 : `Dreeper160[/172.16.3.14:54939] logged in with entity id 1333`, `joined the game`. À 23:45:43 : `état NONE`, `propriétaire en ligne : oui`, revendication de l'entité 228, `GO_HOME : aucun` ; `stats` : `propriétaires en ligne 1`, `GO_HOME en attente 0`.
- **[FAIT]** Déconnexion propre à 23:46:17 (`lost connection`, `left the game`). À 23:46:25 : `état OWNER_OFFLINE`, `revendication : aucune`, `entité vivante : aucune`, `propriétaire en ligne : non`, foyer et dernière position `(8, 65, 8)`, `GO_HOME : aucun` ; `stats` : `revendications 1` (contre 2 avant), `NONE=1 | OWNER_OFFLINE=1`, `GO_HOME` en attente 0. **La politique `GO_HOME` s'est appliquée à cette déconnexion, pas avant.**
- **[FAIT]** Après arrêt : `.dat` de `world-t6-05` contient le profil `1111…` avec `owner b7944779-…`, `etat 2` (`OWNER_OFFLINE`), `legacy 1` ; plus aucune entité Miyabi dans `r.0.0.mca` (l'entité 228 a bien été retirée et l'état persisté).
- **[FAIT]** **T6-05 OK.** Limites : test sur copie avec un propriétaire injecté dans le NBT de l'entité legacy (le propriétaire réel est le joueur) ; le compagnon étant déjà au foyer, `GO_HOME` a rangé immédiatement — le compte à rebours différé est couvert par T4-03, pas ici ; le profil `3333…` factice n'a pas été exercé.
- **[FAIT]** Restauration : serveur arrêté, port 25565 libre, `level-name=world-t4`, `ownerOfflinePolicy=GO_HOME`, `legacyMigrationEnabled=true`, `world-t4/data/miyabi_companions.dat` inchangé (673 octets, SHA-256 `ec20caf…`). `world-t6-05` conservé comme preuve.
- **[FAIT]** Git : branche `feat/phase1-entity-lang`, HEAD `76c9301`, arbre non propre (37 entrées) ; aucun commit, staging ni opération réseau ; état distant **[INCONNU]**.
- **[PROPOSITION]** Reste : T5-08 (théorique), variantes à deux joueurs de T4-01/T4-03, décision sur les 100 cycles et sur `schemaVersion 1 → 2` ; T4-08 reste une limite par conception.

## Addendum A21 — 2026-11-30 — Clôture de la Phase 2 avec dérogations

- **[DÉCISION]** L'utilisateur choisit l'**option A** : clôturer la Phase 2 avec **dérogations datées**, mettre à jour `ROADMAP.md`, `CURRENT_STATE.md` et `RAPPORT.md`, harmoniser le journal du protocole avec les statuts T4/T5, et transformer les 100 cycles, le schéma 1→2 et T4-08 en **tickets de stabilisation**. Aucun code, aucun test en jeu, aucun commit.
- **[FAIT]** Bilan de clôture : **20/20 cas P0 OK** (réserves T4-01/T4-05 documentées) ; sur les 33 cas, **29 OK**, 1 N/A (T6-06), 1 couvert (T6-08), 1 limite connue (T4-08), 1 non testé (T5-08). Aucun KO, aucun crash Miyabi, aucun doublon involontaire. Preuves : A14–A20 et `TEST_PROTOCOL_LOTS_3_6.md` §9.3–§9.6.
- **[DÉCISION]** Trois tickets non bloquants sont créés dans `ROADMAP.md` :
  - **STAB-01** — soak test de 100 cycles et budget de taille du `.dat` (taille stable ± 5 %, aucun UUID dupliqué, aucun profil orphelin), à exécuter **avant bêta** ;
  - **STAB-02** — test de migration `schemaVersion 1 → 2`, **bloqué** tant qu'aucun schéma 2 n'est spécifié ;
  - **STAB-03** — persistance des échéances `GO_HOME` (T4-08), avec décision explicite entre reprise après redémarrage et acceptation de la limite v1.
- **[FAIT]** `ROADMAP.md` : Phase 2 marquée **close avec dérogations**, critères 100 cycles et schéma 1→2 annotés, section de clôture et registre des tickets ajoutés, dépendance de la Phase 3 actualisée.
- **[FAIT]** `CURRENT_STATE.md` : bandeau A21, ligne Phase 2 passée à **close avec dérogations**, tableau des tickets, instantané et limites T4-09/T6-04/T4-08/Lots 4–5 corrigés pour refléter les validations réelles.
- **[FAIT]** `TEST_PROTOCOL_LOTS_3_6.md` : §9.1 annoté « tous les P0 OK », §9.4 actualisé (T4-08 → STAB-03), nouveau §9.5 pour T4/T5 et §9.6 de synthèse des 33 cas ; §12 acte la clôture.
- **[FAIT]** Statuts harmonisés : T4-09 OK après correction B3 (A1/A2–A6), T6-04 OK (A18), T3-08 OK (A19), T6-05 OK (A20) ; les mentions antérieures d'échec ou de non-conclusion dans les entrées chronologiques sont historiques. T4-08 reste une limite (STAB-03) et T5-08 non testé théorique (A15/A21).
- **[FAIT]** Aucun fichier Java, ressource, build ou dépendance modifié ; aucun test relancé. Les seuls changements sont documentaires. Git : branche `feat/phase1-entity-lang`, HEAD `76c9301`, arbre non propre, aucun commit/staging/opération réseau ; état distant **[INCONNU]**.
- **[PROPOSITION]** Suite : Phase 3 sur autorisation séparée ; STAB-01 avant bêta, STAB-02 à l'introduction d'un schéma 2, STAB-03 à la prochaine session de stabilisation.

## Addendum A22 — 2026-11-30 — Préparation de la Phase 3 (option A)

- **[DÉCISION]** L'utilisateur choisit l'**option A** : préparer la Phase 3 **sans coder**, avec dépendances, ordre des étapes, critères de validation, risques, tickets et un **point de décision GeckoLib/Blockbench avant la Phase 4**. Le modèle Mini Miyabi viendra ensuite. Aucun code, aucune dépendance, aucun serveur, aucun monde et aucun commit ne sont autorisés par cette demande.
- **[FAIT]** Création de `PHASE3_PREPARATION.md` : périmètre inclus/exclu, schéma 2 (besoins, humeur, personnalité, horodatages), systèmes (`Personality`, `NeedsSystem`, `EmotionSystem`, `CompanionEventBus`, pilote minimal), ordre en cinq lots, critères V3-01 à V3-J10, risques P3-R1 à P3-R11, tickets P3-00 à P3-11 et P3-DEC-01, gate GeckoLib et décisions D-P3-1 à D-P3-5.
- **[FAIT]** `ROADMAP.md` : Phase 3 reliée au plan ; précisions A22 sur le HUD, la bulle et le test « nourri/ignoré » ; section « Point de décision avant la Phase 4 — GeckoLib/Blockbench » ; **STAB-02** passé de « bloqué » à « activé — schéma 2 spécifié, migration à implémenter (P3-02) ».
- **[FAIT]** `CURRENT_STATE.md` : bandeau A22, Phase 3 marquée **préparée, non démarrée**, STAB-02 activé, section §1.2 listant le périmètre et les décisions à confirmer.
- **[FAIT]** `RISKS.md` : ajout de R-39 (migration 1→2), R-40 (décision GeckoLib tardive), R-41 (validation sans nourrissage) et R-42 (HUD hors périmètre réseau).
- **[FAIT]** Constats de préparation, vérifiés dans les fichiers : `CompanionProfile.CURRENT_SCHEMA_VERSION = 1` ; `CompanionProfileNbt.readData` appelle la migration avec une liste d'étapes vide ; `ProfileDump` n'affiche ni besoins ni humeur ; aucune action de nourrissage ou de repos n'existe avant la Phase 4 ; `EntityCompanion` ne synchronise que variante et pose ; aucun paquet `StateOwner` n'existe ; le HUD client et la bulle ne peuvent donc pas être livrés en Phase 3 sans élargir le périmètre.
- **[FAIT]** Aucun fichier Java, ressource, build, configuration Gradle ou dépendance modifié ; aucun test relancé, aucun serveur lancé, aucun monde créé. Les seuls changements sont documentaires : `PHASE3_PREPARATION.md`, `ROADMAP.md`, `CURRENT_STATE.md`, `RISKS.md`, `RAPPORT.md`.
- **[FAIT]** Vérification documentaire : `git diff --check -- ROADMAP.md CURRENT_STATE.md RISKS.md RAPPORT.md` → code de sortie 0 ; aucun espace de fin de ligne dans `PHASE3_PREPARATION.md`. Aucun test Gradle exécuté, puisque aucun code n'a changé.
- **[FAIT]** Git : branche `feat/phase1-entity-lang`, HEAD `76c9301`, arbre non propre ; aucun staging, commit, push, fetch, merge, rebase ou changement de branche ; état distant **[INCONNU]**.
- **[PROPOSITION]** Revue du plan, puis validation explicite des décisions D-P3-1 à D-P3-5 avant toute implémentation. La Phase 3 reste **non démarrée** ; P3-DEC-01 doit être tranché avant la Phase 4.

**Périmètre de revue** : cohérence du découpage Phase 3/4/5/9, justesse du schéma 2 et de la migration, faisabilité du pilote minimal sans scheduler, absence de dépendance GeckoLib, et suffisance des critères de validation. Aucun code n'est à relire dans cet addendum.

## Addendum A23 — 2026-11-30 — Restauration des besoins dans le plan Phase 3

- **[DÉCISION]** L'utilisateur signale que le plan Phase 3 ne définit aucune restauration des besoins : `FED` et `SLEPT` ne touchaient que les émotions, ce qui rend le test du compagnon suivi impossible. Il demande de corriger le plan et d'aligner les critères, **sans coder**. Il autorise ensuite le commit et le merge vers `master`, avec conservation d'une branche de sauvegarde pré-alpha.
- **[FAIT]** `PHASE3_PREPARATION.md` §5.2.1 définit l'API `restore`, la table d'effets et l'ordre déterministe : `FED` → satiété +400, confort +50 ; `SLEPT` → énergie +600, confort +200 ; `INTERACTED` → attention +250, confort +25 ; `SOCIALIZED` → attention +150 ; `RETURNED_HOME` → confort +150, attention +100, sécurité +200 ; `DANGER` → sécurité −100 à −400.
- **[FAIT]** Restauration passive : attention +1 par passe de 20 ticks si propriétaire à ≤ 16 blocs (plafond 900) ; sécurité +1 par passe hors danger (plafond 800) ; aucune restauration passive de satiété, énergie ou confort. `restore` ne modifie pas `lastNeedsTick`, ce qui évite le double comptage.
- **[FAIT]** Critères alignés : V3-17 (effets d'événements), V3-18 (restauration passive), V3-19 (ordre et absence de double comptage) ; la simulation de 3 jours décrit un calendrier explicite (`FED`/`SLEPT` toutes les 24 000 ticks, `INTERACTED` toutes les 6 000 ticks, propriétaire à ≤ 16 blocs) et vérifie la remontée effective. Le test de gameplay naturel reste Phase 4, faute d'action de nourrissage.
- **[FAIT]** `ROADMAP.md` : Phase 3 ajoute la restauration des besoins et le test headless avec événements ; `CURRENT_STATE.md` : bandeau A23 et §1.2 ; `RISKS.md` : R-41 précisé et R-43 ajouté (restauration absente ou déséquilibrée, score 9).
- **[FAIT]** Aucun fichier Java, ressource, build, configuration Gradle ou dépendance modifié dans cette correction. Aucun serveur, aucun monde, aucun test en jeu.
- **[FAIT]** Tests exécutés avant commit : `./gradlew test --rerun-tasks --offline` → `BUILD SUCCESSFUL` en 2 min 28 s ; 10 suites, **88 tests**, 0 échec, 0 erreur, 0 test ignoré (XML `build/test-results/test`). Ceci prouve les tests unitaires, pas le gameplay.
- **[FAIT]** Git avant commit : branche `feat/phase1-entity-lang`, HEAD `76c9301`, arbre non propre (modifications suivies, sources/tests non suivis, documents et rapports non suivis) ; aucun staging initial. Les opérations de commit, branche de sauvegarde et merge sont autorisées explicitement par l'utilisateur et consignées en A24.
- **[PROPOSITION]** Valider les décisions D-P3-1 à D-P3-5 avant l'implémentation ; la Phase 3 reste non démarrée.

**Périmètre de revue** : vérifier que la table §5.2.1 couvre bien satiété, énergie, confort et attention, que les producteurs Phase 3/Phase 4 sont distingués, que le calendrier de 3 jours est cohérent avec les taux de décroissance, et qu'aucun code n'a été introduit. Aucun code n'est à relire dans cet addendum.

## Addendum A24 — 2026-11-30 — Commit, sauvegarde pré-alpha et merge master

- **[DÉCISION]** L'utilisateur autorise le commit de la version courante, son merge dans `master` et sa conservation comme sauvegarde jouable pré-alpha dans une branche dédiée, sans push.
- **[FAIT]** Commit principal `da25eff` sur `feat/phase1-entity-lang` : **58 fichiers**, 10 759 insertions, 591 suppressions. Il contient la Phase 2 (profil NBT, repository, cycle de vie, commandes de diagnostic, 10 suites de tests), les runbooks, le protocole, l'historique des rapports, le plan Phase 3 corrigé et les documents de clôture. Aucun fichier ignoré (`server-t4-t6/`, `build/`) n'a été ajouté.
- **[FAIT]** Branche de sauvegarde **`pre-alpha/phase2-2026-11-30`** créée sur `da25eff`, avant le merge. Elle conserve exactement la version jouable pré-alpha.
- **[FAIT]** Merge `--no-ff` de `feat/phase1-entity-lang` dans `master` : commit de merge **`cfd66be`**, sans conflit. `master` contenait alors les 58 fichiers du commit principal et l'historique Phase 1.
- **[FAIT]** Tests avant commit : `./gradlew test --rerun-tasks --offline` → `BUILD SUCCESSFUL` en 2 min 28 s ; 10 suites, **88 tests**, 0 échec, 0 erreur, 0 test ignoré (XML `build/test-results/test`). `spotlessCheck --rerun-tasks --offline` → `BUILD SUCCESSFUL` en 13 s. Ces vérifications prouvent les tests unitaires et le formatage, pas le gameplay.
- **[FAIT]** Aucun serveur, aucun monde, aucune acceptation d'EULA, aucun test en jeu, aucun push. `origin/master` reste à `f78ad5d` et `origin/feat/phase1-entity-lang` à `76c9301` ; sans `fetch`, l'état distant exact est **[INCONNU]**. `master` est en avance locale de 4 commits avant le présent addendum, puis de 5 après son commit documentaire.
- **[FAIT]** Le présent addendum ne modifie que `RAPPORT.md` et `CURRENT_STATE.md` ; aucun code, aucune dépendance, aucun build n'est changé.
- **[PROPOSITION]** La branche `pre-alpha/phase2-2026-11-30` est la sauvegarde à utiliser pour rejouer la Phase 2 ; `master` reste la ligne principale. Les décisions D-P3-1 à D-P3-5 restent à valider avant l'implémentation de la Phase 3.

**Périmètre de revue** : vérifier l'exactitude des hashes, du périmètre du commit, de l'absence de fichiers de serveur et de secrets, la correspondance entre `da25eff`, la branche pré-alpha et le merge `cfd66be`. Aucun code n'est à relire dans cet addendum.

## Addendum A25 — 2026-11-30 — Push GitHub de la pré-alpha et de master

- **[DÉCISION]** L'utilisateur autorise explicitement le push vers GitHub, constatant qu'il n'avait pas encore été fait. Aucun force push, aucun tag, aucune modification de code.
- **[FAIT]** Commande exécutée : `git push origin master feat/phase1-entity-lang pre-alpha/phase2-2026-11-30` → code de sortie **0**.
- **[FAIT]** Refs distantes mises à jour : `master` `f78ad5d` → **`a58869a`** ; `feat/phase1-entity-lang` `76c9301` → **`da25eff`** ; nouvelle branche **`pre-alpha/phase2-2026-11-30`** → **`da25eff`**.
- **[FAIT]** Contrôle `git ls-remote --heads origin` : `refs/heads/master` = `a58869a`, `refs/heads/feat/phase1-entity-lang` = `da25eff`, `refs/heads/pre-alpha/phase2-2026-11-30` = `da25eff`. `git status` indique `master...origin/master` synchronisé, arbre propre.
- **[FAIT]** Aucun serveur, aucun monde, aucun test en jeu, aucune modification de dépendance. Les tests unitaires et `spotlessCheck` restent ceux d'A24 (88 tests, 0 échec).
- **[PROPOSITION]** `master` est désormais la ligne principale distante ; `pre-alpha/phase2-2026-11-30` reste la sauvegarde jouable figée sur `da25eff`. Les décisions D-P3-1 à D-P3-5 restent à valider avant l'implémentation de la Phase 3.

**Périmètre de revue** : vérifier les trois refs distantes, l'absence de force push et la correspondance entre `da25eff` (branche pré-alpha) et `a58869a` (master). Aucun code n'est à relire dans cet addendum.

---

# INT-20261130-03 — Corrections B1 et B3 après la campagne T4

## Périmètre de revue

- **[DÉCISION]** L'utilisateur demande de relire les problèmes rencontrés et de voir comment corriger le ou les bugs.
- **[FAIT]** Code : `Config.java`, `CompanionLifecycle.java` ; tests : `OwnerOfflinePolicyTest.java`, `CompanionLifecycleStateTest.java`. Documentation : `CURRENT_STATE.md`, `RAPPORT.md` et archivage verbatim de `INT-20261129-17` dans `reports/`.
- **[FAIT]** Aucun lancement du serveur ni ouverture du monde, aucune copie de jar dans le modpack, aucune modification du serveur ou du monde.
- **[INCONNU]** Source du ticket `Teleport` B2 et comportement exact à l'arrêt du serveur B5 ; aucune neutralisation ni modification de monde ne sont tentées.

## A. Informations générales

- **[FAIT]** Date : 2026-11-30 ; Windows 11 ; Forge 1.7.10 ; Gradle 9.7.1 ; lanceur Gradle Java Temurin 8 et daemon déclaré Java 25 (`./gradlew --version`).
- **[FAIT]** Branche `feat/phase1-entity-lang`, HEAD `76c9301`. Arbre non propre avant intervention, contenant des modifications suivies et de nombreux fichiers non suivis ; ces travaux préexistants sont conservés.

## B. Résumé des travaux

- **[FAIT]** B1 : le profil reflète la position et l'orientation de la projection acceptée, ainsi que sa position au moment de la déconnexion. La position précédemment périmée ne dépend plus d'un déchargement de chunk pour guider la décision `GO_HOME`.
- **[FAIT]** B3 : la valeur normalisée est écrite dans la propriété Forge si elle diffère de la valeur lue ; Forge peut ainsi détecter et sauvegarder le changement.
- **[FAIT]** Le test B3 crée un fichier temporaire, vérifie `BOGUS` → `GO_HOME`, `stay` → `STAY` et `STORE` → `STORE`, puis relit la configuration.
- **[FAIT]** B2 : le code source Miyabi ne contient pas de gestionnaire Forge de chunk loading ; l'origine du ticket reste inconnue. Le chargement lui-même n'est pas supprimé.

## C. Modifications du code

- **[FAIT]** `CompanionLifecycle.processLoadedCompanions` met à jour `lastKnown` après acceptation de la revendication ; si dimension, coordonnées entières et orientation sont identiques, aucune réindexation n'est faite. `onOwnerLoggedOut` recherche d'abord la projection revendiquée valide ; à défaut de revendication, il utilise une projection vivante trouvée, puis actualise son profil avant `isAtHome`.
- **[FAIT]** Une modification de position appelle `CompanionWorldData.reindex` pour mettre à jour l'index spatial et marquer les données comme modifiées. Un doublon refusé au tick ne met pas le profil à jour.
- **[FAIT]** `Config.synchronizeConfiguration` utilise `Property.set` sur `ownerOfflinePolicy` seulement en cas de différence, avant le `hasChanged()` / `save()` existant.
- **[FAIT]** Les tests vérifient la décision au foyer et à sept blocs, le changement de dimension et de chunk, l'absence de marquage sale si rien ne change et la réécriture du fichier. Le contexte temporaire Forge `minecraftHome` est initialisé par réflexion et restauré dans `finally`.

## D. Architecture et sécurité

- **[FAIT]** Les changements restent côté serveur ; aucun nouveau paquet ni accès réseau et aucune dépendance ne sont ajoutés.
- **[FAIT]** `GO_HOME` reste un rangement simplifié, sans déplacement physique. `offlineStoreDeadlines` reste une map en mémoire et n'est pas persistée au redémarrage.
- **[INCONNU]** Le coût réel d'actualiser les profils mobiles et les interactions réelles avec les autres mods ne sont pas mesurés.

## E. Tests et vérifications

- **[FAIT]** `./gradlew test --tests com.miyabi.companions.lifecycle.CompanionLifecycleStateTest --tests com.miyabi.companions.lifecycle.OwnerOfflinePolicyTest spotlessCheck --offline` : `BUILD SUCCESSFUL`, 12 tests ciblés, aucun échec, `spotlessCheck` réussi. Cela compile et vérifie ces règles isolées, pas les événements Minecraft réels.
- **[FAIT]** Première exécution : `spotlessJavaCheck` échoue sur le format des nouveaux tests ; format corrigé. Deuxième exécution : test de fichier échoue car `FMLInjectionData.minecraftHome` vaut `null` hors du jeu ; contexte temporaire initialisé dans le test. Troisième exécution réussie.
- **[FAIT]** Aucun test en jeu, redémarrage T4-08/T4-09, compilation de jar à installer, test d'arrêt ni mesure de performance effectués pendant cette intervention.

## F. Problèmes et limites

- **[INCONNU]** B2 : ticket `Teleport` de taille 9, source et nécessité inconnues ; ne pas le supprimer sans identification. Le rafraîchissement B1 n'en dépend plus.
- **[INCONNU]** B5 : ordre des événements de déconnexion lors de `stop` non vérifié ; aucun correctif spéculatif.
- **[FAIT]** T4-08 reste non concluant ; la perte de l'échéance en mémoire à l'arrêt demeure la limite documentée. T4-09 avait échoué avant ces corrections et doit être retesté en serveur avec le nouveau jar.
- **[FAIT]** B4 (sauvegardes du monde), B6 (synchronisation des relevés) et B7 (spawn restauré lors de la session précédente) ne sont pas des correctifs Java supplémentaires.

## G. Git

- **[FAIT]** Branche `feat/phase1-entity-lang`, HEAD `76c9301` ; arbre déjà non propre avant et après. Les tests et le répertoire `lifecycle/` étaient déjà non suivis ; `Config.java` et les documents suivis étaient déjà modifiés.
- **[FAIT]** Aucun staging, commit, push, fetch, merge, rebase ni changement de branche ; état du distant **[INCONNU]**.

## H. Revue externe (Cline)

- **[INCONNU]** Revue indépendante en attente : vérifier l'actualisation de la projection officielle, la réindexation, les cas de doublons et la persistance de configuration ; apprécier les cas réels T4-03/T4-08/T4-09 après installation autorisée du jar.

---

# INT-20261130-02 — Phase C : passage en `STORE`, chunk claiming et redémarrage du serveur

## Périmètre de revue

- **Objet** : exécuter la demande explicite de l'utilisateur pour la phase C — autoriser `STORE`, redémarrer le serveur de test avec la nouvelle politique, activer le chunk claiming ServerUtilities en plus du chunk loader Railcraft existant, préparer le profil `b01d3675` pour T4-05 et enchaîner les cas T4 restants.
- **Fichiers modifiés** : `server-t4-t6/server/config/miyabicompanions.cfg` (`S:ownerOfflinePolicy=STORE`), `server-t4-t6/server/serverutilities/serverutilities.cfg` (`B:chunk_claiming=true`), `RAPPORT.md`, `reports/INT-20261129-16.md` (archivage verbatim de la sixième entrée). Le serveur, son monde et ses logs ne sont pas versionnés.
- **Hors périmètre** : aucun code Java, ressource, build ou dépendance ; T4-05 à T4-09 ne sont pas exécutés à l'heure de cette entrée ; aucun commit, push, fetch, merge, rebase, staging ni changement de branche.
- **Point d'attention** : `STORE` n'est pas exposé par `miyabi debug` ; sa prise en compte est établie par la réécriture normalisée du fichier de configuration et sera confirmée par le comportement en T4-05. Le chunk claiming ServerUtilities exige une commande joueur (`/chunks claim`, `/chunks load`) qui n'est pas encore exécutée.

## A. Informations générales

| Élément | Valeur |
|---|---|
| Date | 2026-11-30 (session ouverte le 2026-11-29) |
| Objectif | Passer en politique `STORE`, redémarrer, activer le chunk claiming, préparer `b01d3675` et enchaîner T4-05 à T4-09 |
| Branche Git | `feat/phase1-entity-lang`, HEAD `76c9301` |
| État Git avant | Arbre non propre : 12 fichiers suivis modifiés, `RUNBOOK_T4_SERVEUR_DEDIE.md`, `TEST_PROTOCOL_LOTS_3_6.md` et `reports/*.md` non suivis ; aucun staging |
| État Git après | Idem, plus `RAPPORT.md` et `reports/INT-20261129-16.md` ; aucun commit, push, fetch, merge, rebase ni changement de branche |
| Autorisation | explicite : « Autorise le passage en STORE et le redémarrage du serveur pour la phase C. Prépare le profil b01d3675 et dis-moi quand me déconnecter pour T4-05. Aussi reactive le chunk loading comme ca plus besoin de faire le timing avec le timing anchor. et faisons tt les test du T04 en meme temps » |
| Environnement | Windows, Java 8 Temurin `1.8.0_512`, GTNH 2.9.2, serveur `online-mode=false`, `world-t4`, `view-distance=8`, 296 mods chargés côté serveur, console PTY `17560`, JVM `16056` |

## B. Résumé des travaux

1. **Politique `STORE`** : `S:ownerOfflinePolicy` passe de `GO_HOME` à `STORE` dans `server-t4-t6/server/config/miyabicompanions.cfg` (ligne 11) ; le délai `I:ownerOfflineGoHomeDelayTicks=200` (ligne 12) et `B:legacyMigrationEnabled=true` (ligne 13) sont conservés. Après démarrage, le mod réécrit le fichier avec `S:ownerOfflinePolicy=STORE` : la valeur est acceptée et normalisée (`Config.java`, ligne 57). **[FAIT]**
2. **Chunk claiming** : `B:chunk_claiming=true` dans `server-t4-t6/server/serverutilities/serverutilities.cfg` (ligne 439) ; `B:chunk_loading=true` était déjà actif (ligne 442). Les sous-commandes `chunk claim`, `chunk load`, `chunk info`, `chunk unclaim`, `chunk unload` existent dans `ServerUtilities-2.5.4.jar` (`serverutils/command/chunks`). **[FAIT]**
3. **Arrêt et redémarrage** : arrêt propre par `stop` à `00:24:10` (sauvegarde des chunks, processus précédent terminé), redémarrage avec la commande Java habituelle, `Done (9.389s)!` à `00:29:19`. **[FAIT]**
4. **Contrôles après démarrage** : `miyabi debug stats` à `00:32:14` — cycle de vie actif, données écrivables, migration legacy activée, 6 profils, 0 legacy, 2 revendications, file 0, 0 propriétaire en ligne, 0 rangement en attente, états `NONE=2 | UNLOAD=1 | OWNER_OFFLINE=0 | DEATH=3 | ADMIN=0`. **[FAIT]**
5. **Profil `b01d3675`** : `NONE`, foyer `dim 0 (550, 168, −343)`, dernière position `dim 0 (550, 161, −343)`, chunk `(34, −22)`, revendication entité `47` en dimension 0. L'`entityId` a changé (`177391` avant l'arrêt) : nouvelle adoption au chargement, une seule revendication, pas de doublon. Le chunk est actuellement maintenu par l'Admin Anchor Railcraft en `(552, 161, −344)`. **[FAIT]**
6. **Outillage console** : dans le PTY, une ligne n'est exécutée qu'avec un `\r` ; un `\n` seul la laisse en attente. Constaté à `00:32:05` (`Unknown command` après envoi de `\r` sur une ligne concaténée), puis commandes exécutées normalement. **[FAIT]**

## C. Modifications du code

Aucune. Aucun fichier Java, ressource, build ou dépendance n'est modifié. Les changements sont limités à deux fichiers de configuration du serveur de test — non versionnés — et à la documentation (`RAPPORT.md`, `reports/INT-20261129-16.md`).

## D. Architecture et sécurité

- **Politique `STORE`** : à la déconnexion, `OwnerOfflinePolicy.STORE.decide(...)` renvoie toujours `Action.STORE` (`OwnerOfflinePolicy.java`, lignes 57–60) ; le compagnon est rangé immédiatement au foyer et son profil passe `OWNER_OFFLINE`, sans échéance. La décision reste serveur-authoritative.
- **Chunk claiming** : ServerUtilities 2.5.4 force le chargement des chunks revendiqués côté serveur ; aucune classe cliente n'est requise. Le chunk loader Railcraft reste actif en parallèle ; il faudra le retirer pour discriminer les deux mécanismes.
- **Mode hors-ligne** : `online-mode=false` et UUID hors-ligne restent réservés au serveur de test local ; aucune exposition publique.
- **Sécurité des données** : aucune écriture hors du monde de test `world-t4` ; le monde principal n'est pas touché.

## E. Tests et vérifications

| Cas | Méthode | Relevé | Verdict |
|---|---|---|---|
| Configuration `STORE` | relecture du fichier après démarrage | `S:ownerOfflinePolicy=STORE` réécrit par le mod | **OK** (valeur acceptée) |
| Démarrage | console PTY | `Done (9.389s)!` à `00:29:19`, 296 mods | **OK** |
| Cycle de vie | `miyabi debug stats` | actif, écrivable, migration activée, 6 profils | **OK** |
| Profil `b01d3675` | `miyabi debug profile <uuid>` | `NONE`, entité `47` revendiquée, chunk `(34, −22)` | **OK** (prêt pour T4-05) |
| Chunk claiming | configuration + jar | `chunk_claiming=true`, sous-commandes présentes | **config OK, non exercé en jeu** |
| T4-05 à T4-09 | — | — | **NON EXÉCUTÉS** à l'heure de cette entrée |

- **Stalles** : un `Can't keep up! ... Running 2914ms behind, skipping 58 tick(s)` à `00:29:46` pendant le chargement des quêtes. Aucune incidence observée sur l'état des profils. **[FAIT]**
- **Redémarrage des quêtes** : `Reloaded default quest database` à `00:29:34` ; `Server Utilities: Reloaded server in 96ms` à `00:29:43`. **[FAIT]**

## F. Problèmes et limites

- **Pas de second joueur** : le téléphone n'est toujours pas connecté ; le chunk loader et, à terme, le chunk claiming remplacent le second joueur.
- **`STORE` non exposé** : `miyabi debug stats` n'affiche pas la politique ; la preuve comportementale reste à produire en T4-05.
- **Chunk claiming non exercé** : `/chunks claim` et `/chunks load` sont réservés à un joueur et n'ont pas encore été lancés ; l'Admin Anchor est toujours posé et maintient le chunk, ce qui ne permet pas encore d'attribuer le maintien à ServerUtilities.
- **Ordre des cas** : les cas dépendants de la configuration ne peuvent pas être simultanés ; après `STORE` (T4-05→07), il faudra `BOGUS` puis `GO_HOME`, chacun avec un redémarrage.
- **T4-08** : l'arrêt du serveur pendant le délai `GO_HOME` reste une limite connue (échéance non persistée).
- **`entityId` changeant** : `177391` → `47` après redémarrage ; à consigner comme ré-adoption et non comme doublon.
- **Non vérifié** : T4-05 à T4-09, l'effet réel de `STORE`, le chunk claiming sans Anchor.

## G. Git

- Branche : `feat/phase1-entity-lang`, HEAD `76c9301`.
- Fichiers suivis modifiés (identiques à l'entrée précédente) ; nouveaux fichiers de cette entrée : `RAPPORT.md` (modifié), `reports/INT-20261129-16.md` (créé).
- Aucun staging, commit, push, fetch, merge, rebase ni changement de branche. `git diff --check` exécuté après rédaction : à consigner dans l'addendum si un écart apparaît.

## H. Revue externe (Cline)

**Statut : en attente.** Questions prioritaires :

1. La réécriture normalisée de `S:ownerOfflinePolicy=STORE` suffit-elle à établir que la politique est chargée, ou faut-il exposer la politique dans `debug stats` ?
2. Faut-il retirer l'Admin Anchor avant T4-05 pour prouver que ServerUtilities maintient seul le chunk, au risque de décharger le chunk si `/chunks load` échoue ?
3. Le changement d'`entityId` après chaque redémarrage doit-il être documenté comme ré-adoption systématique dans le runbook ?

### Addendum A1 — 2026-11-30 — T4-05, T4-06 et T4-07

**Contexte.** Politique `STORE`, chunk claiming ServerUtilities actif. L'Admin Anchor a été retiré : remplacement par de la stone (le bloc Railcraft refusait le remplacement direct par de l'air), puis par de l'air ; `testforblock 552 161 -344 minecraft:air` répond « Successfully found the block ». Après ce retrait, `dump_chunkloaders 0` liste toujours le ticket `[34, −22] (size 1)` : le chunk du foyer est maintenu par ServerUtilities, plus par l'Anchor. **[FAIT]**

**T4-05.** Déconnexion à `00:47:24` ; lecture à `00:47:36` (12 s après) : profil `OWNER_OFFLINE`, **aucune revendication**, dernière position = foyer `(550, 168, −343)` ; `stats` : 6 profils, 0 revendication, 0 en attente, 0 propriétaire en ligne, `OWNER_OFFLINE=3 | DEATH=3`. **Réserve** : le relevé tombe à 12 s, au-delà de l'échéance de 10 s qu'aurait utilisée `GO_HOME` ; l'immédiateté stricte de `STORE` n'est donc pas prouvée par ce relevé, seul l'état final l'est. **[FAIT avec réserve]**

**T4-06.** Lecture à `00:48:45` (81 s après la déconnexion) : `OWNER_OFFLINE`, aucune entité, aucune revendication ; `dump_chunkloaders 0` montre toujours `[34, −22] (size 1)`, sans Admin Anchor. Aucune entité fantôme n'est réapparue dans le chunk chargé. **Validé.** **[FAIT]**

**T4-07.** Reconnexion à `00:50:01` en `(550.69, 161, −341.60)` ; lecture à `00:50:24` (23 s) : profil `NONE`, entité `185113` revendiquée, une revendication pour ce profil (`revendications 2` au total, pour deux profils du même propriétaire), dernière position = foyer. Aucun log `doublon pour le profil` dans `latest.log`. **Validé** sous réserve de la confirmation `nearby` côté joueur. **[FAIT]**

**EntityId.** `47` avant la déconnexion → `185113` après la reconnexion : nouvelle adoption au chargement, une seule revendication, pas de doublon. **[FAIT]**

**Limites.** T4-08 (`GO_HOME` + arrêt pendant le délai) reste à exécuter. Le fichier `miyabi_companions.dat` n'a pas été réécrit à la déconnexion (`mtime` `00:17:15`), donc l'horodatage du rangement ne peut pas être établi par le fichier ; seule la lecture console fait foi. **[FAIT]**

### Addendum A2 — 2026-11-30 — T4-09 : valeur de configuration invalide

**Préparation.** `S:ownerOfflinePolicy=BOGUS` écrit dans `server-t4-t6/server/config/miyabicompanions.cfg` (ligne 11). Arrêt propre par `stop` à `00:54:24` (fin de processus, code de sortie 0), redémarrage à `00:55:46`, `Done (13.641s)!` à `01:00:42`.

**Attendus du runbook et résultats.**

| Attendu | Résultat |
|---|---|
| Démarrage sans exception | **OK** : `Done (13.641s)!` à `01:00:42` |
| Fichier `.cfg` réécrit avec `S:ownerOfflinePolicy=GO_HOME` | **ÉCHEC** : le fichier contient toujours `S:ownerOfflinePolicy=BOGUS` après démarrage |
| `debug stats` répond normalement | **OK** : à `01:01:52`, cycle de vie actif, données écrivables, 6 profils |
| Aucun crash-report lié à `com.miyabi` | **OK** : aucun dossier `crash-reports` |

**Cause** [FAIT]. `Config.synchronizeConfiguration` lit la valeur avec `configuration.getString(...)`, puis normalise la **variable statique** `ownerOfflinePolicy`. Or `configuration.hasChanged()` ne suit que les modifications effectuées par l'objet `Configuration` (entrées manquantes ou valeurs invalides détectées par Forge) ; une affectation à une variable Java statique ne le marque pas. `hasChanged()` reste donc `false`, `configuration.save()` n'est pas appelé, et le fichier garde `BOGUS`. Le commentaire du code (« de sorte que le fichier affiche la valeur réellement appliquée ») est donc inexact.

**Conséquence.** La politique appliquée en mémoire est bien `GO_HOME` : `OwnerOfflinePolicy.fromConfig("BOGUS")` retourne `GO_HOME`, comportement couvert par `OwnerOfflinePolicyTest`. Mais le fichier n'en porte pas trace ; T4-09 échoue sur son critère de réécriture.

**Proposition** (non appliquée). Après normalisation, si la valeur normalisée diffère de la valeur brute lue, écrire la valeur normalisée dans l'objet `Configuration` avant `save()` (par exemple `configuration.get(CATEGORY_GENERAL, "ownerOfflinePolicy", ...).set(ownerOfflinePolicy)`), ou appeler `configuration.save()` lorsque les deux diffèrent. Cela modifie `Config.java` et exige une autorisation explicite de l'utilisateur.

**Portée.** Aucun code modifié. T4-08 reste à exécuter avec la politique `GO_HOME` effectivement appliquée en mémoire.

### Addendum A3 — 2026-11-30 — T4-08 interrompu : inventaire des défauts rencontrés

Session arrêtée à la demande de l'utilisateur (00:44 UTC, 01:44 locale). Trois tentatives de T4-08, aucune concluante. Aucun code modifié pendant cette session.

#### B1 — `lastKnown` périmé : `GO_HOME` range immédiatement au lieu de différer **[FAIT]**

- **Preuve** : `miyabi debug profile b01d3675-9e2c-4467-9446-28af70f16017` affiche `dernière pos : dim 0 (550, 168, -343)` alors que `/miyabi debug nearby 32` donne l'entité 47 à `(550, 161, -343)` (capture du 30/11, 01:07).
- **Cause** : `CompanionLifecycle.markDormant` n'écrit `lastKnown` qu'au déchargement du chunk (l. 719-723) ; les seuls autres écrivains sont la création (`CompanionSpawn` l. 91), la mort (l. 350), le despawn admin (l. 365) et le rangement (`storeAtHome` l. 416). Aucune mise à jour au tick.
- **Conséquence** : `isAtHome()` (l. 428-436) compare le foyer à une position d'invocation identique au foyer ; `GO_HOME` choisit `Action.STORE` immédiat et ne programme jamais les 200 ticks. Le compte à rebours (`rangement GO_HOME : dans ~NNN tick(s)`) n'est pas observable dans cet état.
- **Portée** : T4-05 et T4-08 ; le reste du cycle de vie n'est pas affecté.

#### B2 — Ticket Forge `Teleport` de taille 9 recouvrant `[34,−22]` **[FAIT pour l'effet, INCONNU pour la source]**

- `dump_chunkloaders 0` : `#300fd8b2 | Owner | Data | [33, -21] (size: 9) | Teleport` recouvre `[34, -22]`, le chunk du foyer.
- `/chunks unload` retire le ticket ServerUtilities (`#73a94b1c`, size 1) mais **pas** celui-ci.
- Il est recréé à chaque démarrage (identifiants successifs `#4e45f6b6`, `#0cfb06cc`, `#300fd8b2`).
- **Conséquence** : `ChunkEvent.Unload` ne se produit jamais sur ce chunk, donc B1 ne peut pas être levé par un déchargement naturel.
- **Test** : `setworldspawn 550 168 100` n'a pas déplacé le ticket à chaud. **[INCONNU]** : ticket du spawn recréé au démarrage, ou bloc de chunk loading résiduel près du foyer.

#### B3 — `Config` ne réécrit pas la valeur normalisée **[FAIT]**

- **Preuve** : `S:ownerOfflinePolicy=BOGUS` toujours présent après démarrage (`Done` à 01:00:42 puis 01:15:34).
- **Cause** : `configuration.hasChanged()` ne voit pas l'affectation de la variable statique ; `configuration.save()` n'est pas appelé.
- **Conséquence** : T4-09 échoue sur son critère de réécriture ; le commentaire de `Config.java` (l. 54-55) et le runbook T4-09 sont faux.
- **Correctif** : proposé (écrire la valeur normalisée dans la `Property` avant `save()`), autorisé par l'utilisateur, **reporté** à la prochaine session.

#### B4 — Fichier de données non réécrit à chaque déconnexion **[FAIT]**

- `world-t4/data/miyabi_companions.dat` : `mtime` du 30/11 00:17:15 malgré plusieurs déconnexions. Persistance uniquement aux sauvegardes du monde (`WorldSavedData`).
- Ce n'est pas un défaut de code, mais une limite pour l'horodatage des preuves.

#### B5 — Déconnexion émise par `stop` : politique non appliquée **[INCONNU]**

- Au `stop` de 01:32, le propriétaire était connecté à `(550,168,100)`, à 443 blocs du compagnon ; le profil est resté `NONE` (pas de passage `OWNER_OFFLINE`), alors que `GO_HOME` + `isAtHome` vrai aurait dû donner `STORE`.
- Hypothèse : la déconnexion émise par l'arrêt du serveur n'applique pas la politique, ou l'ordre des événements diffère. Non vérifié.

#### B6 — Synchronisation humain/console contre un délai de 200 ticks **[FAIT]**

- Essai 1 : déconnexion 01:08:14, relevé 01:08:34 (+20 s) → délai écoulé, profil `OWNER_OFFLINE`.
- Essai 2 : déconnexion 01:19:21, relevé 01:19:26 (+5 s) → profil déjà `OWNER_OFFLINE` à cause de B1 (rangement immédiat), pas du délai.
- Contournement utilisé : surveillance de `latest.log` (détection < 1 s). Ce n'est pas un défaut du mod.

#### B7 — `setworldspawn` modifié pendant les tests **[FAIT]**

- Spawn passé de `(256, 64, −343)` à `(550, 168, 100)` à 01:42:15 pour tester B2.
- Valeur d'origine retrouvée dans `server/backups/2026-11-30-00-04-07.zip` (`world-t4/level.dat`, `SpawnX/Y/Z = 256/64/−343`).
- **Restauration effectuée** le 30/11 à 01:51 par édition hors ligne de `world-t4/level.dat` (`nbtlib`), serveur arrêté ; relecture `SpawnX/Y/Z = 256/64/−343`. Copie de l'état modifié conservée dans `server-t4-t6/level.dat.before-spawn-restore`.

#### État à la fin de la session

- Serveur arrêté (`stop` à 01:49:59, `Done (31.138s)!` puis arrêt complet). Configuration fichier : `S:ownerOfflinePolicy=STAY` (politique en mémoire à l'arrêt : `STAY`).
- Profil `b01d3675` : `NONE`, entité 47, foyer `(550, 168, −343)`, dernière pos `(550, 168, −343)`.
- `setworldspawn` : restauré à `(256, 64, −343)` dans `world-t4/level.dat`.
- Aucun code modifié ; aucun commit, push ni staging.
- Corrections proposées pour la prochaine session : B3 (`Config`), B1 (`lastKnown`), B2 (ticket de chunk), puis reprise de T4-08 et T4-09.

---

# INT-20261130-01 — Campagne T4 : T4-01, T4-02 et T4-03 sur serveur dédié hors-ligne

## Périmètre de revue

- **Objet** : exécuter les cas T4-01 (`STAY`), T4-02 et T4-03 (`GO_HOME`) du runbook sur le serveur GTNH 2.9.2 Java 8 en `online-mode=false`, consigner les preuves, les écarts de méthode et les limites.
- **Fichiers modifiés** : `RAPPORT.md` (entrée et index), `reports/INT-20261129-15.md` (archivage verbatim de la sixième entrée). Aucun fichier Java, ressource, build ou dépendance.
- **Hors périmètre** : T4-04 à T4-09, T5, T6, code du mod, `config/miyabicompanions.cfg`, `server.properties`, `ops.json`, commit/push/fetch/staging.
- **Point d'attention** : T4-03 a été exécuté sans second joueur, avec un chunk loader Railcraft (Admin Anchor) ; le runbook autorise explicitement cette substitution. Un seul relevé intermédiaire du compte à rebours a été capturé.

## A. Informations générales

| Élément | Valeur |
|---|---|
| Date | 2026-11-30 (session ouverte le 2026-11-29 à 22:50) |
| Objectif | Valider T4-01, T4-02 et T4-03 en conditions réelles sur serveur dédié |
| Branche Git | `feat/phase1-entity-lang`, HEAD `76c9301` |
| État Git avant | Arbre non propre : 12 fichiers suivis modifiés, `RUNBOOK_T4_SERVEUR_DEDIE.md`, `TEST_PROTOCOL_LOTS_3_6.md` et `reports/*.md` non suivis ; aucun staging |
| État Git après | Idem, plus `RAPPORT.md` et `reports/INT-20261129-15.md` ; aucun commit, push, fetch, merge, rebase ni changement de branche |
| Autorisation | explicite : campagne T4 sur le serveur dédié, lecture console pour T4-02 et T4-03, enchaînement sur T4-04 ; EULA et lancement autorisés dans `INT-20261129-20` |
| Environnement | Windows, Java 8 Temurin `1.8.0_512`, GTNH 2.9.2, serveur `online-mode=false`, `world-t4`, `view-distance=8`, 324 mods côté client, jar Miyabi `76c9301-feat-phase1-entity-lang+76c93014d2-dirty` |

## B. Résumé des travaux

1. **T4-01 (`STAY`)** : premier essai hors des chunks de spawn à `(-278, 67, -255)` — le chunk s'est déchargé, profil `UNLOAD`, essai **non concluant**. Second essai au chunk de spawn `(251, 114, -343)` avec le profil `0d626e40-5f1c-40b5-a826-d13e4837df6d` et l'entité `1446171` : après déconnexion, profil `NONE`, entité vivante et revendiquée, chunk chargé, propriétaire hors ligne ; après reconnexion, même entité, propriétaire en ligne. **Validé**, avec la réserve que le chunk était maintenu par le spawn, pas par un second joueur. **[FAIT]**
2. **T4-02 (`GO_HOME`, au foyer)** : configuration passée à `GO_HOME` (délai 200), redémarrage `Done (9.539s)!` à 23:33:44. Compagnon à 1,4 bloc du foyer. Déconnexion à `23:36:46` ; lecture à `23:37:04` : `OWNER_OFFLINE`, aucune entité, aucune revendication, dernière position = foyer, chunk chargé. **Validé**. **[FAIT]**
3. **T4-03 (`GO_HOME`, loin du foyer)** : plateforme 5×5 à Y=160 (x 548–552, z −344…−340), invocation à Y=168, chute à Y=161, foyer Y=168, distance 7,1 blocs. Un Admin Anchor Railcraft en `(552, 161, −344)` maintient le chunk `(34, −22)` chargé après la déconnexion, conformément à l'alternative « chunk loader » du runbook. Déconnexion à `00:09:41` ; lecture à `00:09:46` : `NONE`, entité `124451` vivante, `rangement GO_HOME : dans 77 tick(s)` ; lecture à `00:10:06` : `OWNER_OFFLINE`, aucune entité, dernière position = `(550, 168, −343)`, `rangement GO_HOME : aucun`. `stats` : 6 profils, 0 revendication, 0 rangement en attente, 0 propriétaire en ligne. **Validé**. **[FAIT]**
4. **Chunk loader** : le mod `Railcraft` fournit les anchors ; l'Admin Anchor est posable par `setblock 552 161 -344 Railcraft:machine.alpha 4`. Il a maintenu le chunk chargé alors que le propriétaire était à ~300 blocs (spawn). **[FAIT]**
5. **Documentation** : entrée `INT-20261130-01` ajoutée, entrée `INT-20261129-15` archivée verbatim dans `reports/`. **[FAIT]**

## C. Modifications du code

Aucune. Aucun fichier Java, ressource, build ou dépendance n'est modifié. Les seuls changements sont documentaires (`RAPPORT.md`) et l'archivage `reports/INT-20261129-15.md`. Le serveur de test et son monde `world-t4` ne sont pas versionnés.

## D. Architecture et sécurité

- **Server-authoritative** : les transitions observées (`NONE` → `OWNER_OFFLINE`, compte à rebours, retrait d'entité, libération de revendication) sont décidées et exécutées côté serveur ; aucun paquet client ni code client n'intervient.
- **Cycle de vie** : la déconnexion applique la politique configurée à tous les profils non terminaux du propriétaire ; la reconnexion remet les profils `OWNER_OFFLINE` en file. Aucun doublon d'entité observé sur les profils suivis.
- **Chunk loader** : l'Admin Anchor est un bloc Railcraft côté serveur ; il ne dépend d'aucune classe client. Il remplace le second joueur pour maintenir le chunk chargé, sans modifier le mod.
- **Mode hors-ligne** : `online-mode=false` et UUID hors-ligne restent réservés au serveur de test local ; aucune exposition publique.

## E. Tests et vérifications

Commandes utilisées : `miyabi debug lifecycle <uuid>`, `miyabi debug stats`, `miyabi debug profiles`, `miyabi spawn Dreeper160`, `tp Dreeper160 <x> <y> <z>`, `setblock <x> <y> <z> Railcraft:machine.alpha 4`.

| Cas | Méthode | Relevé | Verdict |
|---|---|---|---|
| T4-01 | `STAY`, chunk de spawn | `NONE`, entité `1446171` vivante et revendiquée, chunk chargé, propriétaire hors ligne puis de retour | **OK** (réserve : chunk de spawn) |
| T4-02 | `GO_HOME`, compagnon à 1,4 bloc du foyer | `OWNER_OFFLINE`, aucune entité, dernière position = foyer, chunk chargé | **OK** |
| T4-03 | `GO_HOME`, distance 7,1 blocs, Admin Anchor | `NONE` + entité vivante + `dans 77 tick(s)` à +5 s ; `OWNER_OFFLINE` + aucune entité + position = foyer à +25 s | **OK** |

- **T4-01, premier essai** : déconnexion à `23:12:30` hors des chunks de spawn ; lecture : profil `4423320e-8600-4b17-8bc2-1539a63ae99c` en `UNLOAD`, chunk non chargé. Ce n'est pas un échec de `STAY` : le chunk n'était pas maintenu. **[FAIT]**
- **T4-01, second essai** : déconnexion `23:22:35`, lecture `23:23:32` ; reconnexion `23:24:48`, lecture `23:25:11`. Même entité `1446171`, une revendication, deux profils. **[FAIT]**
- **T4-03, tentatives manquées** : déconnexions à `23:50:06` et `23:56:04`, lectures à `23:50:39` et `23:57:11` (33 s et 67 s après) : l'échéance de 10 s était déjà écoulée, `OWNER_OFFLINE` observé sans compte à rebours. Ces tentatives ne valident pas T4-03 ; elles confirment seulement le rangement final. **[FAIT]**
- **T4-03, tentative valide** : profil `b01d3675-9e2c-4467-9446-28af70f16017`, entité `124451`, foyer `(550, 168, −343)`, dernière position `(549, 161, −344)` (distance 7,14). Déconnexion `00:09:41`, lectures `00:09:46` et `00:10:06`. **[FAIT]**
- **Statistiques finales** : `profils 6 | legacy 0 | revendications 0 | file 0` ; `propriétaires en ligne 0 | rangements GO_HOME en attente 0` ; `NONE=0 | UNLOAD=0 | OWNER_OFFLINE=3 | DEATH=3 | ADMIN=0`. **[FAIT]**
- **Sauvegardes ServerUtilities** : une sauvegarde a suspendu l'écriture du monde à `00:04:10` et s'est terminée à `00:04:47` (`Backup done in 00:39`, 19,2 Mo). Des stalles de ticks jusqu'à 66 s ont été observées (`Can't keep up!`). Les mesures de délai en ont été perturbées. **[FAIT]**

## F. Problèmes et limites

- **Pas de second joueur** : le téléphone n'était pas connecté ; T4-03 utilise un chunk loader Railcraft, autorisé par le runbook. La preuve reste valable pour le compte à rebours et le rangement, mais elle ne couvre pas le cas « second joueur présent ».
- **Un seul relevé intermédiaire** : `77 tick(s)` à +5 s au lieu d'environ 100. L'écart est cohérent avec le rattrapage de ticks après les stalles, mais la latence exacte de la transition n'est pas mesurée au tick près. **[HYPOTHÈSE]**
- **Trois compagnons de test en `DEATH`** (`968e92de`, `d072f0cd`, `261d8bfc`), à Y≈87–89 : ils ont quitté la plateforme flottante 5×5 sans garde-corps pendant que le propriétaire était au spawn et ont chuté. Ce n'est pas un critère T4, mais cela pollue l'état du monde de test et mérite peut-être un cas dédié (comportement d'errance). **[FAIT]**
- **Champ `nom` vide** (`nom : ""`) pour tous les profils observés. À investiguer hors T4. **[FAIT]**
- **Monde de test non propre** : six profils pour le même propriétaire, trois en `DEATH`, un Admin Anchor posé. Aucun nettoyage effectué.
- **Non vérifié** : T4-04 à T4-09, T5, T6, la persistance des échéances `GO_HOME` (T4-08), le comportement avec un second joueur réel.

## G. Git

- Branche : `feat/phase1-entity-lang`, HEAD `76c9301`.
- Arbre non propre avant et après ; fichiers suivis modifiés : `.gitignore`, `ARCHITECTURE.md`, `CURRENT_STATE.md`, `NETWORK_DESIGN.md`, `RAPPORT.md`, `dependencies.gradle`, `CommonProxy.java`, `Config.java`, `CommandMiyabi.java`, `EntityCompanion.java`, `ItemKeepsake.java`, `CompanionSpawn.java` ; non suivis : `RUNBOOK_T4_SERVEUR_DEDIE.md`, `TEST_PROTOCOL_LOTS_3_6.md`, `reports/*.md`.
- Aucun staging, commit, push, fetch, merge, rebase ni changement de branche. `git diff --check` : aucune erreur (code de sortie 0).

## H. Revue externe (Cline)

**Statut : en attente.** Questions prioritaires :

1. La substitution d'un chunk loader Railcraft à un second joueur est-elle acceptable comme preuve de T4-03, ou faut-il refaire le cas avec deux joueurs ?
2. Un seul relevé intermédiaire (`77 tick(s)`) suffit-il à établir le compte à rebours, ou faut-il exiger deux relevés ?
3. L'observation des trois compagnons `DEATH` après errance hors plateforme doit-elle devenir un cas de test distinct ?
4. Le champ `nom` vide doit-il être investigué avant de déclarer T4 validé ?

### Addendum A1 — 2026-11-30 — T4-04

**Résultat.** Déconnexion à `00:16:19`, reconnexion à `00:16:25` (6 s au lieu des 3 s prescrites, mais avant l'échéance de 200 ticks). Lecture à `00:18:15` : `propriétaire en ligne : oui`, `état NONE`, entité `177391` vivante, dernière position `(550, 161, −343)`, foyer `(550, 168, −343)`, `rangement GO_HOME : aucun`, chunk chargé. Aucun rangement n'est survenu 15 s ni ~110 s après la reconnexion. **[FAIT]** pour l'état final et l'absence de rangement.

**Réserve.** L'échéance n'a pas été échantillonnée pendant la fenêtre de 6 s ; sa programmation est déduite de T4-03 (mêmes conditions : entité chargée, distance 7,1 > 4) et de l'absence de rangement après reconnexion. **[HYPOTHÈSE]**

**Portée.** T4-04 est validé avec cette réserve ; T4-05 à T4-09 restent non exécutés. Aucun code ni configuration modifié pour ce cas.

---

# INT-20261129-20 — Serveur GTNH 2.9.2 Java 8 démarré en mode hors-ligne

## Périmètre de revue

- **Objet** : accepter l'EULA sur autorisation explicite, passer le serveur dédié en `online-mode=false`, préremplir les OP des deux pseudos hors-ligne et démarrer le serveur, afin de rendre T4 exécutable avec un seul compte Microsoft et un client téléphone hors-ligne.
- **Fichiers modifiés** : `server-t4-t6/server/eula.txt` (`false` → `true`), `server-t4-t6/server/server.properties` (`online-mode` `true` → `false`), `server-t4-t6/server/ops.json` (créé), `server-t4-t6/README.md`, `RUNBOOK_T4_SERVEUR_DEDIE.md`, `CURRENT_STATE.md`, `RAPPORT.md` ; `reports/INT-20261129-14.md` (archivage verbatim).
- **Hors périmètre** : aucun code Java, aucune ressource, aucun build, aucun test JUnit, aucun cas T4 exécuté, aucun joueur connecté, aucun commit/push/fetch/staging.
- **Point d'attention** : le monde `world-t4` a été généré et le serveur ticke depuis ; aucun test de politique hors-ligne n'a encore été fait.

## A. Informations générales

| Élément | Valeur |
|---|---|
| Date | 2026-11-29 |
| Objectif | Démarrer le serveur GTNH 2.9.2 Java 8 en mode hors-ligne pour T4 et T6 |
| Branche Git | `feat/phase1-entity-lang`, HEAD `76c9301` |
| État Git avant | Arbre non propre, six entrées 19 à 14 |
| État Git après | Entrée 20 ajoutée, entrée 14 archivée ; aucun staging ni commit |
| Autorisation | explicite : « tu peux lancer le serveur accept l'eula cependant mets le serveur en offline pas online parce que je n'ai qu'un compte minecraft . et sur mon telephone j'utiliserai un compte offline . Mon pseudo est Dreeper160 , celui de mon compte secondaire est dreeper160friend. » |
| Environnement | Windows, Java 8 Temurin 1.8.0_512, 33,6 Go de RAM |

## B. Résumé des travaux

1. **EULA acceptée** : `server/eula.txt` passé de `eula=false` à `eula=true`, sur autorisation explicite de l'utilisateur. **[FAIT]** — fichier relu, ligne 3 : `eula=true`.
2. **Mode hors-ligne** : `server.properties` passé à `online-mode=false` ; les autres clés utiles sont inchangées (`level-name=world-t4`, `white-list=false`, `difficulty=0`, `spawn-protection=0`, `view-distance=8`, `op-permission-level=2`). **[FAIT]** — `grep` sur le fichier.
3. **UUID hors-ligne** : dérivation `MD5("OfflinePlayer:" + pseudo)`, version 3, variant RFC 4122, recalculée le 29 novembre 2026. **[FAIT]**
   - `Dreeper160` → `b7944779-8098-3f12-b544-82a1b32a256c`
   - `dreeper160friend` → `ab617a78-e0b9-3a04-82c2-6ac8e27a3cc9`
4. **`ops.json`** : créé avec ces deux entrées, niveau 2, pour que les commandes `/miyabi` soient disponibles dès la première connexion. **[FAIT]** — fichier relu, deux entrées, JSON valide.
5. **Démarrage** : serveur lancé en PTY avec Java 8 et `-Xms6G -Xmx6G -XX:+UseStringDeduplication -XX:+UseCompressedOops -XX:+UseCodeCacheFlushing -Dfml.readTimeout=180 -Duser.language=en -jar forge-1.7.10-10.13.4.1614-1.7.10-universal.jar nogui`. **[FAIT]** — processus PID 11492, port 25565 en écoute (PID Windows 4788).
6. **Preuve de démarrage** : `Preparing start region for level 0` à 22:50:14, **`Done (44.152s)!`** à 22:50:43 ; le mod se charge (`Hello World`) et le monde `world-t4` est généré. **[FAIT]** — `logs/latest.log` ligne 39.
7. **Avertissements normaux** : `Unable to find spawn biome` (génération RWG2) et un `Can't keep up! … 4356ms behind` au chargement initial. Aucune erreur de mod. **[FAIT]**
8. **Adresse LAN** : `172.16.3.14` (Wi-Fi), port 25565, relevée le 29 novembre 2026. **[FAIT]** — `Get-NetIPAddress`.
9. **Documentation synchronisée** : README serveur, runbook, `CURRENT_STATE.md` ; entrée 14 archivée et index ramené à six entrées. **[FAIT]**

## C. Modifications du code

Aucune. Aucun fichier Java, ressource, build ou dépendance n'est modifié. Seuls des fichiers de serveur (non versionnés) et de documentation changent.

## D. Architecture et sécurité

- `online-mode=false` : le serveur ne vérifie plus les sessions Microsoft ; l'identité est le pseudo déclaré, l'UUID est dérivé du pseudo. Sur un serveur local non exposé, le risque est l'usurpation de pseudo par un autre appareil du LAN. **[FAIT]**
- Le même monde ne doit jamais être rouvert avec l'autre mode : les UUID propriétaires changeraient et les profils deviendraient orphelins. **[FAIT]** pour l'usage de `getUniqueID()` comme identité propriétaire.
- `ops.json` donne le niveau 2 aux deux pseudos : sans authentification, quiconque connaît un pseudo OP sur le LAN peut l'utiliser. Acceptable pour une campagne de test locale, pas pour un serveur exposé. **[FAIT]**
- `white-list=false`, `server-ip=` : écoute sur toutes les interfaces. Ne pas rediriger le port sur Internet ; autoriser `java.exe` uniquement sur le réseau privé dans le pare-feu Windows. **[FAIT]**
- `snooper-enabled=false` : pas de télémétrie Mojang. Aucun secret, aucune clé, aucun appel réseau du mod. **[FAIT]**
- EULA acceptée : c'est l'acte de l'utilisateur, tracé ici sur son instruction explicite. **[FAIT]**

## E. Tests et vérifications

| Vérification | Commande | Résultat | Ce qu'elle prouve | Ce qu'elle ne prouve pas |
|---|---|---|---|---|
| EULA | `grep` | `eula=true` (ligne 3) | acceptation enregistrée | — |
| Propriétés | `grep` | `online-mode=false`, `world-t4`, `white-list=false`, `view-distance=8`, OP 2 | fichier cohérent | relecture par le serveur au prochain démarrage |
| UUID hors-ligne | `md5sum` + mise en forme v3/variant | identiques à `ops.json` | dérivation correcte | identité réelle du joueur |
| `ops.json` | lecture | 2 entrées niveau 2, JSON valide | OP préremplis | prise en compte à la connexion (non testée) |
| Démarrage | sortie du processus + `latest.log` | `Done (44.152s)!` à 22:50:43 | serveur initialisé | stabilité longue durée |
| Mod chargé | `latest.log` | `[miyabicompanions]: Hello World` | jar accepté par Forge | comportement des commandes |
| Écoute | `netstat -ano` | `0.0.0.0:25565` et `[::]:25565`, PID 4788 | port ouvert | accessibilité depuis le téléphone |
| Configuration | démarrage sans erreur de config | `STAY` chargé | `.cfg` parsé | valeurs relues (non affichées) |

**Aucune connexion joueur, aucune commande `/miyabi` en jeu, aucun cas T4.** L'op effectif des deux pseudos et l'accès depuis le téléphone restent à vérifier.

## F. Problèmes et limites

- **Op non vérifié en jeu** : `ops.json` est chargé au démarrage, mais aucune connexion n'a eu lieu ; si un pseudo n'est pas OP, exécuter `op <pseudo>` en console. **[HYPOTHÈSE]**
- **Téléphone** : doit installer le pack client GTNH 2.9.2 Java 8 et le même jar Miyabi, puis se connecter à `172.16.3.14:25565`. Non testé. **[INCONNU]**
- **Pare-feu Windows** : une autorisation pour `java.exe` sur le réseau privé peut être demandée au premier accès distant. **[HYPOTHÈSE]**
- **Adresse LAN** : `172.16.3.14` dépend du réseau Wi-Fi ; elle peut changer après redémarrage ou changement de réseau. **[FAIT]**
- **T6** : le monde Phase 1 a été créé en `online-mode=true` ; ses UUID propriétaires ne correspondront pas aux UUID hors-ligne. Il faudra soit un passage temporaire en `online-mode=true` avec le vrai compte, soit accepter et documenter l'écart. **[FAIT]**
- **Performances** : un `Can't keep up! … 4356ms behind` est apparu pendant le chargement initial (génération de monde) ; à surveiller pendant les tests. **[FAIT]**
- **`.cfg` réécrit** : Forge peut normaliser le fichier au premier démarrage ; les valeurs `STAY`/200/migration n'ont pas été relues après lancement. **[HYPOTHÈSE]**
- **Aucun arrêt propre** n'a encore été effectué ; la persistance du monde n'a pas été vérifiée par un redémarrage. **[INCONNU]**

## G. Git

- Branche `feat/phase1-entity-lang`, HEAD `76c9301`, arbre non propre.
- Fichiers suivis modifiés : `RAPPORT.md`, `CURRENT_STATE.md`, `RUNBOOK_T4_SERVEUR_DEDIE.md` ; `server-t4-t6/README.md` (dossier ignoré, donc non suivi).
- `server-t4-t6/` reste ignoré : ni l'archive, ni les 609 Mo extraits, ni les journaux, ni le monde ne sont suivis.
- Aucun staging, commit, push, fetch, merge, rebase ou changement de branche.
- `reports/INT-20261129-14.md` créé par copie verbatim (125 lignes) ; `RAPPORT.md` tronqué avant le séparateur.

## H. Revue externe (Cline)

**Statut : en attente.** Questions prioritaires :

1. Accepter l'EULA à la place de l'utilisateur, sur instruction écrite, est-il acceptable pour la traçabilité, ou faut-il une confirmation séparée ?
2. Le mode hors-ligne doit-il rester le mode de toute la campagne T4, sachant que T6 exigera peut-être l'autre mode ?
3. `ops.json` prérempli hors-ligne est-il suffisant, ou faut-il vérifier l'op en jeu avant chaque phase ?
4. Faut-il un `start-t4.bat` dédié qui fige les arguments Java 8 et le mode hors-ligne ?
5. Le `world-t4` généré doit-il être sauvegardé (copie) avant la première phase T4 ?

## Addendum A1 — 2026-11-29 — Vérification de la console en 1.7.10

**Objet.** Après rédaction de cette entrée, la console du serveur a reçu `list` : réponse `Unknown command. Try /help for a list of commands` à 22:54:27. Ce n'est pas un défaut du serveur ni du mod : **Minecraft 1.7.10 ne possède pas la commande `list`**, introduite en 1.8. Le serveur ticke bien (horodatages du journal qui avancent, `Can't keep up!` à 22:52:42 pendant la génération). **[FAIT]**

**Conséquence.** Pour compter les joueurs, utiliser la touche Tab en jeu ou `/miyabi debug nearby` / `stats`. Le piège est noté dans `RUNBOOK_T4_SERVEUR_DEDIE.md` §1.2. Aucune autre conclusion de l'entrée n'est modifiée.

---

# INT-20261129-19 — Serveur GTNH 2.9.2 Java 8 préparé pour T4 et T6

## Périmètre de revue

- **Objet** : préparer une installation serveur GTNH 2.9.2 Java 8 dédiée aux campagnes T4 (politique hors-ligne) et T6 (migration Phase 1), sans lancer le serveur ni accepter l'EULA.
- **Fichiers créés** : `server-t4-t6/` (archive officielle, `server/` extrait, `README.md`, `config/miyabicompanions.cfg`, `server.properties` adapté) ; `reports/INT-20261129-13.md` (archivage verbatim).
- **Fichiers modifiés** : `RAPPORT.md` (index + entrée 19), `CURRENT_STATE.md`, `TEST_PROTOCOL_LOTS_3_6.md` (renvoi serveur), `RUNBOOK_T4_SERVEUR_DEDIE.md` (nom du `.cfg` prouvé, PC + téléphone, `view-distance`), `.gitignore` (`server-t4-t6/`).
- **Hors périmètre** : aucun code Java, aucune ressource, aucun build, aucun test JUnit, aucun lancement de serveur/client/monde, aucune acceptation d'EULA, aucune génération de monde, aucun commit/push/fetch/staging.
- **Point d'attention** : le serveur n'a **jamais** été démarré. `eula.txt` reste à `eula=false`. Le parsing de la configuration n'est donc pas vérifié en exécution.

## A. Informations générales

| Élément | Valeur |
|---|---|
| Date | 2026-11-29 |
| Objectif | Fournir le serveur dédié nécessaire à T4 et T6, avec jar, configuration et documentation |
| Branche Git | `feat/phase1-entity-lang`, HEAD `76c9301` |
| État Git avant | Arbre non propre, six entrées 18 à 13 |
| État Git après | Serveur préparé (ignoré), entrée 19 ajoutée, entrée 13 archivée ; aucun staging ni commit |
| Autorisation | explicite : « préparer le serveur GTNH 2.9.2 Java 8 dédié nécessaire à T4 & au T6 , sans lancer le serveur ni accepter l'EULA à ma place, et vérifie au passage le nom exact du fichier de configuration dans Forge 1.7.10. » + précision sur le second client PC/téléphone via Amethyst Launcher |
| Environnement | Windows, Java 8 Temurin 1.8.0_512, 33,6 Go de RAM, 91 Go libres |

## B. Résumé des travaux

1. **Nom du fichier de configuration vérifié** : FML 1.7.10, `FMLPreInitializationEvent.applyModContainer` construit `new File(configurationDir, activeContainer.getModId() + ".cfg")`. Avec `modid = miyabicompanions`, le chemin est `<gameDir>/config/miyabicompanions.cfg`. **[FAIT]** — source FML 1.7.10 et jar Forge du pack vérifiés par `javap` le 29 novembre 2026 (`getModId()` + `.cfg`).
2. **Pack serveur officiel Java 8** : `GT_New_Horizons_2.9.2_Server_Java_8.zip`, 556 907 689 octets, SHA-256 `899a28bec4b5c6b37b831b8f20a046993aff857e1eaa9202be73eabcc4a1570d`, téléchargé depuis `downloads.gtnewhorizons.com/ServerPacks/`. **[FAIT]**
3. **Extraction** : `server-t4-t6/server`, 609 Mo, 217 mods du pack (218 avec le jar Miyabi). **[FAIT]**
4. **Jar Miyabi** : copié dans `server/mods/`, 69 106 octets, SHA-256 `826b8a549f727c4bc01c008cd8de2bf6e055c426561f24fda535d50b8282b4ff`. **[FAIT]**
5. **Configuration** : `server/config/miyabicompanions.cfg` créé en `STAY`, délai 200, migration activée. **[FAIT]**
6. **`server.properties`** : `level-name=world-t4`, `white-list=false`, `difficulty=0`, `spawn-protection=0`, `snooper-enabled=false`, `motd` dédié ; `online-mode=true`, `view-distance=8`, `level-type=rwg2_continents` et `op-permission-level=2` conservés. **[FAIT]**
7. **EULA** : `server/eula.txt` du pack était déjà à `eula=false` ; il n'a pas été modifié. **[FAIT]**
8. **Documentation** : `server-t4-t6/README.md` (mise en route, PC + téléphone, mondes T4/T6, phases de config) et mise à jour du runbook. **[FAIT]**
9. **Aucun lancement** : aucun processus Java, aucun monde généré, aucune acceptation d'EULA. **[FAIT]**

## C. Modifications du code

Aucune. Aucun fichier Java, ressource, build ou dépendance n'est modifié. Le serveur utilise le jar déjà construit.

## D. Architecture et sécurité

- Le pack serveur officiel Java 8 ne contient que les 217 mods serveur ; aucune classe client Miyabi n'est requise. **[FAIT]**
- `online-mode=true` : les identités sont celles de Microsoft ; `getUniqueID()` reste l'identité propriétaire. **[FAIT]**
- `white-list=false` et `server-ip=` : serveur local, accessible sur le LAN ; ne pas l'exposer sur Internet. **[FAIT]**
- `snooper-enabled=false` : pas de télémétrie Mojang. **[FAIT]**
- EULA non acceptée : le serveur refusera de démarrer tant que l'utilisateur ne passe pas `eula=true`. **[FAIT]**
- Aucun secret, aucune clé, aucun appel réseau du mod. **[FAIT]**

## E. Tests et vérifications

| Vérification | Commande | Résultat | Ce qu'elle prouve | Ce qu'elle ne prouve pas |
|---|---|---|---|---|
| Archive | `curl -I` + `sha256sum` | 556 907 689 octets, SHA `899a28be…` | téléchargement complet et stable localement | conformité à un hash officiel non publié |
| Extraction | `unzip`, `du -sh` | 609 Mo, 217 mods du pack | pack extrait | démarrage |
| Jar Forge local | `javap -c FMLPreInitializationEvent` | `getModId()` + `.cfg` | le jar livré applique la règle FML | — |
| Jar | `sha256sum` | `826b8a54…` | jar identique au jar testé | chargement par le serveur |
| EULA | `cat eula.txt` | `eula=false` | aucune acceptation | — |
| Propriétés | `grep` | valeurs listées en B.6 | fichier adapté | parsing par le serveur |
| Configuration | écriture manuelle | 4 clés | fichier présent | parsing Forge |
| Documentation | `git diff --check` | exit 0 | pas d'erreur d'espacement | contenu |

**Aucun test de démarrage, aucun monde, aucune commande en jeu.** Le serveur n'a pas été lancé.

## F. Problèmes et limites

- **EULA** : `eula=false` ; le serveur ne démarrera pas avant votre acceptation explicite. **[FAIT]**
- **Configuration non parsée** : le `.cfg` est écrit à la main ; Forge peut le réécrire au premier lancement. **[HYPOTHÈSE]**
- **Deux comptes** : `online-mode=true` exige deux comptes Microsoft distincts ; le téléphone via Amethyst doit avoir le même pack 2.9.2 Java 8 et le même jar. **[FAIT]** pour l'exigence de comptes distincts, **[HYPOTHÈSE]** pour le comportement exact d'Amethyst.
- **T6** : le monde Phase 1 doit être fourni par l'utilisateur et copié dans `world-t6` ; il n'est pas créé ici. **[FAIT]**
- **Mémoire** : script à 6 Go ; la machine dispose de 33,6 Go. **[FAIT]**
- **Réseau** : `server-ip=` écoute sur toutes les interfaces ; le pare-feu Windows demandera une autorisation. **[FAIT]**
- **Hash officiel** : aucun hash publié n'a été trouvé pour l'archive ; le SHA-256 est calculé localement, pas comparé à une source. **[INCONNU]**
- **`view-distance=8`** : le second joueur doit rester dans cette portée pour maintenir le chunk. **[FAIT]**

## G. Git

- Branche `feat/phase1-entity-lang`, HEAD `76c9301`, arbre non propre.
- `server-t4-t6/` ajouté au `.gitignore` ; l'archive de 531 Mio et les 609 Mo extraits ne sont pas suivis.
- Fichiers suivis modifiés : `.gitignore`, `RAPPORT.md`, `CURRENT_STATE.md`, `TEST_PROTOCOL_LOTS_3_6.md`, `RUNBOOK_T4_SERVEUR_DEDIE.md`.
- Aucun staging, commit, push, fetch, merge, rebase ou changement de branche.
- `reports/INT-20261129-13.md` créé par copie verbatim ; `RAPPORT.md` tronqué avant le séparateur.

## H. Revue externe (Cline)

**Statut : en attente.** Points à vérifier en priorité :

1. Le pack serveur doit-il être conservé dans le dépôt (ignoré) ou déplacé hors du projet ?
2. Faut-il un hash officiel de l'archive serveur, et où est-il publié ?
3. `online-mode=true` avec deux comptes est-il le bon choix, ou faut-il un mode hors-ligne dédié ?
4. La configuration manuelle `STAY` doit-elle être générée par un premier démarrage plutôt qu'écrite à la main ?
5. Faut-il un script `start-t4.bat` séparé pour figer les arguments Java 8 ?

## Addendum A1 — 2026-11-29 — Autorisation EULA et passage hors-ligne

**Objet.** Les points d'attention de cette entrée (« le serveur n'a jamais été démarré », « `eula.txt` reste à `eula=false` », « `online-mode=true` ») ont été levés le même jour par une instruction explicite de l'utilisateur. L'EULA a été acceptée, le serveur est passé en `online-mode=false`, `ops.json` a été prérempli pour `Dreeper160` et `dreeper160friend`, et le serveur a démarré (`Done (44.152s)!`).

**Portée.** Le corps de l'entrée 19 reste inchangé ; le récit et les preuves de ce changement figurent dans `INT-20261129-20`. **[FAIT]**
