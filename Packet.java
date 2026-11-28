import java.io.Serializable;

/*
        The purpose of this class is to create a more 
        manageable way for data to be send between the server and client

        Purdue University -- CS 193 -- Fall 2026
        @Author Julian Brown
        @Version 11/28/2026
*/

public class Packet implements Serializable {
    public final int COMMAND;
    public final String PAYLOAD;

    // Print the payload in the client's terminal
    public final static int SERVER_PRINT_COMMAND = 0;

    // Have the server write back the same Packet
    public final static int CLIENT_ECHO_COMMAND = 1;

    public Packet(int COMMAND, String PAYLOAD) {
        this.COMMAND = COMMAND;
        this.PAYLOAD = PAYLOAD;
    } 
}