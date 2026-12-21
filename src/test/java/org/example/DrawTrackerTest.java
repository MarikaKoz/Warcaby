package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DrawTrackerTest {

    // Na początku nie ma remisu
    @Test
    void testNoDrawAtStart() {
        DrawTracker tracker = new DrawTracker();

        assertFalse(tracker.isDraw());
    }

    // Remis po 15 ruchach damek
    @Test
    void testKingMoveLimit() {
        DrawTracker tracker = new DrawTracker();

        for (int i = 0; i < 14; i++) {
            tracker.record("board" + i, true);
        }

        assertFalse(tracker.isDraw());

        tracker.record("board14", true);

        assertTrue(tracker.isDraw());
    }

    // Zwykły ruch lub bicie zeruje licznik
    @Test
    void testResetCounter() {
        DrawTracker tracker = new DrawTracker();

        for (int i = 0; i < 14; i++) {
            tracker.record("board" + i, true);
        }

        tracker.record("board14", false);
        tracker.record("board15", true);

        assertFalse(tracker.isDraw());
    }

    // Remis po trzykrotnym powtórzeniu planszy
    @Test
    void testRepeatedBoard() {
        DrawTracker tracker = new DrawTracker();

        tracker.record("board1", false);
        tracker.record("board2", false);
        tracker.record("board1", false);

        assertFalse(tracker.isDraw());

        tracker.record("board1", false);

        assertTrue(tracker.isDraw());
    }
}