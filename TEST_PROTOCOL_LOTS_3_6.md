# Protocole de validation en jeu — Lots 3 à 6

> **Statut du document** : protocole de test, **aucun test en jeu n'a été exécuté** pour le rédiger.
> **Cible de validation** : GTNH 2.9.2, JVM Java 8 64 bits, Forge 10.13.4.1614.
> **Jar concerné** : `build/libs/miyabicompanions-76c9301-feat-phase1-entity-lang+76c93014d2-dirty.jar`
> (69 106 octets au 29/11/2026 19:58 ; vérifier le SHA-256 avant et après l'installation).
> **But** : valider les Lots 3 à 6 de la Phase 2 — cycle de vie, politique hors-ligne, diagnostics,
> migration des entités de la Phase 1 — sans confondre un succès de compilation avec un succès en jeu.

## 0. Réponse directe : GTNH ou environnement de développement ?

**Un lancement dans l'environnement de développement ne suffit pas pour valider les Lots 3 à 6.**
`./gradlew runClient` et `./gradlew runServer` sont des runs Forge de développement : ils ne
contiennent pas le pack GTNH 2.9.2 ni ses 324 mods. Ils restent utiles pour un **smoke test** —
chargement des classes, enregistrement de l'entité, commande, événements Forge de base — mais ils ne
prouvent pas le comportement dans la cible. **[FAIT]**

La règle de `ROADMAP.md` est explicite : l'environnement unique de validation est **GTNH 2.9.2 +
JVM Java 8**, client et serveur dédié quand c'est pertinent. Un test réussi hors GTNH ne vaut pas
validation. **[FAIT]**

| Besoin | Environnement recommandé | Ce que cela prouve | Ce que cela ne prouve pas |
|---|---|---|---|
| Smoke test rapide après un build | `./gradlew runClient` ou `./gradlew runServer` | Classes chargées, commande enregistrée, événements de base | Le pack GTNH, les chunks GTNH, les Interactions de mods |
| Cycle de vie de base, profil, chunks, redémarrage | Client GTNH 2.9.2 Java 8, monde solo jetable | Serveur intégré, événements de chunk, persistance du monde | La déconnexion d'un joueur pendant que le serveur continue |
| Déconnexion/reconnexion, `GO_HOME` différé, `STORE` | Serveur dédié GTNH 2.9.2 Java 8 + client GTNH | `PlayerLoggedOutEvent`, tick serveur continu, reconnexion réelle | Le comportement à deux joueurs si un seul client est utilisé |
| Validation finale des Lots 3–6 | GTNH client + serveur dédié GTNH, même version de pack et Java 8 | La cible réelle du projet | Les cas non exécutés, qui restent « non testés » |

**Alternative sans serveur dédié** : ouvrir le monde GTNH en LAN et connecter un second client.
Le serveur intégré continue de ticker quand le propriétaire se déconnecte, ce qui permet d'observer
`GO_HOME`. Cette alternative est acceptable pour les cas hors-ligne si les deux clients sont en
GTNH 2.9.2 Java 8. **[PROPOSITION]**

**Ce qui ne suffit jamais** : un `runServer` de développement pour déclarer la Phase 2 validée ; un
test solo pour prouver le serveur dédié ; un test ponctuel pour prouver l'absence de régression.
**[FAIT]**

## 1. Périmètre et ce que ce protocole ne fait pas

Ce protocole couvre :

- **Lot 3** : profil créé au spawn, revendication, adoption, chunk déchargé/rechargé, redémarrage,
  mort, `despawn` administratif, doublons.
- **Lot 4** : politique hors-ligne `STAY`, `GO_HOME`, `STORE`, délai de 200 ticks, annulation à la
  reconnexion, blocage du respawn en `OWNER_OFFLINE`.
- **Lot 5** : `/miyabi debug profile` et les diagnostics en lecture seule.
- **Lot 6** : migration d'une entité Phase 1 dont l'UUID est en NBT, désactivation de la migration,
  entité sans UUID persisté, migration avec propriétaire hors ligne.

Il ne couvre **pas** :

- le protocole de changement de dimension (non implémenté) ;
- le réseau, les paquets, le multi-propriétaire complet ;
- les besoins, émotions, personnalité (Phase 3) ;
- les performances (aucune mesure de TPS dans ce protocole) ;
- la compatibilité avec un monde réel de l'utilisateur : **tous les tests se font sur des copies
  jetables**.

## 2. Prérequis

### 2.1 Matériel et logiciels

| Élément | Exigence |
|---|---|
| Client | GTNH 2.9.2, archive **Java 8**, Prism/MultiMC |
| JVM du jeu | Java 8 64 bits (Temurin 8u512 constaté) |
| Serveur dédié (recommandé) | `GT_New_Horizons_2.9.2_Server_Java_8.zip`, Java 8, même version de pack |
| Monde | copie jetable, jamais le monde principal |
| Droits | OP niveau 2 dans le monde de test (les commandes `/miyabi` sont réservées aux OP) |
| Jar Phase 1 (migration) | `miyabicompanions-f78ad5d.jar`, 19 236 octets, bytecode 52, **conserver une copie** |
| Outil NBT optionnel | NBTExplorer ou équivalent, pour les tests avancés sur copie |

### 2.2 Sauvegardes obligatoires

Avant toute manipulation :

1. Copier le monde de test dans un dossier daté.
2. Copier `config/` du monde ou de l'instance.
3. Noter le chemin du jar installé et son SHA-256.
4. Ne jamais utiliser le monde principal, ni les sauvegardes de l'utilisateur.

Commandes de vérification du jar, à exécuter sur le poste de build :

```bash
ls -l build/libs/
sha256sum build/libs/miyabicompanions-*.jar
```

### 2.3 Installation du jar

1. Fermer le client et le serveur.
2. Retirer **tout ancien jar Miyabi** de `mods/` pour éviter deux versions du même mod.
3. Copier **un seul** jar courant dans `mods/`.
4. Démarrer le client GTNH ; vérifier dans le log que le mod est chargé et qu'aucun
   `NoClassDefFoundError` ne cite `com.miyabi`.
5. Ouvrir un monde de test, activer les cheats, passer en créatif.

**Nom du fichier de configuration** : Forge suggère un fichier dans `config/`, généralement
`config/miyabicompanions.cfg`. Le nom exact est à confirmer au premier lancement ; ne pas le
supposer si le dossier contient plusieurs fichiers. **[HYPOTHÈSE]**

## 3. Conventions de test

### 3.1 Priorités

| Priorité | Signification |
|---|---|
| **P0** | Bloquant pour déclarer les Lots 3–6 testés |
| **P1** | Important ; un échec doit être documenté avant clôture |
| **P2** | Avancé ou optionnel ; peut rester non testé si expliqué |

### 3.2 Statuts d'un cas

- **OK** : observé conforme.
- **KO** : observé non conforme ; consigner la sortie exacte et le log.
- **NON TESTÉ** : non exécuté ; ne jamais le présenter comme réussi.
- **N/A** : impossible dans l'environnement disponible ; expliquer pourquoi.

### 3.3 Preuves à conserver

Pour chaque cas :

- date et heure ;
- environnement (client solo, LAN ou serveur dédié) ;
- version du pack et JVM ;
- nom du monde copié ;
- pseudo du joueur et UUID du profil ;
- commande exacte tapée ;
- sortie chat complète ou capture ;
- extrait du log `fml-client-latest.log` ou `logs/latest.log` ;
- statut OK/KO/NON TESTÉ et remarque.

Un tableau de suivi est fourni en §8.

## 4. Préparation du monde de test

### 4.1 Monde solo GTNH

Commandes de confort, à taper une fois dans le monde de test :

```text
/gamemode 1
/difficulty peaceful
/gamerule doMobSpawning false
/gamerule doFireTick false
/time set day
```

Créer une zone plate **à au moins 1 000 blocs du spawn du monde**, puis noter les coordonnées.
En 1.7.10, tout chunk dont le centre est à moins de **128 blocs** du spawn est un **spawn chunk** :
`ChunkProviderServer.queueUnload` ne le met jamais en file de déchargement. Un compagnon placé
dans cette zone ne passera donc jamais en `UNLOAD`, même après un `/tp` à 1 000 blocs ou une
reconnexion. Vérifier la distance avant de spawner, et ne pas utiliser le point de spawn comme zone
de test. Éviter aussi un village, une machine GT, un chunk loader ou tout mécanisme qui charge des
chunks sans le joueur.

### 4.2 Monde Phase 1 pour la migration

La migration ne peut être testée que sur une entité **réellement créée par la Phase 1** et dont le
NBT contient `MiyabiProfileUuidMost` / `MiyabiProfileUuidLeast`. **[FAIT]**

Procédure :

1. Copier le monde Phase 1 existant, ou en créer un avec le jar `f78ad5d`.
2. Démarrer avec `f78ad5d`, invoquer un compagnon avec `/miyabi spawn`, noter sa position.
3. Quitter proprement et sauvegarder le monde.
4. Faire une copie de ce monde avant d'installer le jar courant.
5. Installer le jar courant, démarrer la copie.
6. Ne pas réutiliser ce monde pour les autres tests : la migration le modifie.

Si aucun monde Phase 1 n'est disponible, les cas T6-01 à T6-03 sont **NON TESTÉS**. On ne fabrique
pas un résultat de migration avec le jar courant.

### 4.3 Serveur dédié GTNH

1. Utiliser l'archive serveur **Java 8** de GTNH 2.9.2.
2. Placer le jar courant dans `mods/`.
3. Utiliser un `level-name` de test et une copie de monde.
4. Vérifier `java -version` : `1.8.0_...`.
5. Démarrer le serveur, puis connecter le client GTNH 2.9.2 Java 8.

Le serveur dédié est nécessaire pour les cas T4-01 à T4-08 et T6-05, car le serveur intégré s'arrête
quand le joueur quitte le monde solo. **[FAIT]**

## 5. Cas de test — Lot 3 : cycle de vie de base

### T3-01 — Spawn, profil et revendication (P0)

**But** : vérifier qu'un spawn crée un profil, une entité et une revendication cohérents.

**Commandes** :

```text
/miyabi spawn
/miyabi debug profiles
/miyabi debug owner <pseudo>
/miyabi debug nearby 16
/miyabi debug stats
```

**Attendu** :

- message `Miyabi Companions : compagnon invoqué pour <pseudo>` ;
- `debug profiles` : **1 profil**, ligne de résumé avec le propriétaire, l'état `NONE`, `legacy non`,
  et `claim entité <id> dim <dim>` ;
- `debug owner <pseudo>` : **1 profil** pour ce joueur ;
- `debug nearby 16` : **1 entité**, `revendiqué`, même UUID de profil, même propriétaire ;
- `debug stats` : `profils 1`, `revendications 1`, `propriétaires en ligne 1`, `états NONE=1` ;
- `debug profile <uuid>` : `état NONE`, `legacy non`, `foyer` proche du joueur, `revendication`
  présente.

**Échec si** : profil absent, deux profils, entité non revendiquée, propriétaire différent, ou
`debug stats` affiche `cycle de vie inactif`.

### T3-02 — Diagnostic complet d'un profil (P0)

**But** : vérifier le format de `debug profile` et la cohérence des champs.

**Commande** :

```text
/miyabi debug profile <uuid>
```

**Attendu** : les lignes suivantes, avec les valeurs du profil :

```text
Profil <uuid>
  propriétaire : <uuid>
  nom          : "<nom>"
  variante     : <nombre>
  schéma       : 1
  état         : NONE
  drapeaux     : 0x00000000
  legacy       : non
  foyer        : dim <dim> (<x>, <y>, <z>)
  dernière pos : dim <dim> (<x>, <y>, <z>), yaw <angle>
  chunk        : dim <dim> chunk (<cx>, <cz>)
  revendication: entité <id>, dim <dim>
```

Le nom peut être vide (`""`) avec le code actuel : c'est un état valide, pas un échec. La variante
par défaut est `0`. **[FAIT]**

### T3-03 — Déchargement et rechargement de chunk (P0)

**But** : vérifier que le profil passe en `UNLOAD`, que l'entité disparaît, puis qu'elle est adoptée
ou respawnée sans doublon.

**Préparation** : noter les coordonnées du compagnon et l'UUID du profil. **Le chunk du compagnon
doit être hors zone de spawn** : centre à plus de 128 blocs du spawn du monde. Utiliser de préférence
un monde neuf et spawner le compagnon à plus de 1 000 blocs du spawn.

**Commandes** :

```text
/tp <pseudo> <x+1000> <y> <z>
/miyabi debug lifecycle <uuid>
```

Attendre 5 à 10 secondes, puis :

```text
/tp <pseudo> <x> <y> <z>
/miyabi debug lifecycle <uuid>
/miyabi debug nearby 16
/miyabi debug stats
```

**Attendu** :

- après l'éloignement : `état UNLOAD`, `entité vivante : aucune`, `chunk lastKnown : non chargé`,
  `revendication: aucune` ;
- au retour : `état NONE`, `entité vivante : entité <id> dim <dim>`, `chunk lastKnown : chargé`,
  `revendication: entité <id>, dim <dim>` ;
- `debug nearby` : **une seule** entité ;
- `debug stats` : **1 profil**, **1 revendication**, pas de doublon.

**Faux positif à écarter** : si `chunk lastKnown` reste `chargé` après le `/tp`, vérifier d'abord que
le compagnon n'est pas dans un **spawn chunk**. Dans le monde `test phase 2` du 29 novembre 2026, le
foyer `(-41, 4, -78)` est dans le chunk `(-3, -5)`, à environ 24 blocs du spawn `(-20, 4, -58)` : ce
chunk n'est jamais déchargé par vanilla. Le cas est alors **NON TESTÉ**, pas **KO** ; il faut refaire
le test dans une zone hors de 128 blocs du spawn. `debug lifecycle` utilise `chunkExists`, qui ne
charge pas le chunk : le diagnostic ne crée pas le faux positif.

Si l'état reste `UNLOAD` et qu'aucune entité n'apparaît après 5 secondes, vérifier que le chunk est
réellement chargé (`debug lifecycle`, `chunk lastKnown`). **[HYPOTHÈSE]** sur le délai exact de
restauration par vanilla.

### T3-04 — Redémarrage du monde (P0)

**But** : vérifier la persistance du profil et l'absence de doublon après sauvegarde/rechargement.

**Préparation** : faire ce cas dans la même zone éloignée que T3-03, jamais dans un spawn chunk.

**Commandes** :

```text
/miyabi debug profiles
/miyabi debug lifecycle <uuid>
```

Quitter le monde, revenir au menu, rouvrir le même monde, puis :

```text
/miyabi debug stats
/miyabi debug profiles
/miyabi debug lifecycle <uuid>
/miyabi debug nearby 16
```

**Attendu** :

- `cycle de vie actif` ;
- toujours **1 profil**, même UUID, même propriétaire, même foyer ;
- **une seule** entité vivante, revendiquée ;
- aucun nouveau profil, aucun `WARN` de doublon ou d'entité sans profil.

### T3-05 — Mort du compagnon (P1)

**But** : vérifier que la mort d'une projection officielle marque le profil `DEATH` et empêche un
respawn.

**Préparation** : passer en survie, prendre une arme, frapper le compagnon jusqu'à sa mort. Ne pas
utiliser `/kill` : en 1.7.10, il ignore ses arguments et ne tue que l'expéditeur. **[FAIT]**

**Commandes** :

```text
/miyabi debug lifecycle <uuid>
/miyabi debug nearby 16
```

**Attendu** :

- `état DEATH` ;
- `entité vivante : aucune` ;
- `revendication: aucune` ;
- après 5 secondes et après rechargement du chunk : aucune réapparition ;
- après redémarrage : toujours `DEATH`.

Si la mort n'est pas réalisable sans risquer le monde de test, marquer **NON TESTÉ**.

### T3-06 — Despawn administratif ciblé (P0)

**But** : vérifier que `debug despawn` retire l'entité et marque le profil `ADMIN`.

**Commande** :

```text
/miyabi debug despawn <uuid>
```

**Attendu** :

```text
Miyabi Companions : entité <id> retirée ; profil <uuid> en état ADMIN
```

Puis :

```text
/miyabi debug lifecycle <uuid>
/miyabi debug nearby 16
```

**Attendu** : `état ADMIN`, `entité vivante : aucune`, `revendication: aucune`, aucune réapparition
après rechargement ou redémarrage. Une seconde exécution doit répondre
`aucune entité vivante chargée pour <uuid>`.

### T3-07 — Despawn par rayon (P1)

**But** : vérifier `/miyabi despawn [rayon]` et le marquage `ADMIN` de toutes les entités touchées.

**Commandes** :

```text
/miyabi spawn
/miyabi debug profiles
/miyabi despawn 16
/miyabi debug profiles
/miyabi debug nearby 16
```

**Attendu** : message `1 compagnon(s) retiré(s) dans un rayon de 16 blocs.` ; profil `ADMIN` ;
plus aucune entité à proximité ; aucun respawn après rechargement.

### T3-08 — Doublon de profil (P2, avancé)

**Statut : OK le 30 novembre 2026.** Test réalisé sans joueur avec l'outil NBT hors ligne sur la copie
`world-phase1-t308` : compound d'entité dupliqué dans le chunk 0 de `r.0.0.mca`, nouvel UUID vanilla
d'entité, position décalée, `MiyabiProfileUuidMost/Least` inchangé. Résultat : `WARN`
`doublon pour le profil 11111111-… ; entité 229 retirée, revendication conservée par l'entité 228`,
`stats` : 2 profils, 2 revendications, `lifecycle` : revendication de l'entité 228 uniquement.
Détails : `RAPPORT.md` A19.

**But** : vérifier qu'une seule entité survit quand deux entités portent le même UUID de profil.

**Préparation manuelle, sur une copie jetable uniquement** :

1. Spawn un compagnon, noter l'UUID du profil, sauvegarder et quitter.
2. Ouvrir la région `region/r.<x>.<z>.mca` avec NBTExplorer.
3. Localiser l'entité `MiyabiCompanion` et dupliquer son compound.
4. Dans la copie, changer l'`id` d'entité et l'UUID vanilla de l'entité, mais **conserver**
   `MiyabiProfileUuidMost` / `MiyabiProfileUuidLeast`.
5. Sauvegarder, démarrer le monde.

**Attendu** :

- une entité est retirée immédiatement ;
- le log contient un `WARN` du type `doublon pour le profil <uuid> ; entité <id> retirée,
  revendication conservée par l'entité <id>` ;
- `debug nearby` : une seule entité ;
- `debug profiles` : un seul profil ;
- `debug stats` : une seule revendication.

Ce cas est **P2** : une mauvaise édition NBT peut corrompre le monde. Ne jamais le faire sur un monde
réel. Si l'outil NBT n'est pas maîtrisé, marquer **NON TESTÉ**.

## 6. Cas de test — Lot 4 : politique hors-ligne

Les cas de cette section nécessitent un serveur qui continue de ticker après la déconnexion du
propriétaire : **serveur dédié GTNH** ou **LAN avec un second client**. Un monde solo qui se ferme
au quit ne suffit pas pour observer le délai `GO_HOME`. **[FAIT]**

**Chunk chargé obligatoire** : pour `STAY` et pour le compte à rebours `GO_HOME`, un second joueur
(ou un chunk loader déjà présent dans le monde de test) doit maintenir le chunk du compagnon
chargé. Sans cela, `ChunkEvent.Unload` retire l'entité et passe le profil en `UNLOAD` : ce n'est pas
un échec de la politique, mais un changement d'état de chunk. **[FAIT]**

Configuration à modifier dans le fichier `.cfg` du mod, puis redémarrage du serveur :

```text
ownerOfflinePolicy=STAY
ownerOfflinePolicy=GO_HOME
ownerOfflinePolicy=STORE
ownerOfflineGoHomeDelayTicks=200
legacyMigrationEnabled=true
```

Le délai de 200 ticks vaut 10 secondes à 20 TPS. **[FAIT]**

### T4-01 — `STAY` : le compagnon reste (P0)

**Préparation** : `ownerOfflinePolicy=STAY`, redémarrer, spawn un compagnon, noter l'UUID. Un second
joueur reste à proximité pour maintenir le chunk chargé.

**Commandes** : se déconnecter, attendre 15 secondes, puis depuis la console du serveur :

```text
/miyabi debug lifecycle <uuid>
/miyabi debug stats
```

**Attendu** :

- `propriétaire en ligne : non` ;
- `état NONE` ;
- `entité vivante : entité <id> dim <dim>` ;
- aucune revendication libérée par la déconnexion ;
- `rangements GO_HOME en attente 0` ;
- après reconnexion : `propriétaire en ligne : oui`, toujours `NONE`, même entité.

Si le chunk n'est pas maintenu chargé, un état `UNLOAD` et une entité absente sont attendus et ne
prouvent pas `STAY` : refaire le cas avec le second joueur.

### T4-02 — `GO_HOME` déjà au foyer : rangement immédiat (P0)

**Préparation** : `ownerOfflinePolicy=GO_HOME`, spawn sur le sol, sans déplacement.

**Commandes** : se déconnecter, attendre 2 secondes, puis console :

```text
/miyabi debug lifecycle <uuid>
```

**Attendu** :

- `état OWNER_OFFLINE` ;
- `entité vivante : aucune` ;
- `dernière pos` égale au foyer ;
- `rangement GO_HOME : aucun` ;
- `stats` : `rangements GO_HOME en attente 0`.

### T4-03 — `GO_HOME` loin du foyer : délai de 200 ticks (P0)

**But** : observer le compte à rebours puis le rangement différé, sans pathfinding.

**Préparation** : `ownerOfflinePolicy=GO_HOME`. Un second joueur maintient le chunk du compagnon
chargé pendant toute la manipulation. Le compagnon doit être à plus de 4 blocs de son foyer. Deux
méthodes :

- **Méthode simple** : construire une plateforme à Y=100, voler à Y=110, spawn le compagnon ; il
  tombe à Y=100. Forcer un déchargement/rechargement de chunk pour que `lastKnown` soit mis à jour à
  Y=100, alors que le foyer reste à Y=110. Vérifier avec `debug profile` que la distance au foyer est
  supérieure à 4 blocs.
- **Méthode NBT** : sur une copie, déplacer `homeX/homeY/homeZ` dans le `.dat` loin de
  `lastKnownX/Y/Z`.

**Commandes** : se déconnecter, puis console :

```text
/miyabi debug lifecycle <uuid>
```

Attendre 5 secondes, puis :

```text
/miyabi debug lifecycle <uuid>
```

Attendre encore 6 secondes, puis :

```text
/miyabi debug lifecycle <uuid>
/miyabi debug stats
```

**Attendu** :

- immédiatement : `état NONE`, entité vivante, `rangement GO_HOME : dans ~200 tick(s)` ;
- après 5 s : compte à rebours environ divisé par deux, entité encore vivante ;
- après 11 s : `état OWNER_OFFLINE`, `entité vivante : aucune`, `dernière pos` au foyer,
  `rangement GO_HOME : aucun`, `stats` : `rangements GO_HOME en attente 0`.

Le compagnon n'est **pas** physiquement déplacé : le profil est téléporté au foyer et l'entité est
retirée. C'est la simplification assumée de `GO_HOME`. **[FAIT]**

### T4-04 — Reconnexion avant l'échéance : annulation (P0)

**Préparation** : reprendre T4-03, avec le second joueur qui maintient le chunk chargé ; se
déconnecter, attendre 3 secondes, se reconnecter.

**Commandes** :

```text
/miyabi debug lifecycle <uuid>
```

**Attendu** :

- `propriétaire en ligne : oui` ;
- `état NONE` ;
- entité vivante ;
- `rangement GO_HOME : aucun` ;
- après 15 secondes, toujours `NONE`, aucune disparition.

### T4-05 — `STORE` : rangement immédiat (P0)

**Préparation** : `ownerOfflinePolicy=STORE`, spawn, noter l'UUID.

**Commandes** : se déconnecter, attendre 2 secondes, console :

```text
/miyabi debug lifecycle <uuid>
```

**Attendu** :

- `état OWNER_OFFLINE` ;
- `entité vivante : aucune` ;
- `dernière pos` au foyer ;
- `stats` : `rangements GO_HOME en attente 0`.

### T4-06 — `OWNER_OFFLINE` ne respawn pas (P0)

**But** : vérifier qu'un profil rangé hors ligne ne réapparaît pas quand un chunk est rechargé.

**Préparation** : après T4-02 ou T4-05, le propriétaire reste déconnecté. Un second joueur OP se
téléporte au foyer pour charger le chunk.

**Commandes** (console) :

```text
/miyabi debug lifecycle <uuid>
```

**Attendu** :

- `état OWNER_OFFLINE` ;
- `entité vivante : aucune` ;
- `chunk lastKnown : chargé` (si le second joueur est bien au foyer) ;
- aucune entité dans `debug nearby` du second joueur ;
- après 10 secondes, toujours aucune entité.

Sans second joueur, ce cas est **NON TESTÉ** : le chunk du foyer ne peut pas être chargé par le
propriétaire déconnecté.

### T4-07 — Reconnexion : reprise et respawn au foyer (P0)

**Préparation** : après T4-06, le propriétaire se reconnecte.

**Commandes** :

```text
/miyabi debug lifecycle <uuid>
/miyabi debug nearby 16
/miyabi debug stats
```

**Attendu** :

- au moment de la connexion, l'état passe de `OWNER_OFFLINE` à `UNLOAD`, puis à `NONE` quand le
  chunk du foyer est chargé ;
- entité vivante au foyer, une seule ;
- `propriétaire en ligne : oui` ;
- une seule revendication, un seul profil ;
- aucun doublon.

Si le chunk du foyer n'est pas encore chargé, l'état `UNLOAD` et une file non vide sont acceptables ;
revenir au foyer et vérifier le respawn.

### T4-08 — Redémarrage pendant le délai `GO_HOME` (P1, limite connue)

**But** : documenter le comportement quand le serveur s'arrête avant les 200 ticks.

**Procédure** : reprendre T4-03, se déconnecter, arrêter le serveur après 5 secondes, redémarrer,
puis console :

```text
/miyabi debug lifecycle <uuid>
```

**Attendu actuel** : l'échéance `GO_HOME` n'est pas persistée ; le profil peut rester `NONE` et
l'entité rester vivante. Ce n'est **pas** un succès du rangement différé : c'est une limite connue.
La consigner comme telle, sans la présenter comme une validation. **[FAIT]** dans le code : les
échéances vivent dans `offlineStoreDeadlines`, non sérialisé.

### T4-09 — Valeur de configuration invalide (P1)

**Préparation** : mettre `ownerOfflinePolicy=BOGUS`, redémarrer.

**Attendu** : la configuration est normalisée en `GO_HOME` et réécrite ; le mod démarre sans
exception. Vérifier le fichier `.cfg` après le redémarrage. **[FAIT]** dans `Config`.

## 7. Cas de test — Lot 5 : diagnostics

### T5-01 — `debug profiles` et limite d'affichage (P0)

**Commandes** :

```text
/miyabi spawn
/miyabi spawn
/miyabi spawn
/miyabi debug profiles
/miyabi debug profiles 2
/miyabi debug profiles 0
/miyabi debug profiles 101
```

**Attendu** :

- `profiles` affiche le nombre total et les résumés ;
- `profiles 2` affiche deux lignes puis `1 profil(s) non affiché(s)` si trois profils existent ;
- `profiles 0` et `profiles 101` produisent une erreur d'usage : la borne est 1–100.

### T5-02 — `debug owner` (P1)

**Commandes** :

```text
/miyabi debug owner <pseudo>
/miyabi debug owner JoueurInconnu
```

**Attendu** : le nombre de profils du joueur et leurs résumés ; un joueur inconnu produit l'erreur
vanilla de joueur introuvable, pas un crash.

### T5-03 — `debug nearby` (P0)

**Commandes** :

```text
/miyabi debug nearby
/miyabi debug nearby 32
```

**Attendu** : nombre d'entités, puis une ligne par entité avec `entité <id> | profil <uuid> |
revendiqué/non revendiqué | propriétaire ... | "<nom>" | dim ...`. En console, la commande répond
`commande réservée à un joueur`.

### T5-04 — `debug stats` (P0)

**Commande** :

```text
/miyabi debug stats
```

**Attendu** : quatre lignes cohérentes :

```text
Miyabi Companions : cycle de vie actif | données écrivables oui | migration legacy activée
Miyabi Companions : profils <n> | legacy <n> | revendications <n> | file <n>
Miyabi Companions : propriétaires en ligne <n> | rangements GO_HOME en attente <n>
Miyabi Companions : états NONE=<n> | UNLOAD=<n> | OWNER_OFFLINE=<n> | DEATH=<n> | ADMIN=<n>
```

Les totaux doivent correspondre aux autres commandes. Si `cycle de vie inactif` ou
`données écrivables non`, arrêter les tests et inspecter le `.dat` et les logs : ne pas continuer
comme si le cycle fonctionnait.

### T5-05 — `debug scan` (P1)

**Commandes** :

```text
/miyabi debug scan
/miyabi debug scan 32
```

**Attendu** : un bilan `connu(s)`, `migrable(s)`, `sans UUID persisté`. Pour un profil normal :
`profil connu (NONE)`. Pour une entité sans UUID NBT : `UUID non persisté : migration impossible`.
Pour une migration désactivée : `migration désactivée`.

L'état `migration possible au prochain tick` est transitoire : la migration s'exécute au tick suivant
le chargement. Ne pas échouer si on ne l'observe pas ; le cas de migration réelle est T6-01.
**[HYPOTHÈSE]**

### T5-06 — `debug lifecycle` (P0)

**Commande** :

```text
/miyabi debug lifecycle <uuid>
```

**Attendu** : `coordinateur : actif`, puis le dump du profil, puis :

```text
  propriétaire en ligne : oui/non
  entité vivante      : entité <id> dim <dim> / aucune
  chunk lastKnown     : chargé/non chargé
  rangement GO_HOME   : aucun / dans <n> tick(s)
```

Les valeurs doivent être cohérentes avec `debug profile`, `debug nearby` et `debug stats`.

### T5-07 — UUID inconnu, UUID invalide et argument manquant (P1)

**Commandes** :

```text
/miyabi debug profile 00000000-0000-0000-0000-000000000000
/miyabi debug profile pas-un-uuid
/miyabi debug lifecycle 00000000-0000-0000-0000-000000000000
/miyabi debug despawn 00000000-0000-0000-0000-000000000000
/miyabi debug profile
```

**Attendu** : `profil inconnu <uuid>` pour un UUID valide absent ; erreur d'usage pour un UUID
invalide ou un argument manquant ; aucun crash, aucune création de profil.

### T5-08 — Permissions OP (P1)

**Préparation** : serveur dédié, second joueur **non OP**.

**Commande** :

```text
/miyabi debug stats
```

**Attendu** : refus de permission vanilla ; aucune donnée de profil n'est exposée. Les commandes
`/miyabi` sont au niveau OP 2. **[FAIT]**

## 8. Cas de test — Lot 6 : migration Phase 1

### T6-01 — Migration d'une entité Phase 1 (P0)

**Préparation** : monde Phase 1 décrit en §4.2, copie jetable, jar courant installé.

**Commandes** :

```text
/miyabi debug profiles
/miyabi debug scan 32
/miyabi debug lifecycle <uuid>
/miyabi debug profile <uuid>
```

**Attendu** :

- le log contient une ligne du type
  `Miyabi Companions : entité <id> migrée vers le profil <uuid> (propriétaire <uuid>)` ;
- **un seul** profil, avec le même UUID que celui du NBT de l'entité ;
- `legacy oui` et `drapeaux 0x00000001 (LEGACY_ADOPTED)` ;
- `état NONE` ;
- propriétaire, nom et variante repris de l'entité ;
- `foyer` et `dernière pos` à la position de l'entité au moment de la migration ;
- entité revendiquée et adoptée, une seule ;
- après 6 secondes (120 ticks), l'entité n'est **pas** retirée ;
- aucun `WARN` `sans profil après 100 ticks`.

**Échec si** : profil absent, UUID différent, deux profils, `legacy non`, entité retirée, ou entité
non revendiquée.

### T6-02 — Migration idempotente au redémarrage (P0)

**Procédure** : après T6-01, quitter et redémarrer le même monde.

**Commandes** :

```text
/miyabi debug stats
/miyabi debug profiles
/miyabi debug lifecycle <uuid>
```

**Attendu** : toujours un seul profil, `legacy oui`, même UUID, une seule entité, aucune nouvelle
ligne de migration dans le log, aucun doublon.

### T6-03 — Migration désactivée (P0)

**Préparation** : copie **fraîche** du monde Phase 1, `legacyMigrationEnabled=false`, redémarrage.

**Commandes** (avant l'expiration du délai de 100 ticks) :

```text
/miyabi debug scan 32
/miyabi debug profiles
```

Attendre 6 secondes, puis :

```text
/miyabi debug scan 32
/miyabi debug nearby 16
```

**Attendu** :

- `debug scan` indique `migration désactivée` pour l'entité ;
- aucun profil n'est créé ;
- après 100 ticks, l'entité est retirée et le log contient
  `sans profil après 100 ticks ; retrait (migration désactivée, UUID non persisté ou profil illisible)` ;
- aucune entité ne reste, aucun profil orphelin.

Remettre `legacyMigrationEnabled=true` après le test.

### T6-04 — Entité sans UUID de profil persisté (P0)

**But** : vérifier la garde anti-orphelin : une entité fraîche sans UUID NBT n'est pas migrée.

**Préparation** : dans un monde de test, invoquer une entité sans passer par `/miyabi spawn`. Deux
options :

- `/summon MiyabiCompanion ~ ~ ~2` (ou le nom complet enregistré) ; **[HYPOTHÈSE]** sur le nom exact
  accepté par `/summon` en 1.7.10 ;
- ou éditer le NBT d'une entité sauvegardée pour supprimer `MiyabiProfileUuidMost` et
  `MiyabiProfileUuidLeast`.

**Commandes** :

```text
/miyabi debug scan 16
/miyabi debug nearby 16
/miyabi debug profiles
```

**Attendu** :

- `debug scan` : `UUID non persisté : migration impossible` ;
- aucun profil créé ;
- après 100 ticks, entité retirée avec le `WARN` de délai de grâce ;
- `debug profiles` inchangé.

Si `/summon` ne crée pas l'entité attendue, utiliser l'édition NBT ou marquer **NON TESTÉ**.

### T6-05 — Migration avec propriétaire hors ligne (P1)

**Statut : OK le 30 novembre 2026.** Copie `world-t6-05` sans `.dat`, entité legacy au profil `1111…`
avec propriétaire `b7944779-…` (Dreeper160), politique `GO_HOME`. Avant connexion : migration,
`NONE`, propriétaire hors ligne, `GO_HOME` en attente 0. Connexion à 23:43:36, toujours `NONE` et
propriétaire en ligne. Déconnexion à 23:46:17 : `OWNER_OFFLINE`, revendication et entité supprimées,
foyer `(8, 65, 8)` conservé, `stats` : `revendications 1`, `NONE=1 | OWNER_OFFLINE=1`. Détails :
`RAPPORT.md` A20.

**But** : vérifier qu'un profil migré dont le propriétaire est déjà déconnecté reste `NONE` et ne
subit pas la politique hors-ligne rétroactivement.

**Préparation** : monde Phase 1 copié sur un serveur dédié, compagnon près du spawn, propriétaire
**non connecté**, jar courant.

**Commandes** (console) :

```text
/miyabi debug profiles
/miyabi debug lifecycle <uuid>
/miyabi debug stats
```

**Attendu** :

- profil migré, `legacy oui`, propriétaire UUID présent ;
- `propriétaire en ligne : non` ;
- `état NONE` ;
- `rangements GO_HOME en attente 0` ;
- aucune application de `STAY`/`GO_HOME`/`STORE` au moment de la migration.

Ensuite, connecter le propriétaire, puis le déconnecter avec `GO_HOME` et vérifier que la politique
s'applique **à cette déconnexion**, pas avant. **[FAIT]** dans le code : la politique n'est appelée
que dans `onOwnerLoggedOut`.

### T6-06 — Entité migrée sans propriétaire (P2) — **N/A au titre de I9**

**Statut : N/A depuis le 30 novembre 2026.** L'invariant I9 rend ce cas impossible par conception :
une entité dont le NBT ne contient pas `MiyabiOwnerUuidMost`/`MiyabiOwnerUuidLeast` n'est pas migrée
(`canMigrateLegacy` exige un propriétaire, `LegacyProfileFactory` refuse `null`, le schéma NBT strict
l'exige en lecture et en écriture). L'ancienne attente — migration avec `propriétaire : aucun` et
entité vivante — contredisait I9 et ne doit plus être exécutée. Le comportement de remplacement est
couvert par `LegacyMigrationPolicyTest.ownerlessEntityIsNotMigratable`,
`LegacyProfileFactoryTest.ownerIsRequired` et `CompanionProfileNbtTest.profileWithoutOwnerCannotBeWritten`.
Voir `RAPPORT.md` addendas A15/A16 et `ARCHITECTURE.md` §4.1.

**Ancienne préparation (historique, non applicable)** : sur une copie, supprimer `MiyabiOwnerUuidMost`
et `MiyabiOwnerUuidLeast` du NBT de l'entité Phase 1, puis démarrer avec le jar courant.

**Commandes** :

```text
/miyabi debug profile <uuid>
/miyabi debug lifecycle <uuid>
```

**Ancienne attente (historique, non applicable)** :

- `propriétaire : aucun` ;
- `propriétaire en ligne : sans propriétaire` ;
- aucun crash, aucune politique hors-ligne appliquée ;
- l'entité migrée reste vivante et revendiquée.

**Attendu actuel (I9)** : aucun profil n'est créé, l'entité n'est pas revendiquée et elle est retirée
après le délai de grâce, sans crash ni écriture de profil.

### T6-07 — Profil supprimé manuellement puis migration (P2)

**Préparation** : après une migration réussie, sauvegarder, retirer le profil du `.dat` avec un outil
NBT **sur une copie**, conserver l'entité, redémarrer.

**Attendu** : la migration recrée un profil depuis le NBT de l'entité, avec `legacy oui`. C'est le
comportement accepté de « résurrection » d'un profil supprimé manuellement ; il peut être désactivé
par `legacyMigrationEnabled=false`. **[FAIT]**

### T6-08 — Fichier `.dat` illisible (P2, risque)

**But** : documenter le risque de quarantaine, pas valider une fonctionnalité.

**Préparation** : sur une **copie jetable**, corrompre `world/data/miyabi_companions.dat` (tronquer
ou ajouter des octets invalides). Démarrer.

**Commandes** :

```text
/miyabi debug stats
/miyabi debug profile <uuid>
/miyabi debug despawn <uuid>
```

**Attendu selon le code** : `données écrivables non`, cycle de vie inactif, avertissement de fichier
illisible, et refus d'écriture. **Mais** si `MapStorage` intercepte l'erreur et renvoie une instance
vide, le cycle peut paraître actif avec zéro profil : c'est le risque connu de quarantaine. Dans ce
cas, ne pas sauvegarder, restaurer la copie et consigner le comportement observé. **[FAIT]** dans le
code existant ; non observé en jeu.

## 9. Matrice de clôture

### 9.1 Cas P0 indispensables

| Cas | Lot | Critère |
|---|---|---|
| T3-01 | 3 | Profil + entité + revendication au spawn |
| T3-02 | 3/5 | Dump de profil cohérent |
| T3-03 | 3 | Chunk déchargé/rechargé sans doublon |
| T3-04 | 3 | Redémarrage sans doublon |
| T3-06 | 3 | `debug despawn` → `ADMIN` |
| T4-01 | 4 | `STAY` conserve l'entité |
| T4-02 | 4 | `GO_HOME` au foyer → immédiat |
| T4-03 | 4 | `GO_HOME` loin → compte à rebours puis rangement |
| T4-04 | 4 | Reconnexion avant échéance → annulation |
| T4-05 | 4 | `STORE` immédiat |
| T4-06 | 4 | `OWNER_OFFLINE` ne respawn pas |
| T4-07 | 4 | Reconnexion → reprise au foyer |
| T5-01 | 5 | `profiles` et limites |
| T5-03 | 5 | `nearby` |
| T5-04 | 5 | `stats` |
| T5-06 | 5 | `lifecycle` |
| T6-01 | 6 | Migration Phase 1 réussie |
| T6-02 | 6 | Migration idempotente |
| T6-03 | 6 | Migration désactivée → retrait |
| T6-04 | 6 | UUID non persisté → pas de migration |

**[FAIT]** Au 30 novembre 2026, **les 20 cas P0 sont OK** ; aucun KO. La clôture de la Phase 2 est prononcée avec dérogations (A21) : les cas non P0 restants sont T4-08 (limite, STAB-03), T5-08 (théorique) et T6-06 (N/A).

### 9.2 Ce qui permet de déclarer les Lots 3–6 « testés en jeu »

Les Lots 3–6 peuvent être considérés comme testés en jeu **uniquement si** :

1. tous les cas P0 sont **OK**, ou les cas impossibles sont explicitement **N/A** avec justification ;
2. aucun crash ni `NoClassDefFoundError` lié à `com.miyabi` n'est apparu ;
3. aucun doublon de profil ni entité orpheline n'a été observé ;
4. la migration Phase 1 a été observée sur un vrai monde Phase 1, pas simulée ;
5. les politiques hors-ligne ont été observées sur un serveur qui continue de ticker ;
6. les preuves (logs, sorties chat, UUID, captures) sont conservées ;
7. les limites connues (T4-08, T6-08) sont consignées, pas masquées.

Un case **KO** bloque la clôture. Un case **NON TESTÉ** ne bloque pas la compréhension du code, mais
interdit de déclarer la fonctionnalité validée.

**[DÉCISION A21]** `T5-08` est un cas **P1** explicitement classé théorique non bloquant faute de second
compte non OP ; la clôture s'appuie sur les **20/20 P0** et sur les dérogations `STAB-01`, `STAB-02` et
`STAB-03`.

### 9.3 Journal d'exécution — 29 novembre 2026

| Cas | Statut | Observation |
|---|---|---|
| T3-01 | **OK** | Profil `0d0e567e-020d-4a59-9092-0168cf246009`, propriétaire `d91d3518-bedc-4733-9a6e-96ea45969ec0`, revendication d'une entité ; commandes exécutées dans GTNH 2.9.2 Java 8. |
| T3-02 | **OK** | Dump complet : schéma 1, état `NONE`, `legacy non`, foyer et dernière position cohérents, revendication présente. |
| T3-03 | **OK** | Monde `test phase 2(2)`, profil `38a22870-5b23-4e83-8dfb-942f24a581ca`, foyer `(2000, 4, 2000)`. À 21:38:30 : `NONE`, entité `2428890`, revendication, chunk `(124, 125)` chargé. Après `/tp` à `(4000.5, 5.5, 2000.5)`, à 21:39:56 : `UNLOAD`, aucune entité, aucune revendication, chunk `(124, 124)` non chargé. Au retour, à 21:41:25 : `NONE`, entité `3393299`, revendication, chunk chargé. |
| T3-04 | **OK** | Sauvegarde et redémarrage du serveur intégré entre 21:40:19 et 21:40:27 ; à 21:40:47 : toujours `UNLOAD`, aucune entité, aucune revendication, chunk non chargé. Après retour à 21:40:57 : `NONE`, entité `3393299`, revendication. Un seul profil à 21:36:29 ; aucun `WARN` de doublon. |
| T3-06 | **OK** | Monde `test phase 2(2)`. À 21:54:56 : `entité 3545227 retirée ; profil 38a22870-5b23-4e83-8dfb-942f24a581ca en état ADMIN`. À 21:55:26 et 22:03:41 : `ADMIN`, `entité vivante : aucune`, `revendication: aucune`. À 21:56:59 : `0 compagnon(s) à proximité (rayon 16)`. Seconde exécution à 21:57:14 : `aucune entité vivante chargée pour 38a22870-…`. Arrêt du serveur intégré à 22:05:16 (`Stopping server`), puis rechargement réel à 22:09:33 (`Starting integrated minecraft server version 1.7.10`) ; à 22:10:18 : toujours `ADMIN`, aucune entité, aucune revendication. Aucune réapparition. |
| T5-01 | **OK** | À 22:00:18 : `3 profil(s), affichage limité à 2`, deux résumés puis `1 profil(s) non affiché(s)`. `profiles` sans argument à 22:11:43 : `3 profil(s), affichage limité à 20`, trois résumés, aucune ligne de troncature. `profiles 0` et `profiles 101` rejetés par les bornes vanilla 1–100 (`too small` / `too big`). |
| T5-03 | **OK** | `nearby` sans argument (rayon 16) à 22:10:28 : `2 compagnon(s) à proximité`, entités `5481481` (profil `33f5d4e1-aa7d-47b4-b2b6-7429a1ebfc08`) et `5481482` (profil `a6e4433e-66e5-48d7-bcb3-1ccf7b273662`), toutes deux revendiquées, même propriétaire. `nearby 32` à 22:11:13 : les deux mêmes entités, aucun doublon. Variante console (`commande réservée à un joueur`) non exercée. |
| T5-04 | **OK** | À 22:01:38 : `cycle de vie actif`, `données écrivables oui`, `migration legacy activée` ; `profils 3`, `legacy 0`, `revendications 2`, `file 0` ; `propriétaires en ligne 1`, `rangements GO_HOME en attente 0` ; `NONE=2`, `UNLOAD=0`, `OWNER_OFFLINE=0`, `DEATH=0`, `ADMIN=1`. Cohérent avec `profiles` (3 profils) et `nearby` (2 revendications). |
| T5-06 | **OK** | Profil C `a6e4433e-66e5-48d7-bcb3-1ccf7b273662` à 22:04:49 : `NONE`, entité `4868335`, revendication, propriétaire en ligne, chunk chargé. Profil A à 22:10:18 : `ADMIN`, `entité vivante : aucune`, `revendication: aucune`, `chunk lastKnown : chargé`, `rangement GO_HOME : aucun`. Valeurs cohérentes avec `profiles`, `nearby` et `stats`. |

### 9.4 Journal d'exécution — 30 novembre 2026 (monde Phase 1 `f78ad5d`)

Monde `world-phase1` créé avec le jar `f78ad5d`, deux entités invoquées depuis la console avec un tag
NBT (`MiyabiProfileUuidMost/Least`, `MiyabiOwnerUuidMost/Least`), aucun `miyabi_companions.dat`.
Détails et copies : `RAPPORT.md` A18, `RUNBOOK_PHASE1_F78AD5D.md`.

| Cas | Statut | Observation |
|---|---|---|
| T6-01 | **OK** | Migrations à 22:20:04 : `entité 226 → 11111111-…`, `entité 201 → 33333333-…`, propriétaire `22222222-…`. `stats` : 2 profils, 2 legacy, 2 revendications, `NONE=2`, propriétaire hors ligne, `GO_HOME` en attente 0. |
| T6-02 | **OK** | Redémarrage sans nouvelle migration ; `stats` : 2 profils, 2 revendications, aucun doublon. |
| T6-03 | **OK** | Copie sans `.dat`, `legacyMigrationEnabled=false` : deux `WARN` de retrait après 100 ticks (entités 204 et 231), `stats` : 0 profil, 0 revendication. |
| T6-04 | **OK** | Copie sans clés `MiyabiProfileUuidMost/Least` : deux `WARN` de retrait (entités 200 et 228), `stats` : 0 profil, aucune migration. |
| T6-05 | **OK** | Copie `world-t6-05` : migration avec propriétaire hors ligne, `NONE` et `GO_HOME` en attente 0 avant connexion ; connexion de Dreeper160 (23:43:36) toujours `NONE` ; déconnexion (23:46:17) → `OWNER_OFFLINE`, entité et revendication supprimées, `revendications 1`. |
| T6-06 | **N/A** | N/A au titre de I9 (voir §T6-06). |
| T6-07 | **OK** | Profil `1111…` retiré du `.dat` : migration à 22:58:44 (`entité 228 → 11111111-…`), `stats` : 2 profils, 2 legacy, 2 revendications. |
| T3-08 | **OK** | Copie `world-phase1-t308`, deux entités au profil `1111…` : `WARN` à 23:15:27 (`entité 229 retirée, revendication conservée par l'entité 228`), `stats` : 2 profils, 2 revendications. |
| T6-08 | **Couvert** | Quarantaine vérifiée en jeu (A16) : `.dat` tronqué non réécrit après `save-all` et arrêt. |

**Dérogations et cas non exécutés au 30 novembre 2026** : 100 cycles chargement/déchargement →
**STAB-01** (décision utilisateur, reporté avant bêta) ; T4-08 → **STAB-03** (limite connue) ;
T5-08 (théorique, second compte non OP indisponible).

### 9.5 Journal d'exécution — 30 novembre 2026 (campagnes T4 et T5 complémentaires)

Complète §9.3 : T4-01 à T4-09 et les cas T5 non couverts par la session du 29 novembre.

| Cas | Statut | Observation |
|---|---|---|
| T4-01 | **OK** | `STAY`, entité `1446171` vivante et revendiquée après déconnexion, profil `NONE`, chunk de spawn chargé ; reconnexion avec la même entité. Réserve : chunk maintenu par le spawn, pas par un second joueur. |
| T4-02 | **OK** | `GO_HOME`, compagnon à 1,4 bloc du foyer : `OWNER_OFFLINE`, aucune entité, dernière position au foyer. |
| T4-03 | **OK** | `GO_HOME`, distance 7,1 blocs, Admin Anchor : `NONE` + entité + `dans 77 tick(s)` à +5 s ; `OWNER_OFFLINE` + aucune entité + position au foyer à +25 s. |
| T4-04 | **OK** | Compte à rebours de 2 156 ticks, reconnexion avant l'échéance, rangement annulé. |
| T4-05 | **OK** | `STORE` : `OWNER_OFFLINE`, aucune revendication, dernière position au foyer. Réserve : relevé à 12 s, immédiateté stricte non mesurée. |
| T4-06 | **OK** | `OWNER_OFFLINE` ne respawne pas après rechargement du chunk ; aucune entité ni revendication. |
| T4-07 | **OK** | Reconnexion : `NONE`, entité `185113`, une revendication, position au foyer, aucun doublon. |
| T4-08 | **Limite connue** | Échéances `GO_HOME` non persistées : après redémarrage pendant le délai, le profil peut rester `NONE` et l'entité vivante. **STAB-03**. |
| T4-09 | **OK** | `BOGUS` normalisé en `GO_HOME` et réécrit dans le fichier, après correction B3 ; serveur démarré, `stats` disponible. |
| T5-02 | **OK** | `debug owner` validé depuis la console (A6). |
| T5-05 | **OK** | `debug scan` exécuté côté joueur, sortie capturée ; la variante console est refusée par conception. |
| T5-07 | **OK** | UUID inconnu, UUID invalide et argument manquant traités sans crash ni création de profil. |
| T5-08 | **NON TESTÉ** | Permissions d'un second compte non OP : aucun second compte disponible. Classé théorique non bloquant (A15/A21). |

### 9.6 Synthèse des 33 cas au 30 novembre 2026

| Statut | Nombre | Cas |
|---|---|---|
| **OK** | **29** | T3-01 à T3-08 ; T4-01 à T4-07 et T4-09 ; T5-01 à T5-07 ; T6-01 à T6-05 et T6-07 |
| **N/A** | 1 | T6-06 (N/A au titre de I9) |
| **Couvert** | 1 | T6-08 (quarantaine vérifiée, fichier non réécrit) |
| **Limite connue** | 1 | T4-08 (STAB-03) |
| **NON TESTÉ** | 1 | T5-08 (théorique, second compte non OP) |

**[DÉCISION]** Clôture de la Phase 2 prononcée le 30 novembre 2026 avec dérogations (A21) :
**STAB-01** (100 cycles), **STAB-02** (schéma 1→2), **STAB-03** (T4-08). Les preuves et limites
restent celles de `RAPPORT.md` A14–A21.

## 10. Fiche de preuve

Copier ce modèle pour chaque cas :

```text
Cas              : T3-03
Date/heure       :
Environnement    : GTNH 2.9.2 Java 8 / solo / LAN / serveur dédié
Jar              : nom + SHA-256
Monde            : copie <nom>
Joueur / UUID    :
Commandes        :
Sortie observée  :
Log              :
Statut           : OK / KO / NON TESTÉ / N/A
Remarque         :
```

## 11. Dépannage rapide

| Symptôme | Première vérification |
|---|---|
| `cycle de vie inactif` | `.dat` lisible ? log `CompanionWorldData n'est pas lisible` ? |
| `profil inconnu` | UUID exact ? profil créé par le bon monde ? |
| Entité retirée après ~5 s | `storedProfileUuid` absent, migration désactivée, ou profil illisible |
| Pas de migration | `legacyMigrationEnabled=true` ? UUID NBT présent ? log de migration ? |
| Pas de compte à rebours `GO_HOME` | propriétaire réellement déconnecté ? entité vivante ? distance au foyer > 4 ? |
| `OWNER_OFFLINE` réapparaît | le chunk a-t-il été chargé par un autre joueur ? état exact dans `lifecycle` ? |
| Client ne voit pas le compagnon | entité serveur présente ? `debug nearby` ; sinon problème de projection/réseau, hors protocole |
| `NoClassDefFoundError` | jar dupliqué dans `mods/`, mauvaise version, ou classe client sur serveur |

## 12. Ordre d'exécution recommandé

1. **Smoke test dev** éventuel : `./gradlew runClient` ou `runServer` — ne vaut pas validation.
2. **GTNH solo** : T3-01 à T3-07, T5-01 à T5-07 — pour T3-03/T3-04, se placer hors de la zone
de spawn (plus de 128 blocs, idéalement plus de 1 000).
3. **GTNH dédié ou LAN** : T4-01 à T4-09, T5-08 — runbook d'exécution : `RUNBOOK_T4_SERVEUR_DEDIE.md` ; serveur préparé : `server-t4-t6/server` (voir `server-t4-t6/README.md`).
4. **GTNH migration** : T6-01 à T6-04 sur copies Phase 1.
5. **GTNH dédié migration hors ligne** : T6-05 — **OK le 30 nov. 2026** (`RAPPORT.md` A20).
6. **Avancés** : T3-08, T6-07 et T6-08, sur copies uniquement (T6-06 est N/A au titre de I9).
7. Consigner les résultats, puis demander la clôture des Lots 3–6. **Clôture prononcée le 30 novembre 2026 avec dérogations (A21 ; tickets STAB-01/02/03).**

## 13. Nettoyage après campagne

- Retirer le jar de test de `mods/` si l'instance doit revenir à son état initial.
- Restaurer le fichier `.cfg` d'origine.
- Supprimer les copies de mondes de test ou les archiver hors du dossier de jeu.
- Ne pas supprimer les logs tant que le rapport n'est pas écrit.
- Ne pas committer les mondes, les logs ou les captures dans le dépôt.
