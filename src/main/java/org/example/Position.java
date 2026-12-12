package org.example;
import java.util.Locale;

public class Position {

    private final int row;
    private final int column;

    public Position(int row, int column) {
        this.row = row;
        this.column = column;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    // Sprawdzenie granic planszy
    public boolean isValid() {
        return row >= 0 && row < 8
            && column >= 0 && column < 8;
    }

    // Zamiana oznaczenia pola na indeksy tablicy
    public static Position fromNotation(String notation) {
        if (notation == null) {
            throw new IllegalArgumentException("Invalid position");
        }

        notation = notation.trim().toUpperCase(Locale.ROOT);

        // Sprawdzenie formatu pola
        if (!notation.matches("[A-H][1-8]")) {
            throw new IllegalArgumentException("Invalid position");
        }

        // Przeliczenie współrzędnych na indeksy 0-7
        int column = notation.charAt(0) - 'A';
        int number = notation.charAt(1) - '0';
        int row = 8 - number;

        return new Position(row, column);
    }
}