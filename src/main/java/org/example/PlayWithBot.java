package org.example;

public class PlayWithBot {
    public static void main(String[] args) throws Exception {
        Thread serverThread = new Thread(() -> {
            try {
                GameServer.main(new String[]{"bot"});
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, "BotServerThread");
        serverThread.setDaemon(true);
        serverThread.start();

        Thread.sleep(300); // krótka chwila na otwarcie portu 12345
        GameClient.main(new String[0]);
    }
}