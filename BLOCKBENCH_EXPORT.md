# Miyabi Companions — Export Blockbench → GeckoLib 1.7.10

> Procédure de référence pour produire les fichiers d'un **compagnon animé** et les brancher dans le mod.
> Statuts : **[FAIT]** vérifié, **[HYPOTHÈSE]** plausible non testé, **[PROPOSITION]** soumis, **[INCONNU]**.
> Base factuelle : spike `P3-DEC-01` (A25–A28) et `P3_DEC_01_DECISION.md` §6.4. **Aucun modèle définitif n'existe encore** : ce document décrit la chaîne, il ne la remplace pas.
> **[FAIT] Mise à jour du 3 décembre 2026 (addendum A32) :** un **modèle placeholder GeckoLib** est en place (`geo/entity/companion.geo.json`, `animations/entity/companion.animation.json`, texture 64×32 existante, os `root`/`body`/`head`/`arm_*`/`leg_*`). Les chemins, formats et conventions ci-dessous restent la référence : l'export du modèle définitif **remplace ces trois fichiers sans modification de code**.

## 0. Résumé en une page

| Étape | Sortie | Où |
|---|---|---|
| 1. Modéliser dans Blockbench (format Bedrock/GeckoLib) | projet `.bbmodel` | hors dépôt |
| 2. Exporter le modèle | `<compagnon>.geo.json` | `src/main/resources/assets/miyabicompanions/geo/entity/` |
| 3. Exporter les animations | `<compagnon>.animation.json` | `src/main/resources/assets/miyabicompanions/animations/entity/` |
| 4. Exporter la texture | `<compagnon>.png` | `src/main/resources/assets/miyabicompanions/textures/entity/` |
| 5. Brancher en code | `GeoModel` + `GeoEntityRenderer` + `IAnimatable` sur l'entité | `src/main/java/com/miyabi/companions/client/` |
| 6. Vérifier | `./gradlew runClient` | voir §7 |

## 1. Formats de fichier attendus

**[FAIT]** Le port 1.7.10 lit les mêmes formats que GeckoLib 3 « classique », vérifiés pendant le spike (modèle rendu, animation jouée) :

| Fichier | `format_version` | Racine JSON |
|---|---|---|
| Modèle `.geo.json` | **`"1.12.0"`** | `"minecraft:geometry": [ { "description": …, "bones": [ … ] } ]` |
| Animation `.animation.json` | **`"1.8.0"`** | `"animations": { "<nom>": { … } }` |

**[FAIT]** Ces deux valeurs sont exactement celles que Blockbench écrit (géométrie Bedrock `1.12.0` ; animations `1.8.0`). Un export « Bedrock Geometry » + « Bedrock Animation » convient donc ; le plugin GeckoLib de Blockbench produit les mêmes fichiers, sans champ supplémentaire obligatoire.

**Structure minimale d'un modèle** (extrait du spike, deux os) :

```json
{
  "format_version": "1.12.0",
  "minecraft:geometry": [
    {
      "description": {
        "identifier": "geometry.miyabi_companion",
        "texture_width": 64,
        "texture_height": 64,
        "visible_bounds_width": 2,
        "visible_bounds_height": 2.5,
        "visible_bounds_offset": [0, 1, 0]
      },
      "bones": [
        { "name": "root", "pivot": [0, 0, 0] },
        { "name": "body", "parent": "root", "pivot": [0, 6, 0],
          "cubes": [ { "origin": [-3, 0, -2.5], "size": [6, 12, 5], "uv": [0, 0] } ] },
        { "name": "head", "parent": "body", "pivot": [0, 12, 0],
          "cubes": [ { "origin": [-4, 12, -4], "size": [8, 8, 8], "uv": [0, 0] } ] }
      ]
    }
  ]
}
```

**Structure minimale d'une animation** :

```json
{
  "format_version": "1.8.0",
  "animations": {
    "idle": {
      "loop": true,
      "animation_length": 2.0,
      "bones": {
        "head": { "rotation": { "0.0": [0, 0, 0], "1.0": [15, 0, 0], "2.0": [0, 0, 0] } }
      }
    }
  }
}
```

Points de vigilance :
- **`"loop": true`** pour un cycle ; `"hold_on_last_frame"` pour une pose finale ; absent = une seule fois.
- Les **clés de temps sont des chaînes en secondes**, avec un point décimal (`"1.0"`, pas `1`). Blockbench les écrit ainsi ; une écriture manuelle avec des nombres entiers peut être ignorée. **[HYPOTHÈSE]** sur le parseur 1.7.10, non testée séparément.
- Les **noms d'os** dans `bones` doivent correspondre **exactement** à ceux du modèle, sinon l'animation ne fait rien — sans erreur.

## 2. Chemins des assets

**[FAIT]** Arborescence validée par le spike (modèle, texture et animation chargés depuis ces dossiers) :

```
src/main/resources/
└── assets/miyabicompanions/
    ├── geo/entity/<compagnon>.geo.json
    ├── animations/entity/<compagnon>.animation.json
    └── textures/entity/<compagnon>.png
```

**[FAIT]** Le modid est `miyabicompanions` (`gradle.properties`) : le dossier doit porter **ce nom exact**, sinon `ResourceLocation` ne trouve rien.

**[HYPOTHÈSE]** Les sous-dossiers (`geo/entity/`) fonctionnent : GeckoLib 3 ne devine pas le chemin, il utilise **celui que `getModelLocation` renvoie**. Un sous-dossier est donc sans risque tant que les trois méthodes du `GeoModel` renvoient le même chemin relatif. Le spike utilisait `geo/` à plat ; le sous-dossier est une convention de rangement, pas une exigence du moteur.

**[FAIT]** Les noms de fichiers sont **libres** (pas de convention imposée) ; seuls comptent les `ResourceLocation` retournés. Convention retenue pour Miyabi : minuscules, `[a-z0-9_]`, un fichier par compagnon.

## 3. Texture

| Règle | Détail |
|---|---|
| Format | PNG **RGBA 8 bits**, non indexé |
| Taille | **identique** à `texture_width` / `texture_height` du modèle (64×64 pour un compagnon chibi ; 128×128 si le détail l'exige) |
| Fond | **transparent** hors zones utilisées |
| Chemin | `assets/miyabicompanions/textures/entity/<compagnon>.png` |
| Résolution | pas de redimensionnement : GeckoLib lit les UV en pixels du modèle, une texture à la mauvaise taille donne des UV décalés |

**[FAIT]** Une texture absente ou mal nommée ne provoque pas de crash silencieux : Minecraft affiche le damier magenta/noir « missing texture ». C'est un diagnostic immédiat.

**[PROPOSITION]** Prévoir une texture de travail volontairement contrastée (damier rouge/beige, comme au spike) pendant l'intégration : un cube manquant ou une UV fausse se repère en une seconde.

## 4. Nommage des os

**[FAIT]** GeckoLib n'impose aucun nom d'os : ce sont des **identifiants libres** utilisés comme clés d'animation. Trois contraintes pratiques :

1. **Unicité** dans le modèle.
2. **Stabilité** : renommer un os casse toutes les animations qui le citent, **sans message d'erreur**.
3. **Caractères** : `[a-z0-9_]` uniquement, pas d'espace, pas d'accent (les convertisseurs Bedrock et les outils de diff supportent mal le reste).

**Convention Miyabi** (à appliquer dès le premier modèle) :

| Os | Rôle | Parent | Animé par |
|---|---|---|---|
| `root` | pivot global, `[0,0,0]` | — | rien (sert de référence) |
| `body` | torse | `root` | `idle`, `walk` (léger balancement) |
| `head` | tête | `body` | `idle` (rotation), `look` |
| `arm_left`, `arm_right` | bras | `body` | `walk`, `interact` |
| `leg_left`, `leg_right` | jambes | `root` | `walk` |
| `tail` | queue (optionnel) | `body` | `idle` |

Règles associées :
- **Une seule racine** (`root`) : plusieurs os racines compliquent les translations globales.
- Les os **sans géométrie** sont autorisés (pivots nus) : utiles pour un point d'attache (`hand_socket`) — c'est le mécanisme des *locators*.
- Le nom d'un os **ne doit pas** être un mot réservé de Molang (`query`, `variable`, `math`) : préfixer si besoin.

## 5. Animations : nommage et contenu

| Animation | Boucle | Contenu minimal |
|---|---|---|
| `idle` | oui | respiration + rotation lente de `head` |
| `walk` | oui | balancement opposé `arm_*` / `leg_*` |
| `look` | non (`hold_on_last_frame`) | `head` orienté vers la cible |
| `sit` | non | `root` abaissé, `leg_*` repliées |
| `interact` | non | `arm_right` levé puis retour |

**[HYPOTHÈSE]** Un `AnimationController` par animation **ou** un contrôleur unique qui change de `AnimationBuilder` selon l'état : le spike a validé un contrôleur unique avec `addAnimation("idle", true)`. Le choix définitif (un contrôleur par état vs un seul) appartient à l'implémentation, pas à l'export.

## 6. Branchement en code (squelette, non créé)

**[FAIT]** Signatures vérifiées dans le jar (`javap`) :
`AnimatedGeoModel<T extends IAnimatable> extends GeoModelProvider<T>` avec `getModelLocation(T)` / `getTextureLocation(T)` abstraits, et `IAnimatableModelProvider<E>` avec `getAnimationFileLocation(E)`.
Renderer : `software.bernie.geckolib3.renderers.geo.GeoEntityRenderer`.
Contrôleurs : `AnimationData.addAnimationController(AnimationController)` ; `AnimationBuilder.addAnimation(String, Boolean)`.

```java
// client/model/CompanionGeoModel.java
public class CompanionGeoModel extends AnimatedGeoModel<EntityCompanion> {
    @Override public ResourceLocation getModelLocation(EntityCompanion e) {
        return new ResourceLocation("miyabicompanions", "geo/entity/companion.geo.json");
    }
    @Override public ResourceLocation getTextureLocation(EntityCompanion e) {
        return new ResourceLocation("miyabicompanions", "textures/entity/companion.png");
    }
    @Override public ResourceLocation getAnimationFileLocation(EntityCompanion e) {
        return new ResourceLocation("miyabicompanions", "animations/entity/companion.animation.json");
    }
}
```

```java
// côté entité (commun) — GeckoLib exige l'interface, jamais une classe client
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory; // package « manager », pas « core » directement

public class EntityCompanion extends EntityMob implements IAnimatable {
    private final AnimationFactory factory = new AnimationFactory(this);
    @Override public void registerControllers(AnimationData data) {
        data.addAnimationController(new AnimationController<>(this, "idle", 0f, event -> {
            event.getController().setAnimation(new AnimationBuilder().addAnimation("idle", true));
            return PlayState.CONTINUE;
        }));
    }
    @Override public AnimationFactory getFactory() { return factory; }
}
```

**[FAIT] Règle d'architecture (AGENTS §6)** : `IAnimatable` et `AnimationFactory` sont des classes **communes** ; `AnimatedGeoModel` et `GeoEntityRenderer` sont **client** et restent dans `com.miyabi.companions.client.*`, enregistrés par le proxy client uniquement. Un serveur dédié ne doit jamais charger le modèle ni le renderer.

## 7. Vérification dans un `runClient`

**[FAIT]** Étapes validées au spike, transposées ici.

### 7.1 Pré-vol (sans lancer le jeu)

| Contrôle | Commande | Attendu |
|---|---|---|
| JSON syntaxiquement valide | `python -m json.tool fichier.geo.json > /dev/null` | aucune sortie |
| Fichiers dans le jar | `./gradlew assemble` puis `unzip -l build/libs/*.jar \| grep -E "geo/\|animations/\|textures/entity"` | les 3 fichiers présents |
| Chemins identiques au code | comparer à la main les 3 `ResourceLocation` | correspondance exacte, casse comprise |

Un JSON invalide est la cause n°1 d'échec : `GeoModelProvider` lève une exception au chargement, souvent **au premier rendu** et non au démarrage.

### 7.2 Lancement

```bash
./gradlew runClient
```

À lire dans `run/client/logs/latest.log` (et la sortie Gradle) :

| Ligne attendue | Signification |
|---|---|
| `[miyabicompanions]: Hello World` | le mod s'initialise |
| `run/client/config/geckolib3.cfg` créé | GeckoLib s'initialise (preuve d'exécution, pas de simple présence) |
| **aucune** `JsonSyntaxException` | modèles et animations parsés |
| **aucune** `FileNotFoundException` sur `assets/miyabicompanions/...` | chemins corrects |

### 7.3 Contrôle visuel (avec le joueur)

1. Invoquer le compagnon (`/summon …` ou commande du mod).
2. **F3 + B** : la hitbox doit encadrer le modèle → entité synchronisée.
3. Regarder 3 s : l'animation `idle` doit bouger la tête → animations lues.
4. **F3 + T** (rechargement des ressources) : un modèle corrigé se recharge sans relancer le jeu. **[HYPOTHÈSE]** — GeckoLib 1.0.4 annonce le « hotswap » des modèles ; non testé au spike (le spike a validé le rendu initial, pas le rechargement à chaud).
5. Tester un déplacement : `walk` doit s'enchaîner avec `idle` sans blocage.

### 7.4 Symptômes → causes

| Symptôme | Cause la plus probable | Où regarder |
|---|---|---|
| Damier magenta/noir | texture absente ou mal nommée | chemin exact, casse, `.png` |
| Rien ne s'affiche, hitbox présente | modèle non trouvé ou `bones` vide | `latest.log`, exception `GeoModelProvider` |
| Modèle déformé / UV décalées | `texture_width/height` ≠ taille réelle du PNG | `description` du `.geo.json` |
| Animation sans effet, aucune erreur | nom d'os différent entre modèle et animation | comparer les clés `bones` |
| Pose figée sur la dernière image | `"loop"` absent | animation JSON |
| Crash au spawn uniquement sur serveur dédié | classe client chargée côté serveur | imports du modèle/renderer |
| `Unsupported format_version` | export Bedrock récent (1.16+/1.21) | réexporter en `1.12.0` / `1.8.0` |

## 8. Configuration Blockbench recommandée

1. **Format de projet** : `Bedrock Entity` (ou le plugin GeckoLib si installé). Pas « Modded Entity » (celui-ci produit du Java `ModelBase`, voir `TOOLS.md` §2.1).
2. **Résolution de texture** : 64×64 par défaut ; 128×128 seulement si nécessaire (coût mémoire ×4).
3. **Grille** : 1 unité = 1 pixel de modèle ; pivots sur les articulations, pas au centre des cubes.
4. **Pas de cubes imbriqués** dans un même os : préférer plusieurs os, plus lisibles en animation.
5. **Pas de `bedrock_binding`, pas de UV rotation, pas de maillage libre** : ces fonctions relèvent de versions de format supérieures. **[HYPOTHÈSE]** l'UV rotation serait supportée depuis 1.0.4 (changelog), mais rien ne le prouve dans notre cas.
6. **Sauvegarder le `.bbmodel`** hors dépôt (art source) ; seuls les trois fichiers exportés entrent dans `src/main/resources`.

## 9. Ce que cette procédure ne couvre pas

- **La création du modèle** : proportions chibi, style, palette — travail d'art, Phase 9.
- **Le choix des contrôleurs d'animation** en code (un par état vs machine à états) : décision d'implémentation, à documenter dans `ARCHITECTURE.md` §7 lorsqu'elle sera prise.
- **La synchronisation client/serveur des animations** : dépend du réseau (`NETWORK_DESIGN.md`), pas de l'export.
- **La performance** : à mesurer en Phase 9 avec le vrai modèle (cible « ≤ 1 ms pour 16 compagnons », `PERFORMANCE.md`).

## 10. Références

- GeckoLib (wiki officiel, chemins d'assets) : https://wiki.geckolib.com/docs/geckolib3/
- Port 1.7.10 : https://github.com/Goodbird-git/Geckolib-Unofficial-1.7.10
- Format géométrie Bedrock : https://wiki.bedrock.dev/guide/blockbench
- `P3_DEC_01_DECISION.md` §6.4 (verdict du spike). `RAPPORT.md` A25 (rendu) et A30 (compilation + runClient).
- `COMPATIBILITY.md` §3.5 (distribution client + serveur du jar GeckoLib).
