package de.hugosmp.tweaks;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AcceptanceWindowTest {
    private int calls;
    private final AcceptanceWindow window = new AcceptanceWindow(() -> calls++);

    @Test
    void onlyAcceptsOnceAndOnlyAfterSlideIn() {
        window.accept(0);
        window.update(400, 0);
        window.accept(400);
        assertEquals(0, calls);
        window.update(550, 50);
        window.accept(10499);
        window.accept(10499);
        assertEquals(1, calls);
        assertTrue(window.finished());
    }

    @Test
    void expiresAtTenSecondsEvenBetweenFrames() {
        window.update(550, 50);
        window.update(10499, 9999);
        assertFalse(window.finished());
        window.accept(10500);
        assertEquals(0, calls);
        window.update(10500, 10000);
        assertTrue(window.finished());
    }

    @Test
    void dismissPreventsAcceptance() {
        window.update(550, 50);
        window.dismiss();
        window.update(600, 100);
        window.accept(601);
        assertEquals(0, calls);
    }
}
