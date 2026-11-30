import java.io.Serializable;

/*
        The purpose of this class is to create a more 
        manageable way for data to be send between the server and client

        Purdue University -- CS 193 -- Fall 2026
        @Author Julian Brown
        @Version 11/29/2026
*/

public class Packet implements Serializable {
    public final int COMMAND;
    public final String PAYLOAD;

    // Tell the client their command was successful.
    public final static int SERVER_CONFIRM = 0;
    // Send cards and ask client what cards they want to redraw
    public final static int SERVER_REDRAWS = 1;
    // Tells the client to wait for the server's next message and print the payload.
    public final static int SERVER_PRINT_COMMAND = 2;
    // Send cards and ask client how much they want to bet
    public final static int SERVER_BET = 3;
    

    // Client attempting to join the server.
    public final static int CLIENT_JOIN_ATTEMPT = 1;
    // Client choosing to redraw cards.
    public final static int CLIENT_REDRAWS = 2;
    // Client choosing to bet.
    public final static int CLIENT_BET = 3;

    public Packet(int COMMAND, String PAYLOAD) {
        this.COMMAND = COMMAND;
        this.PAYLOAD = PAYLOAD;
    } 
}