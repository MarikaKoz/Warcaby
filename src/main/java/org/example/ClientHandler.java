package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

// Obsługa komunikacji z klientem w osobnym wątku
public class ClientHandler implements Runnable {

    private final Socket socket;
    private final Color color;
    private final GameServer server;

    private final BufferedReader reader;
    private final PrintWriter writer;

    // Inicjalizacja połączenia i strumieni
    public ClientHandler(Socket socket, Color color, GameServer server)
            throws IOException {

        this.socket = socket;
        this.color = color;
        this.server = server;

        reader = new BufferedReader(new InputStreamReader(
            socket.getInputStream(), StandardCharsets.UTF_8));

        writer = new PrintWriter(
            socket.getOutputStream(), true, StandardCharsets.UTF_8);
    }

    // Odbieranie wiadomości od klienta
    @Override
    public void run() {
        try {
            String message;

            // Przekazywanie poleceń do serwera
            while ((message = reader.readLine()) != null) {
                server.handleMessage(this, message);
            }

        } catch (IOException e) {
            System.out.println("Connection closed: " + color);
        } finally {
            // Zakończenie połączenia
            server.disconnect(this);
        }
    }

    // Wysyłanie wiadomości do klienta
    public boolean send(String message) {
        writer.println(message);
        return !writer.checkError();
    }

    // Kolor gracza
    public Color getColor() {
        return color;
    }

    // Zamknięcie gniazda
    public void close() {
        try {
            socket.close();
        } catch (IOException e) {
            System.out.println("Error closing connection");
        }
    }
}