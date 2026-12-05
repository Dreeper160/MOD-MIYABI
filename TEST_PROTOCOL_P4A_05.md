# Protocole P4A-05 — GUI d'ordres, corrélation des acquittements et choix du plus proche

> **Statut** : protocole **préparé** le 2026-12-03, **aucun test en jeu exécuté** pour le rédiger ; les observations de la session sont en §9.2 à §9.4.
> Aucun serveur, monde, client, EULA, déploiement ou commit n'a été lancé pour l'établir.
>
> **Cible** : GTNH 2.9.2, Forge 10.13.4.1614, JVM Java 8, bytecode 52.
>
> **Code de référence** : `00a239b` (2026-12-03), qui porte le correctif de vitesse et celui du
> crash `FMLServerStoppedEvent`. Le jar du §9.1 a été construit à 20:26 depuis **exactement ce
> contenu**, alors que HEAD était encore `4d83388` et que six fichiers de `src/` et un test
> n'étaient pas commités : c'est bien ce code-là qui est empaqueté, et il est désormais dans
> l'historique. Seul le code effectivement empaqueté fait foi.
>
> **Jar de référence : voir §9.1**, et **§9.1.1** pour le jar du correctif A16 (2026-12-04) — nom,
> taille et SHA-256 y sont consignés par session ; un jar reconstruit a sa propre empreinte, à
> vérifier avant installation contre la ligne de la session concernée.
>
> **Autorisation requise** : lancer le monde, le serveur, accepter une EULA ou installer le jar dans
> Prism n'est **pas** autorisé par ce document. Chaque étape qui touche l'instance demande un accord
> explicite.
>
> **Ce que ce protocole ne prouve pas** : que le code est correct. Il décrit comment l'observer.

## 1. Objet et limites

Couvre :

- l'ouverture de la GUI par la touche configurée (`M` par défaut) ;
- la liste (contenu, distances, sélection, clic dans la marge, défilement, barre) ;
- le pied de page : réponse au dernier ordre cliqué, largeur, et l'expiration (conditionnée à une perte d'acquittement) ;
- `/miyabi order` sans UUID : sélection du compagnon le plus proche dans la limite de 48 blocs ;
- les **preuves de clôture 4a** (§10) : les six ordres en solo, le thread, les chunks, le spam, le redémarrage en cours de tâche et la matrice des refus ; la preuve à deux clients est **N/A par dérogation** (§10.1).

Ne couvre pas : le HUD, les sons, l'animation, le réseau en conditions dégradées, la persistance,
les clips `sit`/`sleep`, les autres sous-commandes `/miyabi`.

## 2. Prérequis

### 2.1 Build et empreinte (P4A-05-00)

```bash
git branch --show-current
git log -1 --oneline
git status --short
./gradlew build --offline
ls -l build/libs/
# Nom, taille et SHA-256 : voir §9.1 (et §9.1.1 pour le jar A16), source unique par session.
# Ne pas figer un nom ici : plusieurs builds
# cohabitent dans build/libs/, et le `-dev.jar` (noms MCP, pour `runClient`) ne s'installe pas.
# S'il y a plusieurs builds, retenir celui dont le SHA-256 correspond à la ligne §9.1 de la session
# (§9.1.1 pour le jar du correctif A16).
JAR=$(ls -t build/libs/miyabicompanions-*.jar | grep -v -e '-dev\.jar$' -e '-sources\.jar$' | head -1)
echo "$JAR"; sha256sum "$JAR"   # doit rendre le SHA-256 de la ligne §9.1 de la session
```

Consigner branche, HEAD, état de l'arbre, nom, taille et SHA-256 du jar, puis vérifier le bytecode :

```bash
unzip -p "$JAR" com/miyabi/companions/client/gui/GuiCompanionOrders.class > /tmp/g.class
javap -verbose /tmp/g.class | grep major      # attendu : 52
```

### 2.2 Environnement

- instance Prism de test, **jamais** l'instance de jeu principale ;
- monde solo de test, ou serveur dédié de test ; noter lequel (les conclusions ne se transposent pas) ;
- deux compagnons possédés par le joueur, si possible à des distances différentes ;
- un compagnon d'un **autre** joueur (uniquement si un second compte est disponible, sinon les cas
  correspondants sont **N/A**, jamais « réussis par déduction »).

### 2.3 Sauvegarde

Copier le dossier du monde avant les essais (les commandes ci-dessous créent et déplacent des
entités). Aucune sauvegarde n'est modifiée en place.

### 2.4 Lancement sur le poste (à conduire par l'utilisateur)

L'exécution du protocole suppose un joueur aux commandes : elle n'est pas automatisable, et l'agent
ne pilote ni la souris ni le clavier de la machine.

1. **Empreinte** : le `sha256sum` du jar doit rendre exactement le nom, la taille et le SHA-256
   consignés au §9.1 **pour la session** — §9.1.1 pour le jar du correctif A16 (2026-12-04). Cette
   section est la source unique, aucun nom n'est figé ici.
2. **Copie d'instance** : dans Prism, clic droit sur `GT New Horizons 2.9.2` → *Copy Instance*.
   Ne **jamais** ajouter le jar à l'instance de jeu principale.
3. **Retirer l'ancien jar, puis ajouter le nouveau** : l'instance d'origine contient déjà
   `miyabicompanions-p3-10.jar` (constaté le 2026-12-03 : **un seul** fichier `miyabicompanions*`).
   Dans la **copie**, supprimer ou renommer ce fichier, puis *Edit* → *Mods* → *Add* →
   le jar identifié au §9.1 de la session (§9.1.1 pour le correctif A16). Vérifier qu'il ne reste
   **qu'un seul** fichier
   `miyabicompanions*` : deux jars de même `modid` dans Forge 1.7.10 rendent tous les cas non
   concluants. Équivalent manuel :
   `%APPDATA%\PrismLauncher\instances\<copie>\.minecraft\mods\`.
4. **Monde** : copier le dossier du monde de test avant les essais, ou en créer un neuf. Les
   commandes du protocole créent des entités.
5. **Lancement** : entrer dans le monde, noter la version Forge/JVM (`F3`) et le GUI scale
   (*Options → Video Settings*).
6. **Déroulé** : cas §5 dans l'ordre du §6, fiche §9.2 remplie au fur et à mesure, texte exact
   entre guillemets.

> Sans accord explicite, l'agent ne lance ni client, ni monde, ni serveur, et ne modifie pas le
> dossier de l'instance.

### 2.5 Préparer la session (avant le premier cas)

Cinq vérifications, dans cet ordre. Sans elles, la session s'arrête au cas 01 et les résultats sont
invalides sur un build sain.

1. **Ne pas installer le mauvais jar.** `build/libs/` contient plusieurs builds côte à côte : le jar
   réobfusqué (**le bon**, celui du §9.1 de la session, §9.1.1 pour le jar A16), son `-dev.jar`
   (noms MCP, prévu pour `runClient`) et des
   builds antérieurs. Seul le premier s'installe ; le `-dev.jar` n'a pas été testé dans une
   instance, mais rien ne justifie de l'y mettre.
2. **Vérifier le chargement** : écran *Mods* → « Miyabi Companions ». **Le nom du fichier et la
   chaîne de version sont identiques d'un build à l'autre** : eux seuls ne prouvent pas que le bon
   jar est chargé — comparer la taille (ou le SHA-256) du fichier de `mods/` avec le §9.1 de la
   session (§9.1.1 pour le jar du correctif A16). Sinon,
   chercher `miyabi` dans `logs/fml-client-latest.log`. Un mod absent rend tous les cas
   impossibles — ce n'est pas un défaut du code.
3. **Touche** : *Options → Controls*, chercher « Ouvrir les ordres du compagnon ». La touche par
   défaut est `M` ; si GTNH l'occupe déjà, remapper et **noter la touche utilisée** dans §9.2
   (cas 01).
4. **Permission 2** : `/miyabi` exige le niveau OP
   (`getRequiredPermissionLevel` renvoie `2`). En solo : monde créé avec les triches, ou
   *Open to LAN* → *Allow Cheats*. Sans cela, aucune commande `/miyabi` ne passe — y compris
   `/miyabi spawn` : **tous** les cas en jeu (01 à 10) sont bloqués, pas seulement 08 et 09.
5. **Créer les compagnons** : `/miyabi spawn` crée un compagnon devant le joueur. Répéter
   `visibleRows + 1` fois (§5 cas 03) si l'on veut tester le défilement, sinon deux suffisent.
   Noter le nombre obtenu dans §9.1.

> Toutes ces étapes modifient le monde de test, pas celui du serveur : travailler sur une copie
> (§2.3) et jamais sur l'instance de jeu principale.

## 3. Conventions de preuve

Chaque cas consigne : horodatage, action exacte, ce qui est affiché (texte du pied de page entre
guillemets), et, si pertinent, la ligne de log `com.miyabi`. Une capture d'écran est préférable pour
tout ce qui concerne la mise en page. Un cas non exécuté est **non vérifié**, pas « OK ».

## 4. Matrice des cas

| ID | Cas | Priorité |
|---|---|---|
| P4A-05-00 | Build et empreinte | P0 |
| P4A-05-01 | Ouverture par la touche, `Échap` referme | P0 |
| P4A-05-02 | Liste : distances, sélection, clic dans la marge | P0 |
| P4A-05-03 | Défilement molette et barre (une ligne de plus que visible) | P0 |
| P4A-05-04 | Réponse au dernier ordre cliqué (l'attente d'un tick n'est pas exigée) | P0 |
| P4A-05-05 | La réponse affichée correspond au dernier ordre cliqué | P0 |
| P4A-05-06 | Expiration à 5 s — seulement sur perte d'acquittement | N/A par défaut |
| P4A-05-07 | Refus réellement atteignable et largeur du pied de page | P1 |
| P4A-05-08 | `/miyabi order` sans UUID : le plus proche choisi | P0 |
| P4A-05-09 | Limite de 48 blocs et filtre de dimension | P0 |
| P4A-05-10 | Compagnon d'un autre joueur ignoré | P1 / N/A |

En cas d'écart entre cette matrice et les fiches §5, **les fiches §5 font foi** : la matrice en est le
reflet, pas la référence.

## 5. Fiches

### P4A-05-00 — Build et empreinte (P0)

Exécuter §2.1, consigner les valeurs. **Attendu** : `BUILD SUCCESSFUL`, bytecode `52`, SHA-256
identique au SHA-256 de la ligne §9.1 de la session (§9.1.1 pour le jar du correctif A16).

### P4A-05-01 — Ouverture par la touche (P0)

Appuyer sur `M` en jeu. **Attendu** : la GUI « Ordres du compagnon » s'ouvre, le monde continue de
tourner derrière (un mob continue de se déplacer, le temps avance). `Échap` ou « Terminé » referme.

### P4A-05-02 — Liste, distances, sélection (P0)

1. Noter la distance affichée pour chaque compagnon (`X m`), puis reculer de 10 blocs : après un
   rafraîchissement (au plus 1 s), la valeur doit augmenter.
2. Cliquer une ligne : elle se met en surbrillance, les six boutons d'ordre s'activent.
3. Cliquer **sous la dernière ligne** (zone vide entre la liste et le pied de page) : aucune
   sélection ne doit changer. C'est la correction « clic borné ».
4. Cliquer **hors** de la liste, à droite : rien ne change.

### P4A-05-03 — Défilement (P0)

La liste affiche `visibleRows = (height - 110) / 22` lignes : **5** en 427×240, **7** en 480×270,
**11** en 640×360. Il faut donc **`visibleRows + 1` compagnons** (et non « 6 ») ou une fenêtre plus
courte, sinon la liste ne débordera pas et le cas conclura à tort à un échec.

1. molette vers le bas : une ligne à la fois, la barre apparaît à droite dès que la liste déborde ;
2. la barre est absente quand tout tient ;
3. la dernière ligne reste sélectionnable et visible en butée basse.

### P4A-05-04 — Envoi et réponse corrélée (P0)

Sélectionner un compagnon, cliquer « Suivre ». **Attendu** : moins d'une seconde après le clic, le
pied de page affiche « Réponse du serveur : Suivre — accepté » (ou le motif d'un refus éventuel).

> La ligne « Ordre envoyé : Suivre (en attente du serveur) » ne dure qu'un tick (~50 ms) sur un
> serveur local : **ne pas la voir n'est pas un échec**, c'est le comportement attendu. Elle n'est
> observable qu'avec de la latence (serveur distant) ou en capturant l'écran au moment du clic.
> Consigner « vue » ou « non vue », jamais un échec.

### P4A-05-05 — La réponse affichée correspond au dernier ordre cliqué (P0)

Cliquer « Suivre » sur un compagnon, attendre la réponse, puis cliquer « Se reposer » sur le même
compagnon. **Attendu** : après le second clic, la ligne nomme « Se reposer » et jamais « Suivre ».
La ligne d'attente intermédiaire n'est **pas** exigée (voir P4A-05-04).

> **Ce que ce cas ne teste pas** : la garde de corrélation elle-même (même profil + même type +
> postérieur à l'envoi, dans `GuiCompanionOrders.syncAck`). Le serveur acquitte **chaque** ordre reçu
> avec le type de ce message (`MessageCompanionCommand` : `sendAck` en fin de traitement), donc
> l'acquittement correspond toujours au dernier clic, et le pied de page affiche l'attente tant
> qu'elle dure : aucun état intermédiaire n'est observable. La garde protège d'un acquittement en
> retard ou d'un autre ordre ; elle se prouve par revue, ou par un test unitaire à écrire.

### P4A-05-06 — Expiration à 5 s (N/A par défaut)

Ne se déclenche que si l'acquittement **n'arrive pas** : joueur déconnecté entre réception et envoi
(`sendAck` n'envoie rien si `playerNetServerHandler` est nul), paquet perdu, serveur figé.

**Procédure facultative** : sur serveur dédié de test, cliquer un ordre puis empêcher le serveur de
répondre pendant plus de 5 s (suspension de son processus), puis le laisser reprendre. **Attendu** :
passé 5 000 ms, « Pas de réponse pour l'ordre : <ordre> ».

> Sans cette manipulation, marquer **N/A** et le justifier. Attendre 6 s après un clic normal ne
déclenche **jamais** l'expiration : l'acquittement est arrivé et a clos l'attente. C'est un faux
positif classique.

### P4A-05-07 — Refus atteignable et largeur du pied de page (P1)

La GUI ne liste que les compagnons du joueur : `NOT_OWNER` y est **inatteignable**. Et
`/miyabi order` n'émet **aucun** acquittement — il écrit un message de chat (`CommandMiyabi.order`).
Les refus atteignables depuis la GUI sont `OUT_OF_RANGE`, `COOLDOWN`, `BUSY`, `DENIED`,
`LIMIT_REACHED` et, plus rarement, `NOT_FOUND`.

1. **`OUT_OF_RANGE`** : s'éloigner à 49–60 blocs d'un compagnon **encore affiché dans la liste**
   (la GUI ne filtre pas par distance ; que le client le suive encore dépend de `EntityTracker`, non
   vérifié ici) et cliquer « Suivre ». **Attendu** : « Réponse du serveur : Suivre — trop loin »,
   entièrement dans le panneau. S'il n'est plus listé, marquer **N/A** et le noter.
2. **`COOLDOWN`** : cliquer deux ordres différents à moins d'une seconde. **Attendu** : « … —
   patientez un instant ».
3. Refaire en GUI scale 1 et en fenêtre réduite : aucune ligne ne doit dépasser le bord droit.

> Le repli sur le motif seul (`miyabi.gui.ack_code`) n'a **aucun déclencheur atteignable** depuis la
> GUI : les motifs disponibles sont courts. Il reste une garde défensive, non exerçable en jeu, à ne
> pas inscrire comme testée.

### P4A-05-08 — Plus proche sans UUID (P0)

Deux compagnons du joueur, à des distances nettement différentes (par exemple 5 et 30 blocs).

```
/miyabi order stay
```

**Attendu** : le chat nomme le profil du **plus proche** ; l'ordre est accepté pour celui-là, pas
pour l'autre. Répéter en inversant les distances (déplacer un compagnon) après le délai d'un ordre.
Vérifier que la GUI et le chat désignent le même compagnon.

### P4A-05-09 — Limite de 48 blocs et dimension (P0)

1. S'éloigner à plus de 48 blocs de tous les compagnons : `/miyabi order stay` doit répondre
   « aucun compagnon chargé à portée de commande ».
2. Se placer à 47 blocs : l'ordre doit être accepté (borne inclusive).
3. Laisser un compagnon dans une autre dimension : il ne doit jamais être choisi.

### P4A-05-10 — Autre propriétaire (P1 / N/A)

Avec un second compte : `/miyabi order stay` en tant que joueur B ne doit jamais retenir le
compagnon de A. **N/A** si le second compte est indisponible.

## 6. Ordre d'exécution

1. P4A-05-00 (aucun lancement) ;
2. P4A-05-01 → -03 (GUI seule) ;
3. P4A-05-04 → -07 (acquittements) ;
4. P4A-05-08 → -10 (commande serveur).

## 7. Critères d'arrêt

- Tout P0 en échec : arrêter, conserver `logs/latest.log` et les captures, ne rien corriger avant
  diagnostic présenté et accepté.
- Crash ou exception `com.miyabi` : arrêt immédiat, log conservé tel quel.
- Un cas non exécuté est consigné **non vérifié** ; jamais compté comme réussi.

## 8. Ce que ce protocole ne permettra pas de conclure

- Le comportement sur serveur dédié ne se déduit pas d'un test solo, et réciproquement.
- L'expiration à 5 s est **hors d'atteinte** sans perte d'acquittement : par défaut, le cas est
  **N/A**, pas « OK par attente ».
- La garde de corrélation du pied de page n'a **aucun état observable** en jeu : l'acquittement porte
  toujours le type du dernier clic et l'attente masque la réponse. Elle relève de la revue ou d'un
  test unitaire, pas du protocole en jeu.
- Le repli sur le motif seul n'est pas exerçable depuis la GUI (motifs courts) : il n'est prouvé que
  par la mesure de largeur et la revue.
- La largeur du pied de page dépend de la langue et du GUI scale : une seule configuration testée ne
  vaut pas preuve pour les autres.

## 9. Fiche de preuve (à remplir pendant l'exécution)

> À recopier ou compléter telle quelle. **Une case vide n'est pas un succès** : elle vaut
> « non vérifié ». Toute ligne renseignée porte un horodatage et le texte exact observé, entre
> guillemets ; une capture d'écran est jointe pour tout ce qui concerne la mise en page.

### 9.1 Identité de la session

| Champ | Valeur |
|---|---|
| Date et heure de début | instance préparée le 2026-12-03 à 18:58 ; session ouverte à 19:24:44 (début du journal), relancée à 19:34, puis à 20:32 avec le jar corrigé (monde chargé à 20:38:36) |
| Testeur | **Dreeper160** (profil Minecraft, relevé dans `logs/latest.log` à 20:32:39 : `Setting user: Dreeper160`) |
| Mode (solo / serveur dédié) | solo (demandé) |
| Instance Prism utilisée | **`GTNH P4A-05`**, copie de `GT New Horizons 2.9.2` créée le 2026-12-03 (1 175 Mo) ; `mods/` recopié, `miyabicompanions-p3-10.jar` retiré ; jar du mod remplacé le 2026-12-03 à 20:32 — **seul** fichier `miyabi*` de la copie (`ls mods/ \| grep -ci miyabi` → `1`) |
| Monde (copie de quel monde ?) | **`P4`** (`saves/P4`) — copie de test, jamais le monde principal |
| Langue du client | `lang:en_US` (relevé dans `options.txt` de l'instance source) — confirmé à l'écran (libellés anglais « Companion orders », « Follow », « Done » dans la capture du 2026-12-03) |
| GUI scale | `guiScale:2` (`options.txt`) — à confirmer ; `fullscreen:false`, `overrideWidth/Height:0` donc fenêtre non forcée |
| Résolution de la fenêtre | **non relevée** (aucune résolution imposée par Prism) |
| Branche et HEAD (`git log -1 --oneline`) | `master`, `4d83388 P4a-05 : §9.1 renseigné depuis l'instance de test GTNH P4A-05` **au moment du build (20:26)** ; depuis, le correctif est commité (`00a239b`) ; le HEAD courant se lit par `git log -1`, il n'est pas figé ici |
| Arbre propre ? (`git status --short`) | **non au moment du build** : 6 fichiers `src/` modifiés (correctifs bus FML et vitesse, plus deux commentaires) et 1 test non suivi ; **oui depuis `00a239b`** (2026-12-03) |
| Jar installé (nom) | `miyabicompanions-4d83388-master+4d8338833f-dirty.jar` — **190 188 octets**. Le nom est celui du jar précédent : c'est la taille (ou le SHA) qui distingue les deux, pas le menu Mods |
| SHA-256 du jar (`sha256sum`) | `4ae23e8db53e99d0c493bf500d96e9ba0e61181a097fccae5f2ad372594c6d66` (vérifié deux fois le 2026-12-03 à 20:32 : sur `build/libs/` et sur la copie installée dans `mods/`) |
| Bytecode (`javap -verbose … \| grep major`) | `52` (vérifié sur `EntityCompanion` extrait du jar installé) |
| GTNH / Forge / JVM | GTNH 2.9.2 / Forge **10.13.4.1614** (`mmc-pack.json`) / **Temurin 8.0.512.9** (`instance.cfg`, `JavaPath`) / LWJGL 2.9.4 ; mémoire 2 048–6 144 Mo — lu sur disque, pas encore par `F3` en jeu |
| Nombre de compagnons du joueur | 2 (les deux lignes de la liste, capture du 2026-12-03) |
| Second compte disponible ? (oui/non) | **non** — dérogation du 2026-12-03 (pas de second poste ni de second compte, §10.1) |

### 9.1.1 Jar du correctif A16 (session LAN de la nuit du 4 au 5 décembre 2026)

> Le tableau §9.1 décrit la session **solo** du 2026-12-03 et reste un relevé daté. Le correctif A16
> (`RAPPORT.md`) produit un jar différent : c'est **cette** empreinte qui vaut pour la session de
> test qui suit, et non celle du §9.1.

| Champ | Valeur |
|---|---|
| Jar | `miyabicompanions-7fdba1b-master+7fdba1ba40-dirty.jar` — **197 950 octets** |
| SHA-256 | `2957fc3907d0be9044ba69fa6c45951db3ebb7d1df309c31dfe3c544c25587e5` |
| Bytecode | `52` (`javap -verbose` sur `MessageOwnerIdentity` extrait du jar) |
| Construit le | 2026-12-04, `./gradlew build --offline`, **288 tests, 35 suites, 0 échec** |
| Contenu | trois paquets (`CompanionCommand` `0x01`, `Ack` `0x14`, `OwnerIdentity` `0x18`), enregistrés des deux côtés ; identité serveur envoyée à la connexion |
| À installer | **le même jar** dans `GTNH P4A-05/.minecraft/mods/` **et** dans `server-t4-t6/server/mods/`, après retrait du jar `4d83388…` (190 188 o, `4ae23e8d…`) ; **un seul** `miyabi*` par dossier |
| Preuve attendue | `[NET] Identite envoyee a Dreeper160 : <uuid>` (journal serveur, INFO) et `[NET] Identite du proprietaire recue du serveur : <uuid>` (journal client, INFO), même UUID ; puis `M` liste les compagnons et un ordre acquitte |

### 9.2 Résultats par cas

| Cas | Heure | Environnement | Action / commande | Sortie clé (texte exact) | Statut |
|---|---|---|---|---|---|
| P4A-05-00 | 2026-12-03 18:31 | poste de build (Git Bash, Windows) | `gradlew build --offline`, `sha256sum`, `javap -verbose` | `BUILD SUCCESSFUL` (21 s) ; **274 tests, 31 suites, 0 échec, 0 erreur** ; jar `miyabicompanions-90204cc.jar`, 189 800 o, 135 entrées ; SHA-256 `c14f7fd9…` ; bytecode 52 | **OK** |
| P4A-05-00 | 2026-12-03 20:26 | poste de build (Git Bash, Windows) | `gradlew build --offline`, `sha256sum`, `javap -verbose` — jar reconstruit après le correctif de vitesse | `BUILD SUCCESSFUL` (22 s) ; **276 tests, 32 suites, 0 échec, 0 erreur** (274 + 2 nouveaux) ; jar `miyabicompanions-4d83388-master+4d8338833f-dirty.jar`, **190 188 o** ; SHA-256 `4ae23e8d…` ; bytecode 52 | **OK** (empreinte de la suite de la session ; la ligne de 18:31 reste celle du début de session) |
| P4A-05-01 | 2026-12-03 21:36–22:24 | client, solo | touche `M`, puis `Échap` | déclaration globale du 2026-12-03 : « tous les cas sont validés, tout marche comme prévu » — aucun détail par cas | **OK sur rapport utilisateur** |
| P4A-05-02 | 2026-12-03 21:36–22:24 | client, solo | reculer de 10 blocs ; clic ligne ; clic marge ; clic hors liste | déclaration globale du 2026-12-03 — aucun détail par cas | **OK sur rapport utilisateur** |
| P4A-05-03 | 2026-12-03 21:36–22:24 | client, solo | molette haut/bas ; butée | déclaration globale du 2026-12-03 ; `visibleRows` non noté | **OK sur rapport utilisateur** |
| P4A-05-04 | 2026-12-03 20:40 puis 21:36–22:24 | client, solo | clic « Suivre » depuis la GUI, sur plusieurs compagnons | journaux : `ORDER_FOLLOW` + `Ack recu : OK` à 20:40:28 (profil `45417a55…`), 20:40:37 (profil `3a748f34…`), puis les ordres de l'instantané §9.4 jusqu'à **22:24:47**, acquittés `OK` ; trois clics refusés à 22:24:34, entre deux `REST` (le `WANDER` est acquitté à 22:24:37) ; texte exact du pied de page : **non relevé** | **OK sur rapport utilisateur** (acquittement prouvé ; texte non transcrit) |
| P4A-05-05 | 2026-12-03 22:23:31 – 22:24:37 | client, solo | « Suivre », puis « Se reposer » sur le même compagnon | journaux : **3 `ORDER_REST`** (22:23:31, 22:24:33, 22:24:35) et **1 `ORDER_WANDER`** (22:24:37), tous acquittés `OK` ; libellé du pied de page **non observé** | **OK sur rapport utilisateur** |
| P4A-05-06 | — | — | perte d'acquittement non provoquée | aucune expiration observée ; condition du cas non remplie | **N/A par défaut** |
| P4A-05-07 | 2026-12-03 21:37:32, 21:38:40, 22:06:58, 22:07:00 et 22:24:34 | client, solo | deux ordres à moins d'1 s (`COOLDOWN`) ; éloignement (`OUT_OF_RANGE`) | journaux : `[NET] Ordre refuse (COOLDOWN)` à **21:37:32**, **21:38:40** (×2) et **22:24:34** (×3, type non journalisé, entre deux `REST`) ; **2 `[NET] Ordre refuse (OUT_OF_RANGE)`** à **22:06:58** et **22:07:00**, sans `[INTENT]` ; libellé du pied de page **non observé** | **OK sur rapport utilisateur** |
| P4A-05-08 | 2026-12-03 21:36–22:24 | client + serveur | `/miyabi order follow` sans UUID | déclaration globale du 2026-12-03 ; journaux : voir l'instantané de §9.4, sans distinction entre GUI et commande | **OK sur rapport utilisateur** |
| P4A-05-09 | 2026-12-03 22:06:58 et 22:07:00 | client + serveur | `> 48` blocs ; à 47 blocs ; autre dimension | **2 `[NET] Ordre refuse (OUT_OF_RANGE)`** à 22:06:58 et 22:07:00, sans `[INTENT]` : refus avant l'arbitre ; voie employée et libellé affiché : **non relevés** | **OK sur rapport utilisateur** |
| P4A-05-10 | — | — | second compte, `/miyabi order stay` | dérogation §10.1 : pas de second compte ni de second poste | **N/A — dérogation** |

Statuts autorisés : **OK**, **OK sur rapport utilisateur** (déclaration du testeur, sans observation par cas), **ÉCHEC**, **PARTIEL** (préciser), **N/A** (justifier), vide = non vérifié.

Les heures des cas `01`, `02`, `03` et `08` sont la **fenêtre d'activité déduite des journaux** (21:36–22:24), pas un horodatage par cas : ces cas ne laissent aucune trace.
En cas d'écart entre cette fiche et les fiches §5, **les fiches §5 font foi** : la table ci-dessus en
est le reflet, pas la référence.

### 9.3 Journal des anomalies

| Heure | Cas | Symptôme observé | Extrait de log / capture | Statut |
|---|---|---|---|---|
| 2026-12-03 19:27:49 | avant tout cas | Crash du client au démarrage (`Description: Initializing game`) : `IllegalArgumentException` dans `EventBus.register`, la méthode `CommandQuotaHandler.onServerStopped(FMLServerStoppedEvent)` n'acceptant pas d'événement pour un abonné | `crash-reports/crash-2026-12-03_19.27.49-client.txt`, conservé tel quel ; pile `CommandQuotaHandler.register` → `CommonProxy.init` → `MiyabiCompanions.init` | corrigé avant la relance de 19:34 (3 fichiers : `CommandQuotaHandler`, `MiyabiCompanions`, `CommonProxy` ; build vert, 274 tests le 2026-12-03 à 19:32 ; la suite rejouée à 20:26 les inclut, 276 tests) ; correctif inclus dans le jar courant, non revu par un tiers |
| 2026-12-03 après 19:57 | P4A-05-04 / -05 (« Suivre ») | À l'ordre « Suivre », le compagnon se déplace très vite, « comme s'il se téléportait presque » ; l'acquittement est reçu (`OK`) à chaque clic | Cause : `SharedMonsterAttributes.movementSpeed` laissé au défaut 0,7 alors qu'aucune classe de la hiérarchie ne le fixe ; vitesse ≈ 44 × attr² → ~21 blocs/s. Capture utilisateur (deux compagnons, pied de page) ; jar alors installé (relevé à 19:32, ce fichier n'est plus sur disque) : 189 948 o, SHA `e4718a24…` | corrigé dans le jar installé le 2026-12-03 à 20:32 (0,35 + réapplication au chargement NBT ; 276 tests verts, bytecode 52) — **confirmé par le testeur** (observation visuelle le 2026-12-03, après 20:40 : « le correctif de vitesse marche ») ; aucune vitesse en blocs/s mesurée |

### 9.4 Clôture de la phase 4a

| Champ | Valeur |
|---|---|
| Verdict | **clôturée avec dérogations** — décision de l'utilisateur du 2026-12-03 |
| Cas | **9 OK** (`00`–`05`, `07`–`09`), **dont 8 sur rapport utilisateur** (`01`–`05`, `07`–`09`) · **aucun partiel** · **2 N/A** (`06` par défaut, `10` dérogation) |
| Preuves | 1 **OK sur rapport utilisateur** (six ordres tracés ; comportement rapporté) · 2 et 4 **dérogées** · 3 **OK** (serveur) · 5 **N/A à la main** · 6 **OK** · 7 **partielle** |
| Instantané de référence | **2026-12-03 22:24:47** — **66** `[NET-THREAD]`, **58** `[INTENT]`, **58** `Ack recu : OK`, **6** `COOLDOWN`, **2** `OUT_OF_RANGE` ; ordres : `FOLLOW` **42**, `GO_HOME` **10**, `COME` **2**, `REST` **3**, `WANDER` **1**. Journal de la session précédente, `fml-client-3.log` (19:33–20:12) : **15** `[NET-THREAD]`, **14** `OK`, **1** `COOLDOWN`, `FOLLOW` 6, `STAY` **2** (20:00:47 et 20:00:48), `COME` 2, `GO_HOME` 2, `WANDER` 2. Les autres chiffres du dossier y renvoient. |
| Sessions couvertes | **S1** 19:33–20:12 (`fml-client-3.log`) et **S2** 20:40–22:24 (`fml-client-latest.log`) : 72 ordres acquittés en tout (14 + 58) et 9 refus (1 + 6 `COOLDOWN` + 2 `OUT_OF_RANGE`) — les deux `ORDER_STAY` sont dans S1. |
| Logs conservés (chemin) | `.minecraft\logs\latest.log`, `fml-client-latest.log`, `fml-client-3.log` (session S1), `crash-reports\crash-2026-12-03_19.27.49-client.txt` |
| Limite de la clôture | **LAN non mesuré** : le critère de `ROADMAP.md` (six ordres en solo *et* en LAN) n'est couvert que pour le solo ; l'extension de la dérogation au LAN est **proposée** dans A11, pas encore décidée. |

> Le verdict n'est prononcé qu'ici, par la décision du 2026-12-03, avec les dérogations de §10.1,
> §10.2.3 et §10.2.4. Aucun cas ne peut être marqué OK sur la seule foi d'un raisonnement ou d'un
> test unitaire.

## 10. Preuves de clôture 4a

> **Objet.** `ROADMAP.md` (l. 147-156) énumère les critères d'acceptation de la Phase 4a. Les sections
> §4 à §9 de ce document couvrent la GUI, la corrélation des acquittements et le choix du plus proche ;
> elles ne couvrent **ni** les six ordres, **ni** le thread, **ni** les chunks, **ni** le spam, **ni** le
> redémarrage en cours de tâche, **ni** la matrice complète des refus. Cette section les ajoute avec
> leur mode d'observation.
>
> **Quatre preuves sont renseignées** (1, 3, 6 et 7), dont une partielle (7) ; les autres restent **non vérifiées** ou dérogées
> (§10.2.3, §10.2.4). Un cas non exécuté n'est jamais « OK ».

### 10.1 Dérogation — pas de test à deux clients (2026-12-03)

- **[DÉCISION]** L'utilisateur indique ne pas disposer des moyens de tester à deux clients (pas de second poste ni de second compte à sa disposition). Le critère 4a « les six ordres fonctionnent en solo **et en LAN** » (`ROADMAP.md` l. 147) ne sera donc pas exécuté.
- **[FAIT]** Conséquence : la preuve n° 2 est **N/A par dérogation**, et le code `NOT_OWNER` de la matrice §10.3 reste **N/A**. Aucun cas de ce document ne peut être coché au motif qu'un second client l'aurait fait.
- **[PROPOSITION]** La clôture de la 4a devra donc être prononcée **avec dérogation**, comme la Phase 2 (A21), et le mentionner dans `RAPPORT.md`. `ROADMAP.md` n'est pas modifiée par ce document.
- **[FAIT]** Restent exigibles sans second client : preuves 1 et 3 à 7.

### 10.2 Les sept preuves

| # | Preuve exigée | Mode d'observation | Statut au 2026-12-03 |
|---|---|---|---|
| 1 | Six ordres en solo | §10.2.1 | **OK sur rapport utilisateur** : six ordres tracés — `STAY` dans `fml-client-3.log` (20:00:47 et 20:00:48, build installé à 19:32 ; nom identique au jar final, taille et SHA en §9.3), les autres dans l'instantané §9.4 ; le journal prouve l'envoi, l'acquittement et l'installation, pas que le compagnon reste immobile |
| 2 | Six ordres à deux clients | — | **N/A — dérogation §10.1** |
| 3 | Thread de `onMessage` | §10.2.2 | **OK** côté serveur : voir l'instantané §9.4 (`[NET-THREAD] … "Server thread"`) ; volet client non observable |
| 4 | Aucun chunk chargé par un ordre ou une tâche | §10.2.3 | **N/A faute d'instrumentation** : `F3` ne compte que les renderers du client, aucun compteur de `ChunkEvent.Load` n'est exposé |
| 5 | Spam léger | §10.2.4 | **N/A à la main** : il faudrait plus de 10 ordres/s soutenus, hors de portée de clics humains |
| 6 | Redémarrage pendant une tâche | §10.2.5 | **OK sur rapport utilisateur** : pas de doublon, pas de crash ; un compagnon qui suivait ne suit plus au retour — comportement **accepté** le 2026-12-03 |
| 7 | Matrice des refus | §10.3 | **partiel** : `COOLDOWN` et `OUT_OF_RANGE` tracés (horodatages et détails : §9.2 cas `07`) ; deux codes sur dix, les autres hors de portée |

#### 10.2.1 Six ordres, en solo

Un ordre par ligne, donné **depuis la GUI** (touche `M`, §2.5) et, pour au moins un d'entre eux, depuis `/miyabi order <ordre> [uuid]` (§5). Le pied de page doit afficher `… — accepted` (`… — accepté` si la langue est `fr_FR`) et le journal une ligne `[INTENT]` portant l'intention correspondante.

| Ordre | Préparation | Attendu |
|---|---|---|
| Suivre (`follow`) | se placer à 6–20 blocs | il s'approche et s'arrête à ~3 blocs, à vitesse de marche, sans saccade |
| Rester (`stay`) | donner l'ordre, puis s'éloigner de 20 blocs | il ne bouge plus, même hors de vue |
| Venir (`come`) | se placer à 10–30 blocs | il vient jusqu'à ~3 blocs |
| Rentrer (`go_home`) | foyer enregistré | il rejoint le foyer et s'y arrête ; **sans foyer, l'ordre est acquitté `OK` mais aucune tâche n'est installée** (limite connue, à consigner) |
| Se reposer (`rest`) | de jour ou de nuit | il s'assoit ou s'endort, position stable |
| Flâner (`wander`) | terrain dégagé | il se déplace autour de son point d'ancrage sans s'en éloigner |

> Les six identifiants réseau sont `FOLLOW`, `STAY`, `COME`, `GO_HOME`, `REST`, `WANDER` (`CompanionCommandType`). `manger` et `fuir` ne sont **pas** des ordres (D-P4-4) : ne pas les chercher dans la GUI.

#### 10.2.2 Thread de `onMessage`

- **Serveur** : `MessageCompanionCommand.Handler.onMessage` journalise `[NET-THREAD] CompanionCommand de <joueur> recu sur le thread "<nom>"` (`MessageCompanionCommand.java:222`). Attendu : `"Server thread"`, jamais `"Netty …"`. En solo, la ligne apparaît dans `logs/fml-client-latest.log`.
- **Client** : il n'existe **aucun** journal équivalent, le client n'ayant pas de `onMessage` pour cet ordre — il l'émet, il ne le reçoit pas. Le volet client du critère n'est donc pas observable en l'état : le cas est **partiel**, et le compléter demanderait un journal temporaire au point d'envoi, c'est-à-dire une modification de code hors de ce protocole.

#### 10.2.3 Aucun chunk chargé par un ordre ni par une tâche

- Il n'existe **pas** de compteur de `ChunkEvent.Load` exposé, et `/miyabi debug perf` n'existe pas dans ce build. **`F3` ne peut pas prouver ce critère** : la seule ligne de chunks, `C: a/b`, vaut `renderersBeingRendered/renderersLoaded` (`RenderGlobal.getDebugInfoRenders`) et ne compte que les renderers du **client** dans sa distance de rendu. Un chunk chargé par une tâche au-delà n'y apparaît jamais, et le chiffre ne bouge pas si le joueur reste immobile : une mesure « stable » ne prouverait rien.
- **Statut : N/A faute d'instrumentation.** La contre-mesure est un compteur temporaire de `ChunkEvent.Load` (incrément par événement, remis à zéro autour de l'ordre) ; elle demande une autorisation de modification du code et n'est pas faite.
- Ce qui reste observable sans instrumenter, sans valoir preuve du critère : `UNLOADED` n'est pas atteignable en 4a (aucun ordre ne transporte de position, §10.3), et un `follow` ne place jamais le compagnon hors des chunks du joueur.

#### 10.2.4 Spam léger

- Le seau (`BURST = 10`, 10 jetons/s — `CommandRateLimiter`) se remplit **aussi vite** qu'un joueur peut cliquer : à 5 clics par seconde, il consomme 5 jetons et en regagne 5. **Douze clics en deux secondes ne produisent donc aucun `LIMIT_REACHED`** ; il faudrait plus de dix ordres par seconde en moyenne, ce qu'aucun clic humain ne soutient, et que la GUI n'envoie pas automatiquement.
- Conséquence : ce cas est **N/A à la main**. Il se prouve par le test unitaire du seau, ou avec un outil qui émet plus de dix paquets par seconde — aucun n'est disponible ici.
- Ce qui reste observable à la main : en cliquant deux fois à moins d'une seconde sur le **même** compagnon, le second clic reçoit `wait a moment` (`COOLDOWN`) ; c'est le cas `07`, pas celui-ci.

#### 10.2.5 Redémarrage pendant une tâche

- Lancer un `FOLLOW`, marcher, puis **quitter le monde pendant que le compagnon suit** (retour au menu, puis recharger le monde). Le `FOLLOW` est préférable à `GO_HOME`, qui ne fait rien sans foyer enregistré (`BehaviorExecutor` renvoie `false` sans message).
- Contrôles, dans cet ordre : `/miyabi debug profiles` (même nombre qu'avant), `/miyabi debug nearby` (au plus une entité par compagnon), `/miyabi debug profile <uuid>` (entité vivante, chunk `lastKnown`).
- **Piège** : après rechargement, le compagnon peut être dans un chunk non chargé et donc invisible — partir le voir avant de conclure « perdu ».
- Attendu : aucun doublon, aucun crash, profil intact, et **la tâche ne reprend pas** (aucune intention n'est persistée) : ce n'est pas un échec, c'est le comportement de la 4a. Consigner ce qui est observé, pas ce qui est espéré.
- **[FAIT] Observé le 2026-12-03** : après un aller-retour hors du monde, un compagnon en `FOLLOW` ne suit plus ; il reste sur place. **[DÉCISION]** L'utilisateur garde ce comportement — c'est un `STAY` de fait, plus sûr qu'un compagnon qui repart tout seul.
- **[HYPOTHÈSE]** Ce n'est pas la politique hors-ligne qui le produit : `config/miyabicompanions.cfg` porte `ownerOfflinePolicy=GO_HOME`, et cette politique ne fait rien quand aucun foyer n'est enregistré (`BehaviorExecutor` renvoie `false`). L'effet visible vient de l'absence de persistance d'intention. À confirmer par `/miyabi debug profile <uuid>` (foyer enregistré ou non).

### 10.3 Matrice des refus

Ordre de priorité du validateur (`CommandValidator.validate`) : `INVALID` → `LIMIT_REACHED` → `NOT_FOUND` → `NOT_OWNER` → `OUT_OF_RANGE` (dimension, puis distance) → `UNLOADED` → `COOLDOWN` → `OK`. Un ordre cumulant deux défauts renvoie donc **le premier de cette liste**, pas les deux.

La langue de la session est `en_US` (§9.1) : le pied de page suit `miyabi.gui.ack` = `Server reply: %s — %s`. Les libellés sont donnés ci-dessous en anglais, avec leur équivalent `fr_FR` entre parenthèses (les deux fichiers de langue existent).

| Code | Déclencheur | Exerçable en solo | Réponse attendue |
|---|---|---|---|
| `OK` | ordre valide | oui | `Server reply: Follow — accepted` (`Réponse du serveur : Suivre — accepté`) |
| `NOT_FOUND` | course : compagnon déchargé entre l'affichage de la liste et le clic ; `/miyabi order follow <uuid inconnu>` n'émet **aucun** code, il écrit un message de chat et sort | **par course seulement** | `… — companion not found` (`compagnon introuvable`) |
| `NOT_OWNER` | ordre sur le compagnon d'un autre joueur | **non — dérogation §10.1** | `not your companion` (`ce n'est pas votre compagnon`) |
| `OUT_OF_RANGE` | 49–60 blocs (limite 48) ou autre dimension (Nether) | oui | `too far away` (`trop loin`) |
| `UNLOADED` | position cible dans un chunk non chargé | **non atteignable en 4a** : `hasPosition` est toujours faux, ni la GUI (`GuiCompanionOrders:224`) ni `/miyabi order` (`CommandMiyabi:688`) n'envoient de cible | — |
| `COOLDOWN` | deux ordres sur le **même** compagnon à moins d'1 s | oui | `wait a moment` (`patientez un instant`) |
| `LIMIT_REACHED` | plus de dix ordres par seconde soutenus (seau de 10, §10.2.4) | **non à la main** | `too many orders` (`trop d'ordres`) |
| `INVALID` | paquet forgé, UUID nul, type inconnu | **non** (client non modifié) | `invalid request` (`requête invalide`) |
| `BUSY` | réflexe en cours, donc ordre refusé | **non atteignable en 4a** : aucun réflexe n'est installé, `offerReflex` n'a aucun appelant avant 4b | — |
| `DENIED` | refus administratif, après l'arbitre (`CompanionOrderService`) | **N/A** : produit seulement pour `REFUSED_INVALID`, que `submitOrder` ne reçoit jamais (l'intention vient de `toIntent()` et n'est pas nulle) | — |

> Pour observer `COOLDOWN` sans déclencher `LIMIT_REACHED`, deux clics espacés d'environ une demi-seconde suffisent : le seau (10 par seconde) les autorise, l'intervalle par compagnon (1 s) non.
>
> **Quatre codes sont hors de portée en 4a** — `UNLOADED` (aucun ordre ne transporte de position : `withTarget` n'a aucun appelant), `BUSY` (aucun réflexe installé : `offerReflex` n'a aucun appelant), `DENIED` (`REFUSED_INVALID` jamais produit), `LIMIT_REACHED` (seuil de plus de dix ordres par seconde, §10.2.4). Les consigner comme **non atteignables**, jamais comme des échecs. Les trois autres (`OK`, `OUT_OF_RANGE`, `COOLDOWN`) sont exerçables à coup sûr ; `NOT_FOUND` ne l'est que par course, et `NOT_OWNER` / `INVALID` restent N/A (dérogation §10.1 ; client non modifié).
