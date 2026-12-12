package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PositionTest {

    @Test
    public void testConstructor() {
        Position position = new Position(5, 0);

        assertEquals(5, position.getRow());
        assertEquals(0, position.getColumn());
    }

    @Test
    public void testValidPosition() {
        assertTrue(new Position(0, 0).isValid());
        assertTrue(new Position(7, 7).isValid());
        assertTrue(new Position(4, 3).isValid());
    }

    @Test
    public void testInvalidPosition() {
        assertFalse(new Position(-1, 0).isValid());
        assertFalse(new Position(8, 0).isValid());
        assertFalse(new Position(0, -1).isValid());
        assertFalse(new Position(0, 8).isValid());
    }

    @Test
    public void testFromNotation() {
        Position position = Position.fromNotation("A3");

        assertEquals(5, position.getRow());
        assertEquals(0, position.getColumn());
    }

    @Test
    public void testCornerPositions() {
        Position first = Position.fromNotation("A8");
        Position last = Position.fromNotation("H1");

        assertEquals(0, first.getRow());
        assertEquals(0, first.getColumn());

        assertEquals(7, last.getRow());
        assertEquals(7, last.getColumn());
    }

    @Test
    public void testLowerCaseAndSpaces() {
        Position position = Position.fromNotation(" b4 ");

        assertEquals(4, position.getRow());
        assertEquals(1, position.getColumn());
    }

    @Test
    public void testInvalidNotation() {
        assertThrows(IllegalArgumentException.class,
            () -> Position.fromNotation("A9"));

        assertThrows(IllegalArgumentException.class,
            () -> Position.fromNotation("X3"));

        assertThrows(IllegalArgumentException.class,
            () -> Position.fromNotation(""));

        assertThrows(IllegalArgumentException.class,
            () -> Position.fromNotation(null));
    }
}