package com.miyabi.companions.sim.intent;

/**
 * Résultat d'une décision, avec sa trace.
 *
 * <p>
 * La trace n'est pas un luxe : sans elle, un comportement « bizarre » est indébogable. On garde donc
 * l'intention retenue, son score, la deuxième intention et son score, et une raison courte
 * (`danger`, `hysteresis`, `best score`). C'est exactement ce que demandera `/miyabi debug` en 4b.
 * </p>
 */
public final class IntentDecision {

    private final IntentKind kind;
    private final double score;
    private final IntentKind runnerUp;
    private final double runnerUpScore;
    private final String reason;

    public IntentDecision(IntentKind kind, double score, IntentKind runnerUp, double runnerUpScore, String reason) {
        if (kind == null) {
            throw new IllegalArgumentException("kind must not be null");
        }
        this.kind = kind;
        this.score = score;
        this.runnerUp = runnerUp;
        this.runnerUpScore = runnerUpScore;
        this.reason = reason == null ? "" : reason;
    }

    public IntentKind getKind() {
        return this.kind;
    }

    public double getScore() {
        return this.score;
    }

    public IntentKind getRunnerUp() {
        return this.runnerUp;
    }

    public double getRunnerUpScore() {
        return this.runnerUpScore;
    }

    public String getReason() {
        return this.reason;
    }

    /** Ligne de trace lisible, sans dépendance à un formateur de log. */
    public String describe() {
        return this.kind + " score="
            + round(this.score)
            + " second="
            + this.runnerUp
            + " score="
            + round(this.runnerUpScore)
            + " ("
            + this.reason
            + ")";
    }

    private static double round(double value) {
        return Math.round(value * 1000.0D) / 1000.0D;
    }
}
