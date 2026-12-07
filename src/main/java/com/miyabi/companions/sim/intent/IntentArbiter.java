package com.miyabi.companions.sim.intent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Arbitre des intentions d'un compagnon.
 *
 * <p>
 * Règle unique, appliquée dans cet ordre : un <b>réflexe</b> passe toujours ; un <b>ordre</b> remplace
 * toute intention non réflexe (y compris un ordre précédent, le plus récent gagne) ; une intention
 * <b>autonome</b> ne remplace qu'une intention autonome de priorité strictement inférieure, et
 * seulement si le directeur l'a retenue.
 * </p>
 *
 * <p>
 * Pourquoi un ordre peut toujours remplacer un ordre : le gardien est la source d'autorité. Un ordre
 * « rester » suivi d'un ordre « suivre » doit obéir au second, sinon le joueur devrait attendre la
 * fin d'une intention sans fin. La non-interruptibilité protège des décisions automatiques, pas du
 * propriétaire lui-même.
 * </p>
 *
 * <p>
 * L'arbitre ne conserve que des valeurs (type, tick, score) : aucune référence à une entité ou à un
 * monde, donc rien à invalider à la déconnexion. La map est indexée par UUID de profil et survit à
 * un rechargement de chunk ; un profil supprimé laisse au pire une entrée inerte, sans effet.
 * </p>
 */
public final class IntentArbiter {

    /** Instance de production ; les tests construisent la leur. */
    public static final IntentArbiter INSTANCE = new IntentArbiter();

    private final Map<UUID, ActiveIntent> active = new HashMap<>();
    private final Map<UUID, IntentDecision> lastDecisions = new HashMap<>();
    /** Monotone sur la vie du processus : deux ordres identiques ont deux numéros distincts. */
    private long nextOrderSequence;

    /**
     * Installe un ordre du gardien.
     *
     * @param profileUuid compagnon visé
     * @param orderIntent intention d'ordre déjà traduite par le réseau
     * @param nowTick     tick serveur courant
     * @return {@link ArbitrationResult#ACCEPTED} si l'ordre devient l'intention courante
     */
    public ArbitrationResult submitOrder(UUID profileUuid, IntentKind orderIntent, long nowTick) {
        if (profileUuid == null || orderIntent == null || !orderIntent.isOrder()) {
            return ArbitrationResult.REFUSED_INVALID;
        }
        ActiveIntent current = this.active.get(profileUuid);
        if (current != null && current.getKind()
            .isReflex()) {
            return ArbitrationResult.REFUSED_BUSY;
        }
        this.active.put(profileUuid, new ActiveIntent(orderIntent, nowTick, 1.0D, ++this.nextOrderSequence));
        return ArbitrationResult.ACCEPTED;
    }

    /**
     * Propose une intention autonome issue du directeur.
     *
     * @return {@code true} si elle devient l'intention courante
     */
    public boolean offer(UUID profileUuid, IntentDecision decision, long nowTick) {
        if (profileUuid == null || decision == null) {
            return false;
        }
        this.lastDecisions.put(profileUuid, decision);

        ActiveIntent current = this.active.get(profileUuid);
        if (current == null) {
            this.active.put(profileUuid, new ActiveIntent(decision.getKind(), nowTick, decision.getScore()));
            return true;
        }
        if (current.getKind()
            .isOrder()
            || current.getKind()
                .isReflex()) {
            return false;
        }
        if (!decision.getKind()
            .isAutonomous()) {
            return false;
        }
        // À priorité égale, l'hystérésis du directeur a déjà tranché : on ne remplace pas.
        if (decision.getKind()
            .getPriority()
            .getRank()
            <= current.getKind()
                .getPriority()
                .getRank()) {
            return false;
        }
        this.active.put(profileUuid, new ActiveIntent(decision.getKind(), nowTick, decision.getScore()));
        return true;
    }

    /**
     * Installe un réflexe. Toujours accepté, quel que soit l'état courant.
     *
     * @throws IllegalArgumentException si {@code kind} n'est pas un réflexe
     */
    public void offerReflex(UUID profileUuid, IntentKind kind, long nowTick) {
        if (profileUuid == null) {
            throw new IllegalArgumentException("profileUuid must not be null");
        }
        if (kind == null || !kind.isReflex()) {
            throw new IllegalArgumentException("kind must be a reflex");
        }
        this.active.put(profileUuid, new ActiveIntent(kind, nowTick, 1.0D));
    }

    /**
     * Retire un réflexe devenu sans objet (la menace a disparu).
     *
     * <p>
     * Sans cette libération, l'arbitre refuserait ensuite tout ordre avec {@code REFUSED_BUSY} :
     * le compagnon resterait bloqué dans un réflexe qui ne correspond plus à rien. N'agit que sur
     * un réflexe : un ordre ou une intention autonome n'est jamais retiré par cette voie.
     * </p>
     *
     * @return vrai si un réflexe a été retiré
     */
    public boolean releaseReflex(UUID profileUuid) {
        if (profileUuid == null) {
            return false;
        }
        ActiveIntent current = this.active.get(profileUuid);
        if (current == null || !current.getKind()
            .isReflex()) {
            return false;
        }
        this.active.remove(profileUuid);
        return true;
    }

    /** Intention courante, ou {@code null} si le compagnon n'en a pas. */
    public ActiveIntent current(UUID profileUuid) {
        return profileUuid == null ? null : this.active.get(profileUuid);
    }

    /** Dernière décision proposée par le directeur, pour le diagnostic. */
    public IntentDecision lastDecision(UUID profileUuid) {
        return profileUuid == null ? null : this.lastDecisions.get(profileUuid);
    }

    /** Oublie tout état d'un compagnon (suppression du profil). */
    public void forget(UUID profileUuid) {
        if (profileUuid != null) {
            this.active.remove(profileUuid);
            this.lastDecisions.remove(profileUuid);
        }
    }

    /** Nombre de compagnons suivis (diagnostic). */
    public int size() {
        return this.active.size();
    }

    /** Vide tout l'état (arrêt du serveur, tests). */
    public void clear() {
        this.active.clear();
        this.lastDecisions.clear();
    }
}
