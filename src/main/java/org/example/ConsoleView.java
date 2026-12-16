package org.example;

import java.util.Scanner;
/*
Klasa odpowiada wyłącznie za prezentację danych i pobieranie wejścia od użytkownika,
nie zawiera żadnej logiki sieciowej ani reguł gry
 */
public class ConsoleView {
    private static final int BOARD_SIZE = 8;
    private final Scanner scanner = new Scanner(System.in);

    public void displayBoard(String snapshot) {
        System.out.println(formatBoard(snapshot));
    }

public String formatBoard(String snapshot) {
        if (snapshot == null || snapshot.length() != BOARD_SIZE * BOARD_SIZE) {
            throw new IllegalArgumentException("Snapshot musi mieć dokładnie 64 znaki.");
        }

        StringBuilder sb = new StringBuilder();
        sb.append("\n    A B C D E F G H\n");
        sb.append("  +-----------------+\n");

        for (int row = 0; row < BOARD_SIZE; row++) {
            int rankNumber = BOARD_SIZE - row;
            sb.append(rankNumber).append(" | ");

            for (int col = 0; col < BOARD_SIZE; col++) {
                sb.append(snapshot.charAt(row * BOARD_SIZE + col)).append(' ');
            }

            sb.append("| ").append(rankNumber).append('\n');
        }

        sb.append("  +-----------------+\n");
        sb.append("    A B C D E F G H\n");
        return sb.toString();
    }


    public void displayMessage(String message) {
        if (message != null && !message.isBlank()) {
            System.out.println(message);
        }
    }

    public String readMove() {
        if (!scanner.hasNextLine()) {
            return null;
        }
        return normalizeMove(scanner.nextLine());
    }

    public String normalizeMove(String rawInput) {
        return rawInput == null ? null : rawInput.trim().toUpperCase();
    }
}