package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MoveTest {

    @Test
    public void testConstructor() {
        Position from = new Position(5, 0);
        Position to = new Position(4, 1);

        Move move = new Move(from, to);

        assertSame(from, move.getFrom());
        assertSame(to, move.getTo());
    }
}