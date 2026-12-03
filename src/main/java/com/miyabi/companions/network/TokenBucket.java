package com.miyabi.companions.network;

/**
 * Seau à jetons : limite le débit d'une action sans jamais bloquer le thread.
 *
 * <p>
 * Principe, identique à un seau qui fuit : le seau contient au plus {@code capacity} jetons, chaque
 * action en consomme un, et le seau se remplit au rythme de {@code refillPerSecond}. Un seau plein
 * autorise donc une rafale courte puis impose le rythme moyen. C'est ce qui protège le serveur d'un
 * client qui enverrait 500 ordres d'un coup (V4-08) sans punir un joueur qui joue normalement.
 * </p>
 *
 * <p>
 * Le temps est fourni par l'appelant ({@code nowMillis}) : la classe reste pure et testable sans
 * horloge système. Elle n'est pas thread-safe et n'a pas à l'être — elle vit sur le thread serveur.
 * </p>
 */
public final class TokenBucket {

    private final int capacity;
    private final double refillPerMilli;
    private double tokens;
    private long lastRefillMillis;
    private long lastUsedMillis;

    /**
     * @param capacity        nombre maximal de jetons (taille de la rafale autorisée)
     * @param refillPerSecond jetons regagnés par seconde
     * @param nowMillis       horloge initiale, en millisecondes
     */
    public TokenBucket(int capacity, double refillPerSecond, long nowMillis) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        if (!(refillPerSecond > 0.0D)) {
            throw new IllegalArgumentException("refillPerSecond must be positive");
        }
        this.capacity = capacity;
        this.refillPerMilli = refillPerSecond / 1000.0D;
        this.tokens = capacity;
        this.lastRefillMillis = nowMillis;
        this.lastUsedMillis = nowMillis;
    }

    /**
     * Tente de consommer un jeton.
     *
     * @return {@code true} si l'action est autorisée, {@code false} si le quota est épuisé
     */
    public boolean tryAcquire(long nowMillis) {
        this.lastUsedMillis = nowMillis;
        refill(nowMillis);
        if (this.tokens < 1.0D) {
            return false;
        }
        this.tokens -= 1.0D;
        return true;
    }

    /** Nombre de jetons disponibles, arrondi vers le bas (diagnostic et tests). */
    public int availableTokens(long nowMillis) {
        refill(nowMillis);
        return (int) Math.floor(this.tokens);
    }

    /**
     * Remet le seau plein.
     *
     * <p>
     * Appelé à la reconnexion d'un joueur : un nouveau login ne doit pas hériter du quota consommé
     * lors de la session précédente.
     * </p>
     */
    public void reset(long nowMillis) {
        this.tokens = this.capacity;
        this.lastRefillMillis = nowMillis;
        this.lastUsedMillis = nowMillis;
    }

    /**
     * Dernier instant où le seau a servi.
     *
     * <p>
     * Sert à {@link CommandRateLimiter} pour ne retirer que les seaux réellement inactifs. Un seau
     * plein est indiscernable d'un seau neuf : le retirer ne change donc rien au quota.
     * </p>
     */
    public long getLastUsedMillis() {
        return this.lastUsedMillis;
    }

    private void refill(long nowMillis) {
        // Une horloge qui recule (changement d'heure, correction NTP) ne doit pas rendre de jetons
        // ni bloquer le seau : on ignore simplement l'intervalle négatif.
        long elapsed = nowMillis - this.lastRefillMillis;
        if (elapsed <= 0L) {
            return;
        }
        this.tokens = Math.min(this.capacity, this.tokens + elapsed * this.refillPerMilli);
        this.lastRefillMillis = nowMillis;
    }
}
