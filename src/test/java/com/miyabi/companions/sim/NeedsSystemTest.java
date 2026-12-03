package com.miyabi.companions.sim;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.junit.Test;

import com.miyabi.companions.data.CompanionEventType;
import com.miyabi.companions.data.CompanionProfile;
import com.miyabi.companions.data.NeedType;

public class NeedsSystemTest {

    private final NeedsSystem system = new NeedsSystem();

    @Test
    public void sentinelDoesNotDecayOnFirstPass() {
        CompanionProfile profile = profile();
        profile.setNeed(NeedType.SATIETY, 800);
        profile.setLastNeedsTick(0L);

        assertTrue(system.advance(profile, 1000L, noEvents()));

        assertEquals(800, profile.getNeed(NeedType.SATIETY));
        assertEquals(1000L, profile.getLastNeedsTick());
    }

    @Test
    public void decayIsMonotonicAndBounded() {
        CompanionProfile profile = profile();
        profile.setLastNeedsTick(1000L);
        for (NeedType type : NeedType.values()) {
            profile.setNeed(type, 1000);
        }
        int[] previous = needsOf(profile);

        for (int pass = 1; pass <= 50000; pass++) {
            system.advance(profile, 1000L + pass * 20L, noEvents());
            for (NeedType type : NeedType.values()) {
                int value = profile.getNeed(type);
                assertTrue(value >= NeedType.MIN_VALUE);
                assertTrue(value <= NeedType.MAX_VALUE);
                if (type != NeedType.SAFETY) {
                    assertTrue("need " + type + " must not increase", value <= previous[type.ordinal()]);
                }
                previous[type.ordinal()] = value;
            }
        }
        assertEquals(1000, profile.getNeed(NeedType.SAFETY));
    }

    @Test
    public void samplingFrequencyDoesNotChangeTheResult() {
        CompanionProfile oneTick = profile();
        CompanionProfile twentyTicks = profile();
        oneTick.setLastNeedsTick(1000L);
        twentyTicks.setLastNeedsTick(1000L);
        for (NeedType type : NeedType.values()) {
            oneTick.setNeed(type, 1000);
            twentyTicks.setNeed(type, 1000);
        }

        for (long now = 1001L; now <= 7000L; now++) {
            system.advance(oneTick, now, noEvents());
        }
        for (long now = 1020L; now <= 7000L; now += 20L) {
            system.advance(twentyTicks, now, noEvents());
        }

        for (NeedType type : NeedType.values()) {
            assertEquals("need " + type, oneTick.getNeed(type), twentyTicks.getNeed(type));
        }
    }

    @Test
    public void offlineCatchUpIsBoundedToOneDay() {
        CompanionProfile oneDay = profile();
        CompanionProfile tenDays = profile();
        oneDay.setLastNeedsTick(1000L);
        tenDays.setLastNeedsTick(1000L);
        for (NeedType type : NeedType.values()) {
            oneDay.setNeed(type, 1000);
            tenDays.setNeed(type, 1000);
        }

        system.advance(oneDay, 1000L + 24000L, noEvents());
        system.advance(tenDays, 1000L + 240000L, noEvents());

        for (NeedType type : NeedType.values()) {
            assertTrue(
                "need " + type + " must stay within one tick of the one-day result",
                Math.abs(oneDay.getNeed(type) - tenDays.getNeed(type)) <= 1);
        }
    }

    @Test
    public void eventIsAppliedBeforeDecayAndClamping() {
        CompanionProfile profile = profile();
        profile.setLastNeedsTick(1000L);
        profile.setNeed(NeedType.SATIETY, 700);

        system.advance(profile, 11000L, Collections.singletonList(event(profile, CompanionEventType.FED, 100)));

        assertEquals(861, profile.getNeed(NeedType.SATIETY));
    }

    @Test
    public void eventEffectsAreExactAndClamped() {
        CompanionProfile fed = profile();
        fed.setNeed(NeedType.SATIETY, 500);
        fed.setNeed(NeedType.COMFORT, 500);
        assertTrue(system.applyEvent(fed, event(fed, CompanionEventType.FED, 100)));
        assertEquals(900, fed.getNeed(NeedType.SATIETY));
        assertEquals(550, fed.getNeed(NeedType.COMFORT));

        CompanionProfile slept = profile();
        slept.setNeed(NeedType.ENERGY, 300);
        slept.setNeed(NeedType.COMFORT, 500);
        system.applyEvent(slept, event(slept, CompanionEventType.SLEPT, 100));
        assertEquals(900, slept.getNeed(NeedType.ENERGY));
        assertEquals(700, slept.getNeed(NeedType.COMFORT));

        CompanionProfile interacted = profile();
        interacted.setNeed(NeedType.ATTENTION, 100);
        interacted.setNeed(NeedType.COMFORT, 500);
        system.applyEvent(interacted, event(interacted, CompanionEventType.INTERACTED, 100));
        assertEquals(350, interacted.getNeed(NeedType.ATTENTION));
        assertEquals(525, interacted.getNeed(NeedType.COMFORT));

        CompanionProfile socialized = profile();
        socialized.setNeed(NeedType.ATTENTION, 500);
        system.applyEvent(socialized, event(socialized, CompanionEventType.SOCIALIZED, 100));
        assertEquals(650, socialized.getNeed(NeedType.ATTENTION));

        CompanionProfile returned = profile();
        returned.setNeed(NeedType.COMFORT, 500);
        returned.setNeed(NeedType.ATTENTION, 500);
        returned.setNeed(NeedType.SAFETY, 500);
        system.applyEvent(returned, event(returned, CompanionEventType.RETURNED_HOME, 100));
        assertEquals(650, returned.getNeed(NeedType.COMFORT));
        assertEquals(600, returned.getNeed(NeedType.ATTENTION));
        assertEquals(700, returned.getNeed(NeedType.SAFETY));

        CompanionProfile full = profile();
        full.setNeed(NeedType.SATIETY, 900);
        system.applyEvent(full, event(full, CompanionEventType.FED, 100));
        assertEquals(1000, full.getNeed(NeedType.SATIETY));

        CompanionProfile empty = profile();
        empty.setNeed(NeedType.SAFETY, 50);
        system.applyEvent(empty, event(empty, CompanionEventType.DANGER, 100));
        assertEquals(0, empty.getNeed(NeedType.SAFETY));
    }

    @Test
    public void dangerLossScalesWithIntensity() {
        CompanionProfile light = profile();
        light.setNeed(NeedType.SAFETY, 800);
        system.applyEvent(light, event(light, CompanionEventType.DANGER, 0));
        assertEquals(700, light.getNeed(NeedType.SAFETY));

        CompanionProfile strong = profile();
        strong.setNeed(NeedType.SAFETY, 800);
        system.applyEvent(strong, event(strong, CompanionEventType.DANGER, 100));
        assertEquals(400, strong.getNeed(NeedType.SAFETY));
    }

    @Test
    public void restoreClampsAndDoesNotTouchTheNeedsTimestamp() {
        CompanionProfile profile = profile();
        profile.setNeed(NeedType.SATIETY, 900);
        profile.setLastNeedsTick(123L);

        assertTrue(system.restore(profile, NeedType.SATIETY, 400, NeedSource.FED));
        assertEquals(1000, profile.getNeed(NeedType.SATIETY));
        assertEquals(123L, profile.getLastNeedsTick());

        profile.setNeed(NeedType.SATIETY, 20);
        assertTrue(system.restore(profile, NeedType.SATIETY, -100, NeedSource.DANGER));
        assertEquals(0, profile.getNeed(NeedType.SATIETY));
        assertEquals(123L, profile.getLastNeedsTick());
    }

    @Test
    public void passiveRestorationRespectsCapsAndDanger() {
        CompanionProfile profile = profile();
        profile.setNeed(NeedType.ATTENTION, 500);
        profile.setNeed(NeedType.SAFETY, 500);
        profile.setNeed(NeedType.SATIETY, 500);

        assertTrue(system.applyPassiveRestoration(profile, true, false));
        assertEquals(501, profile.getNeed(NeedType.ATTENTION));
        assertEquals(501, profile.getNeed(NeedType.SAFETY));
        assertEquals(500, profile.getNeed(NeedType.SATIETY));

        profile.setNeed(NeedType.ATTENTION, 900);
        profile.setNeed(NeedType.SAFETY, 800);
        assertFalse(system.applyPassiveRestoration(profile, true, false));
        assertEquals(900, profile.getNeed(NeedType.ATTENTION));
        assertEquals(800, profile.getNeed(NeedType.SAFETY));

        profile.setNeed(NeedType.ATTENTION, 500);
        profile.setNeed(NeedType.SAFETY, 500);
        system.applyPassiveRestoration(profile, false, false);
        assertEquals(500, profile.getNeed(NeedType.ATTENTION));
        assertEquals(501, profile.getNeed(NeedType.SAFETY));

        profile.setNeed(NeedType.SAFETY, 500);
        system.applyPassiveRestoration(profile, true, true);
        assertEquals(500, profile.getNeed(NeedType.SAFETY));
    }

    @Test
    public void passAppliesEventsThenDecayThenPassiveRestoration() {
        CompanionProfile profile = profile();
        profile.setLastNeedsTick(1400L);
        profile.setNeed(NeedType.SATIETY, 500);
        profile.setNeed(NeedType.COMFORT, 500);
        profile.setNeed(NeedType.ATTENTION, 500);
        profile.setNeed(NeedType.SAFETY, 500);

        assertTrue(
            system.pass(profile, 1420L, true, Collections.singletonList(event(profile, CompanionEventType.FED, 100))));

        assertEquals(900, profile.getNeed(NeedType.SATIETY));
        assertEquals(550, profile.getNeed(NeedType.COMFORT));
        assertEquals(501, profile.getNeed(NeedType.ATTENTION));
        assertEquals(501, profile.getNeed(NeedType.SAFETY));
        assertEquals(1420L, profile.getLastNeedsTick());
    }

    @Test
    public void dangerSkipsSafetyPassiveRestorationForThePass() {
        CompanionProfile profile = profile();
        profile.setLastNeedsTick(1000L);
        profile.setNeed(NeedType.SAFETY, 500);

        system.pass(profile, 1020L, true, Collections.singletonList(event(profile, CompanionEventType.DANGER, 100)));

        assertEquals(100, profile.getNeed(NeedType.SAFETY));
    }

    @Test
    public void ignoredLongTimeFiresOnceAndRearmsAboveTheAlertThreshold() {
        CompanionProfile profile = profile();
        profile.setNeed(NeedType.ATTENTION, 600);
        assertFalse(system.pollIgnoredLongTime(profile));

        profile.setNeed(NeedType.ATTENTION, 200);
        assertTrue(system.pollIgnoredLongTime(profile));
        assertFalse(system.pollIgnoredLongTime(profile));

        profile.setNeed(NeedType.ATTENTION, 351);
        assertFalse(system.pollIgnoredLongTime(profile));

        profile.setNeed(NeedType.ATTENTION, 200);
        assertTrue(system.pollIgnoredLongTime(profile));
    }

    @Test
    public void decayTableCoversEveryNeed() {
        for (NeedType type : NeedType.values()) {
            assertTrue("missing decay rate for " + type, NeedsSystem.decayRateFor(type) >= 0);
        }
    }

    @Test
    public void eventsForAnotherProfileAreIgnored() {
        CompanionProfile profile = profile();
        CompanionProfile other = new CompanionProfile(new UUID(9L, 10L));
        profile.setNeed(NeedType.SATIETY, 500);

        assertFalse(system.applyEvent(profile, event(other, CompanionEventType.FED, 100)));
        assertEquals(500, profile.getNeed(NeedType.SATIETY));
    }

    private static CompanionProfile profile() {
        return new CompanionProfile(new UUID(1L, 2L));
    }

    private static CompanionEvent event(CompanionProfile profile, CompanionEventType type, int intensity) {
        return new CompanionEvent(profile.getUuid(), type, intensity);
    }

    private static List<CompanionEvent> noEvents() {
        return Collections.emptyList();
    }

    private static int[] needsOf(CompanionProfile profile) {
        int[] values = new int[NeedType.values().length];
        for (NeedType type : NeedType.values()) {
            values[type.ordinal()] = profile.getNeed(type);
        }
        return values;
    }
}
