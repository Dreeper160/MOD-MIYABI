# Miyabi Companions — État actuel

> Instantané au **2026-11-29, 17:29** (Europe/Paris).
> Document de synthèse : en cas de contradiction, `ROADMAP.md` (intention et critères) et `RAPPORT.md` (historique prouvé) font foi.
> Dernière validation en jeu : **GTNH 2.9.2**, Java 8, jar `miyabicompanions-f78ad5d.jar`.

## 1. Phase en cours

| Phase | État | Preuve ou limite |
|---|---|---|
| Phase 0 — Recherche et conception | **terminée** | documents validés le 27 nov. 2026 |
| Phase 1 — Ossature, entité, rendu minimal | **terminée** (critères client + serveur couverts) | test GTNH du 29 nov. 2026 avec `f78ad5d` : plus d'errance, persistance inter-chunks, aucun doublon ; `runServer` vert avec le même code (`Done (4,609s)!`) ; `/miyabi spawn <joueur>` reporté à la phase réseau |
| Phase 2 — Persistance, cycle de vie, réconciliation | **prête à commencer** | la Phase 1 est terminée ; le lot « profil persistant » reste à autoriser |

## 2. Ce qui est validé

- **[FAIT]** Le mod se charge dans GTNH 2.9.2 Java 8 avec 324 mods ; le jar `f78ad5d` est identifié par FML et ne produit aucun crash-report.
- **[FAIT]** Le compagnon apparaît, tombe, est retiré par `/miyabi despawn` et son nom est traduit (`en_US` / `fr_FR`).
- **[FAIT]** L'option A est active : `isAIEnabled()` → `true` (liste de tâches vide) et `canDespawn()` → `false` ; le compagnon ne erre plus et ne disparaît plus naturellement au-delà de 128 blocs.
- **[FAIT]** Le déchargement puis le rechargement du chunk conservent le compagnon ; aucun doublon n'a été observé lors du test utilisateur du 29 nov. 2026.
- **[FAIT]** Le jar testé est exactement `build/libs/miyabicompanions-f78ad5d.jar` : 19 236 octets, SHA-256 `8facba392abf6885cff73495c764c96db6e3de9fafcd14910bcd4b08aa08f987`, bytecode major 52.
- **[FAIT]** Le serveur dédié de développement démarre avec le code `f78ad5d` : `Done (4,609s)!`, 4 mods chargés, Java 8, aucun `NoClassDefFoundError` ni crash-report ; aucune classe client n'y est chargée.
- **[FAIT]** Le serveur de test a été arrêté par terminaison de l'arbre de processus, car `stop` n'est pas transmis par Gradle ; le port 25565 a été vérifié libre ensuite.

## 3. Limites connues

- **[FAIT]** L'arrêt du serveur de test n'est pas gracieux (limitation Gradle / `System.in`) ; le monde `run/server/world` est jetable et aucune donnée utilisateur n'est concernée.
- **[FAIT]** `/miyabi spawn <joueur>` reste non testé (aucun second joueur) ; `ROADMAP.md` reporte la validation à deux joueurs à la phase réseau.
- **[FAIT]** Le saut automatique contre une paroi en eau (`motionY = 0.3`) n'a pas été retesté ; il n'est pas supprimé par l'option A.
- **[FAIT]** La persistance repose encore sur le mécanisme vanilla des entités ; il n'existe ni profil, ni revendication, ni réconciliation, ni garantie anti-doublon formelle (Phase 2).
- **[FAIT]** Le modèle et la texture sont des placeholders assumés ; le modèle final relève de la Phase 9.
- **[FAIT]** La licence du projet n'est pas tranchée.
- **[FAIT]** `master` reste à `f78ad5d` ; la branche `feat/phase1-entity-lang` contient le commit documentaire. Aucun `fetch` n'a été exécuté ; l'état distant a été vérifié par `ls-remote` après le push.

## 4. Prochaine étape

1. **[FAIT]** Smoke test `runServer` avec `f78ad5d` : vert ; résultat consigné dans l'addendum A1 de `INT-20261129-08`.
2. **[PROPOSITION]** Ouvrir la Phase 2 par le lot « profil persistant » : `CompanionProfile`, `CompanionWorldData`, `ProfileRepository`, NBT versionné, réconciliation au chargement et commande `/miyabi debug profile <uuid>`.

## 5. Références

- `ROADMAP.md` — phases, critères d'acceptation et périmètre de la v1.
- `RAPPORT.md` — entrée `INT-20261129-08` et son addendum A1 pour la validation client et le smoke test serveur du 29 nov. 2026.
- `ARCHITECTURE.md` — modèle « profil persistant + entité projection », à mettre en œuvre en Phase 2.
- `AGENTS.md` — règles de travail, de preuve et de Git.
