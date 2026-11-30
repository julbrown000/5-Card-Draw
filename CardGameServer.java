import java.io.*;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

/*
    The purpose of this program is to create a server from which 
    a game of 5 card draw can be played.

    Each client can update their action, which changes the client action array.
    The client action array is what handles the game. 

    Purdue University -- CS 193 -- Fall 2026
    @Author Julian Brown
    @Version 11/29/2026
*/

public class CardGameServer {
    private final int PORT_NUMBER = 41932;
    public boolean running;

    // A client's command to the server will be saved here
    // The server waits for all clients to make a decision, then 
    // will go through all the decisions stored in clientAction.
    private final String[] clientAction;

    // This could be adjusted in future versions to allow for larger lobby sizes.
    private static final int lobbySize = 2;
    private int connections = 0;

    // Some synchronization issues could occur with the clientAction array.
    // This also may be the case with the "clients" ClientHandler array initially.
    private static final Object LOCK = new Object();

    private int[] cash;
    private static final int startingCash = 100;

    public CardGameServer() {
        running = true;
        clientAction = new String[lobbySize];
    }

    public void startServer() {
        ServerSocket server = null;

        try {
            server = new ServerSocket(PORT_NUMBER);

            // Displays your server's IP so other users know what to input to join.
            InetAddress boundAddress = server.getInetAddress();
            String ipAddress;
            if (boundAddress.isAnyLocalAddress()) {
                ipAddress = InetAddress.getLocalHost().getHostAddress();
            } else {
                ipAddress = boundAddress.getHostAddress();
            }
            System.out.println("IP: " + ipAddress);
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Server Failed to Start");
            return;
        }

        // Each client has a "Client Index",
        //  which determines where in the client action array their information is stored.
        int clientIndex = 0;
        ClientHandler[] clients = new ClientHandler[lobbySize];
        cash = new int[lobbySize];

        // Server will create connections with clients, then alert all clients to wait for the next message.
        // Updates all clients on how many are connected. 
        while (running && clientIndex < lobbySize) {
            Socket client = null;
            try {
                client = server.accept();
                if (running) {
                    ClientHandler clientHandler = new ClientHandler(client, clientIndex);
                    Thread clientHandlerThread = new Thread(clientHandler);
                    clientHandlerThread.start();
                    synchronized (LOCK) {
                        clients[clientIndex] = clientHandler;
                        clientAction[clientIndex] = "JOINED";
                        cash[clientIndex] = startingCash;
                    }
                    clientIndex++;
                    connections++;
                    for (int i = 0; i < clientIndex - 1; i++) {
                        clients[i].oos.writeObject(new Packet(Packet.SERVER_PRINT_COMMAND, 
                            "WAITING FOR PLAYERS " + connections + "/" + lobbySize));
                    }
                } else {
                    client.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        // Server tells all clients that the game is ready.
        if (running) {
            for (int i = 0; i < lobbySize; i++) {
                ClientHandler clientHandler = clients[i];
                try {
                    clientHandler.oos.writeObject(new Packet(Packet.SERVER_PRINT_COMMAND, "READY TO START"));
                } catch (Exception e) {

                }
            }
        }
        
        Deck serverDeck = new Deck();
        Hand[] clientHands = new Hand[lobbySize];

        while (running) {
            // The server resets the deck and tells the clients their cards.
            // Clients will stop waiting for server messages after this.
            serverDeck.resetDeck();
            for (int i = 0; i < lobbySize; i++) {
                ClientHandler clientHandler = clients[i];
                clientHands[i] = serverDeck.dealHand();
                try {
                    clientHandler.oos.writeObject(new Packet(Packet.SERVER_REDRAWS, clientHands[i].toString()));
                } catch (Exception e) {

                }
            }

            // The server waits until each client has sent their decision.
            int index = 0;
            while (running && index < lobbySize) { 
                if (clientAction[index].equals("WAITING")) {
                    try {
                        Thread.sleep(1_000);
                    } catch (Exception e) {

                    }
                } else {
                    index++;
                }
            }

            // Redraws requested cards by the clients then sends back their new cards.
            // We do not need to check if the integers are valid because
            // the client has already done so. 
            for (int i = 0; i < lobbySize; i++) {
                if (!clientAction[i].equals("0")) {
                    String[] numbers = clientAction[i].split(",");
                    if (numbers.length == 1) {
                        int inputOne = Integer.parseInt(numbers[0]) - 1;
                        int[] arrayRedraw = {inputOne};
                        clientHands[i] = serverDeck.reDrawHand(arrayRedraw, clientHands[i]);
                    } else if (numbers.length == 2) {
                        int inputOne = Integer.parseInt(numbers[0]) - 1;
                        int inputTwo = Integer.parseInt(numbers[1]) - 1;
                        int[] arrayRedraw = {inputOne, inputTwo};
                        clientHands[i] = serverDeck.reDrawHand(arrayRedraw, clientHands[i]);
                    } else if (numbers.length == 3) {
                        int inputOne = Integer.parseInt(numbers[0]) - 1;
                        int inputTwo = Integer.parseInt(numbers[1]) - 1;
                        int inputThree = Integer.parseInt(numbers[2]) - 1;
                        int[] arrayRedraw = {inputOne, inputTwo, inputThree};
                        clientHands[i] = serverDeck.reDrawHand(arrayRedraw, clientHands[i]);
                    }
                }
                clientHands[i].calculateHand();
                clientAction[i] = "WAITING";
                try {
                    clients[i].oos.writeObject(new Packet(Packet.SERVER_PRINT_COMMAND, clientHands[i].toString()));
                } catch (Exception e) {

                }
            }

            // Checks hands against each other and finds a winner.
            Hand bestHand = clientHands[0];
            int winIndex = 0;
            for (int i = 1; i < lobbySize; i++) {
                if (clientHands[i].compareTo(bestHand) > 0) {
                    bestHand = clientHands[i];
                    winIndex = i;
                }
            }

            // Asks clients for their bet.
            for (int i = 0; i < lobbySize; i++) {
                try {
                    clients[i].oos.writeObject(new Packet(Packet.SERVER_BET, Integer.toString(cash[i])));
                } catch (Exception e) {

                }
            }

            // Waits for bets to finish.
            index = 0;
            while (running && index < lobbySize) { 
                if (clientAction[index].equals("WAITING")) {
                    try {
                        Thread.sleep(1_000);
                    } catch (Exception e) {

                    }
                } else {
                    index++;
                }
            }

            // Collects bets and stores them.
            int[] bets = new int[lobbySize];
            for (int i = 0; i < lobbySize; i++) {
                bets[i] = Integer.parseInt(clientAction[i]);
                clientAction[i] = "WAITING";
            }

            // Shows everyone the winning hand and tells client if they won or not.
            for (int i = 0; i < lobbySize; i++) {
                try {
                    if (i == winIndex) {
                        cash[i] += bets[i];
                        clients[i].oos.writeObject(new Packet(Packet.SERVER_PRINT_COMMAND, "YOU WON!\nWINNINGHAND:\n"
                         + clientHands[winIndex].toString() + "\nCASH: " + cash[i] + "\n"));
                    } else {
                        cash[i] -= bets[i];
                        clients[i].oos.writeObject(new Packet(Packet.SERVER_PRINT_COMMAND, "YOU LOST!\nWINNINGHAND:\n"
                         + clientHands[winIndex].toString() + "\nCASH: " + cash[i] + "\n"));
                    }
                } catch (Exception e) {

                }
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
        @Version 11/29/2026
    */

    private class ClientHandler implements Runnable {
        private final Socket client;
        private final int clientIndex;
        public ObjectOutputStream oos;

        public ClientHandler(Socket client, int clientIndex) {
            this.client = client;
            this.clientIndex = clientIndex;
        }

        @Override
        public void run() {
            try {
                oos = new ObjectOutputStream(client.getOutputStream());
                ObjectInputStream ois = new ObjectInputStream(client.getInputStream());
                
                try {
                    Packet p = (Packet) ois.readObject();
                    if (p.COMMAND == Packet.CLIENT_JOIN_ATTEMPT) {
                        synchronized(LOCK) {
                            clientAction[clientIndex] = "WAITING";
                        }
                        if (lobbySize != connections) {
                            oos.writeObject(new Packet(Packet.SERVER_PRINT_COMMAND, 
                                "WAITING FOR PLAYERS " + connections + "/" + lobbySize));
                        }
                        while (true) { 
                            p = (Packet) ois.readObject();
                            if (p.COMMAND == Packet.CLIENT_REDRAWS || p.COMMAND == Packet.CLIENT_BET) {
                                synchronized(LOCK) {
                                    clientAction[clientIndex] = p.PAYLOAD;
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    oos.writeObject(new Packet(Packet.SERVER_REDRAWS,"ERROR: PACKET NOT RECIEVED"));
                }
                
            } catch (IOException e) {
                e.printStackTrace();
            }
            synchronized(LOCK) {
                clientAction[clientIndex] = "";
            }
            try {
                client.close();   
            } catch (IOException e) {

            }
        }
    }
}
