package org.example;

import java.util.Objects;

/*
Rola w architekturze (Model stanu):
Klasa łączy niezmienną pozycję (Position) z aktualnym stanem zajętości
przez pionek (Piece), ukrywając regułę wyznaczania koloru pola przed
pozostałymi warstwami systemu.
*/
public class Field {
    private final Position position;
    private Piece piece;

    //Tworzy puste pole o zadanej pozycji
    public Field(Position position) {
        this.position = Objects.requireNonNull(position, "Pozycja pola nie może być null");
        this.piece = null;
    }

    /*
    Sprawdza, czy pole jest ciemne (czyli grywalne w warcabach).
    ciemne pola spełniają warunek nieparzystej sumy indeksów wiersza i kolumny.
     */
    public boolean isDark() {
        return (position.getRow() + position.getColumn()) % 2 != 0;
    }

    //sprawdzenie czy pole jest puste
    public boolean isEmpty() {
        return piece == null;
    }
    
    //Zwraca pionek znajdujący się aktualnie na tym polu lub null dla pustego pola
    public Piece getPiece() {
        return piece;
    }

    //Ustawia pionek na tym polu lub je opróżnia.
    public void setPiece(Piece piece) {
        this.piece = piece;
    }

    //Zwraca współrzędne pola.
    public Position getPosition() {
        return position;
    }
}