package org.example;
import java.util.Locale;
// Klasa Position reprezentuje pozycję na planszy do gry w warcaby, określoną przez wiersz i kolumnę
//Przechowuje informacje o wierszu i kolumnie pozycji oraz zapewnia metody do sprawdzania poprawności pozycji i konwersji oznaczeń pól na indeksy tablicy
public class Position {

    private final int row;
    private final int column;
    // Konstruktor klasy Position, inicjalizuje pola row i column, które określają wiersz i kolumnę pozycji na planszy
    public Position(int row, int column) {
        this.row = row;
        this.column = column;
    }
    // Metody getRow() i getColumn() zwracają odpowiednio wiersz i kolumnę pozycji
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
        int column = notation.charAt(0) - 'A'; // Odjęcie wartości ASCII litery 'A' od pierwszego znaku oznaczenia pola, aby uzyskać indeks kolumny (0-7)
        int number = notation.charAt(1) - '0';
        int row = 8 - number;

        return new Position(row, column);
    }
}