package com.miyabi.companions.sim;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.junit.Test;

import com.miyabi.companions.data.CompanionEventType;

public class CompanionEventBusTest {

    @Test
    public void subscribersRunInRegistrationOrder() {
        CompanionEventBus bus = new CompanionEventBus();
        List<String> order = new ArrayList<>();
        bus.subscribe(event -> order.add("A:" + event.getType()));
        bus.subscribe(event -> order.add("B:" + event.getType()));

        bus.publish(new CompanionEvent(new UUID(1L, 2L), CompanionEventType.FED, 100));

        assertEquals(Arrays.asList("A:FED", "B:FED"), order);
        assertEquals(2, bus.getSubscriberCount());
    }

    @Test
    public void failingSubscriberDoesNotStopTheOthers() {
        List<RuntimeException> errors = new ArrayList<>();
        CompanionEventBus bus = new CompanionEventBus((event, error) -> errors.add(error));
        List<String> order = new ArrayList<>();
        bus.subscribe(event -> { throw new IllegalStateException("boom"); });
        bus.subscribe(event -> order.add("after"));

        bus.publish(new CompanionEvent(new UUID(1L, 2L), CompanionEventType.DANGER, 50));

        assertEquals(1, errors.size());
        assertEquals(
            "boom",
            errors.get(0)
                .getMessage());
        assertEquals(Arrays.asList("after"), order);
    }

    @Test
    public void reentrantPublicationIsQueued() {
        CompanionEventBus bus = new CompanionEventBus();
        List<String> order = new ArrayList<>();
        UUID profile = new UUID(1L, 2L);
        bus.subscribe(event -> {
            order.add("A:" + event.getType());
            if (event.getType() == CompanionEventType.FED) {
                bus.publish(new CompanionEvent(profile, CompanionEventType.SLEPT, 100));
            }
        });
        bus.subscribe(event -> order.add("B:" + event.getType()));

        bus.publish(new CompanionEvent(profile, CompanionEventType.FED, 100));

        assertEquals(Arrays.asList("A:FED", "B:FED", "A:SLEPT", "B:SLEPT"), order);
    }

    @Test
    public void eventRequiresIdentityTypeAndBoundedIntensity() {
        UUID profile = new UUID(1L, 2L);
        assertEquals(
            100,
            CompanionEvent.of(profile, CompanionEventType.INTERACTED)
                .getIntensity());
        assertEquals(0, new CompanionEvent(profile, CompanionEventType.FED, 0).getIntensity());

        assertThrows(IllegalArgumentException.class, () -> new CompanionEvent(null, CompanionEventType.FED, 100));
        assertThrows(IllegalArgumentException.class, () -> new CompanionEvent(profile, null, 100));
        assertThrows(IllegalArgumentException.class, () -> new CompanionEvent(profile, CompanionEventType.FED, -1));
        assertThrows(IllegalArgumentException.class, () -> new CompanionEvent(profile, CompanionEventType.FED, 101));
    }

    @Test
    public void runawayReentrantPublicationIsBounded() {
        CompanionEventBus bus = new CompanionEventBus((event, error) -> {}, 3);
        List<String> received = new ArrayList<>();
        CompanionEventBus.Listener runaway = event -> {
            received.add("x");
            bus.publish(event);
        };
        bus.subscribe(runaway);

        bus.publish(new CompanionEvent(new UUID(1L, 2L), CompanionEventType.FED, 100));

        assertEquals(3, received.size());
        assertTrue(bus.unsubscribe(runaway));
        assertEquals(0, bus.getSubscriberCount());
    }

    @Test
    public void subscribersCanBeRemovedAndCleared() {
        CompanionEventBus bus = new CompanionEventBus();
        List<String> received = new ArrayList<>();
        CompanionEventBus.Listener listener = event -> received.add(
            event.getType()
                .name());
        bus.subscribe(listener);

        assertTrue(bus.unsubscribe(listener));
        bus.publish(new CompanionEvent(new UUID(1L, 2L), CompanionEventType.FED, 100));
        assertTrue(received.isEmpty());

        bus.subscribe(listener);
        bus.clearSubscribers();
        assertEquals(0, bus.getSubscriberCount());
    }

    @Test
    public void nullEventAndNullSubscriberAreRejected() {
        CompanionEventBus bus = new CompanionEventBus();

        assertThrows(IllegalArgumentException.class, () -> bus.publish(null));
        assertThrows(IllegalArgumentException.class, () -> bus.subscribe(null));
        assertTrue(bus.getSubscriberCount() == 0);
    }
}
