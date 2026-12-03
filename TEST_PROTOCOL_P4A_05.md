# Protocole P4A-05 — GUI d'ordres, corrélation des acquittements et choix du plus proche

> **Statut** : protocole **préparé** le 2026-12-03, **aucun test en jeu exécuté** pour le rédiger.
> Aucun serveur, monde, client, EULA, déploiement ou commit n'a été lancé pour l'établir.
>
> **Cible** : GTNH 2.9.2, Forge 10.13.4.1614, JVM Java 8, bytecode 52.
>
> **Code de référence** : `751d6a0` — aucun fichier de `src/` n'a changé depuis (vérifiable par
> `git log --oneline -- src/`). Ce document a été révisé le 2026-12-03 après audit : le HEAD courant
> peut lui être postérieur, seul le code de `src/` fait foi. Jar de référence :
> `build/libs/miyabicompanions-7c702b4-master+7c702b4315-dirty.jar`,
> **189 863 octets**, SHA-256
> `2059c875a7ff21a1b5204d10f4017bddf7d08416971f5b5dcba09ac6ce9c4064`, bytecode 52.
> Le nom du jar porte encore `7c702b4` (construit avant le commit P4a-05, sources identiques) :
> **revérifier l'empreinte** avant installation, toute reconstruction en produit une autre.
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
- `/miyabi order` sans UUID : sélection du compagnon le plus proche dans la limite de 48 blocs.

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
sha256sum build/libs/miyabicompanions-*.jar
```

Consigner branche, HEAD, état de l'arbre, nom, taille et SHA-256 du jar, puis vérifier le bytecode :

```bash
unzip -p build/libs/<jar> com/miyabi/companions/client/gui/GuiCompanionOrders.class > /tmp/g.class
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
identique à celui consigné dans `RAPPORT.md` (`INT-20261203-05` §E) si le jar est celui livré.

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
| Date et heure de début | |
| Testeur | |
| Mode (solo / serveur dédié) | |
| Instance Prism utilisée | |
| Monde (copie de quel monde ?) | |
| Langue du client | |
| GUI scale | |
| Résolution de la fenêtre | |
| Branche et HEAD (`git log -1 --oneline`) | |
| Arbre propre ? (`git status --short`) | |
| Jar installé (nom) | |
| SHA-256 du jar (`sha256sum`) | |
| Bytecode (`javap -verbose … \| grep major`) | |
| GTNH / Forge / JVM | |
| Nombre de compagnons du joueur | |
| Second compte disponible ? (oui/non) | |

### 9.2 Résultats par cas

| Cas | Heure | Environnement | Action / commande | Sortie clé (texte exact) | Statut |
|---|---|---|---|---|---|
| P4A-05-00 |  | poste de build | `gradlew build --offline`, `sha256sum` | `BUILD SUCCESSFUL` ; jar … o ; SHA-256 … ; bytecode … |  |
| P4A-05-01 |  | client | touche `M`, puis `Échap` | GUI ouverte : oui/non ; monde actif derrière : oui/non |  |
| P4A-05-02 |  | client | reculer de 10 blocs ; clic ligne ; clic marge ; clic hors liste | distance `… m` → `… m` ; sélection avant/après : … |  |
| P4A-05-03 |  | client | molette haut/bas ; butée (`visibleRows + 1` compagnons) | `visibleRows` observé : … ; barre visible : oui/non ; dernière ligne sélectionnable : oui/non |  |
| P4A-05-04 |  | client | clic « Suivre » | réponse : « … » ; attente d'un tick vue : oui/non (**non vue ≠ échec**) |  |
| P4A-05-05 |  | client | « Suivre », puis « Se reposer » sur le même compagnon | ordre nommé : … (attendu : Se reposer) ; « Suivre » affiché après le second clic : oui/non |  |
| P4A-05-06 |  | serveur dédié (facultatif) | clic puis suspension du serveur > 5 s | « Pas de réponse pour l'ordre : … » à +… s ; sinon **N/A** justifié |  |
| P4A-05-07 |  | client | ordre à 49–60 blocs (`OUT_OF_RANGE`) ; deux ordres < 1 s (`COOLDOWN`) | ligne : « … » ; débordement : oui/non ; repli motif seul : oui/non (attendu : non exerçable) |  |
| P4A-05-08 |  | client + serveur | `/miyabi order stay` (5 et 30 blocs) | profil nommé : … ; plus proche : oui/non ; distances inversées → … |  |
| P4A-05-09 |  | client + serveur | `> 48` blocs ; à 47 blocs ; autre dimension | refus : « … » ; accepté à 47 : oui/non ; compagnon d'une autre dimension choisi : oui/non |  |
| P4A-05-10 |  | client + serveur | second compte, `/miyabi order stay` | compagnon de A choisi : oui/non ; motif : … |  |

Statuts autorisés : **OK**, **ÉCHEC**, **PARTIEL** (préciser), **N/A** (justifier), vide = non vérifié.
En cas d'écart entre cette fiche et les fiches §5, **les fiches §5 font foi** : la table ci-dessus en
est le reflet, pas la référence.

### 9.3 Journal des anomalies

| Heure | Cas | Symptôme observé | Extrait de log / capture | Statut |
|---|---|---|---|---|
|  |  |  |  |  |
|  |  |  |  |  |

### 9.4 Clôture de la session

| Champ | Valeur |
|---|---|
| Cas exécutés / prévus | … / 11 |
| Cas OK | |
| Cas en échec ou partiels | |
| Cas non vérifiés (motif) | |
| Logs conservés (chemin) | |
| Verdict proposé | |
| Décision de l'utilisateur (date) | |

> Le verdict proposé n'est pas une validation : seule une décision explicite de l'utilisateur clôt
> le protocole. Aucun cas ne peut être marqué OK sur la seule foi d'un raisonnement ou d'un test
> unitaire.
