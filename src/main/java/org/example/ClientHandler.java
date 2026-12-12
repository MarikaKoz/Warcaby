package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final Color color;
    private final GameServer server;

    private final BufferedReader reader;
    private final PrintWriter writer;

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

    public boolean send(String message) {
        writer.println(message);
        return !writer.checkError();
    }

    public Color getColor() {
        return color;
    }

    public void close() {
        try {
            socket.close();
        } catch (IOException e) {
            System.out.println("Error closing connection");
        }
    }
}