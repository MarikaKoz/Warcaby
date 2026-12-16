package org.example;

public class Move {

    private final Position from;
    private final Position to;
    // Konstruktor klasy Move, inicjalizuje pola from i to, które reprezentują pozycje początkową i końcową ruchu
    public Move(Position from, Position to) {
        this.from = from;
        this.to = to;
    }

    public Position getFrom() {
        return from;
    }

    public Position getTo() {
        return to;
    }
}