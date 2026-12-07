package com.miyabi.companions.sim;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.miyabi.companions.data.CompanionEventType;
import com.miyabi.companions.data.CompanionProfile;
import com.miyabi.companions.data.NeedType;

/**
 * Pilote de simulation d'un profil, indépendant de Minecraft.
 *
 * <p>
 * Le pilote possède un tampon d'événements par profil : les producteurs publient sur le bus, le
 * pilote bufferise, puis une passe consomme chaque événement une seule fois. Il applique ensuite
 * les besoins (événements, décroissance, restauration passive) avant les émotions. Aucun monde,
 * aucune entité et aucun paquet réseau n'est touché ici : l'adaptateur Forge fournit l'horloge et
 * la proximité du propriétaire.
 * </p>
 *
 * <p>
 * Contrat d'intégration : un seul passage par intervalle, et jamais d'événements fournis à la fois
 * par le bus et par une liste externe.
 * </p>
 */
public final class SimulationPilot {

    /** Nombre maximal d'événements en attente pour un même profil. */
    public static final int MAX_PENDING_EVENTS_PER_PROFILE = 256;

    /** Reçoit les signaux que le pilote ne peut pas traiter seul (journal, notification). */
    public interface Listener {

        /** L'attention vient de franchir le seuil critique. */
        void onIgnoredLongTime(CompanionProfile profile);

        /** L'horodatage du profil était en avance sur l'horloge ; il a été resynchronisé. */
        void onClockRewind(CompanionProfile profile, long now);

        /** Le tampon du profil était plein ; l'événement le plus ancien a été abandonné. */
        void onEventOverflow(UUID profileUuid, CompanionEvent droppedEvent);
    }

    private final NeedsSystem needs;
    private final EmotionSystem emotions;
    private final CompanionEventBus bus;
    private final Listener listener;
    private final Map<UUID, List<CompanionEvent>> pending = new HashMap<>();

    /**
     * @throws IllegalArgumentException si un collaborateur est nul
     */
    public SimulationPilot(NeedsSystem needs, EmotionSystem emotions, CompanionEventBus bus, Listener listener) {
        if (needs == null) {
            throw new IllegalArgumentException("needs must not be null");
        }
        if (emotions == null) {
            throw new IllegalArgumentException("emotions must not be null");
        }
        if (bus == null) {
            throw new IllegalArgumentException("bus must not be null");
        }
        if (listener == null) {
            throw new IllegalArgumentException("listener must not be null");
        }
        this.needs = needs;
        this.emotions = emotions;
        this.bus = bus;
        this.listener = listener;
        this.bus.subscribe(this::buffer);
    }

    /** Publie un événement ; il sera consommé à la prochaine passe du profil concerné. */
    public void publish(CompanionEvent event) {
        this.bus.publish(event);
    }

    /**
     * Applique une passe complète à un profil.
     *
     * @return vrai si un besoin, une émotion ou un horodatage a changé
     */
    public boolean tick(CompanionProfile profile, long now, boolean ownerNearby) {
        NeedsPass pass = tickNeeds(profile, now, ownerNearby);
        boolean changed = pass.changed();
        changed |= tickEmotions(profile, now, pass.events());
        return changed;
    }

    /**
     * Applique la seule passe de besoins et rend les événements consommés.
     *
     * <p>
     * Séparée de {@link #tickEmotions} pour que l'ordonnanceur puisse les budgéter séparément :
     * en {@code NEAR}, les besoins restent à 20 ticks et les émotions ralentissent à 40. Les
     * événements drainés ici doivent être transmis à la passe d'émotions, sinon ils seraient perdus.
     * </p>
     *
     * @throws IllegalArgumentException si le profil est nul ou l'horloge négative
     */
    public NeedsPass tickNeeds(CompanionProfile profile, long now, boolean ownerNearby) {
        if (profile == null) {
            throw new IllegalArgumentException("profile must not be null");
        }
        if (now < 0L) {
            throw new IllegalArgumentException("now must not be negative");
        }

        boolean rewound = false;
        if (now < profile.getLastNeedsTick()) {
            profile.setLastNeedsTick(now);
            rewound = true;
        }
        if (now < profile.getLastMoodTick()) {
            profile.setLastMoodTick(now);
            rewound = true;
        }
        if (rewound) {
            this.listener.onClockRewind(profile, now);
        }

        List<CompanionEvent> events = drain(profile.getUuid());
        boolean changed = this.needs.pass(profile, now, ownerNearby, events);

        if (this.needs.pollIgnoredLongTime(profile)) {
            this.listener.onIgnoredLongTime(profile);
            this.bus.publish(
                new CompanionEvent(
                    profile.getUuid(),
                    CompanionEventType.IGNORED_LONG_TIME,
                    CompanionEvent.MAX_INTENSITY));
        }
        return new NeedsPass(changed, events);
    }

    /**
     * Applique la seule passe d'émotions, avec les événements rendus par {@link #tickNeeds}.
     *
     * @param events événements consomés par la passe de besoins ; {@code null} vaut liste vide
     */
    public boolean tickEmotions(CompanionProfile profile, long now, List<CompanionEvent> events) {
        if (profile == null) {
            throw new IllegalArgumentException("profile must not be null");
        }
        if (now < 0L) {
            throw new IllegalArgumentException("now must not be negative");
        }
        return this.emotions.advance(profile, now, events == null ? Collections.<CompanionEvent>emptyList() : events);
    }

    /** Résultat d'une passe de besoins séparée : changement constaté et événements consommés. */
    public static final class NeedsPass {

        private final boolean changed;
        private final List<CompanionEvent> events;

        private NeedsPass(boolean changed, List<CompanionEvent> events) {
            this.changed = changed;
            this.events = events;
        }

        /** Vrai si un besoin ou un horodatage a changé. */
        public boolean changed() {
            return this.changed;
        }

        /** Événements consommés, à transmettre à la passe d'émotions. */
        public List<CompanionEvent> events() {
            return this.events;
        }
    }

    /**
     * Applique l'effet de {@code ticks} ticks écoulés, comme si le profil n'avait pas été simulé
     * depuis ce temps. Les horodatages restent alignés sur {@code now} : aucune date future n'est
     * créée. La décroissance reste bornée par le plafond hors ligne du {@link NeedsSystem}.
     *
     * @throws IllegalArgumentException si la durée n'est pas strictement positive
     */
    public boolean simulate(CompanionProfile profile, long ticks, long now) {
        if (profile == null) {
            throw new IllegalArgumentException("profile must not be null");
        }
        if (ticks <= 0L) {
            throw new IllegalArgumentException("ticks must be positive");
        }
        if (now < 0L) {
            throw new IllegalArgumentException("now must not be negative");
        }

        long start = Math.max(0L, now - ticks);
        if (start == 0L && now > 0L) {
            // Zéro est la sentinelle « jamais simulé » de NeedsSystem ; partir de 1 tick
            // permet d'appliquer réellement le temps disponible depuis le début du monde.
            start = 1L;
        }
        profile.setLastNeedsTick(start);
        profile.setLastMoodTick(start);

        boolean changed = this.needs.advance(profile, now, Collections.emptyList());
        changed |= this.emotions.advance(profile, now, Collections.emptyList());
        return changed;
    }

    /** Restaure un besoin pour un test de seuil ; la source est purement diagnostique. */
    public boolean restore(CompanionProfile profile, NeedType type, int amount) {
        if (profile == null) {
            throw new IllegalArgumentException("profile must not be null");
        }
        return this.needs.restore(profile, type, amount, NeedSource.DEBUG);
    }

    /** Vide les tampons ; appelé au déchargement du monde. */
    public void reset() {
        this.pending.clear();
    }

    private void buffer(CompanionEvent event) {
        if (event == null) {
            return;
        }
        List<CompanionEvent> events = this.pending.get(event.getProfileUuid());
        if (events == null) {
            events = new ArrayList<>();
            this.pending.put(event.getProfileUuid(), events);
        }
        if (events.size() >= MAX_PENDING_EVENTS_PER_PROFILE) {
            // Le tampon plein abandonne le plus ancien : un événement récent décrit l'état courant,
            // alors qu'un ancien (FED d'il y a dix minutes) n'a plus d'intérêt.
            CompanionEvent dropped = events.remove(0);
            this.listener.onEventOverflow(event.getProfileUuid(), dropped);
        }
        events.add(event);
    }

    private List<CompanionEvent> drain(UUID profileUuid) {
        List<CompanionEvent> events = this.pending.remove(profileUuid);
        return events == null ? Collections.emptyList() : events;
    }
}
