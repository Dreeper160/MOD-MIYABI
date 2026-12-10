package com.miyabi.companions.network;

import java.util.function.LongSupplier;

/**
 * Compteurs du trafic réellement envoyé par le mod.
 *
 * <p>
 * Deux tailles sont comptées : la charge utile écrite par {@code toBytes}, et l'encapsulation
 * Forge/FML qui l'entoure. Celle-ci vaut {@value #ENCAPSULATION_BYTES} octets par paquet :
 * longueur du nom de canal (2), nom {@code MIYABICOMP} (10), longueur de la charge (2),
 * discriminant (1). C'est la formule de {@code PERFORMANCE.md} §7.1 ; l'en-tête de compression et
 * TCP/IP ne sont pas comptés ici, faute de visibilité côté mod.
 * </p>
 *
 * <p>
 * Le compteur est alimenté à chaque envoi, jamais au tick : quelques incréments par paquet, aucun
 * parcours. La fenêtre (débit, charge moyenne, part d'encapsulation) repart au
 * {@code /miyabi debug perf reset}.
 * </p>
 */
public final class NetworkStats {

    /** Instance du jeu, alimentée par {@link CompanionNetwork} et lue par le diagnostic. */
    public static final NetworkStats INSTANCE = new NetworkStats(System::nanoTime);

    /** Encapsulation Forge/FML par paquet, hors compression et TCP/IP. */
    public static final int ENCAPSULATION_BYTES = 15;

    private final LongSupplier clock;
    private long windowStartNanos;
    private long packets;
    private long payloadBytes;

    /** Constructeur de test ; le jeu utilise {@link #INSTANCE}. */
    NetworkStats(LongSupplier clock) {
        if (clock == null) {
            throw new IllegalArgumentException("clock must not be null");
        }
        this.clock = clock;
        this.windowStartNanos = clock.getAsLong();
    }

    /** Enregistre un envoi réussi de sa charge utile, en octets. */
    public void recordSend(int payloadBytes) {
        if (payloadBytes < 0) {
            throw new IllegalArgumentException("payloadBytes must not be negative");
        }
        this.packets++;
        this.payloadBytes += payloadBytes;
    }

    /** Vide les compteurs et repart la fenêtre à maintenant. */
    public void reset() {
        this.windowStartNanos = this.clock.getAsLong();
        this.packets = 0L;
        this.payloadBytes = 0L;
    }

    /** Nombre de paquets envoyés depuis le reset. */
    public long packets() {
        return this.packets;
    }

    /** Octets de charge utile envoyés depuis le reset. */
    public long payloadBytes() {
        return this.payloadBytes;
    }

    /** Ligne stable pour {@code /miyabi debug perf}. */
    public String[] lines() {
        long encapsulation = this.packets * ENCAPSULATION_BYTES;
        long total = this.payloadBytes + encapsulation;
        long elapsedNanos = Math.max(0L, this.clock.getAsLong() - this.windowStartNanos);
        long perSecond = elapsedNanos == 0L ? 0L : Math.round(total * 1000000000.0D / elapsedNanos);
        long averagePayload = this.packets == 0L ? 0L : Math.round(this.payloadBytes / (double) this.packets);
        long share = total == 0L ? 0L : Math.round(encapsulation * 100.0D / total);
        return new String[] {
            "  réseau             : " + this.packets
                + " paquet(s) | "
                + perSecond
                + " o/s | charge utile "
                + averagePayload
                + " o | encapsulation "
                + share
                + " %" };
    }
}
