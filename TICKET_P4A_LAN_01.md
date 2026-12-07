# TICKET P4A-LAN-01 — Preuve LAN 4a avec un seul client

> **Statut** : **[DÉCISION]** ticket approuvé par l'utilisateur le 2026-12-05 et exécuté
> (voir l'« État d'exécution » ci-dessous).
>
> **Bilan au 2026-12-06 03:48** : P1–P4 **FAIT**, P5 **FAIT** (connexion 00:14:21, identité
> 00:15:01, GUI 2, six ordres M2–M7 ; `OUT_OF_RANGE` et `COOLDOWN` **FAIT**, M9 **FAIT**, M8
> **FAIT** à 03:33–03:37 ; `NOT_FOUND` **NON VÉRIFIÉ** — course perdue, limite de couverture ;
> pieds de page des six ordres **capturés** le 2026-12-06 02:43–02:44, §8.3), P6 journaux ;
> **verdict de clôture : OK (§9.4)**, sous les limites de couverture listées. M0/M1, M2–M8, les
> refus `OUT_OF_RANGE`/`COOLDOWN` et M9 sont exécutés et documentés ; `NOT_FOUND` reste **non
> vérifié**. Voir l'« État d'exécution ». La sonde reste **temporaire** et non commitée.
>
> **Décision de clôture** : **[DÉCISION]** 2026-12-06 — limites **L1–L9** acceptées, 4a close
> (voir §9.4, `P4A_CLOTURE.md` et `RAPPORT.md` A18).
>
> **À la rédaction initiale**, aucun test, serveur, client, monde ni build n'avait été lancé ; aucun
> fichier de `src/` n'était modifié. Ce ticket était le seul fichier ajouté ; cette phrase est
> **historique** et périmée depuis le démarrage du 2026-12-05 23:51.
>
> **Cible** : GTNH 2.9.2, Forge 10.13.4.1614, Java 8, bytecode 52.
>
> **Base** : `master`, HEAD `34e5d3c`, arbre propre à la rédaction **[FAIT]** ; correctif A16
> commité en `65cdf6d` **[FAIT]** ; session LAN partielle A18 du 2026-12-05 **[FAIT]**.
>
> **Autorisation** : ce ticket **n'autorise rien**. Chaque étape qui lance un serveur ou un client,
> installe un jar, copie un monde, modifie `server.properties` ou `miyabicompanions.cfg`, ou lit
> l'instance Prism demande un accord explicite et borné (AGENTS §2, §8, §11). Un ticket relu ou
> validé ne vaut pas autorisation d'exécution.

---

## État d'exécution — 2026-12-06 03:48

| Étape | État | Preuve / limite |
|---|---|---|
| P1 — sonde + build | **FAIT** | `BUILD SUCCESSFUL` (1 min 11 s), jar `34e5d3c…-dirty`, SHA-256 `d80ddc43…`, bytecode 52 |
| P2 — jars client/serveur | **FAIT** | un seul `miyabi*` par dossier, même SHA ; ancien `2957fc39…` dans `server-t4-t6/backups/p4a-lan-01/` |
| P3 — politique `STAY` | **FAIT** | `S:ownerOfflinePolicy=STAY` ; sauvegarde `.orig` |
| P4 — monde neuf | **FAIT** | `level-name=world-p4a-lan`, monde généré (29 Mo), aucun `miyabi_companions.dat` |
| P5 — serveur + client | **FAIT** | serveur `Done (26.165s)!` à 23:51:29, port 25565 ; client chargé à 00:01:21 ; connexion 00:14:21, identité 00:15:01 ; deux profils vivants `a87f8c68…` et `b2fc4883…` ; GUI **2** à ≤16 blocs ; `OUT_OF_RANGE` et `COOLDOWN` **FAIT** ; M9 **FAIT** ; M8 **FAIT** (03:33–03:37, §8.4) ; `NOT_FOUND` **NON VÉRIFIÉ** (course perdue — limite de couverture, pas un blocker §9.2) ; pieds de page des six ordres capturés (02:43–02:44, §8.3) |
| M0/M1 — sonde | **FAIT** | M0 14/65 s puis 3/65 s ; M1 **118/67 s** après 32 blocs ; 50 lignes `[CHUNK]` (plafond) toutes `Server thread` |
| M2 — Follow (LAN-01) | **FAIT (fenêtre après clic, Ack client OK)** | `[INTENT] ORDER_FOLLOW` 00:37:30 ; `a87f8c68…` 111→106 ; 8/64 s, **0 attribuable** ; transition non couverte ; Ack total 1 |
| M3 — Stay (LAN-01) | **FAIT (Ack client OK)** | `[INTENT] ORDER_STAY` 00:40:47 ; position 106 inchangée ; 7/100 s, **0 attribuable** ; Ack total 2 |
| M4 — Come (LAN-01) | **FAIT (Ack client OK)** | `[INTENT] ORDER_COME` 00:50:18 ; `a87f8c68…` 105→116 ; 4/101 s, **0 attribuable** ; un seul clic ; Ack total 7 |
| M5 — Go home (LAN-01) | **FAIT (Ack client OK)** | `ORDER_GO_HOME` 00:52:19 ; 116→108, foyer lu **107** ; 7/102 s, **0 attribuable** ; Ack total 8 |
| M6 — Rest (LAN-01) | **FAIT (Ack client OK)** | `ORDER_REST` 00:54:45 ; position 108 fixe ; 6/135 s, **0 attribuable** ; pas d'anim assise (4a) ; Ack total 9 |
| M7 — Wander (LAN-01) | **FAIT (Ack client OK)** | `ORDER_WANDER` 00:57:08 ; 108,-8 → 105,5, 13,4 blocs de l'ancre ; 3/124 s, **0 attribuable** ; Ack total 10 |
| M8 — Go home loin (garde) | **FAIT (0 attribuable ; contrôle `(6,-1)`)** | `[INTENT] ORDER_GO_HOME` 03:35:43 (`260723`), `Ack OK` total 9 ; foyer-compagnon **174,7** blocs ; **0/94 s** dont **72 s après l'ordre** ; position `(279,87,11)` inchangée à 03:37:02 (79 s) ; contrôle à 03:37:26 : `[CHUNK] #1 (6,-1)` |
| P6 — journaux | **FAIT** | copies dans `server-t4-t6/backups/p4a-lan-01/logs/` : `server-fml-refus-old.log`, `client-fml-refus-m9.log`, `server-latest-stop-m9.log.gz`, `server-latest-m9-notfound.log`, `server-fml-apres-redemarrage.log`, `server-latest-m8.log`, `server-fml-m8.log`, `client-fml-m8.log` ; manifestes `PREUVES-REFUS-M9.md` et `PREUVES-M8.md` |
| Six ordres / refus / redémarrage | **6/6 côté serveur ; refus OUT_OF_RANGE et COOLDOWN FAIT ; M9 FAIT ; M8 FAIT ; NOT_FOUND NON VÉRIFIÉ ; P0.5/P0.10 FAIT (pieds de page capturés)** | six `[INTENT]` + six `Ack recu : OK` client + comportements ; six pieds de page littéraux capturés le 2026-12-06 02:43–02:44 (§8.3) ; pieds de page des refus fournis par le testeur ; M8 : 0/94 s et contrôle `(6,-1)` (§8.4) ; NOT_FOUND perdu (ligne GUI disparue avant clic) |

> **[FAIT]** **M1 est exécuté et concluant** : 118 `ChunkEvent.Load` en 67 s après 32 blocs, contre
> 14 puis 3 au repos (M0), et 50 lignes `[CHUNK]` visibles (plafond) toutes sur `Server thread`.
> Le premier essai M1 (4/30 s) est **invalide** : le joueur a confirmé ne pas avoir bougé. Le hook
> est donc prouvé ; les zéros de M2–M9 seront désormais interprétables.
>
> **[FAIT]** **GUI P0.3** : à ~32 blocs (après M1), `M` était vide — cohérent avec le chargement des
> entités ; à ≤16 blocs, `M` liste **exactement 2** compagnons. P0.3 est validé à portée, pas à 32.
>
> **[FAIT]** **M2 Follow** : `[NET-THREAD]` et `[INTENT] ORDER_FOLLOW` à 00:37:30 pour `a87f8c68…` ;
> le compagnon est passé de 111 à 106 (même chunk `(6,-1)`). Fenêtre 00:38:04–00:39:08 : 8/64 s,
> aucun chunk `(6,-1)` → **0 attribuable**. Limite : reset après le clic, transition non couverte ;
> `Ack recu : OK` client total **1** dans `fml-client-latest.log` ; l'acceptation est donc
> prouvée côté réseau, seule la capture du pied de page manque.
>
> **[FAIT]** **M3 Stay** : `[INTENT] ORDER_STAY` à 00:40:47 ; position `(106,63,-8)` inchangée ;
> 7/100 s, chunks `(0,8)`, `(7,-10)`, `(8,-10)`, `(1,8)`, aucun `(6,-1)` → **0 attribuable** ;
> `Ack recu : OK` client total **2**.
>
> **[FAIT]** **M4 Come, rejoué proprement** : téléport joueur 00:49:42, reset 00:49:54, **un seul**
> `ORDER_COME` à 00:50:18, status 00:51:35 → 4/101 s. `a87f8c68…` est passé de 105 à 116 (11 blocs),
> chunks `(8,-10)`, `(1,8)`, `(7,-10)` ; aucun `(6,-1)`/`(7,-1)` → **0 attribuable**. L'essai
> partiel de A5 (quatre `ORDER_COME` : 00:42:46, 00:43:12, 00:44:15, 00:44:31) reste historique
> et n'est plus la mesure de référence.
>
> **[FAIT]** **M5 Go home** : reset 00:51:53, `ORDER_GO_HOME` 00:52:19, status 00:53:36 → 7/102 s ;
> 116→108, foyer **107** (lu par `debug profile` à 01:02:58) ; aucun chunk du trajet →
> **0 attribuable**.
>
> **[FAIT]** **M6 Rest** : reset 00:53:44, `ORDER_REST` 00:54:45, status 00:55:59 → 6/135 s ;
> position 108 inchangée ; aucun chunk proche → **0 attribuable**. En 4a, Rest = Stay, sans anim.
>
> **[FAIT]** **M7 Wander** : reset 00:56:18, `ORDER_WANDER` 00:57:08, status 00:58:22 → 3/124 s ;
> 108,-8 → 105,5, soit 13,4 blocs de l'ancre (rayon 16) ; aucun chunk proche → **0 attribuable**.
> La fenêtre ne prouve pas l'absence de dérive au-delà de 124 s.

> **[FAIT]** Le serveur a été démarré après le passage à `STAY` ; la configuration est donc lue
au `preInit`. Le client et le serveur chargent la même version `34e5d3c-master+34e5d3c56d-dirty`.

> **[HYPOTHÈSE]** Le monde neuf ne contient aucun profil ; `debug profiles` répond `0 profil(s)`.

> **Lecture du document** : les sections de procédure (§1.3, §1.5, §2, etc.) sont rédigées au futur
> et décrivent le plan approuvé. En cas d'écart, c'est le tableau d'état ci-dessus qui fait foi.

---

## 0. Décision de périmètre à valider avant exécution

### 0.1 Ce qui est déjà acquis

- **[FAIT]** La preuve **solo** de 4a est close avec dérogations : 9 cas OK, dont 8 sur rapport
  utilisateur (`TEST_PROTOCOL_P4A_05.md` §9.4).
- **[FAIT]** En **LAN** (serveur dédié, mode hors-ligne), A18 a établi : identité serveur reçue par
  le client (`0x18`), GUI peuplée **sur rapport utilisateur**, deux ordres `FOLLOW` acceptés et
  acquittés (`0x14`), thread serveur (`[NET-THREAD] … "Server thread"`).
- **[FAIT]** Le critère `ROADMAP.md` « les six ordres fonctionnent en solo **et en LAN** » n'est
  **pas** couvert : seuls deux `FOLLOW` sont tracés en LAN (`RAPPORT.md` A18 §F).
- **[FAIT]** Le compteur de `ChunkEvent.Load` n'existe pas dans le build ; la preuve 4 de
  `TEST_PROTOCOL_P4A_05.md` §10.2.3 est **N/A faute d'instrumentation**.

### 0.2 Décision déjà prise : pas de second client

- **[DÉCISION]** Utilisateur, 2026-12-03 : pas de second poste ni de second compte. La preuve
  « six ordres à deux clients » reste **N/A par dérogation** (`TEST_PROTOCOL_P4A_05.md` §10.1).
- Ce ticket **ne rouvre pas** cette dérogation. Il ne promet ni `NOT_OWNER`, ni un test à deux
  joueurs simultanés.

### 0.3 Interprétation proposée de « LAN mono-client »

- **[PROPOSITION]** « Preuve LAN avec un seul client » = un client GTNH connecté à un **serveur
  dédié** (pas au serveur intégré du solo), via l'interface réseau de la machine (`172.16.3.14`
  ou `localhost`), avec **un seul joueur connecté**.
- Cela couvre : le chemin réseau réel, le handshake FML, les paquets `0x01`/`0x14`/`0x18`, le
  traitement sur le thread serveur, le redémarrage du serveur.
- Cela **ne couvre pas** : deux clients simultanés, `NOT_OWNER`, la latence ou les pertes d'un
  vrai réseau multi-machines, la campagne 4b.
- **[PROPOSITION]** Si l'utilisateur accepte cette interprétation, le volet « LAN » de 4a peut être
  considéré couvert pour le **chemin dédié mono-joueur** (six ordres, chunk avec sonde,
  redémarrage), sous réserve que les refus restent partiels ; le volet « deux clients » reste
  dérogé. Sans cet accord, le ticket reste une preuve **partielle** et ne clôt pas 4a.

### 0.4 Objectif du ticket

Compléter les manques d'A18, dans cet ordre :

1. instrumenter et mesurer `ChunkEvent.Load` (aucun chunk chargé par un ordre ou une tâche) ;
2. jouer les **six ordres** depuis la GUI, avec texte exact du pied de page, acquittement, thread
   et comportement observable ;
3. exercer les **refus atteignables avec un seul client** et documenter les autres ;
4. faire un **redémarrage du serveur pendant une tâche** et vérifier absence de doublon/perte ;
5. consigner les preuves dans une fiche unique, avec critères de sortie explicites.

---

## 1. Prérequis

### 1.1 Autorisations à demander séparément

| Étape | Autorisation nécessaire | Si refusée |
|---|---|---|
| P1 | Appliquer la sonde temporaire (`ChunkLoadProbe` + commande `debug chunks`) et construire un jar de test | Critère chunk **N/A** ; le reste du ticket peut être exécuté, verdict **PARTIEL** |
| P2 | Remplacer le jar dans `GTNH P4A-05/.minecraft/mods/` et `server-t4-t6/server/mods/` | Ticket non exécutable ; arrêt |
| P3 | Modifier `server-t4-t6/server/config/miyabicompanions.cfg` (`STAY`) uniquement | Redémarrage non concluant ; arrêt de la partie redémarrage |
| P4 | Créer un monde **neuf** `world-p4a-lan` (premier démarrage) et changer `level-name` | Run réduit sur `world-p3-10`, avec anciens profils relevés/exclus ; P0.3 ne peut pas exiger « exactement deux » ; verdict **PARTIEL** |
| P5 | Démarrer le serveur et le client, se connecter | Aucune preuve en jeu ; arrêt |
| P6 | Lire les journaux de l'instance Prism et du serveur | Preuves limitées aux captures utilisateur ; verdict **PARTIEL** |

- **[FAIT]** L'EULA du serveur est déjà `eula=true` (acceptée par l'utilisateur le 2026-11-29) ;
  **ne pas la modifier**.
- **Interdits** : modifier le pack GTNH, ajouter une dépendance, committer, pousser, `fetch`,
  toucher à l'instance de jeu principale.

### 1.2 État du dépôt et des jars

Commandes de contrôle, **avant** toute copie :

```bash
git branch --show-current
git log -1 --oneline
git status --short
```

Attendu à la rédaction **[FAIT]** :

- branche `master` ;
- HEAD `34e5d3c` ;
- arbre propre ;
- aucun `fetch` : l'état du distant est **[INCONNU]**.

Jar de référence déjà prouvé en LAN (A16/A17) **[FAIT]** :

| Champ | Valeur |
|---|---|
| Fichier | `miyabicompanions-7fdba1b-master+7fdba1ba40-dirty.jar` |
| Taille | 197 950 octets |
| SHA-256 | `2957fc3907d0be9044ba69fa6c45951db3ebb7d1df309c31dfe3c544c25587e5` |
| Bytecode | 52 |
| Installé | serveur : `server-t4-t6/server/mods/` (SHA vérifié le 2026-12-05) ; client : `GTNH P4A-05` (A17) |

Jar propre du commit A16, disponible dans `build/libs/` **[FAIT]** :

| Fichier | Taille | SHA-256 |
|---|---|---|
| `miyabicompanions-65cdf6d.jar` | 197 888 o | `8b9d740c45278667375e6a475f2d73f50ccc3a97c0264f753e9da51205ae0e20` |

> **[FAIT]** `build/libs/` contient plusieurs jars, dont des `-dev.jar` (noms MCP, pour `runClient`)
> et des `-sources.jar`. **Ne jamais installer un `-dev.jar`.** Choisir par SHA, pas par nom.

### 1.3 Serveur dédié

| Élément | Valeur attendue | Preuve |
|---|---|---|
| Dossier | `server-t4-t6/server` | **[FAIT]** |
| Pack | GTNH 2.9.2, Forge 10.13.4.1614, Java 8 (Temurin 8.0.512) | `server-t4-t6/README.md` **[FAIT]** |
| `online-mode` | `false` | `server.properties` **[FAIT]** |
| `level-name` | `world-p4a-lan` (appliqué ; `world-p3-10` à la rédaction) | `server.properties` **[FAIT]** |
| `view-distance` | `8` | **[FAIT]** |
| `server-port` | `25565` | **[FAIT]** |
| `op-permission-level` | `2` | **[FAIT]** |
| OP | `Dreeper160`, UUID `b7944779-8098-3f12-b544-82a1b32a256c`, niveau 2 | `ops.json` **[FAIT]** |
| EULA | `eula=true` | `eula.txt` **[FAIT]** |
| Jar Miyabi | un seul `miyabi*`, même SHA que le client | **[FAIT]** : probe `34e5d3c…`, SHA `d80ddc43…` des deux côtés |
| État à la rédaction | **arrêté** : aucun `java`, aucun port 25565 en écoute | `tasklist`, `netstat` **[FAIT]** |
| Configuration Miyabi | `S:ownerOfflinePolicy=STAY` (appliqué ; `GO_HOME` à la rédaction) | `config/miyabicompanions.cfg` **[FAIT]** |

**Changement de politique pour ce ticket** :

- **[FAIT]** `S:ownerOfflinePolicy=STAY` appliqué **avant** le démarrage du serveur, puis serveur
  redémarré. La configuration est lue au `preInit` ; aucune commande ne la recharge. Sauvegarde
  dans `server-t4-t6/backups/p4a-lan-01/`.
- **Pourquoi** : au redémarrage en cours de tâche, la déconnexion du joueur déclenche la politique
  hors-ligne. Avec `GO_HOME`, le compagnon peut être rangé ou déplacé, ce qui **confond** l'observation
  « la tâche ne reprend pas ». Avec `STAY`, il reste en place **[FAIT]** — `OwnerOfflinePolicy`.
- **Après la campagne** : remettre la valeur d'origine (`GO_HOME`) et redémarrer, ou documenter la
  valeur laissée. Ne pas laisser une modification de configuration non consignée.

**Monde** :

- **[FAIT]** `level-name=world-p4a-lan` appliqué dans `server.properties` et monde **généré** au
  premier démarrage. `world-p3-10` n'a pas été copié. Sauvegarde de `server.properties` dans
  `server-t4-t6/backups/p4a-lan-01/`.
- **Pourquoi** : `world-p3-10` contient 63 profils (A18), dont 3 `NONE` et 5 `UNLOAD`. Une copie
  peut charger d'anciens compagnons autour du spawn, les faire apparaître dans la GUI ou
  `debug nearby`, et lancer des intentions autonomes pendant les fenêtres M0/M2–M9. Un monde neuf
  part de **zéro profil** : la baseline et les deux compagnons sont identifiables sans ambiguïté.
- **Après la campagne** : remettre `level-name=world-p3-10` ; conserver `world-p4a-lan` comme
  pièce de preuve (ne pas supprimer sans accord).
- **Si P4 est refusée** : utiliser `world-p3-10`, **relever** les anciens profils et entités, et
  vérifier qu'ils ne contaminent ni la GUI ni les mesures. P0.3 n'exige alors pas « exactement
  deux » : il exige que les deux nouveaux compagnons soient listés et que les anciens soient
  consignés. Si un ancien compagnon est chargé près du spawn et interfère, arrêter la partie
  GUI/chunk et marquer **PARTIEL** (monde non isolé).
- **Ne jamais** rouvrir un monde créé en mode en ligne en mode hors-ligne, ou l'inverse : les UUID
  propriétaires changent et les profils deviennent orphelins.

**Lancement** (action utilisateur ou agent autorisé, dans `server-t4-t6/server`) :

```bash
java -Xms6G -Xmx6G -XX:+UseStringDeduplication -XX:+UseCompressedOops \
     -XX:+UseCodeCacheFlushing -Dfml.readTimeout=180 -Duser.language=en \
     -jar forge-1.7.10-10.13.4.1614-1.7.10-universal.jar nogui
```

- Attendre `Done (…s)!` avant de connecter le client. Un monde **neuf** GTNH/RWG2 peut prendre
  plus longtemps qu'un monde existant (le délai de 45 s d'A17 ne s'applique pas) ; attendre la fin
  de la génération, pas seulement l'ouverture du port.
- Le serveur écoute sur `0.0.0.0:25565` ; autoriser `java.exe` sur le **réseau privé** uniquement.
- Console : les commandes sont exécutées à la réception d'un **CR** ; un envoi terminé par LF
  s'accumule (A12). Pour arrêter : `stop` + CR.

### 1.4 Client

| Élément | Valeur attendue |
|---|---|
| Instance Prism | `GTNH P4A-05` — copie de test, **jamais** l'instance de jeu principale |
| Pack | GTNH 2.9.2, Java 8 |
| Jar | un seul `miyabi*`, **même SHA** que le serveur |
| Connexion | `172.16.3.14:25565` (vérifier l'IPv4 avec `ipconfig`) ; repli `localhost:25565` si pare-feu |
| Joueur | `Dreeper160` (mode hors-ligne côté serveur : UUID `b7944779-…`) |
| Langue | à noter (`en_US` attendu ; les libellés `fr_FR` sont fournis) |
| GUI scale | à noter ; `2` est la valeur de `TEST_PROTOCOL_P4A_05.md` §9.1 (`options.txt`), pas une mesure d'A18 |
| Touche | `M` par défaut ; remapper si GTNH l'occupe et **noter la touche** |
| OP | `/miyabi` doit répondre (niveau 2) ; sinon `op Dreeper160` en console |

**Contrôles jar, côté client** (à exécuter par l'utilisateur ou avec autorisation de lire
l'instance) :

```bash
ls "$APPDATA/PrismLauncher/instances/GTNH P4A-05/.minecraft/mods" | grep -ci miyabi   # attendu : 1
sha256sum "$APPDATA/PrismLauncher/instances/GTNH P4A-05/.minecraft/mods/"miyabi*.jar
```

- Le nom du fichier et la chaîne de version sont **identiques d'un build à l'autre** : seul le
  SHA-256 prouve le bon jar.
- Si le SHA diffère du serveur : **ne pas se connecter** ; FML refuse deux versions différentes,
  et un client ancien ne connaît pas `0x18` (A13/A16).

### 1.5 Préparer la session

1. Serveur démarré, `Done (…s)!`, port 25565 en écoute.
2. Client connecté ; ne pas conclure sur une GUI vide avant l'identité.
3. Créer **deux** compagnons : `/miyabi spawn` deux fois, à des positions différentes.
4. **Attendre l'identité** (voir §3.1) — jusqu'à **60 s** à la première connexion — puis vérifier
   que la GUI (`M`) liste **exactement les deux compagnons créés** (monde neuf) ; en repli P4,
   vérifier qu'ils sont listés et relever les anciens. Si elle est vide après 60 s, consigner
   **ÉCHEC identité/GUI** et arrêter (ne pas contourner).
5. Relever pour chacun : UUID de profil, `entityId`, position, foyer, distance au joueur.
6. Relever la baseline :

```text
/miyabi debug profiles
/miyabi debug nearby 32
/miyabi debug stats
```

- **[FAIT]** `debug nearby` est réservé à un joueur ; depuis la console, il répond
  « commande réservée à un joueur ».
- **[FAIT]** `debug profile` et `debug lifecycle` sont en lecture seule.
- Ne pas réutiliser un profil `ADMIN` ou `DEATH` : la politique hors-ligne ignore les états
  terminaux. Invoquer de **nouveaux** compagnons.

### 1.6 Preuves à conserver

- serveur : `server-t4-t6/server/logs/latest.log` (copie datée, jamais modifiée) ;
- client : `GTNH P4A-05/.minecraft/logs/latest.log` (copie datée) ;
- captures d'écran : GUI avec le pied de page exact pour chaque ordre et chaque refus ;
- sorties de `/miyabi debug …` (texte exact, horodatage) ;
- SHA-256 des deux jars installés, taille, bytecode ;
- UUIDs, `entityId`, coordonnées, nombre de profils/revendications avant et après.

---

## 2. Compteur `ChunkEvent.Load` — instrumentation temporaire

### 2.1 Pourquoi une sonde est indispensable

- **[FAIT]** Aucun compteur de `ChunkEvent.Load` n'est exposé dans le build ; `/miyabi debug perf`
  n'existe pas en 4a.
- **[FAIT]** `F3` ne peut pas prouver le critère : la ligne `C: a/b` vaut
  `renderersBeingRendered/renderersLoaded` (`RenderGlobal.getDebugInfoRenders`) et ne compte que
  les renderers du **client**. Un chunk chargé par une tâche au-delà de la distance de rendu n'y
  apparaît pas ; une valeur stable alors que le joueur ne bouge pas ne prouve rien.
- **[FAIT]** `CompanionLifecycleHandler.onChunkLoad` reçoit déjà `ChunkEvent.Load` côté serveur et
  le transmet à `CompanionLifecycle.onChunkLoad` (qui ne fait qu'inscrire les profils `UNLOAD`).
  C'est le point d'observation naturel.

### 2.2 Patch proposé — temporaire, non commité

> **[FAIT]** Ce patch a été appliqué **temporairement** le 2026-12-05 après l'accord P1, construit
> et installé des deux côtés. Il n'est **pas commité** et ne doit **jamais** rester dans un jar de
> jeu après la campagne. Voir l'« État d'exécution » en tête de ticket et la sauvegarde
> `server-t4-t6/backups/p4a-lan-01/`.

#### 2.2.1 Nouveau fichier `src/main/java/com/miyabi/companions/lifecycle/ChunkLoadProbe.java`

```java
package com.miyabi.companions.lifecycle;

import java.util.concurrent.atomic.AtomicLong;

import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import com.miyabi.companions.MiyabiCompanions;

/**
 * Sonde temporaire de la preuve 4a : compte les ChunkEvent.Load côté serveur.
 *
 * <p>
 * À retirer après la campagne. Le compteur est global (toutes dimensions) ; les premières
 * occurrences sont journalisées avec leurs coordonnées pour permettre l'attribution.
 * </p>
 */
public final class ChunkLoadProbe {

    /** Plafond de journalisation : le compteur continue, le journal ne noie pas la session. */
    private static final int MAX_LOG_LINES = 50;

    private static final AtomicLong COUNT = new AtomicLong();
    private static final AtomicLong RESET_AT = new AtomicLong();
    private static volatile boolean enabled;

    private ChunkLoadProbe() {
        // Classe utilitaire : pas d'instance.
    }

    /** Remet le compteur à zéro et active la mesure. */
    public static void reset() {
        COUNT.set(0L);
        RESET_AT.set(System.currentTimeMillis());
        enabled = true;
    }

    /** Désactive la mesure sans remettre le compteur à zéro. */
    public static void disable() {
        enabled = false;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static long count() {
        return COUNT.get();
    }

    public static long elapsedMillis() {
        long at = RESET_AT.get();
        return at == 0L ? 0L : System.currentTimeMillis() - at;
    }

    /** Appelé pour chaque ChunkEvent.Load serveur, avant le traitement du cycle de vie. */
    public static void record(World world, Chunk chunk) {
        if (!enabled || world == null || chunk == null || world.isRemote) {
            return;
        }
        long total = COUNT.incrementAndGet();
        if (total <= MAX_LOG_LINES) {
            int dim = world.provider == null ? Integer.MIN_VALUE : world.provider.dimensionId;
            MiyabiCompanions.LOG.info(
                "[CHUNK] load #" + total + " dim " + dim + " chunk (" + chunk.xPosition + ","
                    + chunk.zPosition + ") thread \"" + Thread.currentThread().getName() + "\"");
        }
    }
}
```

#### 2.2.2 Hook dans `CompanionLifecycleHandler.onChunkLoad`

Remplacer le début de la méthode (le reste est inchangé) :

```java
    @SubscribeEvent
    public void onChunkLoad(ChunkEvent.Load event) {
        if (event == null || event.world == null || event.world.isRemote) {
            return;
        }
        ChunkLoadProbe.record(event.world, event.getChunk());
        Chunk chunk = event.getChunk();
        lifecycle.onChunkLoad(event.world, chunk);
    }
```

- Le `record` est **avant** `lifecycle.onChunkLoad` : le compteur ne dépend pas de l'état des
  données ni du type de profil.
- `ChunkLoadProbe` est dans le même package `lifecycle` : aucun import supplémentaire dans
  `CompanionLifecycleHandler`.

#### 2.2.3 Commande de mesure dans `CommandMiyabi`

Ajouter la constante près des autres sous-commandes :

```java
    /** Compteur temporaire de ChunkEvent.Load (preuve 4a). */
    private static final String SUB_CHUNKS = "chunks";
```

Dans `debug(ICommandSender, String[])`, ajouter la branche avant le `else` final :

```java
        } else if (SUB_CHUNKS.equalsIgnoreCase(args[1])) {
            debugChunks(sender, args);
        } else {
```

Ajouter la méthode (par exemple après `debugSimulate`) :

```java
    /**
     * {@code /miyabi debug chunks [status|reset|off]} : compteur temporaire de la preuve 4a.
     *
     * <p>
     * {@code reset} remet le compteur à zéro et active la mesure ; {@code status} affiche le
     * total et la durée de la fenêtre ; {@code off} désactive la journalisation sans perdre le
     * total. Commande de diagnostic, lecture seule pour le monde.
     * </p>
     */
    private void debugChunks(ICommandSender sender, String[] args) {
        String action = args.length >= 3 ? args[2].toLowerCase(Locale.ROOT) : "status";
        if ("reset".equals(action)) {
            ChunkLoadProbe.reset();
            send(sender, "Miyabi Companions : compteur ChunkEvent.Load remis a zero.");
            return;
        }
        if ("off".equals(action)) {
            ChunkLoadProbe.disable();
            send(
                sender,
                "Miyabi Companions : compteur ChunkEvent.Load desactive ; total "
                    + ChunkLoadProbe.count()
                    + ".");
            return;
        }
        send(
            sender,
            "Miyabi Companions : ChunkEvent.Load = " + ChunkLoadProbe.count()
                + " | fenetre "
                + (ChunkLoadProbe.elapsedMillis() / 1000L)
                + " s | actif "
                + (ChunkLoadProbe.isEnabled() ? "oui" : "non"));
    }
```

Ajouter l'import :

```java
import com.miyabi.companions.lifecycle.ChunkLoadProbe;
```

Mettre à jour l'usage :

```java
        return "/miyabi <spawn [joueur] | despawn [rayon] | order <ordre> [uuid] | debug "
            + "<profile|profiles|owner|nearby|stats|scan|lifecycle|despawn|needs|event|simulate|chunks> ...>";
```

Et la complétion :

```java
                    SUB_EVENT,
                    SUB_SIMULATE,
                    SUB_CHUNKS);
```

```java
            if (SUB_CHUNKS.equalsIgnoreCase(args[1])) {
                return getListOfStringsMatchingLastWord(args, "status", "reset", "off");
            }
```

> **[FAIT]** `CommandMiyabi` importe déjà `java.util.Locale` et utilise `Locale.ROOT` ; aucune
> autre dépendance n'est ajoutée.

### 2.3 Construire et installer le jar de sonde

```bash
./gradlew spotlessApply build --offline
JAR=$(ls -t build/libs/miyabicompanions-*.jar | grep -v -e '-dev\.jar$' -e '-sources\.jar$' | head -1)
echo "$JAR"
ls -l "$JAR"
sha256sum "$JAR"
unzip -p "$JAR" com/miyabi/companions/lifecycle/ChunkLoadProbe.class > /tmp/ChunkLoadProbe.class
javap -verbose /tmp/ChunkLoadProbe.class | grep major      # attendu : 52
```

- **[FAIT]** `build` exécute `spotlessJavaCheck` ; si le formatage échoue, corriger **uniquement**
  le formatage, pas la logique.
- **[FAIT]** Exécuté le 2026-12-05 : `BUILD SUCCESSFUL` en 1 min 11 s, `test` et `checkstyle`
  compris ; jar `miyabicompanions-34e5d3c-master+34e5d3c56d-dirty.jar`, 200 041 octets, SHA-256
  `d80ddc4368e32ed329ca513d113fb7ff277864e09447e40513f47572010172f9`, `ChunkLoadProbe.class` en
  bytecode 52.
- Le jar est `-dirty` (fichiers modifiés/non suivis) ; c'est normal. **Consigner son SHA.**
- Installer **le même** jar des deux côtés, après retrait de l'ancien :
  - `GTNH P4A-05/.minecraft/mods/` ;
  - `server-t4-t6/server/mods/`.
- Vérifier après copie : **un seul** `miyabi*` par dossier, taille et SHA identiques.
- Le client n'exécute pas la commande `debug chunks` (elle est côté serveur), mais il doit charger
  la même version pour le handshake FML.

**Retrait après la campagne** :

1. Revenir aux trois fichiers d'origine (supprimer `ChunkLoadProbe.java`, retirer le hook, la
   constante, la branche, la méthode, l'usage, la complétion et l'import) ;
2. `./gradlew spotlessApply build --offline` ;
3. réinstaller le jar A16 prouvé (`2957fc39…`) ou le jar propre `65cdf6d` (`8b9d740c…`) des deux
   côtés ;
4. vérifier SHA et bytecode ;
5. ne **pas** committer la sonde.

### 2.4 Contrôles et fenêtres de mesure

> **Définition — stationnaire** : aucune touche de déplacement, aucune chute, aucun tp. Ouvrir la
> GUI, tourner la tête ou taper une commande ne charge pas de chunk côté serveur. Le joueur doit
> rester dans la même position pendant toute la fenêtre.

| Fenêtre | Préparation | Action | Durée | Attendu | Rôle |
|---|---|---|---|---|---|
| **M0** | connexion stable, identité reçue, **30 s** sans bouger | `debug chunks reset`, puis attendre | 60 s | **baseline mesurée** (pas nécessairement 0) | baseline : bruit de fond, à comparer |
| **M1** | M0 mesurée | `debug chunks reset`, marcher 32 blocs, s'arrêter | ~10 s | **> 0** | contrôle négatif : la sonde voit bien les chargements |
| **M2** | compagnon à **7–20** blocs | reset, clic `Follow`, rester immobile | 60 s | **0 attribuable** | `FOLLOW` |
| **M3** | compagnon immobile | reset, clic `Stay`, rester immobile | 60 s | **0 attribuable** | `STAY` |
| **M4** | compagnon à 10–30 blocs | reset, clic `Come`, rester immobile | 60 s | **0 attribuable** | `COME` |
| **M5** | foyer proche (≈ 20 blocs), compagnon près du joueur | reset, clic `Go home`, rester immobile | 60 s | **0 attribuable** | `GO_HOME` proche |
| **M6** | compagnon immobile | reset, clic `Rest`, rester immobile | 60 s | **0 attribuable** | `REST` |
| **M7** | compagnon immobile | reset, clic `Wander`, rester immobile | 60 s | **0 attribuable** | `WANDER` |
| **M8** | foyer à ≥ 140 blocs, compagnon à ≤ 48 du joueur | reset, clic `Go home`, rester immobile | 60 s | **0 attribuable** | garde `blockExists` : cible non chargée, pas de navigation |
| **M9** | après redémarrage, aucun ordre actif, joueur immobile | reset, attendre | 60 s | **0 attribuable** | aucune tâche ne reprend |

**Mise en place de M8** : partir d'un compagnon à **≤ 48 blocs** (revenir vers lui après le test
`OUT_OF_RANGE`), puis avancer par étapes de **30–40 blocs**. Après chaque étape, attendre que
le compagnon soit revenu à **≤ 48 blocs** avant de continuer : `EntityAIFollowGuardian` s'arrête
au-delà de 48, et un compagnon laissé derrière se décharge. Si le compagnon reste à > 48 blocs
ou se décharge, M8 est **N/A** ; ne pas forcer le déplacement. Critère final : **foyer-compagnon
≥ 140 blocs** (à x≈280, le compagnon doit être à x≥247), **joueur-compagnon ≤ 48** (viser ≤ 16),
et `Miyabi Companion #59` **visible et sélectionné** dans `M` avant le clic.

> **[FAIT] (2026-12-06 03:05)** — `level.dat` donne le spawn `(288,64,-156)` ; le foyer
> `(107,63,-8)` est à ≈234 blocs, donc **hors** de la zone ±128 blocs que
> `ChunkProviderServer.unloadChunksIfNotNearSpawn` maintient chargée en 1.7.10. Le chunk du
> foyer `(6,-1)` peut donc se décharger ; `view-distance=8` et la portée d'ordre de 48 blocs
> imposent de **s'éloigner vers l'est** jusqu'à ≈`x=280` (le joueur est à ≈x=125, le foyer à
> x=107 ; le foyer sera à ≈173 blocs du compagnon). Aucun ticket Forge **persisté** ne retient
> `(6,-1)` : `world-p4a-lan/forcedchunks.dat` (22 octets) contient une `TicketList` vide ; un
> éventuel ticket en mémoire n'est pas couvert par ce fichier, le contrôle tranche.
>
> **[PROPOSITION] — contrôle du déchargement effectif** : au point éloigné, rester **immobile
> 60 s** (stabilisation), relever `debug profile`/`debug lifecycle`, puis consigner le `status`
> M8 **avant** tout reset de contrôle. Après la fenêtre M8, exécuter `debug chunks reset`, puis
> téléporter le joueur au foyer et lire `[CHUNK]`. Un `load ... chunk (6,-1)` **après** la
> fenêtre prouve que le chunk était déchargé **au moment du contrôle** ; combiné au `0` de la
> fenêtre, à l'absence de déplacement du compagnon vers le foyer et à la stabilisation de 60 s,
> il rend le `0` interprétable. Il ne prouve pas à lui seul l'état pendant toute la fenêtre.
> Son absence peut signifier que le foyer était déjà chargé (le `0` de M8 est alors un faux
> positif) **ou** que le contrôle a échoué (téléport refusé, plafond de 50 lignes atteint) : dans
> les deux cas, M8 est **NON VÉRIFIÉ**, pas OK. Le chargement de contrôle est hors fenêtre et ne
> compte pas dans M8 ; vérifier `(6,-1)` dans les 50 premières lignes (plafond de la sonde).

**Séquence M8 (une fois le point éloigné atteint)** :

1. Rester immobile 60 s ; `debug profile`/`debug lifecycle` ; vérifier foyer-compagnon ≥140,
   joueur-compagnon ≤16 (≤48 max), `#59` visible et sélectionné.
2. `debug chunks reset` ; noter l'heure.
3. Un seul clic `Go home` ; ne plus bouger pendant 60 s.
4. `debug chunks status` ; noter le total et les lignes `[CHUNK]` **avant tout reset de contrôle**.
5. `debug profile` : vérifier que `b2fc` n'a pas bougé vers le foyer.
6. `debug chunks reset` (contrôle) ; téléporter le joueur au foyer ; lire `[CHUNK]` ; chercher
   `(6,-1)` dans les 50 premières lignes.
7. `(6,-1)` présent → M8 valide avec la réserve « état prouvé au contrôle » ; absent →
   **NON VÉRIFIÉ**.

> **[FAIT] Exécuté le 2026-12-06 03:33–03:37** : foyer-compagnon **174,7** blocs (horizontal
> 173,0), `ORDER_GO_HOME` à 03:35:43, **0/94 s** dont **72 s après l'ordre**, position
> `(279,87,11)` inchangée à 03:37:02, puis contrôle à 03:37:26 avec `[CHUNK] #1 (6,-1)`.
> Résultats §8.4 ; copies et limites `server-t4-t6/backups/p4a-lan-01/logs/PREUVES-M8.md`.

Commandes :

```text
/miyabi debug chunks reset
/miyabi debug chunks status
/miyabi debug chunks off
```

- **M0** : mesurer un **taux de base**, pas exiger zéro. Si le total est > 0, lire les lignes
  `[CHUNK]` (dimension, chunk, thread). Si le bruit est stable et non attribuable aux compagnons,
  il sert de référence : une fenêtre est acceptable si elle n'ajoute aucun `[CHUNK]` attribuable.
  Si le bruit est instable (variation forte entre deux M0), la mesure est **PARTIEL**.
- **M1** : si le total reste 0 après 32 blocs, la sonde est cassée (mauvais hook, jar non chargé,
  événement non émis) : **arrêter**, ne pas conclure.
- **M2–M9** : un total > 0 n'est pas automatiquement un défaut du mod ; il faut attribuer les
  chunks journalisés. Si un chunk est sur le chemin de la tâche et qu'aucun autre chargement
  n'explique sa présence, c'est un **ÉCHEC du critère 4a** (le code doit être corrigé dans une
  intervention autorisée, pas contourné).
- **M8** : `EntityAIGoToPoint.navigate` vérifie
  `worldObj.blockExists(targetX, targetY, targetZ)` avant `tryMoveToXYZ` ; si le foyer est non
  chargé, il efface le chemin et **ne lit aucun bloc**. M8 vérifie donc ce garde, pas un A* qui
  chargerait des chunks. Attendu : aucun `[CHUNK]` attribuable ; si un chunk est journalisé,
  conserver ses coordonnées et le thread.
- **M9** : après le redémarrage, aucun ordre ne doit tourner. Un `[CHUNK]` attribuable à une tâche
  fantôme est un **ÉCHEC** ; un bruit de fond identique à M0 ne l'est pas. Une intention autonome
  peut encore tourner : elle est une tâche, donc son chunk éventuel est attribuable.

**Stabilité de M0** : si M0 > 0, refaire une seconde fenêtre M0 de 60 s. La baseline est stable
si les deux totaux restent du même ordre de grandeur et si les lignes `[CHUNK]` désignent les
mêmes chunks (ou aucun chunk proche des compagnons). Sinon elle est **instable** : volet chunk
**PARTIEL**, pas de conclusion « 0 » sur M2–M9.

**Attribution d'un `[CHUNK]`** : un chargement est attribuable à un ordre/tâche si ses coordonnées
sont dans la zone de la cible ou du chemin (compagnon, foyer, gardien), s'il tombe dans la fenêtre
de la tâche, et si aucun déplacement du joueur, autre joueur ou autre mod ne l'explique. En cas de
doute, marquer **NON VÉRIFIÉ/PARTIEL** ; ne pas le compter comme 0.

### 2.5 Limites de la sonde

- **[HYPOTHÈSE]** `ChunkEvent.Load` est émis par Forge pour tout chargement effectif de chunk côté
  serveur, y compris ceux provoqués par une lecture de bloc au-delà de la zone chargée. Le contrôle
  M1 valide la sonde pour les chargements liés au joueur, **pas** pour tous les chemins internes de
  Forge.
- Le compteur est **global** (toutes dimensions, tous joueurs) ; avec un seul joueur, l'attribution
  est plus simple, mais la ligne `[CHUNK]` doit être lue.
- Il ne mesure pas les lectures de blocs qui n'entraînent **aucun** chargement (chunk déjà chargé) ;
  c'est conforme au critère : on cherche les chargements, pas les lectures.
- Il ne remplace pas une mesure de performance ; il ne prouve pas l'absence de coût.

---

## 3. Preuves réseau, identité et thread

### 3.1 Identité

- **[FAIT]** Le serveur envoie `MessageOwnerIdentity` (`0x18`) à la connexion
  (`CompanionLifecycleHandler.onPlayerLoggedIn` → `CompanionNetwork.sendOwnerIdentity`).
- **[FAIT]** Lignes attendues, en **INFO** :
  - serveur : `[NET] Identite envoyee a Dreeper160 : b7944779-8098-3f12-b544-82a1b32a256c` ;
  - client : `[NET] Identite du proprietaire recue du serveur : b7944779-8098-3f12-b544-82a1b32a256c`.
- **[FAIT]** A18 a observé **24 s** entre l'envoi et la réception à la première connexion, puis
  **1 s** à la reconnexion. **[HYPOTHÈSE]** charge du thread client ; non instrumenté.
- **Procédure** : noter les deux horodatages ; attendre jusqu'à **60 s** ; vérifier que les UUID
  sont identiques et valent celui du profil hors-ligne. Ne pas déclarer un échec avant 60 s.
- Si la GUI est vide alors que les lignes d'identité existent : le filtre de la GUI ou le
  rafraîchissement est en cause ; consigner, ne pas contourner.

### 3.2 Thread serveur

- **[FAIT]** `MessageCompanionCommand.Handler.onMessage` journalise :
  `[NET-THREAD] CompanionCommand de <joueur> recu sur le thread "<nom>"`.
- Attendu : `"Server thread"`, jamais `"Netty …"`.
- Chaque clic **GUI** produit un paquet : compter **un** `[NET-THREAD]` par ordre GUI.
- `/miyabi order` passe par la commande, **pas** par le paquet : il ne produit **aucun**
  `[NET-THREAD]` ; ne pas l'attendre.

### 3.3 Acquittements

- **[FAIT]** Le serveur acquitte chaque ordre reçu (`MessageAck` `0x14`) ; le client journalise
  `[NET] Ack recu : <CODE> pour <uuid> (total N)`.
- Attendu pour un ordre accepté : `Ack recu : OK` ; pour un refus : le code correspondant.
- Le pied de page affiche la réponse : `Server reply: <Ordre> — <motif>` (en_US) ou
  `Réponse du serveur : <Ordre> — <motif>` (fr_FR).
- **[FAIT]** La ligne d'attente `Order sent: … (waiting for the server)` ne dure qu'environ un tick
  sur un serveur local ; **ne pas la voir n'est pas un échec**. Consigner « vue » ou « non vue ».

---

## 4. Matrice des six ordres

> **Précondition commune** : serveur dédié, un client, identité reçue, deux compagnons ; **sonde
> active si P1 autorisée**, sinon les clauses `[CHUNK]` sont **N/A**. Chaque ligne est jouée
> **depuis la GUI** (touche `M`) ; au moins un ordre est rejoué via `/miyabi order <ordre>` pour la
> parité. **Espacer les six ordres d'au moins 2 s** pour ne pas déclencher `COOLDOWN`
> (20 ticks = 1 s). Le pied de page est capturé en entier.

| ID | Ordre | Préparation | Réponse attendue (en_US) | Journal attendu | Comportement attendu | Fenêtre |
|---|---|---|---|---|---|---|
| LAN-01 | `Follow` | se placer à **7–20** blocs | `Server reply: Follow — accepted` | `[NET-THREAD] … "Server thread"` ; `[INTENT] ORDER_FOLLOW installe a <tick> (profil <uuid>)` ; `Ack recu : OK` | s'approche et s'arrête à ≈ 3 blocs, vitesse de marche, sans saccade | M2 |
| LAN-02 | `Stay` | compagnon immobile | `Server reply: Stay — accepted` | idem avec `ORDER_STAY` | ne bouge plus ; après la fenêtre, s'éloigner de 20 blocs : il reste | M3 |
| LAN-03 | `Come` | distance déjà ~20 blocs après LAN-02 ; rester dans 10–30 | `Server reply: Come — accepted` | idem avec `ORDER_COME` | vient jusqu'à ≈ 2 blocs, puis s'arrête | M4 |
| LAN-04 | `Go home` | foyer enregistré, compagnon à ≈ 20 blocs du foyer | `Server reply: Go home — accepted` | idem avec `ORDER_GO_HOME` | rejoint le foyer (arrivée ≈ 2 blocs) et s'arrête ; sans foyer : accepté mais **aucune tâche** (limite connue) | M5 |
| LAN-05 | `Rest` | compagnon immobile | `Server reply: Rest — accepted` | idem avec `ORDER_REST` | **reste immobile** ; en 4a, `REST` est mappé sur `STAY` : **aucune animation assise/couchée attendue** (`BehaviorAction.forIntent`) | M6 |
| LAN-06 | `Wander` | terrain dégagé, compagnon immobile | `Server reply: Wander — accepted` | idem avec `ORDER_WANDER` | se déplace autour de son ancre, dans un rayon de **16 blocs**, sans dérive | M7 |

### 4.1 Détail des fiches

#### LAN-01 — `Follow`

1. Se placer à **7–20** blocs du compagnon (`EntityAIFollowGuardian` ne démarre qu'au-delà de
   6 blocs).
2. Ouvrir `M`, sélectionner la ligne, cliquer `Follow`.
3. Attendre la réponse ; capturer le pied de page.
4. Vérifier le déplacement : il s'approche et s'arrête à ≈ 3 blocs ; ne pas marcher pendant la
   fenêtre M2.
5. Relever : `[NET-THREAD]`, `[INTENT] ORDER_FOLLOW`, `Ack recu : OK`, et aucun `[CHUNK]`
   attribuable dans `debug chunks status`.
6. **Échec typique** : déplacement à ≈ 21 blocs/s (ancien défaut de vitesse) → consigner, ne pas
   corriger dans ce ticket.

#### LAN-02 — `Stay`

1. Compagnon immobile, à 7–20 blocs.
2. `M` → `Stay` ; capturer la réponse ; fenêtre M3 sans bouger.
3. Après la fenêtre : marcher 20 blocs et observer qu'il ne suit pas (cette marche charge des
   chunks : elle est **hors** de la fenêtre M3).
4. Relever `ORDER_STAY`, `OK`, aucun `[CHUNK]` attribuable.

#### LAN-03 — `Come`

1. Après LAN-02, la distance est déjà d'environ 20 blocs : vérifier dans la GUI qu'elle est dans
   **10–30** et **ne pas s'éloigner davantage** (à 49+ blocs, l'ordre serait refusé).
2. `M` → `Come` ; capturer ; rester immobile pendant M4.
3. Vérifier l'arrivée à ≈ 2 blocs ; `EntityAIGoToPoint` abandonne après 30 s si le chemin est
   impossible — consigner l'abandon comme un **échec de comportement**, pas comme un refus.
4. Relever `ORDER_COME`, `OK`, aucun `[CHUNK]` attribuable.

#### LAN-04 — `Go home`

1. Le foyer est enregistré à la **position du joueur** au moment du spawn (`CompanionSpawn`) ; le
   compagnon apparaît environ 1,5 bloc devant. S'éloigner d'au moins 2 blocs, ici ≈ 20, pour que
   `GO_HOME` ait une cible non atteinte.
2. S'éloigner à ≈ 20 blocs du foyer, compagnon près du joueur. Noter la distance réelle : le
   service valide la distance **compagnon-joueur** (≤ 48), pas la distance au foyer.
3. `M` → `Go home` ; capturer ; rester immobile pendant M5.
4. Vérifier l'arrivée au foyer (≈ 2 blocs) ; si aucun foyer n'est enregistré, l'ordre est acquitté
   `OK` mais aucune tâche n'est installée : consigner la limite, ne pas la compter comme succès
   de déplacement.
5. Relever `ORDER_GO_HOME`, `OK`, aucun `[CHUNK]` attribuable.

#### LAN-05 — `Rest`

1. Compagnon immobile, près du joueur.
2. `M` → `Rest` ; capturer ; rester immobile pendant M6.
3. Attendu : position stable, aucune animation assise/couchée en 4a. **Ne pas exiger** `sit`/`sleep` :
   `BehaviorAction.forIntent` mappe `ORDER_REST` sur `STAY` ; les clips sont prévus en 4b.
4. Relever `ORDER_REST`, `OK`, aucun `[CHUNK]` attribuable.

> **Correction documentaire** : `TEST_PROTOCOL_P4A_05.md` §10.2.1 attend « il s'assoit ou
> s'endort ». Le code 4a ne le fait pas. Ce ticket consigne l'immobilité comme conforme ; une
> animation observée serait un **écart positif** à noter, pas une condition.

#### LAN-06 — `Wander`

1. Terrain dégagé, compagnon immobile.
2. `M` → `Wander` ; capturer ; rester immobile pendant M7.
3. Attendu : déplacements autour de l'ancre, rayon ≤ 16 blocs, sans dérive cumulative.
4. Relever `ORDER_WANDER`, `OK`, aucun `[CHUNK]` attribuable.

### 4.2 Parité `/miyabi order`

- **[FAIT]** `/miyabi order` passe par `CompanionOrderService`, le même service que le paquet,
  mais écrit un message de chat et **n'émet aucun acquittement**.
- Rejouer **un** ordre, par exemple `Stay`, avec UUID :
  `/miyabi order stay <uuid>`.
- Attendu : `Miyabi Companions : ordre « stay » accepté pour <uuid>` ; `[INTENT] ORDER_STAY` ;
  **aucun** `[NET-THREAD]`, **aucun** `Ack recu`.
- Ce cas ne remplace pas la preuve GUI ; il vérifie que les deux chemins partagent le service.

---

## 5. Refus mono-client

> **Principe** : avec un seul client et une seule identité, seuls les refus qui ne dépendent ni
> d'un autre joueur, ni d'un paquet forgé, ni d'une position de cible sont atteignables.
> Un code non atteignable est **N/A**, jamais « OK par déduction ».

### 5.1 Matrice des dix codes

| Code | Déclencheur | Atteignable ici ? | Réponse attendue (en_US) | Procédure / justification |
|---|---|---|---|---|
| `OK` | ordre valide | **oui** | `Server reply: <Ordre> — accepted` | six ordres §4 |
| `OUT_OF_RANGE` | 49–60 blocs, même dimension | **oui** | `… — too far away` | §5.2.1 |
| `COOLDOWN` | deux ordres sur le **même** compagnon à < 1 s | **oui** | `… — wait a moment` | §5.2.2 |
| `NOT_FOUND` | compagnon déchargé entre l'affichage et le clic | **par course seulement** | `… — companion not found` | §5.2.3 ; si non observé : **non vérifié** |
| `NOT_OWNER` | compagnon d'un autre joueur | **non** | `… — not your companion` | §5.3.1 |
| `UNLOADED` | cible dans un chunk non chargé | **non** | `… — chunk not loaded` | §5.3.2 |
| `BUSY` | réflexe en cours | **non** | `… — companion busy` | §5.3.3 |
| `DENIED` | refus administratif | **non** | `… — refused` | §5.3.4 |
| `LIMIT_REACHED` | > 10 ordres/s soutenus | **non à la main** | `… — too many orders` | §5.3.5 |
| `INVALID` | paquet forgé, UUID nul, type inconnu | **non** | `… — invalid request` | §5.3.6 |

### 5.2 Procédures des refus atteignables

#### 5.2.1 `OUT_OF_RANGE`

1. Sélectionner le compagnon, cliquer `Stay`, attendre `accepted` et vérifier qu'il ne suit plus
   (sinon un `FOLLOW` autonome maintiendrait la distance sous 48). Attendre au moins 2 s.
2. Fermer la GUI et s'éloigner de **49–60 blocs** (F3 pour la position ; la GUI affiche `X m`).
3. Rouvrir `M` ; vérifier que le compagnon est **encore listé** (la GUI ne filtre pas par
   distance ; à 49–60 blocs, il est dans la distance de suivi du client).
4. Cliquer `Follow`.
5. Attendu : `Server reply: Follow — too far away` ; serveur :
   `[NET] Ordre refuse (OUT_OF_RANGE)` ; **aucun** `[INTENT]`.
6. Si le compagnon n'est plus listé : consigner **N/A pour cette tentative** (le refus n'a pas été
   atteint), pas un échec.
7. **Revenir à ≤ 48 blocs** du compagnon avant la suite : à 49–60 blocs, `COOLDOWN` et M8 ne
   peuvent pas être testés.

#### 5.2.2 `COOLDOWN`

1. Compagnon sélectionné, après le retour à **≤ 48 blocs**.
2. Cliquer `Follow`, puis **dans la même seconde** cliquer `Stay` (deux clics rapides).
3. Attendu : premier `accepted`, second `wait a moment` ; serveur :
   `[NET] Ordre refuse (COOLDOWN)` ; un seul `[INTENT]` (le premier).
4. Ne pas dépasser 10 clics/s : deux clics suffisent ; le seau (10/s) ne doit pas produire
   `LIMIT_REACHED`.
5. Si le pied de page affiche encore la réponse du premier ordre, attendre la seconde réponse ;
   ne pas conclure sur l'état intermédiaire.

#### 5.2.3 `NOT_FOUND` — course seulement

- **[FAIT]** `NOT_FOUND` n'est produit que si `findLoadedEntity` ne trouve plus l'entité au moment
  du traitement. La GUI garde une liste rafraîchie toutes les 20 ticks ; entre le retrait serveur
  et le rafraîchissement, un clic peut encore envoyer l'UUID.
- **Tentative** (facultative, après le redémarrage, sur un compagnon sacrifiable) :
  1. Ouvrir `M`, sélectionner le compagnon.
  2. Dans la console serveur, exécuter `/miyabi debug despawn <uuid>`.
  3. Revenir au client et cliquer un ordre **en moins d'une seconde**.
  4. Attendu si la course est gagnée : `Server reply: … — companion not found`.
- **Si la course est perdue** (le clic ne part pas ou l'entité a disparu) : **non vérifié**,
  jamais **ÉCHEC**. Le code reste couvert par les tests unitaires du validateur, pas par ce ticket.
- Alternative déterministe impossible en mono-client : `/miyabi order <uuid inconnu>` écrit
  « aucune entité chargée pour <uuid> » et **n'émet aucun code** ; ne pas le confondre avec
  `NOT_FOUND`.

### 5.3 Justification des codes N/A

#### 5.3.1 `NOT_OWNER`

- **[FAIT]** La GUI filtre sur l'UUID annoncé par le serveur :
  `GuiCompanionOrders.refreshCompanions` compare `ownerUuid.equals(companion.getOwnerUuid())`.
- **[FAIT]** `/miyabi order` sans UUID filtre aussi sur `player.getUniqueID()` dans
  `nearestOwned`.
- Avec **une seule identité**, aucun compagnon étranger chargé n'est listé ni sélectionnable.
  `/miyabi order <uuid>` atteindrait le service si une entité étrangère était chargée, mais il n'y
  en a pas.
- **N/A** : un second joueur (ou un paquet forgé) est nécessaire. La dérogation §10.1 reste
  applicable ; ne pas rouvrir la question dans ce ticket.
- Variante envisageable mais **non retenue** : changer le pseudo hors-ligne du même client pour
  créer une seconde identité séquentielle. Elle ne prouve pas le multi-client simultané, exige de
  toucher au compte/instance et risque d'orpheliner les profils ; hors périmètre.

#### 5.3.2 `UNLOADED`

- **[FAIT]** La GUI envoie `new MessageCompanionCommand(profileUuid, type)` sans position ;
  `hasPosition` est faux.
- **[FAIT]** `/miyabi order` appelle `CompanionOrderService.submit(..., false, 0, 0, 0)`.
- **[FAIT]** `CompanionOrderService.applyServerChecks` fait
  `checks.chunkLoaded(!hasPosition || player.worldObj.blockExists(x, y, z))` ; `CommandChecks`
  ne fait que stocker. Sans position, la vérification est toujours vraie. Aucun ordre 4a ne
  transporte de cible.
- **N/A** : `UNLOADED` est inatteignable sans client modifié. Ne pas le confondre avec un chunk de
  compagnon déchargé, qui donne `NOT_FOUND`.

#### 5.3.3 `BUSY`

- **[FAIT]** `AckCode.BUSY` n'est produit que par `IntentArbiter` sur `REFUSED_BUSY`.
- **[FAIT]** Aucun réflexe n'est installé en 4a ; `offerReflex` n'a aucun appelant avant 4b.
- **N/A** : aucun déclencheur.

#### 5.3.4 `DENIED`

- **[FAIT]** `CompanionOrderService.installOrder` renvoie `DENIED` pour tout résultat d'arbitrage
  autre que `ACCEPTED`/`REFUSED_BUSY`, c'est-à-dire `REFUSED_INVALID`.
- **[FAIT]** `submitOrder` ne reçoit jamais d'intention nulle : elle vient de `toIntent()`, qui est
  totale pour les six types. `REFUSED_INVALID` n'est donc pas produit.
- **N/A** : aucun déclencheur.

#### 5.3.5 `LIMIT_REACHED`

- **[FAIT]** `CommandRateLimiter` a un seau de **10** jetons, rechargé à 10/s : à 5 clics/s, il se
  vide de 5 et se remplit de 5 ; douze clics en deux secondes ne produisent aucun refus.
- Il faudrait **plus de 10 ordres par seconde soutenus**, hors de portée de clics humains ; la GUI
  n'envoie pas automatiquement.
- **N/A à la main** : couvert par le test unitaire du seau ; ne pas utiliser un autoclicker ou un
  script sans autorisation, et ne pas inscrire un résultat non observé.

#### 5.3.6 `INVALID`

- **[FAIT]** `INVALID` exige un paquet structurellement invalide (UUID nul, type inconnu,
  coordonnées hors bornes) ou un expéditeur déconnecté.
- Le client n'est pas modifié ; aucun outil de forge de paquet n'est disponible.
- **N/A** : couvert par les tests de codec/validateur ; pas par ce ticket.

### 5.4 Ce que la matrice couvrirait si le ticket est exécuté et réussi

- **Couvert en jeu** : `OK` sur les six ordres, `OUT_OF_RANGE`, `COOLDOWN`.
- **Au mieux** : `NOT_FOUND` par course ; sinon **non vérifié**, jamais compté OK.
- **N/A** : `NOT_OWNER`, `UNLOADED`, `BUSY`, `DENIED`, `LIMIT_REACHED`, `INVALID`.
- Le critère « un ordre refusé renvoie toujours une raison » reste donc **partiellement** couvert en
  jeu (2 codes sur 10) ; la couverture des codes restants repose sur les tests unitaires existants,
  à citer, pas à transformer en preuve en jeu.

---

## 6. Redémarrage du serveur pendant une tâche

> **But** : vérifier qu'un arrêt/relance du serveur pendant `FOLLOW` ne duplique ni ne perd le
> compagnon, et que la tâche ne reprend pas (comportement 4a : aucune intention persistée).

### 6.1 Préconditions

- `S:ownerOfflinePolicy=STAY` (sinon `GO_HOME` range/déplace le compagnon à la déconnexion et
  confond l'observation) ;
- sonde active **si P1 autorisée** (sinon M9 sera **N/A**) ; deux compagnons ; console serveur accessible ;
- baseline `debug profiles`, `debug stats`, `debug nearby` relevée.

### 6.2 Procédure

1. Choisir le compagnon A ; noter UUID, `entityId`, position, `debug lifecycle <uuid>`.
2. `M` → `Follow` ; marcher quelques blocs pour confirmer qu'il suit ; attendre `accepted`.
3. **Pendant qu'il suit**, exécuter `stop` + **CR** dans la console serveur.
4. Vérifier : le client est déconnecté ; le serveur s'arrête proprement (`Stopping server`) ;
   aucun crash.
5. Redémarrer le serveur (même commande), attendre `Done (…s)!`.
6. Reconnecter le client ; attendre l'identité (≤ 60 s) ; rouvrir `M`.
7. Exécuter, dans cet ordre :
   ```text
   /miyabi debug profiles
   /miyabi debug nearby 32
   /miyabi debug profile <uuid>
   /miyabi debug lifecycle <uuid>
   /miyabi debug stats
   ```
8. Vérifier : un seul profil pour A, une seule entité vivante, un seul `entityId` (ou une
   ré-adoption explicitement expliquée), aucune revendication en double, aucun profil `DEATH`/
   `ADMIN` nouveau.
9. Observer 60 s : le compagnon **ne reprend pas** `FOLLOW` ; il reste sur place. C'est le
   comportement 4a attendu, pas un échec.
10. `debug chunks reset`, rester immobile 60 s, `debug chunks status` : attendu **aucun
    `[CHUNK]` attribuable**, comparé à M0 (aucune tâche ne tourne). Si P1 a été refusée, M9 est
    **N/A**.
11. Vérifier les journaux : aucune exception `com.miyabi`, aucun crash-report.

### 6.3 Pièges

- **Ne pas confondre** « la tâche ne reprend pas » avec une perte : le profil et l'entité doivent
  être intacts ; l'intention n'est simplement pas persistée.
- Si le compagnon est dans un chunk non chargé au retour, aller le voir avant de conclure
  « perdu » (`debug lifecycle` indique `chunk lastKnown : chargé/non chargé`).
- Un `entityId` différent après respawn est une **ré-adoption**, pas un doublon ; la preuve
  d'unicité est `profiles` (un profil), `nearby` (une entité), `stats` (une revendication).
- Si `GO_HOME` est resté actif : le compagnon peut avoir été rangé au foyer ; le noter comme
  **configuration non conforme au test**, pas comme un doublon.

---

## 7. Ordre d'exécution et points d'arrêt

> **Branches d'autorisation** : si **P1 est refusée**, sauter la sonde, les étapes 4 (M0/M1),
> 7 (M8) et **la partie M9** de l'étape 8 ; le redémarrage de l'étape 8 reste obligatoire. Le
> critère chunk est **N/A**, le reste continue. Si **P4 est refusée**,
> utiliser `world-p3-10` en **relevant** les anciens profils et en les excluant des mesures ;
> P0.3 ne peut alors pas exiger « exactement deux » ; portée **PARTIEL**. Si les anciens
> compagnons gênent la GUI ou les mesures, arrêter la partie GUI/chunk et le consigner.

| Étape | Contenu | Point d'arrêt |
|---|---|---|
| 0 | autorisations P1–P6, création du monde neuf (ou repli P4) | un refus bloque l'étape concernée |
| 1 | si P1 : sonde construite, jar installé des deux côtés, SHA vérifié ; sinon jar A16 seul | SHA différent ou deux `miyabi*` → arrêt |
| 2 | serveur `STAY`, monde `world-p4a-lan` (ou `world-p3-10` si P4 refusée), démarré | pas de `Done`, crash → arrêt |
| 3 | client connecté, deux compagnons créés, identité ≤ 60 s, GUI peuplée | GUI vide après 60 s → arrêt |
| 4 | si P1 : M0/M1 (baseline + contrôle) ; sinon **N/A** | M0 instable ou M1 = 0 → arrêt/diagnostic |
| 5 | six ordres + M2–M7 | un P0 en échec → arrêt, logs conservés |
| 6 | refus `OUT_OF_RANGE`, `COOLDOWN` | échec inattendu → arrêt |
| 7 | si P1 : M8 garde `blockExists` (cible non chargée) ; sinon **N/A** | `[CHUNK]` attribuable → arrêt, preuve conservée |
| 8 | redémarrage en tâche ; si P1 : M9 après retour ; sinon **N/A** | doublon/perte/crash ou `[CHUNK]` attribuable → arrêt |
| 9 | si possible, `NOT_FOUND` sur le compagnon B **après** M9 ; ensuite, plus aucun contrôle de redémarrage | course perdue = **non vérifié**, pas ÉCHEC |
| 10 | nettoyage : sonde retirée, jar A16 réinstallé, config restaurée, preuves copiées | — |

---

## 8. Fiche de preuve à remplir

### 8.1 Session

| Champ | Valeur |
|---|---|
| Date/heure de début | **2026-12-05 23:51:29** (serveur) ; **2026-12-06 00:14:21** (connexion) |
| Testeur | `Dreeper160` |
| Client (instance, langue, GUI scale, touche) | PrismLauncher, instance **GTNH P4A-05**, touche **M** ; langue et GUI scale **[INCONNU]** (non relevées) |
| Serveur (dossier, monde, `online-mode`, `view-distance`) | `server-t4-t6/server`, `world-p4a-lan`, `online-mode=false`, `view-distance=8` |
| Jar client (nom, taille, SHA-256, bytecode) | `miyabicompanions-34e5d3c-master+34e5d3c56d-dirty.jar`, **200 041 o**, `d80ddc43…`, bytecode 52 |
| Jar serveur (nom, taille, SHA-256, bytecode) | même nom, **200 041 o**, `d80ddc43…`, bytecode 52 |
| Sonde (SHA du jar, `ChunkLoadProbe.class` présent) | même jar ; `ChunkLoadProbe.class` présent (`unzip -l`), 2 464 o |
| Politique hors-ligne | `STAY` |
| UUID du joueur (serveur / client) | serveur **`b7944779-8098-3f12-b544-82a1b32a256c`** ; client : identité reçue **`b7944779-…`** à 00:15:01 (identique) |
| Nombre de profils avant / après spawn | **0** avant ; **4** après (2 `DEATH` + 2 `NONE`) ; GUI **2** |
| Deux compagnons (UUID, `entityId`, position, foyer) | `a87f8c68-f3c3-4fa5-8a10-8540801e2046`, **1328577**, `(105,62,5)`, foyer **`(107,63,-8)`** ; `b2fc4883-a5c3-4e5a-95bd-ff06f6cdfef1`, **1332453**, `(109,63,-6)`, foyer **`(107,63,-8)`** (positions au 01:03) |

### 8.2 Identité et thread

| Contrôle | Horodatage | Texte exact | Statut |
|---|---|---|---|
| `[NET] Identite envoyee …` | 00:14:30 | `[NET] Identite envoyee a Dreeper160 : b7944779-8098-3f12-b544-82a1b32a256c` | **FAIT** |
| `[NET] Identite du proprietaire recue …` | 00:15:01 | `[NET] Identite du proprietaire recue du serveur : b7944779-8098-3f12-b544-82a1b32a256c` | **FAIT** |
| GUI peuplée (nombre de lignes) | vers 00:32 | 2 lignes à ≤16 blocs (`a87f8c68…`, `b2fc4883…`) ; 0 à ~32 blocs | **FAIT à portée** |
| `[NET-THREAD] … "Server thread"` (six clics) | 00:37:30, 00:40:47, 00:50:18, 00:52:19, 00:54:45, 00:57:08 | `CompanionCommand de Dreeper160 recu sur le thread "Server thread"` | **FAIT** |
| `Ack recu : OK` (six) | mêmes heures ; totaux **1, 2, 7, 8, 9, 10** | `[NET] Ack recu : OK pour a87f8c68… (total N)` dans `fml-client-latest.log` | **FAIT** |

> **[FAIT]** Les totaux 3–6 correspondent aux quatre essais `ORDER_COME` du premier passage
> (00:42:46, 00:43:12, 00:44:15, 00:44:31) ;
> les six ordres retenus sont les totaux 1 (Follow), 2 (Stay), 7 (Come propre), 8 (Go home),
> 9 (Rest), 10 (Wander). Le pied de page `Server reply` n'a pas été capturé, mais l'`Ack` client
> `OK` est journalisé pour chacun.

### 8.3 Six ordres

> **Deux passes** : la première (00:37–00:57) n'a pas capturé les pieds de page ; la deuxième
> (02:43–02:44, ci-dessous) les capture tous les six.

| Ordre | Heure | Pied de page exact | `[INTENT]` | `[NET-THREAD]` | Comportement observé | Chunk (M#) | Statut |
|---|---|---|---|---|---|---|---|
| Follow | 00:37:30 | non capturé ; Ack client OK total **1** | `ORDER_FOLLOW installe a 53095` | 00:37:30 | 111→106, ≈5 blocs, s'arrête | M2 : 8/64 s, 0 attribuable | **FAIT** (Ack client ; pied de page non capturé ; transition M2 non couverte) |
| Stay | 00:40:47 | non capturé ; Ack client OK total **2** | `ORDER_STAY installe a 57047` | 00:40:47 | position 106 fixe | M3 : 7/100 s, 0 attribuable | **FAIT** (Ack client ; pied de page non capturé) |
| Come | 00:50:18 | non capturé ; Ack client OK total **7** | `ORDER_COME installe a 68466` | 00:50:18 | 105→116, ≈11 blocs, arrive ≈3 | M4 : 4/101 s, 0 attribuable | **FAIT** (Ack client ; pied de page non capturé ; un seul clic) |
| Go home | 00:52:19 | non capturé ; Ack client OK total **8** | `ORDER_GO_HOME installe a 70809` | 00:52:19 | 116→108, foyer lu **107**, à 1 bloc | M5 : 7/102 s, 0 attribuable | **FAIT** (Ack client ; pied de page non capturé ; foyer 107) |
| Rest | 00:54:45 | non capturé ; Ack client OK total **9** | `ORDER_REST installe a 73771` | 00:54:45 | position 108 fixe ; pas d'anim en 4a | M6 : 6/135 s, 0 attribuable | **FAIT** (Ack client ; pied de page non capturé) |
| Wander | 00:57:08 | non capturé ; Ack client OK total **10** | `ORDER_WANDER installe a 76627` | 00:57:08 | 108,-8 → 105,5, 13,4 blocs, rayon 16 au terme | M7 : 3/124 s, 0 attribuable | **FAIT** (Ack client ; pied de page non capturé ; limite 124 s) |

> **[FAIT]** Les six `Ack recu : OK` sont dans `client-fml-m1m7.log` (copie de
> `fml-client-latest.log`) ; les `[INTENT]` et `[NET-THREAD]` sont dans `server-fml-m4m7.log` et
> `server-fml-m2.log`. Le pied de page littéral de la GUI n'a pas été capturé **pendant cette
> première passe** (00:37–00:57) : la colonne « Pied de page exact » reste **non capturée** pour
> cette passe. La capture littérale a été réalisée dans la **deuxième passe** ci-dessous.

#### Deuxième passe — captures GUI des six ordres (2026-12-06 02:43–02:44)

| Ordre | Capture | Fichier de preuve | Pied de page exact (littéral) | `Ack recu : OK` | `[INTENT]` | `[NET-THREAD]` | Statut |
|---|---|---|---|---|---|---|---|
| Follow | 02:43:48 | `gui/p4a-01-follow.png` | `Server reply: Follow — accepted` | 02:43:47, total **1** | `ORDER_FOLLOW` à 198421, 02:43:47 | 02:43:47, `Server thread` | **FAIT** |
| Stay | 02:44:01 | `gui/p4a-01-stay.png` | `Server reply: Stay — accepted` | 02:43:59, total **2** | `ORDER_STAY` à 198667, 02:43:59 | 02:43:59, `Server thread` | **FAIT** |
| Come | 02:44:16 | `gui/p4a-01-come.png` | `Server reply: Come — accepted` | 02:44:14, total **3** | `ORDER_COME` à 198953, 02:44:13 | 02:44:13, `Server thread` | **FAIT** |
| Go home | 02:44:27 | `gui/p4a-01-go-home.png` | `Server reply: Go home — accepted` | 02:44:25, total **4** | `ORDER_GO_HOME` à 199176, 02:44:25 | 02:44:25, `Server thread` | **FAIT** |
| Rest | 02:44:35 | `gui/p4a-01-rest.png` | `Server reply: Rest — accepted` | 02:44:33, total **5** | `ORDER_REST` à 199352, 02:44:33 | 02:44:33, `Server thread` | **FAIT** |
| Wander | 02:44:45 | `gui/p4a-01-wander.png` | `Server reply: Wander — accepted` | 02:44:43, total **6** | `ORDER_WANDER` à 199544, 02:44:43 | 02:44:43, `Server thread` | **FAIT** |

> **[FAIT]** Les six sources sont des PNG 854×480 de
> `%APPDATA%\PrismLauncher\instances\GTNH P4A-05\.minecraft\screenshots` ; les copies
> `p4a-01-*.png` sont dans `server-t4-t6/backups/p4a-lan-01/gui/`, avec SHA-256 identiques
> (relevés à 02:49). La vérification visuelle des six captures montre la GUI « Companion
> orders », `Miyabi Companion #59` et le pied de page correspondant ; le bouton est surligné sur
> Come, Go home, Rest et Wander, mais pas sur Follow et Stay. Les textes ont été lus sur les
> captures, jamais déduits du code. Détail des copies et SHA-256 :
> `server-t4-t6/backups/p4a-lan-01/gui/PREUVES-GUI.md`.
>
> **[FAIT]** Le septième clic `FOLLOW` de 02:44:51 (`[INTENT] ORDER_FOLLOW` à 199701, Ack total 7)
> suit Wander : il réarme Follow pour M8 et ne fait pas partie des six captures.
>
> **[FAIT]** Le journal contient exactement **50** lignes `[CHUNK]` (`MAX_LOG_LINES=50`), la
> dernière à 02:29:55 : le plafond de journalisation est atteint. Aucune ligne après cette heure
> ne prouve l'absence de chargement ; cette passe ne constitue pas une fenêtre M8 et son silence
> `[CHUNK]` n'est pas interprétable. M8 fera un `reset`, qui rouvre une fenêtre de journalisation.
>
> **[FAIT]** La GUI ne liste que `Miyabi Companion #59` : `a87` est `ADMIN` sans entité depuis
> 01:52:07. Ce n'est pas une régression de P0.3 (deux lignes à ≤16 blocs avant le despawn).
>
> **[FAIT]** Les totaux `Ack` 1–6 de cette passe sont ceux du compteur après la reconnexion de
> 01:36:52 ; ils ne prolongent pas les totaux 1, 2, 7, 8, 9, 10 de la première passe.
>
> **[FAIT]** Journaux : `fml-client-latest.log` lignes 46875–46881 (Acks) ;
> `fml-server-latest.log` lignes 36385–36402 (`[NET-THREAD]`/`[INTENT]`).

### 8.4 Compteur

| Fenêtre | Heure | Total | Durée | Lignes `[CHUNK]` (dim/chunk/thread) | Verdict |
|---|---|---|---|---|---|
| M0 baseline #1 | 00:25:14–00:26:20 | 14 | 65 s | 14 lignes, dim 0, `(7,-10)`, `(10,8)`, `(-2,6)`, `(-2,7)`, `(8,-10)`, `(0,8)`, `(2,8)`, `(-3,4)`, `(1,8)` (répétitions) | baseline mesurée |
| M1 contrôle | 00:27:39–00:28:47 | 118 | 67 s | 50 lignes (plafond), dim 0, `Server thread` | **> 0, hook prouvé** |
| M0 baseline #2 | 00:29:20–00:30:25 | 3 | 65 s | 3 lignes, dim 0, `(3,2)`, `(1,2)`, `(2,2)` | stable (aucun chunk proche) |
| M2 Follow | 00:38:04–00:39:08 | 8 | 64 s | 8 lignes, dim 0, `(0,8)`, `(8,-10)`, `(7,-10)`… ; aucune en `(6,-1)` | **0 attribuable** ; Follow actif |
| M3 Stay | 00:40:19–00:41:59 | 7 | 100 s | 7 lignes, dim 0, `(0,8)`, `(7,-10)`, `(8,-10)`, `(1,8)` | **0 attribuable** ; position fixe |
| M4 Come | 00:49:54–00:51:35 | 4 | 101 s | 4 lignes, dim 0, `(8,-10)`, `(1,8)`, `(7,-10)` ; aucune en `(6,-1)`/`(7,-1)` | **0 attribuable** ; 105→116 |
| M5 Go home proche | 00:51:53–00:53:36 | 7 | 102 s | 7 lignes, dim 0, `(1,8)`, `(7,-10)`, `(8,-10)`, `(-2,4)`, `(-2,5)` | **0 attribuable** ; 116→108 |
| M6 Rest | 00:53:44–00:55:59 | 6 | 135 s | 6 lignes, dim 0, `(7,-10)`, `(8,-10)`, `(1,8)` | **0 attribuable** ; position 108 |
| M7 Wander | 00:56:18–00:58:22 | 3 | 124 s | 3 lignes, dim 0, `(16,-1)`, `(7,-10)` | **0 attribuable** ; 13,4 blocs de l'ancre |
| M8 Go home loin (garde) | reset 03:35:21 ; clic 03:35:43 ; status 03:36:55 ; contrôle 03:37:20–03:37:26 | **0** — status : 94 s (72 s après l'ordre) ; journal : 119 s (97 s après l'ordre) | 94 s / 119 s | 0 ligne entre 03:35:21 et 03:37:20 ; première après le reset M8 : `#1 dim 0 (6,-1)` à 03:37:26, **après** le reset de contrôle | **0 attribuable** ; compagnon immobile `(279,87,11)` à 03:37:02 ; `(6,-1)` chargé seulement au téléport de contrôle |
| M9 après redémarrage | 01:43:18–01:44:28 | 0 | 70 s | aucune ligne `[CHUNK]` | **0 attribuable** ; Follow non repris |

> **[FAIT]** Premier essai M1 à 00:26:31–00:27:02 : 4/30 s, **invalide** — le joueur a confirmé
> ne pas avoir bougé. La ligne M1 valide est celle de 00:27:39–00:28:47. Les 118 chargements
> dépassent le plafond de journalisation de 50 lignes ; `status` en donne le total.
>
> **[FAIT]** M2 : le reset de 00:38:04 suit le clic de 00:37:30 ; la fenêtre mesure le Follow déjà
> actif, pas l'installation. **64 s après reset, 98 s après le clic** ; transition non couverte.
> Les 8 chargements sont hors du chunk du compagnon `(6,-1)` ; aucun n'est attribuable. Les lignes
> `[CHUNK]` de M2 sont dans `fml-server-3.log` (ligne 36033 ; copie `server-fml-m2.log`), pas dans
> le `fml-server-latest.log` courant (correction de référence, 2026-12-06 03:05).
>
> **[FAIT] M8 — contrôle direct du journal** : entre le reset de **03:35:21** et le reset de
> contrôle de **03:37:20**, `fml-server-latest.log` contient **0** ligne `[CHUNK]` (vérifié par
> `awk` sur l'horodatage) ; la première ligne postérieure est **`#1 dim 0 (6,-1)` à 03:37:26**.
> Le `0` de la fenêtre M8 ne dépend donc pas de la commande `status`.
>
> **[FAIT] M8 — timing** : le `status` de 03:35:51 (0 / 30 s, soit 8 s après le clic) et la
> réponse « 60 s immobile » du testeur, arrivée avant 60 s réelles, **ne sont pas la preuve**.
> La preuve retenue est le `status` de **03:36:55 (72 s après l'ordre)** et **0 ligne `[CHUNK]`
> de 03:35:21 à 03:37:20** (fin de fenêtre 97 s après l'ordre) ; la position du compagnon est
> identique à 03:37:02 (79 s).
>
> **[FAIT] M0 — stabilité** : les 14 lignes de la première baseline (00:25:17–00:26:19) portent
> `(7,-10)`, `(10,8)`, `(-2,6)`, `(-2,7)`, `(8,-10)`, `(0,8)`, `(2,8)`, `(-3,4)`, `(1,8)`
> (répétitions) ; les 3 lignes de la seconde (00:29:23–00:30:10) portent `(3,2)`, `(1,2)`,
> `(2,2)`. Aucune n'est dans le chunk des compagnons `(6,-1)`/`(7,-1)` ni adjacente : la plus
> proche, `(3,2)`, est à **3 chunks (≈68 blocs) de `(6,-1)`** et à 5 chunks de `(7,-1)`, donc
> **au-delà de la portée d'ordre de 48 blocs**. Les 14 et 3 chargements ne sont attribuables à
> aucun compagnon. Les totaux 14 vs 3 (facteur 4,7) restent dans la même décade (1–99) ; la
> clause « aucun chunk proche des compagnons » de §2.4 s'applique, avec une **réserve de bruit**
> (variation 4,7×). Lignes : `fml-server-3.log` 35730–35749 et 35926–35931.
>
> **[FAIT]** M4 rejoué : téléport 00:49:42 **avant** reset 00:49:54, un seul `ORDER_COME` à
> 00:50:18, 4/101 s, 105→116. Aucun chunk `(6,-1)`/`(7,-1)`. M5 : 7/102 s, 116→108, foyer
> **107** lu par `debug profile` (01:02:58), soit 1 bloc d'écart.
> M6 : 6/135 s, position 108 fixe. M7 : 3/124 s, 108,-8 → 105,5 (13,4 blocs), rayon 16 respecté.
> Tous les `[CHUNK]` relevés sont hors des chunks des compagnons ; **0 attribuable** sur chaque
> fenêtre. Les six `Ack recu : OK` sont dans `client-fml-m1m7.log` (totaux 1, 2, 7, 8, 9, 10) ;
> le pied de page littéral n'a pas été capturé **pendant cette première passe**. Il l'est dans la
> deuxième passe de §8.3 (02:43–02:44) : la réserve visuelle de P0.5/P0.10 est levée. §8.3 est la table
> canonique ; A6/A7 sont le récit.
> Fenêtres réelles : M4 101 s (24 avant clic/77 après), M5 102 (26/77), M6 135 (61/74),
> M7 124 (50/74) ; chacune couvre au moins 60 s après le clic, préparation du joueur incluse.

### 8.5 Refus

| Code | Heure | Pied de page exact | Journal | `[INTENT]` | Statut |
|---|---|---|---|---|---|
| `OUT_OF_RANGE` | 01:21:16 | `Server reply: Follow — too far away` | `[NET] Ordre refuse (OUT_OF_RANGE) pour Dreeper160` | aucun ; dernier `[INTENT]` = Stay 01:20:14 | **FAIT** |
| `COOLDOWN` | 01:27:34 | `Server reply: Stay — wait a moment` | `[NET] Ordre refuse (COOLDOWN) pour Dreeper160` | un seul : `ORDER_FOLLOW` 01:27:33 ; Stay refusé sans `[INTENT]` | **FAIT** |
| `NOT_FOUND` | 01:52:07 (despawn) | aucun clic possible : la ligne a87 a disparu immédiatement | aucun `[NET] Ordre refuse (NOT_FOUND)` ; aucun `Ack recu : NOT_FOUND` | aucun | **NON VÉRIFIÉ** (course perdue) |

> **[DÉCISION]** L'ordre exécuté est `OUT_OF_RANGE` → `COOLDOWN` → **M9** → `NOT_FOUND`, conformément à §5.2.3/§7. Tenter `NOT_FOUND` avant M9 aurait consommé `a87` et empêché la vérification de reprise de Follow ; la course reste donc après le redémarrage.
>
> **[FAIT] `OUT_OF_RANGE`** — téléport joueur à `(160.5, 63.5, -6.5)` à 01:20:40 ; `a87` était en Stay ; son dernier point connu (fin de Wander), avant les trois ordres préparatoires, `(105,62,5)`, donne ≈56,7 blocs, au-delà de `MAX_COMMAND_DISTANCE=48`. À 01:21:16, le serveur reçoit la commande puis écrit `[NET] Ordre refuse (OUT_OF_RANGE) pour Dreeper160` ; aucun `[INTENT]` n'est installé à cette heure. Le client journalise `[NET] Ack recu : OUT_OF_RANGE pour a87f8c68-f3c3-4fa5-8a10-8540801e2046 (total 14)`. Le pied de page fourni par le testeur est **`Server reply: Follow — too far away`**. Statut **FAIT**.
>
> **[FAIT] Préparation de `OUT_OF_RANGE`** — trois ordres séparés précèdent le refus : Follow à **01:19:33** (Ack client total **11**), Go home à **01:20:07** (Ack **12**), Stay à **01:20:14** (Ack **13**). Ils expliquent le total **14** de l'`Ack OUT_OF_RANGE` et ne font pas partie de la mesure ; ils ont pu déplacer `a87` avant le téléport. Le point `(105,62,5)` est le **dernier point connu (fin de Wander), avant les trois ordres préparatoires** ; il n'est pas relu à 01:21:16, et la distance ≈56,7 blocs est une estimation, pas une mesure au moment du refus. Le refus est prouvé par la ligne `[NET]` et l'`Ack`.
>
> **[FAIT] `COOLDOWN`** — téléport joueur à `(118.85, 63.5, -7.4)` à 01:27:26. À 01:27:33, Follow est accepté : `[INTENT] ORDER_FOLLOW installe a 113126` et Ack client `OK` total **15**. À 01:27:34, Stay est refusé : `[NET] Ordre refuse (COOLDOWN) pour Dreeper160`, sans second `[INTENT]`, et Ack client `COOLDOWN` total **16**. Pied de page **fourni par le testeur** : **`Server reply: Stay — wait a moment`** ; les journaux prouvent le code, pas le texte GUI. Le refus provient de `MIN_INTERVAL_TICKS=20` (un tick par seconde) ; le clic suivant est arrivé dans la fenêtre. Statut **FAIT**.
>
> **[NON VÉRIFIÉ] `NOT_FOUND`** — test tenté **après M9**, conformément à §5.2.3/§7, sur `a87` (compagnon **A**) alors que §7 étape 9 prévoyait le compagnon **B** (`b2fc4883…`) ; cette déviation est documentée et `b2fc` reste intact. Console `miyabi debug despawn a87f8c68-f3c3-4fa5-8a10-8540801e2046` à 01:52:07, sortie `Miyabi Companions : entité 65 retirée ; profil a87f8c68-f3c3-4fa5-8a10-8540801e2046 en état ADMIN`. Le testeur rapporte : « au moment où le compagnon a disparu, la ligne a immédiatement disparu » ; aucun clic n'a donc pu être envoyé. Journaux : aucun `CompanionCommand` à 01:52, aucun `[NET] Ordre refuse (NOT_FOUND)`, aucun `Ack recu : NOT_FOUND` (le dernier Ack reste COOLDOWN total 16). Ce n'est **pas un ÉCHEC** : la course est perdue, le code n'est pas jugé. `b2fc4883-a5c3-4e5a-95bd-ff06f6cdfef1` est conservé ; `a87` est en `ADMIN` sans claim. Après ce despawn, `stats` donne 4 profils, **1 revendication**, `NONE=1`, `DEATH=2`, `ADMIN=1`.

> **[FAIT] Portée de la preuve** — les deux refus mono-client sont observés avec le pied de page, la ligne serveur et l'`Ack` client ; `NOT_FOUND` reste **non vérifié**. La couverture des refus est donc **partielle** au sens du §9.1, sans invalider les autres P0. Aucun code modifié pour ces tests.

### 8.6 Redémarrage

| Contrôle | Avant | Après | Statut |
|---|---|---|---|
| Nombre de profils | 4 | 4 | **FAIT** |
| Revendications | 2 | 2 | **FAIT** |
| Entité de A (`entityId`, dimension) | `1328577`, dim 0, `(116,63,-8)` | `65`, dim 0, `(122,63,-4)` | **FAIT** (id changé au reload, claim unique) |
| État (`debug lifecycle`) | `NONE`, entité vivante, chunk chargé, `GO_HOME` aucun | idem, entité `65`, chunk chargé, `GO_HOME` aucun | **FAIT** |
| `[INTENT]` après retour | Follow installé 01:27:33 | **0** dans `latest.log` après 01:33 | **FAIT** |
| Tâche reprise ? | Follow actif au stop (01:31:30) | aucun Follow : `a87` reste à `(122,63,-4)` à 01:44:39 et 01:49:29 ; marche de 12–15 blocs et `nearby 32` = 2 (rapport utilisateur) | **FAIT** (position et absence d'`[INTENT]` journalistées ; marche sur rapport utilisateur) |
| Chunk M9 (60 s) | reset 01:43:18 | `ChunkEvent.Load = 0`, fenêtre 70 s, actif oui ; 0 ligne `[CHUNK]` | **FAIT** |
| Exception/crash | aucun avant | `Stopping the server` 01:31:30, sauvegarde des chunks engagée, PID 19520 disparu ; `Done (7.139s)!` 01:36:10 ; aucune exception `com.miyabi`, aucun crash-report nouveau | **FAIT** |

> **[FAIT] Arrêt et redémarrage** — le `stop` a été envoyé à 01:31:30 **pendant** le Follow actif ; le serveur a écrit `Stopping the server` puis `Stopping server`, engagé la sauvegarde des chunks (lignes par dimension), puis s'est arrêté ; le journal ne contient pas de ligne finale `Saved the game`. Le PID 19520 a disparu sans crash. La relance avec la même ligne de commande a affiché `Done (7.139s)!` à 01:36:10 (PID Java 10480, port 25565). Le client s'est reconnecté à 01:36:52 et a reçu l'identité à 01:36:54, soit **2 s** après la connexion.
>
> **[FAIT] Profils et entités** — avant : `4` profils, `2` revendications, `a87` `NONE` entité **1328577** à `(116,63,-8)`, `b2fc` `NONE` entité **1332453** à `(109,63,-6)`, `NONE=2`, `DEATH=2`, `ADMIN=0`. Après : `4` profils, `2` revendications, `a87` `NONE` entité **65** à `(122,63,-4)`, `b2fc` `NONE` entité **59** à `(109,63,-6)`, `NONE=2`, `DEATH=2`, `ADMIN=0`. L'`entityId` change au rechargement du monde ; chaque profil garde **une seule** revendication, sans doublon. `debug lifecycle` de `a87` : propriétaire en ligne, entité vivante 65, chunk `lastKnown` chargé, `GO_HOME` aucun, coordinateur actif, données écrivables.
>
> **[FAIT] Aucune reprise de Follow** — aucun `[INTENT]` dans `latest.log` depuis le redémarrage (`grep -c` = **0**) ; `a87` est resté à `(122,63,-4)` à 01:44:39 puis à 01:49:29. Le testeur rapporte avoir marché 12–15 blocs sans qu'il suive et `/miyabi debug nearby 32` répond **2** : ces deux points sont des **rapports utilisateur**, non des lignes de journal ; la position stable et l'absence d'`[INTENT]` sont, elles, journalistées. Aucune reprise observée ; aucune intention réinstallée au retour. Le journal ne prouve pas le mécanisme de persistance.
>
> **[FAIT] Chunk et anomalies** — reset à 01:43:18, status à 01:44:28 : `ChunkEvent.Load = 0 | fenetre 70 s | actif oui`, aucune ligne `[CHUNK]`. Aucune exception `com.miyabi` dans les journaux ; le dernier crash-report date du **2026-12-03**, aucun nouveau. `a87` a été passé `ADMIN` **après** ces mesures par le despawn `NOT_FOUND` ; les chiffres M9 ci-dessus sont ceux d'avant ce despawn.
>
> **[FAIT] Copies** — les lignes sont recoupées dans les copies de `server-t4-t6/backups/p4a-lan-01/logs/` : `server-fml-refus-old.log` (refus), `client-fml-refus-m9.log` (Acks), `server-latest-stop-m9.log.gz` (arrêt), `server-latest-m9-notfound.log` (M9 et despawn), `server-fml-apres-redemarrage.log` (FML après retour). Le manifeste `PREUVES-REFUS-M9.md` donne les numéros de ligne.

### 8.7 Journal des anomalies

| Heure | Cas | Symptôme | Extrait de log / capture | Statut |
|---|---|---|---|---|
| | | | | |

---

## 9. Critères de sortie

### 9.1 P0 — bloquants

> **Règle** : un P0 non satisfait est **ÉCHEC**, sauf s'il dépend explicitement d'une autorisation
> (P1 ou P4) ou d'une baseline M0 instable ; dans ces cas, le critère concerné est
> **N/A/PARTIEL**, jamais transformé en succès. Les prérequis refusés ne rendent pas un P0
> « conditionnel » invisible : ils sont consignés.

1. **Jar** : même SHA des deux côtés, un seul `miyabi*`, bytecode 52. Si P1 est refusée, la sonde
   n'est pas exigée : le critère chunk est **N/A/PARTIEL**, pas ÉCHEC.
2. **Serveur** : dédié, `online-mode=false`, `STAY`, monde **neuf** `world-p4a-lan` à zéro profil,
   `Done`, port en écoute. Si P4 est refusée : `world-p3-10` avec anciens profils **relevés** et
   exclus des mesures ; portée **PARTIEL** (monde non isolé).
3. **Identité** : deux lignes INFO, UUID identiques, ≤ 60 s ; GUI peuplée **exactement** des deux
   compagnons créés **si monde neuf** ; en repli P4, les deux nouveaux doivent être listés et les
   anciens relevés (sinon arrêt de la partie GUI).
4. **Thread** : six `[NET-THREAD]` sur `"Server thread"` pour les six clics GUI.
5. **Six ordres** : chacun accepté (`accepted`), un `[INTENT] ORDER_*`, comportement observé ;
   **si P1 autorisée**, aucun `[CHUNK]` attribuable sur sa fenêtre ; sinon clause **N/A**.
6. **Sonde** (si P1 autorisée) : M0 mesurée sur 60 s et **stable** ; M1 > 0 ; M2–M9 sans
   `[CHUNK]` attribuable. Un M0 non nul mais stable n'est pas un échec ; un M0 instable est
   **PARTIEL**.
7. **Refus** : `OUT_OF_RANGE` et `COOLDOWN` observés avec texte exact. `NOT_FOUND` est une
   tentative de course : non observé = **non vérifié**, pas ÉCHEC ; la couverture des refus est
   alors **partielle** (constat), sans invalider les autres P0.
8. **Redémarrage** : aucun doublon, aucune perte, aucun crash ; tâche non reprise ; **si P1
   autorisée**, M8/M9 sans `[CHUNK]` attribuable (sinon **N/A**) ; profils/revendications
   cohérents.
9. **Journaux** : aucune exception `com.miyabi`, aucun crash-report nouveau.
10. **Preuves** : horodatages, textes exacts, captures, SHA, UUID, compteurs.

### 9.2 Verdicts

> **Précédence** : **ÉCHEC > PARTIEL > OK**. Un OK ne peut être prononcé que si **aucune**
> condition de PARTIEL n'est remplie. `NOT_FOUND` non observé n'est **pas** une condition de
> PARTIEL : c'est une limite de couverture (« non vérifié »), qui n'empêche pas un OK sur les six
> ordres, le chunk et le redémarrage ; elle doit être dite.

- **OK** : tous les P0 passent, **et aucune** condition de PARTIEL n'est remplie ; M0 stable (même
  non nul) et aucune fenêtre n'ajoute de `[CHUNK]` attribuable ; **si P1 autorisée**, M8/M9
  conformes (sinon **N/A**).
- **OK sur rapport utilisateur** : le testeur déclare un comportement visuel sans capture/log
  correspondant ; à réserver aux cas visuels (déplacement, pose), jamais au compteur, aux SHA ou
  aux lignes de log.
- **PARTIEL** : sonde refusée (critère chunk N/A) ; ou M0 instable ; ou preuve visuelle
  manquante ; ou P4 refusée (monde non isolé). Préciser chaque manque. `NOT_FOUND` non observé
  est une **limite de couverture**, pas une condition de PARTIEL.
- **ÉCHEC** : un ordre P0 n'est pas accepté ou son comportement est faux ; identité absente après
  60 s ; doublon/perte/crash ; `[CHUNK]` attribuable à un ordre/tâche (y compris M8/M9) ; jars
  différents. Si P1 est refusée, les mentions de `[CHUNK]`/M8/M9 sont **N/A**, pas ÉCHEC.
- **N/A** : `NOT_OWNER`, `UNLOADED`, `BUSY`, `DENIED`, `LIMIT_REACHED`, `INVALID` (justifications
  §5.3). Un N/A n'est jamais un OK.
- **NON VÉRIFIÉ** : case vide. Une case vide ne vaut pas succès.

### 9.3 Ce qui reste pour clore 4a

- **Si le ticket est exécuté** et si l'interprétation §0.3 est acceptée, il couvre les **six
  ordres**, le **garde de cible non chargée** et le **redémarrage**. Le volet chunk est mesuré
  pour ces tâches, pas pour tous les chemins internes de Forge. Il ne couvre pas les dix codes
  de refus : deux sur dix en jeu ; `NOT_FOUND` au mieux, et seulement par course.
- Le volet **deux clients** reste **N/A par dérogation** §10.1 ; la clôture doit le mentionner,
  comme la Phase 2 (A21), et `ROADMAP.md` ne doit pas être déclarée satisfaite sur ce point.
- La 4a ne peut donc **pas** être déclarée close sans une décision sur ces limites : refus
  partiels, sonde temporaire, volet deux clients dérogé.
- Le compteur `ChunkEvent.Load` reste une **sonde temporaire** : si le code n'est pas instrumenté
  de façon permanente, la preuve est datée et non reproductible sans réappliquer le patch.

> **[DÉCISION] 2026-12-06** : la décision demandée ci-dessus a été prise — limites **L1–L9**
> acceptées, 4a close ; voir §9.4, `P4A_CLOTURE.md` §3 et `RAPPORT.md` A18.

### 9.4 Verdict de clôture — 2026-12-06

> **Verdict : OK** (constat ; **[DÉCISION]** de clôture du 2026-12-06 : limites **L1–L9**
> acceptées, voir A18). Aucun **ÉCHEC** n'est
> constaté : les six ordres sont acceptés, M8 et M9 sont conformes, aucun doublon/perte/crash,
> aucun `[CHUNK]` attribuable sur M2–M8/M9, et les deux refus mono-client sont observés.
>
> **Mis à jour le 2026-12-06 03:48** : les deux anciens blockers sont levés. Les six captures
> littérales sont dans §8.3 (02:43–02:44), avec `Ack` et `[INTENT]` ; M8 est exécuté à
> 03:33–03:37 et documenté en §8.4 : foyer-compagnon **174,7** blocs, `ORDER_GO_HOME` à
> 03:35:43, **0/94 s** dont **72 s après l'ordre**, position inchangée, contrôle à 03:37:26 avec
> `[CHUNK] #1 (6,-1)`. Le libellé « P0.4 » utilisé dans les addenda A7/A8 pour le pied de page
> est historique ; P0.4 est le critère *thread*, déjà satisfait par les `[NET-THREAD]`.
>
> **État courant** : `a87` est `ADMIN` sans entité ; `b2fc` est `UNLOAD` depuis le téléport de
> contrôle (dernière position `(279,87,11)`, foyer `(107,63,-8)`), sans revendication ni entité
> chargée ; **[HYPOTHÈSE]** il sera recréé depuis le profil **quand le chunk `(17,0)` sera
> chargé**, pas nécessairement à la connexion. Les copies M8 sont dans
> `server-t4-t6/backups/p4a-lan-01/logs/` (`PREUVES-M8.md`).
>
> **M0** : la baseline est stable au sens de §2.4 — 14 vs 3 chargements, aucun chunk proche des
> compagnons (le plus proche à 3 chunks ≈68 blocs, au-delà de 48 ; détail en §8.4) ; le bruit de
> fond varie d'un facteur 4,7 et est noté comme réserve.
>
> **Arrêt** : serveur arrêté après la clôture ; voir `RAPPORT.md` **A15** (copie
> `server-latest-stop-0357.log`).
>
> **Reprise** : checklist et suites proposées dans `CHECKLIST_REPRISE_P4A_LAN_01.md` et
> `RAPPORT.md` **A16** ; aucun redémarrage n'a été effectué.

**Blockers — aucun**

M8, dernier blocker, est **FAIT**. La réserve de mesure est explicite : le contrôle `(6,-1)`
prouve l'état au moment du contrôle, pas pendant toute la fenêtre ; il est combiné à **78 s de
stabilité du compagnon** (03:33:58–03:35:16), **72 s de `0`** (status) et **119 s de journal
sans `[CHUNK]`** (dont 97 s après l'ordre), avec le compagnon immobile à 03:37:02. Le garde
`blockExists` ne journalise pas : l'absence de déplacement et de chargement est compatible avec
son refus, pas une ligne de preuve directe ; le contrôle `(6,-1)` et l'immobilité la rendent
interprétable. Les limites ci-dessous ne sont pas des conditions de PARTIEL au sens de §9.2 ;
elles restent des limites de couverture à accepter.

**Limites de couverture (acceptées le 2026-12-06 ; pas des blockers de OK selon §9.2)**

- **`NOT_FOUND` — non vérifié** : course perdue, ligne GUI disparue avant clic ; aucun `[NET] Ordre
  refuse (NOT_FOUND)`, aucun `Ack NOT_FOUND`. §9.2 précise que ce n'est **pas** une condition de
  PARTIEL. La tentative a été faite sur **A** (`a87`) au lieu de **B** (`b2fc`) prévu au §7 étape 9 ;
  `b2fc` est intact, la déviation est consignée en §8.5 et A9. Pour la lever, il faudrait un harnais
  client envoyant le paquet après le despawn (ou une GUI qui garde la ligne) ; la GUI seule retire
  la ligne avant le clic.
- **Deux clients — N/A par dérogation §10.1** : `NOT_OWNER`, les courses à deux et la campagne 4b
  n'ont pas été testés. Pour les vérifier : second compte/client et protocole deux clients. Cette
  dérogation ne bloque pas la clôture 4a solo ; elle doit être acceptée explicitement et ne
  satisfait pas 4b.
- **P0.3 — portée** : GUI **2** à ≤16 blocs, **0** à ~32 ; P0.3 est validé **à portée**, pas à 32.
  C'est cohérent avec le chargement des entités, mais ce n'est pas une preuve à 32 blocs.

> **[DÉCISION] 2026-12-06** : ces trois limites et les six autres du dossier (`P4A_CLOTURE.md`
> §4, L1–L9) sont acceptées ; la clôture est signée (A18).

**Conditions de OK — état**

- ~~Capturer les six pieds de page~~ : **fait** le 2026-12-06 02:43–02:44 (§8.3).
- ~~Exécuter M8 selon §2.4~~ : **fait** le 2026-12-06 03:33–03:37 (§8.4) ; contrôle `(6,-1)`
  présent ; réserve « état prouvé au contrôle ». Aucun code n'a été nécessaire.
- `NOT_FOUND` et deux clients ne sont **pas** nécessaires à OK ; ils restent des limites de
  couverture à accepter ou à traiter séparément. La décision finale reste à l'utilisateur.

Aucun doublon, aucune perte, aucun crash, aucun `[CHUNK]` attribuable n'a été observé sur les
fenêtres exécutées.

---

## 10. Pièges à éviter

| Piège | Conséquence | Parade |
|---|---|---|
| Installer un `-dev.jar` | noms MCP, ne fonctionne pas dans l'instance | choisir par SHA, vérifier `ChunkLoadProbe.class` |
| Deux `miyabi*` dans `mods/` | FML refuse ou charge un ancien jar | `grep -ci miyabi` → 1 |
| `online-mode` changé | UUID propriétaires différents, profils orphelins | ne jamais changer sur un monde de test |
| `GO_HOME` pendant le redémarrage | compagnon rangé/déplacé, observation confondue | `STAY` avant la campagne |
| GUI ouverte avant l'identité | liste vide, faux échec | attendre ≤ 60 s, vérifier les logs |
| Marcher pendant une fenêtre chunk | chargements du joueur, faux positif | rester stationnaire ; M1 est le contrôle |
| `F3` comme preuve de chunks | ne compte que les renderers client | utiliser la sonde `[CHUNK]` |
| Confondre `NOT_FOUND` et « aucune entité chargée » | `/miyabi order` n'émet aucun code | lire le message de chat, pas le code |
| Attendre `sit`/`sleep` sur `Rest` | faux échec en 4a | `REST` = `STAY` ; pas d'animation |
| Croire que `FOLLOW` suit au-delà de 48 blocs | la tâche s'arrête à 48 | rester dans la portée pendant le test |
| Laisser la sonde dans le jar | commande de debug livrée | retirer, rebuild, réinstaller A16 |
| Committer le ticket ou la sonde | hors périmètre | aucun commit sans ordre |

---

## 11. Ce que ce ticket ne prouve pas

- Le fonctionnement à **deux clients** simultanés, `NOT_OWNER`, la campagne 4b.
- La latence, les pertes de paquets ou les reconnexions d'un **vrai** réseau multi-machines.
- Le comportement sur un serveur dédié **avec plusieurs joueurs** ou plusieurs dimensions actives.
- La performance (TPS, budget, 16 compagnons) : aucune mesure de performance ici.
- La persistance au-delà du redémarrage testé (un seul cycle, pas une campagne).
- L'absence de tout chargement de chunk par tous les chemins internes de Forge : la sonde couvre
  `ChunkEvent.Load`, pas les lectures qui n'émettent pas cet événement.
- La correction du code : ce ticket **observe** ; toute correction demandera un diagnostic et une
  autorisation distincts.

---

## 12. Annexe pédagogique — lire le patch et le protocole

### 12.1 Événement Forge et `@SubscribeEvent`

- En Forge 1.7.10, un mod s'abonne à un bus d'événements avec `@SubscribeEvent`. C'est un registre
  de callbacks : Forge appelle les méthodes abonnées quand un événement est publié. En C, on
  penserait à un tableau de pointeurs de fonctions ; en Python, à une liste de fonctions rappelées
  par `notify`.
- `ChunkEvent.Load` est publié quand un chunk est chargé. Le handler `onChunkLoad` est exécuté sur
  le thread qui charge le chunk — côté serveur, le **Server thread**. La sonde compte donc des
  événements réels, pas une estimation.

### 12.2 `AtomicLong` et `volatile`

- `long` n'est pas garanti atomique sur toutes les JVM 32 bits ; `AtomicLong` fournit
  `incrementAndGet()` sans verrou explicite. En C, comparer à `atomic_long_fetch_add` ; en Python,
  à un `Lock` autour d'un entier.
- `volatile boolean enabled` garantit que la commande `reset` (thread serveur) et le handler
  voient la même valeur. Ce n'est pas un verrou : on ne protège pas une section, on publie un
  drapeau.

### 12.3 Commande et arguments

- `CommandMiyabi.processCommand` reçoit `String[] args` : `args[0]` = `debug`, `args[1]` =
  `chunks`, `args[2]` = `reset|status|off`. C'est un dispatch par chaînes, comme un `argv` en C.
- `getRequiredPermissionLevel()` renvoie `2` : seuls les OP peuvent exécuter `/miyabi`. La commande
  de sonde hérite de cette permission ; aucun nouveau droit n'est créé.

### 12.4 Pourquoi la sonde est temporaire

- La commande `debug chunks` et le compteur ne font pas partie du contrat de 4a ; les laisser
  exposerait un outil de diagnostic non documenté et un coût de journalisation.
- La preuve est **datée** : elle vaut pour le jar dont le SHA est consigné. Un rebuild sans sonde
  ne reproduit pas la mesure.

### 12.5 À retenir

- Une preuve en jeu se compose d'une **action**, d'un **texte exact**, d'un **horodatage** et d'un
  **journal**. Une déclaration « ça marche » est un rapport utilisateur, pas une observation.
- Un compteur doit avoir un **contrôle négatif** (M1) : sans lui, un total nul peut signifier
  « rien ne se passe » ou « la sonde ne voit rien ».
- Un refus non atteignable est **N/A**, pas un succès ; un test non exécuté est **non vérifié**.
