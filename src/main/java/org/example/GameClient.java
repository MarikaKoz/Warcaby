package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.swing.SwingUtilities;

// Komunikacja pomiędzy serwerem a GUI
public class GameClient {

    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 12345;

    private final String host;
    private final int port;
    private final GuiView view;

    private final ExecutorService sender = Executors.newSingleThreadExecutor();

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    private volatile boolean running;
    private volatile boolean terminalMessage;
    private boolean closed;

    private String snapshot;
    private Color turn;
    private List<Move> moves = List.of();

    // Utworzenie klienta i widoku
    public GameClient(String host, int port) {
        this.host = host;
        this.port = port;

        this.view = new GuiView(
            move -> sendMove(Protocol.formatMove(move)),
            () -> sendMove("RESIGN")
        );

        view.disableInput();
    }

    // Nawiązanie połączenia z serwerem
    public void connect() throws IOException {
        socket = new Socket(host, port);

        out = new PrintWriter(
            new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

        in = new BufferedReader(
            new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

        running = true;

        displayMessage("Połączono z serwerem " + host + ":" + port);

        // Osobny wątek odbierający wiadomości
        Thread receiverThread = new Thread(this::receiveMessages, "ServerListenerThread");
        receiverThread.setDaemon(true);
        receiverThread.start();
    }

    // Wysyłanie poleceń bez blokowania GUI
    public synchronized void sendMove(String message) {
        if (out != null && running && message != null && !message.isBlank()) {
            sender.execute(() -> {
                if (running) {
                    out.println(message);

                    if (out.checkError()) {
                        close();
                    }
                }
            });
        }
    }

    // Odbieranie wiadomości z serwera
    public void receiveMessages() {
        try {
            String line;

            while (running && (line = in.readLine()) != null) {
                handleServerMessage(line);
            }

        } catch (IOException e) {
            if (running && !terminalMessage) {
                terminalMessage = true;
                displayMessage("Utracono połączenie z serwerem.");
            }
        } finally {
            close();
        }
    }

    // Obsługa komunikatów serwera
    private void handleServerMessage(String message) {

        if (message.startsWith("STATE ")) {
            String[] parts = message.split(" ", 3);

            // Zapis planszy i aktualnej tury
            if (parts.length == 3) {
                turn = Color.valueOf(parts[1]);
                snapshot = parts[2];
            }

        } else if (message.startsWith("MOVES ")) {
            // Odczyt legalnych ruchów
            moves = Protocol.parseMoves(message.substring("MOVES ".length()));
            updateView();

        } else if (message.startsWith("COLOR ")) {
            // Przypisanie koloru gracza
            Color color = Color.valueOf(message.substring("COLOR ".length()));
            SwingUtilities.invokeLater(() -> view.setColor(color));

        } else if ("WAIT".equals(message)) {
            displayMessage("Oczekiwanie na drugiego gracza...");

        } else if (message.startsWith("END ")) {
            // Wyświetlenie końcowego wyniku
            Game.GameStatus status = Game.GameStatus.valueOf(
                message.substring("END ".length()));

            terminalMessage = true;

            SwingUtilities.invokeLater(() -> view.finish(status));

            close();

        } else if (message.startsWith("ERROR ")) {
            String error = message.substring("ERROR ".length());

            // Obsługa rozłączenia przeciwnika
            if ("Opponent disconnected".equals(error)) {
                terminalMessage = true;
                displayMessage("Przeciwnik się rozłączył.");
                close();
            } else {
                updateView();
                displayMessage("Błąd: " + error);
            }

        } else {
            displayMessage(message);
        }
    }

    // Aktualizacja planszy i dostępnych ruchów
    private void updateView() {
        if (snapshot != null && turn != null) {
            String boardState = snapshot;
            Color currentTurn = turn;
            List<Move> legalMoves = List.copyOf(moves);

            SwingUtilities.invokeLater(() ->
                view.updateState(boardState, currentTurn, legalMoves));
        }
    }

    // Wyświetlanie komunikatów w GUI
    private void displayMessage(String message) {
        SwingUtilities.invokeLater(() -> view.displayMessage(message));
    }

    // Zamknięcie połączenia
    public synchronized void close() {
        if (closed) {
            return;
        }

        closed = true;
        running = false;
        sender.shutdownNow();

        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {
            // Pominięcie błędu zamykania
        }

        SwingUtilities.invokeLater(view::disableInput);

        // Zachowanie końcowego wyniku gry
        if (!terminalMessage) {
            displayMessage("Rozłączono z serwerem.");
        }
    }

    // Uruchomienie klienta
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : DEFAULT_HOST;
        int port = DEFAULT_PORT;

        if (args.length > 1) {
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.err.println("Niepoprawny port.");
            }
        }

        int serverPort = port;

        // Utworzenie GUI w wątku Swing
        SwingUtilities.invokeLater(() -> {
            GameClient client = new GameClient(host, serverPort);

            // Połączenie z serwerem w tle
            new Thread(() -> {
                try {
                    client.connect();
                } catch (IOException e) {
                    client.close();
                    client.displayMessage("Nie udało się połączyć z serwerem.");
                }
            }).start();
        });
    }
}