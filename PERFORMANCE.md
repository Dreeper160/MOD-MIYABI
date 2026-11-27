# Miyabi Companions — Performance

> Phase 0. **Aucune mesure n'a été effectuée** : il n'existe pas encore de code. Les chiffres ci-dessous sont des **objectifs de conception**, pas des résultats. Ils devront être validés par profilage en Phase 10 (et dès la Phase 3 pour les systèmes de simulation).

## 1. Contrainte de départ

GTNH est un pack lourd (plus de 300 mods, monde à grande échelle, machines nombreuses). Le budget CPU disponible pour ce mod est **faible** : un serveur GTNH tourne souvent entre 20 et 40 TPS selon la base. Ajouter 16 compagnons par joueur avec une IA naïve (chaque entité, chaque tick, avec pathfinding et scans) dégraderait un serveur déjà chargé. La conception part donc de la contrainte, pas des fonctionnalités.

**Toutes les mesures se font sur la JVM cible Java 8** (GTNH 2.9.2, archive Java 8). Les chiffres obtenus sur Java 17+ ne sont pas transposables : GC et JIT diffèrent, et Java 8 est la contrainte réelle de l'hébergeur.

## 2. Objectifs chiffrés (à valider)

| Métrique | Objectif | Comment on mesurera |
|---|---|---|
| Coût CPU du mod, 16 compagnons actifs, 1 joueur | ≤ 0,5 ms/tick en moyenne | `/miyabi debug perf`, mesure sur 1200 ticks, comparée à une base sans le mod |
| Coût CPU, 4 joueurs × 16 compagnons (64) | ≤ 2 ms/tick en moyenne, pic ≤ 5 ms | idem, serveur dédié |
| Allocation mémoire du mod par tick | ~0 objet alloué en régime stable | profilage VisualVM/YourKit sur la **JVM Java 8** (JFR indisponible) |
| Bande passante par joueur | ≤ 1,5 Ko/s pour les compagnons | compteur interne + capture réseau |
| Taille disque par joueur (16 profils) | ≤ 120 Ko | inspection du `.dat` |
| Impact sur le tick client | aucun coût de simulation ; rendu ≤ 1 ms pour 16 compagnons visibles | profilage client |

Ces cibles sont des **hypothèses de travail**. Si la mesure les dépasse, on réduit la portée (LOD, intervalles) — on ne « compense » pas par du cache opaque.

## 3. Ordonnanceur (`CompanionScheduler`)

### 3.1 Principe
Un seul tick de simulation par serveur, pas un tick par compagnon. L'ordonnanceur maintient pour chaque profil :

```
nextDecisionTick  : long   // quand réévaluer l'intention
lodTier           : byte   // FULL / NEAR / DORMANT
priorityBucket    : byte   // 0 = urgent, 3 = idle
```

À chaque tick serveur :

```
budgetNanos = config.tickBudgetMicros * 1000
deadline    = now + budgetNanos
candidats   = file triée par (priorité, nextDecisionTick)
pour chaque profil tant que now < deadline :
    si profil.lodTier == DORMANT : skip (aucun tick)
    si nextDecisionTick > tickCourant : skip
    décider(profil)               // utilitaire, sans pathfinding
    appliquer(intention)          // installe/retire 0..1 tâche
    nextDecisionTick = tickCourant + intervalle(profil)
    profilsRestants++
si file non vide : on reprend au tick suivant (round-robin équitable, pas de famine)
```

Propriétés recherchées :
- **Budget strict** : le dépassement est impossible ; le travail restant glisse au tick suivant.
- **Équité** : un compteur de « privation » garantit qu'aucun compagnon n'attend indéfiniment.
- **Pas de tri coûteux** : la file est organisée en 4 buckets (urgence), chacun avec un index circulaire → O(1) par sélection en pratique.
- **Aucun objet alloué** : itérateurs réutilisés, pas de `Stream`, pas de `Optional` dans la boucle chaude.

### 3.2 Intervalles par défaut
| Situation | Intervalle de décision |
|---|---|
| Danger / combat / joueur qui vient d'interagir | 5 ticks |
| Compagnon qui suit son gardien, tâche active | 20 ticks |
| Compagnon inactif à proximité d'un joueur | 40 ticks |
| Compagnon loin de tout joueur (chunk chargé) | 100 ticks |
| Chunk déchargé | jamais (rattrapage au chargement) |

✅ Contrainte vérifiée : `EntityAITasks` sélectionne déjà 1 tick sur 3 et exécute `updateTask()` chaque tick (voir `TECHNICAL_RESEARCH.md` §2.1). D'où la séparation stricte **décision** (budgétée) / **exécution** (vanilla, bornée en nombre de tâches).

## 4. Niveaux de simulation (LOD)

| Niveau | Condition | Ce qui tourne |
|---|---|---|
| `FULL` | chunk chargé, joueur (ou gardien) à ≤ `simulationDistance` (96 blocs par défaut) | besoins, émotions, décisions, social, dialogue, animations, rendu |
| `NEAR` | chunk chargé, joueur plus loin mais ≤ 256 blocs | besoins (pas 1 tick sur 1), décisions rares, pas de social hors paires proches, pas de dialogue |
| `DORMANT` | chunk déchargé | **rien**. Le profil est en mémoire, `lastKnown` conservé ; rattrapage borné au chargement |
| `GHOST` (optionnel, non v1) | propriétaire hors ligne, politique `STORE` | rien ; le profil est compté dans le quota |

Règles :
- Le passage `FULL → NEAR` ne détruit pas la tâche en cours, il augmente son intervalle de réévaluation.
- Le passage `→ DORMANT` termine proprement la tâche (`TASK_FAILED`/`TASK_INTERRUPTED`), écrit `lastKnown`, libère les références d'entité.
- Aucun tick « fantôme » : on ne simule pas les besoins d'un chunk déchargé pour ensuite devoir réconcilier.

## 5. Comportement dans les chunks

- **Aucun chargement de chunk provoqué par le mod** : `playerChunkMap` et `ChunkProviderServer` restent maîtres. Toute lecture de position passe par `world.blockExists(x, y, z)` avant `getBlock`/`getTileEntity`. ✅ Doc GTNH.
- **Aucun ticket `ForgeChunkManager` par défaut.** Option `keepLoadedWhenWorking` (défaut `false`) : au maximum **1 ticket par joueur**, contenant les chunks de la zone de travail active, libéré à la fin de la tâche, au logout et à l'arrêt du serveur. ✅ API vérifiée ; ❓ quotas par défaut à confirmer.
- **Déchargement** : `ChunkEvent.Unload` → marquage `DORMANT` + flush différé du profil. Aucune entité retenue en mémoire.
- **Rechargement** : réconciliation par `uuid` (voir `NETWORK_DESIGN.md` §7.4). Coût O(profils de la région), pas O(tous les profils) : index spatial par chunk (`Map<chunkKey, Set<uuid>>`) reconstruit au chargement du monde.

## 6. Coût du social (O(n²) évité)

Le social est le piège classique : 64 compagnons → 2016 paires si on teste toutes les paires.

Stratégie :
1. **Grille spatiale par dimension**, cellules de 8 blocs, reconstruite à chaque tick social (fréquence 20 ticks), uniquement pour les compagnons `FULL`.
2. Seules les paires **dans la même cellule ou cellules adjacentes** sont évaluées → O(n × k) avec k petit (≤ 6 en pratique).
3. Budget global de paires évaluées par seconde (ex. 64) ; au-delà, on reporte.
4. Coût par paire : distance au carré (pas de racine), test de relation existante (map), cooldown → quelques dizaines de nanosecondes.
5. Une interaction sociale ne déclenche **pas** de pathfinding systématique ; elle est soit verbale (bulle), soit une animation à distance. Se déplacer vers l'autre est une intention, donc budgétée.

## 7. Réseau

| Mesure | Valeur |
|---|---|
| `StatePublic` / `StateOwner` | 2 Hz, uniquement sur changement de révision ; `StatePublic` vers tous les trackers, `StateOwner` au propriétaire seul (`NETWORK_DESIGN.md` §3.3) |
| Taille par compagnon | ~20 octets (uuid compressé en index de session + revision + 3 octets de besoins + pose/émotion/progression) |
| `Bubble` | 1 / 6 s / compagnon, ≤ 160 octets |
| `Roster` | à la connexion seulement |
| `ProfileDetail` | à la demande, ≤ 4 Ko, 1 / s |
| C→S | token bucket 10 paquets/s/joueur |

Détail important : **ne pas** utiliser de paquet par compagnon par tick. Regrouper. Ne pas envoyer d'état à un joueur qui ne tracke pas l'entité. Ne pas envoyer si la révision n'a pas changé (un compagnon qui dort ne « bouge » pas).

## 8. Population et limites

| Limite | Défaut | Configurable | Portée |
|---|---|---|---|
| Compagnons par joueur | **16** | oui (1-64) | serveur |
| Compagnons par monde | 128 | oui (1-4096) | serveur |
| Compagnons par chunk | 4 | oui | serveur |
| Machines surveillées par compagnon | 8 | oui | serveur |
| Souvenirs par compagnon | 48 | oui (8-128) | serveur |
| Relations par compagnon | 32 | oui (4-64) | serveur |
| Paires sociales évaluées / s | 64 | oui | serveur |

Le quota est vérifié **à la création**, pas à chaque tick. Un joueur hors ligne conserve son quota par défaut (option contraire disponible).

## 9. Risques de performance identifiés et parades

| Risque | Pourquoi | Parade |
|---|---|---|
| Pathfinding en rafale | `PathNavigate` fait un A* avec un nombre de nœuds borné mais coûteux ; 16 compagnons qui recalculent en même temps = pic | Un seul recalcul de chemin par compagnon et par 20 ticks ; budget global de recalculs ; chemins réutilisés ; distance de cible plafonnée |
| `updateTask()` par tick | comportement vanilla non contournable | peu de tâches actives, pas de tâche « décorative » |
| Scans d'inventaires | un inventaire de 64 slots × 16 compagnons × 2 Hz | uniquement à la demande (ordre explicite), index de slots en cache invalidé par `InventoryChangedEvent`/ouverture |
| Scans de machines GT | `getTileEntity` peut charger un chunk | liste bornée de machines désignées, `blockExists` d'abord, polling 40 ticks |
| Fuite mémoire d'entités | références conservées après unload | invariant I6 + WeakHashMap pour les vues client |
| Sauvegarde excessive | écriture NBT par tick | flag `dirty` + sauvegarde différée (autosave du monde) |
| Boucle de dialogue coûteuse | filtrage de milliers de répliques | index par tags + sélection en 2 étapes (tags → tirage pondéré) |
| Synchronisation excessive | un paquet par changement | batch 2 Hz + révision |
| Pathologies de `EntityTracker` | `trackingRange` trop grand | 64-80 blocs, `updateFrequency = 3` |

## 10. Plan de mesure

1. **Commande de diagnostic** `/miyabi debug perf` : coût moyen/pic du scheduler, décisions/s, ticks sautés par budget, taille des files, nombre d'entités par LOD, octets réseau/s, taille du `.dat`.
2. **Comparaison de base** : même monde, mêmes joueurs, mod retiré puis réinstallé, 1200 ticks, plusieurs exécutions.
3. **Profilage** : VisualVM, ou YourKit si licence OSS. **JFR n'est pas disponible sur OpenJDK 8**, la JVM cible. Analyse des allocations dans la boucle de rendu et dans le scheduler.
4. **Test de charge** : 4 joueurs, 64 compagnons, zones chargées, tâches simultanées ; mesure du TPS serveur et du temps de tick.
5. **Test de sauvegarde** : 500 cycles save/load, vérification de l'absence de croissance du fichier.

Aucun de ces tests n'a été exécuté. Les résultats seront consignés dans ce document au fil des phases, avec la configuration matérielle utilisée.
