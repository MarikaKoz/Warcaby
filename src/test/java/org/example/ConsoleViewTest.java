package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleViewTest {

    private ConsoleView view;

    @BeforeEach
    void setUp() {
        view = new ConsoleView();
    }

    @Test
    void powinnoPoprawnieSformatowacPlansze() {
        String pustaPlansza = ".".repeat(64);
        String wynik = view.formatBoard(pustaPlansza);

        assertTrue(wynik.contains("A B C D E F G H"));
        assertTrue(wynik.contains("8 | . . . . . . . . | 8"));
        assertTrue(wynik.contains("1 | . . . . . . . . | 1"));
    }

    @Test
    void powinnoRzucicWyjatekGdySnapshotMaZlaDlugosc() {
        assertThrows(IllegalArgumentException.class, () -> view.formatBoard("W.B."));
        assertThrows(IllegalArgumentException.class, () -> view.formatBoard(null));
    }
}