package org.example;
// klasa Game reprezentuje logikę gry w warcaby, zarządza planszą, sprawdza poprawność ruchów i przechowuje informacje o aktualnym graczu
public class Game {

    private final Board board;
    private final MoveValidator validator;
    private Color currentTurn;

    public enum MoveResult {
        SUCCESS,
        NOT_YOUR_TURN,
        INVALID_MOVE
    }

    public Game() {
        board = new Board();
        board.initialize();
        validator = new MoveValidator();
        currentTurn = Color.WHITE;
    }
    // moveresult oddziela logike gry od logiki serwera, zwracając wynik ruchu, który może być sukcesem, błędem związanym z kolejnością ruchów lub niepoprawnym ruchem
    // Sprawdzenie i wykonanie ruchu
    public MoveResult play(Color player, Move move) {
        if (player != currentTurn) {
            return MoveResult.NOT_YOUR_TURN;
        }
        if (!validator.isValid(board, move, player)) {
            return MoveResult.INVALID_MOVE;
        }
        board.applyMove(move);

        currentTurn = currentTurn.opposite();

        return MoveResult.SUCCESS;
    }

    public Color getCurrentTurn() {
        return currentTurn;
    }
    
    public String getBoardSnapshot() {
        return board.snapshot();
    }
}