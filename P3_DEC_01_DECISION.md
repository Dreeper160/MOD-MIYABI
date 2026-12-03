# P3-DEC-01 — Fiche de décision GeckoLib / Blockbench

**Date** : 2 décembre 2026
**Statut** : **[DÉCISION] option A retenue le 2 décembre 2026 et VALIDÉE par le spike (GO, 3 décembre 2026)** — GeckoLib Unofficial 1.0.4 est le pipeline retenu. Détail des preuves : §6.1 (serveur), §6.3 (rendu) et §6.4 (verdict).
**Portée** : choix du pipeline de modèle et d'animation. **Rien n'a été ajouté au projet Miyabi** : le spike a été mené sur un serveur de spike et un mod jetable, hors dépôt.

> Décision attendue : **adopter GeckoLib Unofficial**, **conserver le pipeline maison**, ou **adopter Blockbench comme simple outil d'export**.

## 0. Synthèse pour décider

| | Effort immédiat | Coût 3 ans | Risque principal |
|---|---|---|---|
| **A — GeckoLib Unofficial** | **3–4 j** (spike + intégration) | **≈ 5–5,5 j** | Jar de **4,04 Mio** chez chaque joueur ; conflit de mixins dans GTNH ; un seul mainteneur (pause de 18 mois entre 1.0.3 et 1.0.4) |
| **B — Maison seul** | 6,5 j | ≈ 7 j | 12 clips à écrire à la main ; rendu plus pauvre ; pas d'outil d'animation visuel |
| **C — Maison + Blockbench** | 7 j | ≈ 7,5 j | Idem B, avec en plus la reconstruction manuelle des cubes exportés |
| **C+ — Maison + convertisseur Bedrock** (variante du §5 ter) | 8,5–9 j | ≈ 9 j | Écrire et maintenir un convertisseur ; fonctions avancées Bedrock non couvertes (molang, événements) |

**Lecture** : A est le plus rapide et le moins cher ; son coût est **hors développement** (distribution, dépendance). B/C coûtent 1 à 2 jours de plus mais ne doivent rien à personne. C+ est le compromis qui garde l'avantage de Blockbench sans le jar.

---

## 1. Pourquoi cette décision existe

La Phase 4 ajoute les intentions et les premières animations de comportement ; la Phase 9 produit le modèle final. Si le pipeline est choisi après le début de la Phase 4, les hooks d'animation seront écrits pour une bibliothèque peut-être rejetée, ou pour une hiérarchie d'os qui ne correspond pas aux états réels. Le risque est chiffré : **P3-R9** (gravité 3 × 2).

## 2. Contraintes en vigueur

| Contrainte | Source | Conséquence |
|---|---|---|
| Java 8 à l'exécution, bytecode major 52 | `AGENTS.md` §5 | Toute bibliothèque doit fonctionner en Java 8 réel |
| GeckoLib **officiel** sans support 1.7.10 | `COMPATIBILITY.md` §2.3 | Seule la variante **Unofficial** 1.0.4 serait candidate |
| Aucune dépendance runtime supplémentaire sans accord | `ROADMAP.md` | Adopter GeckoLib impose une décision explicite **et** une distribution aux joueurs |
| Server-authoritative ; aucune classe client côté serveur | `AGENTS.md` §6 | Une bibliothèque de rendu ne doit jamais être référencée par le code commun |
| Pipeline maison déjà spécifié (`ModelBase` + `AnimationClip`) | `ARCHITECTURE.md` §7 | L'« option zéro » existe déjà sur le papier |
| LLibrary / AnimationAPI déjà rejetés | `COMPATIBILITY.md` §3.4 | Hors sujet, sauf réouverture explicite |

## 3. Options

| # | Option | Ce que cela implique | Coût estimé **[HYPOTHÈSE]** |
|---|---|---|---|
| **A** | **GeckoLib Unofficial 1.0.4** (MIT) | Jar runtime à installer chez **chaque client** du pack et sur le serveur ; `GeoModel`/`GeoAnimatable` ; animation pilotée par état ; risque de mixins dans GTNH | Spike **1 j**, intégration **2–3 j**, plus la charge de distribution et de support |
| **B** | **Pipeline maison** (`ModelBase` + `AnimationClip` + `AnimationPlayer`) | Tout en code interne ; aucun jar ; 12 clips codés à la main ; pas d'outil d'animation visuel | Modèle **1,5 j**, système d'animation **2 j**, 12 clips **≈ 3 j** |
| **C** | **B + Blockbench comme outil d'export** | Blockbench sert à dessiner et à exporter des **cubes** (`ModelRenderer`) et des clés ; le projet ne dépend d'aucun jar supplémentaire | **B + 0,5 j** de procédure d'export |
| D | LLibrary / AnimationAPI | Déjà rejetés (dépendance runtime, maintenance faible) | — |

### Coût caché de A

- Le pack GTNH 2.9.2 ne contient pas GeckoLib Unofficial : **chaque joueur** devrait ajouter le jar, et **chaque mise à jour du pack** devrait être revérifiée.
- GeckoLib Unofficial utilise des transformations de classes : un conflit avec les mixins de GTNH/Hodgepodge/ArchaicFix casserait le client, pas seulement le mod.
- La maintenance du fork est **[INCONNU]** ; le projet hériterait de son calendrier.

## 4. Avantages et inconvénients

| | A (GeckoLib) | B/C (maison) |
|---|---|---|
| Animations riches (blending, controllers) | **Oui**, prêt à l'emploi | À écrire (mélange 2 clips déjà spécifié) |
| Aucun jar supplémentaire | **Non** | **Oui** |
| Contrôle total du rendu et du budget par frame | Partiel | **Oui** |
| Risque de conflit dans le pack | **Élevé** (mixins) | **Nul** |
| Reproductibilité de la chaîne Blockbench | Bonne (format GeckoLib) | Moyenne (export cubes, reconstruction) |
| Coût initial | Plus faible | Plus élevé |
| Coût de distribution | **Récurrent** | Nul |

## 5. Recommandation

**[PROPOSITION] Option C — conserver le pipeline maison et n'utiliser Blockbench que comme outil d'export.**

Justification :

1. **Distribution** : le mod est destiné à tourner chez des joueurs d'un pack figé. Ajouter un jar runtime impose une contrainte permanente à chaque joueur et à chaque mise à jour du pack, pour un besoin que ~600 lignes couvrent déjà.
2. **Sécurité d'exécution** : GeckoLib Unofficial transforme des classes. Un conflit de mixin dans GTNH se manifeste par un crash client difficile à diagnostiquer, hors de notre contrôle.
3. **Architecture** : le pipeline maison garde la séparation serveur/client et le budget par frame sous contrôle, ce qui est la cible de `PERFORMANCE.md`.
4. **Réversibilité** : le pipeline maison n'empêche pas, plus tard, d'adopter GeckoLib si les animations riches deviennent un besoin démontré — l'inverse est faux : une fois les hooks écrits pour GeckoLib, revenir coûte une réécriture.

**Ce que la recommandation ne prétend pas** : le chiffrage du §5 bis donne **A plus rapide de 1 à 2 jours la première année**. L'option C n'est donc **pas** la moins chère à court terme ; elle est retenue pour la distribution (4 Mio et 25 min d'installation par joueur en moins), l'absence de dépendance non contrôlée et l'absence de risque de conflit de mixins. Si le critère décisif est uniquement le délai de la Phase 4, A l'emporte — c'est un arbitrage qui t'appartient.

**Condition** : si l'utilisateur veut malgré tout évaluer A, le spike du §6 doit être exécuté **avant** toute ligne de Phase 4, et rien n'entre dans le projet avant le verdict.

## 5 ter. Ajustement du 2 décembre 2026 — contexte réel du modèle

**Faits nouveaux communiqués par l'utilisateur** : le modèle 3D **existe déjà** ; Blockbench sera utilisé de toute façon pour le modèle ; **les animations restent à définir**.

Conséquence : l'argument du §5 (« le pipeline maison évite un outil supplémentaire ») **perd sa force** — Blockbench sera dans la chaîne dans tous les cas. Le vrai choix porte désormais sur le **format d'animation** :

- **Bedrock JSON** (mode animation de Blockbench) : GeckoLib le joue directement, avec blending et contrôleurs prêts ; le pipeline maison exige un **convertisseur** Bedrock → `AnimationClip`.
- **`AnimationClip` maison** : format simple, entièrement contrôlé, mais chaque animation doit être produite ou convertie.

### Recommandation ajustée

| Contexte | Recommandation | Motif |
|---|---|---|
| Mod privé, petit serveur (≈ 5 joueurs), pas de publication | **A — GeckoLib Unofficial**, sous réserve du spike du §6 | Distribution négligeable (≈ 20 Mio au total, 25 min), animation Blockbench sans convertisseur, 1–2 j de développement économisés |
| Mod destiné à une distribution publique, ou exigence « zéro dépendance externe » | **C+ — maison + convertisseur Bedrock→AnimationClip** | Aucun jar imposé à des inconnus ; les animations restent dessinées dans Blockbench ; coût du convertisseur ≈ 1,5–2 j |
| Animations finalement simples (respiration, marche, salut) | **C** | Le convertisseur n'est pas rentabilisé ; 12 clips à la main suffisent |

**Critère de bascule** : le nombre de destinataires (5 joueurs ≠ pack public) et la tolérance à un conflit de mixins non corrigeable par nous. Le spike du §6 tranche le second point en une journée.

## 5 bis. Coût chiffré de distribution et de maintenance

### Faits vérifiés (2 décembre 2026)

| Élément | Valeur | Source |
|---|---|---|
| Version 1.7.10 la plus récente | **1.0.4**, publiée le **6 octobre 2025** | CurseForge / Modrinth |
| Taille du jar | **4 238 778 o (≈ 4,04 Mio)** ; variante 4 215 950 o | OpenEye (statistiques de crash) |
| Licence | **MIT**, client **et** serveur | CurseForge |
| Historique des versions | 1.0.1 (19 mars 2024), 1.0.2 (29 mars 2024), 1.0.3 (10 avril 2024), 1.0.4 (6 oct. 2025) → **4 versions en 19 mois**, dont un intervalle de **18 mois** | CurseForge / spot.gg |
| Activité du dépôt | 68 commits, créé en décembre 2023 | GitHub |
| Téléchargements | 185 633 (CurseForge) + ~13 500 (Modrinth) | pages officielles |

### Hypothèses de calcul

- Serveur privé de **5 joueurs** (ordre de grandeur du serveur de test actuel).
- **2 mises à jour du pack par an** et **1 mise à jour de GeckoLib par an** (rythme observé : ~2,5 versions/an en 2024, puis 18 mois de pause).
- Temps de développement valorisé en **heures de travail** ; aucun coût monétaire.

### Coût par option

| Poste | **A — GeckoLib Unofficial** | **B — Maison seul** | **C — Maison + Blockbench** |
|---|---|---|---|
| Coût initial de développement | Spike 1 j + intégration 2–3 j = **3–4 j** | Modèle 1,5 j + système 2 j + 12 clips 3 j = **6,5 j** | **7 j** (B + 0,5 j de procédure d'export) |
| Installation par joueur | 5 min × 5 joueurs = **25 min**, une fois | **0** | **0** |
| Empreinte disque | **+4,04 Mio** par client **et** par serveur | **0** | **0** |
| Coût par mise à jour du pack | Vérifier le conflit de mixins, relire le changelog : **1–2 h × 2/an = 2–4 h/an** | **0** | **0** |
| Coût par mise à jour de la bibliothèque | **1 h × ~1/an** (rupture d'API possible) | 0 (aucune dépendance externe) | 0 |
| Maintenance de notre propre code | **0** (le rendu est dans la bibliothèque) | **~2 h/an** (correctifs internes) | **~2,5 h/an** |
| Diagnostic d'un conflit de classes | **4–8 h une fois** (probabilité non nulle dans GTNH : Hodgepodge, ArchaicFix, UniMixins) | **0** | **0** |
| Dépendance à un tiers non contrôlé | **Oui** (dépôt d'un seul mainteneur, 68 commits) | **Non** | **Non** |

### Bilan sur 3 ans **[HYPOTHÈSE]**

| Option | Année 1 | Années 2–3 | Total 3 ans |
|---|---|---|---|
| **A** | 3–4 j + 1 j (distribution + risque de diagnostic) = **4–5 j** | 3–6 h/an | **≈ 5–5,5 j** |
| **B** | **6,5 j** | ~2 h/an | **≈ 7 j** |
| **C** | **7 j** | ~2,5 h/an | **≈ 7,5 j** |

**Lecture** : A est plus rapide d'environ **1 à 2 jours** sur la première année, puis coûte **2 à 4 h par an de plus** et impose un jar de 4 Mio à chaque joueur, ainsi qu'une dépendance non contrôlée. L'écart initial se comble dès que les animations riches demandent **plus de 2 jours** de développement maison supplémentaire — c'est le seuil de bascule à surveiller, et il n'est pas atteint aujourd'hui (12 clips simples, mélange de 2 clips déjà spécifié).

**Ce que ce chiffrage ne dit pas** : il ne mesure pas la **qualité** du rendu obtenu (le pipeline maison ne produira pas le même niveau d'animation que GeckoLib sans travail supplémentaire), ni le risque de conflit réel dans GTNH 2.9.2, qui exige le spike du §6.

## 6. Protocole de spike (seulement si tu choisis A)

1. Instance **jetable** hors du dépôt, Forge 10.13.4.1614, Java 8.
2. GeckoLib Unofficial **1.0.4**, jar épinglé par hash sha1 — aucun ajout à `dependencies.gradle`.
3. Une entité minimale, un modèle Blockbench simple à 2 os, une animation `idle`.
4. Démarrage **serveur dédié** sans classe client, puis client GTNH 2.9.2 **avec le pack complet**.
5. Mesures : temps de démarrage, `ClassTransformer` en conflit, rendu de 16 entités, taille du jar.
6. Verdict **go/no-go** selon `PHASE3_PREPARATION.md` §10.5 : go si serveur sans conflit, client affiche et anime, 16 entités sans régression visible, licence et distribution compatibles, chaîne reproductible, fallback possible.

**Interdits pendant le spike** : modifier `dependencies.gradle`, remplacer `RenderCompanion`, reconstruire le modèle final, produire des animations définitives.

### 6.1 Résultats du spike — étape 1 (serveur seul), 2 décembre 2026

| Élément | Valeur |
|---|---|
| Jar utilisé | `geckolib-unofficial-1.7.10-1.0.4.jar`, **4 238 778 o**, sha1 **`49df2514bc0a58f4e8781d7484730d38615d67ae`** |
| Nature technique | **Aucun mixin** ; un **Access Transformer** (`META-INF/geckolib_at.cfg`, 2 règles) ; modid `geckolib3`, version déclarée `v3.0.0-master.25+9af9be15e0` |
| Dispositif | copie jetable `p3-dec-01-spike/server` (735 Mo), monde neuf `world-spike`, port **25567**, 4 Go de tas — le serveur principal (25565) n'a pas été touché |
| Chargement | FML identifie **297 mods** contre **296** sans GeckoLib ; `Identified a mod of type ... (software.bernie.example.GeckoLibMod)` ; `Enabling mod geckolib3` |
| Conflit | **aucun** : aucune erreur ni avertissement rattaché à `geckolib3`, aucune trace de mixin GeckoLib ; l'Access Transformer est appliqué (2 règles) ; le mod apparaît dans la liste `LoadedMods` de GTNHMixins |
| Démarrage | **`Done (43.819s)!`** à 00:04:52, port 25567 en écoute |
| **Verdict étape 1** | **GO** — le serveur dédié charge GeckoLib sans conflit |

**Ce que cette étape ne prouve pas** : le rendu client, la lecture d'une animation, le coût par frame sur 16 entités, et l'absence de conflit **côté client** (les classes client ne sont pas chargées sur un serveur dédié). Les étapes 2 (client) et 3 (mod jetable) restent nécessaires avant le go définitif. Le serveur de spike a été arrêté proprement ; son monde reste sur disque pour la suite.

### 6.2 Étape 3 préparée : mod jetable, hors dépôt (3 décembre 2026)

| Élément | Valeur |
|---|---|
| Projet | `C:/Users/Ulrich/Documents/Projet par défaut/p3-dec-01-spike-mod` — **hors du dépôt Miyabi**, Gradle GTNH (conventions 2.0.33), modid `spikegecko` |
| Dépendance | GeckoLib locale `libs/geckolib-unofficial-1.7.10-1.0.4.jar`, en `devOnlyNonPublishable(rfg.deobf(...))` — **jamais publiée** |
| Code | `SpikeMod` (enregistrement de l'entité), `SpikeEntity extends EntityMob implements IAnimatable` (un contrôleur, animation `idle` en boucle), `SpikeModel extends AnimatedGeoModel`, `SpikeRenderer extends GeoEntityRenderer`, `ClientProxy` (enregistrement du renderer), `CommonProxy` (aucun code client) |
| Ressources | `geo/spike.geo.json` (2 os : `body`, `head`), `animations/spike.animation.json` (`idle` 2 s, rotation de la tête), texture PNG 64×64 générée sans dépendance, `mcmod.info`, `lang` |
| Build | `./gradlew assemble -x spotlessCheck -x checkstyleMain` → **BUILD SUCCESSFUL in 2m 47s** ; jar `spikegecko-NO-GIT-TAG-SET.jar`, **8 470 o**, 25 entrées (classes + assets vérifiés) |
| Installation | copié dans `p3-dec-01-spike/server/mods/spikegecko.jar` et dans l'instance Prism `GT New Horizons 2.9.2/.minecraft/mods/spikegecko.jar` — sha1 **`3184d8c2…`** des deux côtés |
| Test visuel | **non exécuté** : il exige le client (lancer le pack, créer un monde, `/summon spikegecko.spike`) |
| GeckoLib côté client | **installé** dans l'instance Prism : `mods/geckolib-unofficial-1.7.10-1.0.4.jar`, sha1 `49df2514…` (247 mods dans l'instance avant ajout) |

**Reste à faire pour clore le spike** : lancer le client GTNH avec les deux jars, créer ou charger un monde, `/summon spikegecko.spike`, vérifier que le modèle s'affiche (corps + tête) et que la tête tourne en boucle (animation `idle`). C'est le seul critère go/no-go qui n'est pas encore mesuré. Retrait possible à tout moment : supprimer `spikegecko.jar` et, si l'on veut revenir en arrière, `geckolib-unofficial-1.7.10-1.0.4.jar` de l'instance.

### 6.3 Étape 3 — rendu confirmé en jeu (3 décembre 2026)

**Dispositif** : serveur de spike 25567, client GTNH 2.9.2 de l'utilisateur, deux entités invoquées en (2, 71, 0).

| Constat | Preuve |
|---|---|
| Les deux mods sont chargés côté client | `config/geckolib3.cfg` créé par GeckoLib dans l'instance ; connexion acceptée alors que le serveur exige `spikegecko` |
| Entités présentes et synchronisées | `/summon` → `Object successfully summoned` (00:44:00 et 00:46:09) ; hitbox affichée en F3+B |
| **Modèle rendu** | Captures fournies par l'utilisateur : corps et tête visibles, texture appliquée (damier rouge/beige), **plaque de nom « Spike »** et ligne WAILA « Spike GeckoLib » |
| Géométrie | Les deux os de `spike.geo.json` sont rendus (corps 6×12×5, tête 8×8×8) |
| Animation `idle` | **Confirmée par l'utilisateur** : « en regardant de près la tête bouge effectivement » |
| Performance 16 entités | **Vsync activé / limite 130 : 130 FPS stables** avec 16 entités — le plafond est tenu en permanence (frame ≤ 7,7 ms). **Vsync désactivé / illimité : 242 FPS** (≈ 4,1 ms/frame). Les deux mesures ne sont pas comparables entre elles ; **aucune référence à 0 entité** n'a été prise, donc le **coût marginal reste non chiffré** |

**Verdict étape 3 : GO.** Le point le plus risqué — « GeckoLib 1.7.10 Unofficial affiche-t-il réellement un modèle Blockbench dans GTNH 2.9.2 ? » — est levé.

### 6.4 Verdict du spike P3-DEC-01 — GO (3 décembre 2026)

| Critère go (§10.5 de `PHASE3_PREPARATION.md`) | Résultat | Preuve |
|---|---|---|
| Serveur dédié démarre sans classe client ni conflit | **OK** | §6.1 : 297 mods, `Done (43.819s)`, aucun avertissement lié à `geckolib3` |
| Client GTNH affiche le modèle et joue l'animation | **OK** | §6.3 : captures (corps + tête + texture + plaque) et rotation de la tête confirmée |
| Aucune régression de performance sur 16 entités | **OK (plafond tenu) — coût marginal non chiffré** | À 130 FPS plafonnés (vsync on), le client **reste à 130 FPS stables** avec 16 entités : aucune chute perceptible, le plafond n'est jamais abandonné. En illimité, 242 FPS. Le **delta exact** par rapport à une scène vide reste **[INCONNU]** |
| Licence et distribution compatibles | **OK** | MIT, client + serveur, jar de 4,04 Mio |
| Chaîne Blockbench → GeckoLib reproductible | **Partiel** | Les formats `.geo.json` et `animation.json` sont ceux de Blockbench et ont été lus correctement, mais **l'export Blockbench lui-même n'a pas été exercé** (JSON écrits à la main) |
| Fallback vers `ModelBase` possible | **OK** | Le code du spike isole GeckoLib derrière `SpikeModel`/`SpikeRenderer` ; aucun autre choix n'a été invalidé |

**Conclusion** : **GO**, avec trois réserves à porter : (1) la chaîne d'export Blockbench reste à éprouver sur le vrai modèle ; (2) la distribution du jar (client **et** serveur) doit être documentée et versionnée au moment de l'intégration ; (3) **le coût de rendu n'est pas chiffré** — le plafond de 130 FPS est tenu avec 16 entités (aucune régression perceptible), mais sans référence à 0 entité le delta reste inconnu ; à remesurer en Phase 9 sur le vrai modèle, contre la cible « ≤ 1 ms pour 16 compagnons ». Le jar `libs/geckolib-unofficial-1.7.10-1.0.4.jar` utilisé ici a pour sha1 `49df2514bc0a58f4e8781d7484730d38615d67ae`.

## 7. Si l'option C est retenue — ce qui suivra

- **Hiérarchie d'os Blockbench** (proposée, à valider en Phase 9) : `root` → `torso` → (`head` → `hair`, `ear_left`, `ear_right`), `arm_left`, `arm_right`, (`leg_left`, `leg_right`), `skirt`, `tail`. Proportions chibi : tête ≈ 40 % de la hauteur, stature ≈ 0,9–1,0 bloc.
- **Clips à produire plus tard, sans les produire maintenant** : `idle`, `walk`, `run`, `sit`, `sleep`, `work`, `carry`, `happy`, `sad`, `angry`, `scared`, `wave`.
- **Mises à jour documentaires** : `COMPATIBILITY.md` (déjà favorable à Blockbench comme outil), `ARCHITECTURE.md` §7 (déjà écrit), `ROADMAP.md` (statut du point de décision), `CURRENT_STATE.md`.
- **État de présentation neutre** exposé par la Phase 3 (émotion dominante, pose) : suffisant pour piloter les clips, sans dépendance externe.

## 8. Décision

☑ **A** — adopter GeckoLib Unofficial 1.0.4 (spike obligatoire avant toute intégration)
☐ **B** — pipeline maison seul
☐ **C** — pipeline maison + Blockbench comme outil d'export

*Motif* : le modèle 3D existe déjà et Blockbench sera de toute façon dans la chaîne ; les animations restant à définir, GeckoLib permet de les dessiner et de les exporter en Bedrock JSON sans écrire de convertisseur. La distribution est jugée acceptable pour un serveur privé (5 joueurs, ≈ 20 Mio au total).

*Date* : **2 décembre 2026**, décision utilisateur.

### 8.1 Conséquences immédiates

1. **Le spike du §6 devient la prochaine étape obligatoire** : sans verdict go, aucune ligne de Phase 4, aucun ajout à `dependencies.gradle`.
2. **Aucune dépendance n'est installée à ce stade** : la décision est une intention, pas une intégration.
3. Si le spike est **no-go**, retour automatique à **C+** (maison + convertisseur Bedrock), sans nouvelle délibération.
4. `RISKS.md` R-40 reste **ouvert** jusqu'au verdict ; il passe à « couvert » le jour du go.
5. Distribution à prévoir le jour du go : jar `geckolib-unofficial-1.7.10-1.0.4.jar` (**4,04 Mio**, MIT) côté client **et** serveur, version épinglée par hash sha1.

## 9. Ce qui n'a pas été fait

- Aucune dépendance Gradle ajoutée, aucun jar téléchargé ou installé.
- Aucun spike lancé, aucun projet jetable créé.
- Aucun fichier de `src/main` modifié pour cette fiche.
- Aucun commit, staging, push, fetch, merge ou rebase.

**[INCONNU]** : maintenance réelle du fork GeckoLib Unofficial ; disponibilité d'un MCP Blockbench ; compatibilité mesurée dans GTNH 2.9.2 ; chemin de l'OBJ de référence.
