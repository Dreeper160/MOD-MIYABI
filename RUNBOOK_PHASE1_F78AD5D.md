# Runbook — Créer un monde Phase 1 avec `f78ad5d`

> **[DÉCISION]** Procédure demandée le 30 novembre 2026 : préparer un monde Phase 1 avec le jar
> `f78ad5d`, exécuter les cas T6 qui ne demandent pas de joueur, garder les actions joueur pour la fin.
> Ce document est un mode opératoire : il ne vaut pas preuve d'exécution. Les résultats sont consignés
> dans `RAPPORT.md`.
>
> **Périmètre** : serveur de test `server-t4-t6/server` uniquement. **Ne pas toucher** à l'instance
> Prism, aux sauvegardes utilisateur ni à `world-t4` (monde de la campagne T4, 11 profils).
> **Aucun commit, push ou fetch** n'est effectué par cette procédure.
>
> **[FAIT] Exécution du 30 novembre 2026 :** procédure appliquée sans joueur. Résultats : **T6-01,
> T6-02, T6-03, T6-04 et T6-07 OK**, T6-06 N/A. Les 100 cycles n'ont pas été exécutés (décision
> utilisateur). **T6-05 complété ensuite** sur la copie `world-t6-05` : reconnexion de Dreeper160,
> puis déconnexion avec `GO_HOME` → `OWNER_OFFLINE`, entité et revendication supprimées (A20).
> Détails et preuves : `RAPPORT.md` A18 et A20.

## 1. Principe

Un monde « Phase 1 » est un monde créé et peuplé par le jar **`f78ad5d`**, qui ne connaît ni les
profils ni `CompanionWorldData` : il ne doit exister **aucun** `world-phase1/data/miyabi_companions.dat`.
Le jar courant (I9) est ensuite remis en place : au chargement, les entités Phase 1 sans profil sont
migrées.

**[FAIT]** Le jar `f78ad5d` enregistre l'entité sous le nom `miyabicompanions.MiyabiCompanion`
(`CommonProxy.java`, commentaire lignes 52-57) et `/summon` applique le tag NBT via
`EntityList.createEntityFromNBT` (`CommandSummon.java`). Un monde Phase 1 peut donc être peuplé
**depuis la console, sans joueur**, avec les clés `MiyabiProfileUuidMost/Least` et
`MiyabiOwnerUuidMost/Least`.

**[HYPOTHÈSE]** Le nom `miyabicompanions.MiyabiCompanion` est celui utilisé par `/summon` ; à vérifier
au premier essai (`commands.summon.failed` sinon). Solution de repli : connecter un joueur et utiliser
`/miyabi spawn <joueur>` du jar Phase 1.

## 2. Prérequis

- serveur T4 **arrêté**, port 25565 libre ;
- Java 8 (`java -version` → `1.8.0_512`) ;
- jar `build/libs/miyabicompanions-f78ad5d.jar` (19 236 octets) ;
- jar courant I9 `build/libs/miyabicompanions-76c9301-…-dirty.jar` ;
- environ 2 Go libres pour le monde neuf ;
- sauvegardes ci-dessous réalisées.

## 3. Sauvegardes (obligatoires avant toute modification)

Depuis la racine du dépôt, dans Git Bash :

```bash
mkdir -p server-t4-t6/backups-phase1
cp -p server-t4-t6/server/server.properties server-t4-t6/backups-phase1/server.properties.avant-phase1
cp -p server-t4-t6/server/config/miyabicompanions.cfg server-t4-t6/backups-phase1/miyabicompanions.cfg.avant-phase1
cp -p server-t4-t6/server/mods/miyabicompanions-76c9301-*.jar server-t4-t6/backups-phase1/jar-courant-i9.jar
```

Vérifier que `world-phase1` n'existe pas :

```bash
ls -d server-t4-t6/server/world-phase1 2>/dev/null && echo "STOP : monde déjà présent" || echo "OK"
```

## 4. Étape A — préparer le monde avec `f78ad5d`

1. Retirer le jar courant de `mods/` et installer le jar Phase 1 :

```bash
mv server-t4-t6/server/mods/miyabicompanions-76c9301-*.jar server-t4-t6/backups-phase1/
cp build/libs/miyabicompanions-f78ad5d.jar server-t4-t6/server/mods/
```

2. Dans `server-t4-t6/server/server.properties` : `level-name=world-phase1`.
   Ne changer **que** cette ligne.

3. Démarrer :

```bash
cd server-t4-t6/server
java -Xms6G -Xmx6G -Dfml.readTimeout=180 -Duser.language=en \
  -jar forge-1.7.10-10.13.4.1614-1.7.10-universal.jar nogui
```

Attendre `Done (…s)!`. Le premier démarrage est long (6-8 min sur ce pack).

4. Depuis la console, créer deux entités avec des UUID fixes et un propriétaire :

```text
/summon miyabicompanions.MiyabiCompanion 8 70 8 {MiyabiProfileUuidMost:1229782938247303441L,MiyabiProfileUuidLeast:1229782938247303441L,MiyabiOwnerUuidMost:2459565876494606882L,MiyabiOwnerUuidLeast:2459565876494606882L}
/summon miyabicompanions.MiyabiCompanion -8 70 -8 {MiyabiProfileUuidMost:3689348814741910323L,MiyabiProfileUuidLeast:3689348814741910323L,MiyabiOwnerUuidMost:2459565876494606882L,MiyabiOwnerUuidLeast:2459565876494606882L}
```

UUID attendus : profil A `11111111-1111-1111-1111-111111111111`, profil B
`33333333-3333-3333-3333-333333333333`, propriétaire `22222222-2222-2222-2222-222222222222`.

5. `save-all`, attendre `Saved the world`, puis `stop`. Vérifier avant de continuer :

```bash
ls server-t4-t6/server/world-phase1/data/ | grep miyabi || echo "OK : aucun .dat Phase 2"
```

**Attendu** : aucun `miyabi_companions.dat`. Les entités sont dans les chunks sauvegardés
(`region/r.0.0.mca` pour les coordonnées ci-dessus).

## 5. Étape B — remettre le jar courant et jouer les cas T6 sans joueur

1. Remettre le jar I9 et laisser `level-name=world-phase1` :

```bash
mv server-t4-t6/server/mods/miyabicompanions-f78ad5d.jar server-t4-t6/backups-phase1/
cp server-t4-t6/backups-phase1/jar-courant-i9.jar server-t4-t6/server/mods/
```

2. Démarrer, attendre `Done`. Chercher dans le log :

```text
Miyabi Companions : entité <id> migrée vers le profil 11111111-1111-1111-1111-111111111111 (propriétaire 22222222-...)
Miyabi Companions : entité <id> migrée vers le profil 33333333-3333-3333-3333-333333333333 (propriétaire 22222222-...)
```

3. **T6-01** (console) :

```text
/miyabi debug profile 11111111-1111-1111-1111-111111111111
/miyabi debug lifecycle 11111111-1111-1111-1111-111111111111
/miyabi debug stats
```

Attendu : profil `legacy oui`, propriétaire `22222222-…`, état `NONE`, entité revendiquée,
`propriétaire en ligne : non`, `rangements GO_HOME en attente 0` ; `stats` → 2 profils, 2 revendications.

4. **T6-02** : `save-all`, `stop`, redémarrer avec le même monde. Attendu : aucune nouvelle ligne
« migrée vers le profil » ; toujours 2 profils, 2 revendications, aucune entité en double.

5. **T6-05** (propriétaire hors ligne) : sur ce même démarrage, `debug lifecycle` doit montrer
`propriétaire en ligne : non` et `rangement GO_HOME : aucun`. Aucune politique hors-ligne ne doit
s'appliquer avant reconnexion.

6. **T6-03** : arrêter, copier `world-phase1` en `world-phase1-disabled`, passer
`legacyMigrationEnabled=false` dans `config/miyabicompanions.cfg`, `level-name=world-phase1-disabled`,
démarrer. Attendu : après le délai de grâce (100 ticks), les entités sans profil sont retirées avec un
`WARN`, `stats` → 0 profil, aucune migration. Restaurer ensuite la config (`true`) et le `level-name`.

7. **T6-07** : sur une copie du monde migré, arrêter puis retirer un profil du `.dat` (outil NBT
hors ligne), redémarrer. Attendu : migration recrée le profil depuis le NBT de l'entité, `legacy oui`.

8. **T6-04** (UUID non persisté) : sur une copie, retirer `MiyabiProfileUuidMost/Least` du NBT de
l'entité dans le `.mca` (outil NBT hors ligne), redémarrer. Attendu : aucun profil, entité retirée
après 100 ticks avec `WARN`. **Nécessite un éditeur NBT de région** ; sans outil, marquer NON TESTÉ.

## 6. Étape C — ce qui exige un joueur (à garder pour la fin)

- `/miyabi debug scan` / `nearby` : commandes réservées à un joueur.
- `T4-01`, `T4-03`, `T4-04` : déconnexion/reconnexion réelles (variantes à deux joueurs théoriques).
- `T5-08` : permissions d'un second compte non OP (théorique, décision utilisateur).
- `T6-04` si l'on préfère observer le retrait en jeu plutôt que par le log.

## 7. Restauration finale

1. Arrêter le serveur.
2. Restaurer `server.properties` (`level-name=world-t4`) depuis
   `backups-phase1/server.properties.avant-phase1`.
3. Restaurer `config/miyabicompanions.cfg` depuis sa sauvegarde.
4. Remettre le jar I9 dans `mods/` (retirer le jar Phase 1 s'il est encore là).
5. Vérifier qu'un seul jar `miyabicompanions` est présent.
6. Vérifier le port 25565 libre.
7. Consigner dans `RAPPORT.md` : jar utilisé, hash du monde, logs de migration, résultats T6,
   cas NON TESTÉ et raison.

## 8. Pièges

| Symptôme | Cause probable |
|---|---|
| `commands.summon.failed` | Nom d'entité erroné (essayer `MiyabiCompanion`, puis le nom complet) |
| `commands.summon.tagError` | JSON NBT invalide : virgules, accolades ou suffixe `L` |
| Aucune migration | `legacyMigrationEnabled=false`, UUID profil absent, propriétaire absent (I9) |
| Entité retirée sans migration | Comportement normal sans propriétaire ou sans UUID persisté |
| Quarantaine au démarrage | Un `miyabi_companions.dat` illisible existe : ne pas sauvegarder, restaurer une copie |
| Deux entités pour un profil | Ne pas réutiliser le même UUID de profil dans deux `/summon` |
