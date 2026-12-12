package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

//Weryfikacja reguł Iteracji 1: ruchy do przodu, bicie pojedyncze w obu kierunkach

class MoveValidatorTest {

    private Board board;
    private MoveValidator validator;

    @BeforeEach
    void setUp() {
        board = new Board();
        validator = new MoveValidator();
    }

    @Test
    void TestRuchowPoPrzekatnych() {
        board.initialize();

        // Biały pionek: A3 (5,0) -> B4 (4,1)
        Move whiteMove = new Move(new Position(5, 0), new Position(4, 1));
        assertTrue(validator.isValid(board, whiteMove, Color.WHITE),
                "Biały pionek powinien móc ruszyć się o jedno pole po przekątnej do przodu");

        // Czarny pionek: B6 (2,1) -> A5 (3,0)
        Move blackMove = new Move(new Position(2, 1), new Position(3, 0));
        assertTrue(validator.isValid(board, blackMove, Color.BLACK),
                "Czarny pionek powinien móc ruszyć się o jedno pole po przekątnej do przodu");
    }

    @Test
    void zapobieganieRuchomDoTylu() {
        Position whitePos = new Position(4, 1); // B4 (ciemne pole)
        Position backwardTarget = new Position(5, 0); // A3 (ciemne pole)
        board.getField(whitePos).setPiece(new Piece(Color.WHITE));

        Move backwardMove = new Move(whitePos, backwardTarget);
        assertFalse(validator.isValid(board, backwardMove, Color.WHITE),
                "Zwykły ruch bez bicia do tyłu powinien być niedozwolony");
    }

    @Test
    void BicieDoPrzoduITylu() {
        // Biały na B4 (4,1), czarne na C5 (3,2) [przód] oraz C3 (5,2) [tył]
        Position whitePos = new Position(4, 1);
        board.getField(whitePos).setPiece(new Piece(Color.WHITE));
        board.getField(new Position(3, 2)).setPiece(new Piece(Color.BLACK));
        board.getField(new Position(5, 2)).setPiece(new Piece(Color.BLACK));

        // Bicie do przodu: B4 (4,1) -> D6 (2,3)
        Move forwardCapture = new Move(whitePos, new Position(2, 3));
        assertTrue(validator.isValid(board, forwardCapture, Color.WHITE),
                "Bicie pojedyncze do przodu powinno być dozwolone");

        // Bicie do tyłu: B4 (4,1) -> D2 (6,3)
        Move backwardCapture = new Move(whitePos, new Position(6, 3));
        assertTrue(validator.isValid(board, backwardCapture, Color.WHITE),
                "Bicie pojedyncze do tyłu powinno być dozwolone");
    }

    @Test
    void ZabronioneSkoki() {
        Position whitePos = new Position(4, 1); // B4
        board.getField(whitePos).setPiece(new Piece(Color.WHITE));

        // Próba skoku nad pustym polem C5 (3,2) na D6 (2,3)
        assertFalse(validator.isValid(board, new Move(whitePos, new Position(2, 3)), Color.WHITE),
                "Skok o 2 pola nad pustym polem jest nielegalny");

        // Próba przeskoczenia własnego pionka na C5 (3,2)
        board.getField(new Position(3, 2)).setPiece(new Piece(Color.WHITE));
        assertFalse(validator.isValid(board, new Move(whitePos, new Position(2, 3)), Color.WHITE),
                "Przeskoczenie własnego pionka jest nielegalne");
    }

    @Test
    void NieMozeWejscNaZajetePole() {
        Position whitePos = new Position(4, 1); // B4
        Position occupiedTarget = new Position(3, 2); // C5
        board.getField(whitePos).setPiece(new Piece(Color.WHITE));
        board.getField(occupiedTarget).setPiece(new Piece(Color.BLACK));

        assertFalse(validator.isValid(board, new Move(whitePos, occupiedTarget), Color.WHITE),
                "Wejście na zajęte pole bez przeskoku jest nielegalne");
    }

    @Test
    void RuchyTylkoDlaSwojegoKoloru() {
        board.initialize();
        Move blackPieceMove = new Move(new Position(2, 1), new Position(3, 0));

        assertFalse(validator.isValid(board, blackPieceMove, Color.WHITE),
                "Biały gracz nie może wykonać ruchu czarnym pionkiem");
    }

}