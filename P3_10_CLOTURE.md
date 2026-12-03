# P3-10 — Fiche de clôture (préparation)

**Date de rédaction** : 2 décembre 2026
**Portée** : protocole `TEST_PROTOCOL_P3_10.md`, cas P3-10-00 à P3-10-15, constats R3-01 à R3-09.
**Statut global** : **CLOS le 2 décembre 2026** (A19) — les neuf constats R3 sont tranchés, R3-02 est accepté tel quel, les six critères du §8 sont satisfaits.

> Cette fiche **clôt P3-10** au sens du §8 du protocole : elle rassemble les preuves, les réserves et les décisions.
> Les limites résiduelles du §5 restent au dossier ; elles ne bloquent plus la clôture.

---

## 1. Synthèse des cas

| Cas | Statut | Preuve principale | Réserve |
|---|---|---|---|
| P3-10-00 — Build et empreinte | **OK** | `BUILD SUCCESSFUL`, `major 52`, jar `8d5376d1…` | suite à 175 tests aujourd'hui, 167 à la rédaction du protocole |
| P3-10-01 — Démarrage serveur dédié | **OK** | `Done (8.389s)` le 1ᵉʳ décembre, plusieurs redémarrages propres depuis | — |
| P3-10-02 — Besoins et humeur toutes les 20 ticks | **OK** | addenda A3/A4 | — |
| P3-10-03 — Bornes des commandes `restore` | **OK** | `1001`/`-1` refusés, `+100`/`-1000` acceptés | — |
| P3-10-04 — Six événements `debug event` | **OK** | A3/A4, valeurs relevées | R3-04 confirmé (profil non chargé) |
| P3-10-05 — Restauration passive | **OK avec réserve** | sécurité +1/passe, plafonds 900/800 | mesure d'attention perturbée par une chute |
| P3-10-06 — Clic droit et dégâts | **OK sur rapport utilisateur** | A2/A3 | valeurs chiffrées non transmises ; R3-03 non testé à deux comptes |
| P3-10-07 — Dégâts réels | **OK** | A4 | — |
| P3-10-08 — Notification et anti-rafale | **OK** | A3/A4 | R3-01 tranché par décision |
| P3-10-09 — Persistance après redémarrage | **OK** | A3 : 14/0/113/193/800 → 8/0/108/185/800 après 440 ticks | R3-02 mesuré partiellement |
| P3-10-10 — Aucun chargement de chunk | **OK** | A7 : `lastNeedsTick` figé 5 min 17 s, `UNLOAD`, chunk non chargé | — |
| P3-10-11 — 16 compagnons | **OK** | A8 : 8,07 / 10,43 ms contre 8,20 / 10,76 ms, TPS 20.000 | 3 échantillons par phase |
| P3-10-12 — Migration et retour arrière | **OK** | A12 : 11/11 migrés, `.dat` 673 → 923 o ; A15 : refus `unsupported schema version` par `76c9301`, `.dat` intact (923 o, `df370cdf…`) | refus porté par `76c9301`, pas par `f78ad5d` (sans lecteur de profils) |
| P3-10-13 — Permissions et configuration | **OK** | A9/A10 | valeur hors bornes **sautée** sur décision |
| P3-10-14 — Simulation headless de 3 jours | **OK** | A13 : `LongRunSimulationTest`, 4 tests verts | headless uniquement |
| P3-10-15 — Logs, spam, arrêt propre | **OK avec réserves** | §3 ci-dessous | messages de chat non journalisés |

**Bilan** : 14 cas OK, 1 OK sur rapport utilisateur, 1 OK avec réserves.

---

## 2. P3-10-15 — Traitement

### 2.1 Journaux

| Contrôle | Résultat | Preuve |
|---|---|---|
| Aucune erreur attribuable au mod | **OK** | `logs/fml-server-latest.log` (5 289 137 o) : **49** lignes contenant `Exception`, **aucune** ne cite `com.miyabi` ; **1** seule occurrence de `com.miyabi`, hors erreur |
| Aucun crash-report | **OK** | `server-t4-t6/server/crash-reports/` absent |
| Chargement du mod | **OK** | `Bar Step: ServerStarting - Miyabi Companions took 0.022s` (22:18:47) |
| Trace résiduelle du compteur | **attendu** | `[22:18:12] ERROR [fml.ModTracker]: This world was saved with mod miyabichunkcounter which appears to be missing` — le compteur a été retiré de `mods/` ; la référence subsiste dans `level.dat`, sans effet |
| Journal console capturé | **limite connue** | plafonné à **50 027 o** (addendum A11) : un `grep` négatif n'y prouve rien |

### 2.2 Absence de spam

- **Mécanisme** : `SimulationHandler.notifyOwner` (ligne 303) sort si `enableNeedWarnings` est faux ; sinon `NeedNotificationService.shouldNotify` n'autorise qu'un message par **propriétaire et par besoin** toutes les **6 000 ticks** (5 min) par défaut.
- **Preuve différentielle** (P3-10-13, A9) : `needWarningIntervalTicks=0` → environ **1 message par seconde** ; valeur par défaut `6000` → **aucun message en 6 min** alors que l'attention était à 0 et le cycle actif.
- **Tests unitaires** : `NeedNotificationServiceTest` et `SimulationPilotTest` couvrent le throttle et l'alerte unique.
- **Limite** : les messages de chat **ne sont pas journalisés** ; aucun comptage direct dans `fml-server-latest.log` n'est possible. La preuve est comportementale (observation joueur) et unitaire, pas instrumentale.

### 2.3 Arrêt propre

| Étape | Résultat |
|---|---|
| Commande `stop` envoyée à 22:40:5x | acceptée |
| Code de sortie | **`{"exitCode":0}`** (`exit.json` du processus 17456) |
| Fin du journal | désenregistrement des dimensions Galacticraft, aucune exception après le `stop` |
| Redémarrage | relancé immédiatement après, `Done` attendu |

---

## 3. Constats R3-01 à R3-09 — état et manques

| ID | Constat | État | Ce qui manque |
|---|---|---|---|
| **R3-01** | Notification limitée à `ATTENTION` | **Fermé par décision** (D-P3-3, A2) | Rien pour P3-10 ; réévaluer en Phase 4 si la notification « par besoin » est souhaitée |
| **R3-02** | `dirty` à chaque passe à cause des horodatages | **Accepté tel quel** (A16 mesure, A19 décision) | Coût mesuré : une réécriture toutes les 45 s avec joueur connecté (6 en 3 min 41 s), 3 490–3 493 o, ~1 900 écritures de 3,5 Ko/jour, aucune corruption. Le gain d'une optimisation n'est pas démontré. À rouvrir si STAB-01 révèle une croissance, ou si le nombre de profils actifs augmente fortement |
| **R3-03** | `INTERACTED` accepté de tout joueur | **Décidé** : interaction sociale ouverte en Phase 3 (A2) | **Test à deux comptes** jamais exécuté : `dreeper160friend` existe (OP 2) et n'a jamais interagi. À faire si l'on veut documenter l'effet, sinon marquer N/A |
| **R3-04** | `debug event` annonce « prochaine passe ≤ 20 ticks » sans entité chargée | **Corrigé** (A17, option A) | Le message ne promet une passe que si une entité revendiquée est chargée (`SimulationHandler.isEntityLoaded`) ; sinon « en attente du chargement ». Tests `CommandMessagesTest` |
| **R3-05** | `debug simulate` n'est pas une passe réelle | **Corrigé** (A17, option B) | Le libellé dit « avance directe, sans passe ni restauration passive » (`CommandMessages.simulated`) ; la commande est conservée. Tests `CommandMessagesTest` |
| **R3-06** | `LivingHurtEvent` annulé peut produire `DANGER` | **[HYPOTHÈSE], N/A** | **Moyen d'annulation** absent : aucun mod du pack ne permet de provoquer une annulation vérifiable. Reste N/A par défaut (§6 du protocole) |
| **R3-07** | Tampons et alertes non purgés à la suppression d'un profil | **Accepté par décision** (A17, option C) | Purge reportée : elle devient un **prérequis de la commande de suppression** (Phase 4). Aucune suppression n'existe, donc aucune fuite possible aujourd'hui |
| **R3-08** | Tampon plein : l'événement **le plus récent** est refusé | **Corrigé** (A17, option B) | Tampon plein : le plus ancien est abandonné, le plus récent conservé (`SimulationPilot.buffer`), test `fullBufferDropsTheOldestEventAndKeepsTheNewest` |
| **R3-09** | Créneau de throttle réservé **avant** l'envoi | **Accepté par décision** (A17, option B) | Échec d'envoi non observé ; au pire 5 min de silence, journalisé. À rouvrir si un canal faillible apparaît (HUD, réseau) |

**Tranchés** : R3-01 (fermé), R3-02 (mesuré, arbitrage en attente), R3-03 (accepté), R3-04 (corrigé, A17), R3-05 (corrigé, A17), R3-07 (accepté, A17), R3-08 (corrigé, A17), R3-09 (accepté, A17). **N/A** : R3-06.
**Encore ouvert** : **R3-02 uniquement** — décider d'accepter le coût mesuré ou de cesser de marquer dirty sur un simple horodatage.

---

## 4. Critères de clôture (§8 du protocole)

| # | Critère | État |
|---|---|---|
| 1 | P3-10-00 à -12 OK, ou N/A justifié | **SATISFAIT** : P3-10-12 est complet (migration A12 + refus contrôlé A15) |
| 2 | P3-10-14 ajouté et passe | **SATISFAIT** (A13) |
| 3 | Aucun KO non expliqué | **SATISFAIT** (aucun KO) |
| 4 | R3-01 à R3-09 corrigés ou acceptés par décision écrite | **SATISFAIT** : 8 tranchés (3 corrigés en A17, encadrés par des tests, R3-02 accepté en A19), 1 N/A justifié (R3-06) |
| 5 | Logs et empreintes conservés | **SATISFAIT AVEC RÉSERVE** : empreintes consignées ; journaux console plafonnés à 50 Ko (A11) |
| 6 | Aucun test sur le monde principal, aucun commit non autorisé | **SATISFAIT** : tests sur `world-p3-10`, `world-p3-12`, `world-p3-12b` ; aucun commit |

---

## 5. Réserves à porter au dossier

1. **P3-10-12 — levée en A15** : le refus du schéma 2 est obtenu avec `76c9301` (`unsupported schema version`, `.dat` intact). Réserve restante : le protocole nommait `f78ad5d`, qui ne contient aucun lecteur de profils (11 classes).
2. **P3-10-11** : mesure fondée sur **3 échantillons** de 100 ticks chacun.
3. **P3-10-13** : normalisation d'une valeur hors bornes par Forge **non testée**.
4. **P3-10-06** : preuves chiffrées non transmises, validation sur rapport utilisateur.
5. **Journaux** : plafond de 50 Ko, donc pas d'historique complet des longues sessions.
6. **P3-10-15** : absence de spam prouvée par différence de configuration et tests unitaires, **pas** par comptage dans un journal.

---

## 7. Clôture

- **Date** : 2 décembre 2026.
- **Décision utilisateur** : R3-02 accepté tel quel (A19).
- **Critères §8** : 6/6 satisfaits (§4).
- **Suite** : `P3-DEC-01` (GeckoLib/Blockbench) reste obligatoire **avant P4-01** — fiche `P3_DEC_01_DECISION.md` ; `STAB-01` reste exigé avant une bêta.
- **Ce que cette clôture ne prouve pas** : le comportement en jeu sur plusieurs cycles jour/nuit (observations ponctuelles), l'absence de spam comptée sur journal, et la normalisation Forge d'une valeur hors bornes.

---

## 6. Décisions nécessaires pour clore

1. ~~**P3-10-12**~~ — **fait en A15** : `76c9301` refuse le schéma 2 (`unsupported schema version`) sans écraser le `.dat`.
2. ~~**R3-02**~~ — **accepté en A19** : coût mesuré en A16 (une réécriture toutes les 45 s), accepté tel quel comme limite v1 documentée.
3. ~~**R3-04**~~ — **fait en A17** : message conditionné à une entité revendiquée chargée (`CommandMessages.eventPublished`, `SimulationHandler.isEntityLoaded`), tests `CommandMessagesTest`.
4. ~~**R3-05**~~ — **fait en A17** : libellé explicite « avance directe, sans passe ni restauration passive » (`CommandMessages.simulated`), documenté dans la commande et le pilote.
5. ~~**R3-07**~~ — **décidé en A17** : purge reportée, à traiter en prérequis de la commande de suppression (Phase 4).
6. ~~**R3-08**~~ — **fait en A17** : tampon plein = abandon du plus ancien (`SimulationPilot.buffer`), test `fullBufferDropsTheOldestEventAndKeepsTheNewest`.
7. ~~**R3-09**~~ — **décidé en A17** : accepté tel quel (échec d'envoi non observé, bloque 5 min au pire).

Les six critères du §8 sont satisfaits : **P3-10 est clos le 2 décembre 2026** (A19).
