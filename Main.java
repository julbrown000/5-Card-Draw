public class Main {
    public static void main(String[] args) {
        System.out.println("PROGRAM BEGAN");
        CardGameServer server = new CardGameServer();
        Thread serverThread = new Thread(() -> {
            server.startServer();
        });
        serverThread.start();

        System.out.println("SENDING CLIENT MESSAGE");
        CardGameClient client = new CardGameClient("SERVER REPEAT THIS MESSAGE PLEASE");
        client.startClient();

        // try {
        //     Thread.sleep(60_000);
        // } catch (Exception e) {
        //     e.printStackTrace();
        // }

        server.running = false;
        System.out.println("PROGRAM END");
    }
}
