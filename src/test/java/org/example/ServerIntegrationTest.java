package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.ConnectException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

public class ServerIntegrationTest {

    // Sprawdzenie komunikacji serwera z dwoma graczami
    @Test
    public void testGameCommunication() throws Exception {

        int port = findFreePort();
        GameServer server = new GameServer(port);

        FutureTask<Void> serverTask = new FutureTask<>(() -> {
            server.start();
            return null;
        });

        Thread serverThread = new Thread(serverTask);
        serverThread.setDaemon(true);
        serverThread.start();

        try (Socket white = connect(port)) {

            BufferedReader whiteIn = createReader(white);
            PrintWriter whiteOut = createWriter(white);

            // Oczekiwanie na drugiego gracza
            assertEquals("WAIT", whiteIn.readLine());

            try (Socket black = connect(port)) {

                BufferedReader blackIn = createReader(black);
                PrintWriter blackOut = createWriter(black);

                // Przypisanie kolorów
                assertEquals("COLOR WHITE", whiteIn.readLine());
                assertEquals("COLOR BLACK", blackIn.readLine());

                // Początkowy stan gry
                String initialState = whiteIn.readLine();

                assertTrue(initialState.startsWith("STATE WHITE "));
                assertEquals(initialState, blackIn.readLine());

                // Próba ruchu poza swoją turą
                blackOut.println("B6-C5");
                assertEquals("ERROR Not your turn", blackIn.readLine());

                // Błędny format wiadomości
                whiteOut.println("X9-B4");
                assertEquals("ERROR Invalid move format", whiteIn.readLine());

                // Nielegalny ruch
                whiteOut.println("A3-A4");
                assertEquals("ERROR Invalid move", whiteIn.readLine());

                // Poprawny ruch białych
                whiteOut.println("A3-B4");

                String state = whiteIn.readLine();

                assertTrue(state.startsWith("STATE BLACK "));
                assertEquals(state, blackIn.readLine());

                // Sprawdzenie aktualizacji planszy
                String snapshot = state.split(" ", 3)[2];

                assertEquals(64, snapshot.length());
                assertEquals('.', snapshot.charAt(5 * 8));
                assertEquals('W', snapshot.charAt(4 * 8 + 1));

                // Poprawny ruch czarnych
                blackOut.println("B6-C5");

                state = blackIn.readLine();

                assertTrue(state.startsWith("STATE WHITE "));
                assertEquals(state, whiteIn.readLine());

                // Rozłączenie przeciwnika
                black.close();

                assertEquals("ERROR Opponent disconnected",
                    whiteIn.readLine());

                assertNull(whiteIn.readLine());
            }

            serverTask.get(3, TimeUnit.SECONDS);

        } finally {
            server.disconnect(null);
        }
    }

    // Wybór wolnego portu do testów
    private int findFreePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    // Oczekiwanie na uruchomienie serwera
    private Socket connect(int port) throws Exception {
        for (int i = 0; i < 50; i++) {
            try {
                Socket socket = new Socket("localhost", port);
                socket.setSoTimeout(3000);
                return socket;
            } catch (ConnectException e) {
                Thread.sleep(50);
            }
        }

        throw new IOException("Cannot connect to server");
    }

    private BufferedReader createReader(Socket socket)
            throws IOException {
        return new BufferedReader(new InputStreamReader(
            socket.getInputStream(), StandardCharsets.UTF_8));
    }

    private PrintWriter createWriter(Socket socket)
            throws IOException {
        return new PrintWriter(
            socket.getOutputStream(), true, StandardCharsets.UTF_8);
    }
}