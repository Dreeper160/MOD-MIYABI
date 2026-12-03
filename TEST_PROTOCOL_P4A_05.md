# Protocole P4A-05 — GUI d'ordres, corrélation des acquittements et choix du plus proche

> **Statut** : protocole **préparé** le 2026-12-03, **aucun test en jeu exécuté** pour le rédiger.
> Aucun serveur, monde, client, EULA, déploiement ou commit n'a été lancé pour l'établir.
>
> **Cible** : GTNH 2.9.2, Forge 10.13.4.1614, JVM Java 8, bytecode 52.
>
> **Code de référence** : `master` au HEAD `751d6a0` (`751d6a0` poussé), arbre propre au moment de la
> rédaction. Jar de référence : `build/libs/miyabicompanions-7c702b4-master+7c702b4315-dirty.jar`,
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
- le pied de page : attente, réponse corrélée, réponse non corrélée, expiration, largeur ;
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
| P4A-05-03 | Défilement molette et barre (≥ 6 compagnons) | P0 |
| P4A-05-04 | Envoi → « en attente du serveur » puis réponse | P0 |
| P4A-05-05 | Réponse d'un autre ordre : l'attente n'est pas clôturée | P0 |
| P4A-05-06 | Expiration à 5 s | P1 |
| P4A-05-07 | Pied de page long sans débordement | P1 |
| P4A-05-08 | `/miyabi order` sans UUID : le plus proche choisi | P0 |
| P4A-05-09 | Limite de 48 blocs et filtre de dimension | P0 |
| P4A-05-10 | Compagnon d'un autre joueur ignoré | P1 / N/A |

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

Avec au moins 6 compagnons (ou une fenêtre réduite) :

1. molette vers le bas : une ligne à la fois, la barre apparaît à droite dès que la liste déborde ;
2. la barre est absente quand tout tient ;
3. la dernière ligne reste sélectionnable et visible en butée basse.

### P4A-05-04 — Envoi et réponse corrélée (P0)

Sélectionner un compagnon, cliquer « Suivre ». **Attendu** : le pied de page affiche d'abord
« Ordre envoyé : Suivre (en attente du serveur) », puis, à l'arrivée de l'acquittement (moins d'une
seconde), « Réponse du serveur : Suivre — accepté ». Consigner les deux textes et la latence perçue.

### P4A-05-05 — Réponse non corrélée (P0)

Cliquer « Suivre » puis, aussitôt (dans la même seconde), « Se reposer » sur le **même** compagnon.
Le serveur applique un délai de 20 ticks : la seconde demande reçoit `COOLDOWN`.

**Attendu** : la ligne passe à « Réponse du serveur : ce n'est pas… / patientez un instant » (motif
`COOLDOWN`), mais l'attente de « Se reposer » n'est **pas** close par un acquittement qui concerne
« Suivre ». Vérifier précisément quel ordre est nommé dans la ligne.

### P4A-05-06 — Expiration à 5 s (P1)

Reproduire P4A-05-05, puis ne plus rien cliquer pendant 6 s. **Attendu** : après 5 000 ms, le pied
de page cesse d'afficher « en attente » et affiche « Pas de réponse pour l'ordre : <ordre> ».
Noter le délai observé (chronomètre, à ± 0,5 s).

> Limite : sans perte réelle d'acquittement, ce cas s'obtient par le désaccord d'ordre ci-dessus.
> Un acquittement réellement perdu (serveur surchargé) est **non reproductible à volonté**.

### P4A-05-07 — Pied de page long (P1)

Provoquer un refus verbeux : ordre envoyé pour un compagnon qui n'appartient pas au joueur
(`/miyabi order rest <uuid>` sur le compagnon d'un autre compte). **Attendu** : la ligne
« Réponse du serveur : ce n'est pas votre compagnon » tient dans le panneau ; si elle ne tient pas,
le repli affiche le motif seul, sans jamais dépasser le bord droit. Vérifier aussi en GUI scale 1 et
en fenêtre réduite. **N/A** sans second compte.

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
- L'expiration à 5 s ne sera observée qu'indirectement (désaccord d'ordre), pas sur un acquittement
  réellement perdu.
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
| P4A-05-03 |  | client | molette haut/bas ; butée | barre visible : oui/non ; lignes défilées : … ; dernière ligne sélectionnable : oui/non |  |
| P4A-05-04 |  | client | clic « Suivre » | « Ordre envoyé : Suivre (en attente du serveur) » puis « … » en … ms |  |
| P4A-05-05 |  | client | « Suivre » puis « Se reposer » aussitôt | pied de page : « … » ; ordre nommé : … ; attente close : oui/non |  |
| P4A-05-06 |  | client | attendre 6 s après P4A-05-05 | « Pas de réponse pour l'ordre : … » à +… s |  |
| P4A-05-07 |  | client | `/miyabi order rest <uuid autre joueur>` | ligne affichée : « … » ; débordement : oui/non ; repli motif seul : oui/non |  |
| P4A-05-08 |  | client + serveur | `/miyabi order stay` (5 et 30 blocs) | profil nommé : … ; plus proche : oui/non ; distances inversées → … |  |
| P4A-05-09 |  | client + serveur | `> 48` blocs ; à 47 blocs ; autre dimension | refus : « … » ; accepté à 47 : oui/non ; compagnon d'une autre dimension choisi : oui/non |  |
| P4A-05-10 |  | client + serveur | second compte, `/miyabi order stay` | compagnon de A choisi : oui/non ; motif : … |  |

Statuts autorisés : **OK**, **ÉCHEC**, **PARTIEL** (préciser), **N/A** (justifier), vide = non vérifié.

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
