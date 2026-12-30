package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MoveValidator {

    private final MoveStrategy strategy;

    // Domyślna strategia
    public MoveValidator() {
        this(new ClassicMoveStrategy());
    }

    // Wybór strategii
    public MoveValidator(MoveStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy);
    }

    // Sprawdzenie poprawności ruchu
    public boolean isValid(Board board, Move move, Color color) {
        return move != null && getLegalMoves(board, color).contains(move);
    }

    // Lista legalnych ruchów
    public List<Move> getLegalMoves(Board board, Color color) {
        if (board == null || color == null) {
            return List.of();
        }

        return strategy.getLegalMoves(board, color);
    }

    // Interfejs strategii
    public interface MoveStrategy {
        List<Move> getLegalMoves(Board board, Color color);
    }

    // Strategia klasycznych warcabów
    private static class ClassicMoveStrategy implements MoveStrategy {

        private final CaptureSearch captureSearch = new CaptureSearch();
        private static final int[] DIRECTIONS = {-1, 1};

        @Override
        public List<Move> getLegalMoves(Board board, Color color) {
            List<Move> normalMoves = new ArrayList<>();
            List<Move> captures = new ArrayList<>();
            int maxCaptures = 0;

            // Sprawdzenie wszystkich pionków gracza
            for (int row = 0; row < 8; row++) {
                for (int col = 0; col < 8; col++) {
                    Position from = new Position(row, col);
                    Field field = board.getField(from);
                    Piece piece = field.getPiece();

                    if (!field.isDark() || piece == null || piece.getColor() != color) {
                        continue;
                    }

                    // Wybór najdłuższych sekwencji bić
                    for (Move move : captureSearch.findCaptures(board, from)) {
                        int count = move.getPath().size() - 1;

                        if (count > maxCaptures) {
                            captures.clear();
                            maxCaptures = count;
                        }

                        if (count == maxCaptures) {
                            captures.add(move);
                        }
                    }

                    addNormalMoves(board, from, piece, normalMoves);
                }
            }

            // Bicie jest obowiązkowe
            return captures.isEmpty() ? normalMoves : captures;
        }

        // Generowanie ruchów bez bicia
        private void addNormalMoves(Board board, Position from, Piece piece, List<Move> moves) {
            int forward = piece.getColor() == Color.WHITE ? -1 : 1;
            int maxDistance = piece.isKing() ? 7 : 1;

            for (int rowDir : DIRECTIONS) {
                if (!piece.isKing() && rowDir != forward) {
                    continue;
                }

                for (int colDir : DIRECTIONS) {
                    for (int distance = 1; distance <= maxDistance; distance++) {
                        Position to = new Position(
                            from.getRow() + rowDir * distance,
                            from.getColumn() + colDir * distance
                        );

                        // Koniec ruchu przy przeszkodzie lub brzegu
                        if (!to.isValid() || !board.getField(to).isEmpty()) {
                            break;
                        }

                        moves.add(new Move(from, to));
                    }
                }
            }
        }
    }
}