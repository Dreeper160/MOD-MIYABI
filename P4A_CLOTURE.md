# P4a — Dossier de clôture

> **Statut** : **[DÉCISION]** — clôture signée le **2026-12-06** : option **A**, limites
> **L1–L9** acceptées, 4a close (voir §3 et §8). Le **plan de nettoyage** (§5) reste
> **[PROPOSITION]** et **non exécuté** : D3–D5 attendent une autorisation distincte.
>
> **Préparation** : dossier rédigé le **2026-12-06** en **lecture seule**. Aucun serveur, client,
> monde ni build n'a été lancé ; aucun code, configuration ou monde n'a été modifié. Écritures :
> ce document, `RAPPORT.md` **A17** (préparation) et **A18** (décision).
>
> **Objet** : consigner la **décision de clôture de la phase 4a** après `P4A-LAN-01` et les
> **limites L1–L9 acceptées** ; le **retrait de la sonde** et la **remise en état de la
> configuration** restent un plan proposé, **non exécuté**.
>
> **Références** : `RAPPORT.md` **A11** (clôture initiale du 2026-12-03) et **A15/A16** (arrêt,
> checklist) ; `TICKET_P4A_LAN_01.md` §9.4 (verdict OK) ; `CHECKLIST_REPRISE_P4A_LAN_01.md` ;
> `ROADMAP.md` Phase 4 ; `TEST_PROTOCOL_P4A_05.md` §9–§10.
>
> **Portée** : décision et mode opératoire. **Aucune exécution** : les commandes sont proposées,
> pas lancées.

---

## 0. En une page

- **[DÉCISION] (A11, 2026-12-03)** : la phase 4a est **déjà close avec dérogations**, sur la base
  du protocole solo `TEST_PROTOCOL_P4A_05.md` (commit `69d3250`). Le **volet LAN** y était une
  dérogation **à prononcer**, pas un blocage oublié.
- **[FAIT]** `P4A-LAN-01` a couvert ce volet LAN **mono-client** : serveur dédié, identité, GUI,
  six ordres, deux refus, redémarrage, M8/M9. Verdict **OK** au §9.4, **aucun blocker**.
- **[DÉCISION] (2026-12-06)** : l'utilisateur accepte les limites **L1–L9** et clôt la partie
  (option **A**). La clôture A11 est confirmée, la dérogation LAN mono-client est levée. Détail
  signé au §3 ; **D3–D5** restent en attente.
- **[FAIT]** Le nettoyage n'est pas fait : sonde `ChunkLoadProbe` toujours dans `src/` et dans le
  jar installé (`d80ddc43…`), `level-name=world-p4a-lan`, `ownerOfflinePolicy=STAY`.
- **[FAIT]** Un jar **propre** existe déjà : `build/libs/miyabicompanions-65cdf6d.jar`
  (197 888 o, SHA `8b9d740c…`), **sans** `ChunkLoadProbe`, et **fonctionnellement identique à
  HEAD** (entre `65cdf6d` et `34e5d3c`, seuls `RAPPORT.md` et `TEST_PROTOCOL_P4A_05.md` changent).

| Point | État |
|---|---|
| Accepter les limites L1–L9 et confirmer la clôture | **[DÉCISION]** 2026-12-06 (§3) |
| Accepter « LAN = serveur dédié mono-joueur » comme couverture 4a | **[DÉCISION]** via L3 (§4) |
| Retirer la sonde et choisir le jar (J1 ou J2) | **[PROPOSITION]** — D3 en attente |
| Autoriser `mods/` serveur et la configuration | **[PROPOSITION]** — D4 en attente |
| Autoriser la modification de l'instance client | **[PROPOSITION]** — D5 en attente |

---

## 1. Historique exact de la clôture

| Date | Événement | Statut |
|---|---|---|
| 2026-12-03 | `69d3250` « clôture de la phase 4a avec dérogations » ; **A11** consigne la **décision utilisateur** | **[DÉCISION]** |
| 2026-12-03 | Dérogations prononcées : deux clients, preuve 4 (chunks), preuve 5 (spam), cas 10 | **[DÉCISION]** |
| 2026-12-03 | Volet **LAN** proposé en dérogation à prononcer (seul le solo était mesuré) | **[PROPOSITION]** à l'époque |
| 2026-12-05/06 | `P4A-LAN-01` exécuté : sonde, monde neuf, six ordres, refus, redémarrage, M8/M9 | **[FAIT]** |
| 2026-12-06 03:48 | Verdict **OK** (§9.4) sous limites de couverture, aucun blocker | **[FAIT]** |
| 2026-12-06 | Checklist de reprise et arrêt propre ; aucun redémarrage depuis | **[FAIT]** |

**Conséquence** : il ne faut pas réécrire A11. La décision de ce jour est un **addendum de
confirmation**, qui couvre le volet LAN et acte les limites restantes.

---

## 2. Ce que `P4A-LAN-01` ajoute (et n'ajoute pas)

### 2.1 Couvert

| Élément | Preuve | Statut |
|---|---|---|
| Serveur **dédié** GTNH 2.9.2, Java 8, mode hors-ligne | `Done (26.165s)!`, port 25565 | **[FAIT]** |
| Même jar des deux côtés | SHA `d80ddc43…`, un seul `miyabi*` par dossier | **[FAIT]** |
| Identité serveur (`0x18`) reçue par le client | 00:14:21 / 00:15:01 | **[FAIT]** |
| GUI peuplée à ≤ 16 blocs (2 compagnons) | `M` liste 2 | **[FAIT]** |
| Six ordres depuis la GUI | six `[INTENT]` + six `Ack recu : OK` + comportements + pieds de page §8.3 | **[FAIT]** |
| Refus `OUT_OF_RANGE` et `COOLDOWN` | textes et lignes serveur | **[FAIT]** |
| Redémarrage pendant tâche : ni doublon ni perte, tâche non reprise | M9, `[CHUNK]` nul | **[FAIT]** |
| Garde de cible non chargée (M8) | 0/94 s, compagnon immobile, contrôle `(6,-1)` | **[FAIT]**, réserve L8 |
| Aucun `[CHUNK]` attribuable sur M2–M9 | sonde temporaire | **[FAIT]** |

### 2.2 Non couvert

- **Deux clients simultanés**, `NOT_OWNER`, courses à deux, campagne **4b** : **N/A par
  dérogation** §10.1, non testés.
- **`NOT_FOUND`** : seule tentative de course, **non observée**. Ce n'est pas un échec ; c'est une
  **limite de couverture**.
- **Vrai réseau multi-machines** : latence, pertes, reconnexions ne sont pas mesurées.
- **Performance** : aucune mesure de TPS, budget scheduler ou 16 compagnons.
- **Soak** : un seul cycle de redémarrage, pas une campagne longue ni plusieurs dimensions actives.

---

## 3. Décision signée — 2026-12-06

- **[DÉCISION] Utilisateur, 2026-12-06** : « Cloturons cxette paertie en acceptant les limites
  eventuelles. » (citation exacte). Interprétation retenue : **option A** du §3.1 ; l'acceptation
  des limites couvre **L3**, donc **D2**.

> **[DÉCISION] — Phase 4a close (confirmation).**
> La clôture du **2026-12-03** (A11) est **confirmée**. Le **volet LAN** est couvert pour un
> **serveur dédié mono-joueur** par `P4A-LAN-01` (verdict **OK** du **2026-12-06**). Les limites
> **L1 à L9** du §4 sont **acceptées** comme limites de couverture ; elles ne bloquent ni les six
> ordres, ni le garde de cible non chargée, ni le redémarrage. La **4b** n'est **pas** ouverte par
> cette décision ; elle reste un chantier distinct.

### 3.1 Variantes

| Option | Contenu | Effet |
|---|---|---|
| **A (recommandée)** | Confirmer A11 + accepter L1–L9 + lever la dérogation LAN mono-client | 4a close, sans rouvrir de test |
| **B** | Idem A, mais ouvrir un ticket `P4A-NOTFOUND-01` pour fermer `NOT_FOUND` par harnais | 4a close ; couverture des refus améliorée plus tard, hors 4a |
| **C** | Rouvrir 4a pour exiger deux clients / `NOT_OWNER` | Contredit la dérogation §10.1 et exige un second compte ; **non recommandé** |

---

## 4. Limites à accepter

> **Les neuf limites L1–L9 sont acceptées le 2026-12-06 (D1).** Chaque limite est **constatée**,
> pas supposée. « Pour la lever » indique le moyen, pas une obligation.

| ID | Limite | Constat / preuve | Effet si acceptée | Pour la lever |
|---|---|---|---|---|
| **L1** | `NOT_FOUND` non vérifié | Course perdue ; aucun `[NET] Ordre refuse (NOT_FOUND)` ni `Ack NOT_FOUND` ; §9.2 dit que ce n'est pas une condition de PARTIEL | Les autres refus restent prouvés ; la couverture des dix codes reste partielle | Harnais client qui envoie le paquet après un `debug despawn`, ou GUI qui garde la ligne |
| **L2** | Deux clients / `NOT_OWNER` / campagne 4b non testés | Dérogation §10.1 du 2026-12-03, non rouverte | 4a close pour un joueur ; **4b non satisfaite** | Second compte + client + protocole deux clients |
| **L3** | « LAN » = serveur dédié, **un seul joueur** | Interprétation §0.3 du ticket ; ticket approuvé et exécuté, mais aucune ligne `[DÉCISION]` ne reprend §0.3 mot pour mot | Le critère `ROADMAP` « solo **et** LAN » est couvert pour le chemin dédié mono-client | Second client (recoupe L2) |
| **L4** | GUI validée à ≤ 16 blocs, pas à 32 | `M` vide à ~32 blocs, 2 lignes à ≤ 16 ; cohérent avec le chargement des entités | La GUI n'est pas prouvée au-delà de la portée d'affichage | Rejouer à 32 blocs avec capture |
| **L5** | Preuve chunk **datée** par une sonde temporaire | `ChunkLoadProbe` non commitée ; jar `d80ddc43…` ; sans archive, M8/M9 ne sont pas reproductibles | La preuve vaut pour ce jar et ce SHA ; pas de mesure permanente | Archiver patch + jar (§5.2), ou rendre la sonde permanente (hors 4a) |
| **L6** | Un seul cycle de redémarrage | M9 après l'arrêt/relance du 2026-12-06 ; pas de soak | Pas de preuve de stabilité longue | Campagne de cycles, ticket séparé |
| **L7** | Aucune mesure de performance | Aucun TPS/budget/16 compagnons dans ce ticket | 4a « jouable », pas « durcie » | Mesures 4b |
| **L8** | M8 : preuve **au contrôle**, pas pendant toute la fenêtre | 0/94 s, immobilité 78 s, contrôle `[CHUNK] #1 (6,-1)` à 03:37:26 ; garde `blockExists` non journalisé | Le garde est jugé conforme avec réserve de mesure | Instrumenter le garde ou répéter avec plusieurs contrôles |
| **L9** | Latence/pertes d'un vrai réseau non mesurées | Client et serveur sur la même machine (`172.16.3.14`/localhost) | Le chemin réseau réel (handshake, paquets, thread) est prouvé ; pas la qualité de lien | Deux machines, mesure de latence/pertes |

**Point particulier — `b2fc`** : **[FAIT]** son profil est `UNLOAD` (dernière position
`(279,87,11)`), sans entité ni revendication ; ce n'est **pas** une perte. **[HYPOTHÈSE]** il sera
recréé quand le chunk `(17,0)` sera chargé. Ce point ne bloque pas la clôture : la persistance est
prouvée par les 4 profils et l'absence de doublon ; seule la **recréation après redémarrage** n'a
pas été observée.

---

## 5. Plan de retrait de la sonde et remise en état

### 5.0 Principes

1. **Aucune suppression du monde** `world-p4a-lan` : c'est une pièce de preuve.
2. **Aucun `git checkout --`, `restore`, `reset`** : retrait **manuel** des sept edits, ou
   autorisation nominative explicite (AGENTS §7).
3. **Sauvegarder avant de modifier** : patch, source de la sonde, jar de sonde, configuration
   actuelle.
4. **Serveur arrêté et client fermé** avant toute copie de jar ou modification de configuration.
5. **Un seul `miyabi*` par dossier**, **même SHA des deux côtés** ; jamais un `-dev.jar`.
6. **Aucun commit** sans ordre distinct.

### 5.1 P0 — Préconditions (à vérifier, pas à supposer)

```bash
tasklist | grep -i java.exe                 # attendu : rien
netstat -ano | grep ':25565' | grep -i listening   # attendu : rien
git branch --show-current                   # attendu : master
git log -1 --oneline                        # attendu : 34e5d3c
git status --short                          # attendu : RAPPORT.md M + docs non suivis + sonde
```

- **[FAIT]** au 2026-12-06 : aucun `java.exe`, aucune écoute 25565, `master`, HEAD `34e5d3c`.
- Le client GTNH doit être **fermé** avant de remplacer son jar (sinon le fichier est verrouillé
  sous Windows).

### 5.2 P1 — Archiver la preuve avant retrait

```bash
cd "C:/Users/Ulrich/Documents/Projet par défaut/MOD MIYABI"

git diff -- \
  src/main/java/com/miyabi/companions/command/CommandMiyabi.java \
  src/main/java/com/miyabi/companions/lifecycle/CompanionLifecycleHandler.java \
  > server-t4-t6/backups/p4a-lan-01/sonde-p4a-lan-01.patch
sha256sum server-t4-t6/backups/p4a-lan-01/sonde-p4a-lan-01.patch

cp -n src/main/java/com/miyabi/companions/lifecycle/ChunkLoadProbe.java \
      server-t4-t6/backups/p4a-lan-01/ChunkLoadProbe.java.txt
sha256sum server-t4-t6/backups/p4a-lan-01/ChunkLoadProbe.java.txt

cp -n "server-t4-t6/server/mods/miyabicompanions-34e5d3c-master+34e5d3c56d-dirty.jar" \
      server-t4-t6/backups/p4a-lan-01/server-probe-d80ddc43.jar
sha256sum server-t4-t6/backups/p4a-lan-01/server-probe-d80ddc43.jar   # attendu : d80ddc43…
```

- Le `git diff` est **restreint aux deux fichiers** de la sonde : il n'embarque pas
  `RAPPORT.md` (modifié par les addenda).
- `ChunkLoadProbe.java` est **non suivi** : il n'apparaît pas dans `git diff`, d'où la copie
  séparée.
- **[FAIT]** les preuves M8/M9 sont déjà copiées dans
  `server-t4-t6/backups/p4a-lan-01/logs/` (`PREUVES-M8.md`, `PREUVES-REFUS-M9.md`) et le README
  de sauvegarde documente le jar de sonde.

### 5.3 P2 — Retirer le code (manuel)

#### 5.3.1 `ChunkLoadProbe.java`

```bash
rm src/main/java/com/miyabi/companions/lifecycle/ChunkLoadProbe.java
```

- Le fichier est **non suivi** : sa suppression ne touche aucun commit.
- Aucune autre classe ne doit le référencer après le §5.3.2–§5.3.3.

#### 5.3.2 `CommandMiyabi.java` — sept retraits

| # | Élément | Ce qui disparaît |
|---|---|---|
| 1 | Import | `import com.miyabi.companions.lifecycle.ChunkLoadProbe;` |
| 2 | Constante | `SUB_CHUNKS` et son commentaire « Compteur temporaire… » |
| 3 | Usage | `|chunks` dans la chaîne de `getCommandUsage` |
| 4 | Branche | `else if (SUB_CHUNKS.equalsIgnoreCase(args[1])) { debugChunks(sender, args); }` |
| 5 | Méthode | `debugChunks(...)` et son bloc de javadoc |
| 6 | Complétion (liste) | `SUB_CHUNKS` ajouté après `SUB_SIMULATE` |
| 7 | Complétion (branche) | `if (SUB_CHUNKS.equalsIgnoreCase(args[1])) { return getListOfStringsMatchingLastWord(args, "status", "reset", "off"); }` |

> Ne pas toucher aux autres sous-commandes (`profile`, `profiles`, `owner`, `nearby`, `stats`,
> `scan`, `lifecycle`, `despawn`, `needs`, `event`, `simulate`) ni à leurs complétions.

#### 5.3.3 `CompanionLifecycleHandler.java` — un retrait

- Retirer la ligne `ChunkLoadProbe.record(event.world, event.getChunk());` dans `onChunkLoad`.
- Conserver `Chunk chunk = event.getChunk();` et `lifecycle.onChunkLoad(event.world, chunk);`.

### 5.4 P3 — Vérifier l'absence de résidu

```bash
grep -rn "ChunkLoadProbe\|SUB_CHUNKS\|debug chunks" src/ || echo "aucun residu"
git diff --stat          # attendu : RAPPORT.md seul côté suivi
git status --short       # attendu : plus de M sur CommandMiyabi / Handler
```

- **[FAIT]** attendu : `grep` muet, `git diff --stat` ne liste que `RAPPORT.md` (les documents
  sont non suivis), et les deux fichiers Java ne sont plus modifiés.
- Si `git diff` montre encore une différence dans ces fichiers : la comparer au patch archivé
  avant d'aller plus loin ; ne pas utiliser `git checkout`.

### 5.5 P4 — Choisir le jar de remise en état

#### Option J1 (recommandée) — réinstaller le jar propre déjà construit

```bash
sha256sum build/libs/miyabicompanions-65cdf6d.jar
# attendu : 8b9d740c45278667375e6a475f2d73f50ccc3a97c0264f753e9da51205ae0e20

unzip -l build/libs/miyabicompanions-65cdf6d.jar | grep -c ChunkLoadProbe
# attendu : 0

unzip -p build/libs/miyabicompanions-65cdf6d.jar \
  com/miyabi/companions/MiyabiCompanions.class > /tmp/MiyabiCompanions.class
javap -verbose /tmp/MiyabiCompanions.class | grep major   # attendu : major version: 52
```

- **[FAIT]** `65cdf6d` est un **ancêtre de HEAD** ; entre `65cdf6d` et `34e5d3c`, seuls
  `RAPPORT.md` et `TEST_PROTOCOL_P4A_05.md` changent : le **code est identique**.
- **[FAIT]** ce jar est propre (aucun `ChunkLoadProbe`), 197 888 o.
- Avantage : **aucun rebuild**, donc aucun risque de reformatage ou de jar inattendu.

#### Option J2 — reconstruire après retrait

```bash
./gradlew spotlessApply build --offline
JAR=$(ls -t build/libs/miyabicompanions-*.jar | grep -v -e '-dev\.jar$' -e '-sources\.jar$' | head -1)
echo "$JAR"
sha256sum "$JAR"
unzip -l "$JAR" | grep -c ChunkLoadProbe        # attendu : 0
unzip -p "$JAR" com/miyabi/companions/MiyabiCompanions.class > /tmp/M.class
javap -verbose /tmp/M.class | grep major        # attendu : 52
```

- Le nom contiendra probablement `-dirty` (RAPPORT modifié) : **le nom ne prouve rien**, seul le
  SHA et l'absence de `ChunkLoadProbe` comptent.
- Avantage : jar construit depuis l'arbre nettoyé. Inconvénient : dépend de Gradle et de
  `spotlessApply`, qui peut reformater d'autres fichiers (à vérifier dans `git status`).

> **Décision D3** : J1 ou J2. Recommandation : **J1**, car le code est identique et le jar est
> déjà vérifié.

### 5.6 P5/P6 — Installer des deux côtés

#### Serveur (autorisation à donner)

```bash
cd server-t4-t6/server/mods
mv "miyabicompanions-34e5d3c-master+34e5d3c56d-dirty.jar" \
   ../../backups/p4a-lan-01/server-probe-d80ddc43.jar   # ou conserver la copie déjà faite
cp -n ../../../build/libs/miyabicompanions-65cdf6d.jar .   # J1
ls | grep -ci miyabi            # attendu : 1
sha256sum miyabi*.jar           # attendu : 8b9d740c… (J1) ou le SHA du build J2
```

#### Client (autorisation **séparée**, instance `GTNH P4A-05` uniquement)

```bash
MODS="$APPDATA/PrismLauncher/instances/GTNH P4A-05/.minecraft/mods"
ls "$MODS" | grep -ci miyabi    # attendu : 1
sha256sum "$MODS"/miyabi*.jar   # doit être identique au serveur
```

- **Ne jamais** toucher l'instance principale `GT New Horizons 2.9.2`.
- Client fermé avant remplacement. Si le SHA diffère du serveur : **ne pas se connecter**.
- La chaîne de version FML doit rester identique des deux côtés : même fichier, même SHA.

### 5.7 P7 — Restaurer la configuration d'origine

**Valeurs d'origine [FAIT]** (sauvegardes `*.orig`) :

| Fichier | Clé | Avant P4 | Pendant P4 |
|---|---|---|---|
| `server-t4-t6/server/server.properties` | `level-name` | `world-p3-10` | `world-p4a-lan` |
| `server-t4-t6/server/config/miyabicompanions.cfg` | `S:ownerOfflinePolicy` | `GO_HOME` | `STAY` |

**Méthode recommandée** : modifier **seulement ces deux clés**, pas remplacer les fichiers entiers
par les `.orig` (d'autres champs ont pu changer entre le 2 et le 6 décembre). Une édition par
l'éditeur (ou `str_replace`) est préférable à `sed -i` sous Git Bash, qui peut normaliser les fins
de ligne du fichier touché ; Java lit LF et CRLF, mais autant éviter un diff parasite.

```bash
cd server-t4-t6/server
cp -n server.properties server.properties.bak-20261206
cp -n config/miyabicompanions.cfg config/miyabicompanions.cfg.bak-20261206

sed -i 's/^level-name=.*/level-name=world-p3-10/' server.properties
sed -i 's/^\( *\)S:ownerOfflinePolicy=.*/\1S:ownerOfflinePolicy=GO_HOME/' config/miyabicompanions.cfg

grep -E '^level-name=' server.properties          # attendu : world-p3-10
grep -E 'ownerOfflinePolicy' config/miyabicompanions.cfg   # attendu : GO_HOME
```

- **Ne pas** supprimer `world-p4a-lan`, son `.dat`, `session.lock` ni `gui/`.
- **Ne pas** toucher `eula.txt`, `online-mode`, `server-port`, `view-distance`.
- `session.lock` (8 o, mtime 01:36:05) appartient à `world-p4a-lan` ; il reste en place. Après
  retour à `world-p3-10`, il n'est plus consulté. Ne jamais le supprimer « par précaution ».
- **[FAIT]** le retour à `world-p3-10` change le `.dat` actif : le prochain démarrage lira
  `world-p3-10/data/miyabi_companions.dat` (63 profils au dernier état connu), pas les 4 profils
  de `world-p4a-lan`. Ces deux états restent séparés et conservés.

### 5.8 P8 — Contrôles finaux

```bash
gzip -t server-t4-t6/server/world-p4a-lan/data/miyabi_companions.dat   # silence = OK
sha256sum server-t4-t6/server/world-p4a-lan/data/miyabi_companions.dat # attendu : d4789015…
git status --short
git diff --stat
```

- **[FAIT]** attendu : `.dat` inchangé (`d4789015…`), car aucun serveur n'a tourné depuis l'arrêt.
- Git : `RAPPORT.md` modifié (addenda), `P4A_CLOTURE.md`, `CHECKLIST_…`, `TICKET_…` non suivis ;
  **aucun commit**.
- **[PROPOSITION]** consigner dans A18 les SHA installés, les valeurs de configuration et l'état
  Git. Aucun démarrage n'est nécessaire pour clore ; un démarrage de contrôle reste une
  autorisation distincte.

### 5.9 Retour arrière

1. Réinstaller `server-probe-d80ddc43.jar` (SHA `d80ddc43…`) dans `server-t4-t6/server/mods/`.
2. Réappliquer `sonde-p4a-lan-01.patch` (`git apply`) et recopier `ChunkLoadProbe.java.txt` sous
   `src/main/java/com/miyabi/companions/lifecycle/ChunkLoadProbe.java`.
3. Restaurer `server.properties.bak-20261206` et `miyabicompanions.cfg.bak-20261206` (ou
   `*.current` de `backups/p4a-lan-01/`, qui portent `world-p4a-lan` / `STAY`).
4. Vérifier les SHA et l'unicité des `miyabi*`.

### 5.10 Ce que ce plan ne fait pas

- Aucun démarrage de serveur ou de client.
- Aucune suppression de monde, de `.dat` ou de `session.lock`.
- Aucun commit, staging, push, fetch, merge ou rebase.
- Aucune correction de `NOT_FOUND`, aucune campagne deux clients, aucun début de 4b.
- Aucune modification du pack GTNH, de l'instance principale ou de `eula.txt`.

---

## 6. Séquence recommandée

| Ordre | Action | Dépend de | Autorisation |
|---|---|---|---|
| 1 | Signer la décision (§3) et accepter L1–L9 | — | **[DÉCISION]** utilisateur |
| 2 | Archiver la sonde (§5.2) | 1 | lecture + copies |
| 3 | Retirer le code (§5.3) et vérifier (§5.4) | 2 | code |
| 4 | Installer le jar propre côté serveur (§5.5–§5.6) | 3 | `mods/` serveur |
| 5 | Installer le même jar côté client (§5.6) | 4 | instance Prism |
| 6 | Restaurer `world-p3-10` / `GO_HOME` (§5.7) | serveur arrêté | configuration |
| 7 | Contrôles finaux et A18 (§5.8) | 2–6 | lecture |
| 8 | (Optionnel, séparé) démarrer pour vérifier `world-p3-10` + `GO_HOME` | 7 | démarrage |

> **Ne pas** enchaîner 4 et 5 avec des jars différents : le client et le serveur doivent porter le
> **même SHA** avant toute connexion.

---

## 7. Risques et parades

| Risque | Conséquence | Parade |
|---|---|---|
| Client et serveur avec des SHA différents | FML refuse la connexion | Vérifier les deux SHA avant connexion ; un seul `miyabi*` par dossier |
| Mauvais jar (`-dev.jar`, `-sources.jar`) | Mod non fonctionnel | Choisir par SHA et par absence de `ChunkLoadProbe`, jamais par nom |
| Retrait incomplet de la sonde | `debug chunks` revient au prochain build | `grep -rn` muet + `unzip -l` sans `ChunkLoadProbe` |
| `git checkout --` utilisé | Perte des autres modifications | Retrait manuel ; `git diff` comparé au patch |
| Remplacement des fichiers de config entiers | Perte de champs modifiés depuis le 2 décembre | Éditer seulement `level-name` et `ownerOfflinePolicy` |
| Suppression de `world-p4a-lan` | Perte de la pièce de preuve | Ne jamais supprimer ; conserver `.dat`, logs, `gui/` |
| `session.lock` supprimé | Perte d'un indice, aucun gain | Le laisser ; ne le renommer qu'en cas de refus au démarrage |
| Build J2 qui reformate | Diff supplémentaire | `git status` après build ; ne pas committer le reformatage |
| Oubli de restaurer `STAY` | Politique hors-ligne inattendue sur `world-p3-10` | `grep` de contrôle après édition |

---

## 8. Décisions

- [x] **D1 — Clôture** : **option A** — A11 confirmée, **L1–L9** acceptées (2026-12-06).
- [x] **D2 — LAN** : accepté — « LAN » couvre le **serveur dédié mono-joueur** (L3).
- [ ] **D3 — Jar** : **J1** (recommandé) ou **J2** — **en attente**.
- [ ] **D4 — Périmètre serveur** : retrait de la sonde, `mods/`, `server.properties`,
      `miyabicompanions.cfg` — **en attente**.
- [ ] **D5 — Client** : jar de l'instance `GTNH P4A-05` — **en attente**.
- [ ] **D6 — Git** : documents non suivis par défaut — **en attente**.

---

## 9. Note pédagogique — ce que le retrait manipule

- **Une classe utilitaire `final` avec `private` constructeur** (`ChunkLoadProbe`) ne s'instancie
  pas : elle ne contient que des champs `static`. En C, ce sont des variables globales et des
  fonctions de fichier ; en Python, un module. La supprimer ne change aucune donnée du monde :
  le compteur vit en mémoire et n'est jamais sauvegardé.
- **Le hook Forge** (`onChunkLoad`) est un callback : Forge appelle la méthode quand un chunk se
  charge. La ligne `ChunkLoadProbe.record(...)` est une **observation** ajoutée avant le traitement
  réel ; la retirer ne modifie pas `lifecycle.onChunkLoad`.
- **La commande** (`debug chunks`) est un simple `if` dans une chaîne de `else if`, avec
  `args[2]` comme sous-action — l'équivalent d'un `argv` en C. Retirer la branche, la constante et
  la complétion suffit ; aucune autre commande n'en dépend.
- **Le SHA-256** est l'empreinte du fichier : deux jars de même nom peuvent différer. C'est
  l'équivalent d'un `md5sum`/`sha256sum` en C ou de `hashlib` en Python ; il prouve **quel** binaire
  tourne, pas seulement son nom.
- **`git diff`** montre les changements suivis ; un fichier **non suivi** (la sonde) n'y figure
  pas. D'où la copie séparée dans §5.2.
- **Pourquoi ne pas utiliser `git checkout --`** : cette commande écrase **tout** le fichier avec
  la version du dernier commit, y compris des modifications légitimes. Le retrait manuel, comparé
  au patch archivé, est réversible et limité aux sept edits.

### Ce que tu dois retenir

Une preuve instrumentée se retire **après** avoir été archivée (patch + jar + logs), et le retour
à l'état nominal se vérifie par des **SHA** et des **grep**, pas par une impression.

### Exercice facultatif

Dans `CommandMiyabi.java`, repère les sept éléments du §5.3.2 et explique, pour chacun, pourquoi
son retrait est nécessaire (indice : import, constante, usage, branche, méthode, deux complétions).
Si l'un d'eux reste, que se passe-t-il à la compilation ou à l'exécution ?

---

## 10. Limites de ce dossier

- **[FAIT]** Aucune commande de ce plan n'a été exécutée. Écritures : ce document, A17
  (préparation) et A18 (décision) de `RAPPORT.md`.
- **[HYPOTHÈSE]** Le jar `65cdf6d` est fonctionnellement identique à HEAD : vérifié par
  `git diff --name-only 65cdf6d 34e5d3c` (deux `.md`), pas par une comparaison de bytecode
  exhaustive.
- **[INCONNU]** L'état du jar côté client au moment de la remise en état (le dossier de l'instance
  n'a pas été relu dans cette préparation) ; la checklist du 2026-12-06 l'avait relevé identique
  au serveur (`d80ddc43…`).
- **[INCONNU]** L'état du dépôt distant : aucun `fetch` n'a été fait.
- La décision finale et toute autorisation restent à l'utilisateur (AGENTS §2, §7, §11).

---

## 11. Addendum — 2026-12-07 — Limite **L1** levée

- **[FAIT]** Le refus `NOT_FOUND` est observé **côté serveur**
  (`server-t4-t6/server/logs/fml-server-latest.log:37458`, 20:49:34) **et acquitté côté client**
  (`.minecraft/logs/fml-client-latest.log:43918`, 20:49:35) :
  `[NET] Ack recu : NOT_FOUND pour 4423320e-8600-4b17-8bc2-1539a63ae99c (total 1)`.
- **[DÉCISION]** Utilisateur, 2026-12-07 : la limite **L1** est **fermée**. Le tableau du §4
  reste inchangé (immuabilité) ; cette section datée le complète, conformément à sa colonne
  « Pour la lever ».
- **[FAIT]** Moyen employé : harnais **H2**, pas la course GUI ; il a été retiré du source depuis
  (commit `dcf2ed9`). Détail : `RAPPORT.md` `INT-20261207-01`, addendum **A4**.
- **[FAIT]** Les huit autres limites (**L2–L9**) restent **acceptées** et inchangées ; la 4b
  n'est pas ouverte par cet addendum.
