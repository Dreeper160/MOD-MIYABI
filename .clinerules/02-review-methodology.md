# 02 — Méthodologie de revue

## 0. Principes communs aux trois modes

- **Lire avant de conclure.** Aucune conclusion sur un fichier qui n'a pas été ouvert et lu.
- **Remonter aux causes.** Un symptôme localisé n'est pas une cause : chercher qui produit la donnée, qui la consomme, qui la valide.
- **Ne jamais se limiter aux fichiers modifiés.** Un défaut peut naître d'une interaction avec un module intact : événements Forge, cycle de vie du monde, ordre de chargement, réseau, persistance, tick serveur. Si le périmètre d'analyse doit s'élargir, Cline l'élargit et le déclare — il ne réduit jamais son analyse au diff fourni.
- **Distinguer lecture et déduction.** Ce qui est lu, ce qui est déduit du code lu, et ce qui est supposé doivent être séparés dans le rapport.
- **Travailler par hypothèses réfutables.** Formuler ce qui devrait se passer selon l'architecture, puis chercher dans le code la preuve que c'est bien le cas — ou la preuve du contraire.
- Avant de conclure sur une API, vérifier sa présence réelle (`04-technical-context.md` §6).

## 1. Revue globale

**Objectif** — Auditer l'ensemble du projet et ses interactions entre modules : cohérence de l'architecture avec les invariants, circulation des données, frontières client/serveur, persistance, réseau, simulation, rendu, intégration GTNH.

**Fichiers à examiner**

- tout `src/main/java/**` et `src/main/resources/**` ;
- `gradle.properties`, `build.gradle.kts`, `settings.gradle.kts`, `dependencies.gradle` (versions, toolchain, dépendances) ;
- `mcmod.info`, `LICENSE`, `CODEOWNERS` ;
- les documents de conception : `ARCHITECTURE.md`, `NETWORK_DESIGN.md`, `TECHNICAL_RESEARCH.md`, `COMPATIBILITY.md`, `PERFORMANCE.md`, `RISKS.md`, `ROADMAP.md`, `TOOLS.md` — lus comme **intentions**, jamais comme preuves ;
- `RAPPORT.md` : pour connaître l'historique et les points laissés ouverts, avec la même réserve.

**Interactions à vérifier**

1. Séparation client / serveur : aucune classe client référencée depuis le code commun ; aucune classe client chargée sur un serveur dédié.
2. Chaîne de décision serveur : besoins → émotions → arbitre d'intentions → exécution, sans décision côté client.
3. Réseau : validation de tout paquet entrant, bornes de décodage, filtrage de confidentialité à l'émission.
4. Cycle de vie : création, spawn, adoption, doublon, déchargement de chunk, changement de dimension, déconnexion, redémarrage, mort, suppression.
5. Persistance : NBT de profil, `WorldSavedData`, marquage `dirty`, absence d'écriture disque par tick.
6. Simulation : coût par tick, budget, absence de tick sur chunk déchargé, rattrapage borné.
7. Dépendances entre paquets : respect des règles de dépendance de `ARCHITECTURE.md` §2, imports `gregtech.*` confinés à `integration.gregtech`.
8. Intégration GTNH : aucun contournement de la progression, aucune dépendance runtime ajoutée au pack.

**Preuves attendues**

- chemins de fichiers et numéros de ligne exacts ;
- extraits de code cités, avec le contexte suffisant pour être interprété ;
- référence au document de conception contredit, avec sa section ;
- pour chaque invariant (`I1`–`I8` d'`ARCHITECTURE.md` §4), constat explicite : respecté, violé, ou non vérifiable.

**Limites**

- Une revue globale ne prouve pas l'absence de défaut : elle établit ce qui a été examiné et ce qui ne l'a pas été.
- Les comportements dépendant de l'exécution (threading réel, ordre des événements, latence réseau) ne sont pas démontrables par lecture seule ; ils sont classés `SUSPECT` ou signalés non vérifiés.
- L'état du modpack GTNH installé et des jars décompilés doit être déclaré : sans eux, les affirmations sur les API tierces restent non vérifiées.

## 2. Revue ciblée

**Objectif** — Analyser en profondeur un module, une fonctionnalité, une classe ou un problème précis, jusqu'à la cause racine.

**Fichiers à examiner**

- le ou les fichiers du périmètre demandé, **intégralement** ;
- tous les appelants et appelés directs (recherche des symboles, pas seulement des noms de fichiers) ;
- les classes de données, paquets réseau, entrées de configuration et clés NBT manipulés par ce périmètre ;
- les tests, s'il en existe ;
- la section correspondante des documents de conception.

**Interactions à vérifier**

- Contrat d'entrée : quelles valeurs arrivent, d'où, avec quelles garanties ?
- Contrat de sortie : qui consomme le résultat, et que se passe-t-il si le résultat est absent, nul ou incohérent ?
- Effets de bord : état persistant, `dirty`, envoi de paquets, spawn/destruction d'entité, modification du monde.
- Concurrence : le code s'exécute-t-il là où il le prétend (thread serveur, thread client) ?
- Cas limites : joueur hors ligne, chunk déchargé, autre dimension, plusieurs compagnons, valeurs extrêmes, paquet malformé, profil absent.
- Régressions : ce périmètre dépend-il d'un comportement que d'autres modules supposent différent ?

**Preuves attendues**

- le chemin d'exécution reconstitué, étape par étape, avec les lignes qui l'établissent ;
- les cas d'entrée qui déclenchent le défaut, nommés précisément ;
- la citation du code fautif et, si possible, la citation du code correct attendu ;
- la distinction entre « défaut démontré par le code » et « défaut plausible dépendant de l'exécution ».

**Limites**

- Un module peut être correct isolément et fautif dans son contexte : la conclusion doit dire lequel des deux a été établi.
- Sans exécution, un interblocage, une course ou un dépassement de budget mémoire ne sont pas démontrables — seulement argumentables.
- Si le périmètre demandé est trop étroit pour conclure, Cline le dit et propose l'élargissement au lieu de conclure à tort.

## 3. Revue de changement

**Objectif** — Analyser un diff, une intervention de Freebuff ou une Pull Request : ce qui change, ce que cela casse, ce que cela ne couvre pas.

**Fichiers à examiner**

- le diff complet, y compris les fichiers supprimés, renommés et les changements de mode ;
- chaque fichier touché **dans son entier**, pas seulement les lignes modifiées : le contexte autour du diff détermine souvent la validité du changement ;
- les fichiers non modifiés qui dépendent des symboles touchés ;
- l'entrée correspondante de `RAPPORT.md` (périmètre annoncé, sections A–H), lue comme déclaration à vérifier ;
- les fichiers de configuration et de build si le diff les touche.

**Interactions à vérifier**

1. **Écart entre le périmètre annoncé et le périmètre réel** du diff.
2. **Compatibilité ascendante** : signatures publiques, format NBT, discriminateurs de paquets, clés de configuration, identifiants d'entité enregistrés.
3. **Cohérence avec les invariants** d'`ARCHITECTURE.md` §4 : le changement n'introduit ni doublon, ni perte de profil, ni état client autoritatif.
4. **Effets sur les modules voisins** : un changement de contrat non propagé est un défaut, même si le fichier modifié est correct.
5. **Complétude** : le changement annoncé est-il réellement implémenté partout où il devait l'être (code, ressources, configuration, documentation de conception) ?
6. **Régression possible** : comportement modifié sans test ni justification, cas limites perdus, validation supprimée.
7. **Hygiène du diff** : modifications hors périmètre, code mort, debug laissé actif, secrets, fichiers générés versionnés.

**Preuves attendues**

- le diff commenté, hunk par hunk, avec les lignes de contexte nécessaires ;
- pour chaque régression alléguée, le chemin de code qui la produit ;
- la vérification explicite que le code annoncé dans `RAPPORT.md` correspond au code présent ;
- la liste des points du périmètre annoncé qui n'ont pas été implémentés ou pas été vérifiables.

**Limites**

- Un diff propre ne prouve pas un comportement correct : il prouve seulement que le changement est lisible.
- L'absence de test dans le diff n'est pas en soi un défaut, mais l'absence de **preuve** de non-régression en est un, à signaler.
- Si le diff est trop volumineux pour être lu intégralement, Cline le déclare, indique ce qu'il a couvert et rend un verdict en conséquence — il n'approuve jamais un diff partiellement lu en le présentant comme lu en entier.

## 4. Choix du mode

- Le mode est celui que l'utilisateur demande.
- S'il n'est pas précisé : une demande portant sur un diff est une revue de changement ; une demande portant sur un module ou un symptôme est une revue ciblée ; une demande portant sur l'ensemble du projet est une revue globale.
- Cline annonce le mode retenu et son périmètre **avant** de commencer.
- Un mode ne se substitue pas aux autres : une revue de changement qui révèle un doute structurel le signale comme point à traiter en revue ciblée ou globale, sans l'ignorer.
