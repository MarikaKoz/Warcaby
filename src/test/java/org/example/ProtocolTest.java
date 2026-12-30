package org.example;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ProtocolTest {

    // Sprawdzenie odczytu zwykłego ruchu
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

    // Odczyt bicia wielokrotnego
    @Test
    public void testMultipleCapture() {
        Move move = Protocol.parseMove("A3-C5-E7");

        assertEquals(3, move.getPath().size());
        assertEquals(Position.fromNotation("A3"), move.getPath().get(0));
        assertEquals(Position.fromNotation("C5"), move.getPath().get(1));
        assertEquals(Position.fromNotation("E7"), move.getPath().get(2));
    }

    // Odrzucenie błędnego formatu ruchu
    @Test
    public void testInvalidMoveFormat() {
        assertThrows(IllegalArgumentException.class,
            () -> Protocol.parseMove("A3"));

        assertThrows(IllegalArgumentException.class,
            () -> Protocol.parseMove("A3-B4-"));

        assertThrows(IllegalArgumentException.class,
            () -> Protocol.parseMove("A3-"));

        assertThrows(IllegalArgumentException.class,
            () -> Protocol.parseMove("A3--B4"));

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

        assertThrows(IllegalArgumentException.class,
            () -> Protocol.parseMove("A3-C9-E7"));
    }

    // Zamiana ruchu na wiadomość
    @Test
    public void testFormatMove() {
        Move move = Protocol.parseMove("A3-B4");

        assertEquals("A3-B4", Protocol.formatMove(move));
    }

    // Zapis bicia wielokrotnego
    @Test
    public void testFormatMultipleCapture() {
        Move move = Protocol.parseMove("A3-C5-E7");

        assertEquals("A3-C5-E7", Protocol.formatMove(move));
    }

    // Przygotowanie listy legalnych ruchów
    @Test
    public void testFormatMoves() {
        List<Move> moves = List.of(
            Protocol.parseMove("A3-B4"),
            Protocol.parseMove("C3-D4")
        );

        assertEquals("MOVES A3-B4,C3-D4", Protocol.formatMoves(moves));
    }

    // Odczyt listy legalnych ruchów
    @Test
    public void testParseMoves() {
        List<Move> moves = Protocol.parseMoves("A3-B4,C3-D4");

        assertEquals(2, moves.size());
        assertEquals("A3-B4", Protocol.formatMove(moves.get(0)));
        assertEquals("C3-D4", Protocol.formatMove(moves.get(1)));
    }

    // Obsługa pustej listy ruchów
    @Test
    public void testEmptyMoves() {
        assertEquals("MOVES -", Protocol.formatMoves(List.of()));
        assertTrue(Protocol.parseMoves("-").isEmpty());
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