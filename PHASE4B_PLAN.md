# Phase 4b — Plan d'exécution détaillé

> **Révision du 2026-12-07 (décision utilisateur)** : les tests **à deux clients** sont **impossibles**
> dans l'environnement actuel ; ils restent **théoriquement possibles mais non exécutés** et sont
> dérogés (voir §2.1 et P4b-06).
>
> **Révision du 2026-12-07 (décision utilisateur) — les deux prérequis non bloquants sont tranchés :**
> le HUD est ancré **en haut-gauche** par défaut (`hudPosition`, `hudOffsetX`, `hudOffsetY`) et la
> **base de performance vanilla est figée** une seule fois (`PERFORMANCE.md` §11). Voir §2.2, P4b-01,
> P4b-02 et §9.
>
> **Statut : [PROPOSITION] — 2026-12-07.** Ce document planifie la phase **4b « durcie »** à partir
> de `PHASE4_PREPARATION.md` (§6 bis, §7, §8) et de `ROADMAP.md`. **Aucun code écrit, aucun serveur
> ni client lancé, aucune configuration modifiée** pour le produire. Il n'autorise rien : chaque
> ticket reste soumis à une autorisation explicite (AGENTS §2, §11).
>
> **Références** : `PHASE4_PREPARATION.md` (D-P4-1 à D-P4-12, tickets P4b-01 à P4b-07, critères
> V4-01 à V4-11), `P4A_CLOTURE.md` (limites L1–L9, L1 fermée le 2026-12-07), `PERFORMANCE.md`
> (§2 budget, §3 scheduler, §4 LOD), `NETWORK_DESIGN.md` (§3.2 paquets, §3.3 visibilité),
> `RAPPORT.md` `INT-20261207-01` (addenda A1–A5).

---

## 1. Point de départ

- **[FAIT]** La **4a est close** (2026-12-06, A18) : six ordres, GUI en liste, `CompanionCommand` +
  `Ack`, validation serveur, garde de cible non chargée, redémarrage. Limites L1–L9 acceptées.
- **[FAIT]** **L1 est fermée** le 2026-12-07 : refus `NOT_FOUND` côté serveur (20:49:34) et `Ack`
  côté client (20:49:35), preuve archivée dans `server-t4-t6/backups/h2-20261207/`.
- **[FAIT]** Le harnais de campagne a été retiré (commit `dcf2ed9`) ; le jar courant est
  `miyabicompanions-4067aa0-…`, SHA-256 `a6f1fda4…`, 288 tests, bytecode 52, installé serveur + client.
- **[FAIT]** Le serveur de référence est **arrêté**, port 25565 libre, `level-name=world-p3-10`.
- **[FAIT]** Ce qui **n'existe pas encore** : `StatePublic`/`StateOwner`, `Rules`/`Roster`, HUD,
  scheduler budgété, LOD `NEAR`, service de pathfinding, `manger`/`fuir`, `/miyabi delete`,
  `/miyabi debug perf`, `TEST_PROTOCOL_P4.md`.
- **[DÉCISION]** 2026-12-07 : les tests **à deux clients** sont déclarés **impossibles** ; ils sont
  **théoriquement possibles mais non exécutés**. La 4b se clôturera donc avec cette dérogation,
  comme la 4a l'a fait pour L2.

**Déclencheurs de la 4b** (`PHASE4_PREPARATION.md` §6 bis) : passage en multi-joueurs, mesure de 4a
dépassant la cible de `PERFORMANCE.md`, ou besoin du HUD. Le multi-joueurs est le déclencheur retenu
ici.

---

## 2. Prérequis

### 2.1 Bloquants

| # | Prérequis | État | Détail / preuve d'existence |
|---|---|---|---|
| PR-1 | **Second compte** | **[DÉCISION] non exécutable** | Le pseudo existe (`online-mode=false`, `dreeper160friend` OP dans `ops.json`), mais **un second client ne peut pas être lancé** (voir PR-2). Usage **théorique** uniquement. |
| PR-2 | **Seconde instance client** | **[DÉCISION] abandonnée** (2026-12-07) | Tests à deux clients déclarés **impossibles** ; aucun ne sera exécuté. Conséquence : V4-01 (volet 2 clients), V4-07 (capture) et `NOT_OWNER` passent en **théoriques, non testés**. |
| PR-3 | **Serveur de test séparé** (D-P4-12) | **[PROPOSITION]** | Copier `server-t4-t6` en `server-p4b`, port **25566**, monde copié (`world-p3-10` → `world-p4b`) ; 25565 et le monde de référence restent intacts. |
| PR-4 | **Même jar des deux côtés** | **[FAIT]** | SHA `a6f1fda4…`, un seul `miyabi*` par dossier ; à revérifier avant la campagne (V4-11). |
| PR-5 | **`TEST_PROTOCOL_P4.md`** | **[PROPOSITION]** à écrire | Cas 01–12 **mono-client** (spam, chunks, thread, redémarrage) ; aucun protocole 4b n'existe aujourd'hui. |
| PR-6 | **Sauvegardes** | **[PROPOSITION]** | Copier monde, `.dat`, logs et `server.properties` avant la campagne, comme en P4A-LAN-01. |
| PR-7 | **Budget mémoire** | **[FAIT] sans objet** | Un seul client : serveur 2,1 Go + client 7,0 Go mesurés le 2026-12-07, ils tiennent sur la machine. La contrainte « deux clients ≈ 18–20 Go » disparaît avec PR-2. |
| PR-8 | **Autorisations** | **[PROPOSITION]** | Trois lots distincts : (a) code 4b, (b) lancement serveur + clients, (c) modification de `mods/` et des instances Prism. Aucune n'est acquise par ce document. |

### 2.2 Non bloquants mais à trancher avant de coder

1. **[DÉCISION] 2026-12-07 — placement du HUD (D-P4-1).** Coin **supérieur gauche**, marge **4 px**,
   panneau ≈ **92 × 64 px** en coordonnées GUI (mesuré sur la maquette), fond translucide, sans
   arrondi, libellés alignés sur une colonne fixe de 34 px et barre de 44 × 4 px. Clés plates dans
   `Configuration.CATEGORY_GENERAL`, même style que `ownerOfflinePolicy` : `hudPosition`
   (`TOP_LEFT` par défaut ; `TOP_RIGHT`, `BOTTOM_LEFT`, `BOTTOM_RIGHT`, `OFF`), `hudOffsetX` et
   `hudOffsetY` (−64…64, défaut 0). **Déclencheur (révisé le 2026-12-07, addendum A9) :** le
   panneau n'apparaît que si le **réticule désigne un compagnon** (`Minecraft.objectMouseOver`,
   `entityHit`), avec un **maintien de 10 ticks** après la dernière visée pour éviter le
   clignotement ; il est masqué sinon, sous F3 (`showDebugInfo`), quand un écran est ouvert, ou si
   `hudPosition=OFF`. **Jauges** : seulement si un `StateOwner` a été reçu pour l'UUID visé ; nom et
   émotion dominante viennent de `StatePublic`, jamais de `needs`. Maquette interactive :
   `maquettes/hud.html` (hors dépôt tant qu'elle n'est pas commitée).
2. **`/miyabi debug perf`** : le sortir de P4b-06 pour le livrer avec P4b-02, car V4-04 en dépend.
   **[PROPOSITION]** toujours ouverte.
3. **[DÉCISION] 2026-12-07 — base de performance vanilla figée.** Une seule mesure, sur la copie
   `server-p4b` **sans le mod**, avant la campagne : médiane de 5 relevés de tick moyen après
   3 min de chauffe, contexte machine consigné. Protocole et règle d'usage complets dans
   `PERFORMANCE.md` §11. V4-04 se juge sur le **compteur interne** du mod ; la base figée n'est
   qu'un garde-fou.
4. ~~Deuxième pseudo~~ : **sans objet**, les tests à deux clients sont abandonnés (PR-2).
5. **Sort de `world-p4b`** : copie jetable ou monde de preuve à conserver, comme `world-p4a-lan`.

---

## 3. Séquence recommandée

```
J0  Préparation (PR-1..PR-6)                          ≈ 0,5 j
     │
     ├─► P4b-02  Scheduler budgété + LOD NEAR + debug perf   (2 j)
     │        │
     │        └──► PORTE G1 : mesure ⇒ P4b-03 justifié ou non
     │
     ├─► P4b-01  État synchronisé + HUD                      (1,5 j)
     │
     └─► P4b-04  manger / fuir autonomes                     (1,5 j)
              │
              └─► P4b-05  Rules/Roster, delete, purge R3-07  (1,5 j)
                        │
                        └─► P4b-06  Campagne mono-client   (1,5 j)
                                  │
                                  └─► P4b-07  Clôture     (0,5 j)
```

- **Total** : **≈ 10 j-h** [HYPOTHÈSE] + 0,5 j de préparation, réductible à **5,5–7,5 j-h** si G1
  conclut que le service de pathfinding est inutile (économie 1,5 j) et si le scheduler simplifié
  suffit. La campagne mono-client fait perdre ≈ 1 j-h par rapport au plan initial.
- **Parallélisable** : P4b-01 et P4b-02 touchent des fichiers différents (réseau/état vs runtime) ;
  P4b-04 dépend de l'exécuteur 4a, pas du scheduler. Un seul développeur : exécution séquentielle
  dans l'ordre ci-dessus.
- **Chemin critique** : P4b-02 (mesure) → G1 → P4b-04 → P4b-06 → P4b-07.
- **Portes** : **G1** décision sur P4b-03 ; **G2** entrée en campagne (tous les tickets code clos,
  build vert, jar installé des deux côtés) ; **G3** décision de clôture.

---

## 4. Tickets détaillés

### P4b-01 — État synchronisé et HUD · 1,5 j

- **But** : le client affiche l'état du compagnon sans jamais recevoir de donnée privée.
- **Contenu**
  - `revision` par compagnon, incrémentée à chaque changement observable.
  - `StatePublic` (0x10) : `uuid`, `revision`, `pose`, `emotion`, `workProgress` — **jamais `needs`**
    (`NETWORK_DESIGN.md` §3.2). Envoi aux joueurs qui trackent l'entité, **2 Hz**, seulement si la
    révision a changé.
  - `StateOwner` (0x17) : `uuid`, `revision`, `needs` compactés (3 octets), `intentClass`,
    `taskFlags`. **Propriétaire uniquement**.
  - Cache client et HUD : cinq jauges (`SATIETY`, `ENERGY`, `COMFORT`, `ATTENTION`, `SAFETY`,
    0–1000) + émotion dominante. Coin **supérieur gauche** par défaut, `hudPosition` /
    `hudOffsetX` / `hudOffsetY` (§2.2 point 1). **Visible seulement si le réticule désigne un
    compagnon** (`Minecraft.objectMouseOver.entityHit` de type `EntityCompanion`), maintien
    **10 ticks** anti-clignotement ; sans visée, sous F3, écran ouvert ou `hudPosition=OFF`, rien
    n'est dessiné. **Jauges seulement si un `StateOwner` a été reçu** pour cet UUID ; sinon nom et
    émotion dominante publics, aucune valeur de `needs` chez un joueur qui n'est pas propriétaire.
    Rendu par `RenderGameOverlayEvent.Post` (`ElementType.TEXT`) sur `MinecraftForge.EVENT_BUS`
    — **pas** le bus FML des entrées —, enregistré depuis `ClientProxy`.
  - **Déclencheur sans coût** : une lecture de `mc.objectMouseOver.entityHit` et un compteur de
    ticks par frame ; aucune allocation, aucun parcours d'entités, aucun raycast maison.
- **Dépend de** : réseau 4a (`CompanionCommand`/`Ack`), `EntityTracker`.
- **Preuve attendue** : **test unitaire du filtre d'émission** (un non-propriétaire ne reçoit jamais
  `StateOwner`), revue à froid du chemin d'envoi, capture du HUD, compteur de paquets ≤ 2 Hz. La
  capture réelle chez un client B étant impossible, **V4-07 reste théorique**.
- **OK si** : filtre d'émission **couvert par un test** et revu, HUD lisible et à jour ≤ 1 s après
  un changement, HUD **absent sans visée** et présent sous le réticule (vérifié en jeu), jauges
  absentes pour un compagnon non possédé, aucune exception, taille par compagnon ≈ 8 o (public) +
  6 o (propriétaire).
- **Risque** : révisions trop fréquentes → spam. Parade : ne bumper que sur changement réel,
  mesure du débit.

### P4b-02 — Scheduler budgété, LOD `NEAR`, `/miyabi debug perf` · 2 j (+0,25 j debug perf)

- **But** : tenir un budget sous charge et prouver la parité `NEAR`/`FULL`.
- **Contenu**
  - `CompanionRuntime`, buckets, **admission par coût estimé**, EWMA, dette repayée, quarantaine,
    équité.
  - LOD `FULL` / `NEAR` / `DORMANT` avec les intervalles de `PERFORMANCE.md` §4 ; `NEAR` ne gèle pas
    le corps et ne détruit pas la tâche en cours.
  - `/miyabi debug perf` : moyenne, plafond, dépassements, dette, `pathQueueDepth`.
- **Dépend de** : profil et simulation 4a. **Aucune** dépendance à P4b-01.
- **Preuve attendue** : test à horloge simulée sur **10 000 ticks** ; mesure réelle **1 200 ticks**
  avec **16 compagnons**, rapprochée de la base vanilla figée (`PERFORMANCE.md` §11).
- **OK si** : V4-04 — moyenne **≤ 500 µs/tick**, plafond **2 000 µs** non franchi ou dépassement
  borné et repayé ; V4-06 — deux compagnons identiques, l'un `FULL`, l'autre `NEAR`, **écart ≤ 2 %**
  après **5 min**, décisions `NEAR` **≤ 1 / 5 s**.
- **Porte G1** : si le coût de pathfinding mesuré reste sous budget, **P4b-03 est abandonné** et
  l'économie est reportée au bilan.

### P4b-03 — Service de pathfinding · 1,5 j · **conditionnel (G1)**

- **But** : sortir le calcul de chemin de la décision, si la mesure l'exige.
- **Contenu** : `PathService`, file, quota **0,15 ms**, `pathPhase`, réutilisation, déduplication,
  cache, backoff.
- **Dépend de** : P4b-02 (mesure).
- **Preuve** : `pathQueueDepth`, `pathComputeMaxMicros`, **zéro calcul dans la décision**.
- **OK si** : profondeur de file bornée, quota respecté, aucune décision ne dépasse le budget à cause
  du chemin.
- **Sinon** : ticket clos « non nécessaire », décision consignée.

### P4b-04 — `manger` et `fuir` autonomes · 1,5 j

- **But** : le compagnon se nourrit et fuit seul ; `FED` devient un événement réel, plus une
  injection debug (R-41).
- **Contenu** : deux comportements autonomes (non ordonnables), consommation réelle d'items,
  production de `FED`, fuite sur `DANGER`.
- **Dépend de** : exécuteur et tâches 4a, `NeedsSystem`, `EmotionSystem`.
- **Preuve** : 30 min sans intervention, compteur de chunks avant/après, journal d'événements.
- **OK si** : un compagnon affamé mange et remonte sa satiété ; il fuit un danger ; aucun item
  dupliqué ni perdu ; aucun chunk chargé (V4-05).
- **Limite** : dépend d'un inventaire ou d'un garde-manger fourni — règles d'accès à trancher.

### P4b-05 — `Rules`/`Roster`, `/miyabi delete`, purge R3-07 · 1,5 j

- **But** : informations de connexion et administration propre.
- **Contenu** : `Rules` et `Roster` à la connexion (niveaux de visibilité §3.3), `/miyabi delete`
  (réservé au propriétaire), purge des tampons et alertes (R3-07), ordre pendant déchargement,
  reprise après redémarrage.
- **Dépend de** : P4b-01 (visibilité) et P4b-04 (états à purger).
- **Preuve** : scénario de redémarrage pendant une tâche, `.dat` sans orphelin, compteurs de tampons
  avant/après `delete`.
- **OK si** : V4-10 — reprise ou `TASK_FAILED`, **0 doublon** ; R3-07 fermé ; `delete` d'un
  compagnon non possédé refusé avec code motivé.

### P4b-06 — Campagne mono-client sur serveur dédié · 1,5 j

- **But** : prouver 4b en conditions réelles **avec un seul client**, et délimiter clairement ce qui
  reste théorique.
- **Contenu** : rédaction puis exécution de `TEST_PROTOCOL_P4.md` (cas 01–12 adaptés) ; **un seul
  client** (`Dreeper160`) ; **spam 500 ordres** depuis ce client ; paquet tronqué et chaîne 10 Mo ;
  compteur de chunks ; log de thread ; redémarrage en tâche ; revue du filtre de visibilité.
- **Dépend de** : tous les tickets code.
- **Preuve** : tableau par cas, logs serveur et client joints, sortie du test unitaire de
  confidentialité, revue à froid du chemin d'émission.
- **OK si** : V4-01 (six ordres en solo et sur serveur dédié), V4-02 (refus motivés **hors
  `NOT_OWNER`**), V4-03 (`Server thread`, jamais `Netty`), V4-05 (delta ≈ bruit de fond), V4-08 (TPS
  stable sous spam), V4-09 (rejet sans exception).
- **Théorique, non testé** : V4-01 (volet 2 clients), V4-07 (capture chez un client B), `NOT_OWNER`,
  et la campagne deux clients de `ROADMAP.md`. Dérogation à consigner dans `RAPPORT.md` et dans le
  futur dossier de clôture 4b.
- **Risque** : machine unique surchargée (PR-7) → mesurer et documenter, ne pas conclure « OK
  performance » sur une machine saturée.

### P4b-07 — Clôture · 0,5 j

- **Contenu** : mesures finales, risques, rapport de phase, mise à jour de `ROADMAP.md`,
  `CURRENT_STATE.md`, `PERFORMANCE.md`, décision de clôture.
- **OK si** : V4-11 (jar serveur sans classe `client/`) ; tableau V4-01 à V4-11 complété ; limites
  résiduelles listées ; **décision utilisateur** de clôture.

---

## 5. Matrice critères → tickets

| Critère | Ticket(s) | Preuve |
|---|---|---|
| V4-01 six ordres × 3 environnements | P4b-06 (solo/dédié) | tableau 12 lignes ; **volet 2 clients théorique** |
| V4-02 refus motivé | 4a + P4b-06 (hors `NOT_OWNER`) | codes `Ack` ; **`NOT_OWNER` théorique** |
| V4-03 thread de jeu | 4a (rejoué en P4b-06) | nom de thread |
| V4-04 budget 16 compagnons | **P4b-02** | `/miyabi debug perf`, 1 200 ticks |
| V4-05 aucun chunk chargé | P4b-04, P4b-06 | delta compteur `ChunkEvent.Load` |
| V4-06 `NEAR` ≈ `FULL` | **P4b-02** | écart ≤ 2 % à 5 min |
| V4-07 confidentialité | **P4b-01** | test unitaire + revue ; **capture client B théorique** |
| V4-08 spam 500 | P4b-06 | rejets, TPS |
| V4-09 décodage hostile | 4a + P4b-06 | rejet sans exception |
| V4-10 redémarrage en tâche | **P4b-05** | reprise ou `TASK_FAILED` |
| V4-11 jar propre | P4b-07 | `unzip -l` + `runServer` |

---

## 6. Definition of done de la 4b

1. Les onze critères V4 sont **satisfaits ou explicitement dérogés** par l'utilisateur.
2. Le filtre de confidentialité est **couvert par un test** et revu ; `NOT_OWNER` et la capture à
   deux clients restent **théoriques, non testés** (décision du 2026-12-07).
3. Le budget est **mesuré**, pas supposé : moyenne, plafond, dette, sur 16 compagnons.
4. Aucun chunk chargé par une décision ou une tâche.
5. `.dat` sans orphelin après redémarrage ; R3-07 fermé.
6. `TEST_PROTOCOL_P4.md` exécuté et archivé ; jar final identique des deux côtés.
7. Décision de clôture signée ; limites restantes (dont L9 latence/pertes) consignées.

---

## 7. Ce que la 4b ne prouvera pas

- Le rendu final, les animations et leur coût (Phase 9).
- Le dialogue (Phase 5) et les relations (Phase 6).
- La tenue sur 100 cycles de connexion (**STAB-01**, avant bêta).
- Le comportement sur un serveur public saturé ou un vrai réseau multi-machines (**L9**).
- Les comportements **à deux clients** (V4-01 volet 2 clients, V4-07 par capture, `NOT_OWNER`) :
  **théoriques, non exécutables** ici.
- L'absence de régression dans le pack GTNH complet : un run de test ne reproduit pas 326 mods.

---

## 8. Checklist J0 — à exécuter seulement après autorisation

```bash
# 0. États de départ
git status --short --branch                    # attendu : propre, master
netstat -ano | grep ':25565' | grep -i listening || echo "25565 libre"
sha256sum server-t4-t6/server/mods/miyabi*.jar  # attendu : a6f1fda4…

# 1. Copie du serveur de test (PR-3)
cp -r server-t4-t6/server server-p4b
#   puis : server-port=25566, level-name=world-p4b, online-mode=false

# 1 bis. Base de performance vanilla figée (PERFORMANCE.md §11) — AVANT de remettre le jar
#   retirer mods/miyabi*.jar -> mods-off/, démarrer, 3 min de chauffe, 5 x /forge tps à 60 s,
#   consigner la médiane et le contexte machine, arrêter, puis remettre le jar

# 2. Seconde instance client (PR-2) — hors dépôt, instance Prism uniquement
#   copier "GTNH P4A-05" -> "GTNH P4B-02", vérifier un seul miyabi* et le SHA

# 3. Sauvegardes (PR-6)
#   monde, .dat, logs, server.properties -> server-t4-t6/backups/p4b-j0/

# 4. Contrôles de démarrage
#   Done (...s)! / Missing mods absent / debug stats OK / client connecté
```

---

## 9. Décisions à prendre avant le premier ticket

- **[DÉCISION]** 2026-12-07 : les tests à deux clients sont **impossibles** ; ils restent théoriques
  et dérogés. Ne plus les planifier comme bloquants.
- **[PROPOSITION]** Autoriser le lot de code 4b (P4b-01 à P4b-05), puis un lot campagne séparé.
- **[DÉCISION]** 2026-12-07 : HUD ancré **en haut-gauche** par défaut, déplaçable et désactivable par
  configuration (§2.2 point 1, P4b-01). Le pseudo du second compte reste **sans objet** (PR-2).
- **[DÉCISION]** 2026-12-07 : base de performance vanilla **figée une seule fois**, protocole et
  règle d'usage dans `PERFORMANCE.md` §11 ; P4b-02 s'y réfère pour V4-04.
- **[PROPOSITION]** Décider si `world-p4b` est jetable ou conservé comme pièce de preuve.
