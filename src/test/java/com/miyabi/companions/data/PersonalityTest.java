package com.miyabi.companions.data;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.UUID;

import org.junit.Test;

public class PersonalityTest {

    @Test
    public void sameUuidAlwaysProducesTheSamePersonality() {
        UUID uuid = new UUID(0x1234567890ABCDEFL, 0x0FEDCBA987654321L);

        Personality first = Personality.defaultFor(uuid);
        Personality second = Personality.defaultFor(uuid);

        assertEquals(first, second);
        assertArrayEquals(first.toBytes(), second.toBytes());
        assertTrue(first.isValid());
    }

    @Test
    public void defaultValuesStayInConfiguredRange() {
        for (int i = 0; i < 256; i++) {
            Personality personality = Personality.defaultFor(new UUID(i, i * 31L + 7L));
            assertTrue(personality.isValid());
            for (PersonalityTrait trait : PersonalityTrait.values()) {
                int value = personality.get(trait);
                assertTrue("trait " + trait + " = " + value, value >= Personality.DEFAULT_MIN);
                assertTrue("trait " + trait + " = " + value, value <= Personality.DEFAULT_MAX);
            }
        }
    }

    @Test
    public void differentUuidsDoNotProduceIdenticalPersonalities() {
        assertNotEquals(Personality.defaultFor(new UUID(1L, 2L)), Personality.defaultFor(new UUID(3L, 4L)));
    }

    @Test
    public void ofRejectsWrongLengthAndOutOfRangeValues() {
        assertThrows(IllegalArgumentException.class, () -> Personality.of(null));
        assertThrows(IllegalArgumentException.class, () -> Personality.of(new int[8]));

        int[] tooHigh = filled(50);
        tooHigh[PersonalityTrait.COURAGE.ordinal()] = 101;
        assertThrows(IllegalArgumentException.class, () -> Personality.of(tooHigh));

        int[] tooLow = filled(50);
        tooLow[PersonalityTrait.PATIENCE.ordinal()] = -1;
        assertThrows(IllegalArgumentException.class, () -> Personality.of(tooLow));
    }

    @Test
    public void fromBytesRejectsWrongLengthAndOutOfRangeValues() {
        assertThrows(IllegalArgumentException.class, () -> Personality.fromBytes(null));
        assertThrows(IllegalArgumentException.class, () -> Personality.fromBytes(new byte[8]));

        byte[] tooHigh = new byte[PersonalityTrait.values().length];
        tooHigh[PersonalityTrait.COURAGE.ordinal()] = (byte) 101;
        assertThrows(IllegalArgumentException.class, () -> Personality.fromBytes(tooHigh));

        byte[] tooLow = new byte[PersonalityTrait.values().length];
        tooLow[PersonalityTrait.PATIENCE.ordinal()] = (byte) -1;
        assertThrows(IllegalArgumentException.class, () -> Personality.fromBytes(tooLow));
    }

    @Test
    public void bytesRoundTripAllTraits() {
        int[] values = new int[PersonalityTrait.values().length];
        for (PersonalityTrait trait : PersonalityTrait.values()) {
            values[trait.ordinal()] = 10 + trait.ordinal();
        }

        Personality personality = Personality.of(values);

        assertEquals(personality, Personality.fromBytes(personality.toBytes()));
        for (PersonalityTrait trait : PersonalityTrait.values()) {
            assertEquals(values[trait.ordinal()], personality.get(trait));
        }
    }

    private static int[] filled(int value) {
        int[] values = new int[PersonalityTrait.values().length];
        for (int i = 0; i < values.length; i++) {
            values[i] = value;
        }
        return values;
    }
}
