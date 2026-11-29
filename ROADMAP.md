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

**But** : le compagnon survit au déchargement de chunk, au redémarrage et à la déconnexion.
**Dépendances** : Phase 1.
**Livrables**
- `CompanionProfile`, `CompanionWorldData extends WorldSavedData` (Overworld `mapStorage`), `ProfileRepository` (index uuid, index propriétaire, index spatial par chunk).
- Sérialisation NBT versionnée (`schemaVersion`), budget de taille mesuré.
- Réconciliation au chargement (I1, I2, I8) : `CompanionRuntimeRegistry`, protocole de revendication complet (`ARCHITECTURE.md` §4.1), `ChunkEvent.Load/Unload`, `despawnReason`, balayage de sûreté.
- Politique hors-ligne `STAY | GO_HOME | STORE`.
- Commande `/miyabi debug profile <uuid>` (dump lisible).
**Critère d'acceptation**
- Sortir de la zone, revenir : le compagnon est là, avec le même nom, la même variante, le même propriétaire.
- Redémarrer le serveur : aucun doublon, aucun profil orphelin.
- 100 cycles de chargement/déchargement : taille du `.dat` stable (± 5 %), aucun `uuid` dupliqué.
- Monde de test contenant **deux entités au même `uuid`** : une seule survit au premier tick, l'autre est détruite avec un `WARN`.
- Compagnon rangé (`STORE`) puis rechargement de chunk : aucune réapparition.
**Tests** : scénarios ci-dessus + test unitaire de migration `schemaVersion 1 → 2`.
**Risque surveillé** : perte d'entité lors d'un déplacement brutal (voir `RISKS.md` R-3).

---

## Phase 3 — Besoins, émotions, personnalité

**But** : un compagnon qui « vit » de façon lisible, sans être une corvée.
**Dépendances** : Phase 2.
**Livrables**
- `NeedsSystem`, `EmotionSystem`, `Personality` (9 traits), `CompanionEventBus`.
- Décroissance par temps écoulé + rattrapage borné.
- HUD/fiche de debug (client) : jauges, émotion dominante, traits.
- Tests unitaires purs (sans Minecraft) : bornes, décroissance, saturation, déterminisme.
**Critère d'acceptation**
- Après 3 jours Minecraft en jeu, un compagnon nourri et suivi reste dans une plage saine ; un compagnon ignoré manifeste un besoin d'attention (message/bulle) **sans** bloquer le joueur.
- Deux compagnons aux traits opposés réagissent différemment au même événement (test scripté).
**Tests** : unitaires + observation en jeu sur plusieurs cycles jour/nuit.
**Limite** : pas encore de décisions d'action (Phase 4).

---

## Phase 4 — IA, intentions, ordres, réseau de base

**But** : le compagnon agit seul et obéit, en multi, sans tricher.
**Dépendances** : Phase 3.
**Livrables**
- `CompanionScheduler` (budget, LOD, équité), `IntentDirector` (utilité + hystérésis), `BehaviorExecutor`.
- Tâches : suivre, rester, venir, rentrer, se reposer, flâner, fuir, manger.
- Paquets `CompanionCommand`, `Ack`, `StatePublic`, `StateOwner`, `Rules`, `Roster` (niveaux de visibilité appliqués dès le premier paquet : `NETWORK_DESIGN.md` §3.3 ; handlers exécutés sur le thread de jeu, aucun dispatcher : §5).
- GUI d'ordres (roue ou liste), keybind configurable.
- `/miyabi debug perf`.
**Critère d'acceptation**
- Les 8 ordres fonctionnent en solo, en LAN et sur serveur dédié avec 2 clients.
- Un ordre refusé renvoie toujours une raison, jamais un silence.
- Un log temporaire du nom de thread dans `onMessage` confirme le thread de jeu, côté serveur dédié et côté client.
- 16 compagnons d'un joueur : budget respecté, `/miyabi debug perf` sous la cible de `PERFORMANCE.md`.
- Aucun chunk n'est chargé par un ordre envoyé depuis le client **ni par une tâche en cours** (vérifié par compteur de `ChunkEvent.Load`).
- Un compagnon `NEAR` (éloigné) a les mêmes besoins qu'un `FULL` à ± 2 % après 5 minutes, ses décisions sont ≤ 1 / 5 s et son corps n'est pas figé ; un dépassement de budget est borné et repayé au tick suivant.
**Tests** : solo, 2 clients, serveur dédié, spam d'ordres, ordre sur compagnon d'autrui, ordre vers un chunk non chargé, redémarrage pendant une tâche.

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
