# R3 — Fiche de décision (P3-10)

**Date** : 2 décembre 2026
**Objet** : proposer des options chiffrées pour les cinq constats R3 encore ouverts, afin que l'utilisateur tranche.
**État du code** : **aucune modification**. Ce document ne fait que proposer.

| ID | Constat | Impact actuel | Recommandation | Coût estimé |
|---|---|---|---|---|
| R3-04 | `debug event` annonce une passe qui peut ne jamais venir | Diagnostic trompeur | **A** — message exact | ~30 min |
| R3-05 | `debug simulate` n'est pas une vraie passe | Diagnostic partiel | **B** — documenter et renommer | ~25 min |
| R3-07 | Tampons non purgés à la suppression d'un profil | Nul aujourd'hui (aucune suppression) | **C** maintenant, **A** en Phase 4 | 0 puis ~1 h |
| R3-08 | Tampon plein : l'événement le plus récent est refusé | Perte possible d'un `DANGER` | **B** — jeter le plus ancien | ~30 min |
| R3-09 | Créneau de throttle réservé avant l'envoi | 5 min de silence après un échec | **B** — accepter et documenter | 0 |

**Total des recommandations retenues** : environ **1 h 25** de développement et de tests.

---

## R3-04 — Message de `debug event` et entité non chargée

**Constat** : `SimulationHandler.publish` accepte l'événement dès que le profil existe, mais la passe ignore les profils sans entité revendiquée chargée. La commande annonce pourtant « prochaine passe ≤ 20 ticks ».

| Option | Contenu | Coût | Effet |
|---|---|---|---|
| **A** | Conditionner le message à la présence d'une entité revendiquée chargée ; sinon annoncer « en attente de chargement » | ~30 min + 1 test | Message toujours exact, aucun changement de comportement |
| B | Ne rien changer, documenter la limite | 0 | L'opérateur peut croire l'événement perdu ou imminent à tort |
| C | Refuser l'événement si l'entité n'est pas chargée | ~40 min | Perd la préparation d'un événement à l'avance, utilisée en test |

**Recommandation : A.** Le message est le seul contrat visible de la commande ; le rendre exact ne change aucune donnée et coûte une demi-heure. C retire une capacité utile.

**Décision à écrire** : ☐ A ☐ B ☐ C — *motif* : ..............................................

---

## R3-05 — `debug simulate` n'est pas une passe réelle

**Constat** : `SimulationPilot.simulate` appelle `needs.advance` et `emotions.advance` avec une liste d'événements vide : ni `pass`, ni restauration passive, ni proximité, ni notification, ni événements en attente.

| Option | Contenu | Coût | Effet |
|---|---|---|---|
| A | Retirer la commande | ~15 min (code, doc, tests) | Perte d'un outil de diagnostic rapide |
| **B** | La renommer ou préciser sa portée dans l'aide et la documentation : « simulation accélérée sans passe ni restauration passive ; pour une passe réelle, voir le test headless » | ~25 min (aide + doc + 1 test de message) | L'outil reste, son sens est explicite |
| C | La brancher sur une boucle de `pass` | 2–4 h | Risque de pic de lag sur le thread serveur (3 600 passes par profil) ; complexité de découpage |

**Recommandation : B.** La commande reste utile pour vérifier une décroissance sur une durée donnée ; c'est son **contrat** qui manquait. C introduit un risque de performance pour un gain de diagnostic déjà couvert par `LongRunSimulationTest`.

**Décision à écrire** : ☐ A ☐ B ☐ C — *motif* : ..............................................

---

## R3-07 — Tampons et alertes non purgés à la suppression d'un profil

**Constat** : `SimulationPilot.pending` et `NeedsSystem.ignoredAlerted` ne sont jamais purgés quand un profil disparaît ; `reset()` n'est appelé qu'au déchargement du monde. Aucune commande de suppression de profil n'existe aujourd'hui.

| Option | Contenu | Coût | Effet |
|---|---|---|---|
| A | Purger explicitement au retrait d'un profil (point d'entrée à créer) | ~1 h + 1 test | Propre, mais aucun appelant tant que la suppression n'existe pas |
| B | Purge paresseuse : à chaque passe, retirer les UUID qui ne correspondent à aucun profil vivant | ~1 h | Corrige aussi les cas futurs, coût O(n) négligeable |
| **C** | Documenter et attendre la première vraie suppression | 0 | Aucune fuite possible aujourd'hui : 55 profils inactifs, aucune suppression |

**Recommandation : C maintenant, A en prérequis de la Phase 4** (le jour où une commande de suppression est ajoutée). Justification : le défaut est **latent**, pas actif ; payer une heure aujourd'hui pour un chemin inexistant n'apporte rien, mais la purge doit être un critère d'acceptation de la commande de suppression.

**Décision à écrire** : ☐ A ☐ B ☐ C — *motif* : ..............................................

---

## R3-08 — Politique quand le tampon de 256 événements est plein

**Constat** : `buffer` refuse l'événement **entrant** dès que la file atteint `MAX_PENDING_EVENTS_PER_PROFILE`. Sous flood, un `DANGER` récent peut être perdu alors qu'un `FED` ancien reste en file.

| Option | Contenu | Coût | Effet |
|---|---|---|---|
| A | Garder le comportement actuel | 0 | Le plus récent — parfois le plus important — est perdu |
| **B** | Jeter le plus ancien (FIFO) | ~30 min + 1 test | Les événements récents survivent ; un vieil événement est perdu à la place |
| C | Priorité par type (`DANGER` prioritaire) | 1–2 h | Meilleur comportement, complexité et tests supplémentaires |

**Recommandation : B.** Un événement récent décrit l'état courant ; un `FED` d'il y a dix minutes n'a plus d'intérêt. Le coût est faible et le changement tient en quelques lignes. C ne se justifie que si un `DANGER` doit survivre à un flood massif, ce qui n'est pas démontré.

**Décision à écrire** : ☐ A ☐ B ☐ C — *motif* : ..............................................

---

## R3-09 — Créneau de throttle réservé avant l'envoi

**Constat** : `NeedNotificationService.shouldNotify` enregistre `now` **avant** que `SimulationHandler` n'appelle `addChatMessage`. Si l'envoi échoue, le créneau est consommé et le message est bloqué 6 000 ticks.

| Option | Contenu | Coût | Effet |
|---|---|---|---|
| A | Réserver après un envoi réussi (`shouldNotify` ne réserve plus, `markSent` appelé ensuite) | ~20 min + 1 test | Plus de perte silencieuse ; risque de double envoi si l'exception survient **après** l'écriture |
| **B** | Garder et documenter | 0 | Un échec bloque 5 min, cas journalisé et très rare |

**Recommandation : B pour P3-10.** L'échec d'envoi n'est pas un scénario observé : `addChatMessage` échoue surtout si le joueur se déconnecte entre-temps, auquel cas le message n'a plus de destinataire. A introduit un risque de doublon pour un gain théorique. À rouvrir si un canal d'envoi faillible apparaît (HUD, réseau, Phase 4).

**Décision à écrire** : ☐ A ☐ B ☐ C — *motif* : ..............................................

---

## Ordre suggéré et effets sur la clôture

1. **R3-04 (A)** puis **R3-08 (B)** : deux petits correctifs, chacun avec un test.
2. **R3-05 (B)** : documentation et aide, aucun changement de comportement.
3. **R3-09 (B)** et **R3-07 (C)** : décisions d'acceptation, à consigner dans `RAPPORT.md`.

Une fois ces cinq décisions écrites, le **critère 4 du §8** (« constats corrigés ou acceptés par décision écrite ») devient satisfait, et il ne reste plus que R3-02 (mesure du `.dat` avec joueur connecté) pour clore P3-10.

---

## Décisions prises — 2 décembre 2026 (addendum A17)

| ID | Décision | Mise en œuvre |
|---|---|---|
| **R3-04** | **A** | `CommandMessages.eventPublished` + `SimulationHandler.isEntityLoaded` ; `CommandMessagesTest` (2 tests) |
| **R3-05** | **B** | `CommandMessages.simulated` ; libellé « avance directe, sans passe ni restauration passive » |
| **R3-07** | **C** | Aucun code ; purge inscrite comme prérequis de la commande de suppression (Phase 4) |
| **R3-08** | **B** | `SimulationPilot.buffer` abandonne le plus ancien ; `SimulationPilotTest.fullBufferDropsTheOldestEventAndKeepsTheNewest` |
| **R3-09** | **B** | Aucun code ; acceptation consignée |
| **R3-02** | **en attente** | Mesure faite (A16) : une réécriture toutes les 45 s. Reste à choisir : accepter, ou arrêter de marquer dirty sur un simple horodatage |

Résultat : `./gradlew test` → **180 tests, 20 suites, 0 échec**.
