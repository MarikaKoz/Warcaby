package org.example;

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