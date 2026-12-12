package org.example;

public class MoveValidator {

    /*
    Sprawdza, czy zadany ruch wykonany przez gracza o podanym kolorze jest poprawny
    na aktualnej planszy, nie modyfikuje stanu planszy.
    */
    public boolean isValid(Board board, Move move, Color color) {
        if (board == null || move == null || color == null) {
            return false;
        }

        Position from = move.getFrom();
        Position to = move.getTo();

        if (from == null || to == null || !from.isValid() || !to.isValid()) {
            return false;
        }

        Field sourceField = board.getField(from);
        Field targetField = board.getField(to);

        // Oba pola muszą być ciemne, a pole docelowe musi być puste
        if (!sourceField.isDark() || !targetField.isDark() || !targetField.isEmpty()) {
            return false;
        }

        // na polu startowym musi stać pionek należący do gracza wykonującego ruch
        Piece piece = sourceField.getPiece();
        if (piece == null || piece.getColor() != color) {
            return false;
        }

        int rowDiff = to.getRow() - from.getRow();
        int colDiff = to.getColumn() - from.getColumn();

        // Zwykły ruch o 1 pole po przekątnej do przodu
        if (Math.abs(rowDiff) == 1 && Math.abs(colDiff) == 1) {
            int expectedRowDirection = (color == Color.WHITE) ? -1 : 1;
            return rowDiff == expectedRowDirection;
        }

        // bicie pojedyncze o 2 pola po przekątnej (do przodu lub do tyłu)
        if (Math.abs(rowDiff) == 2 && Math.abs(colDiff) == 2) {
            int midRow = (from.getRow() + to.getRow()) / 2;
            int midCol = (from.getColumn() + to.getColumn()) / 2;
            Field midField = board.getField(new Position(midRow, midCol));

            Piece jumpedPiece = midField.getPiece();
            return jumpedPiece != null && jumpedPiece.getColor() == color.opposite();
        }

        return false;
    }
}