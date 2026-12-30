package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

public class MoveTest {

    @Test
    public void testConstructor() {
        Position from = new Position(5, 0);
        Position to = new Position(4, 1);

        Move move = new Move(from, to);

        assertSame(from, move.getFrom());
        assertSame(to, move.getTo());
    }
    
    @Test
    void shouldStoreFullStartAndEndPath() {
        Position a3 = Position.fromNotation("A3");
        Position c5 = Position.fromNotation("C5");
        Position e7 = Position.fromNotation("E7");

        Move move = new Move(List.of(a3, c5, e7));

        assertEquals(a3, move.getFrom());
        assertEquals(e7, move.getTo());
        assertEquals(List.of(a3, c5, e7), move.getPath());
        assertEquals("A3-C5-E7", move.toString());
    }
}