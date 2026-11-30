# RUNBOOK T4 — Politique hors-ligne sur serveur GTNH 2.9.2 Java 8 dédié

> Document d'exécution des cas **T4-01 à T4-09** de `TEST_PROTOCOL_LOTS_3_6.md`, section 6.
> Cible : Minecraft 1.7.10, Forge 10.13.4.1614, GT New Horizons 2.9.2, Java 8, bytecode 52.
> **Le serveur dédié a été préparé, l'EULA acceptée et le serveur lancé par l'agent le 29 novembre
> 2026, sur autorisation explicite de l'utilisateur** (voir `RAPPORT.md`, `INT-20261129-20`). Les cas
> T4-01 à T4-09 restent exécutés par vous : l'agent ne joue pas à votre place.
>
> Statuts : **[FAIT]** vérifié dans le code ou un document, **[HYPOTHÈSE]** plausible non vérifié,
> **[PROPOSITION]** à valider, **[INCONNU]** non disponible.

## 0. Ce que ce runbook prouve — et ce qu'il ne prouve pas

- Il prouve que le **code** applique la politique au moment de `PlayerLoggedOutEvent`, avec un délai
  en ticks et un rangement au foyer. **[FAIT]** — `CompanionLifecycleHandler.onPlayerLoggedOut` et
  `CompanionLifecycle.onOwnerLoggedOut`.
- Il ne prouve **rien** tant que les cas ne sont pas exécutés sur un serveur qui continue de ticker
  après la déconnexion. Un monde solo qui se ferme au quit ne convient pas. **[FAIT]** — section 6
  du protocole.
- Un succès de T4 ne prouve pas T5, T6, ni l'absence de régression sur les autres lots.

## 1. Prérequis

### 1.1 Serveur

| Élément | Attendu |
|---|---|
| Serveur | GTNH 2.9.2 dédié, Forge 10.13.4.1614, **Java 8** |
| Jar du mod | le même jar que côté client, version identique (référence : `miyabicompanions-76c9301-…-dirty.jar`, 69 106 octets, bytecode 52) |
| Monde | **copie jetable** d'un monde de test, jamais le monde principal |
| `server.properties` | `level-name` pointant sur la copie ; `online-mode` selon la méthode à deux joueurs (§1.2) |
| EULA | `eula.txt` à **`eula=true`** depuis le 29 novembre 2026, sur votre autorisation explicite |
| Accès | console serveur disponible ; compte OP niveau 2 pour les commandes en jeu |
| Installation prête et démarrée | `server-t4-t6/server` — pack officiel 2.9.2 Java 8, jar Miyabi, `eula=true`, `online-mode=false`, `ops.json` prérempli ; serveur lancé le 29 novembre 2026 à 22:50 (`Done (44.152s)!`) et toujours en écoute ; voir `server-t4-t6/README.md` |

Le jar doit être présent côté serveur **et** côté client : le serveur décide, mais le client doit
connaître l'entité pour l'afficher. **[FAIT]** — `CommonProxy.preInit` enregistre l'entité des deux
côtés.

### 1.2 Deux joueurs : obligatoire pour la majorité des cas

`STAY` et le compte à rebours `GO_HOME` exigent qu'un **autre** joueur (ou un chunk loader) maintienne
le chunk du compagnon chargé pendant que le propriétaire est déconnecté. Sinon `ChunkEvent.Unload`
passe le profil en `UNLOAD` : ce n'est pas un échec de la politique. **[FAIT]** — section 6 du
protocole.

**Méthode retenue le 29 novembre 2026 : PC + téléphone en `online-mode=false`.**

- Le serveur est en `online-mode=false` : deux pseudos distincts suffisent, sans second achat.
- Pseudos imposés : `Dreeper160` (PC, compte Microsoft utilisé hors ligne) et `dreeper160friend`
  (téléphone, Amethyst Launcher en compte hors ligne). La casse compte.
- UUID hors-ligne, dérivés de `MD5("OfflinePlayer:" + pseudo)` avec version 3 et variant RFC 4122,
  recalculés le 29 novembre 2026 :
  - `Dreeper160` → `b7944779-8098-3f12-b544-82a1b32a256c`
  - `dreeper160friend` → `ab617a78-e0b9-3a04-82c2-6ac8e27a3cc9`
  **[FAIT]** — identiques aux deux entrées de `server/ops.json`.
- `server/ops.json` prérempli : les deux pseudos sont OP niveau 2 dès leur première connexion, ce qui
  couvre `/miyabi` et `/tp` (T4-06).
- PC : `localhost:25565`. Téléphone : IP LAN du PC, ici **`172.16.3.14:25565`** (Wi-Fi ; à revérifier
  avec `ipconfig` si le réseau change).
- **Attention** : en mode hors-ligne, les UUID sont dérivés du pseudo. Un monde créé en ligne puis
  rouvert hors ligne (ou l'inverse) change les UUID propriétaires et rend les profils orphelins. Ne
  jamais mélanger les deux modes sur un même monde de test. **[FAIT]** pour la dérivation v3 et pour
  l'usage de `getUniqueID()` comme identité propriétaire.
- Pour T6, un monde Phase 1 créé en ligne impose soit un passage temporaire en `online-mode=true`
  avec le vrai compte, soit d'assumer l'écart d'UUID ; à trancher avant la copie du monde.

- **Piège 1.7.10** : la commande console `list` n'existe pas dans Minecraft 1.7.10 (elle apparaît en
  1.8) ; elle répond `Unknown command`. Pour compter les joueurs, utilisez la touche Tab en jeu ou
  les commandes de diagnostic du mod (`/miyabi debug nearby`, `/miyabi debug stats`).

### 1.3 Sauvegarde

- Copier le monde avant la campagne : `saves/<monde>` ou le dossier `level-name` du serveur.
- Conserver `logs/latest.log` et le `.dat` (`world/data/miyabi_companions.dat`) à la fin de chaque
  phase.
- Ne pas réutiliser un profil passé en `ADMIN` ou `DEATH` : la politique ignore les états terminaux.
  Pour un nouveau cas, invoquer un **nouveau** compagnon. **[FAIT]** — `isTerminal` dans
  `CompanionLifecycle`.

## 2. Configuration exacte

### 2.1 Fichier

Le mod lit sa configuration au **preInit** via `event.getSuggestedConfigurationFile()`.
**[FAIT]** — `CommonProxy.preInit`. Le nom est fixé par FML 1.7.10 lui-même :
`FMLPreInitializationEvent.applyModContainer` construit
`new File(configurationDir, activeContainer.getModId() + ".cfg")`. Avec le `modid`
`miyabicompanions`, le fichier est donc **`<gameDir>/config/miyabicompanions.cfg`**.
**[FAIT]** — source FML 1.7.10 et jar Forge du pack vérifiés par `javap` le 29 novembre 2026 ; le
serveur préparé contient déjà ce fichier.

Le fichier est créé au premier démarrage du serveur avec le mod. Toute modification exige un
**redémarrage complet** : aucune commande ne recharge la configuration. **[FAIT]** — lecture unique
dans `Config.synchronizeConfiguration`.

### 2.2 Clés utiles

Dans la section `general`, le format Forge 1.7.10 est le suivant :

```cfg
general {
    S:ownerOfflinePolicy=GO_HOME
    I:ownerOfflineGoHomeDelayTicks=200
    B:legacyMigrationEnabled=true
}
```

| Clé | Valeurs | Effet |
|---|---|---|
| `S:ownerOfflinePolicy` | `STAY`, `GO_HOME`, `STORE` | politique appliquée à la déconnexion ; valeur inconnue normalisée en `GO_HOME` |
| `I:ownerOfflineGoHomeDelayTicks` | 0 à 24 000 | délai `GO_HOME` en ticks ; 200 = 10 s à 20 TPS ; 0 = immédiat |
| `B:legacyMigrationEnabled` | `true` / `false` | migration Phase 1 ; laisser `true` pour T4 |

Ne pas dupliquer une clé : Forge garde la première occurrence et peut réécrire le fichier.
**[HYPOTHÈSE]** sur le comportement de doublon, sans incidence si le fichier est édité proprement.

### 2.3 Ce que la configuration ne montre pas

Aucune commande de diagnostic n'affiche la politique courante : `debug stats` n'expose que
`migration legacy activée/désactivée`. La politique se vérifie **par le comportement** (T4-01, T4-02,
T4-05). **[FAIT]** — `CommandMiyabi.debugStats`.

## 3. Préparation commune à chaque phase

1. Démarrer le serveur (action utilisateur), se connecter avec le propriétaire et le second joueur.
2. Vérifier que les deux joueurs sont OP (`/op <pseudo>` depuis la console si nécessaire).
3. Depuis la console ou en jeu :

```text
/miyabi spawn <proprietaire>
/miyabi debug profiles
/miyabi debug profile <uuid>
/miyabi debug stats
```

4. Noter dans la fiche de preuve :
   - l'UUID du profil (ligne `38a22870-… | <owner> | "<nom>" | NONE | …`) ;
   - le foyer `dim 0 (x, y, z)` ;
   - la dernière position ;
   - le nombre de profils, de revendications et de propriétaires en ligne.

Repères de lecture :

- `propriétaires en ligne` compte les joueurs connectés suivis par le coordinateur, pas seulement
  ceux qui possèdent un compagnon. Avec deux joueurs connectés, la valeur attendue est 2.
  **[FAIT]** — `onOwnerLoggedIn` ajoute tout UUID connecté.
- `rangements GO_HOME en attente` compte les **propriétaires** ayant une échéance, pas les
  compagnons. Un propriétaire avec trois compagnons ne crée qu'une échéance. **[FAIT]** —
  `offlineStoreDeadlines` est indexé par UUID propriétaire.
- Le compte à rebours affiché par `debug lifecycle` est celui du propriétaire du profil.

## 4. Fiches de cas

### T4-01 — `STAY` : le compagnon reste (P0)

**Config** : `S:ownerOfflinePolicy=STAY`, redémarrer.

**Préparation** : compagnon invoqué, chunk maintenu chargé par le second joueur, qui doit rester à
portée de chargement du serveur (`view-distance=8` dans le pack GTNH 2.9.2 préparé). Noter
l'`entityId` et l'UUID.

**Commandes** : le propriétaire se déconnecte (quit complet, pas `/kick`). Attendre 15 s. Depuis la
console :

```text
/miyabi debug lifecycle <uuid>
/miyabi debug stats
```

**Attendu** :

- `propriétaire en ligne : non` ;
- `état         : NONE` ;
- `entité vivante      : entité <id> dim 0` — même `entityId` qu'avant ;
- `revendication: entité <id> dim 0` ;
- `rangement GO_HOME   : aucun` ;
- `rangements GO_HOME en attente 0` ;
- `propriétaires en ligne` diminué de 1.

**Reconnexion** : `propriétaire en ligne : oui`, toujours `NONE`, même entité.

**Échec typique** : `état UNLOAD` et entité absente = chunk déchargé, pas un défaut de `STAY`.

### T4-02 — `GO_HOME` déjà au foyer : rangement immédiat (P0)

**Config** : `S:ownerOfflinePolicy=GO_HOME`, `I:ownerOfflineGoHomeDelayTicks=200`, redémarrer.

**Préparation** : invoquer le compagnon **sans se déplacer**. Vérifier avec `debug profile` que la
dernière position est à moins de **4 blocs** du foyer, même dimension. **[FAIT]** —
`HOME_RADIUS_BLOCKS = 4.0`.

**Commandes** : déconnexion, attendre 2 s, console :

```text
/miyabi debug lifecycle <uuid>
```

**Attendu** :

- `état         : OWNER_OFFLINE` ;
- `entité vivante      : aucune` ;
- `dernière pos` égale au foyer ;
- `revendication: aucune` ;
- `rangement GO_HOME   : aucun` ;
- `stats` : `rangements GO_HOME en attente 0`.

**Nuance** : si aucune entité n'est chargée au moment de la déconnexion, `GO_HOME` range
immédiatement (`decide(false, …)` → `STORE`). C'est conforme, mais cela ne prouve pas la règle des
4 blocs ; pour la prouver, l'entité doit être chargée. **[FAIT]** — `OwnerOfflinePolicy.decide`.

### T4-03 — `GO_HOME` loin du foyer : délai de 200 ticks (P0)

**Config** : `GO_HOME`, délai 200.

**Préparation** : second joueur maintenant le chunk chargé. Le compagnon doit être à **plus de
4 blocs** du foyer, même dimension. Méthode du protocole :

1. construire une plateforme à Y=100 ;
2. voler à Y=110 et invoquer le compagnon : le foyer est enregistré à Y≈110, le compagnon tombe ;
3. provoquer un déchargement/rechargement du chunk (s'éloigner puis revenir, ou passer par le second
   joueur) pour que `lastKnown` descende à Y≈100 ;
4. vérifier dans `debug profile` : `foyer` Y≈110, `dernière pos` Y≈100.

**Commandes** : déconnexion, puis console :

```text
/miyabi debug lifecycle <uuid>        ← immédiatement
/miyabi debug lifecycle <uuid>        ← après 5 s
/miyabi debug lifecycle <uuid>        ← après 11 s
/miyabi debug stats
```

**Attendu** :

| Moment | État | Entité | Rangement |
|---|---|---|---|
| immédiat | `NONE` | vivante | `dans ~200 tick(s)`, valeur déjà entamée par le temps de saisie |
| +5 s | `NONE` | vivante | environ divisé par deux |
| +11 s | `OWNER_OFFLINE` | aucune | `aucun`, `dernière pos` = foyer |

À la fin : `revendication: aucune`, `stats` : `rangements GO_HOME en attente 0`, un profil
`OWNER_OFFLINE` de plus.

**À retenir** : le compagnon n'est **pas** physiquement déplacé. Le profil est téléporté au foyer et
l'entité est retirée. C'est la simplification assumée de `GO_HOME`. **[FAIT]** — `storeAtHome`.

**Si le compte à rebours n'apparaît pas** : l'entité n'était pas chargée au moment de la
déconnexion (rangement immédiat), ou la distance au foyer était ≤ 4 blocs.

### T4-04 — Reconnexion avant l'échéance : annulation (P0)

**Préparation** : reprendre T4-03, second joueur toujours présent. Déconnexion, attendre 3 s,
reconnexion.

**Commandes** :

```text
/miyabi debug lifecycle <uuid>
```

puis attendre 15 s et relancer la même commande.

**Attendu** :

- `propriétaire en ligne : oui` ;
- `état         : NONE` ;
- `entité vivante      : entité <id> dim 0` ;
- `rangement GO_HOME   : aucun` ;
- `stats` : `rangements GO_HOME en attente 0` ;
- après 15 s : toujours `NONE`, aucune disparition.

**Mécanisme** : `onOwnerLoggedIn` retire l'échéance et remet les profils `OWNER_OFFLINE` en `UNLOAD`
seulement s'ils étaient déjà rangés ; un profil encore `NONE` reste `NONE`. **[FAIT]** —
`CompanionLifecycle.onOwnerLoggedIn`.

### T4-05 — `STORE` : rangement immédiat (P0)

**Config** : `S:ownerOfflinePolicy=STORE`, redémarrer.

**Préparation** : compagnon invoqué, UUID noté. Aucune contrainte de distance.

**Commandes** : déconnexion, attendre 2 s, console :

```text
/miyabi debug lifecycle <uuid>
```

**Attendu** :

- `état         : OWNER_OFFLINE` ;
- `entité vivante      : aucune` ;
- `dernière pos` au foyer ;
- `revendication: aucune` ;
- `stats` : `rangements GO_HOME en attente 0`.

**Nuance** : `STORE` s'applique même si l'entité n'est pas chargée et même si le compagnon est déjà
au foyer. C'est la différence avec `GO_HOME`, qui exige un compte à rebours quand le compagnon est
loin et chargé.

### T4-06 — `OWNER_OFFLINE` ne respawn pas (P0)

**Préparation** : après T4-02 ou T4-05, le propriétaire reste déconnecté. Le second joueur OP se
téléporte au foyer :

```text
/tp <second> <homeX> <homeY> <homeZ>
```

**Commandes** (console) :

```text
/miyabi debug lifecycle <uuid>
```

puis, côté second joueur, en jeu :

```text
/miyabi debug nearby 16
```

**Attendu** :

- `état         : OWNER_OFFLINE` ;
- `entité vivante      : aucune` ;
- `chunk lastKnown     : chargé` si le second joueur est bien au foyer ;
- `debug nearby 16` : 0 compagnon ;
- après 10 s : toujours 0.

**Mécanisme** : `onChunkLoad` n'inscrit que les profils `UNLOAD` ; `drainReconciliationQueue` ne
traite que `UNLOAD`. Un profil `OWNER_OFFLINE` n'est donc pas reprojeté. **[FAIT]** —
`CompanionLifecycle.onChunkLoad` et `shouldKeepStored`.

**Sans second joueur** : cas **NON TESTÉ** — le chunk du foyer ne peut pas être chargé par un
propriétaire déconnecté.

### T4-07 — Reconnexion : reprise et respawn au foyer (P0)

**Préparation** : après T4-06, le propriétaire se reconnecte et revient au foyer si nécessaire.

**Commandes** :

```text
/miyabi debug lifecycle <uuid>
/miyabi debug nearby 16
/miyabi debug stats
```

**Attendu** :

- à la connexion, `OWNER_OFFLINE` → `UNLOAD`, puis `NONE` quand le chunk du foyer est chargé ;
- une seule entité vivante, au foyer ;
- `propriétaire en ligne : oui` ;
- une seule revendication, un seul profil ;
- aucun doublon.

**Transitoire acceptable** : si le chunk n'est pas encore chargé, `état UNLOAD` et une file non vide
sont normaux ; revenir au foyer et vérifier le respawn.

**À ne pas confondre** : un `entityId` différent après respawn est une **ré-adoption**, pas un
doublon. La preuve d'unicité est `profiles` (un profil), `nearby` (une entité) et `stats` (une
revendication).

### T4-08 — Redémarrage pendant le délai `GO_HOME` (P1, limite connue)

**Procédure** : reprendre T4-03, se déconnecter, attendre 5 s, arrêter le serveur proprement,
redémarrer, puis console :

```text
/miyabi debug lifecycle <uuid>
```

**Attendu actuel** : l'échéance `GO_HOME` n'est pas persistée. Le profil peut rester `NONE` avec son
entité vivante, ou être rangé si l'échéance a été traitée avant l'arrêt. Ce n'est **pas** un succès du
rangement différé : c'est une limite connue, à consigner comme telle.

**[FAIT]** — `offlineStoreDeadlines` est une `Map` en mémoire, non sérialisée.

**Attention** : ne pas déduire le comportement d'un arrêt brutal. Le cas prévu est un arrêt **après**
la déconnexion du propriétaire. Si le serveur est arrêté alors que le propriétaire est encore
connecté, FML émet une déconnexion pour chaque joueur et la politique peut s'appliquer pendant
l'arrêt. **[HYPOTHÈSE]** — non vérifié en jeu ; à ne pas confondre avec T4-08.

### T4-09 — Valeur de configuration invalide (P1)

**Préparation** : mettre `S:ownerOfflinePolicy=BOGUS`, redémarrer.

**Attendu** :

- le serveur démarre sans exception ;
- le fichier `.cfg` est réécrit avec `S:ownerOfflinePolicy=GO_HOME` ;
- `debug stats` répond normalement (`cycle de vie actif`, `données écrivables oui`) ;
- aucun crash-report lié à `com.miyabi`.

**[FAIT]** — `Config.synchronizeConfiguration` normalise la valeur et sauvegarde si le fichier a
changé ; `OwnerOfflinePolicy.fromConfig` ne lève jamais d'exception.

## 5. Ordre d'exécution recommandé

| Phase | Config | Cas | Redémarrages |
|---|---|---|---|
| A | `STAY` | T4-01 | 1 |
| B | `GO_HOME`, 200 ticks | T4-02, T4-03, T4-04, puis T4-08 | 1 + arrêt T4-08 |
| C | `STORE` | T4-05, T4-06, T4-07 | 1 |
| D | `BOGUS` | T4-09 | 1 |

Total : quatre modifications de configuration, donc quatre redémarrages (T4-08 en ajoute un).

Ne pas enchaîner T4-02 et T4-03 sur le même profil : T4-02 le passe en `OWNER_OFFLINE`, et
T4-03 exige une entité vivante loin du foyer. Invoquer un nouveau compagnon entre les deux.

## 6. Pièges à éviter

| Piège | Conséquence | Parade |
|---|---|---|
| Chunk non maintenu chargé | `UNLOAD` au lieu de `NONE`/compte à rebours | second joueur dans la `view-distance` du serveur |
| Compagnon à ≤ 4 blocs du foyer | `GO_HOME` immédiat, pas de compte à rebours | plateforme Y=100 / foyer Y=110 |
| Entité non chargée à la déconnexion | `GO_HOME` range immédiatement | vérifier `entité vivante` avant de quitter |
| Profil `ADMIN` ou `DEATH` réutilisé | politique ignorée, aucun effet | invoquer un nouveau compagnon |
| `/miyabi despawn` pendant T4 | passe le profil en `ADMIN` | réserver `despawn` au nettoyage final |
| Config modifiée sans redémarrage | ancienne politique appliquée | redémarrer avant chaque phase |
| `debug nearby` depuis la console | `commande réservée à un joueur` | lancer la commande en jeu |
| `debug owner <joueur>` avec un joueur hors ligne | erreur vanilla « joueur introuvable » | utiliser un joueur connecté |
| Deux modes `online-mode` sur le même monde | UUID propriétaires différents, profils orphelins | ne jamais changer de mode sur un monde de test |
| Serveur arrêté pendant T4-01/02/03 | déconnexions émises par l'arrêt | arrêter seulement pour T4-08, après la déconnexion |

## 7. Commandes de référence

| Commande | Portée | Remarque |
|---|---|---|
| `/miyabi spawn [joueur]` | OP 2 | depuis la console, le joueur est **obligatoire** |
| `/miyabi despawn [rayon]` | OP 2 | rayon 16 par défaut, 128 max ; marque `ADMIN` |
| `/miyabi debug profiles [limite]` | OP 2 | limite 20 par défaut, 100 max |
| `/miyabi debug profile <uuid>` | OP 2 | dump complet, lecture seule |
| `/miyabi debug lifecycle <uuid>` | OP 2 | état, entité, chunk, compte à rebours |
| `/miyabi debug nearby [rayon]` | OP 2 | **joueur uniquement** ; rayon 16 par défaut |
| `/miyabi debug owner <joueur>` | OP 2 | joueur **connecté** obligatoire |
| `/miyabi debug stats` | OP 2 | compteurs globaux |
| `/miyabi debug scan [rayon]` | OP 2 | joueur uniquement |
| `/miyabi debug despawn <uuid>` | OP 2 | retire l'entité, profil `ADMIN` |

La console serveur contourne la permission vanilla et reçoit les mêmes réponses que le chat.
**[FAIT]** — `send()` écrit dans l'expéditeur, quel qu'il soit.

## 8. Fiche de preuve à remplir

Copier ce tableau par phase. Les sorties complètes se lisent aussi dans `logs/latest.log`.

| Cas | Heure | Policy | Commande | Sortie clé | Statut |
|---|---|---|---|---|---|
| T4-01 |  | STAY | `debug lifecycle` | état : … / entité : … / rangement : … | OK / KO / NON TESTÉ |
| T4-02 |  | GO_HOME | `debug lifecycle` | état : … / dernière pos : … |  |
| T4-03 |  | GO_HOME | `debug lifecycle` ×3 | compte à rebours : … → … → … |  |
| T4-04 |  | GO_HOME | `debug lifecycle` ×2 | état : … / entité : … |  |
| T4-05 |  | STORE | `debug lifecycle` | état : … / entité : … |  |
| T4-06 |  | STORE | `debug lifecycle` + `nearby` | chunk : … / entités : … |  |
| T4-07 |  | STORE | `debug lifecycle` + `nearby` | état : … / entités : … |  |
| T4-08 |  | GO_HOME | `debug lifecycle` | état après redémarrage : … | limite |
| T4-09 |  | BOGUS | `debug stats` | politique réécrite : … |  |

Pour chaque cas, consigner aussi :

- l'UUID du profil et l'`entityId` observé ;
- la distance au foyer au moment de la déconnexion ;
- le nombre de joueurs connectés ;
- les lignes `WARN`/`ERROR` de `logs/latest.log` liées à `com.miyabi`.

## 9. Critères de clôture T4

T4 est **OK** si et seulement si :

1. T4-01 à T4-07 sont **OK** avec second joueur (ou chunk loader) et chunk chargé ;
2. T4-08 est consigné comme **limite connue**, pas comme succès ;
3. T4-09 montre la normalisation en `GO_HOME` et la réécriture du fichier ;
4. aucun crash, aucune `NoClassDefFoundError`, aucun doublon de profil ou d'entité ;
5. les preuves (sorties, logs, UUID, horodatages) sont conservées.

T4-01 à T4-07 sont P0 : un seul KO bloque la clôture du Lot 4.

## 10. Ce qui reste hors de ce runbook

- **Aucun lancement** de serveur, de client ou de monde par l'agent.
- **Aucune acceptation d'EULA**, aucune modification de `eula.txt`, de `server.properties` ou du
  monde : ces actions sont celles de l'utilisateur.
- **Aucune modification du modpack** GTNH ni de ses dépendances.
- **Aucun commit, push, fetch ou staging.**
- Les cas T5-08 (permissions OP avec un joueur non OP) et T6 (migration Phase 1) ont leurs propres
  protocoles.
