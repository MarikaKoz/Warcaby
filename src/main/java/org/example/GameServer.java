package org.example;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class GameServer {

    private final int port;
    private final Game game;

    private ServerSocket serverSocket;
    private ClientHandler white;
    private ClientHandler black;

    private boolean finished = false;

    public GameServer(int port) {
        this.port = port;
        this.game = new Game();
    }

    // Uruchomienie serwera i przyjęcie dwóch graczy
    public void start() throws IOException {
        try (ServerSocket listener = new ServerSocket(port)) {
            serverSocket = listener;

            System.out.println("Server started on port " + port);

            addPlayer(listener.accept(), Color.WHITE);
            addPlayer(listener.accept(), Color.BLACK);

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
            sendTo(white, "WAIT");
        } else {
            black = client;

            if (sendTo(white, "COLOR WHITE")
                    && sendTo(black, "COLOR BLACK")) {
                broadcast(Protocol.formatState(
                    game.getBoardSnapshot(),
                    game.getCurrentTurn()
                ));
            }
        }

        if (!finished) {
            new Thread(client).start();
        }
    }

    // Obsługa ruchu otrzymanego od klienta
    public synchronized void handleMove(ClientHandler client, String message) {
        if (finished) {
            return;
        }

        if (black == null) {
            sendTo(client, "WAIT");
            return;
        }

        Move move;

        try {
            move = Protocol.parseMove(message);
        } catch (IllegalArgumentException e) {
            sendTo(client, "ERROR Invalid move format");
            return;
        }

        Game.MoveResult result = game.play(client.getColor(), move);

        switch (result) {
            case SUCCESS:
                broadcast(Protocol.formatState(
                    game.getBoardSnapshot(),
                    game.getCurrentTurn()
                ));
                break;

            case NOT_YOUR_TURN:
                sendTo(client, "ERROR Not your turn");
                break;

            case INVALID_MOVE:
                sendTo(client, "ERROR Invalid move");
                break;
        }
    }

    private boolean sendTo(ClientHandler client, String message) {
        if (!client.send(message)) {
            disconnect(client);
            return false;
        }

        return true;
    }

    // Wysłanie wiadomości do obu graczy
    public synchronized void broadcast(String message) {
        if (!finished && white != null && black != null) {
            if (sendTo(white, message)) {
                sendTo(black, message);
            }
        }
    }

    // Zakończenie sesji po rozłączeniu gracza
    public synchronized void disconnect(ClientHandler client) {
        if (finished) {
            return;
        }

        finished = true;

        if (white != null) {
            if (client != null && white != client) {
                white.send("ERROR Opponent disconnected");
            }
            white.close();
        }

        if (black != null) {
            if (client != null && black != client) {
                black.send("ERROR Opponent disconnected");
            }
            black.close();
        }

        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.out.println("Error closing server");
        }

        System.out.println("Game session ended");
    }

    public static void main(String[] args) throws IOException {
        GameServer server = new GameServer(12345);
        server.start();
    }
}