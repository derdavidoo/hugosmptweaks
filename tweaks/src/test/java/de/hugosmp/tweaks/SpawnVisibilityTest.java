package de.hugosmp.tweaks;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SpawnVisibilityTest {
    private static final String ID = "48dab412-9342-4f4e-8079-111122223333";

    @Test
    void includesSquareCornersAndExcludesFractionalOversteps() {
        for (int x : new int[] {-96, 104}) {
            for (int z : new int[] {-146, 54}) assertTrue(SpawnVisibility.inside(x, z));
        }
        assertTrue(SpawnVisibility.inside(4, -46));
        assertFalse(SpawnVisibility.inside(-96.01, -46));
        assertFalse(SpawnVisibility.inside(104.01, -46));
        assertFalse(SpawnVisibility.inside(4, -146.01));
        assertFalse(SpawnVisibility.inside(4, 54.01));
    }

    @Test
    void npcSignalsAreIndependentOfTeamArrival() {
        assertFalse(SpawnVisibility.hideProfile("§a§0§3§f§4§e§a§a", ID, null, List.of()));
        assertFalse(SpawnVisibility.hideProfile("Test", "a03f4eaa-a901-4f48-0000-000000000000", null, List.of()));
        assertFalse(SpawnVisibility.hideProfile("Test", ID, "npc", List.of()));
        assertFalse(SpawnVisibility.hideProfile("", ID, null, List.of()));
    }

    @Test
    void exceptionsUseExactNamesOrUuidsRegardlessOfTeamAndCapitalization() {
        assertTrue(SpawnVisibility.hideProfile("Example", ID, "premiumClan", List.of()));
        assertFalse(SpawnVisibility.hideProfile("Example", ID, "premiumClan", List.of("  eXaMple ")));
        assertFalse(SpawnVisibility.hideProfile("Example", ID, null, List.of(ID.toUpperCase())));
        assertTrue(SpawnVisibility.hideProfile("Example2", ID, "default", List.of("Example")));
        assertTrue(SpawnVisibility.hideProfile("Example", ID, "premiumClan", List.of("Clan", "PREMIUM", "")));
    }

    @Test
    void preservesBedrockPrefixAndDoesNotRequireVersionFourUuid() {
        String bedrockId = "00000000-0000-0000-0009-112233445566";
        assertTrue(SpawnVisibility.hideProfile(".Test", bedrockId, "default", List.of("Test")));
        assertFalse(SpawnVisibility.hideProfile(".Test", bedrockId, "default", List.of(".test")));
        assertTrue(SpawnVisibility.hideProfile("Test", ID, "premium", List.of(".test")));
    }
}
