# Protocole P3-10 — validation du Lot 3 de la Phase 3

> **Statut du document** : protocole **préparé** le 2026-12-01, **aucun test en jeu exécuté** pour le
> rédiger. Aucun serveur, monde, client, EULA, déploiement ou commit n'a été lancé.
>
> **Cible** : GTNH 2.9.2, Forge 10.13.4.1614, JVM Java 8, bytecode 52.
>
> **Code de référence** : arbre de travail `master` au HEAD `1b07957`, **non propre**. Le jar de
> référence est construit depuis cet arbre :
> `build/libs/miyabicompanions-1b07957-master+1b079575e0-dirty.jar`,
> 121 833 octets, SHA-256
> `d480cc8706939a0383bcbc79fe710bbccc555c926bcf250bfb3a20e9808ffc9f`,
> bytecode 52. Toute reconstruction produit une nouvelle empreinte : la vérifier avant installation.
>
> **Revue externe** : Cline a été retiré du projet par décision utilisateur du 2026-12-01. Ce
> protocole ne prévoit aucune revue Cline ; les sections H des rapports antérieurs restent des traces
> historiques. L'utilisateur est le décideur et le validateur final.
>
> **Arbitrage P1 du 2026-12-01** : la notification Phase 3 reste limitée à l'attention (D-P3-3) ;
> le dirty à chaque passe est accepté comme coût mesuré ; `INTERACTED` reste ouvert à tout joueur.
> Ces décisions ne modifient pas le code et sont testées comme comportement attendu.
>
> **Mise à jour du 2026-12-02 (A6)** : P3-10-06 validé en jeu sur rapport utilisateur ;
> P3-10-10 partiel — le compagnon était dans le chunk de spawn, resté chargé. Fenêtre
> complémentaire avec un compagnon hors du spawn à faire.
>
> **Mise à jour du 2026-12-02 (A7)** : **P3-10-10 clos et OK.** Fenêtre complémentaire hors
> chunk de spawn : `lastNeedsTick` figé à **654 057** pendant 5 min 17 s, `UNLOAD`, aucune
> entité, `chunk lastKnown : non chargé`, compteur au bruit de fond (+2/+3/+2 par minute).
> **P3-10-06 reste OK sur rapport utilisateur.** Fiche de preuve §11 complétée pour 00, 07, 08,
> 09 et 10. Restent P3-10-11, -12, -13 et -14.
>
> **Mise à jour du 2026-12-02 (A15)** : **P3-10-12 complet.** Le jar `76c9301` (28 classes, avec
> `CompanionProfileNbt`) démarre sur une copie de `world-p3-12` et refuse le schéma 2 :
> `IllegalArgumentException: unsupported schema version` puis `CompanionWorldData n'est pas lisible ;
> cycle de vie désactivé pour ne pas écraser le fichier` ; le serveur atteint quand même `Done`, et le
> `.dat` reste **identique** (923 o, `df370cdf…`) après arrêt. Le refus est porté par `76c9301`, pas par
> `f78ad5d` (sans lecteur de profils).
>
> **Mise à jour du 2026-12-02 (A14)** : **fiche de clôture rédigée** (`P3_10_CLOTURE.md`) et
> **P3-10-15 traité** : journaux sans erreur `com.miyabi`, `{"exitCode":0}` à l'arrêt, spam borné par
> le défaut 6 000 ticks. **P3-10 n'est pas clos** : P3-10-12 reste **PARTIEL** et **cinq constats**
> (R3-04, R3-05, R3-07, R3-08, R3-09) attendent une décision écrite.
>
> **Mise à jour du 2026-12-02 (A13)** : **P3-10-14 écrit et vert.** `LongRunSimulationTest`
> (4 tests) simule 72 000 ticks à pas de 20 pour un profil suivi et un profil ignoré : bornes
> respectées à chaque passe, suivi ≥ 350 sur les cinq besoins, ignoré avec **une seule** alerte et
> 0/0/0/0/800, dominance cohérente, déterminisme identique. Suite complète : **19 suites, 175 tests,
> 0 échec**. P3-10-00 à -14 sont désormais traités ; restent les constats R3-01 à R3-09 et la
> clôture de P3-10.
>
> **Mise à jour du 2026-12-02 (A12)** : **P3-10-12 partiel.** Migration de `world-t4` → `world-p3-12`
> **11/11** avec le jar courant : `schéma 2`, propriétaires conservés, besoins par défaut
> 800/800/700/600/800, `lastNeedsTick 0`, `.dat` 673 → 923 octets (`df370cdf…`). Retour arrière sur
> `world-p3-12b` avec `f78ad5d` : `.dat` **inchangé** (aucun écrasement), mais **aucun refus** — ce jar
> est antérieur à la persistance des profils (11 classes) et n'ouvre jamais le fichier. La prémisse du
> protocole est donc fausse pour ce jar ; `76c9301` (28 classes, avec `CompanionProfileNbt`) serait le
> plus ancien candidat pour un vrai test de refus, sur décision utilisateur.
>
> **Mise à jour du 2026-12-02 (A10)** : **P3-10-13 clos.** OP en jeu confirmé après `op Dreeper160`
> (`[21:09:44] Opped Dreeper160`) : `/miyabi debug stats` fonctionne de nouveau. Il reste
> **P3-10-12** (déconnexion du joueur) et **P3-10-14** (headless, autorisation de code requise).
>
> **Mise à jour du 2026-12-02 (A9)** : **P3-10-13 OK, sauf le point « valeur hors bornes »,
> sauté sur décision utilisateur (il exigeait un redémarrage de plus).** Non-OP refusé
> (`you do not have the permission to execute this command`), console acceptée, `debug nearby`
> réservé à un joueur, `enableNeedWarnings=false` → aucun message en 6 min avec `attention 0`,
> `needWarningIntervalTicks=0` → un message par passe (≈ 1/s, donc **pas** un anti-rafale).
> Défauts restaurés (`true`/`6000`), serveur relancé à 21:09:16, `Dreeper160` remis OP à 21:09:44.
> Reste P3-10-12 et P3-10-14.
>
> **Mise à jour du 2026-12-02 (A8)** : **P3-10-11 OK, avec la limite de 3 échantillons par phase.**
> 16 compagnons simulés : 8,07 ms (`Dim 0`) / 10,43 ms (`Overall`) contre 8,20 / 10,76 ms de
> référence, TPS 20.000 partout. Le cramming (`maxEntityCramming`) n'existe pas dans ce pack ;
> l'invocation simultanée de 16 entités dans le même tick les tue, l'invocation une par tick non.
> Restent P3-10-12, -13 et -14.

## 1. Objet et limites

Ce protocole couvre la validation **P3-10** du Lot 3 :

- le démarrage du serveur dédié avec le jar courant ;
- l'évolution réelle des besoins et de l'humeur toutes les 20 ticks ;
- la fiche `debug profile` et les commandes d'injection OP ;
- le clic droit et les dégâts réels ;
- la notification chat et son anti-rafale ;
- la persistance après sauvegarde et redémarrage ;
- l'absence de chargement de chunk par la simulation ;
- la performance avec 16 compagnons ;
- la migration d'une copie de `world-t4` et le refus du schéma 2 par l'ancien jar ;
- les tests headless de 3 jours prévus au §7.2 de `PHASE3_PREPARATION.md`.

Il ne couvre pas :

- le HUD, les bulles, le dialogue, GeckoLib et le réseau ;
- le nourrissage ou le sommeil naturels (Phase 4) ;
- la validation du pack GTNH complet en conditions de production ;
- les tests à deux comptes si le second compte n'est pas disponible : ces cas seront **N/A**, jamais
  « réussis par déduction » ;
- une revue externe : elle n'est pas planifiée après le retrait de Cline.

## 2. Prérequis et sauvegardes

### 2.1 Build et empreinte

À exécuter sur le poste de build, **avant** toute installation :

```bash
git branch --show-current
git log -1 --oneline
git status --short
./gradlew test spotlessCheck --rerun-tasks --offline
./gradlew build --offline
ls -l build/libs/
sha256sum build/libs/miyabicompanions-*.jar
```

Consigner :

- la branche, le HEAD et l'état de l'arbre ;
- le nombre de tests et le résultat ;
- le chemin, la taille, le SHA-256 et le bytecode du jar ;
- la présence de `SimulationHandler`, `SimulationPilot` et `NeedNotificationService` dans le jar.

**Ne pas installer un jar dont l'empreinte n'est pas consignée.** Un jar construit depuis un arbre
non propre ne doit pas être présenté comme une version release.

### 2.2 Serveur et monde

| Élément | Exigence |
|---|---|
| Serveur | GTNH 2.9.2 dédié, Forge 10.13.4.1614, Java 8 |
| Monde | **copie jetable** de `server-t4-t6/server/world-t4`, jamais l'original |
| Jar | un seul jar Miyabi dans `mods/` ; sauvegarder l'ancien hors de `mods/` |
| Client | GTNH 2.9.2 Java 8, même jar que le serveur |
| Droits | OP niveau 2 pour les commandes `/miyabi` |
| Configuration | `config/miyabicompanions.cfg`, section `general` |
| Second compte | optionnel ; nécessaire pour les cas « non-propriétaire » et « deux joueurs » |

Avant de démarrer :

1. Arrêter le serveur et le client.
2. Copier le monde de test dans un dossier daté ; ne jamais utiliser le monde principal.
3. Sauvegarder `config/`, `logs/`, le jar actuel et le `.dat` éventuel.
4. Vérifier qu'il n'y a **qu'un** jar Miyabi dans `mods/`.
5. Vérifier la JVM du serveur : `java -version` doit afficher `1.8.0_…`.
6. Ne pas changer `online-mode` sur un monde existant : les UUID hors-ligne changeraient les
   propriétaires et rendraient les profils orphelins.

### 2.3 Configuration de test

Dans `config/miyabicompanions.cfg` :

```cfg
general {
    B:enableNeedWarnings=true
    I:needWarningIntervalTicks=6000
}
```

- `6000` ticks = 5 minutes ; c'est la valeur à utiliser pour le cas de throttle.
- `0` signifie **aucune limitation** (le service envoie à chaque passe) ; ne pas l'utiliser pour
  conclure à l'anti-rafale.
- `enableNeedWarnings=false` désactive les messages ; un redémarrage complet est nécessaire après
  modification.

### 2.4 Sauvegarde de l'état

Avant chaque cas qui modifie le monde :

- copier le dossier du monde ;
- noter la taille et le SHA-256 de `world/data/miyabi_companions.dat` ;
- conserver `logs/latest.log` et `logs/fml-server-latest.log` ;
- ne pas réutiliser un profil `DEATH` ou `ADMIN` pour un cas de simulation.

## 3. Conventions de preuve

- **P0** : bloquant pour clôturer P3-10.
- **P1** : important ; un échec doit être expliqué avant clôture.
- **P2** : optionnel ou avancé ; peut rester non testé avec justification.
- Statuts : **OK**, **KO**, **NON TESTÉ**, **N/A**.
- Pour chaque cas : date/heure, environnement, pseudo et UUID, commande exacte, sortie chat
  complète, extrait de log, valeur avant/après, statut et remarque.
- Un test qui ne fait que compiler ou démarrer le serveur ne prouve pas le gameplay.
- Un test sur le client intégré ne prouve pas le serveur dédié.
- Un test sans second compte ne prouve pas les permissions ou la non-notification d'un tiers.

## 4. Matrice des cas

| ID | Priorité | Référence | Objet |
|---|---|---|---|
| P3-10-00 | P0 | préflight | build, empreinte, jar, bytecode |
| P3-10-01 | P0 | V3-J7 | démarrage serveur dédié sans client, aucune classe client |
| P3-10-02 | P0 | V3-J1 | fiche `debug profile` complète |
| P3-10-03 | P0 | V3-J2, V3-17 | `debug needs` et `debug needs restore` |
| P3-10-04 | P0 | V3-J2, V3-19 | injection d'événements, une seule passe, pas de double comptage |
| P3-10-05 | P0 | V3-18 | restauration passive et plafonds |
| P3-10-06 | P0 | V3-J2 | clic droit réel, propriétaire |
| P3-10-07 | P0 | V3-J3 | dégâts réels, `DANGER`, peur et sécurité |
| P3-10-08 | P0 | P3-09, D-P3-3 | notification d'attention, anti-rafale, propriétaire seul |
| P3-10-09 | P0 | V3-J4 | sauvegarde, arrêt, redémarrage, persistance |
| P3-10-10 | P0 | V3-J8 | aucun chargement de chunk par la simulation |
| P3-10-11 | P1 | V3-J6 | 16 compagnons, mesure de tick |
| P3-10-12 | P0 | V3-J9, V3-J10 | migration d'une copie et refus par l'ancien jar |
| P3-10-13 | P1 | P3-08 | permissions OP et configuration |
| P3-10-14 | P0 | §7.2 | simulation headless de 3 jours |
| P3-10-15 | P1 | tous | logs, absence de spam, arrêt propre |

## 5. Fiches des cas P0

### P3-10-00 — Build et empreinte (P0)

**But** : prouver que le jar testé correspond au code relu.

**Commandes** : section 2.1, puis :

```bash
javap -verbose -classpath build/classes/java/main com.miyabi.companions.sim.SimulationPilot \
  | grep -E 'major version|minor version'
```

**Attendu** :

- `BUILD SUCCESSFUL` ;
- **167 tests, 17 suites, 0 échec** au moment de ce protocole ;
- `major version: 52` ;
- jar et SHA-256 consignés ;
- classes du Lot 3 présentes dans le jar.

**Échec si** : tests en échec, bytecode supérieur à 52, jar absent ou empreinte non consignée.

### P3-10-01 — Démarrage serveur dédié (P0, V3-J7)

**But** : vérifier que le serveur démarre sans client et sans classe client.

**Préparation** : copie du monde, jar installé, configuration vérifiée.

**Commandes** :

1. Démarrer le serveur avec la commande du runbook T4, **après autorisation**.
2. Attendre `Done (…s)!`.
3. Depuis la console :

```text
/miyabi debug stats
/miyabi debug profiles
```

4. Rechercher dans les logs :

```text
NoClassDefFoundError
com.miyabi
net.minecraft.client
Exception
```

**Attendu** :

- démarrage complet, sans crash-report lié à `com.miyabi` ;
- commande `/miyabi` enregistrée ;
- `cycle de vie actif` et `données écrivables oui` dans `debug stats` ;
- aucun `NoClassDefFoundError` citant `com.miyabi` ;
- aucune classe `net.minecraft.client` chargée par le mod dans le journal (le serveur peut charger
  des classes client d'autres mods ; ne compter que les traces `com.miyabi`).

**Limite** : ce cas ne prouve pas le rendu client, ni les interactions.

### P3-10-02 — Fiche de profil (P0, V3-J1)

**Préparation** : `/miyabi spawn` pour le propriétaire ; noter l'UUID.

**Commande** :

```text
/miyabi debug profile <uuid>
```

**Attendu** :

- `besoins` : cinq valeurs entières entre 0 et 1000 ;
- `humeur` : huit valeurs entre 0 et 100, `dominant` présent, valence/arousal cohérents ;
- `personnalité` : neuf traits entre 0 et 100 ;
- `simulation` : `lastNeedsTick` et `lastMoodTick` non négatifs ;
- `revendication` : entité et dimension cohérentes avec `debug nearby` ;
- aucune exception, aucun champ `null`.

**Preuve** : sortie complète, valeurs avant/après une passe de 20 ticks.

### P3-10-03 — Injection de besoins (P0, V3-J2 et V3-17)

**But** : vérifier les bornes et les commandes de diagnostic.

**Commandes** :

```text
/miyabi debug needs <uuid> satiety 500
/miyabi debug profile <uuid>
/miyabi debug needs <uuid> satiety 1001
/miyabi debug needs <uuid> satiety -1
/miyabi debug needs restore <uuid> satiety 100
/miyabi debug needs restore <uuid> satiety -2000
```

**Attendu** :

- `500` est accepté ;
- `1001` et `-1` sont refusés avec l'usage ou une erreur explicite ;
- `restore +100` augmente la valeur de 100, sans dépasser 1000 ;
- `restore -2000` est **refusé par la borne de la commande** (±1000), pas appliqué ;
- pour tester le clamp bas, régler la satiété à 500 puis `restore -1000` : la valeur doit finir à 0,
  sans exception ;
- la valeur affichée après chaque commande est cohérente ;
- aucun autre besoin n'est modifié par une restauration ciblée.

**Piège** : la décroissance continue entre deux commandes. Faire les lectures dans la même passe ou
noter le `lastNeedsTick`.

### P3-10-04 — Événements et absence de double comptage (P0, V3-J2 et V3-19)

**But** : vérifier que l'événement est appliqué une seule fois, à la passe suivante.

**Préparation** : compagnon chargé et revendiqué, propriétaire à proximité.

**Commandes** :

```text
/miyabi debug needs <uuid> satiety 500
/miyabi debug event <uuid> FED 100
/miyabi debug profile <uuid>        ← après ≤ 20 ticks
/miyabi debug profile <uuid>        ← après une deuxième passe
```

**Attendu** :

- la satiété augmente de 400 (bornée à 1000) et le confort de 50 ;
- la deuxième lecture ne montre **pas** une seconde augmentation de 400/50 ;
- l'émotion associée évolue une seule fois ;
- aucun message d'erreur, aucune exception.

Répéter avec `SLEPT`, `INTERACTED`, `SOCIALIZED`, `RETURNED_HOME`, `DANGER` et vérifier les deltas
attendus du plan (§5.2.1). `DANGER` doit réduire la sécurité et augmenter la peur ; l'intensité 0
reste acceptée par l'outil de debug mais ne doit pas être interprétée comme un événement réel.

**Cas non chargé** : publier un événement pour un profil dont l'entité est déchargée. Attendu
actuel : l'événement reste tamponné ; il ne doit pas être appliqué avant le retour de l'entité. La
commande affiche pourtant « prochaine passe ≤ 20 ticks » : c'est un **constat R3-04** à consigner,
pas à considérer comme un succès.

### P3-10-05 — Restauration passive (P0, V3-18)

**Préparation** : propriétaire à ≤ 16 blocs, même dimension ; noter attention et sécurité.

**Procédure** :

1. régler attention à 500 et sécurité à 500 ;
2. attendre deux passes (40 ticks) ;
3. relever les valeurs ;
4. régler attention à 900 et sécurité à 800 ;
5. attendre deux passes et vérifier les plafonds.

**Attendu** :

- attention : +1 par passe, plafond 900 ;
- sécurité : +1 par passe, plafond 800 ;
- satiété, énergie et confort ne reçoivent **aucune** restauration passive ;
- la décroissance peut masquer un point sur une fenêtre ; utiliser une fenêtre courte et noter
  `lastNeedsTick`.

**Éloignement** : au-delà de 16 blocs ou dans une autre dimension, l'attention ne doit pas recevoir
le +1 ; la sécurité continue si aucun danger.

### P3-10-06 — Clic droit réel (P0, V3-J2)

**Préparation** : propriétaire, main vide, companion à portée.

**Procédure** :

1. noter attention et confort ;
2. clic droit une fois ;
3. attendre une passe ;
4. relire la fiche ;
5. refaire un clic et vérifier qu'un seul événement est produit par clic.

**Attendu** :

- attention +250 et confort +25, avant décroissance ;
- une seule application par clic ;
- aucun doublon d'entité, aucun crash.

**Non-propriétaire** : si un second compte est disponible, cliquer avec un joueur qui n'est pas le
propriétaire. **Décision du 2026-12-01** : `INTERACTED` reste ouvert à tout joueur en Phase 3, sans
transfert de propriété. Le comportement attendu est donc la restauration d'attention/confort ; le
consigner comme conforme à la décision, avec la limite documentée.

### P3-10-07 — Dégâts réels (P0, V3-J3)

**Préparation** : companion avec health normale, propriétaire à distance de sécurité.

**Procédure** :

1. noter sécurité, peur et santé ;
2. infliger des dégâts connus (coup d'épée ou chute contrôlée) ;
3. relire la fiche après une passe ;
4. répéter avec des dégâts plus forts ;
5. tester un dégât létal sur un profil jetable.

**Attendu** :

- la sécurité baisse, la peur monte ;
- l'intensité est bornée (1 à 100) ;
- aucun crash ;
- en cas de mort, le profil passe `DEATH`, l'entité est retirée et la simulation ne le traite plus.

**Limite** : un dégât annulé par un autre mod peut encore produire `DANGER` (constat R3-06). Si un
moyen simple de provoquer une annulation existe, le tester ; sinon, le marquer non testé.

### P3-10-08 — Notification chat (P0, P3-09 et D-P3-3)

**But** : vérifier le message, le throttle et le destinataire.

**Procédure A — déclenchement** :

```text
/miyabi debug needs <uuid> attention 201
```

Attendre la passe qui fait passer l'attention à 200 ou moins. Noter l'heure et la ligne de chat.

**Attendu** :

- un message `Miyabi : <nom> réclame votre attention.` au propriétaire ;
- aucun message à un autre joueur ;
- aucun message si `enableNeedWarnings=false` ;
- le message n'est pas envoyé si le propriétaire est hors ligne.

**Procédure B — anti-rafale** :

- après le premier message, attendre moins de 6 000 ticks : aucun second message ;
- attendre 6 000 ticks ou plus : un second message est autorisé ;
- régler `needWarningIntervalTicks=0` : chaque passe peut envoyer un message ; ce n'est **pas** un
  test d'anti-rafale, c'est un test de la valeur « aucune limitation ».

**Procédure C — propriétaire hors ligne** :

- régler attention à 200, déconnecter le propriétaire, attendre ;
- reconnecter : le message doit être émis à la prochaine passe où le propriétaire est en ligne
  (le throttle ne doit pas avoir été réservé hors ligne) ;
- si le compagnon est rangé par la politique hors-ligne, le respawn au foyer doit être attendu.

**Procédure D — deux compagnons** :

- deux profils du même propriétaire, attention critique dans la même fenêtre ;
- attendu actuel : **un seul** message par couple propriétaire/besoin ; le second est supprimé.
  Consigner comme limite connue (R3-08), pas comme succès de couverture par compagnon.

**Procédure E — autres besoins** :

- régler satiété, énergie, confort ou sécurité sous 200 ;
- attendu : **aucun message**, car `SimulationHandler` ne notifie que `ATTENTION`.
- **Décision du 2026-12-01** : c'est le comportement conforme à D-P3-3 pour la Phase 3. La formule
  « 1 notification / besoin / 5 min » du ticket P3-09 est lue comme la clé de throttle, pas comme
  une obligation de notifier les cinq besoins. Ne pas marquer KO ; documenter la limite et la
  réévaluer en Phase 4.

### P3-10-09 — Persistance et redémarrage (P0, V3-J4)

**Procédure** :

1. noter besoins, humeur, personnalité, `lastNeedsTick`, `lastMoodTick` ;
2. `save-all` ;
3. arrêt propre du serveur ;
4. noter la taille et le SHA-256 du `.dat` ;
5. redémarrer ;
6. relire `debug profile` ;
7. attendre deux passes et relire.

**Attendu** :

- mêmes valeurs persistantes, aux arrondis de décroissance près ;
- aucun horodatage futur ;
- aucun doublon de profil ou d'entité ;
- schéma 2 dans le `.dat` ;
- aucune réécriture inattendue du fichier pendant l'arrêt.

**Mesure du dirty (constat R3-02)** :

- noter la date de modification du `.dat` ;
- laisser le serveur tourner 60 secondes sans action ;
- vérifier si le fichier est réécrit à chaque sauvegarde automatique alors qu'aucun besoin visible
  n'a changé ;
- consigner la fréquence observée. Le code met à jour les horodatages à chaque passe et marque donc
  le profil modifié à chaque passe ; c'est **accepté comme coût de persistance** par la décision du
  2026-12-01, à mesurer ici. Un échec de performance ou une écriture excessive doit être documenté,
  pas transformé en succès.

### P3-10-10 — Aucun chargement de chunk (P0, V3-J8)

**But** : prouver que la simulation ne charge pas de chunk.

**Méthode recommandée** : un **mod de diagnostic séparé**, non commité, placé dans
`build/tmp/p3-10-chunk-counter`, avec un handler `ChunkEvent.Load` qui incrémente un compteur et
journalise toutes les 100 occurrences. L'installer uniquement sur le serveur de test, avec le jar
courant ; ne pas modifier le code de production.

**Procédure** :

1. démarrer le serveur avec le compteur ;
2. relever le compteur au repos ;
3. invoquer un compagnon dans un chunk chargé et le laisser 5 minutes ;
4. éloigner le propriétaire pour décharger le chunk ; ne pas utiliser de chunk loader ;
5. relever le compteur ;
6. vérifier qu'aucun chargement n'est imputable à `SimulationHandler` ou `SimulationPilot`.

**Attendu** : aucun appel de chargement déclenché par le mod ; les chargements observés doivent être
expliqués par le joueur, le monde ou un autre mod.

**Si le harnais ne peut pas être installé** : marquer **NON TESTÉ**, pas « OK par lecture du code ».
La lecture statique montre l'absence de `ChunkEvent`/`loadChunk` dans `sim` et `SimulationHandler`,
mais elle ne remplace pas la mesure.

### P3-10-11 — Performance à 16 compagnons (P1, V3-J6)

**Procédure** :

1. mesurer le serveur au repos (TPS/temps de tick) pendant 5 minutes ;
2. invoquer 16 compagnons dans des chunks chargés autour du propriétaire ;
3. mesurer à nouveau pendant 5 minutes, sans autre activité ;
4. comparer les moyennes et les pics ;
5. consigner la méthode exacte (`/forge tps`, Opis, journal de tick ou harnais).

**Attendu** : pas de chute durable de TPS ni de pic reproductible attribuable au mod. Aucun seuil
numérique n'est inventé ici : la décision se prend sur les mesures consignées.

**Si `/forge tps` n'est pas disponible** : utiliser le harnais de diagnostic ou marquer la mesure
**NON TESTÉE** ; ne pas conclure « négligeable » sans chiffre.

### P3-10-12 — Migration et retour arrière (P0, V3-J9 et V3-J10)

**Préparation** : copie du `.dat` de référence (673 octets, 11 profils) et copie du monde.

**Procédure** :

1. démarrer la copie avec le jar courant ;
2. vérifier `debug profiles` : 11 profils, propriétaires conservés, schéma 2 ;
3. vérifier les valeurs par défaut des nouveaux champs ;
4. arrêter et vérifier le `.dat` ;
5. sur une **autre copie**, démarrer avec l'ancien jar `f78ad5d` ;
6. vérifier qu'il refuse proprement le schéma 2, sans écraser le fichier.

**Attendu** : migration 11/11, aucun profil perdu, ancien jar en refus contrôlé.

**Ne pas** réutiliser le monde migré pour les autres cas.

## 6. Cas P1/P2 et cas non testés

### P3-10-13 — Permissions et configuration (P1)

- Un joueur non OP ne doit pas pouvoir exécuter `/miyabi` (message de permission).
- Un OP niveau 2 peut exécuter les commandes.
- La console peut exécuter les commandes ; `debug nearby` reste réservé à un joueur.
- `enableNeedWarnings=false` supprime les messages.
- `needWarningIntervalTicks=0` autorise chaque passe ; documenter que ce n'est pas l'anti-rafale.
- Une valeur hors bornes dans le `.cfg` est normalisée par Forge ; vérifier le fichier après
  redémarrage.

### P3-10-14 — Simulation headless de 3 jours (P0, §7.2)

**État actuel** : **aucun test de 3 jours n'existe** dans la suite. Les tests du Lot 3 couvrent des
séquences courtes. Ce cas doit être ajouté comme test JUnit pur, sans Minecraft, **après
autorisation** ; il ne nécessite ni monde ni serveur.

**Contenu attendu** :

- 72 000 ticks, pas de 20 ticks ;
- deux profils : suivi et ignoré ;
- needs initiaux `{800, 800, 700, 600, 800}` ;
- `FED` et `SLEPT` à t=0 puis toutes les 24 000 ticks ;
- `INTERACTED` toutes les 6 000 ticks ;
- propriétaire à ≤ 16 blocs pour le suivi, absent pour l'ignoré ;
- vérifier : bornes 0–1000, aucun besoin < 350 pour le suivi, un seul `IGNORED_LONG_TIME` pour
  l'ignoré, émotions 0–100, dominance cohérente, déterminisme à séquence fixe.

**Pourquoi `debug simulate` ne suffit pas** : il appelle `needs.advance` et `emotions.advance` avec
une liste d'événements vide, sans `pass`, sans restauration passive, sans proximité et sans
notification. Il ne remplace pas la simulation de 3 jours (constat R3-05).

### Cas N/A par défaut

- **Non-propriétaire** : N/A sans second compte.
- **Dégât annulé** : N/A sans moyen de provoquer une annulation.
- **Chunk loader** : à éviter ; s'il est utilisé, les chargements ne sont plus attribuables au mod.
- **Monde de production** : toujours exclu.

## 7. Ordre d'exécution recommandé

| Phase | Cas | Redémarrage |
|---|---|---|
| A — préflight | P3-10-00 | non |
| B — démarrage | P3-10-01 | oui |
| C — fiche et injection | P3-10-02 à P3-10-05 | non |
| D — interactions réelles | P3-10-06, P3-10-07 | non |
| E — notification | P3-10-08 | non (config si testée) |
| F — persistance | P3-10-09 | oui |
| G — chunks et performance | P3-10-10, P3-10-11 | oui |
| H — migration | P3-10-12 | copies séparées |
| I — headless | P3-10-14 | non, hors jeu |

Ne pas enchaîner les cas sur un profil `DEATH` ou `ADMIN`. Ne pas utiliser le même monde pour la
migration et les tests de simulation.

## 8. Critères d'arrêt et de clôture

**Arrêter immédiatement** et conserver les logs si :

- crash-report lié à `com.miyabi` ;
- `NoClassDefFoundError` citant une classe client sur le serveur dédié ;
- corruption ou réécriture inattendue du `.dat` ;
- chargement de chunk déclenché par la simulation ;
- duplication de profil ou d'entité ;
- boucle de notifications ou spam incontrôlé ;
- TPS durablement dégradé avec 16 compagnons.

**P3-10 est OK** si :

1. P3-10-00 à P3-10-12 sont OK, ou les cas non exécutables sont explicitement N/A avec justification ;
2. P3-10-14 est ajouté et passe (ou est explicitement reporté avec décision) ;
3. aucun KO non expliqué ;
4. les constats R3-01 à R3-09 sont soit corrigés, soit acceptés par décision écrite ;
5. les logs et empreintes sont conservés ;
6. aucun test sur le monde principal, aucun commit/push non autorisé.

## 9. Constats de revue à vérifier pendant P3-10

| ID | Constat | Preuve attendue |
|---|---|---|
| R3-01 | notification codée pour `ATTENTION` seulement, alors que P3-09 parle « par besoin » | P3-10-08 E + décision |
| R3-02 | dirty à chaque passe à cause des horodatages | P3-10-09, mtime du `.dat` |
| R3-03 | `INTERACTED` accepté de tout joueur, sans contrôle du propriétaire | P3-10-06 avec second compte |
| R3-04 | `debug event` annonce ≤ 20 ticks même si l'entité n'est pas chargée | P3-10-04, cas non chargé |
| R3-05 | `debug simulate` n'est pas une passe réelle (pas de passif, pas d'événements) | P3-10-14 |
| R3-06 | `LivingHurtEvent` annulé peut encore produire `DANGER` | P3-10-07 si annulation disponible |
| R3-07 | tampons et alertes non purgés à la suppression d'un profil | inspection + cas long, P2 |
| R3-08 | throttle par propriétaire + besoin masque le second compagnon | P3-10-08 D |
| R3-09 | réservation du throttle avant l'envoi ; un échec d'envoi bloque 5 min | inspection, P2 |

## 10. Autorisation

**Aucune commande de serveur, de monde ou de client ne doit être exécutée avant un accord explicite
de l'utilisateur pour P3-10.** Le présent document est une préparation, pas une autorisation.

Après accord, l'agent pourra :

- construire et hacher le jar ;
- copier le monde de test ;
- installer le jar sur le serveur de test ;
- démarrer le serveur et le client de test ;
- exécuter les commandes et recueillir les preuves.

Il ne pourra pas, sans accord supplémentaire :

- utiliser le monde principal ou les sauvegardes de l'utilisateur ;
- modifier le modpack GTNH ou ses dépendances ;
- committer, pousser ou publier ;
- ajouter le test headless de 3 jours au code (autorisation de code distincte).

## 11. Fiche de preuve

| Cas | Heure | Environnement | Commande | Sortie clé | Statut |
|---|---|---|---|---|---|
| P3-10-00 | 2026-12-02 ~01:27 | build, poste | `gradlew test spotlessCheck --offline --rerun-tasks` puis `gradlew build --offline` | 171 tests, 0 échec, 0 erreur ; `BUILD SUCCESSFUL` ; jar 127 448 o, SHA-256 `8d5376d1…` | **OK** |
| P3-10-01 |  | serveur dédié | démarrage | `Done` / erreurs : … |  |
| P3-10-02 |  | serveur | `debug profile` | besoins : … / humeur : … |  |
| P3-10-03 |  | serveur | `debug needs` | valeur : … / refus : … |  |
| P3-10-04 |  | serveur | `debug event` | delta : … / double : … |  |
| P3-10-05 |  | serveur | attente | attention : … / sécurité : … |  |
| P3-10-06 | 2026-12-02 ~12:45 | serveur dédié | clic droit | hausse attention/confort conforme (valeurs non chiffrées), aucun crash | **OK** (rapport utilisateur) |
| P3-10-07 | 2026-12-02 01:01:13–01:02:09 | serveur dédié | noyade en poche d'eau (profil `46b149fb…`, entité 39852) | `DROWN CANCELLED amount=2.00` toutes les 20 ticks ; santé **17.00/20.00** constante ; aucun `DAMAGE type=drown`, aucune mort | **OK** |
| P3-10-08 | 2026-12-01 ~21:09 et ~21:14 | serveur dédié | notification d'attention, attente | 2 messages à 5 min d'écart, aucun message intermédiaire ; cadence **20,0 t/s** (`lastNeedsTick` 326 636 → 329 036 en 120 s), soit 6 000 ticks | **OK** |
| P3-10-09 | 2026-12-01 20:58:08 → 21:05:31 | serveur dédié | arrêt, redémarrage, reconnexion | 14/0/113/193/800 → 8/0/108/185/800 ; `lastNeedsTick` 314 901 → 315 341 (+440) ; schéma 2, propriétaire, foyer `(251,114,-344)` et humeur conservés ; 13 profils | **OK** |
| P3-10-10 | 2026-12-02 19:26:30–19:35:17 | serveur dédié | compteur `miyabichunkcounter` + `debug lifecycle ae1ebde8…` | chargé : 651 717 → 652 077 (+360 en 18 s) ; puis `UNLOAD`, aucune entité, chunk non chargé, `lastNeedsTick` **654 057 figé** de 19:30:00 à 19:35:17 (5 min 17 s) ; compteur 1 617 → 1 660 (+2/+3/+2 par minute) | **OK** |
| P3-10-11 | 2026-12-02 20:01:37–20:18:43 | serveur dédié | `/forge tps`, 3 échantillons par phase | référence 8,20 ms (`Dim 0`) / 10,76 ms (`Overall`) ; 16 compagnons 8,07 / 10,43 ; TPS 20.000 partout ; simulation confirmée (+10 700 ticks) | **OK** (limite : 3 échantillons) |
| P3-10-12 | 2026-12-02 21:50–22:12 | copies séparées | `debug profiles` / `debug lifecycle`, jar `f78ad5d` | migration **11/11** : `profils 11`, propriétaires conservés, `schéma 2`, besoins 800/800/700/600/800, `lastNeedsTick 0` ; `.dat` 673 → **923 o** (`df370cdf…`) ; ancien jar : `.dat` **inchangé** mais **aucun refus** (11 classes, pas de lecteur de profils) | **OK** : migration 11/11 (A12) **et** refus contrôlé du schéma 2 par `76c9301` (`unsupported schema version`), `.dat` intact (A15) |
| P3-10-13 | 2026-12-02 20:23–21:09 | serveur dédié | `deop`/`op`, `.cfg` + 3 redémarrages | non-OP refusé (`you do not have the permission to execute this command`) ; console OK ; `debug nearby` réservé joueur ; `enableNeedWarnings=false` → 0 message en 6 min (`attention 0`) ; intervalle `0` → ~1 message/s ; défauts restaurés (`true`/`6000`) | **OK** (hors bornes **sauté** ; OP en jeu confirmé en A10) |
| P3-10-15 | 2026-12-02 22:40–22:41 | serveur dédié | `stop`, `exit.json`, `logs/fml-server-latest.log` | 49 lignes `Exception` dans le journal, **aucune** ne cite `com.miyabi` ; aucun crash-report ; `{"exitCode":0}` ; aucune exception après `stop` ; spam : défaut 6 000 ticks (aucun message en 6 min avec `attention 0`) contre ~1 message/s à `0` | **OK avec réserves** (messages de chat non journalisés ; journal console plafonné à 50 Ko) |
| P3-10-14 | 2026-12-02 22:30 | headless | `./gradlew test --tests LongRunSimulationTest` | 72 000 ticks (3 601 passes) : bornes 0–1000 / 0–100 / −100–100 respectées à chaque passe ; suivi : 5 besoins ≥ 350 en fin, 0 alerte ; ignoré : **1** `IGNORED_LONG_TIME`, besoins 0/0/0/0/800 ; dominance = maximum ; déterminisme identique ; 4 tests, 0 échec (`time="0.418"`) | **OK** |

Pour chaque ligne, joindre l'UUID, le pseudo, l'horodatage et l'extrait de log. Une case vide n'est
pas un succès.

Les lignes 00, 07, 08 et 09 étaient vides alors que les addenda A3 et A4 de `INT-20261201-06` les
déclaraient concluants : elles sont reportées ici avec leurs preuves, **sans nouvelle exécution**.
Les heures de P3-10-08 sont celles des messages reçus, à la minute près.

**Limite de P3-10-11** : la mesure repose sur **3 échantillons par phase** (20:01:37, 20:04:11 et
20:06:48 en référence ; 20:13:33, 20:16:07 et 20:18:43 avec 16 compagnons), chacun étant la moyenne
des 100 derniers ticks (≈ 5 s) fournie par `/forge tps`. Le premier échantillon de la phase chargée
est exclu (burst d'invocation et `Can't keep up … skipping 229 tick(s)`). Une mesure plus fine
demanderait un harnais dédié, non disponible à ce jour.
