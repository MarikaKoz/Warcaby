package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GameTest {

    // Sprawdzenie, czy białe rozpoczynają grę
    @Test
    public void testInitialTurn() {
        Game game = new Game();

        assertEquals(Color.WHITE, game.getCurrentTurn());
    }

    // Zmiana tury po poprawnym ruchu
    @Test
    public void testValidMove() {
        Game game = new Game();
        Move move = Protocol.parseMove("A3-B4");

        assertEquals(Game.MoveResult.SUCCESS,
            game.play(Color.WHITE, move));

        assertEquals(Color.BLACK, game.getCurrentTurn());
    }

    // Odrzucenie ruchu poza swoją turą
    @Test
    public void testWrongTurn() {
        Game game = new Game();
        Move move = Protocol.parseMove("B6-C5");

        String before = game.getBoardSnapshot();

        assertEquals(Game.MoveResult.NOT_YOUR_TURN,
            game.play(Color.BLACK, move));

        assertEquals(Color.WHITE, game.getCurrentTurn());
        assertEquals(before, game.getBoardSnapshot());
    }

    // Odrzucenie nielegalnego ruchu
    @Test
    public void testInvalidMove() {
        Game game = new Game();
        Move move = Protocol.parseMove("A3-A4");

        String before = game.getBoardSnapshot();

        assertEquals(Game.MoveResult.INVALID_MOVE,
            game.play(Color.WHITE, move));

        assertEquals(Color.WHITE, game.getCurrentTurn());
        assertEquals(before, game.getBoardSnapshot());
    }

    // Sprawdzenie naprzemiennych tur
    @Test
    public void testAlternatingTurns() {
        Game game = new Game();

        assertEquals(Game.MoveResult.SUCCESS,
            game.play(Color.WHITE, Protocol.parseMove("A3-B4")));

        assertEquals(Color.BLACK, game.getCurrentTurn());

        assertEquals(Game.MoveResult.SUCCESS,
            game.play(Color.BLACK, Protocol.parseMove("B6-C5")));

        assertEquals(Color.WHITE, game.getCurrentTurn());
    }

    // Sprawdzenie aktualizacji planszy po ruchu
    @Test
    public void testBoardUpdate() {
        Game game = new Game();

        assertEquals(Game.MoveResult.SUCCESS,
            game.play(Color.WHITE, Protocol.parseMove("A3-B4")));

        String snapshot = game.getBoardSnapshot();

        assertEquals('.', snapshot.charAt(5 * 8 + 0));
        assertEquals('W', snapshot.charAt(4 * 8 + 1));
    }

    // Sprawdzenie wykonania pojedynczego bicia
    @Test
    public void testCapture() {
        Game game = new Game();

        assertEquals(Game.MoveResult.SUCCESS,
            game.play(Color.WHITE, Protocol.parseMove("A3-B4")));

        assertEquals(Game.MoveResult.SUCCESS,
            game.play(Color.BLACK, Protocol.parseMove("B6-C5")));

        assertEquals(Game.MoveResult.SUCCESS,
            game.play(Color.WHITE, Protocol.parseMove("C3-D4")));

        assertEquals(Game.MoveResult.SUCCESS,
            game.play(Color.BLACK, Protocol.parseMove("D6-E5")));

        assertEquals(Game.MoveResult.SUCCESS,
            game.play(Color.WHITE, Protocol.parseMove("B4-D6")));

        String snapshot = game.getBoardSnapshot();

        assertEquals('.', snapshot.charAt(4 * 8 + 1));
        assertEquals('.', snapshot.charAt(3 * 8 + 2));
        assertEquals('W', snapshot.charAt(2 * 8 + 3));
        assertEquals(Color.BLACK, game.getCurrentTurn());
    }
}