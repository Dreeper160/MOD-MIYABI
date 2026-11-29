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
| `INT-20261129-04` | 2026-11-29 03:30 → 04:10 | Hitbox alignée sur le modèle, objet « Miyabi Keepsake », commande `/miyabi spawn` avec complétion ; archivage de `INT-20261128-02` | en attente |
| `INT-20261129-03` | 2026-11-29 02:47 → 03:25 | Test A en client de développement : chargement, rendu, spawn par `/summon`, nametag persistant ; `WARN` de premier spawn passé en `DEBUG` ; archivage de `INT-20261128-01` | en attente |
| `INT-20261129-02` | 2026-11-29 02:45 → 03:10 | Modèle, rendu et texture placeholder du compagnon ; archivage de `INT-20261128-00` | en attente |
| `INT-20261129-01` | 2026-11-29 02:00 → 02:40 | Reprise après passation : audit de l'entité, corrections `EntityCompanion`, nom d'enregistrement et documentation des proxies | en attente |
| `INT-20261128-04` | 2026-11-28 22:10 → 22:20 | Retrait du `LICENSE` MIT de démonstration et constat des versions de plugins et des JVM | en attente |
| `INT-20261128-03` | 2026-11-28 20:50 | Transition organisationnelle : Gemini CLI → Cline + Nemotron, suppression de `GEMINI.md` | en attente |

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

---

# INT-20261129-01 — Reprise après passation : audit, corrections de l'entité et de l'enregistrement

## Périmètre de revue

- **Fichiers modifiés** : `src/main/java/com/miyabi/companions/entity/EntityCompanion.java` (créé par un agent précédent, puis réécrit), `src/main/java/com/miyabi/companions/CommonProxy.java` (bloc d'enregistrement réécrit), `RAPPORT.md` (index + présente entrée).
- **Actions en lecture seule** : sources MCP patchées locales (`build/rfg/mcp_patched_minecraft-sources.jar`), fichiers Gradle, `git status`, `git diff`.
- **Hors périmètre, volontairement** : aucun rendu, aucune texture, aucune commande en jeu, aucun lancement de client ou de serveur, aucune opération Git.

## A. Informations générales

| Élément | Valeur |
|---|---|
| Date / heure | 2026-11-29, de ~02:00 à ~02:40 (horodatage des compilations, non instrumenté) |
| Objectif | Reprendre le travail interrompu d'un agent précédent : auditer `EntityCompanion` et son enregistrement, corriger les défauts constatés, sans élargir le périmètre |
| Branche Git | `chore/review-tooling`, HEAD `bdfc589` |
| État Git avant | `M CommonProxy.java`, `D src/main/resources/LICENSE`, `?? entity/`, `?? RAPPORT.md`, `?? AGENTS.md`, `?? .clinerules/`, `?? .coderabbit.yaml`, `?? runserver.out`, `?? runserver.err` ; aucun staging |
| État Git après | Identique, à l'exception du contenu de `entity/EntityCompanion.java`, de `CommonProxy.java` et de `RAPPORT.md` |
| Autorisation | Explicite et bornée, lot par lot : audit seul, puis `EntityCompanion.java`, puis `CommonProxy.java` |

## B. Résumé des travaux

1. **Audit du code hérité.** Deux fichiers ont été examinés puis confrontés aux sources MCP 1.7.10 : `EntityCompanion.java` et l'enregistrement dans `CommonProxy.preInit`.
2. **Défaut bloquant constaté** : `EntityCompanion.entityInit()` ne rappelait pas `super.entityInit()`. Une redéfinition Java remplace la méthode parente ; les indices `DataWatcher` 6 à 11 (santé, potions, nom, label) n'étaient donc jamais enregistrés. Le constructeur d'`EntityLivingBase` appelle `setHealth(getMaxHealth())` → `updateObject(6, …)` → `NullPointerException` sur un `WatchableObject` absent : **l'entité ne pouvait pas être instanciée**, malgré une compilation réussie.
3. **Autres défauts corrigés** :
   - `poseId` jamais restauré ni relu depuis le `DataWatcher` (valeur toujours 0 côté client) ;
   - `profileUuid` écrasé par `UUID(0,0)` quand les clés NBT manquaient (identité partagée entre entités) ;
   - `readSpawnData` levait `IllegalArgumentException`, que `EntitySpawnHandler` relaie via `Throwables.propagate` (échec du canal Netty) ;
   - `getName()` n'était relié à aucun mécanisme d'affichage Minecraft ;
   - la variante n'était pas synchronisée.
4. **Corrections appliquées** : `super.entityInit()` + indices 12 (variante) et 13 (pose) ; getters lisant le `DataWatcher` ; pose non persistée (état de présentation dérivé) ; lecture NBT défensive via `readUuid(...)` (type vérifié, UUID nul rejeté, UUID aléatoire conservé) ; format de spawn fixe de 32 octets (deux UUID) ; rejet sans exception avec `setDead()` et compteur consultable ; nom recopié dans le nom vanilla via `setCustomNameTag` redéfini, avec `sanitizeName` (null → `""`, plafond 64, paires de surrogats préservées).
5. **Enregistrement Forge** : nom `"MiyabiCompanion"` (soit `/summon miyabicompanions.MiyabiCompanion`), récupération unique du conteneur, garde unique, paramètres 80 / 3 / true inchangés, commentaire sur `findGlobalUniqueEntityId()` (non réservant) et sur l'exécution bilatérale via `ClientProxy`.

## C. Modifications du code

| Chemin | Nature | Comportement | Interactions |
|---|---|---|---|
| `entity/EntityCompanion.java` | réécrit (331 lignes) | Identité UUID défensive, variante et pose synchronisées, spawn 32 octets, rejet sans exception, nom vanilla | Aucun import client ; dépend de `MiyabiCompanions` pour le logger |
| `CommonProxy.java` | bloc d'enregistrement réécrit | Nom `MiyabiCompanion`, conteneur récupéré une fois, commentaires de portée | `ClientProxy` hérite de `preInit` ; aucune signature modifiée |
| `RAPPORT.md` | index + présente entrée | Traçabilité | Entrées antérieures inchangées |

## D. Architecture et sécurité

| Domaine | Conséquence |
|---|---|
| Autorité serveur / client | L'entité reste une projection ; le profil durable arrive en Phase 2. Aucune décision de gameplay côté client. |
| Frontières de modules | `EntityCompanion` n'importe ni `...client`, ni `...data/sim/network`. |
| Synchronisation | `DataWatcher` indices 12 et 13 uniquement ; aucun chevauchement avec 6-11 (vanilla). |
| Données non fiables | `readSpawnData` traite un flux serveur→client : contrôle de taille avant toute lecture, aucune allocation guidée par une valeur lue, aucune exception, entité marquée morte si le profil est invalide. |
| Persistance | NBT : UUID validés, nom et variante ; pose volontairement non persistée (état dérivé). |
| Performance | Aucun code par tick ajouté ; `setPoseId`/`setVariant` n'émettent un paquet que si la valeur change (`DataWatcher.updateObject`). |

## E. Tests et vérifications

| # | Commande | Résultat | Ce que cela démontre | Ce que cela ne démontre pas |
|---|---|---|---|---|
| 1 | Lecture des sources MCP (`Entity`, `EntityLivingBase`, `EntityLiving`, `DataWatcher`, `EntityRegistry`, `FMLMessage`, `EntitySpawnHandler`, `ItemNameTag`) | Signatures et comportements relevés | Les API existent avec ces signatures en 1.7.10 | Le comportement en jeu |
| 2 | `./gradlew compileJava` (après lot A) | `BUILD SUCCESSFUL in 20s`, exit 0, aucun avertissement `javac` | Le code compile | Qu'il s'exécute |
| 3 | `javap -v` sur la classe compilée | `major version: 52` | Cible Java 8 respectée | — |
| 4 | `./gradlew compileJava` (après correction du nom) | `BUILD SUCCESSFUL`, exit 0 | Le code compile | — |
| 5 | `./gradlew compileJava` (après lot B) | `BUILD SUCCESSFUL in 7s`, exit 0 | Le code compile | L'enregistrement réel dans Forge |
| 6 | `git status --short`, `git diff --stat` | Seuls les fichiers attendus | Périmètre respecté | — |

Aucun lancement de Minecraft, aucun serveur, aucun monde, aucune acceptation d'EULA.

## F. Problèmes et limites

- **Aucun test en jeu** : spawn, `/summon`, gravité, `/kill`, rechargement de chunk, aller-retour NBT restent **NON VÉRIFIÉS**.
- **`spotlessCheck` non exécuté** : la mise en forme peut différer du formateur GTNH (ordre des imports notamment).
- **NBT déjà divergents** : un NBT où `MiyabiName` diffère de `CustomName` serait résolu en faveur de `MiyabiName`. Aucun monde ne contient cette entité.
- **Aucun chemin de spawn** : ni objet d'invocation, ni commande, ni rendu enregistré à ce stade.
- **Incident hérité** : un `runServer` avait été lancé par l'agent précédent (2026-11-29 00:23) ; il s'est arrêté sur l'invite EULA (`EULA not accepted!`). Aucun `eula.txt`, aucun monde créé. Les journaux `runserver.out` / `runserver.err` restent à la racine et ne sont couverts par aucune règle de `.gitignore`.
- **Addendum `INT-04`** (archivage du plan technique) : approuvé mais **non rédigé** à ce stade.
- **Texte de texture absent** : le rendu prévu référencera `assets/miyabicompanions/textures/entity/companion.png`, fichier qui reste à créer.

## G. Git

| | Avant | Après |
|---|---|---|
| Branche | `chore/review-tooling` | inchangée |
| HEAD | `bdfc589` | `bdfc589` |
| Fichiers suivis modifiés | `CommonProxy.java` (hérité), `LICENSE` supprimé (hérité) | identiques |
| Non suivis | `entity/`, `RAPPORT.md`, `AGENTS.md`, `.clinerules/`, `.coderabbit.yaml`, `runserver.*` | identiques |
| Staging | vide | vide |

- Commits : **aucun**. Push / pull / fetch / merge / rebase / changement de branche : **aucun**.
- Synchronisation distante : **[INCONNU]**.

## H. Revue externe (Cline)

**Statut : en attente.** Points à vérifier en priorité :

1. La correction `super.entityInit()` et l'usage des indices 12/13 sont-ils suffisants, compte tenu de la chaîne `Entity → EntityLivingBase → EntityLiving → EntityCreature` ?
2. Le choix de ne pas persister la pose (état dérivé) est-il cohérent avec la Phase 2 (persistance de l'intention plutôt que de l'apparence) ?
3. Le rejet par `setDead()` (l'entité reste un tick dans `loadedEntityList`) est-il acceptable, et la fenêtre d'une image après ajout d'un renderer doit-elle être documentée comme limite ?
4. Le format de spawn à 32 octets et la disparition de la sérialisation manuelle du nom sont-ils conformes au contrat de `IEntityAdditionalSpawnData` ?
5. `findGlobalUniqueEntityId()` conservé sans réservation : le commentaire ajouté suffit-il avant l'arrivée d'un second type d'entité ?

---

# INT-20261128-04 — Retrait du `LICENSE` de démonstration et constat de l'environnement de développement

## Périmètre de revue

- **Fichier supprimé** : `src/main/resources/LICENSE` (fichier MIT de démonstration hérité du template).
- **Fichier modifié** : `RAPPORT.md` (index + présente entrée).
- **Actions en lecture seule** : inspection des fichiers Gradle, `.vscode/`, `.java-version`, `gradle/` ; commandes Gradle de diagnostic (`--version`, `buildEnvironment`, `help --info`, `help --debug`, `javaToolchains`, `tasks --all`, `help --task runClient`) ; lecture des sources Forge/Minecraft locales (`build/rfg/mcp_patched_minecraft-sources.jar`).
- **Hors périmètre, volontairement** : aucun code Java, aucune configuration Gradle, aucun document technique, aucune dépendance, aucune mise à jour de plugin, aucune compilation, aucun lancement de client ou de serveur, aucun test, aucune opération Git.

## A. Informations générales

| Élément | Valeur |
|---|---|
| Date / heure | 2026-11-28, de ~22:10 à ~22:20 (horodatage issu des relevés de commandes, non instrumenté) |
| Objectif | Deux lots autorisés : (0) lever l'ambiguïté du `LICENSE` MIT hérité du template sans choisir de licence ; (1A) constater les versions de plugins réellement résolues et les JVM du projet, sans lancer de run |
| Branche Git | `chore/review-tooling` |
| État Git avant | `bdfc589` ; aucun fichier suivi modifié ; quatre éléments non suivis : `.clinerules/`, `.coderabbit.yaml`, `AGENTS.md`, `RAPPORT.md` ; aucun staging |
| État Git après | Même commit ; un fichier suivi supprimé non stagé : `D src/main/resources/LICENSE` ; mêmes éléments non suivis ; **aucun staging**, aucun commit |
| Relevés bruts | Non conservés hors de cette entrée (aucun journal de build archivé pendant l'intervention) |
| Autorisation | Explicite, bornée aux lots 0 et 1A ; lancement de `runClient`/`runServer`, compilation, tests et acceptation d'EULA explicitement **exclus** |

## B. Résumé des travaux

**Lot 0 — `LICENSE`**

1. `git log --follow` sur les deux fichiers : `src/main/resources/LICENSE` et `LICENSE-template` proviennent tous deux du commit `23d692b` (« Phase 1 : import du template officiel GTNH (starter.zip) », 2026-11-28 01:35:09). Ce sont les fichiers de démonstration du template, avec des champs de copyright **non renseignés** (`[year] [fullname]` et `<year> <copyright holders>`).
2. `unzip -l build/libs/miyabicompanions-bdfc589.jar` : entrée `LICENSE` présente (1 068 o) à la racine de l'archive, aux côtés de `mcmod.info` — le fichier était donc **embarqué dans le jar distribué**.
3. Recherche de références : `grep -rn -i "license"` sur `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, `dependencies.gradle`, `repositories.gradle`, `jitpack.yml`, `.github/` → **aucune référence** à ce fichier. Les deux occurrences trouvées dans `gradle.properties` concernent la licence de JvmDowngrader et une note générique de conformité. Aucun script Gradle ne copie ni n'exige ce fichier : le jar l'inclut par la mécanique standard des ressources.
4. Aucune référence documentaire ne pointe vers `src/main/resources/LICENSE` ; `ROADMAP.md` (Phase 1), `ARCHITECTURE.md` §10.1 et `TOOLS.md` §7 exigent au contraire l'absence de fichier `LICENSE`. Aucune correction documentaire n'était donc nécessaire.
5. `src/main/resources/LICENSE` **supprimé** ; `LICENSE-template` **conservé** à la racine ; aucune licence choisie, aucun remplacement, aucun nouveau fichier de licence, aucune métadonnée modifiée (`mcmod.info` intact).

**Lot 1A — environnement de développement**

6. Fichiers Gradle inspectés : `build.gradle.kts` (applique `com.gtnewhorizons.gtnhconvention` sans version), `settings.gradle.kts` (`gtnhsettingsconvention` 2.0.33 + dépôt GTNH Maven), `gradle.properties`, `gradle/gradle-daemon-jvm.properties` (`toolchainVersion=25`), `gradle/wrapper/gradle-wrapper.properties` (Gradle 9.7.1), `.java-version` (25), `.vscode/settings.json` et `.vscode/extensions.json`.
7. Versions réellement résolues constatées par commandes de diagnostic (voir § E) : GTNHGradle **2.0.33**, RetroFuturaGradle **2.0.5**, `gtnhsettingsconvention` **2.0.33**, Spotless **8.10.2**, foojay-resolver 1.0.0. **Identiques à `TOOLS.md` §6.1 A** ; aucune divergence.
8. JVM du daemon Gradle constatée : Java **25** (`--version` : launcher JVM Microsoft 25.0.1 ; daemon JVM compatible Java 25 d'après `gradle-daemon-jvm.properties` ; log de tâche : Temurin 25.0.4.1).
9. JVM de compilation et JVM de `runClient`/`runServer` : **non vérifiées** — cela exigerait une compilation ou un lancement, explicitement interdits. L'incertitude **B.1** de `TOOLS.md` §6.1 **reste ouverte**. Constat indirect seulement : le jar existant est en bytecode major 52.
10. Gradle signale « Build script update from 2.0.33 to 2.0.34 available ». **Non appliquée** : mise à jour de plugin hors périmètre.
11. Préparation (analyse seule) d'un plan technique pour `EntityCompanion` : signatures vérifiées dans `build/rfg/mcp_patched_minecraft-sources.jar`. Aucun fichier créé, aucun code écrit.

## C. Modifications du code

Aucun code Java, Gradle ou ressource **ajouté**. Une ressource **supprimée** :

| Chemin | Nature | Sections / lignes | Comportement ajouté ou modifié | Interactions |
|---|---|---|---|---|
| `src/main/resources/LICENSE` | supprimé | 21 lignes | Retrait du texte MIT de démonstration embarqué dans le jar ; plus aucune licence implicite annoncée par l'artefact | Aucun script Gradle ne le référençait ; `mcmod.info` inchangé ; le jar déjà construit conserve l'ancienne entrée tant qu'il n'est pas reconstruit |
| `RAPPORT.md` | modifié | index + présente entrée | Traçabilité de l'intervention | Entrées antérieures strictement inchangées |

## D. Architecture et sécurité

| Domaine | Conséquence |
|---|---|
| Autorité serveur / client | **Non concerné** — aucune ligne de code, aucune entité. |
| Paquets réseau et autorisations | **Non concerné** — aucun paquet, aucun handler. |
| Persistance et cycle de vie | **Non concerné** — aucun profil, aucune entité, aucun `WorldSavedData`. |
| Performances et scheduler | **Non concerné** — aucun code par tick. |
| Compatibilité Forge 1.7.10 / GTNH 2.9.2 / Java 8 | **Non concerné fonctionnellement** ; le périmètre Java/bytecode est inchangé (jar existant en major 52). |
| Licence du projet | **Toujours non tranchée** — le retrait du fichier de démonstration ne choisit aucune licence et ne publie rien. |

## E. Tests et vérifications

| # | Commande | Environnement | Résultat | Ce que cela démontre | Ce que cela ne démontre pas |
|---|---|---|---|---|---|
| 1 | `git log --follow -- src/main/resources/LICENSE LICENSE-template` | Git Bash, dépôt local | Un seul commit pour chacun : `23d692b` (import du template) | L'origine template des deux fichiers | Qu'ils soient conformes à une intention de l'utilisateur |
| 2 | `unzip -l build/libs/miyabicompanions-bdfc589.jar` | idem | Entrée `LICENSE` (1 068 o) présente | Le fichier était bien embarqué dans le jar | Que le jar soit à jour (il date de 02:10) |
| 3 | `grep -rn -i license` sur scripts Gradle, `jitpack.yml`, `.github/` | idem | Aucune référence au fichier de ressources | La suppression ne casse aucun build | Qu'aucun outil externe ne l'exige |
| 4 | `./gradlew --version` | `JAVA_HOME` = JDK 25 (Microsoft 25.0.1), Gradle 9.7.1 | Launcher JVM 25.0.1 ; daemon JVM compatible Java 25 | La version du wrapper et la JVM du daemon | La JVM de compilation ou de jeu |
| 5 | `./gradlew tasks --all` | idem | `runClient`, `runServer`, `runObfClient/Server`, `runVanillaClient/Server`, `runClient17/21/25`, `runServer17/21/25`, `spotless*`, `jar`, `build` | La distinction tâches de base / tâches modernes existe bien | La JVM réellement utilisée par ces tâches |
| 6 | `./gradlew help --task runClient` | idem | « Runs the deobfuscated client with your mod », groupe `Modded Minecraft` | La tâche existe et son intention | Sa JVM effective — **NON VÉRIFIÉ** |
| 7 | `./gradlew buildEnvironment` | idem | `spotless-plugin-gradle:8.10.2`, `foojay-resolver:1.0.0` | Les dépendances du buildscript de projet | Les plugins de convention (chargés par `settings.gradle.kts`) |
| 8 | `./gradlew help --info` | idem | `Resolved plugin [id: 'com.gtnewhorizons.gtnhsettingsconvention', version: '2.0.33']`, `Resolved plugin [id: 'com.gtnewhorizons.gtnhconvention']`, `gtnhgradle/maven-metadata.xml` consulté | Les identifiants résolus | La version exacte de GTNHGradle (non affichée ici) |
| 9 | `./gradlew help --debug` (filtrage) | idem | `gtnhgradle-2.0.33.jar` ; `com.gtnewhorizons:retrofuturagradle:2.0.5` → `retrofuturagradle-2.0.5.jar` | GTNHGradle **2.0.33** et RFG **2.0.5** réellement résolus | Que ces versions soient les dernières disponibles (2.0.34 existe) |
| 10 | `./gradlew -q javaToolchains` | idem | Temurin 8 (1.8.0_512-b09, registre Windows), Temurin 17 (17.0.21.1, auto-provisionné), Temurin 21 (21.0.13.1), Temurin 25 (25.0.4.1), Microsoft 25 (via `JAVA_HOME`) | Les toolchains détectables sur la machine | Laquelle est utilisée par `compileJava` — **NON VÉRIFIÉ** |
| 11 | `unzip -p build/rfg/mcp_patched_minecraft-sources.jar …` | Sources MCP patchées locales (1.7.10) | Signatures lues : `EntityRegistry.registerModEntity(Class,String,int,Object,int,int,boolean)`, `IEntityAdditionalSpawnData.writeSpawnData(ByteBuf)/readSpawnData(ByteBuf)`, `EntitySpawnHandler` (`cls.getConstructor(World.class)`), `DataWatcher` indices 6-11 occupés | Les API existent bien dans la version cible, avec ces signatures exactes | Le comportement en jeu — **NON VÉRIFIÉ** |

Aucune compilation, aucun lancement de client ou de serveur, aucun test, aucune acceptation d'EULA.

## F. Problèmes et limites

- **Jar obsolète** : `build/libs/miyabicompanions-bdfc589.jar` (02:10) contient encore `LICENSE`. Il ne sera corrigé qu'à la prochaine compilation, non autorisée ici. La copie installée dans l'instance GTNH (hors dépôt) contient également l'ancien fichier ; elle n'a pas été touchée.
- **JVM de compilation et de jeu non prouvées** : l'incertitude B.1 (`TOOLS.md` §6.1 B.1) **reste ouverte**. Seule une exécution de `compileJava` / `runClient` / `runServer` la lèverait ; ces actions sont interdites.
- **Deux JVM 25 coexistent** : la lanceuse (Microsoft 25.0.1, via `JAVA_HOME`) et celle du daemon (Temurin 25.0.4.1). Sans conséquence connue, mais la distinction est réelle et à garder en tête pour tout diagnostic futur.
- **Mise à jour GTNHGradle 2.0.34** signalée par Gradle, non appliquée et non évaluée.
- **Effet de bord Gradle** : `build/reports/problems/problems-report.html` a été créé par `help --task runClient`. Fichier ignoré par Git (`.gitignore:3:build/`), aucun fichier de projet modifié.
- **Gradle dépréciations** : Gradle signale des fonctionnalités dépréciées rendant le build incompatible avec Gradle 10. Hors périmètre, non analysé.
- **Aucune revue externe** n'a porté sur ces modifications.

## G. Git

| | Avant | Après |
|---|---|---|
| Branche | `chore/review-tooling` | inchangée |
| HEAD | `bdfc589` | `bdfc589` |
| Fichiers suivis modifiés | aucun | `D src/main/resources/LICENSE` (non stagé) |
| Non suivis | `.clinerules/`, `.coderabbit.yaml`, `AGENTS.md`, `RAPPORT.md` | identiques |
| Staging | vide | vide |

- Commits : **aucun**. Push / pull / fetch / merge / rebase / changement de branche : **aucun**.
- Synchronisation distante : **[INCONNU]** — aucun `fetch` autorisé.

## H. Revue externe (Cline)

**Statut : en attente.** Points à vérifier :

1. La suppression de `src/main/resources/LICENSE` est-elle suffisante pour que le projet n'annonce plus aucune licence, alors que `LICENSE-template` reste à la racine ?
2. Le jar obsolète conservant `LICENSE` doit-il être mentionné comme risque tant qu'aucune reconstruction n'a eu lieu ?
3. Les versions constatées (GTNHGradle 2.0.33 / RFG 2.0.5 / gtnhsettingsconvention 2.0.33) confirment-elles `TOOLS.md` §6.1 A ?
4. L'affirmation « JVM de compilation non vérifiée » est-elle correctement bornée, compte tenu du bytecode 52 déjà constaté ?
5. La mise à jour 2.0.34 doit-elle être planifiée, et à quel jalon ?

---

# INT-20261128-03 — Transition organisationnelle : Gemini CLI → Cline + Nemotron

## Périmètre de revue

- **Fichiers modifiés** : `AGENTS.md` (sept modifications ciblées), `RAPPORT.md` (intro, mode d'emploi, index, présente entrée).
- **Fichier supprimé** : `GEMINI.md` (non suivi par Git), après sauvegarde hors dépôt.
- **Créé hors dépôt** : `C:\Users\Ulrich\Documents\Projet par défaut\MOD MIYABI - archives\GEMINI-2026-11-28.md`.
- **Hors périmètre, volontairement** : aucun code source, aucun document technique, aucun fichier de configuration Cline, `.coderabbit.yaml` inchangé, aucune opération Git.

## A. Informations générales

| Élément | Valeur |
|---|---|
| Date / heure | 2026-11-28, début vers 20:50 ; suppression de `GEMINI.md` vers 20:53 ; relevé final à 20:55 (horodatage approximatif, non instrumenté) |
| Objectif | Adapter les consignes au nouveau workflow (Cline reviewer principal, CodeRabbit complémentaire, ChatGPT conseiller), supprimer `GEMINI.md` sans perdre de contrainte utile |
| Branche Git | `chore/review-tooling` |
| État Git avant | `bdfc589` ; quatre fichiers non suivis : `.coderabbit.yaml`, `AGENTS.md`, `GEMINI.md`, `RAPPORT.md` ; aucun fichier suivi modifié |
| État Git après | Même commit ; trois fichiers non suivis : `.coderabbit.yaml`, `AGENTS.md`, `RAPPORT.md` ; **aucun staging**, aucun commit |
| Sauvegarde | `C:\Users\Ulrich\Documents\Projet par défaut\MOD MIYABI - archives\GEMINI-2026-11-28.md` (15 168 octets, sha256 `d37f4593ad2fae79f5de881e50a5a656f635a2e27ab24805158ee42d1a9f8a4e`) |
| Autorisation | Explicite, avec quatre précisions : sauvegarde permanente hors dépôt, renommage de la section H, conservation des modes de revue pour Cline, reformulation de la règle de non-autorisation |

## B. Résumé des travaux

**Sauvegarde et suppression**

1. `GEMINI.md` (423 lignes, CRLF) copié vers `MOD MIYABI - archives/GEMINI-2026-11-28.md`, hors dépôt et hors fichiers temporaires.
2. Contrôle : `cmp` → identique ; `sha256sum` identique sur les deux copies.
3. Suppression par `rm GEMINI.md` **après** vérification de la copie. Aucune autre suppression.

**`AGENTS.md` — sept modifications ciblées**

1. §1 « Reviewers » → « Reviewers et conseillers (aucun n'est développeur) » : Cline + NVIDIA Nemotron 3.5 Super VL (reviewer principal, lecture seule), CodeRabbit (PR), ChatGPT (conseiller), utilisateur (décideur final).
2. §2 : « validé par Gemini ou CodeRabbit » → « validé par un reviewer (Cline, CodeRabbit, ChatGPT) ».
3. §3 : suppression de §3.1 (devenu sans objet), conservation de la liste à quatre niveaux et des trois règles associées ; ajout de deux phrases : les consignes de Cline seront dans un fichier dédié (modes de revue, classification, gravité, verdict), et **aucune consigne du dépôt ne constitue une autorisation de modifier le dépôt**.
4. §6 : trois ajouts transférés de `GEMINI.md` — fonctionnement solo/LAN/serveur dédié, transitions de cycle de vie sans duplication ni perte, performance avec plusieurs compagnons sans affirmation non mesurée.
5. §9 : « H. Revue Gemini » → « H. Revue externe (Cline) ».
6. §10 : réécriture — Cline/CodeRabbit/ChatGPT en lecture seule ; Cline reviewer indépendant, pas développeur, ne modifie aucun fichier ; **aucune recommandation ne constitue une autorisation de modification** ; Freebuff n'applique qu'après approbation explicite de l'utilisateur ; `.coderabbit.yaml` et futures consignes Cline non modifiables sans autorisation.
7. §12 : ajout « la qualité du code et l'intégrité de l'architecture priment sur la vitesse de développement ».

**`RAPPORT.md`**

- Ligne 4 : destinataire de la revue « (Gemini CLI, CodeRabbit) » → « (Cline, CodeRabbit) ».
- Mode d'emploi : « H Revue Gemini » → « H Revue externe (Cline) ».
- Index et présente entrée `INT-20261128-03`.
- Entrées `INT-20261128-00/01/02` : **strictement inchangées**, y compris leurs titres « H. Revue Gemini ».

**Vérifications (sans modification)**

- `grep -n -i gemini AGENTS.md` → aucune occurrence.
- `AGENTS.md` : 173 → 169 lignes ; structure des sections 1 à 13 intacte.
- `GEMINI.md` absent du dépôt ; sauvegarde présente et identique (sha256).
- Aucun fichier suivi modifié ; `src/` intact ; aucune opération Git.

**Décisions appliquées**

- Un seul fichier de consignes dans le dépôt (`AGENTS.md`) ; les consignes de Cline seront créées séparément, hors de cette intervention.
- Les modes de revue, la classification BUG/RISQUE/SUSPECT, les niveaux de gravité et le format de verdict ne sont **pas** transférés : ils sont réservés au futur fichier Cline.
- Les mentions historiques de Gemini dans `RAPPORT.md` sont conservées : elles décrivent des faits réels à leur date.

**Difficulté rencontrée**

- `GEMINI.md` n'était pas suivi par Git : la suppression est irréversible côté dépôt. Elle n'a été exécutée qu'après comparaison binaire de la sauvegarde.

## C. Modifications du code

Aucun code Java, Gradle ou ressource. Deux fichiers documentaires touchés, un supprimé :

| Chemin | Nature | Sections / lignes | Comportement ajouté ou modifié | Interactions |
|---|---|---|---|---|
| `AGENTS.md` | modifié | §1, §2, §3, §6, §9, §10, §12 | Rôles Cline/CodeRabbit/ChatGPT ; suppression des références opérationnelles à Gemini ; reviewer non développeur ; recommandation ≠ autorisation ; contraintes techniques transférées | §5, §7, §8, §11, §13 inchangés ; §3 reste cohérent avec §9 et §10 |
| `GEMINI.md` | supprimé | — | Retrait du workflow ; contenu préservé hors dépôt | Toutes ses références opérationnelles ont été retirées d'`AGENTS.md` |
| `RAPPORT.md` | modifié | l. 4, mode d'emploi, index, entrée `INT-20261128-03` | Destinataire et libellé de section actualisés ; traçabilité de la transition | Entrées antérieures intactes |

## D. Architecture et sécurité

| Domaine | Conséquence |
|---|---|
| Autorité serveur / client | **Non concerné** — aucune ligne de code. |
| Paquets réseau et autorisations | **Non concerné**. |
| Persistance et cycle de vie | **Non concerné** — seules des règles documentaires sont ajoutées. |
| Performances et scheduler | **Non concerné**. |
| Compatibilité Forge 1.7.10 / GTNH 2.9.2 / Java 8 | **Non concerné** — aucun bytecode produit. |

## E. Tests et vérifications

| Commande | Environnement | Résultat | Ce que cela démontre | Ce que cela ne démontre pas |
|---|---|---|---|---|
| `cp -p` puis `cmp GEMINI.md <sauvegarde>` | Git Bash, dépôt local | `IDENTIQUE` | La sauvegarde est bit-à-bit conforme | Qu'elle soit à l'abri d'une suppression manuelle ultérieure |
| `sha256sum` des deux fichiers | idem | `d37f4593…8a4e` pour les deux | Intégrité de la copie | — |
| `ls GEMINI.md` après `rm` | idem | `No such file or directory` | Le fichier a bien été retiré du dépôt | — |
| `grep -n -i gemini AGENTS.md` | idem | Aucune sortie | Plus aucune référence opérationnelle à Gemini dans les consignes | Qu'aucune formulation implicite ne subsiste |
| `wc -l AGENTS.md RAPPORT.md` | idem | `169` et `369` avant ajout de l'entrée | Taille réelle d'`AGENTS.md` (173 → 169) | La qualité rédactionnelle |
| `grep -n -i gemini` sur le dépôt | idem | Uniquement `RAPPORT.md` (historique) | Les références restantes sont historiques | — |
| `git status --short --branch` | idem | 3 lignes `??`, aucun fichier suivi modifié | Aucun staging, aucune branche changée | La synchro distante (aucun `fetch`) |
| `git diff --cached --stat` | idem | Vide | Rien d'indexé | — |

Aucune compilation, aucun lancement de jeu, aucun test serveur : hors périmètre.

## F. Problèmes et limites

- **Sauvegarde hors dépôt non versionnée** : elle dépend de la présence du dossier `MOD MIYABI - archives` ; Git ne la protège pas.
- **Suppression définitive côté dépôt** : `GEMINI.md` étant non suivi, aucun `git checkout` ne peut le restaurer ; seule la copie externe le peut.
- **Mentions historiques restantes** : `RAPPORT.md` conserve « Gemini » dans ses entrées, ses titres de section H et ses descriptions d'interventions passées. C'est volontaire et justifié.
- **Consignes de Cline non créées** : les modes de revue, la classification et le format de verdict sont mentionnés dans `AGENTS.md` §3 comme devant être définis ailleurs, mais aucun fichier ne les contient encore.
- **Horodatage approximatif** : les heures de début et de suppression sont estimées à partir des relevés `date` encadrant l'intervention.
- Aucune revue Cline ni CodeRabbit n'a porté sur ces modifications.

## G. Git

### Fichiers de pilotage (non stagés)

| Fichier | État | Rôle |
|---|---|---|
| `AGENTS.md` | non suivi, modifié | Consignes de Freebuff ; rôles Cline/CodeRabbit/ChatGPT |
| `RAPPORT.md` | non suivi, modifié | Historique des interventions |
| `.coderabbit.yaml` | non suivi, **inchangé** | Reviewer complémentaire |
| `GEMINI.md` | **supprimé** (non suivi) | Sauvegarde : `C:\Users\Ulrich\Documents\Projet par défaut\MOD MIYABI - archives\GEMINI-2026-11-28.md` |

- Commits : **aucun**. Staging : **aucun**. Push / fetch / merge / rebase / changement de branche : **aucun**.
- Branche : `chore/review-tooling`, sur `bdfc589`.
- Synchronisation distante : **[INCONNU]** — aucun `fetch` autorisé.

## H. Revue externe (Cline)

**Statut : en attente.** Points à vérifier :

1. `AGENTS.md` §1 et §10 définissent-ils correctement Cline comme reviewer indépendant non développeur ?
2. La règle « aucune recommandation ne constitue une autorisation » est-elle sans ambiguïté ?
3. Les contraintes techniques transférées de `GEMINI.md` (§6) sont-elles exactes et non contradictoires avec `ARCHITECTURE.md` ?
4. Les mentions historiques de Gemini dans `RAPPORT.md` sont-elles acceptables telles quelles ?
5. Le futur fichier de consignes Cline doit-il reprendre les modes de revue et la classification décrits dans la sauvegarde ?
