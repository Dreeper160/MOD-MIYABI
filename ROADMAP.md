# Miyabi Companions — Feuille de route

> Phase 0. La feuille de route est **progressive** : chaque phase produit quelque chose de testable, et rien n'est déclaré terminé sans test en jeu (client + serveur dédié quand c'est pertinent).

## Règles de progression

1. Une phase ne commence pas avant que la précédente soit **testée** et acceptée.
2. Chaque phase se termine par : build reproductible, tests exécutés, journal des limites connues.
3. Une décision architecturale majeure (changement de modèle de données, de protocole, de bibliothèque) est documentée et soumise à l'utilisateur avant implémentation.
4. Aucune fonctionnalité n'est présentée comme finie si elle est un stub, une maquette ou un placeholder.
5. Les estimations de durée sont des **ordres de grandeur**, pas des engagements.
6. **Environnement unique de validation : GTNH 2.9.2 + JVM Java 8** (client et serveur dédié). Un test effectué sur l'archive `Java_17-26` ne vaut **pas** validation (voir `COMPATIBILITY.md` §1.1).

## Phase 0 — Recherche et conception (terminée)

**But** : établir l'environnement exact, les APIs réelles, les contraintes et les risques avant toute ligne de code.
**Livrables** : `ARCHITECTURE.md`, `TECHNICAL_RESEARCH.md`, `COMPATIBILITY.md`, `NETWORK_DESIGN.md`, `PERFORMANCE.md`, `ROADMAP.md`, `RISKS.md`, `TOOLS.md`.
**Critère d'acceptation** : l'utilisateur approuve l'architecture, la cible GTNH et le périmètre de la v1. **Validé le 27 nov. 2026** : cible GTNH 2.9.2 / Java 8, identité visuelle (archétype unique + variantes), périmètre de la v1, métiers et GT reportés. La licence reste volontairement non tranchée.
**Tests** : sans objet (recherche documentaire sourcée).

---

## Phase 1 — Ossature du projet, entité, rendu minimal

**But** : un mod qui se charge, fait apparaître un compagnon, l'affiche, et ne casse pas un serveur dédié.
**Dépendances** : Phase 0 approuvée ; `starter.zip` GTNH appliqué ; **JDK 25** (daemon), **JDK 17** (toolchain de compilation) et **JRE/JDK 8 64 bits** (jeu) ; client `GTNH 2.9.2 Java 8` ; Git. **Aucun serveur à télécharger** : `runServer` est fourni par le template ; le serveur hébergé (TickHosting) sert aux tests réseau des phases suivantes.
**Livrables**
- Projet GTNHGradle initialisé (`modId = miyabicompanions`, groupe, `mcmod.info`). **Pas de fichier `LICENSE`** tant que la licence n'est pas tranchée par l'utilisateur.
- **Re-vérification du template dans le projet réel** : la vérification documentaire a été faite le 28 nov. 2026 sur une copie temporaire du `starter.zip` officiel (`TOOLS.md` §6.1 A : `gtnhsettingsconvention 2.0.33`, GTNHGradle 2.0.33, RFG 2.0.5, aucune surcharge de `jvmLanguageVersion`). Au moment de créer le projet, confirmer que la version résolue est inchangée ; en cas de divergence, corriger la documentation avant tout autre livrable.
- Preuve de la JVM des runs de dev : relever `java.version = 1.8.0_…` et le couple Java/LWJGL **constatés** (Java 8 + LWJGL2 demandés par le template, `TECHNICAL_RESEARCH.md` §1.3 ; précédence des conventions à lever, `TOOLS.md` §6.1 B.1).
- `MiyabiCompanions` (`@Mod`), `CommonProxy`/`ClientProxy` via `@SidedProxy`.
- `EntityCompanion extends EntityCreature` : `entityInit`, `writeEntityToNBT`/`readEntityFromNBT` (squelette), `IEntityAdditionalSpawnData`.
- Enregistrement `EntityRegistry.registerModEntity(..., trackingRange = 80, updateFrequency = 3, sendsVelocityUpdates = true)`.
- Objet de création (« Miyabi Keepsake ») + commande `/miyabi spawn` (OP).
- `RenderCompanion` + `ModelCompanion` **placeholder assumé** (boîtes, pas de texture finale) + `RenderingRegistry.registerEntityRenderingHandler`.
- `Config` (Forge) avec les clés de `ARCHITECTURE.md` §9 (valeurs lues, non encore utilisées).
- Vérification du bytecode produit (`javap -v` : major 52) ; la garde `options.release = 8` de GTNHGradle est active en mode Jabel **dans le code lu** (`ToolchainModule.java:180-183`, `TOOLS.md` §6.1 A) — à constater sur le build.
- `.gitignore`, premier commit.

**Critère d'acceptation**
- `./gradlew build` réussit ; le jar (bytecode major 52) se charge dans un client **GTNH 2.9.2 Java 8**.
- L'entité apparaît, tombe correctement, ne se duplique pas et disparaît proprement via `/miyabi despawn` (correction du 2026-11-29 : en 1.7.10, `/kill` ignore ses arguments et ne tue que l'expéditeur — les sélecteurs `@e` datent de 1.8).
- `./gradlew runServer` démarre **sans crash** (headless, `eula.txt` accepté une fois), charge le mod et enregistre l'entité, sans erreur de classe client (`NoClassDefFoundError`) : c'est le garde-fou serveur de la phase, non bloquant pour la suite du travail.
- Le log du client confirme `java.version = 1.8.0_…` ; celui de `runServer` est relevé aussi (précédence des conventions, `TOOLS.md` §6.1 B.1).
- **Serveur hébergé (TickHosting) : non requis pour clore la Phase 1.** La validation sur le pack réel et à deux joueurs est reportée à la phase réseau, une fois sa version (2.9.2) et sa JVM (Java 8) vérifiées (`COMPATIBILITY.md` §1.1).
**Tests** : client Java 8 dans un monde solo (spawn/despawn, IA, sauvegarde et rechargement : l'entité revient) ; smoke test `runServer` ; aucune API post-8 utilisée (revue + exécution).
**Limite assumée** : le modèle est laid et non animé. Ce n'est pas un livrable final.

---

## Phase 2 — Persistance, cycle de vie, réconciliation

**Statut : close avec dérogations datées le 30 novembre 2026 (A21).**

**But** : le compagnon survit au déchargement de chunk, au redémarrage et à la déconnexion.
**Dépendances** : Phase 1.
**Livrables**
- `CompanionProfile`, `CompanionWorldData extends WorldSavedData` (Overworld `mapStorage`), `ProfileRepository` (index uuid, index propriétaire, index spatial par chunk).
- Sérialisation NBT versionnée (`schemaVersion`), budget de taille mesuré. **Budget de taille → STAB-01.**
- Réconciliation au chargement (I1, I2, I8) : `CompanionRuntimeRegistry`, protocole de revendication complet (`ARCHITECTURE.md` §4.1), `ChunkEvent.Load/Unload`, `despawnReason`, balayage de sûreté.
- Politique hors-ligne `STAY | GO_HOME | STORE`.
- Invariant de propriété I9 (`ARCHITECTURE.md` §4) : `ownerUuid` obligatoire, refus de toute création sans joueur, contrôle au chargement.
- Commande `/miyabi debug profile <uuid>` (dump lisible).
**Critère d'acceptation**
- Sortir de la zone, revenir : le compagnon est là, avec le même nom, la même variante, le même propriétaire.
- Redémarrer le serveur : aucun doublon, aucun profil orphelin.
- 100 cycles de chargement/déchargement : taille du `.dat` stable (± 5 %), aucun `uuid` dupliqué. **Dérogation A21 → ticket STAB-01.**
- Monde de test contenant **deux entités au même `uuid`** : une seule survit au premier tick, l'autre est détruite avec un `WARN`.
- Compagnon rangé (`STORE`) puis rechargement de chunk : aucune réapparition.
- Aucun profil sans propriétaire ; une création sans joueur est refusée sans crash.
**Tests** : scénarios ci-dessus + test unitaire de migration `schemaVersion 1 → 2`. **Dérogation A21 → ticket STAB-02.**
**Risque surveillé** : perte d'entité lors d'un déplacement brutal (voir `RISKS.md` R-3).

**Décision implémentée le 30 novembre 2026**
- **[DÉCISION]** Migration Phase 1 : refuser l'adoption quand le propriétaire manque (option a), et exiger `ownerMost`/`ownerLeast` dans le schéma NBT strict à la lecture comme à l'écriture. Contrôle en lecture seule du 30 nov. 2026 : 12 profils (8 `world-t4`, 1 `test phase 2`, 3 `test phase 2(2)`), **0 sans propriétaire** — aucun fichier existant ne serait invalidé.
- Alternatives écartées pour l'instant : (b) commande d'attribution administrative, à réserver à la réparation d'un monde anomal ; (c) exception `FLAG_LEGACY_ADOPTED`, qui contredit I9.
- Obtention du Miyabi Keepsake en survie (recette, don, progression) : hors périmètre immédiat, à étudier séparément.

### Clôture de la Phase 2 — 30 novembre 2026

- **[DÉCISION]** Option A retenue : **clôture avec dérogations datées**. Les Lots 3–6 sont déclarés **testés en jeu** ; la Phase 2 est **close** avec les trois dérogations ci-dessous, tracées comme tickets non bloquants.
- **[FAIT]** Bilan : **20/20 cas P0 OK** (réserves de mesure T4-01/T4-05 documentées) ; sur 33 cas, **29 OK**, 1 N/A (T6-06), 1 couvert (T6-08), 1 limite connue (T4-08), 1 non testé (T5-08). Aucun KO, aucun crash Miyabi, aucun doublon involontaire.
- **[DÉCISION]** Dérogations :
  - **100 cycles + budget de taille du `.dat`** → **STAB-01**, à exécuter avant bêta ; ne bloque ni la Phase 3 ni la clôture.
  - **Test `schemaVersion 1 → 2`** → **STAB-02**, schéma 2 spécifié par `PHASE3_PREPARATION.md` ; implémentation et test dans P3-02.
  - **T4-08** (échéances `GO_HOME` non persistées) → **STAB-03**, limite v1 acceptée jusqu’à décision de persistance.
- **[DÉCISION]** **T5-08** (permissions d’un second compte non OP) et les variantes à deux joueurs de T4-01/T4-03 restent **théoriques, non bloquantes**, faute de second compte.
- **[FAIT]** Preuves : `RAPPORT.md` A14–A21, `TEST_PROTOCOL_LOTS_3_6.md` §9.3–§9.6.

### Tickets de stabilisation — Phase 2

| ID | Sujet | Origine | Critère de clôture | Statut |
|---|---|---|---|---|
| **STAB-01** | Soak test 100 cycles et budget de taille du `.dat` | ROADMAP Phase 2 ; dérogation A21 | 100 cycles sur copie, taille stable ± 5 %, aucun UUID dupliqué, aucun profil orphelin, preuves conservées | **Ouvert — reporté avant bêta** |
| **STAB-02** | Migration `schemaVersion 1 → 2` | ROADMAP Phase 2 ; dérogation A21 | Schéma 2 spécifié ; test unitaire v1→v2 et rechargement d’une copie, sans perte ni doublon | **CLOS le 2 déc. 2026** — schéma 2 livré par P3-02 (`CURRENT_SCHEMA_VERSION = 2`) ; migration réelle **11/11** sur une copie de `world-t4`, champs préservés, `.dat` 673 → 923 o (A12) ; refus contrôlé d’un schéma futur sans écrasement (A15) ; tests `CompanionProfileNbtTest` : `schemaOneProfileIsMigratedWithDefaultsAndPreservedFields`, `elevenProfilesSurviveSchemaOneMigration`, `migrationDoesNotOverwriteExistingSchemaTwoFields`, `syntheticMigrationFrom1To2RunsAndBumpsSchema`, `malformedProfilesListIsRejectedBeforeMigration` |
| **STAB-03** | Persistance des échéances `GO_HOME` (T4-08) | T4-08 ; dérogation A21 | Redémarrage pendant le compte à rebours : soit l’échéance reprend, soit la limite v1 est explicitement acceptée et documentée | **Ouvert — limite v1 acceptée** |

- **STAB-01** ne remplace pas les tests de cycle de vie déjà validés ; il mesure la stabilité dans la durée. Il doit être exécuté avant une bêta publique, pas avant le développement de la Phase 3.
- **STAB-02** est activé par l’évolution réelle du format en Phase 3 (P3-02) ; il ne doit pas être résolu en inventant un schéma 2 artificiel.
- **STAB-03** peut se conclure par une décision produit « limite v1 acceptée » ; il ne bloque pas la clôture actuelle.

---

## Phase 3 — Besoins, émotions, personnalité

**But** : un compagnon qui « vit » de façon lisible, sans être une corvée.
**Dépendances** : Phase 2 (close avec dérogations le 30 nov. 2026, A21).
**État** : **close le 2 décembre 2026** (P3-11, A20) ; `P3-DEC-01` **GO** le 3 décembre 2026 (A26).
**Préparation** : `PHASE3_PREPARATION.md` (30 nov. 2026, A22) — plan sans code, dépendances, ordre, critères, risques, tickets et point de décision GeckoLib/Blockbench.
**Livrables**
- `NeedsSystem`, `EmotionSystem`, `Personality` (9 traits), `CompanionEventBus`.
- Décroissance par temps écoulé + rattrapage borné + **restauration des besoins** : `FED` (satiété/confort), `SLEPT` (énergie/confort), `INTERACTED` (attention/confort), `RETURNED_HOME`, proximité du propriétaire (attention) et sécurité passive. Détail : `PHASE3_PREPARATION.md` §5.2.1.
- Fiche de debug serveur : jauges, émotion dominante, traits. **[PROPOSITION A22]** : HUD client reporté à la Phase 4 par défaut, car il exige un paquet `StateOwner` (voir `PHASE3_PREPARATION.md`, D-P3-1).
- Tests unitaires purs (sans Minecraft) : bornes, décroissance, saturation, déterminisme.
**Critère d'acceptation**
- Après 3 jours Minecraft en jeu, un compagnon nourri et suivi reste dans une plage saine ; un compagnon ignoré manifeste un besoin d'attention **sans** bloquer le joueur. **[PROPOSITION A22]** : la Phase 3 valide la simulation par injection debug et simulation headless ; le nourrissage naturel et la bulle sont respectivement Phase 4 et Phase 5 (D-P3-2, D-P3-3). Le test « suivi » émet `FED`/`SLEPT`/`INTERACTED` synthétiques et vérifie la remontée effective de la satiété, de l'énergie, du confort et de l'attention.
- Deux compagnons aux traits opposés réagissent différemment au même événement (test scripté).
**Tests** : unitaires, simulation headless de 3 jours avec événements `FED`/`SLEPT`/`INTERACTED`, observation en jeu sur plusieurs cycles jour/nuit et injection debug.
**Limite** : pas encore de décisions d'action (Phase 4).

**État au 2 décembre 2026** — **[FAIT] P3-10 est CLOS.** Livrables de simulation, restauration complète et fiche de debug livrés ; `LongRunSimulationTest` (3 jours headless) et **180 tests verts**. Les **16 cas** du protocole sont traités (14 OK, 1 OK sur rapport utilisateur, 1 OK avec réserves) et les **neuf constats R3** sont tranchés : R3-04, R3-05 et R3-08 corrigés avec tests (A17), R3-07 et R3-09 acceptés, **R3-02 accepté tel quel** (A19 : une réécriture du `.dat` toutes les 45 s avec joueur connecté, 3,5 Ko, aucune corruption). **Verdict `P3-DEC-01`** : **option A validée — GO** (GeckoLib Unofficial 1.0.4), spike du 3 décembre 2026 : serveur sans conflit, rendu et animation confirmés, **242 FPS à 16 entités**. L'intégration au projet (dépendance Gradle, distribution, export Blockbench) restait à autoriser **à cette date** ; elle est faite depuis le 7 décembre 2026 (voir « Point de décision avant la Phase 4 » ci-dessous). **Avant bêta** : STAB-01 (soak 100 cycles). **P3-11 clos le 2 décembre 2026** (A20) : documentation de fin de phase cohérente — fiche de clôture, `RISKS.md` §G.1, `PHASE3_PREPARATION.md` §9, `CURRENT_STATE.md`, `RAPPORT.md`.

### Point de décision avant la Phase 4 — GeckoLib / Blockbench

**Statut : [DÉCISION] option A validée par le spike — GO (3 décembre 2026).** GeckoLib Unofficial 1.0.4 est le pipeline retenu : serveur dédié sans conflit, modèle Blockbench rendu dans GTNH 2.9.2, animation `idle` jouée, **242 FPS à 16 entités**, licence MIT (`P3_DEC_01_DECISION.md` §6.4, A26). **L'intégration au projet est faite** (7 décembre 2026) : dépendance Gradle (`dependencies.gradle:48,54`), distribution client + serveur (`dist/`, `INSTALLATION.md`, commit `3c7c483`, A34). Reste la **procédure d'export Blockbench** appliquée au modèle final (Phase 9), hors périmètre 4b.

- **Entrées** : `PHASE3_PREPARATION.md` §10 ; `COMPATIBILITY.md` (GeckoLib officiel rejeté) ; `ARCHITECTURE.md` §7 (pipeline maison `ModelBase`) ; `ROADMAP.md` (aucune dépendance runtime sans accord).
- **Sortie** : adopter, rejeter, ou conserver le pipeline maison ; version épinglée si adoption ; procédure d'installation client/serveur ; fallback.
- **Interdit avant le verdict** : modifier `dependencies.gradle`, remplacer `RenderCompanion`, ou produire les animations finales.
- **Ticket** : `P3-DEC-01` dans `PHASE3_PREPARATION.md`.

---

## Phase 4 — IA, intentions, ordres, réseau de base

**But** : le compagnon agit seul et obéit, en multi, sans tricher.
**Dépendances** : Phase 3 (close le 2 décembre 2026, A20) ; GeckoLib GO (3 décembre 2026, A26).

> **[DÉCISION] 6 décembre 2026 — la phase 4a est CLOSE avec les limites L1–L9 acceptées (A18, `P4A_CLOTURE.md` §3).** Le volet LAN est couvert par un **serveur dédié mono-joueur** (`P4A-LAN-01`, verdict OK) : six ordres, garde de cible non chargée et redémarrage prouvés. Limites acceptées : `NOT_FOUND` non observé ; deux clients, `NOT_OWNER` et campagne 4b N/A ; GUI à ≤16 blocs ; preuve chunk par sonde temporaire ; un seul cycle de redémarrage ; aucune mesure de performance ; M8 prouvé au contrôle ; latence/pertes non mesurées. **La 4b n'est pas ouverte** et reste à planifier ; D3–D5 (retrait de la sonde, jar J1, configuration) ne sont pas exécutés. Aucun code, serveur ni test lancé pour cette décision.

> **[FAIT] Mise à jour du 7 décembre 2026 (`INT-20261207-01`, addenda A1–A4).** Trois affirmations du bloc ci-dessus sont **périmées**, sans que la décision du 6 décembre soit rouverte :
>
> - **L1 est fermée** : `[NET] Ordre refuse (NOT_FOUND)` côté serveur (20:49:34) **et** `[NET] Ack recu : NOT_FOUND` côté client (20:49:35), obtenus par harnais H2 ; détail dans `P4A_CLOTURE.md` §11 et preuve archivée dans `server-t4-t6/backups/h2-20261207/`.
> - **D3–D5 sont exécutés** : sonde archivée puis retirée, harnais retiré (commit `dcf2ed9`), jar reconstruit (**288 tests, 0 échec**, SHA-256 `a6f1fda4…`, bytecode 52) et installé serveur + client, `world-p3-10`/`GO_HOME` restaurés.
> - **L'intégration GeckoLib n'est plus à autoriser** : `dependencies.gradle:48,54` et `dist/` (jar + `INSTALLATION.md`) la portent depuis le 3 décembre (A34).
>
> **Restent** : les limites **L2–L9**, la **4b non ouverte**, et la procédure d'export Blockbench appliquée au modèle final (Phase 9).
>
> **[DÉCISION] 7 décembre 2026 — tests à deux clients.** Ils sont **impossibles** dans l'environnement actuel (un seul client lançable) : **théoriquement possibles, non exécutés**. Le critère 4b « deux clients » ci-dessous devient **théorique** ; V4-01 (volet 2 clients), V4-07 et `NOT_OWNER` sont dérogés. Plan ajusté : `PHASE4B_PLAN.md` (P4b-06 en campagne mono-client).

> **[DÉCISION] 3 décembre 2026 — plan de Phase 4 validé et phase scindée en 4a / 4b (A37, `PHASE4_PREPARATION.md`).** Les douze décisions D-P4-1 à D-P4-12 sont adoptées telles que recommandées. **4a « jouable » ≈ 7,5 j-h** : six ordres, arbitre et exécuteur, GUI en liste, `CompanionCommand` + `Ack`, `PathNavigate` vanilla, validation serveur complète, tests solo. **4b « durcie » ≈ 11 j-h** : `StatePublic`/`StateOwner`, HUD, scheduler budgété, LOD `NEAR`, service de pathfinding, `manger`/`fuir`, `Rules`/`Roster`, `delete` + purge R3-07, campagne 2 clients. 4b s'ouvre sur mesure ou sur besoin multi, et peut rétrécir. Convention : **`j-h`** = jour-homme de travail (≈ 6 h effectives) ; « jour Minecraft » = 24 000 ticks = 20 minutes réelles.

**Livrables**
- **(4a)** `CompanionScheduler` **simplifié** (échéances étalées, plafond de décisions par tick, mesure), `IntentDirector` (utilité + hystérésis), `BehaviorExecutor`. **(4b)** scheduler complet (admission, EWMA, dette, quarantaine, équité).
- **(4a)** Six ordres joueur : suivre, rester, venir, rentrer, se reposer, flâner — servis par quatre tâches (suivre, aller à un point, rester, flâner) [D-P4-4]. **(4b)** `manger` et `fuir`, **autonomes**, non ordonnables par le joueur.
- **(4a)** Paquets `CompanionCommand` et `Ack` seulement [D-P4-8 : pas de `protocolVersion` explicite, FML refuse déjà un mod absent ou d'une autre version]. **(4b)** `StatePublic`, `StateOwner`, `Rules`, `Roster` (niveaux de visibilité : `NETWORK_DESIGN.md` §3.3 ; handlers exécutés sur le thread de jeu, aucun dispatcher : §5).
- **(4a)** GUI d'ordres **en liste** [D-P4-3] et keybind configurable.
- **(4b)** HUD minimal à cinq jauges [D-P4-1] ; `/miyabi debug perf` complet ; `delete` + purge R3-07 [D-P4-6].
**Critère d'acceptation**
- **(4a)** Les six ordres fonctionnent en solo et en LAN ; **(4b)** les huit comportements (six ordres + `manger`/`fuir`) en serveur dédié avec 2 clients.
- **(4a)** Un ordre refusé renvoie toujours une raison, jamais un silence.
- **(4a)** Un log temporaire du nom de thread dans `onMessage` confirme le thread de jeu, côté client et côté serveur.
- **(4b)** 16 compagnons d'un joueur : budget respecté, `/miyabi debug perf` sous la cible de `PERFORMANCE.md`.
- **(4a)** Aucun chunk n'est chargé par un ordre envoyé depuis le client **ni par une tâche en cours** (vérifié par compteur de `ChunkEvent.Load`).
- **(4b)** Un compagnon `NEAR` (éloigné) a les mêmes besoins qu'un `FULL` à ± 2 % après 5 minutes, ses décisions sont ≤ 1 / 5 s et son corps n'est pas figé ; un dépassement de budget est borné et repayé au tick suivant.
**Tests** : **(4a)** solo, LAN, ordres refusés, spam léger, redémarrage pendant une tâche ; **(4b)** 2 clients, serveur dédié, spam de 500 ordres, ordre vers un chunk non chargé, budget sur 16 compagnons.

---

## Phase 5 — Dialogue local (L1 + L2)

**But** : une voix cohérente, contextuelle, sans répétition, sans service externe.
**Dépendances** : Phase 4.
**Livrables**
- Banque de répliques JSON (~150-250 lignes v1), tags, slots, index par tags.
- `DialogueSelector` (filtres + pondération + cooldown + anti-répétition), `DialogueComposer` (1-3 clauses).
- `Bubble` packet + rendu de bulle + option chat.
- Tests unitaires : déterminisme, non-répétition sur 200 tirages, filtrage par contexte, bornes de longueur.
**Critère d'acceptation**
- Sur 10 minutes de jeu, aucune réplique identique deux fois de suite pour un même compagnon.
- Le contenu reflète le contexte (faim, fatigue, émotion, relation, tâche) : vérification par revue d'un échantillon.
- Aucune réplique ne fuit d'information serveur (positions, autres joueurs).
**Limite** : la qualité littéraire dépend de la banque ; elle sera itérée.

---

## Phase 6 — Écosystème social

**But** : des compagnons qui se connaissent, jouent, se disputent, se souviennent.
**Dépendances** : Phase 5.
**Livrables**
- `SocialDirector` (grille spatiale, paires bornées), `RelationshipMap` (score, flags, LRU).
- Interactions : conversation, jeu, aide, dispute, retrouvailles.
- Mémoire partagée (événement social inscrit chez les deux).
- Tests de charge : 64 compagnons, mesure du coût social.
**Critère d'acceptation**
- Une relation évolue de façon persistante (visible dans la fiche) et influence les répliques.
- Aucune rafale de messages : 1 interaction / paire / 30 s minimum.
- Coût social mesuré sous le budget (`PERFORMANCE.md` §6).

---

## Phase 7 — Métiers Minecraft (sans GT) — **hors v1**

**But** : utilité concrète, sans casser l'équilibre. Reporté par décision de l'utilisateur (27 nov. 2026) : la v1 s'arrête aux compagnons, besoins, émotions, personnalité, IA, ordres, dialogue, persistance et multijoueur.
**Dépendances** : Phase 6.
**Livrables**
- `Profession` (agriculteur, mineur, logisticien, garde), `WorkOrder` (zone désignée, rayon borné, durée), XP/niveaux.
- Garde-fous : pas de minage hors zone désignée, pas de récolte de blocs « protégés », inventaire interne borné, restitution au gardien.
- Journal d'activité consultable.
**Critère d'acceptation**
- Une ferme confiée à un agriculteur produit un comportement attendu pendant 10 minutes sans intervention, sans perte d'objets.
- Un mineur ne dépasse jamais la zone assignée et ne mine pas de bloc non autorisé.
- Aucun dupe : comptabilité entrées/sorties vérifiée sur 100 actions.

---

## Phase 8 — Intégration GregTech / GTNH — **hors v1**

**But** : assistance industrielle réelle, respectueuse de la progression. Reporté par décision de l'utilisateur (27 nov. 2026), après les métiers.
**Dépendances** : Phase 7 ; tag GT5U épinglé ; serveur de test GTNH.
**Livrables**
- `IMachineProbe`, `IItemMover`, `IIntegration`, `IntegrationRegistry`.
- `integration.gregtech` : transfert vers hatches (respect des règles d'insertion), monitoring de machines désignées, rapport de manques.
- Aucun bypass de tier/recette/énergie ; aucune écriture dans les champs internes des MTE.
**Critère d'acceptation**
- Sur une installation de test, un compagnon transporte des items d'un coffre vers une hatch désignée, sans dupe et sans insertion interdite.
- Le monitoring remonte l'état (actif/bloqué/en panne) d'une machine désignée, sans chargement de chunk non demandé.
- Le mod démarre et fonctionne **sans** GT5U (intégration désactivée proprement).
**Tests** : serveur dédié GTNH, machines de plusieurs tiers, chunk non chargé, machine remplacée, redémarrage.

---

## Phase 9 — Modèles, animations, sons, finition

**But** : l'identité visuelle « chibi Miyabi » et le langage corporel.
**Dépendances** : Phases 4-8 (les états à animer doivent exister).
**Livrables**
- Modèle final (hiérarchie de `ModelRenderer`), 3-4 variantes de texture, proportions chibi.
- Clips d'animation (12 minimum), blending, transitions.
- Sons d'ambiance/réactions (libres de droits, ou synthèse).
- Effets : particules d'émotion, cœurs, sursaut.
**Critère d'acceptation**
- Aucune allocation mesurable par frame ; 16 compagnons visibles tiennent l'hypothèse de **≤ 1 ms ajoutée**, mesurée avec les modèles, animations et expressions finaux, dans le pack GTNH 2.9.2 Java 8 complet (un run de dev ne reproduit pas le pack).
- Aucune animation ne « casse » (membres figés, tremblement) lors des transitions marche → travail → repos.
**Limite** : la qualité artistique est une boucle d'itération avec l'utilisateur.

---

## Phase 10 — Durcissement, performance, multijoueur, release

**But** : passer d'un prototype fonctionnel à un mod publiable.
**Dépendances** : Phases 1-9.
**Livrables**
- Profilage complet **sur la JVM Java 8** (VisualVM/YourKit ; JFR indisponible) et corrections (voir `PERFORMANCE.md` §10).
- Tests multijoueurs complets (2 à 4 clients, déconnexions, latence simulée).
- Validation de la config (valeurs extrêmes, fichiers corrompus, migration).
- Documentation utilisateur (FR), `README`, notes d'installation.
- Nettoyage : pas de code mort, pas de `TODO` présenté comme fonctionnel, pas de debug oublié.
**Critère d'acceptation**
- Aucun crash sur 4 h de jeu multi avec 64 compagnons **sur le serveur Java 8** (journal vide d'exceptions `miyabic*`).
- Aucune duplication/perte de données sur 50 cycles save/load.
- TPS : impact mesuré et documenté, sous les cibles.
**Tests** : campagne complète, consignée dans un rapport.

---

## Phase 11 — (Optionnelle, hors v1) Dialogue IA externe

**But** : enrichir le dialogue sans jamais en dépendre.
**Dépendances** : Phase 5, et **décision explicite** de l'utilisateur.
**Livrables** : `DialogueProvider` HTTP, désactivé par défaut, doc de configuration, politique de confidentialité.
**Contraintes** : aucun coût récurrent imposé, aucun envoi de données personnelles, timeout court, repli silencieux, jamais blocage du tick serveur (appel asynchrone hors thread de jeu).
**Critère d'acceptation** : mod entièrement jouable avec le fournisseur désactivé ; aucune régression de performance quand il l'est.

---

## Ordre conseillé et dépendances

```
P0 ─► P1 ─► P2 ─► P3 ─► P4 ─► P5 ─► P6 ─► P7 ─► P8 ─► P9 ─► P10 ─► (P11)
                    │           │
                    └─ réseau ──┘   (le réseau doit être testé dès P4, pas à la fin)
```

**Point d'attention** : l'art (Phase 9) est souvent sous-estimé. Il est possible de commencer les modèles dès la Phase 1 (placeholder → itérations) pour ne pas bloquer la sortie sur la modélisation finale, mais la phase de finition reste nécessaire.

## Ce qui ne sera **pas** fait sans accord explicite

- Ajout d'une dépendance runtime au pack (LLibrary, GeckoLib, ModularUI…).
- Mixins ou coremod.
- Interface web, serveur HTTP, base de données externe.
- Fonctionnalités de type « armée de robots » (automatisation industrielle complète, contournement de progression).
- Toute télémétrie.
