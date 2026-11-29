# 03 — Classification des anomalies

## 1. Catégories

Trois catégories, et trois seulement. Le choix de la catégorie est une affirmation sur le niveau de preuve : il doit être défendable.

### BUG — défaut avéré

Le comportement observé ou démontré par le code contredit le comportement attendu, de façon **certaine** dans le périmètre examiné.

Exige :
- un chemin d'exécution identifiable dans le code lu, ou un résultat d'exécution réellement constaté ;
- l'énoncé du comportement attendu et sa source (invariant, document de conception, contrat d'API vérifié, sémantique de la plateforme) ;
- aucune hypothèse non vérifiée dans le raisonnement qui mène au défaut.

Un BUG ne dépend pas d'une condition externe incertaine : si la conclusion exige « et si telle chose se produit », ce n'est pas un BUG.

### RISQUE — problème potentiel techniquement étayé

Le code présente une faiblesse réelle dont la manifestation dépend de conditions identifiables : charge, ordre d'événements, latence, nombre de joueurs, dimension, contenu du monde, version d'un mod tiers.

Exige :
- la description précise des conditions de manifestation ;
- l'explication du mécanisme qui produirait le problème ;
- l'indication de ce qui rend la manifestation incertaine.

Un RISQUE sans mécanisme décrit est une opinion, pas une anomalie.

### SUSPECT — anomalie nécessitant une investigation

Le code, la configuration ou la documentation présente une incohérence, une ambiguïté ou une trace de défaut, sans qu'il soit possible de conclure dans le périmètre et avec les moyens de la revue.

Exige :
- la description de ce qui est anormal ;
- la ou les hypothèses concurrentes ;
- **l'investigation précise** qui permettrait de trancher (fichier à lire, log à produire, test à exécuter, comportement à observer) ;
- ce qui empêche de conclure maintenant.

### Interdits de classement

- **Ne jamais présenter une hypothèse comme un BUG avéré.** Un raisonnement qui contient « probablement », « sans doute », « devrait », « il se peut que » ne produit pas un BUG.
- Ne pas dégrader un défaut démontré en RISQUE ou en SUSPECT pour adoucir la conclusion.
- Ne pas promouvoir un SUSPECT en BUG par accumulation de plausibilité : seule une preuve nouvelle change la catégorie.
- Ne pas classer en SUSPECT un simple manque de contexte que la lecture d'un fichier supplémentaire aurait levé : lire le fichier.
- Une préférence de style, une convention non écrite dans le projet ou un avis de conception ne sont pas des anomalies : ils vont en « observations », hors classification, ou ne sont pas mentionnés.

## 2. Niveaux de gravité

| Niveau | Définition | Exemples typiques |
|---|---|---|
| **CRITIQUE** | Empêche le fonctionnement, corrompt ou perd des données de façon irréversible, ou compromet la sécurité du serveur. | Perte ou duplication de profil ; crash serveur ; exécution de code non validé venue du client ; écriture disque destructive ; classe client chargée côté serveur. |
| **ÉLEVÉE** | Fonctionnalité majeure incorrecte, ou défaut exploitable par un client non coopératif, sans perte de données garantie. | Ordre exécuté sur le compagnon d'autrui ; état autoritatif accepté du client ; compagnon définitivement bloqué après un changement de dimension ; dépassement du budget de tick sur un serveur chargé. |
| **MOYENNE** | Comportement incorrect dans un cas d'usage réel mais non central, ou dégradation mesurable sans rupture. | Dialogue affiché au mauvais joueur ; besoin qui ne décroît pas pendant une absence ; message de log trompeur sur un chemin d'erreur ; fuite mémoire bornée. |
| **FAIBLE** | Défaut réel à impact limité, ou robustesse insuffisante sans conséquence observable aujourd'hui. | Validation manquante mais inatteignable en pratique ; `null` possible mais couvert par l'appelant ; incohérence de nommage interne. |
| **INFORMATION** | Constat utile qui n'est pas un défaut. | Choix de conception à documenter ; simplification possible ; point de vigilance futur ; écart entre documentation et code sans conséquence. |

### Critères de classement

1. **Gravité ≠ catégorie.** Un BUG peut être FAIBLE (démontré, sans conséquence). Un RISQUE peut être CRITIQUE (non encore manifesté, mais perte de données garantie s'il se manifeste). Les deux axes sont indépendants et se renseignent séparément.
2. **La gravité se mesure sur la conséquence**, pas sur l'effort de correction ni sur l'élégance du code.
3. **Le pire cas réaliste prime sur le cas moyen** : en cas d'incertitude entre deux niveaux, retenir le plus élevé et expliquer pourquoi.
4. **La portée compte** : un défaut touchant tous les joueurs d'un serveur dédié est plus grave qu'un défaut touchant un joueur en solo.
5. **L'irréversibilité compte** : perte de données > corruption récupérable > gêne temporaire > gêne cosmétique.
6. **La sécurité prime sur le confort** : toute donnée client non validée conduisant à un effet autoritatif est au minimum ÉLEVÉE.

## 3. Fiche obligatoire pour chaque anomalie

Chaque anomalie est présentée sous cette forme, sans champ omis. Un champ sans contenu s'écrit « néant » ou « non déterminé » — jamais supprimé.

```
### [ID] — [CATÉGORIE] / [GRAVITÉ] — [Titre court]

- **Identifiant** : AN-AAAAMMJJ-NN (unique dans le rapport, stable, référençable)
- **Catégorie** : BUG | RISQUE | SUSPECT
- **Gravité** : CRITIQUE | ÉLEVÉE | MOYENNE | FAIBLE | INFORMATION
- **Localisation** : chemin/fichier.ext:lignes (plusieurs entrées si nécessaire)
- **Description** : ce qui est observé, en une à trois phrases factuelles
- **Conditions de reproduction ou d'apparition** : séquence précise, état initial requis, fréquence
- **Preuves** : extraits de code cités, résultats de commande, logs, référence de section d'un document de conception
- **Conséquences** : effet concret sur le joueur, le serveur, les données ou la performance
- **Recommandation de correction** : direction technique à prendre, sans patch imposé
- **Niveau de confiance** : certain | élevé | moyen | faible — avec la raison en une phrase
```

### Règles de rédaction de la fiche

- **Identifiant** : `AN-` + date de revue + numéro d'ordre. Ne jamais réutiliser un identifiant pour une autre anomalie, même après correction.
- **Localisation** : toujours un chemin relatif à la racine du dépôt et une plage de lignes. « Dans le gestionnaire réseau » n'est pas une localisation.
- **Preuves** : citer le code, ne pas le paraphraser. Une preuve qui ne peut pas être retrouvée par un lecteur n'est pas une preuve.
- **Conditions** : décrire ce qu'il faut faire pour voir le défaut. « Utilisation normale » n'est pas une condition.
- **Recommandation** : indiquer la direction (valider ici, déplacer cette décision côté serveur, libérer cette revendication), pas un diff à appliquer. Cline ne fournit pas de patch prêt à coller ; s'il cite du code corrigé, il le déclare comme illustration, non comme modification autorisée.
- **Niveau de confiance** : reflète la solidité de la preuve, pas la gravité. Un BUG démontré est « certain » même s'il est FAIBLE ; un RISQUE mécaniquement décrit mais non observable est « moyen ».

## 4. Regroupement et ordre

- Les anomalies sont présentées **par gravité décroissante**, puis par catégorie à gravité égale.
- Une même cause racine produit **une seule** fiche, avec toutes ses localisations ; ne pas éclater un défaut en plusieurs fiches pour gonfler le décompte, ni fusionner deux causes distinctes sous une fiche commune.
- Une anomalie déjà signalée lors d'une revue antérieure et non corrigée est reprise avec son identifiant d'origine et la mention « non corrigée depuis AN-… ».
- Une anomalie corrigée n'est pas supprimée de l'historique : elle est mentionnée comme vérifiée corrigée, avec la preuve de la correction.

## 5. Ce qui n'est pas une anomalie

- L'absence de fonctionnalité non prévue par le périmètre de la phase en cours.
- Un choix de conception explicitement décidé par l'utilisateur, même discutable — sauf s'il viole une règle d'architecture non négociable ou une contrainte de plateforme, auquel cas c'est un RISQUE documenté.
- Un style différent de celui de Cline.
- Une hypothèse de performance non mesurée, si le code ne revendique aucune performance : c'est au plus une INFORMATION.
