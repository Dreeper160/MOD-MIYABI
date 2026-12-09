# Session de test unique — C8, C11, plafond de scans, quarantaine

But : couvrir en **une seule session** sur serveur dédié ce qui reste non vérifié, en
**10 à 12 minutes de jeu** (15 minutes avec le démarrage). Aucune sonde temporaire, aucun
fichier de code modifié pendant la session.

À renvoyer à l'agent : les lignes `/miyabi debug perf` demandées, les lignes `WARN` du
serveur, et les deux écarts en ticks de l'étape 5.

## Préparation (hors jeu, 3 à 4 minutes)

1. Construire une fois, dans le dossier du projet :

   ```
   ./gradlew build --offline
   ```

2. Vérifier que `run/server/eula.txt` contient `eula=true`. Ce fichier existe déjà et a été
   accepté par toi lors d'une session précédente ; l'agent ne l'accepte pas à ta place. S'il
   manque, c'est à toi de l'accepter.

3. Terminal A — serveur dédié réel (pas un monde solo en LAN) :

   ```
   ./gradlew runServer --offline
   ```

   Attendre la ligne `Done (…)` dans la console. Laisser ce terminal ouvert : c'est la
   console d'administration.

4. Terminal B — client de développement :

   ```
   ./gradlew runClient --offline
   ```

5. Dans le client : **Multijoueur → Connexion directe → `127.0.0.1`** (port 25565 par
   défaut, `online-mode=false` dans `run/server/server.properties`).

6. Dans la console du serveur, donner les droits au joueur :

   ```
   op <ton_pseudo>
   ```

   Le pseudo est celui affiché dans le client ; il apparaît aussi dans le log du serveur
   à la connexion.

## Étape 0 — état propre et preuve du verrou (1 minute)

a. Dans le chat du jeu :

   ```
   /miyabi debug perf
   ```

   **À lire** : les trois lignes `travail besoins`, `travail émotions`, `travail décision`
   et `quarantaine WARN` doivent afficher `n/d (reset requis)`. Aucune valeur numérique
   avant le reset : c'est la garantie demandée.

b. Ouvrir la fenêtre de mesure et repartir propre :

   ```
   /miyabi debug perf reset
   ```

   **À lire** : `compteurs remis à zéro, fenêtre de mesure ouverte, quarantaines levées`.
   Ce reset lève aussi les quarantaines : c'est le seul retour en jeu après un faux positif.

## Étape 1 — quatre compagnons (2 minutes)

1. Invoquer quatre compagnons :

   ```
   /miyabi spawn
   /miyabi spawn
   /miyabi spawn
   /miyabi spawn
   ```

2. Relever leurs UUID et leurs coordonnées :

   ```
   /miyabi debug profiles
   /miyabi debug nearby
   ```

3. Pour chaque UUID, fixer l'ordre :

   ```
   /miyabi order stay <uuid>
   ```

   **À lire** : quatre lignes `[INTENT] ORDER_STAY installe a <tick>` dans le log du
   serveur, et `4 compagnon(s) à proximité` dans `debug nearby`.

## Étape 2 — plafond de 4 scans par tick (2 minutes)

1. Noter les coordonnées des quatre compagnons (`debug nearby`).

2. Poser quatre zombies à des distances différentes, à partir des coordonnées de chaque
   compagnon. Exemple pour un compagnon à `(100, 64, 200)` :

   ```
   /summon Zombie 103 64 200
   ```

   Faire de même pour les trois autres, à 3, 6, 9 et 12 blocs. Avec quatre profils dans la
   même zone, le senseur doit atteindre son plafond.

3. Attendre 5 secondes, puis :

   ```
   /miyabi debug perf
   ```

   **À lire** :
   - `danger pics : 4 scan(s)/tick` au maximum, jamais plus ;
   - `danger : scans N | entités N | ...` : N augmente ;
   - `danger cache : stockés N | réutilisés N` : le cache sert aussi.

   Si `danger pics` affiche moins de 4, noter la valeur : le plafond n'est pas dépassé,
   mais la simultanéité des quatre scans n'est pas prouvée.

4. **Famine** : avec quatre compagnons et le budget par défaut (2000 µs/tick), aucune
   famine ne peut se produire. Elle exige 100 refus consécutifs pour un même travail, et
   les travaux de quatre profils tiennent dans le budget. Ce point **n'est pas couvert par
   cette session** ; il l'est par le test unitaire
   `forcedWorkResetsTheStarvationCounter`. Ne pas allonger la session pour le chercher.

## Étape 3 — quarantaine provoquée et WARN unique (1 minute)

1. Forcer la quarantaine d'un type :

   ```
   /miyabi debug quarantine émotions
   ```

   **À lire dans le chat** : `quarantaine forcée pour « émotions » ; un seul WARN doit
   apparaître.`

2. **À lire dans la console du serveur** : une seule ligne
   `[Server thread/WARN] ... travail « émotions » en quarantaine ...`.

3. Relancer la même commande :

   ```
   /miyabi debug quarantine émotions
   ```

   **À lire** : `déjà en quarantaine ; aucun nouveau WARN`, et toujours **une seule**
   ligne `WARN` dans le log. C'est le « une fois par épisode ».

4. Lire les compteurs :

   ```
   /miyabi debug perf
   ```

   **À lire** :
   - `quarantaine : émotions` ;
   - `quarantaine WARN : 1 (depuis le dernier reset)` ;
   - `travail émotions : p95 … µs | série max … | mesures …` (la quarantaine a coupé la
     collecte pour ce type, la valeur est celle d'avant la coupe) ;
   - `budget : … | quarantaine N` : `quarantinedSkips` augmente.

**Ne pas reset tout de suite** : le reset suivant est l'étape 4, qui rouvre une fenêtre
propre et lève la quarantaine.

## Étape 4 — délai à 3 blocs, au tick près (3 minutes)

0. Tuer d'abord les quatre zombies de l'étape 2 (`/gamemode 1`, puis frapper), et attendre
   que plus aucune fuite ne soit en cours. Sinon le reset ci-dessous efface le début d'une
   fuite déjà commencée et le chiffre devient illisible.

1. Repartir propre et vider les compteurs de délai :

   ```
   /miyabi debug perf reset
   ```

2. Relever la position d'un compagnon (`/miyabi debug nearby`), puis poser **un seul**
   zombie à exactement 3 blocs de lui. Exemple : compagnon `(100, 64, 200)` →

   ```
   /summon Zombie 103 64 200
   ```

3. Attendre qu'il fuie (moins d'une seconde), puis :

   ```
   /miyabi debug perf
   ```

   **À lire** : `danger fuite : installée au tick I (scan D, +N tick(s))`.
   Noter **N** : c'est le délai entre le scan qui a vu la menace et l'installation du
   réflexe, à l'échelle du tick.

4. Tuer le zombie : passer en créatif si besoin

   ```
   /gamemode 1
   ```

   puis frapper le zombie. Attendre une seconde, puis :

   ```
   /miyabi debug perf
   ```

   **À lire** : `levée au tick R (scan sûr S, +M tick(s))`. Noter **M** : c'est le délai
   entre le premier scan sûr et la levée du réflexe.

5. **À lire dans le log du serveur** : la ligne
   `[INTENT] ORDER_STAY installe a <tick>` doit réapparaître après la levée. C'est le
   retour de l'ordre, couvert par C11.

6. Relever le p95 pour C8 dans la même sortie :

   ```
   /miyabi debug perf
   ```

   **À lire** : pour chaque type,
   `p95 X µs | série max N | mesures N | seuil S µs`.

   Le chiffre qui tranche C8 est le **p95 de `émotions`** et sa **série max**. Si le p95
   reste sous 80 µs et la série sous 5, le risque de faux positif est faible dans cette
   session ; s'il dépasse, noter la valeur et le contexte (quatre compagnons, zombies
   présents).

## Étape 5 — remise au propre (1 minute)

1. Dans le jeu :

   ```
   /miyabi despawn 128
   /miyabi debug perf reset
   ```

2. Quitter le client (menu **Quitter**).

3. Dans la console du serveur :

   ```
   stop
   ```

4. Les zombies restants sont dans le monde de test `run/server/world` ; ils ne gênent pas.
   Si tu veux un monde net, supprime ce dossier **après** l'arrêt du serveur : c'est un
   monde de test, pas ta sauvegarde personnelle.

5. Aucun fichier du projet n'est modifié : `git status` doit rester propre. Les logs et le
   monde de test sont sous `run/`, ignoré par Git.

## Ce que cette session ne couvre pas

- La famine et sa remise à zéro (100 refus consécutifs) : hors de portée avec quatre
  compagnons au budget par défaut ; couverte par un test unitaire.
- Plusieurs joueurs, changement de dimension, reconnexion.
- Une longue session (plus de 15 minutes) : le p95 d'une fenêtre courte ne remplace pas
  une mesure de charge.
- Le rendu et les animations : aucun changement de ce côté.
