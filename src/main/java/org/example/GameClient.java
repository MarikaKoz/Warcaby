package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/*
Klient sieciowy gry w warcaby komunikujący się z serwerem przez gniazdo TCP.

Asynchroniczny klient sieciowy:
Odbieranie komunikatów z serwera odbywa się w dedykowanym wątku w tle
(receiveMessages()), podczas gdy główny wątek aplikacji odczytuje
ruchy użytkownika z konsoli i wysyła je do serwera (sendMove(String)).
Dzięki temu stan planszy i komunikaty pojawiają się natychmiast, bez blokowania wejścia.
Klasa pośredniczy między warstwą transportową (TCP, UTF-8) a widokiem (ConsoleView),
parsując komunikaty protokołu (STATE, COLOR, WAIT, ERROR)
 */
public class GameClient {
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 12345;

    private final String host;
    private final int port;
    private final ConsoleView view;

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private volatile boolean running;

    /*
    Tworzy nowego klienta gry łączącego się z podanym adresem serwera i korzystającego
    z przekazanego widoku.
     */
    public GameClient(String host, int port, ConsoleView view) {
        this.host = Objects.requireNonNull(host, "Host nie może być null");
        this.port = port;
        this.view = Objects.requireNonNull(view, "Widok nie może być null");
    }

    /*
    Nawiązuje połączenie TCP z serwerem, inicjalizuje strumienie UTF-8
    oraz uruchamia wątek odbierający wiadomości z serwera.
    */
    public void connect() throws IOException {
        this.socket = new Socket(host, port);
        this.out = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        this.in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.running = true;

        view.displayMessage("Połączono z serwerem " + host + ":" + port);

        Thread receiverThread = new Thread(this::receiveMessages, "ServerListenerThread");
        receiverThread.setDaemon(true); // wątek zakończy się po zamknięciu głównego wątku aplikacji
        receiverThread.start();
    }

    // Wysyła pojedynczą linię z ruchem gracza (np. "A3-B4") do serwera.
    public void sendMove(String move) {
        if (out != null && running && move != null && !move.isBlank()) {
            out.println(move);
        }
    }

    /*
    Pętla odbierająca wiadomości z serwera linia po linii i przekazująca je
    do odpowiednich metod widoku
    */
    public void receiveMessages() {
        try {
            String line;
            while (running && (line = in.readLine()) != null) {
                handleServerMessage(line);
            }
        } catch (IOException e) {
            if (running) {
                view.displayMessage("Utracono połączenie z serwerem: " + e.getMessage());
            }
        } finally {
            close();
        }
    }

    private void handleServerMessage(String message) {
        if (message.startsWith("STATE ")) {
            String[] parts = message.split(" ", 3);
            if (parts.length == 3) {
                String currentTurn = parts[1];
                String snapshot = parts[2];
                view.displayBoard(snapshot);
                view.displayMessage("Aktualna tura: " + currentTurn + " (wpisz ruch, np. A3-B4):");
            } else {
                view.displayMessage("Odebrano niekompletny stan gry: " + message);
            }
        } else if (message.startsWith("COLOR ")) {
            String assignedColor = message.substring("COLOR ".length()).trim();
            view.displayMessage("Twój kolor pionków: " + assignedColor);
        } else if ("WAIT".equals(message)) {
            view.displayMessage("Oczekiwanie na dołączenie drugiego gracza...");
        } else if (message.startsWith("ERROR ")) {
            String errorDetail = message.substring("ERROR ".length()).trim();
            view.displayMessage("Błąd: " + errorDetail);
        } else {
            view.displayMessage(message);
        }
    }

    //Bezpiecznie zamyka połączenie sieciowe i powiązane strumienie.    
    public void close() {
        if (!running) {
            return;
        }
        running = false;
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {
            // Ignorujemy wyjątek przy zamykaniu gniazda
        }
        view.displayMessage("Rozłączono z serwerem.");
    }

    //Opcjonalne argumenty wiersza poleceń: args[0] – host, args[1] – port
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : DEFAULT_HOST;
        int port = DEFAULT_PORT;
        if (args.length > 1) {
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.err.println("Niepoprawny numer portu, używam domyślnego: " + DEFAULT_PORT);
            }
        }

        ConsoleView consoleView = new ConsoleView();
        GameClient client = new GameClient(host, port, consoleView);

        try {
            client.connect();
            while (client.running) {
                String input = consoleView.readMove();
                if (input == null || "EXIT".equals(input) || "QUIT".equals(input)) {
                    break;
                }
                client.sendMove(input);
            }
        } catch (IOException e) {
            consoleView.displayMessage("Nie udało się połączyć z serwerem: " + e.getMessage());
        } finally {
            client.close();
        }
    }
}