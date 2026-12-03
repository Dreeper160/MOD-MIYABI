package com.miyabi.companions.sim;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Bus synchrone d'événements de domaine.
 *
 * <p>
 * Le bus est destiné au thread serveur : il n'est pas synchronisé. Les abonnés sont appelés dans
 * l'ordre d'inscription. Une exception d'un abonné est signalée sans interrompre les suivants, et
 * une publication faite pendant une diffusion est mise en file pour être traitée après l'événement
 * courant.
 * </p>
 */
public final class CompanionEventBus {

    /** Plafond de sécurité d'un drainage : un abonné qui republie ne doit pas figer le serveur. */
    public static final int DEFAULT_MAX_EVENTS_PER_DRAIN = 10_000;

    private static final Logger LOGGER = Logger.getLogger(CompanionEventBus.class.getName());

    private static final ErrorHandler LOGGING_ERROR_HANDLER = new ErrorHandler() {

        @Override
        public void onError(CompanionEvent event, RuntimeException error) {
            LOGGER.log(Level.SEVERE, "Companion event subscriber failed for " + event, error);
        }
    };

    /** Récepteur d'un événement. */
    public interface Listener {

        void onEvent(CompanionEvent event);
    }

    /** Reçoit les erreurs des abonnés sans interrompre la diffusion. */
    public interface ErrorHandler {

        void onError(CompanionEvent event, RuntimeException error);
    }

    private final List<Listener> listeners = new ArrayList<>();
    private final Deque<CompanionEvent> pending = new ArrayDeque<>();
    private final ErrorHandler errorHandler;
    private final int maxEventsPerDrain;
    private boolean dispatching;

    public CompanionEventBus() {
        this(LOGGING_ERROR_HANDLER, DEFAULT_MAX_EVENTS_PER_DRAIN);
    }

    public CompanionEventBus(ErrorHandler errorHandler) {
        this(errorHandler, DEFAULT_MAX_EVENTS_PER_DRAIN);
    }

    /**
     * @param maxEventsPerDrain nombre maximal d'événements traités en une publication ; au-delà, la
     *                          file est vidée et l'incident est journalisé
     * @throws IllegalArgumentException si un argument est nul ou si le plafond n'est pas positif
     */
    public CompanionEventBus(ErrorHandler errorHandler, int maxEventsPerDrain) {
        if (errorHandler == null) {
            throw new IllegalArgumentException("errorHandler must not be null");
        }
        if (maxEventsPerDrain <= 0) {
            throw new IllegalArgumentException("maxEventsPerDrain must be positive: " + maxEventsPerDrain);
        }
        this.errorHandler = errorHandler;
        this.maxEventsPerDrain = maxEventsPerDrain;
    }

    /**
     * Abonne un récepteur.
     *
     * @throws IllegalArgumentException si le récepteur est nul
     */
    public void subscribe(Listener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("listener must not be null");
        }
        this.listeners.add(listener);
    }

    /** Retire un abonné déjà enregistré. */
    public boolean unsubscribe(Listener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("listener must not be null");
        }
        return this.listeners.remove(listener);
    }

    /** Retire tous les abonnés, par exemple au déchargement d'un monde. */
    public void clearSubscribers() {
        this.listeners.clear();
    }

    /** Nombre d'abonnés enregistrés, dans l'ordre de diffusion. */
    public int getSubscriberCount() {
        return this.listeners.size();
    }

    /**
     * Publie un événement.
     *
     * <p>
     * Si un abonné publie à son tour, l'événement est placé en fin de file ; il n'est pas exécuté au
     * milieu de la diffusion en cours.
     * </p>
     *
     * @throws IllegalArgumentException si l'événement est nul
     */
    public void publish(CompanionEvent event) {
        if (event == null) {
            throw new IllegalArgumentException("event must not be null");
        }
        this.pending.addLast(event);
        if (this.dispatching) {
            return;
        }

        this.dispatching = true;
        try {
            int dispatched = 0;
            while (!this.pending.isEmpty()) {
                if (dispatched >= this.maxEventsPerDrain) {
                    int dropped = this.pending.size();
                    this.pending.clear();
                    LOGGER.severe(
                        "Companion event bus: " + dropped
                            + " event(s) dropped after "
                            + this.maxEventsPerDrain
                            + " deliveries; a subscriber is probably republishing endlessly");
                    break;
                }
                dispatched++;
                CompanionEvent next = this.pending.removeFirst();
                int count = this.listeners.size();
                for (int i = 0; i < count; i++) {
                    try {
                        this.listeners.get(i)
                            .onEvent(next);
                    } catch (RuntimeException error) {
                        report(next, error);
                    }
                }
            }
        } finally {
            this.dispatching = false;
        }
    }

    private void report(CompanionEvent event, RuntimeException error) {
        try {
            this.errorHandler.onError(event, error);
        } catch (RuntimeException handlerError) {
            LOGGER.log(Level.SEVERE, "Companion event error handler failed for " + event, handlerError);
        }
    }
}
