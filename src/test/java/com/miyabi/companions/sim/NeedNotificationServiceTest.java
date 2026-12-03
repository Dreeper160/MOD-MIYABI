package com.miyabi.companions.sim;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.UUID;

import org.junit.Test;

import com.miyabi.companions.data.NeedType;

public class NeedNotificationServiceTest {

    private static final UUID OWNER = new UUID(1L, 2L);

    @Test
    public void notificationIsThrottledPerOwnerAndNeed() {
        NeedNotificationService service = new NeedNotificationService(6000L);

        assertTrue(service.shouldNotify(OWNER, NeedType.ATTENTION, 1000L));
        assertFalse(service.shouldNotify(OWNER, NeedType.ATTENTION, 2000L));
        assertTrue(service.shouldNotify(OWNER, NeedType.ATTENTION, 7000L));

        assertTrue(service.shouldNotify(OWNER, NeedType.SATIETY, 7000L));
        assertTrue(service.shouldNotify(new UUID(3L, 4L), NeedType.ATTENTION, 7000L));
    }

    @Test
    public void zeroIntervalAllowsEveryNotification() {
        NeedNotificationService service = new NeedNotificationService(0L);

        assertTrue(service.shouldNotify(OWNER, NeedType.ATTENTION, 1000L));
        assertTrue(service.shouldNotify(OWNER, NeedType.ATTENTION, 1000L));
    }

    @Test
    public void clockRewindAllowsTheNotificationAgain() {
        NeedNotificationService service = new NeedNotificationService(6000L);

        assertTrue(service.shouldNotify(OWNER, NeedType.ATTENTION, 10000L));
        assertTrue(service.shouldNotify(OWNER, NeedType.ATTENTION, 5000L));
    }

    @Test
    public void clearForgetsEveryThrottle() {
        NeedNotificationService service = new NeedNotificationService(6000L);

        assertTrue(service.shouldNotify(OWNER, NeedType.ATTENTION, 1000L));
        assertFalse(service.shouldNotify(OWNER, NeedType.ATTENTION, 2000L));
        service.clear();
        assertTrue(service.shouldNotify(OWNER, NeedType.ATTENTION, 2000L));
    }

    @Test
    public void messageUsesTheNameAndFallsBackWhenEmpty() {
        assertTrue(
            NeedNotificationService.message("Miyabi", NeedType.ATTENTION)
                .contains("Miyabi"));
        assertTrue(
            NeedNotificationService.message("", NeedType.ATTENTION)
                .contains("Votre compagnon"));
        assertTrue(
            NeedNotificationService.message(null, NeedType.SATIETY)
                .toLowerCase()
                .contains("satiété"));
    }

    @Test
    public void nullArgumentsAndNegativeIntervalAreRejected() {
        NeedNotificationService service = new NeedNotificationService();

        assertThrows(IllegalArgumentException.class, () -> new NeedNotificationService(-1L));
        assertThrows(IllegalArgumentException.class, () -> service.shouldNotify(null, NeedType.ATTENTION, 0L));
        assertThrows(IllegalArgumentException.class, () -> service.shouldNotify(OWNER, null, 0L));
        assertThrows(IllegalArgumentException.class, () -> service.shouldNotify(OWNER, NeedType.ATTENTION, -1L));
    }

    @Test
    public void defaultIntervalIsFiveMinutes() {
        assertEquals(6000L, NeedNotificationService.DEFAULT_INTERVAL_TICKS);
    }
}
