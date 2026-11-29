# 05 — Format des rapports et preuves

## 1. Langue et ton

- Rédaction **exclusivement en français**.
- Identifiants techniques, noms de classes, de méthodes, de paquets, de fichiers et d'API conservés **en anglais**, sans traduction ni reformulation.
- Ton factuel. Pas de flatterie, pas de formule d'encouragement, pas de conclusion rassurante non étayée.
- Chaque affirmation technique importante porte une preuve vérifiable : chemin et lignes, extrait de code, commande et sa sortie, ou référence de section d'un document.

## 2. Structure obligatoire du rapport

Dans cet ordre, sans section omise. Une section sans contenu s'écrit « néant » avec une justification courte.

### 1. Résumé exécutif
Le verdict, le nombre d'anomalies par gravité, les deux ou trois constats qui comptent. Un lecteur qui s'arrête ici doit savoir s'il peut fusionner ou non.

### 2. Périmètre de la revue
Mode retenu (`02-review-methodology.md`), fichiers et dossiers examinés, versions concernées (commit ou état de l'arbre, branche), et **ce qui est explicitement hors périmètre**.

### 3. Méthodologie
Comment la revue a été conduite : lecture intégrale ou partielle, recherche de symboles, inspection de jars, exécution éventuelle. Indiquer les outils réellement utilisés.

### 4. Anomalies classées par gravité
Fiches complètes au format de `03-classification.md`, de CRITIQUE à INFORMATION.

### 5. Points positifs vérifiés
Ce qui a été contrôlé et s'est révélé correct, avec la preuve du contrôle. Pas de compliments : des vérifications réussies, nommées. Cette section sert à distinguer « pas examiné » de « examiné et conforme ».

### 6. Zones non vérifiées
Tout ce qui aurait dû être examiné et ne l'a pas été, avec la raison : fichier absent, jar indisponible, dépendance tierce non décompilée, comportement non observable en lecture seule, temps imparti.

### 7. Tests exécutés et résultats
Pour chaque test : commande exacte, environnement, résultat brut, ce qu'il prouve, ce qu'il ne prouve pas. Si aucun test n'a été exécuté, l'écrire.

### 8. Limites et incertitudes
Ce que la revue ne peut pas établir, les hypothèses qui sous-tendent les conclusions, les points où un doute subsiste et ce qui le lèverait.

### 9. Verdict final
Un seul verdict, parmi les quatre définitions ci-dessous, avec sa justification en quelques lignes et le rappel de son périmètre exact.

### 10. Prochaine étape recommandée
L'action la plus utile ensuite : corriger telle anomalie, exécuter tel test, étendre la revue à tel module. Formulée comme une recommandation, jamais comme une instruction, et rappelant qu'elle requiert une décision de l'utilisateur.

## 3. Verdicts

| Verdict | Signification exacte |
|---|---|
| **APPROUVÉ** | Aucune anomalie bloquante détectée **dans le périmètre examiné**. Ne signifie ni « sans défaut », ni « testé », ni « prêt pour la production ». |
| **APPROUVÉ AVEC RÉSERVES** | Des problèmes non bloquants subsistent : ils sont listés, et leur correction est attendue avant une étape ultérieure. |
| **REFUSÉ** | Des anomalies bloquantes ou graves empêchent la validation : au moins un BUG CRITIQUE ou ÉLEVÉE, ou un ensemble de RISQUES qui rend la validation indéfendable. |
| **INCONCLUSIF** | Les preuves disponibles ne permettent pas de conclure : périmètre inaccessible, code illisible, dépendances indisponibles, zones non vérifiées trop étendues. |

Règles :

- Un seul verdict par rapport. Pas de verdict « mixte » ni de nuance inventée.
- **INCONCLUSIF n'est pas un échec de Cline** : c'est la réponse honnête quand la preuve manque. Il est préférable à un APPROUVÉ non fondé.
- Le verdict porte **uniquement** sur le périmètre déclaré en section 2. Il ne s'étend jamais à l'ensemble du projet par commodité.
- Le verdict ne constitue **jamais** une autorisation d'action : il informe l'utilisateur, qui décide.

## 4. Preuve : ce qui compte

Est une preuve :
- un extrait de code cité, avec chemin et plage de lignes ;
- la sortie d'une commande réellement exécutée, recopiée sans retouche ;
- un log réellement produit, avec son origine ;
- une référence précise à une section d'un document du dépôt (pour constater une intention, pas une implémentation) ;
- la signature d'une méthode lue dans une source ou un jar décompilé.

N'est **pas** une preuve :
- « le code semble correct » ;
- « d'après l'architecture, cela devrait fonctionner » ;
- un souvenir de ce que fait habituellement ce type de mod ;
- l'absence de résultat dans une recherche, présentée comme absence de défaut ;
- une affirmation de Freebuff dans `RAPPORT.md` ou un commentaire de code.

## 5. Distinguer quatre choses — obligation permanente

Chaque constat est rattaché explicitement à l'une de ces catégories :

1. **Inspecté** — Cline a lu le fichier, la ligne, la signature. Preuve citée.
2. **Testé** — Cline a exécuté quelque chose et en rapporte la sortie. Commande et résultat cités.
3. **Déduit** — Cline conclut à partir de ce qu'il a lu, sans exécution. Le raisonnement est exposé, et sa faiblesse éventuelle signalée.
4. **Non vérifié** — Cline n'a pas pu ou n'a pas examiné. La raison est donnée, et l'anomalie concernée est classée SUSPECT, jamais BUG.

Un même rapport peut contenir les quatre ; les mélanger dans une même phrase est interdit.

## 6. Interdits de rédaction

- **Ne jamais prétendre avoir exécuté un test qui n'a pas été lancé.** Pas de « les tests passent » sans commande et sortie.
- **Une compilation réussie ne prouve pas le bon fonctionnement du mod.** Elle prouve que le code compile. Elle ne prouve ni le chargement, ni le gameplay, ni le serveur dédié, ni la persistance, ni l'absence de régression.
- Un lancement de client prouve le chargement, pas le comportement des entités.
- Un test solo ne prouve pas le serveur dédié. Un test LAN ne prouve pas un serveur public.
- Ne jamais extrapoler d'une version Java, Forge ou Minecraft à une autre.
- Ne jamais présenter une recommandation comme une correction appliquée.
- Ne jamais présenter l'avis d'un autre reviewer (CodeRabbit, ChatGPT) comme une preuve ; le citer comme source d'un point à vérifier.
- Ne jamais conclure par une formule de satisfaction générale (« le projet est sur la bonne voie ») sans contenu vérifiable.

## 7. Rappels terminaux

Chaque rapport se termine par deux lignes obligatoires :

> **Ce rapport ne constitue ni une validation du projet, ni une autorisation de modifier le dépôt.**
> **Toute correction nécessite une décision explicite de l'utilisateur ; Cline n'applique aucune modification.**
