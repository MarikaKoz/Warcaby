package org.example;
import java.util.Objects;

//reprezentuje pionek, 1 iteracja bez damek
public class Piece {
    private final Color color;

    /*
    Tworzy nowy pionek o zadanym kolorze.
    rzuca NullPointerException jeśli kolor jest null
    */
    public Piece(Color color) {
        this.color = Objects.requireNonNull(color, "Kolor pionka nie może być null");
    }

    public Color getColor() {
        return color;
    }

    //zwraca 'W' dla białego pionka, 'B' dla czarnego
    public char toSymbol() {
        return color == Color.WHITE ? 'W' : 'B';
    }
}