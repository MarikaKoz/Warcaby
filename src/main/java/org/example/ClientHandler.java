package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
// odpowiada za komunikację z klientem w osobnym wątku, obsługującym ruchy gracza i wysyłającym odpowiedzi serwera
public class ClientHandler implements Runnable {
    // Obsługa komunikacji z klientem w osobnym wątku
    private final Socket socket;
    private final Color color;
    private final GameServer server;

    private final BufferedReader reader;
    private final PrintWriter writer;
    // Konstruktor klasy ClientHandler, inicjalizuje gniazdo, kolor gracza i serwer, a także strumienie wejścia i wyjścia dla komunikacji z klientem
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
    // Metoda run() implementuje logikę obsługi komunikacji z klientem, odczytuje wiadomości od klienta i przekazuje je do serwera w celu obsługi ruchów w grze
    @Override
    public void run() {
        try {
            String message;

            while ((message = reader.readLine()) != null) {
                server.handleMove(this, message);
            }

        } catch (IOException e) {
            System.out.println("Connection closed: " + color);
        } finally {
            server.disconnect(this);
        }
    }
    // Metoda send() wysyła wiadomość do klienta i zwraca true, jeśli wysyłanie powiodło się, lub false w przypadku błędu połączenia
    public boolean send(String message) {
        writer.println(message);
        return !writer.checkError();
    }

    public Color getColor() {
        return color;
    }
    // Metoda close() zamyka gniazdo klienta i obsługuje wyjątki związane z zamykaniem połączenia
    public void close() {
        try {
            socket.close();
        } catch (IOException e) {
            System.out.println("Error closing connection");
        }
    }
}