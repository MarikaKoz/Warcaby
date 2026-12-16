package org.example;
public class Protocol {
    
    // Zamiana wiadomości na obiekt ruchu
    public static Move parseMove(String message) {
        if (message == null) {
            throw new IllegalArgumentException("Invalid move format");
        }
        // Sprawdzenie formatu wiadomości
        String[] parts = message.trim().split("-", -1);

        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid move format");
        }
        // Zamiana oznaczeń pól na obiekty Position
        Position from = Position.fromNotation(parts[0]);
        Position to = Position.fromNotation(parts[1]);

        return new Move(from, to);
    }

    // Przygotowanie wiadomości ze stanem gry
    public static String formatState(String snapshot, Color turn) {
        return "STATE " + turn + " " + snapshot;
    }
}