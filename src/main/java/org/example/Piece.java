package org.example;
import java.util.Objects;

public class Piece {
    private final Color color;
    private boolean king;

public Piece(Color color) {
        this.color = Objects.requireNonNull(color, "Kolor pionka nie może być null.");
        this.king = false;
    }

    public boolean isKing() {
        return king;
    }

    public void promote() {
        this.king = true;
    }

    public Color getColor() {
        return color;
    }

    public char toSymbol() {
        if (color == Color.WHITE) {
            return king ? 'w' : 'W';
        }
        return king ? 'b' : 'B';
    }
}