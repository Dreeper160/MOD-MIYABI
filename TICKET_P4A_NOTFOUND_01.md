# TICKET P4A-NOTFOUND-01 — Fermer le refus `NOT_FOUND`

> **État : [PROPOSITION] — campagne préparée, rien n'a été exécuté.** Aucun serveur, monde, client
> ni build lancé. Ce document décrit ce qu'il faudrait faire et ce que chaque preuve vaudrait ; il
> n'autorise rien (AGENTS.md §2). Références : `P4A_CLOTURE.md` L1, `TICKET_P4A_LAN_01.md` §5.2.3 et
> §8.5, `RAPPORT.md` `INT-20261207-01`.
>
> **Résultat (2026-12-07, 20:49:34) — variante H2 exécutée avec un joueur connecté.**
> `server-t4-t6/server/logs/fml-server-latest.log:37458` porte
> `[NET] Ordre refuse (NOT_FOUND) pour Dreeper160` : critère **OK** du §2 atteint. L'`Ack` client
> n'a pas été relevé (journal hors dépôt). Le harnais est toujours dans le source ; son retrait (§4)
> n'a pas été demandé. Détail et limites : `RAPPORT.md` `INT-20261207-01`, **addendum A1**.
>
> **Complément (2026-12-07, 20:49:35)** — l'`Ack` client a depuis été relevé dans
> `.minecraft/logs/fml-client-latest.log:43918` :
> `[NET] Ack recu : NOT_FOUND pour 4423320e-8600-4b17-8bc2-1539a63ae99c`. L1 est **fermée**
> (`RAPPORT.md` addendum **A4**, `P4A_CLOTURE.md` §11) ; le harnais a été retiré (commit
> `dcf2ed9`).

## 0. Ce qui manque, exactement

- **[FAIT]** Le validateur renvoie `NOT_FOUND` quand `CommandChecks.isEntityFound()` est faux :
  `CommandValidator.validate`, troisième contrôle, après `INVALID` et `LIMIT_REACHED`.
- **[FAIT]** Ce drapeau est rempli par `CompanionOrderService.applyServerChecks` :
  `CompanionLifecycleHandler.INSTANCE.findLoadedEntity(server, profileUuid)` doit renvoyer `null`,
  une entité morte ou non vivante.
- **[FAIT]** Deux chemins mènent à `submit` : le paquet `MessageCompanionCommand` (handler réseau,
  `handle(...)`) et la commande `/miyabi order <ordre> [uuid]`.
- **[FAIT]** Le chemin commande **ne peut pas** produire `NOT_FOUND` : `CommandMiyabi.order` appelle
  `findLoadedEntity` lui-même et sort sur un message de chat
  (`aucune entité chargée pour <uuid>`) avant d'atteindre `CompanionOrderService.submit`. Il n'émet
  ni log de refus ni `Ack`.
- **[FAIT]** Le chemin GUI ne produit `NOT_FOUND` que par **course** : la ligne doit être affichée
  alors que l'entité a déjà disparu côté serveur. Le 2026-12-06, la ligne a disparu avant le clic
  (`TICKET_P4A_LAN_01.md` §8.5) — course perdue, pas échec.
- **[FAIT]** Preuves attendues, jamais observées : ligne serveur `[NET] Ordre refuse (NOT_FOUND)`
  (`CompanionOrderService.submit`, branche `else`) et `Ack` client « compagnon introuvable »
  (`miyabi.ack.NOT_FOUND`).

## 1. Préconditions (identiques pour toutes les variantes)

1. **[FAIT]** Jar `miyabicompanions-65cdf6d.jar` (SHA-256
   `8b9d740c45278667375e6a475f2d73f50ccc3a97c0264f753e9da51205ae0e20`) **des deux côtés**, un seul
   `miyabi*` par dossier, jeu et serveur fermés avant toute copie.
2. **[FAIT]** Configuration actuelle : `level-name=world-p3-10`, `S:ownerOfflinePolicy=GO_HOME`.
   La campagne ne justifie plus `world-p4a-lan` ni `STAY` ; ne pas les remettre sans raison.
3. **[HYPOTHÈSE]** Un profil `ADMIN` sans claim est présent dans `world-p3-10` (`a87f8c68…` côté
   `world-p4a-lan`) ; à revérifier par `miyabi debug profiles` au démarrage, sans le supposer.
4. Sauvegarde du monde et copie des journaux avant essai, comme en P4A-LAN-01.

## 2. Variante M — procédure manuelle minimale (aucun code)

**But** : retenter la course GUI une seule fois, proprement, sans consommer le compagnon témoin.

1. Démarrer le serveur, se connecter, vérifier `miyabi debug stats` (profils et claims).
2. Choisir **deux** profils : `T` (témoin, ne pas toucher) et `C` (cible).
3. Ouvrir la GUI des ordres, noter la position de la ligne de `C` à l'écran.
4. Dans la console serveur, taper d'abord la commande complète **sans Entrée** :
   `miyabi debug despawn <uuid-de-C>`.
5. Envoyer la commande puis cliquer la ligne de `C` **le plus vite possible**.
6. Relever : `[NET] Ordre refuse (NOT_FOUND)`, `Ack recu : NOT_FOUND`, ou la disparition de la ligne.

**Critères**

- **OK** si le log serveur porte `[NET] Ordre refuse (NOT_FOUND)` : le refus est prouvé, même sans
  `Ack` visible (l'`Ack` est envoyé juste après, il peut être manqué à l'écran mais présent au log
  client).
- **NON OBSERVÉ** si la ligne disparaît avant le clic : ce n'est **pas** un échec (règle du §9.2),
  mais la limite L1 reste ouverte.
- **ÉCHEC** seulement si un autre code est renvoyé pour cette tentative, ou si aucun log n'apparaît
  alors qu'un `CompanionCommand` a été reçu (`[NET-THREAD]`).

**Limites assumées** : course non déterministe (déjà perdue une fois), dépend d'un joueur, ne prouve
pas la reproductibilité. Trois tentatives maximum ; au-delà, passer à la variante H.

## 3. Variante H — harnais scriptable

### 3.1 H1 — commande de debug minimale (≈ 25 lignes, recommandée pour le log serveur)

Principe : une commande console qui appelle **le même service** que le paquet réseau, en sautant
seulement le pré-contrôle de `CommandMiyabi.order`. Le refus devient déterministe : on despawn
d'abord, on soumet ensuite.

```java
// CommandMiyabi.java — TEMPORAIRE, à retirer après la campagne (même précédent que
// `testinteract` en P3-10 : construit, exécuté sur serveur dédié, puis supprimé du source).
private void debugOrderRaw(ICommandSender sender, String[] args) {
    if (!(sender instanceof EntityPlayerMP)) {
        throw new WrongUsageException("Commande reservee a un joueur.");
    }
    if (args.length < 4) {
        throw new WrongUsageException("/miyabi debug orderraw <uuid> <ordre>");
    }
    EntityPlayerMP player = (EntityPlayerMP) sender;
    UUID profileUuid = parseUuid(sender, args[2]);
    CompanionCommandType type = parseOrderType(sender, args[3]);
    AckCode code = CompanionOrderService.submit(player, profileUuid, type, false, 0, 0, 0);
    send(sender, "Miyabi Companions : ordre brut « " + type.name() + " » -> " + code.name());
}
```

Points de branchement, identiques à ceux de l'ancienne sonde : constante `SUB_ORDERRAW`,
`else if` dans la branche `debug`, ligne d'usage, complétion. **Quatre insertions, aucune ligne
retirée** — à l'inverse des sept retraits de `ChunkLoadProbe`, plus simple à défaire.

Déroulé :

```text
miyabi debug despawn <uuid-C>            # l'entite disparait, le profil reste
miyabi debug orderraw <uuid-C> follow    # -> "NOT_FOUND", log [NET] Ordre refuse (NOT_FOUND)
```

**Ce que H1 prouve** : le chemin de décision serveur atteint bien `NOT_FOUND` et l'écrit au journal.
**Ce qu'il ne prouve pas** : l'émission de l'`Ack` vers le client (le service ne l'envoie pas), ni le
transport netty. Pour l'`Ack`, voir H2.

### 3.2 H2 — harnais au niveau du handler (≈ 35 lignes, recommandée pour l'`Ack`)

Principe : construire un `MessageCompanionCommand` et le faire traiter par le handler réseau réel,
sans passer par netty.

```java
// MessageCompanionCommand.java — point d'entree de test, TEMPORAIRE.
public static void handleForTest(MessageCompanionCommand message, EntityPlayerMP player) {
    handle(message, player, MinecraftServer.getServer());
}
```

```java
// CommandMiyabi.java — commande associee.
private void debugOrderPacket(ICommandSender sender, String[] args) {
    // ... memes controles que H1 ...
    MessageCompanionCommand message = new MessageCompanionCommand(profileUuid, type);
    MessageCompanionCommand.handleForTest(message, player);
    send(sender, "Miyabi Companions : paquet simule envoye pour " + profileUuid);
}
```

**Ce que H2 prouve** : tout `handle(...)` — validation, service, **et** `CompanionNetwork.sendAck`
avec le code `NOT_FOUND` — donc les deux moitiés de L1 réunies.
**Ce qu'il ne prouve pas** : l'encodage/décodage netty ni le clic réel dans la GUI. Ces points sont
déjà couverts par `CompanionNetworkCodecTest` et par la campagne P4A-LAN-01.

### 3.3 Réalisme

- **[FAIT]** Les deux variantes sont réalistes : elles réutilisent des méthodes existantes
  (`CompanionOrderService.submit`, `Handler.handle`) et suivent le précédent `testinteract` /
  `testdrown` du projet (harnais temporaire, jar de test, retrait après campagne).
- **[FAIT]** Elles exigent un build (`./gradlew build --offline`), l'installation du jar de test des
  deux côtés et un serveur lancé — donc une **autorisation distincte**.
- **[HYPOTHÈSE]** Aucun test unitaire ne peut remplacer ces variantes : `CompanionOrderService`
  dépend de `EntityPlayerMP` et `MinecraftServer`. Ce qui est déjà couvert hors jeu
  (`CommandValidatorTest`), c'est la **règle**, pas son application à un monde réel.
- **[PROPOSITION]** H1 puis H2 dans la même session, si le premier essai est concluant ; sinon H2
  seul, qui couvre les deux preuves.

## 4. Après la campagne

1. Retirer les insertions du harnais ; `grep -rn "orderraw\|orderPacket\|handleForTest" src/` muet.
2. Rebuild, vérifier `unzip -l | grep -c` = 0 pour le harnais, réinstaller des deux côtés.
3. Consigner dans `RAPPORT.md` : code observé, horodatage, extrait de log, `Ack` client, et la
   distinction « refus déterministe (harnais) » / « course GUI (non concluante) ».
4. **Ne pas** modifier la limite L1 dans les documents de clôture : elle se lève par un addendum
   daté, jamais par réécriture.

## 5. Décision attendue

- **[PROPOSITION]** Autoriser H2 (+ H1 si utile), ou seulement la variante M si tu préfères ne pas
  toucher au code.
- **[PROPOSITION]** Autoriser le lancement du serveur et du client pour la session ; sans cela, la
  campagne reste un document.
