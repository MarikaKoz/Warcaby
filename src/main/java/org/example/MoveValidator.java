package org.example;

import java.util.Objects;

public class MoveValidator {

    private final MoveStrategy strategy;

    // Domyślna strategia
    public MoveValidator() {
        this(new BasicMoveStrategy());
    }

    // Wybór strategii
    public MoveValidator(MoveStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy);
    }

    // Sprawdzenie poprawności ruchu
    public boolean isValid(Board board, Move move, Color color) {
        return board != null && move != null && color != null && validPositions(move) && validFields(board, move, color) && strategy.isValid(board, move, color);
    }

    // Sprawdzenie współrzędnych
    private boolean validPositions(Move move) {
        Position from = move.getFrom();
        Position to = move.getTo();

        return from != null && to != null && from.isValid() && to.isValid();
    }

    // Sprawdzenie pól i koloru pionka
    private boolean validFields(Board board, Move move, Color color) {
        Field source = board.getField(move.getFrom());
        Field target = board.getField(move.getTo());
        Piece piece = source.getPiece();

        return source.isDark() && target.isDark() && target.isEmpty() && piece != null && piece.getColor() == color;
    }

    // Interfejs strategii
    public interface MoveStrategy {
        boolean isValid(Board board, Move move, Color color);
    }

    // Strategia obecnego wariantu warcabów
    private static class BasicMoveStrategy implements MoveStrategy {

        @Override
        public boolean isValid(Board board, Move move, Color color) {
            Position from = move.getFrom();
            Position to = move.getTo();

            int rowDiff = to.getRow() - from.getRow();
            int colDiff = to.getColumn() - from.getColumn();

            return normalMove(rowDiff, colDiff, color) || captureMove(board, from, to, rowDiff, colDiff, color);
        }

        // Zwykły ruch o jedno pole po przekątnej do przodu
        private boolean normalMove(int rowDiff, int colDiff, Color color) {
            return Math.abs(colDiff) == 1 && ((color == Color.WHITE && rowDiff == -1) || (color == Color.BLACK && rowDiff == 1));
        }

        // Pojedyncze bicie o dwa pola w obu kierunkach
        private boolean captureMove(Board board, Position from, Position to, int rowDiff, int colDiff, Color color) {
            return Math.abs(rowDiff) == 2 && Math.abs(colDiff) == 2 && hasOpponent(board, from, to, color);
        }

        // Sprawdzenie, czy pomiędzy polami znajduje się pionek przeciwnika
        private boolean hasOpponent(Board board, Position from, Position to, Color color) {
            int midRow = (from.getRow() + to.getRow()) / 2;
            int midCol = (from.getColumn() + to.getColumn()) / 2;

            Field midField = board.getField(new Position(midRow, midCol));
            Piece jumpedPiece = midField.getPiece();

            return jumpedPiece != null && jumpedPiece.getColor() == color.opposite();
        }
    }
}