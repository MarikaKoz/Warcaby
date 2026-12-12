package org.example;

//Reprezentuje kolor gracza oraz bierki w grze.

public enum Color {
    WHITE,
    BLACK;

    public Color opposite() {
        return this == WHITE ? BLACK : WHITE;
    }
}
