import java.io.*;
import java.net.Socket;

/*
    The purpose of this program is to perform
    basic communication with CardGameServer

    Purdue University -- CS 193 -- Fall 2026
    @Author Julian Brown
    @Version 11/28/2026
*/

public class CardGameClient {
    private final int PORT_NUMBER = 41932;
    private String welcomeMessage; // temporary message used to confirm client connections.
    private Socket client;

    public CardGameClient(String welcomeMessage) {
        this.welcomeMessage = welcomeMessage;
    }

    public void startClient() {
        try {
            client = new Socket("localhost", PORT_NUMBER);
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Client Failed to Connect");
            return;
        }

        try {
            ObjectOutputStream oos = new ObjectOutputStream(client.getOutputStream());
            ObjectInputStream ois = new ObjectInputStream(client.getInputStream());
            oos.writeObject(new Packet(Packet.CLIENT_ECHO_COMMAND, welcomeMessage));

            try {
                Packet p = (Packet) ois.readObject();
                System.out.println(p.PAYLOAD);
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("SERVER MESSAGE NOT RECIEVED");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        
    }
    
}
