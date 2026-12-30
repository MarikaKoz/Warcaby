package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/*
Weryfikacja inicjalizacji planszy, rozstawienie 24 pionów, wykonywania zwykłych ruchów,
usuwanie zbitych pionów przy biciu oraz generowanie zrzutu stanu (snapshot).
*/
class BoardTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void newBoardShouldBeCompletelyEmpty() {
        String snapshot = board.snapshot();
        assertEquals(64, snapshot.length(), "Snapshot powinien mieć dokładnie 64 znaki");
        assertEquals(".".repeat(64), snapshot, "Nowa plansza przed initialize() powinna być pusta");
    }

    @Test
    void initializeShouldPlace24PiecesOnDarkSquares() {
        board.initialize();
        String snapshot = board.snapshot();

        long whiteCount = snapshot.chars().filter(ch -> ch == 'W').count();
        long blackCount = snapshot.chars().filter(ch -> ch == 'B').count();
        long emptyCount = snapshot.chars().filter(ch -> ch == '.').count();

        assertEquals(12, whiteCount, "Powinno być 12 białych pionów");
        assertEquals(12, blackCount, "Powinno być 12 czarnych pionów");
        assertEquals(40, emptyCount, "Powinno pozostać 40 pustych pól");

        // A8 = (0,0) - jasne pole (powinno być puste), B8 = (0,1) - ciemne pole (czarny pionek)
        assertTrue(board.getField(new Position(0, 0)).isEmpty());
        assertEquals(Color.BLACK, board.getField(new Position(0, 1)).getPiece().getColor());

        // A3 = (5,0) - ciemne pole (biały pionek), B4 = (4,1) - ciemne pole (puste)
        assertEquals(Color.WHITE, board.getField(new Position(5, 0)).getPiece().getColor());
        assertTrue(board.getField(new Position(4, 1)).isEmpty());
    }

    @Test
    void applyMoveShouldMovePieceToTargetField() {
        board.initialize();
        Position from = new Position(5, 0); // A3
        Position to = new Position(4, 1);   // B4

        board.applyMove(new Move(from, to));

        assertTrue(board.getField(from).isEmpty(), "Pole startowe A3 powinno być puste po ruchu");
        assertFalse(board.getField(to).isEmpty(), "Pole docelowe B4 powinno być zajęte");
        assertEquals(Color.WHITE, board.getField(to).getPiece().getColor());
    }

    @Test
    void applyMoveShouldRemoveCapturedPieceOnJump() {
        // Ustawienie własnej sytuacji na pustej planszy: biały na A3 (5,0), czarny na B4 (4,1)
        Position whitePos = new Position(5, 0);
        Position blackPos = new Position(4, 1);
        Position landingPos = new Position(3, 2); // C5

        board.getField(whitePos).setPiece(new Piece(Color.WHITE));
        board.getField(blackPos).setPiece(new Piece(Color.BLACK));

        board.applyMove(new Move(whitePos, landingPos));

        assertTrue(board.getField(whitePos).isEmpty(), "Pole startowe powinno być puste");
        assertTrue(board.getField(blackPos).isEmpty(), "Zbity pionek z pola środkowego powinien zniknąć");
        assertEquals(Color.WHITE, board.getField(landingPos).getPiece().getColor(),
                "Biały pionek powinien stanąć na polu docelowym C5");
    }

    @Test
    void applyMoveShouldThrowExceptionWhenSourceFieldIsEmpty() {
        Position emptyFrom = new Position(4, 1); // B4
        Position to = new Position(3, 2);        // C5

        assertThrows(IllegalStateException.class, () -> board.applyMove(new Move(emptyFrom, to)),
                "Próba wykonania ruchu z pustego pola powinna rzucić IllegalStateException");
    }

    @Test
    void applyMoveShouldHandleLongJumpByKing() {
        Position a1 = Position.fromNotation("A1");
        Position c3 = Position.fromNotation("C3");
        Position f6 = Position.fromNotation("F6");

        Piece whiteKing = new Piece(Color.WHITE);
        whiteKing.promote();
        board.getField(a1).setPiece(whiteKing);
        board.getField(c3).setPiece(new Piece(Color.BLACK));

        board.applyMove(new Move(a1, f6));

        assertTrue(board.getField(a1).isEmpty());
        assertTrue(board.getField(c3).isEmpty());
        Piece moved = board.getField(f6).getPiece();
        assertNotNull(moved);
        assertEquals(Color.WHITE, moved.getColor());
        assertTrue(moved.isKing());
    }

    @Test
    void shouldPromotePieceAtEndOfTurnAndReflectKingsInSnapshot() {
        Position a7 = Position.fromNotation("A7");
        Position b8 = Position.fromNotation("B8");
        Position b2 = Position.fromNotation("B2");
        Position a1 = Position.fromNotation("A1");

        board.getField(a7).setPiece(new Piece(Color.WHITE));
        board.getField(b2).setPiece(new Piece(Color.BLACK));

        board.applyMove(new Move(a7, b8));
        board.applyMove(new Move(b2, a1));

        assertTrue(board.getField(b8).getPiece().isKing());
        assertTrue(board.getField(a1).getPiece().isKing());
        assertEquals(1, board.countPieces(Color.WHITE));
        assertEquals(1, board.countPieces(Color.BLACK));

        String snapshot = board.snapshot();
        assertEquals('w', snapshot.charAt(0 * Board.SIZE + 1)); // B8 = (0,1)
        assertEquals('b', snapshot.charAt(7 * Board.SIZE + 0)); // A1 = (7,0)
    }

}