package com.miyabi.companions.command;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.List;
import java.util.UUID;

import org.junit.Test;

import com.miyabi.companions.data.CompanionProfile;
import com.miyabi.companions.data.DespawnReason;
import com.miyabi.companions.lifecycle.CompanionClaim;

public class ProfileDumpTest {

    @Test
    public void dumpContainsPersistentFieldsAndClaim() {
        UUID profileUuid = new UUID(1L, 2L);
        CompanionProfile profile = profile(profileUuid);
        CompanionClaim claim = new CompanionClaim(profileUuid, 42, -1);

        List<String> lines = ProfileDump.format(profile, claim);
        String dump = join(lines);

        assertTrue(dump.contains("Profil " + profileUuid));
        assertTrue(dump.contains("propriétaire : " + new UUID(3L, 4L)));
        assertTrue(dump.contains("nom          : \"Miyabi\""));
        assertTrue(dump.contains("variante     : 2"));
        assertTrue(dump.contains("schéma       : 2"));
        assertTrue(dump.contains("état         : OWNER_OFFLINE"));
        assertTrue(dump.contains("drapeaux     : 0x00000001 (LEGACY_ADOPTED)"));
        assertTrue(dump.contains("legacy       : oui"));
        assertTrue(dump.contains("foyer        : dim 0 (10, 64, -20)"));
        assertTrue(dump.contains("dernière pos : dim -1 (-30, 70, 40), yaw 90.00"));
        assertTrue(dump.contains("chunk        : dim -1 chunk (-2, 2)"));
        assertTrue(
            dump.contains("besoins      : satiété 800 | énergie 800 | confort 700 | attention 600 | sécurité 800"));
        assertTrue(dump.contains("humeur       : joie 0 | tristesse 0 | curiosité 40 | peur 0"));
        assertTrue(dump.contains("dominant CALME (50)"));
        assertTrue(dump.contains("personnalité :"));
        assertTrue(dump.contains("simulation   : lastNeedsTick 0 | lastMoodTick 0"));
        assertTrue(dump.contains("revendication: entité 42, dim -1"));
    }

    @Test
    public void dumpReportsMissingClaim() {
        CompanionProfile profile = profile(new UUID(1L, 2L));

        String dump = join(ProfileDump.format(profile, null));

        assertTrue(dump.contains("revendication: aucune"));
    }

    @Test
    public void dumpRejectsNullProfile() {
        assertThrows(IllegalArgumentException.class, () -> ProfileDump.format(null, null));
    }

    @Test
    public void summaryContainsStateCoordinatesAndClaim() {
        UUID profileUuid = new UUID(1L, 2L);
        CompanionProfile profile = profile(profileUuid);

        String summary = ProfileDump.formatSummary(profile, new CompanionClaim(profileUuid, 42, -1));

        assertTrue(summary.contains(profileUuid.toString()));
        assertTrue(summary.contains("OWNER_OFFLINE"));
        assertTrue(summary.contains("dim -1 (-30, 70, 40)"));
        assertTrue(summary.contains("legacy oui"));
        assertTrue(summary.contains("claim entité 42 dim -1"));
    }

    @Test
    public void entityLineContainsCoordinatesAndClaimState() {
        UUID profileUuid = new UUID(1L, 2L);

        String line = ProfileDump.formatEntity(7, profileUuid, null, "Miyabi", -1, -30.7D, 70.2D, 40.9D, true);

        assertTrue(line.contains("entité 7"));
        assertTrue(line.contains("profil " + profileUuid));
        assertTrue(line.contains("revendiqué"));
        assertTrue(line.contains("propriétaire aucun"));
        assertTrue(line.contains("dim -1 (-31, 70, 40)"));
    }

    @Test
    public void controlCharactersCannotBreakTheChatOutput() {
        CompanionProfile profile = profile(new UUID(1L, 2L));
        profile.setName("a\nb\tc\rd");

        List<String> lines = ProfileDump.format(profile, null);

        assertEquals("  nom          : \"a b c d\"", lines.get(2));
    }

    @Test
    public void dumpReflectsNeedMoodAndSimulationUpdates() {
        CompanionProfile profile = profile(new UUID(1L, 2L));
        profile.setNeed(com.miyabi.companions.data.NeedType.SATIETY, 123);
        profile.setEmotion(com.miyabi.companions.data.EmotionType.JOY, 70);
        profile.setEmotion(com.miyabi.companions.data.EmotionType.CALM, 10);
        profile.setLastNeedsTick(456L);
        profile.setLastMoodTick(789L);

        String dump = join(ProfileDump.format(profile, null));

        assertTrue(dump.contains("satiété 123"));
        assertTrue(dump.contains("joie 70"));
        assertTrue(dump.contains("dominant JOIE (70)"));
        assertTrue(dump.contains("lastNeedsTick 456 | lastMoodTick 789"));
    }

    @Test
    public void claimFromAnotherProfileIsIgnored() {
        UUID profileUuid = new UUID(1L, 2L);
        CompanionProfile profile = profile(profileUuid);

        String dump = join(ProfileDump.format(profile, new CompanionClaim(new UUID(9L, 9L), 42, 0)));

        assertTrue(dump.contains("revendication: aucune"));
    }

    @Test
    public void flagsAreDecodedWithoutUnknownBits() {
        assertEquals("0x00000000", ProfileDump.formatFlags(0));
        assertEquals("0x00000002 (RETURN_HOME_PENDING)", ProfileDump.formatFlags(2));
        assertEquals(
            "0x00000003 (LEGACY_ADOPTED, RETURN_HOME_PENDING)",
            ProfileDump.formatFlags(CompanionProfile.FLAG_LEGACY_ADOPTED | CompanionProfile.FLAG_RETURN_HOME_PENDING));
        assertEquals("0x80000000", ProfileDump.formatFlags(Integer.MIN_VALUE));
    }

    private static CompanionProfile profile(UUID uuid) {
        CompanionProfile profile = new CompanionProfile(uuid);
        profile.setOwnerUuid(new UUID(3L, 4L));
        profile.setName("Miyabi");
        profile.setVariant((byte) 2);
        profile.setHome(0, 10, 64, -20);
        profile.setLastKnown(-1, -30, 70, 40, 90.0F);
        profile.setDespawnReason(DespawnReason.OWNER_OFFLINE);
        profile.setFlag(CompanionProfile.FLAG_LEGACY_ADOPTED);
        return profile;
    }

    private static String join(List<String> lines) {
        StringBuilder builder = new StringBuilder();
        for (String line : lines) {
            builder.append(line)
                .append('\n');
        }
        return builder.toString();
    }
}
