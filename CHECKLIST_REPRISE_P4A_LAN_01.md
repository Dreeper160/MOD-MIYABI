# Checklist de reprise — P4A-LAN-01

> **Statut** : **[FAIT]** checklist préparée le 2026-12-06 en **lecture seule**. Aucun serveur,
> client, monde, build ni commande de jeu n'a été lancé pour l'établir.
>
> **But** : reprendre `world-p4a-lan` dans l'état laissé par l'arrêt propre du **2026-12-06
> 03:57:51**, vérifier que les **4 profils** sont intacts et savoir ce qu'il faut attendre des
> compagnons.
>
> **Références** : `TICKET_P4A_LAN_01.md` §1.3 (lancement), §8.4 (M8), §9.4 (verdict) ;
> `RAPPORT.md` A15 (arrêt) et A16 (préparation de cette checklist) ;
> `server-t4-t6/backups/p4a-lan-01/logs/PREUVES-M8.md`.
>
> **Portée** : contrôles de reprise. Aucune correction, aucun spawn, aucun ordre, aucun code.

## 0. État figé au 2026-12-06 (lecture seule)

| Point | Constat | Statut |
|---|---|---|
| Processus serveur | aucun `java.exe` ; aucune écoute sur **25565** | **[FAIT]** |
| `world-p4a-lan/session.lock` | **8 o**, mtime **2026-12-06 01:36:05** | **[FAIT]** |
| `data/miyabi_companions.dat` | **583 o**, SHA-256 `d4789015c8d906aee0cfb4b5adbf99f96d228aeea8ff4fbd2aa362d1e6e39d80`, mtime **03:37:32**, gzip valide | **[FAIT]** |
| Profils (relevés à 01:52, 01:53 et 03:37) | **4** : `a87f8c68…` **ADMIN**, `b2fc4883…` **UNLOAD**, `dfa3e068…` et `93b664f9…` **DEATH** | **[FAIT]** |
| Configuration | `level-name=world-p4a-lan`, `server-port=25565`, `online-mode=false`, `S:ownerOfflinePolicy=STAY` | **[FAIT]** |
| Jar | un seul `miyabi*` côté serveur, SHA-256 `d80ddc4368e32ed329ca513d113fb7ff277864e09447e40513f47572010172f9` ; même nom côté client, SHA consigné | **[FAIT]** |
| Arrêt | `stop` propre ; exitCode 0 du PTY ; aucune exception `com.miyabi` | **[FAIT]** |

Le SHA du `.dat` ci-dessus a été relevé **après l'arrêt** ; A15 consignait la taille, la validité
gzip, le mtime **03:37:32** et les **4 profils**, mais pas le SHA. Les états viennent du despawn
de **01:52:07** (`a87` **ADMIN**), du `debug profiles` de **01:53:06** (les deux **DEATH** ;
`b2fc` y est encore `NONE` avec l'entité 59) et du `debug lifecycle` de **03:37:42** (`b2fc`
**UNLOAD**, sans entité ni revendication).

## 1. Avant le premier démarrage de la reprise

- [ ] **Serveur bien arrêté** :
      `tasklist | grep -i java.exe` → rien ;
      `netstat -ano | grep ':25565' | grep -i listening` → rien.
      **[FAIT]** au 2026-12-06.
- [ ] **Sauvegarder le profil avant tout démarrage** — **[PROPOSITION]**, non exécuté ici :

      ```bash
      cp -n server-t4-t6/server/world-p4a-lan/data/miyabi_companions.dat \
            server-t4-t6/server/world-p4a-lan/data/miyabi_companions.dat.bak-20261206
      sha256sum server-t4-t6/server/world-p4a-lan/data/miyabi_companions.dat   # d4789015…
      sha256sum server-t4-t6/server/world-p4a-lan/data/miyabi_companions.dat.bak-20261206   # d4789015… aussi
      gzip -t   server-t4-t6/server/world-p4a-lan/data/miyabi_companions.dat   # silence = OK
      ```

      `cp -n` évite d'écraser une sauvegarde déjà présente.
- [ ] **`session.lock`** : présent, **8 o**, mtime **01:36:05**
      (`stat -c '%n | %s o | %y' server-t4-t6/server/world-p4a-lan/session.lock`).
      Il est resté après l'arrêt propre observé ; **ne pas le supprimer par précaution**.
      **[FAIT]** pour le fichier ; **[PROPOSITION]** pour la conduite à tenir.
      - Si le serveur refuse au démarrage en disant que le monde est déjà utilisé : ne pas
        insister ; vérifier qu'aucun `java.exe` ne tourne (arrêter toute instance résiduelle),
        puis **renommer** `session.lock` en `session.lock.bak-<horodatage>` (ne pas le
        supprimer), et redémarrer une fois. **[PROPOSITION]** — jamais serveur allumé.
- [ ] **Configuration et jars** :
      `grep -E '^(level-name|server-port|online-mode)=' server-t4-t6/server/server.properties`
      → `world-p4a-lan`, `25565`, `false` ;
      `grep -E 'ownerOfflinePolicy' server-t4-t6/server/config/miyabicompanions.cfg`
      → `S:ownerOfflinePolicy=STAY` ;
      `ls server-t4-t6/server/mods | grep -ci miyabi` → **1** ;
      `sha256sum server-t4-t6/server/mods/miyabi*.jar` → `d80ddc43…`.
      Côté client : un seul `miyabi*`, **même SHA**. Si le SHA diffère : **ne pas se connecter**.
      **[FAIT]** : SHA client identique, vérifié en lecture seule le 2026-12-06.

## 2. Démarrage du serveur

- [ ] Lancer la commande de `TICKET_P4A_LAN_01.md` §1.3, dans `server-t4-t6/server` :

```bash
java -Xms6G -Xmx6G -XX:+UseStringDeduplication -XX:+UseCompressedOops \
     -XX:+UseCodeCacheFlushing -Dfml.readTimeout=180 -Duser.language=en \
     -jar forge-1.7.10-10.13.4.1614-1.7.10-universal.jar nogui
```

- [ ] Attendre **`Done (…s)!`** et le port **25565** en écoute. Un monde GTNH peut dépasser
      45 s ; ne pas connecter le client avant `Done`.
- [ ] Console : `miyabi debug stats` → **`profils 4 | legacy 0`**. Le nombre de revendications
      peut être 0 avant le chargement des chunks ; le critère dur est **4 profils**.
      **[FAIT]** attendu d'après A15.
- [ ] Console : `miyabi debug profiles` → un en-tête **`4 profil(s), affichage limité à 20`**
      puis **4 résumés**, dont `a87f8c68-f3c3-4fa5-8a10-8540801e2046` et
      `b2fc4883-a5c3-4e5a-95bd-ff06f6cdfef1`.
- [ ] Journal : aucune ligne `unsupported schema version`, `cycle de vie désactivé` ou
      exception `com.miyabi`. Si l'une apparaît : `stop`, conserver les logs et le `.dat`,
      **ne pas jouer**.
      **[FAIT]** attendu : l'arrêt du 03:57 n'en contenait aucune.

## 3. Après connexion de `Dreeper160`

- [ ] Lancer l'instance Prism **`GTNH P4A-05`** (jamais l'instance principale) et se connecter à
      **`172.16.3.14:25565`** (vérifier l'IPv4 avec `ipconfig` ; repli `localhost:25565`),
      joueur `Dreeper160`.
- [ ] Attendre `joined the game` et l'identité (**≤ 60 s**), puis recontrôler
      `debug stats` → toujours **4 profils**.
- [ ] **`b2fc4883…`** — deux cas à distinguer :
      - **`UNLOAD`** (attendu au premier contrôle, chunk `(17, 0)` non chargé) : dernière position
        **(279, 87, 11)**, foyer **(107, 63, -8)**, **aucune entité, aucune revendication**.
        **[FAIT]** au dernier relevé.
      - **`NONE`** si le chunk a déjà été chargé et le compagnon recréé : **entité vivante et
        revendication attendues** ; vérifier la position. **[HYPOTHÈSE]** : ce chemin n'a pas
        encore été observé après redémarrage.
      - `UNLOAD` **n'est pas une perte** : le profil est présent. Le code ne spawne que si le
        chunk `(17, 0)` est chargé et s'il n'existe ni entité vivante ni revendication ; il ne
        force pas ce chargement. **[FAIT]** (`drainReconciliationQueue`).
      - Pour le revoir vivant : aller ou se téléporter près de `(279, 87, 11)`, attendre le
        chargement du chunk, puis `debug lifecycle b2fc4883-…` → entité vivante et revendication
        attendues.
- [ ] **`a87f8c68…`** — attendu **`ADMIN`**, sans entité ni revendication. C'est un état
      **terminal** (despawn volontaire) : il ne se recrée pas tout seul ; son absence n'est pas
      une perte. **[FAIT]** (`isTerminal` : `DEATH` et `ADMIN`).
- [ ] **Les deux autres profils** — `dfa3e068…` et `93b664f9…`, attendus **`DEATH`** (relevé
      `debug profiles` de 01:53:06) ; total **4**. **[FAIT]** ; **[HYPOTHÈSE]** inchangé après
      redémarrage.
- [ ] **Aucun doublon** : au plus une revendication par profil ; `debug stats` doit rester à
      **4 profils**. Si un profil manque ou si un doublon apparaît : `stop`, conserver les logs,
      comparer au `.dat` sauvegardé, ne pas continuer.

## 4. Si la session ne fait que vérifier

- [ ] **Avant** `stop`, recontrôler `debug stats` → **4 profils** et noter les UUID.
- [ ] `stop` + CR ; attendre la fin de la sauvegarde et l'arrêt complet.
- [ ] Après l'arrêt, vérifier que le `.dat` est toujours un gzip valide (`gzip -t …`) et noter
      sa taille et son mtime. Le SHA peut changer (ticks de simulation, sauvegarde) : ne pas
      l'utiliser seul comme critère de perte.
- [ ] Consigner l'heure, les états lus et toute différence. **[PROPOSITION]**

## 5. Suites proposées pour la prochaine session

| # | Suite | Intérêt | Prérequis |
|---|---|---|---|
| 1 | **Reprise de contrôle** (cette checklist) | Confirme les 4 profils et l'état de `b2fc` ; 10 min | aucun |
| 2 | **Statuer sur la sonde `ChunkEvent.Load`** | Temporaire, non commitée, arbre non propre ; sans décision, la preuve M8 reste datée et non reproductible. Archiver le patch + le SHA du jar, la rendre permanente/documentée, ou la retirer | autorisation code/Git |
| 3 | **Fermer `NOT_FOUND`** | Seul refus **tenté mais non observé** (les autres codes sont N/A par protocole) ; la course GUI est perdue. Harnais qui envoie le paquet après le despawn, ou GUI qui garde la ligne | autorisation code/test |
| 4 | **Campagne deux clients / 4b** | Couvre `NOT_OWNER`, les courses à deux et le volet 4b | second compte + client |

**Optionnel** : rejouer M8 pour la distance exacte et le pied de page (l'acceptation prouve
déjà **≤ 48** blocs) ; trancher `world-p4a-lan` + `STAY` contre `world-p3-10` + `GO_HOME`.

**Priorité** : 1 ; puis 3 (clore la couverture) ou 2 (stabiliser le dépôt) ; 4 si le volet
deux clients devient requis. Ne pas rebuild sans avoir décidé du sort de la sonde.

## 6. Limites

- État **figé au 2026-12-06** ; aucun lancement pour l'établir. Les **4 profils** viennent de A15
  et du `debug profiles` de 01:53:06, pas d'un nouveau dump NBT.
- `b2fc` ne réapparaît qu'au chargement du chunk `(17, 0)`, non forcé par le mod ; le chemin
  après redémarrage n'a pas été observé.
- **Aucun code, configuration ou monde modifié par cette préparation** ; la sonde antérieure
  laisse l'arbre non propre (détail Git dans A16). Aucun commit, staging, push ou fetch.
