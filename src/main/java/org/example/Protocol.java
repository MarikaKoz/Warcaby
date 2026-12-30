package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

public class Protocol {

    // Zamiana wiadomości na obiekt ruchu
    public static Move parseMove(String message) {
        if (message == null) {
            throw new IllegalArgumentException("Invalid move format");
        }

        // Podział wiadomości na kolejne pola ruchu
        String[] parts = message.trim().split("-", -1);

        // Ruch musi zawierać przynajmniej dwa pola
        if (parts.length < 2) {
            throw new IllegalArgumentException("Invalid move format");
        }

        List<Position> path = new ArrayList<>();

        // Zamiana oznaczeń pól na obiekty Position
        for (String part : parts) {
            path.add(Position.fromNotation(part));
        }

        return new Move(path);
    }

    // Zamiana ruchu na wiadomość tekstową
    public static String formatMove(Move move) {
        StringJoiner result = new StringJoiner("-");

        // Połączenie kolejnych pól myślnikami
        for (Position position : move.getPath()) {
            result.add(position.toNotation());
        }

        return result.toString();
    }

    // Przygotowanie wiadomości ze stanem gry
    public static String formatState(String snapshot, Color turn) {
        return "STATE " + turn + " " + snapshot;
    }

    // Przygotowanie listy legalnych ruchów
    public static String formatMoves(List<Move> moves) {
        // Brak dostępnych ruchów
        if (moves.isEmpty()) {
            return "MOVES -";
        }

        StringJoiner result = new StringJoiner(",");

        // Rozdzielenie ruchów przecinkami
        for (Move move : moves) {
            result.add(formatMove(move));
        }

        return "MOVES " + result;
    }

    // Odczyt listy legalnych ruchów
    public static List<Move> parseMoves(String message) {
        if (message == null) {
            throw new IllegalArgumentException("Invalid moves format");
        }

        // Zwrócenie pustej listy
        if (message.trim().equals("-")) {
            return List.of();
        }

        List<Move> moves = new ArrayList<>();

        // Odczyt każdego ruchu z wiadomości
        for (String part : message.split(",", -1)) {
            moves.add(parseMove(part));
        }

        return moves;
    }
}