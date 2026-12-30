package org.example;

import java.util.List;

public class Game {

    private final Board board;
    private final MoveValidator validator;
    private final DrawTracker drawTracker;

    private Color currentTurn;
    private GameStatus status = GameStatus.IN_PROGRESS;

    public enum MoveResult {
        SUCCESS,
        NOT_YOUR_TURN,
        INVALID_MOVE,
        GAME_OVER
    }

    public enum GameStatus {
        IN_PROGRESS,
        WHITE_WIN,
        BLACK_WIN,
        DRAW
    }

    public Game() {
        this(createBoard(), Color.WHITE);
    }

    // Konstruktor do testów
    Game(Board board, Color currentTurn) {
        this.board = board;
        this.currentTurn = currentTurn;
        validator = new MoveValidator();
        drawTracker = new DrawTracker();

        drawTracker.record(board.snapshot(), false);
    }

    // Utworzenie planszy
    private static Board createBoard() {
        Board board = new Board();
        board.initialize();
        return board;
    }

    // Sprawdzenie i wykonanie ruchu
    public MoveResult play(Color player, Move move) {
        if (status != GameStatus.IN_PROGRESS) {
            return MoveResult.GAME_OVER;
        }

        if (player != currentTurn) {
            return MoveResult.NOT_YOUR_TURN;
        }

        if (!validator.isValid(board, move, player)) {
            return MoveResult.INVALID_MOVE;
        }

        // Zapis stanu przed ruchem
        boolean wasKing = board.getField(move.getFrom()).getPiece().isKing();
        int piecesBefore = board.countPieces(player.opposite());

        board.applyMove(move);

        // Sprawdzenie, czy nastąpiło bicie
        boolean capture = piecesBefore != board.countPieces(player.opposite());

        currentTurn = currentTurn.opposite();

        drawTracker.record(board.snapshot(), wasKing && !capture);

        checkGameEnd(player);

        return MoveResult.SUCCESS;
    }

    // Sprawdzenie końca gry
    private void checkGameEnd(Color player) {
        if (board.countPieces(currentTurn) == 0 || getLegalMoves().isEmpty()) {
            status = winner(player);
        } else if (drawTracker.isDraw()) {
            status = GameStatus.DRAW;
        }
    }

    // Poddanie partii
    public boolean resign(Color player) {
        if (status != GameStatus.IN_PROGRESS || player == null) {
            return false;
        }

        status = winner(player.opposite());
        return true;
    }

    // Ustalenie zwycięzcy
    private GameStatus winner(Color color) {
        return color == Color.WHITE ? GameStatus.WHITE_WIN : GameStatus.BLACK_WIN;
    }

    // Dostępne ruchy gracza
    public List<Move> getLegalMoves() {
        if (status != GameStatus.IN_PROGRESS) {
            return List.of();
        }

        return validator.getLegalMoves(board, currentTurn);
    }

    public Color getCurrentTurn() {
        return currentTurn;
    }

    public String getBoardSnapshot() {
        return board.snapshot();
    }

    public GameStatus getStatus() {
        return status;
    }
}