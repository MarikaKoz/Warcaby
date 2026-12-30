package org.example;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/*
Rekurencyjnie wyszukuje wszystkie pełne sekwencje bić pojedynczego pionka lub damki.
*/
public class CaptureSearch {
    private static final int[][] DIRECTIONS = {
            {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };

    /*
    Zwraca wszystkie pełne sekwencje bić dla pionka stojącego na polu
    lub pustą listę, jeśli bicia nie są możliwe
     */
    public List<Move> findCaptures(Board board, Position from) {
        if (board == null || from == null || !from.isValid() || board.getField(from).isEmpty()) {
            return List.of();
        }

        Piece piece = board.getField(from).getPiece();
        Color enemy = piece.getColor().opposite();

        List<Move> results = new ArrayList<>();
        List<Position> path = new ArrayList<>(List.of(from));
        Set<Position> captured = new HashSet<>();

        search(board, piece.isKing(), from, from, enemy, path, captured, results);
        return List.copyOf(results);
    }

    private void search(Board board, boolean isKing, Position start, Position current,
                        Color enemy, List<Position> path, Set<Position> captured,
                        List<Move> results) {
        boolean foundNext = false;

        for (int[] dir : DIRECTIONS) {
            int r = current.getRow() + dir[0];
            int c = current.getColumn() + dir[1];

            // Damka przesuwa się po pustych polach do pierwszego zajętego, pionek sprawdza od razu sąsiada
            if (isKing) {
                while (isEmpty(board, start, r, c)) {
                    r += dir[0];
                    c += dir[1];
                }
            }

            Position mid = new Position(r, c);
            if (!isEnemy(board, start, mid, enemy, captured)) {
                continue;
            }

            // Pionek sprawdza tylko jedno pole za przeciwnikiem; damka wszystkie wolne pola dalej
            int lr = r + dir[0];
            int lc = c + dir[1];
            while (isEmpty(board, start, lr, lc)) {
                Position landing = new Position(lr, lc);
                foundNext = true;
                path.add(landing);
                captured.add(mid);

                search(board, isKing, start, landing, enemy, path, captured, results);

                path.remove(path.size() - 1);
                captured.remove(mid);

                if (!isKing) {
                    break;
                }
                lr += dir[0];
                lc += dir[1];
            }
        }

        if (!foundNext && !captured.isEmpty()) {
            results.add(new Move(path));
        }
    }

    private boolean isEmpty(Board board, Position start, int row, int col) {
        Position pos = new Position(row, col);
        return pos.isValid() && (pos.equals(start) || board.getField(pos).isEmpty());
    }

    private boolean isEnemy(Board board, Position start, Position pos,
                            Color enemy, Set<Position> captured) {
        if (!pos.isValid() || pos.equals(start) || captured.contains(pos)) {
            return false;
        }
        Field field = board.getField(pos);
        return !field.isEmpty() && field.getPiece().getColor() == enemy;
    }
}