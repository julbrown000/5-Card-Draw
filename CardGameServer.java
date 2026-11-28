import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

/*
    The purpose of this program is to create a server from which 
    a game of 5 card draw can be played.

    Purdue University -- CS 193 -- Fall 2026
    @Author Julian Brown
    @Version 11/27/2026
*/

public class CardGameServer {
    private final int PORT_NUMBER = 41932;
    public boolean running;

    public CardGameServer() {
        running = true;
    }

    public void startServer() {
        ServerSocket server = null;

        try {
            server = new ServerSocket(PORT_NUMBER);
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Server Failed to Start");
            return;
        }

        while (running) {
            Socket client = null;
            try {
                client = server.accept();
                ClientHandler clientHandler = new ClientHandler(client);
                Thread clientHandlerThread = new Thread(clientHandler);
                clientHandlerThread.start();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        try {
            server.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /*
        The purpose of this class is to handle multiple clients at once.
        
        Currently it only echoes what the client says to it and disconnects, this is
        in order for me to confirm that I am successfully able to connect to the progam and talk
        from a separate client.

        Purdue University -- CS 193 -- Fall 2026
        @Author Julian Brown
        @Version 11/27/2026
    */

    private class ClientHandler implements Runnable {
        private Socket client;

        public ClientHandler(Socket client) {
            this.client = client;
        }

        @Override
        public void run() {
            try {
                ObjectOutputStream oos = new ObjectOutputStream(client.getOutputStream());
                ObjectInputStream ois = new ObjectInputStream(client.getInputStream());
                
                try {
                    Packet p = (Packet) ois.readObject();
                    if (p.COMMAND == Packet.CLIENT_ECHO_COMMAND) {
                        oos.writeObject(p);
                    }
                } catch (Exception e) {
                    oos.writeObject(new Packet(Packet.SERVER_PRINT_COMMAND,"ERROR: PACKET NOT RECIEVED"));
                }
                
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
