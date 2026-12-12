package org.example;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/*
Klasa odpowiada wyłącznie za prezentację danych i pobieranie wejścia od użytkownika,
nie zawiera żadnej logiki sieciowej ani reguł gry
 */
public class ConsoleView {
    private static final int BOARD_SIZE = 8;
    private final Scanner scanner;
    private final PrintStream out;

    public ConsoleView() {
        this(System.in, System.out);
    }


    public ConsoleView(InputStream in, PrintStream out) {
        this.scanner = new Scanner(in, StandardCharsets.UTF_8);
        this.out = out;
    }

    /*
    Wyświetlanie aktualnego stanu planszy na podstawie 64-znakowego snapshotu tworzonego w Board,
    dodanie oznaczenia wierszy (8–1) oraz kolumn (A–H)
     */
    public void displayBoard(String snapshot) {
        if (snapshot == null || snapshot.length() != BOARD_SIZE * BOARD_SIZE) {
            throw new IllegalArgumentException(
                    "Niepoprawny format snapshotu planszy. Oczekiwano 64 znaków.");
        }

        out.println();
        out.println("    A B C D E F G H");
        out.println("  +-----------------+");

        for (int row = 0; row < BOARD_SIZE; row++) {
            int rankNumber = BOARD_SIZE - row;
            out.print(rankNumber + " | ");

            for (int col = 0; col < BOARD_SIZE; col++) {
                char cell = snapshot.charAt(row * BOARD_SIZE + col);
                out.print(cell + " ");
            }

            out.println("| " + rankNumber);
        }

        out.println("  +-----------------+");
        out.println("    A B C D E F G H");
        out.println();
    }

    public void displayMessage(String message) {
        if (message != null && !message.isBlank()) {
            out.println(message);
        }
    }

    public String readMove() {
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim().toUpperCase();
    }
}