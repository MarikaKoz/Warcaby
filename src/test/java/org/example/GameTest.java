package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GameTest {

    // Sprawdzenie, czy białe rozpoczynają grę
    @Test
    public void testInitialTurn() {
        Game game = new Game();

        assertEquals(Color.WHITE, game.getCurrentTurn());
        assertEquals(Game.GameStatus.IN_PROGRESS, game.getStatus());
    }

    // Zmiana tury po poprawnym ruchu
    @Test
    public void testValidMove() {
        Game game = new Game();

        assertEquals(Game.MoveResult.SUCCESS,
            game.play(Color.WHITE, Protocol.parseMove("A3-B4")));

        assertEquals(Color.BLACK, game.getCurrentTurn());
    }

    // Odrzucenie ruchu poza swoją turą
    @Test
    public void testWrongTurn() {
        Game game = new Game();
        String before = game.getBoardSnapshot();

        assertEquals(Game.MoveResult.NOT_YOUR_TURN,
            game.play(Color.BLACK, Protocol.parseMove("B6-C5")));

        assertEquals(Color.WHITE, game.getCurrentTurn());
        assertEquals(before, game.getBoardSnapshot());
    }

    // Odrzucenie nielegalnego ruchu
    @Test
    public void testInvalidMove() {
        Game game = new Game();
        String before = game.getBoardSnapshot();

        assertEquals(Game.MoveResult.INVALID_MOVE,
            game.play(Color.WHITE, Protocol.parseMove("A3-A4")));

        assertEquals(Color.WHITE, game.getCurrentTurn());
        assertEquals(before, game.getBoardSnapshot());
    }

    // Sprawdzenie naprzemiennych tur
    @Test
    public void testAlternatingTurns() {
        Game game = new Game();

        play(game, "A3-B4");
        assertEquals(Color.BLACK, game.getCurrentTurn());

        play(game, "B6-C5");
        assertEquals(Color.WHITE, game.getCurrentTurn());
    }

    // Aktualizacja planszy po ruchu
    @Test
    public void testBoardUpdate() {
        Game game = new Game();

        play(game, "A3-B4");

        String snapshot = game.getBoardSnapshot();

        assertEquals('.', snapshot.charAt(5 * 8));
        assertEquals('W', snapshot.charAt(4 * 8 + 1));
    }

    // Wykonanie pojedynczego bicia
    @Test
    public void testCapture() {
        Board board = emptyBoard();

        placePiece(board, "A3", Color.WHITE);
        placePiece(board, "B4", Color.BLACK);
        placePiece(board, "H8", Color.BLACK);

        Game game = new Game(board, Color.WHITE);

        play(game, "A3-C5");

        assertEquals('.', board.snapshot().charAt(4 * 8 + 1));
        assertEquals('W', board.snapshot().charAt(3 * 8 + 2));
        assertEquals(Color.BLACK, game.getCurrentTurn());
    }

    // Wykonanie całej sekwencji bić
    @Test
    public void testMultipleCapture() {
        Board board = emptyBoard();

        placePiece(board, "A3", Color.WHITE);
        placePiece(board, "B4", Color.BLACK);
        placePiece(board, "D6", Color.BLACK);
        placePiece(board, "H8", Color.BLACK);

        Game game = new Game(board, Color.WHITE);
        String before = game.getBoardSnapshot();

        assertEquals(Game.MoveResult.INVALID_MOVE,
            game.play(Color.WHITE, Protocol.parseMove("A3-C5")));

        assertEquals(Color.WHITE, game.getCurrentTurn());
        assertEquals(before, game.getBoardSnapshot());

        play(game, "A3-C5-E7");

        assertEquals('.', board.snapshot().charAt(4 * 8 + 1));
        assertEquals('.', board.snapshot().charAt(2 * 8 + 3));
        assertEquals('W', board.snapshot().charAt(1 * 8 + 4));
        assertEquals(Color.BLACK, game.getCurrentTurn());
    }

    // Zwycięstwo po zbiciu ostatniego pionka
    @Test
    public void testWinAfterCapture() {
        Board board = emptyBoard();

        placePiece(board, "A3", Color.WHITE);
        placePiece(board, "B4", Color.BLACK);

        Game game = new Game(board, Color.WHITE);

        play(game, "A3-C5");

        assertEquals(Game.GameStatus.WHITE_WIN, game.getStatus());
    }

    // Zwycięstwo po zablokowaniu przeciwnika
    @Test
    public void testWinWhenOpponentBlocked() {
        Board board = emptyBoard();

        placePiece(board, "A3", Color.BLACK);
        placePiece(board, "B2", Color.WHITE);
        placePiece(board, "C1", Color.WHITE);
        placePiece(board, "H2", Color.WHITE);

        Game game = new Game(board, Color.WHITE);

        play(game, "H2-G3");

        assertEquals(Game.GameStatus.WHITE_WIN, game.getStatus());
    }

    // Poddanie gry przez białe
    @Test
    public void testWhiteResign() {
        Game game = new Game();

        game.resign(Color.WHITE);

        assertEquals(Game.GameStatus.BLACK_WIN, game.getStatus());
    }

    // Poddanie gry poza swoją turą
    @Test
    public void testBlackResign() {
        Game game = new Game();

        game.resign(Color.BLACK);

        assertEquals(Game.GameStatus.WHITE_WIN, game.getStatus());
    }

    // Odrzucenie ruchu po zakończeniu gry
    @Test
    public void testMoveAfterGameOver() {
        Game game = new Game();
        game.resign(Color.BLACK);

        String before = game.getBoardSnapshot();

        assertEquals(Game.MoveResult.GAME_OVER,
            game.play(Color.WHITE, Protocol.parseMove("A3-B4")));

        assertEquals(before, game.getBoardSnapshot());
    }

    // Brak legalnych ruchów po zakończeniu gry
    @Test
    public void testNoMovesAfterGameOver() {
        Game game = new Game();
        game.resign(Color.WHITE);

        assertTrue(game.getLegalMoves().isEmpty());
    }

    // Remis po trzykrotnym powtórzeniu planszy
    @Test
    public void testRepetitionDraw() {
        Game game = createKingGame();

        for (int i = 0; i < 2; i++) {
            play(game, "B8-C7");
            play(game, "G1-H2");
            play(game, "C7-B8");
            play(game, "H2-G1");
        }

        assertEquals(Game.GameStatus.DRAW, game.getStatus());
    }

    // Remis po 15 ruchach damek bez bicia
    @Test
    public void testKingMovesDraw() {
        Game game = createKingGame();

        String[] moves = {
            "B8-C7", "G1-F2",
            "C7-D6", "F2-G1",
            "D6-E7", "G1-H2",
            "E7-F6", "H2-G1",
            "F6-G7", "G1-H2",
            "G7-H6", "H2-G3",
            "H6-G7", "G3-F2",
            "G7-H6"
        };

        for (int i = 0; i < moves.length; i++) {
            play(game, moves[i]);

            if (i < 14) {
                assertEquals(Game.GameStatus.IN_PROGRESS,
                    game.getStatus());
            }
        }

        assertEquals(Game.GameStatus.DRAW, game.getStatus());
    }

    // Przygotowanie pustej planszy
    private Board emptyBoard() {
        Board board = new Board();
        board.initialize();

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                if ((row + col) % 2 == 1) {
                    board.getField(new Position(row, col)).setPiece(null);
                }
            }
        }

        return board;
    }

    // Ustawienie pionka na wybranym polu
    private void placePiece(Board board, String notation, Color color) {
        board.getField(Position.fromNotation(notation))
            .setPiece(new Piece(color));
    }

    // Przygotowanie gry z dwiema damkami
    private Game createKingGame() {
        Board board = emptyBoard();

        placePiece(board, "A7", Color.WHITE);
        placePiece(board, "H2", Color.BLACK);

        Game game = new Game(board, Color.WHITE);

        play(game, "A7-B8");
        play(game, "H2-G1");

        return game;
    }

    // Wykonanie poprawnego ruchu
    private void play(Game game, String notation) {
        assertEquals(Game.MoveResult.SUCCESS,
            game.play(game.getCurrentTurn(), Protocol.parseMove(notation)),
            notation);
    }
}