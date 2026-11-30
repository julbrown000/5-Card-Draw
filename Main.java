
/*
    The purpose of this program is to allow players to host and connect to a 
    5 card draw poker game. The initial input for the client is handled here. 

    Purdue University -- CS 193 -- Fall 2026
    @Author Julian Brown
    @Version 11/29/2026
*/

public class Main {
    public static void main(String[] args) {
        
        System.out.println("WELCOME TO FIVE CARD DRAW.");
        
        while (true) { 
            String line = IO.readln("PLEASE SELECT AN OPTION:\n1. Host the server\n2. Connect to server\n3. Leave\n");
            if (line.equals("1")) {
                CardGameServer server = new CardGameServer();
                Thread serverThread = new Thread(() -> {
                    server.startServer();
                });
                serverThread.start(); 
                CardGameClient client = new CardGameClient("localhost");
                client.startClient();
                server.running = false;
            } else if (line.equals("2")) {
                String ipAddress = IO.readln("PLEASE ENTER THE IP ADDRESS:\n");
                CardGameClient client = new CardGameClient(ipAddress);
                client.startClient();
            } else if (line.equals("3")) {
                break;
            } else if (line.equals("TEST")) { // this is a temporary function to test 2 connections on just one device
                CardGameServer server = new CardGameServer();
                Thread serverThread = new Thread(() -> {
                    server.startServer();
                });
                serverThread.start(); 
                Thread clientThread = new Thread(() -> {
                    CardGameClient client = new CardGameClient("localhost");
                    client.startClient();
                });
                clientThread.start();
                try {
                    Thread.sleep(2_000);
                } catch (Exception e) {

                }
                CardGameClient client = new CardGameClient("localhost");
                client.startClient();
                server.running = false;
            } else {
                System.out.println("INVALID INPUT");
            }
        }
        
    }
}
