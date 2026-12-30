package org.example;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

public class GameServer {

    private final int port;
    private final Game game;
    private final Bot bot;

    private ServerSocket serverSocket;
    private ClientHandler white;
    private ClientHandler black;

    private boolean finished = false;

    // Domyślny tryb dla dwóch graczy
    public GameServer(int port) {
        this(port, false);
    }

    // Wybór trybu gry
    public GameServer(int port, boolean botMode) {
        this.port = port;
        this.game = new Game();
        this.bot = botMode ? new Bot() : null;
    }

    // Uruchomienie serwera
    public void start() throws IOException {
        try (ServerSocket listener = new ServerSocket(port)) {
            serverSocket = listener;

            System.out.println("Server started on port " + port);

            addPlayer(listener.accept(), Color.WHITE);

            // Drugi klient tylko w trybie dla dwóch graczy
            if (bot == null) {
                addPlayer(listener.accept(), Color.BLACK);
            }

        } catch (IOException e) {
            synchronized (this) {
                if (!finished) {
                    disconnect(null);
                    throw e;
                }
            }
        }
    }

    // Przypisanie kolorów i rozpoczęcie gry
    private synchronized void addPlayer(Socket socket, Color color)
            throws IOException {

        if (finished) {
            socket.close();
            return;
        }

        ClientHandler client;

        try {
            client = new ClientHandler(socket, color, this);
        } catch (IOException e) {
            socket.close();
            throw e;
        }

        if (color == Color.WHITE) {
            white = client;

            if (bot == null) {
                sendTo(white, "WAIT");
            } else if (sendTo(white, "COLOR WHITE")) {
                sendState();
            }

        } else {
            black = client;

            if (sendTo(white, "COLOR WHITE") && sendTo(black, "COLOR BLACK")) {
                sendState();
            }
        }

        // Uruchomienie wątku klienta
        if (!finished) {
            new Thread(client).start();
        }
    }

    // Obsługa poleceń klienta
    public synchronized void handleMessage(ClientHandler client, String message) {
        if (finished) {
            return;
        }

        // Oczekiwanie na drugiego gracza
        if (bot == null && black == null) {
            sendTo(client, "WAIT");
            return;
        }

        // Obsługa poddania partii
        if ("RESIGN".equalsIgnoreCase(message.trim())) {
            game.resign(client.getColor());
            updateGame();
            return;
        }

        Move move;

        // Odczyt ruchu
        try {
            move = Protocol.parseMove(message);
        } catch (IllegalArgumentException e) {
            sendTo(client, "ERROR Invalid move format");
            return;
        }

        Game.MoveResult result = game.play(client.getColor(), move);

        // Obsługa wyniku ruchu
        switch (result) {
            case SUCCESS:
                updateGame();
                playBot();
                break;

            case NOT_YOUR_TURN:
                sendTo(client, "ERROR Not your turn");
                break;

            case INVALID_MOVE:
                sendTo(client, "ERROR Invalid move");
                break;

            case GAME_OVER:
                sendTo(client, "ERROR Game over");
                break;
        }
    }

    // Wykonanie ruchu przez bota
    private void playBot() {
        if (finished || bot == null || game.getCurrentTurn() != Color.BLACK) {
            return;
        }

        Move move = bot.chooseMove(game.getLegalMoves()).orElse(null);

        if (move != null && game.play(Color.BLACK, move) == Game.MoveResult.SUCCESS) {
            updateGame();
        }
    }

    // Aktualizacja stanu i sprawdzenie wyniku
    private void updateGame() {
        sendState();

        if (!finished && game.getStatus() != Game.GameStatus.IN_PROGRESS) {
            broadcast("END " + game.getStatus());
            disconnect(null);
        }
    }

    // Przygotowanie stanu planszy i legalnych ruchów
    private void sendState() {
        if (finished) {
            return;
        }

        Color turn = game.getCurrentTurn();
        String state = Protocol.formatState(game.getBoardSnapshot(), turn);
        List<Move> moves = game.getLegalMoves();

        sendStateTo(white, state, turn, moves);

        if (!finished && black != null) {
            sendStateTo(black, state, turn, moves);
        }
    }

    // Wysłanie ruchów tylko do gracza mającego turę
    private void sendStateTo(ClientHandler client, String state, Color turn, List<Move> moves) {
        if (sendTo(client, state)) {
            List<Move> legalMoves = client.getColor() == turn ? moves : List.of();

            sendTo(client, Protocol.formatMoves(legalMoves));
        }
    }

    // Wysłanie wiadomości do klienta
    private boolean sendTo(ClientHandler client, String message) {
        if (finished || client == null) {
            return false;
        }

        if (!client.send(message)) {
            disconnect(client);
            return false;
        }

        return true;
    }

    // Wysłanie wiadomości do połączonych graczy
    public synchronized void broadcast(String message) {
        if (!finished && white != null) {
            if (sendTo(white, message) && black != null) {
                sendTo(black, message);
            }
        }
    }

    // Zakończenie sesji
    public synchronized void disconnect(ClientHandler client) {
        if (finished) {
            return;
        }

        finished = true;

        // Zamknięcie połączenia białych
        if (white != null) {
            if (client != null && white != client) {
                white.send("ERROR Opponent disconnected");
            }
            white.close();
        }

        // Zamknięcie połączenia czarnych
        if (black != null) {
            if (client != null && black != client) {
                black.send("ERROR Opponent disconnected");
            }
            black.close();
        }

        // Zamknięcie gniazda serwera
        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.out.println("Error closing server");
        }

        System.out.println("Game session ended");
    }

    // Uruchomienie wybranego trybu gry
    public static void main(String[] args) throws IOException {
        boolean botMode = args.length > 0 && args[0].equalsIgnoreCase("bot");

        GameServer server = new GameServer(12345, botMode);
        server.start();
    }
}