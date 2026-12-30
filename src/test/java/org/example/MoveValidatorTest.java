package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MoveValidatorTest {

    private Board board;
    private MoveValidator validator;

    @BeforeEach
    void setUp() {
        board = new Board();
        validator = new MoveValidator();
    }

    // Zwykłe ruchy po przekątnej do przodu
    @Test
    void testNormalMoves() {
        board.initialize();

        assertTrue(isValid("A3-B4", Color.WHITE));
        assertTrue(isValid("B6-A5", Color.BLACK));
    }

    // Zakaz cofania zwykłych pionków
    @Test
    void testBackwardMove() {
        placePiece("B4", Color.WHITE);
        placePiece("G5", Color.BLACK);

        assertFalse(isValid("B4-A3", Color.WHITE));
        assertFalse(isValid("G5-H6", Color.BLACK));
    }

    // Bicie do przodu i do tyłu
    @Test
    void testCaptureBothDirections() {
        placePiece("B4", Color.WHITE);
        placePiece("C5", Color.BLACK);
        placePiece("C3", Color.BLACK);

        assertTrue(isValid("B4-D6", Color.WHITE));
        assertTrue(isValid("B4-D2", Color.WHITE));
    }

    // Zakaz skakania nad pustym polem i własnym pionkiem
    @Test
    void testInvalidJump() {
        placePiece("B4", Color.WHITE);

        assertFalse(isValid("B4-D6", Color.WHITE));

        placePiece("C5", Color.WHITE);

        assertFalse(isValid("B4-D6", Color.WHITE));
    }

    // Zakaz wejścia na zajęte pole
    @Test
    void testOccupiedField() {
        placePiece("B4", Color.WHITE);
        placePiece("C5", Color.BLACK);

        assertFalse(isValid("B4-C5", Color.WHITE));

        placePiece("D6", Color.WHITE);

        assertFalse(isValid("B4-D6", Color.WHITE));
    }

    // Ruchy tylko pionkami własnego koloru
    @Test
    void testWrongColor() {
        board.initialize();

        assertFalse(isValid("B6-A5", Color.WHITE));
        assertFalse(isValid("A3-B4", Color.BLACK));
    }

    // Obowiązek wykonania bicia
    @Test
    void testMandatoryCapture() {
        placePiece("A3", Color.WHITE);
        placePiece("E3", Color.WHITE);
        placePiece("B4", Color.BLACK);

        assertTrue(isValid("A3-C5", Color.WHITE));
        assertFalse(isValid("E3-F4", Color.WHITE));
    }

    // Obowiązek zakończenia całej sekwencji bić
    @Test
    void testMultipleCapture() {
        placePiece("A3", Color.WHITE);
        placePiece("B4", Color.BLACK);
        placePiece("D6", Color.BLACK);

        assertFalse(isValid("A3-C5", Color.WHITE));
        assertTrue(isValid("A3-C5-E7", Color.WHITE));
    }

    // Wybór bicia z największą liczbą zbitych pionków
    @Test
    void testMaximumCapture() {
        placePiece("A3", Color.WHITE);
        placePiece("G1", Color.WHITE);

        placePiece("B4", Color.BLACK);
        placePiece("D6", Color.BLACK);
        placePiece("F2", Color.BLACK);

        assertTrue(isValid("A3-C5-E7", Color.WHITE));
        assertFalse(isValid("G1-E3", Color.WHITE));
    }

    // Dopuszczenie równorzędnych ścieżek bicia
    @Test
    void testEqualCaptures() {
        placePiece("A3", Color.WHITE);
        placePiece("G3", Color.WHITE);

        placePiece("B4", Color.BLACK);
        placePiece("F4", Color.BLACK);

        assertTrue(isValid("A3-C5", Color.WHITE));
        assertTrue(isValid("G3-E5", Color.WHITE));
    }

    // Dalekosiężny ruch damki w obu kierunkach
    @Test
    void testKingMove() {
        placeWhiteKing("E5");

        assertTrue(isValid("E5-B8", Color.WHITE));
        assertTrue(isValid("E5-H2", Color.WHITE));
        assertFalse(isValid("E5-E3", Color.WHITE));
    }

    // Bicie damką i wybór pola lądowania
    @Test
    void testKingCapture() {
        placeWhiteKing("C3");
        placePiece("E5", Color.BLACK);

        assertTrue(isValid("C3-F6", Color.WHITE));
        assertTrue(isValid("C3-G7", Color.WHITE));
        assertTrue(isValid("C3-H8", Color.WHITE));

        assertFalse(isValid("C3-E5", Color.WHITE));
        assertFalse(isValid("C3-D4", Color.WHITE));
    }

    // Zakaz przeskoczenia własnego lub dwóch pionków
    @Test
    void testKingBlocked() {
        placeWhiteKing("C3");
        placePiece("D4", Color.WHITE);
        placePiece("E5", Color.BLACK);

        assertFalse(isValid("C3-F6", Color.WHITE));

        placePiece("D4", Color.BLACK);

        assertFalse(isValid("C3-F6", Color.WHITE));
    }

    // Zbite pionki blokują drogę do końca sekwencji
    @Test
    void testCapturedPiecesBlock() {
        placeWhiteKing("C3");
        placePiece("D4", Color.BLACK);
        placePiece("B2", Color.BLACK);

        assertTrue(isValid("C3-E5", Color.WHITE));
        assertTrue(isValid("C3-A1", Color.WHITE));

        assertFalse(isValid("C3-E5-C3", Color.WHITE));
        assertFalse(isValid("C3-E5-A1", Color.WHITE));
    }

    // Brak promocji w trakcie bicia wielokrotnego
    @Test
    void testNoPromotionDuringCapture() {
        placePiece("B6", Color.WHITE);
        placePiece("C7", Color.BLACK);
        placePiece("E7", Color.BLACK);

        assertTrue(isValid("B6-D8-F6", Color.WHITE));
        assertFalse(isValid("B6-D8-G5", Color.WHITE));
    }

    // Sprawdzanie ruchów nie zmienia planszy
    @Test
    void testValidationDoesNotModifyBoard() {
        placePiece("A3", Color.WHITE);
        placePiece("B4", Color.BLACK);
        placePiece("D6", Color.BLACK);

        String before = board.snapshot();

        validator.getLegalMoves(board, Color.WHITE);
        isValid("A3-C5-E7", Color.WHITE);

        assertEquals(before, board.snapshot());
    }

    // Sprawdzenie ruchu zapisanego w notacji
    private boolean isValid(String notation, Color color) {
        return validator.isValid(board, Protocol.parseMove(notation), color);
    }

    // Ustawienie pionka na planszy
    private void placePiece(String notation, Color color) {
        board.getField(Position.fromNotation(notation))
            .setPiece(new Piece(color));
    }

    // Przygotowanie białej damki
    private void placeWhiteKing(String notation) {
        placePiece("A7", Color.WHITE);
        board.applyMove(Protocol.parseMove("A7-B8"));

        Field field = board.getField(Position.fromNotation("B8"));
        Piece king = field.getPiece();

        field.setPiece(null);

        board.getField(Position.fromNotation(notation)).setPiece(king);
    }
}