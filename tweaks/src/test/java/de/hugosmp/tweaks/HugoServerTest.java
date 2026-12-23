package de.hugosmp.tweaks;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HugoServerTest {
    @Test void acceptsOfficialNames() {
        for (String address : new String[]{"hugosmp.net", "PLAY.HugoSMP.NET:25565", "eu.play.hugosmp.net.", "hugosmp.de", "PLAY.HUGOSMP.DE.:25565"})
            assertTrue(HugoServer.matchesAddress(address), address);
    }

    @Test void rejectsUnrelatedAndLookalikeAddresses() {
        for (String address : new String[]{null, "", "localhost", "127.0.0.1", "[::1]:25565",
                "evilhugosmp.net", "evilhugosmp.de", "hugosmp.de.example.org", "hugosmp.de:65536", "hugosmp.net.example.org", "user@play.hugosmp.net", "not a server"})
            assertFalse(HugoServer.matchesAddress(address), address);
    }
}
