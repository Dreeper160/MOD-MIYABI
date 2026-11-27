# Miyabi Companions — Registre des risques

> Phase 0. Chaque risque a un identifiant, une probabilité, un impact et une parade ** vérifiable**. Un risque sans test de vérification n'est pas géré : il est seulement espéré.

Échelle : Probabilité (P) et Impact (I) de 1 (faible) à 3 (élevé). Score = P × I.

## A. Risques de conception et d'ampleur

| ID | Risque | P | I | Score | Parade | Vérification |
|---|---|---|---|---|---|---|
| R-1 | **Ampleur fonctionnelle** : besoins + IA + social + dialogue + métiers + GT + art est un projet de plusieurs mois, pas de quelques jours. | 3 | 3 | 9 | Découpage strict en phases livrables (voir `ROADMAP.md`) ; v1 volontairement réduite (compagnons + besoins + IA + dialogue + persistance + multi) ; métiers et GT repoussés | Revue de fin de phase : chaque phase est jouable/testable seule |
| R-2 | **Dérive vers « armée de robots »** : la demande d'utilité industrielle pousse à automatiser, ce qui contredit l'identité « compagnon » et l'équilibre GTNH. | 2 | 3 | 6 | Les métiers sont des **activités** (avec fatigue, erreurs, préférences), pas des automates ; pas de téléportation d'items ; pas de production autonome | Revue de game design à chaque phase métier ; test « le compagnon refuse/échoue parfois » |
| R-3 | **Perte d'entité 1.7.10** : une entité sortie de `entityLists` (téléportation lointaine, vitesse excessive) n'est plus sauvegardée et disparaît. | 2 | 3 | 6 | Le profil persistant rend la perte non destructive ; déplacement uniquement par `setPosition` + tick ; jamais de téléportation hors simulation | Test : téléportation du joueur, `/tp` du compagnon, redémarrage → profil intact |
| R-4 | **Modèle de données trop rigide** : ajouter un besoin/émotion plus tard casse les sauvegardes. | 2 | 2 | 4 | `schemaVersion` + migrations testées ; champs optionnels ; jamais de réutilisation d'un id | Test de migration sur un `.dat` de référence à chaque changement |
| R-5 | **Dialogue répétitif ou incohérent** : sans LLM, la qualité perçue peut décevoir. | 3 | 2 | 6 | Banque large + composition multi-clauses + anti-répétition + cooldowns par catégorie ; itération avec l'utilisateur ; option IA externe **non requise** | Test : 200 tirages, taux de répétition, revue d'échantillons |
| R-6 | **Sur-promesse de « vie »** : des systèmes qui *semblent* vivants mais dont les décisions sont incohérentes (ex. manger alors qu'il fuit un zombie). | 2 | 3 | 6 | Ordre de priorité strict + hystérésis + tests de scénarios (danger > survie > ordre > travail) | Tests unitaires de l'arbitre avec scénarios adverses |

## B. Risques techniques (environnement 1.7.10)

| ID | Risque | P | I | Score | Parade | Vérification |
|---|---|---|---|---|---|---|
| R-7 | **Threading réseau mal compris** : croire qu'un hand-off est nécessaire (et ajouter une file inutile), ou toucher au monde depuis un chemin réellement hors thread (paquet prioritaire, canal de handshake, intégration tierce). | 1 | 2 | 2 | Vérifié dans le code 1.7.10 : les paquets `SimpleImpl` ordinaires sont traités sur le thread de jeu. Parade = handler court + garde défensif (`Minecraft.func_152344_a` / GTNHLib `ServerThreadUtil`) seulement si un chemin hors thread est introduit | Log du nom de thread dans `onMessage` (solo + serveur dédié, Phase 4) ; 500 ordres sans `ConcurrentModificationException` |
| R-8 | **Chargement de chunk non voulu** : `getBlock`/`getTileEntity` chargent le chunk → lag, génération de terrain, exploit client. | 3 | 2 | 6 | `world.blockExists` avant toute lecture non chargeante ; validation des coordonnées de paquet ; interdiction de `getTileEntity` sur une cible non vérifiée | Test : ordre vers un chunk non chargé → aucun chargement (log + `/debug`) |
| R-9 | **Instabilité de l'API GT5U** : renommages et changements de signatures entre versions du pack (ex. `GT_Utility` → `GTUtility`). | 3 | 2 | 6 | Isolation dans `integration.gregtech` ; tag GT5U épinglé ; compilation `compileOnly` ; rien d'autre ne dépend de GT | Rebuild à chaque mise à jour de GTNH ; échec de compilation localisé dans un seul paquet |
| R-10 | **Bytecode Java 8** : utilisation d'API Java 9+ (involontaire avec Jabel, qui ne traduit que la syntaxe) → `NoSuchMethodError` à l'exécution. | 2 | 3 | 6 | Règle « API Java 8 uniquement » ; revue ; test sur une JVM Java 8 si possible | Lancer le client une fois sur JVM Java 8 (ou vérifier avec `jdeps`/revue) |
| R-11 | **Classes client sur serveur dédié** : un import mal placé provoque un crash au démarrage du serveur. | 2 | 3 | 6 | `@SidedProxy`, paquet `client` isolé, aucun type client dans une signature commune ; test serveur dédié à chaque phase | Démarrage serveur dédié sans client = test de non-régression obligatoire |
| R-12 | **Taille de paquet** : Forge 1.7.10 gère mal les gros paquets C→S ; un profil trop gros envoyé d'un coup peut être tronqué. | 2 | 2 | 4 | Batchs petits, plafonds de taille, découpage manuel, `ProfileDetail` ≤ 4 Ko | Test avec un profil « maximal » (48 souvenirs, 32 relations) |
| R-13 | **Pas de test automatisé du rendu** : impossible de valider une animation sans œil humain. | 3 | 1 | 3 | Captures/revue visuelle avec l'utilisateur ; checklist d'animations | Revue manuelle en jeu |
| R-14 | **Mixin/AT nécessaires plus tard** : un accès protégé peut l'exiger, avec un risque de conflit de pack. | 2 | 2 | 4 | Concevoir sans ; si indispensable, AT ciblé plutôt que mixin ; documenter | Test de coexistence avec les mods de perf GTNH |

## C. Risques de performance

| ID | Risque | P | I | Score | Parade | Vérification |
|---|---|---|---|---|---|---|
| R-15 | **Coût CPU par tick** : 64 compagnons × IA + pathfinding sur un serveur GTNH déjà chargé. | 3 | 3 | 9 | Scheduler budgété, LOD, peu de tâches actives, pathfinding throttlé (`PERFORMANCE.md`) | Mesure `/miyabi debug perf` avec 64 compagnons ; comparaison avant/après |
| R-16 | **Pics de pathfinding** : 16 recalculs simultanés. | 2 | 3 | 6 | Budget global de recalculs, chemin réutilisé, cible plafonnée | Profilage sur 1200 ticks, recherche du pire tick |
| R-17 | **Bloat de sauvegarde** : souvenirs/relations illimités. | 2 | 2 | 4 | Anneaux bornés, éviction pondérée, budget mesuré (≤ 6 Ko/profil) | 500 cycles save/load, taille stable |
| R-18 | **Synchronisation excessive** : un paquet par changement d'état. | 2 | 2 | 4 | Batch 2 Hz + révision + envoi uniquement aux trackers | Compteur réseau ; cible ≤ 1,5 Ko/s/joueur |
| R-19 | **Force-loading de chunks** : 16 tickets = serveur à genoux. | 2 | 3 | 6 | Désactivé par défaut ; 1 ticket/joueur max, libéré systématiquement | Test : activation de l'option, mesure TPS + nombre de chunks chargés |

## D. Risques multijoueurs et de sécurité

| ID | Risque | P | I | Score | Parade | Vérification |
|---|---|---|---|---|---|---|
| R-20 | **Usurpation d'ordre** : un client envoie un ordre pour le compagnon d'un autre joueur. | 3 | 2 | 6 | Vérification de propriété côté serveur, systématique, sans exception | Test avec 2 clients |
| R-21 | **Déni de service par spam** : milliers de paquets. | 2 | 3 | 6 | Token bucket, plafond de file, rejet silencieux + log debug | Test de spam 500 paquets |
| R-22 | **Décodage malveillant** : chaîne de 10 Mo, liste de 2³¹ éléments → OOM. | 2 | 3 | 6 | Bornes **pendant** `fromBytes`, jamais après ; taille de paquet vérifiée en premier | Tests unitaires de codec avec charges hostiles |
| R-23 | **Dupe/perte d'objets** via le transport d'items | 2 | 3 | 6 | Comptabilité transactionnelle (retrait → transport → insertion, rollback si échec), inventaire borné, pas de « dépôt au sol » silencieux | Test de 100 transferts avec interruption (mort, déconnexion, chunk unload) |
| R-24 | **Fuite d'information** : un client reçoit les besoins/relations d'un compagnon qui ne lui appartient pas. | 2 | 2 | 4 | `StateBatch` filtré par tracking + propriété ; `ProfileDetail` réservé au propriétaire | Test avec 2 clients : inspection des paquets |
| R-25 | **Réutilisation de session** : cache client obsolète après reconnexion. | 2 | 2 | 4 | Reconstruction complète à la connexion, `revision` monotone | Test déconnexion/reconnexion |

## E. Risques de maintenance et de suivi

| ID | Risque | P | I | Score | Parade | Vérification |
|---|---|---|---|---|---|---|
| R-26 | **Dérive de version GTNH** : le pack évolue (2.9.x → 2.10), les dépendances bougent. | 3 | 2 | 6 | Version cible documentée ; builds de test par version ; pas de dépendance à une classe interne instable | Matrice de test sur 2 versions du pack |
| R-27 | **Documentation obsolète** dès la première implémentation. | 3 | 2 | 6 | Les docs de Phase 0 sont mises à jour à chaque décision ; une décision non documentée est un défaut de revue | Revue de fin de phase |
| R-28 | **Faux « c'est fini »** : une compilation réussie présentée comme une validation. | 2 | 3 | 6 | Règle explicite : build ≠ test ; chaque phase liste ce qui est testé et ce qui ne l'est pas | Rapport de phase |
| R-29 | **Dépendance à un service externe** introduite par inadvertance (IA, télémétrie). | 1 | 3 | 3 | Aucun appel réseau sortant par défaut ; revue des imports (`java.net` interdit hors module optionnel) | Grep de contrôle + test hors ligne (pare-feu) |

## F. Risques produit / utilisateur

| ID | Risque | P | I | Score | Parade | Vérification |
|---|---|---|---|---|---|---|
| R-30 | **Friction des besoins** : le joueur ressent le mod comme une corvée (nourrir, coucher, distraire 16 compagnons). | 3 | 2 | 6 | Décroissance lente, autonomie réelle (ils mangent seuls s'ils peuvent), aucun échec définitif, options de confort | Test de jeu « 30 minutes sans s'en occuper » : aucun compagnon en crise |
| R-31 | **Perte d'attachement** : les compagnons sont interchangeables. | 2 | 3 | 6 | Identité persistante, personnalité visible, mémoire des événements, réactions au retour | Revue qualitative avec l'utilisateur |
| R-32 | **Attentes visuelles** : « chibi Miyabi » est un standard artistique élevé. | 3 | 2 | 6 | Itérations avec l'utilisateur ; variantes ; direction artistique validée avant la modélisation finale | Revue visuelle à chaque itération |

## Top 5 des risques à traiter en priorité

1. **R-15 (coût CPU)** — un mod de compagnons qui fait tomber un serveur GTNH est un échec, quelle que soit sa qualité.
2. **R-1 (ampleur)** — la principale cause d'abandon ; la feuille de route est le garde-fou.
3. **R-3 / R-4 (persistance)** — la promesse « personnages persistants » est centrale ; une perte de données la détruit.
4. **R-9 / R-26 (GT5U et versions du pack)** — l'intégration industrielle est la partie la plus fragile dans le temps.
5. **R-20 / R-21 / R-22 (sécurité réseau)** — usurpation, spam, décodage hostile : la validation reste la vraie protection, indépendamment du thread.

R-7 (threading réseau) passe de risque majeur à risque résiduel : le chemin 1.7.10 a été établi sur le code source (voir `NETWORK_DESIGN.md` §5 et `TECHNICAL_RESEARCH.md` §3.2). Le risque restant est de réintroduire un appel hors thread, ou de « re-corriger » le design vers une file inutile.

## Décisions en attente de l'utilisateur

- Version GTNH cible (2.9.x recommandé — impacte R-26, R-9).
- Périmètre v1 (impacte R-1, R-2).
- Niveau d'exigence artistique et validations visuelles (impacte R-32, R-13).
- Acceptation ou refus d'une dépendance runtime supplémentaire (impacte R-9, R-11).
