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
    // Print the payload in the client's terminal.
    public final static int SERVER_PRINT_COMMAND = 1;
    // Tells the client to wait for the server's next message and print the payload.
    // Could use this multiple times in a row
    public final static int SERVER_WAIT_COMMAND = 2;

    // Client attempting to join the server.
    public final static int CLIENT_JOIN_ATTEMPT = 0;
    // Client choosing to redraw cards.
    public final static int CLIENT_REDRAWS = 1;
    // Client choosing to leave.
    public final static int CLIENT_LEAVE = 2;

    public Packet(int COMMAND, String PAYLOAD) {
        this.COMMAND = COMMAND;
        this.PAYLOAD = PAYLOAD;
    } 
}