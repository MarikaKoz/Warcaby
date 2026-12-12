package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ProtocolTest {

    // Sprawdzenie odczytu poprawnego ruchu
    @Test
    public void testParseMove() {
        Move move = Protocol.parseMove("A3-B4");

        assertEquals(5, move.getFrom().getRow());
        assertEquals(0, move.getFrom().getColumn());

        assertEquals(4, move.getTo().getRow());
        assertEquals(1, move.getTo().getColumn());
    }

    // Obsługa małych liter i spacji
    @Test
    public void testLowerCaseAndSpaces() {
        Move move = Protocol.parseMove(" a3 - b4 ");

        assertEquals(5, move.getFrom().getRow());
        assertEquals(0, move.getFrom().getColumn());

        assertEquals(4, move.getTo().getRow());
        assertEquals(1, move.getTo().getColumn());
    }

    // Odrzucenie błędnego formatu ruchu
    @Test
    public void testInvalidMoveFormat() {
        assertThrows(IllegalArgumentException.class,
            () -> Protocol.parseMove("A3"));

        assertThrows(IllegalArgumentException.class,
            () -> Protocol.parseMove("A3-B4-C5"));

        assertThrows(IllegalArgumentException.class,
            () -> Protocol.parseMove("A3-B4-"));

        assertThrows(IllegalArgumentException.class,
            () -> Protocol.parseMove("A3-"));

        assertThrows(IllegalArgumentException.class,
            () -> Protocol.parseMove(null));
    }

    // Odrzucenie niepoprawnych współrzędnych
    @Test
    public void testInvalidPosition() {
        assertThrows(IllegalArgumentException.class,
            () -> Protocol.parseMove("A9-B4"));

        assertThrows(IllegalArgumentException.class,
            () -> Protocol.parseMove("A3-X4"));
    }

    // Sprawdzenie formatu wiadomości o stanie gry
    @Test
    public void testFormatState() {
        String snapshot = ".".repeat(64);

        assertEquals("STATE WHITE " + snapshot,
            Protocol.formatState(snapshot, Color.WHITE));

        assertEquals("STATE BLACK " + snapshot,
            Protocol.formatState(snapshot, Color.BLACK));
    }
}