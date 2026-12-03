# Installation — Miyabi Companions + GeckoLib

**Cible** : Minecraft 1.7.10 · Forge 10.13.4.1614 · GTNH 2.9.2 · **Java 8 64 bits**.

Deux jars sont nécessaires, **le même couple côté client et côté serveur** :

| Fichier | Rôle | Taille | sha256 |
|---|---|---|---|
| `miyabicompanions-1b07957.jar` | le mod | 131 656 o | `1c1f65e46a1c3ba23ce30dcdf6ab0547078e76fd786319dc842480562a718263` |
| `geckolib-unofficial-1.7.10-1.0.4.jar` | moteur d'animation — **dépendance obligatoire** | 4 238 778 o | `36d9d0471bfb55271f0d6649b586fe99608dad61261fac4065c008276021fe23` |

GeckoLib n'est **pas** embarqué dans le jar du mod : les deux fichiers sont indispensables, des deux côtés.

## 1. Client (Prism Launcher / GTNH 2.9.2)

1. Quitter le jeu.
2. Ouvrir le dossier `mods/` de l'instance :
   `…/instances/GT New Horizons 2.9.2/.minecraft/mods/`
3. Y copier les **deux** jars (remplacer les versions précédentes).
4. Vérifier que l'instance tourne en **Java 8 64 bits** (Réglages → Java).
5. Lancer le jeu. En jeu : `/summon miyabicompanions.MiyabiCompanion`.

## 2. Serveur dédié

1. Arrêter le serveur (`stop` dans la console, arrêt propre).
2. Copier les **deux** jars dans le dossier `mods/` du serveur — mêmes fichiers que côté client, mêmes octets.
3. Redémarrer. La console doit lister `GeckoLib` et `MiyabiCompanions` parmi les mods chargés.
4. Un client qui n'a pas ces jars est refusé à la connexion (`Missing mods`) : c'est le comportement voulu.

## 3. Vérifier l'intégrité des fichiers

Depuis le dossier `dist/` :

```bash
sha256sum -c miyabicompanions-1b07957.jar.sha256
sha256sum -c geckolib-unofficial-1.7.10-1.0.4.jar.sha256
```

Sous Windows sans `sha256sum` (Git Bash le fournit) :

```
certutil -hashfile geckolib-unofficial-1.7.10-1.0.4.jar SHA256
```

Attendu : `36d9d0471bfb55271f0d6649b586fe99608dad61261fac4065c008276021fe23`.

## 4. Symptômes et causes

| Symptôme | Cause | Correction |
|---|---|---|
| `Missing mods: geckolib3` au lancement ou à la connexion | GeckoLib absent d'un des deux côtés | copier `geckolib-unofficial-1.7.10-1.0.4.jar` |
| `NoClassDefFoundError: software/bernie/geckolib3/core/IAnimatable` | GeckoLib absent côté **serveur** : `EntityCompanion` ne peut pas être chargée | copier le jar côté serveur |
| `Missing mods: miyabicompanions` | versions différentes entre client et serveur | aligner les deux jars |
| Modèle invisible, texture violette ou erreur GeckoLib au rendu | jar corrompu ou assets manquants | revérifier le sha256, réinstaller |

## 5. Mise à jour

Remplacer **les deux** jars en même temps, sur le client **et** sur le serveur. Ne jamais mélanger un Miyabi récent avec un GeckoLib d'une autre version : FML refuse alors la connexion.

## 6. Notes

- **`miyabicompanions-p3-10.jar`** (2 décembre 2026) est **obsolète** : build de test antérieur à l'intégration GeckoLib. Ne pas l'installer.
- Ne pas ajouter ces jars au pack GTNH 2.9.2 ni modifier ses dépendances (`AGENTS.md` §11) : la distribution est manuelle.
- GeckoLib 1.0.4 est sous licence **MIT** (projet CurseForge 989311, fichier 7074949).
