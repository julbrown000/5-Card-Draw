import java.io.*;
import java.net.Socket;

/*
    The purpose of this program is to perform
    basic communication with CardGameServer

    Purdue University -- CS 193 -- Fall 2026
    @Author Julian Brown
    @Version 11/29/2026
*/

public class CardGameClient {
    private final int PORT_NUMBER = 41932;
    private Socket client;
    private final String ipAddress;

    public CardGameClient(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public void startClient() {
        try {
            client = new Socket(ipAddress, PORT_NUMBER);
        } catch (IOException e) {
            System.out.println("CLIENT FAILED TO CONNECT");
            return;
        }

        try {
            ObjectOutputStream oos = new ObjectOutputStream(client.getOutputStream());
            ObjectInputStream ois = new ObjectInputStream(client.getInputStream());
            oos.writeObject(new Packet(Packet.CLIENT_JOIN_ATTEMPT, "HELLO"));

            try {
                String r = "";
                while (true) {
                    Packet p = (Packet) ois.readObject();
                    if (p.COMMAND != Packet.SERVER_BET) {
                        System.out.println(p.PAYLOAD);
                    }
                    if (p.COMMAND == Packet.SERVER_CONFIRM) {
                        if (r.equals("1")) {
                            break;
                        }
                    } else if (p.COMMAND == Packet.SERVER_BET) {
                        while (true) {
                            r = IO.readln("PLEASE INSERT WHAT YOUD LIKE TO BET.\n" +
                            "CASH: " + p.PAYLOAD + "\n");
                            try {
                                int bet = Integer.parseInt(r);
                                if (bet > 0 && bet <= Integer.parseInt(p.PAYLOAD)) {
                                    oos.writeObject(new Packet(Packet.CLIENT_BET, r));
                                    break;
                                }
                            } catch (Exception e) {
                
                            }
                            System.out.println("INVALID INPUT, PLEASE TRY AGAIN");
                        }
                    } else if (p.COMMAND == Packet.SERVER_REDRAWS) {
                        while (true) {
                            r = IO.readln("""
                                      INSERT THE NUMBERS OF UP TO 3 CARDS YOU'D LIKE THE REDRAW
                                      COMMA SEPARATED, NO SPACES (Ex: 1,4,5)
                                      ENTER 0 IF YOU DON'T WANT TO REDRAW
                                      """);
                            try {
                                if (r.equals("0")) {
                                    oos.writeObject(new Packet(Packet.CLIENT_REDRAWS, r));
                                    break;
                                }
                                String[] numbers = r.split(",");
                                if (numbers.length == 1) {
                                    int inputOne = Integer.parseInt(numbers[0]);
                                    if (inputOne > 0 && inputOne <= 5) {
                                        oos.writeObject(new Packet(Packet.CLIENT_REDRAWS, r));
                                        break;
                                    }
                                } else if (numbers.length == 2) {
                                    int inputOne = Integer.parseInt(numbers[0]);
                                    int inputTwo = Integer.parseInt(numbers[1]);
                                    if (inputOne > 0 && inputOne <= 5 &&
                                        inputTwo > 0 && inputTwo <= 5) {
                                        oos.writeObject(new Packet(Packet.CLIENT_REDRAWS, r));
                                        break;
                                    }
                                } else if (numbers.length == 3) {
                                    int inputOne = Integer.parseInt(numbers[0]);
                                    int inputTwo = Integer.parseInt(numbers[1]);
                                    int inputThree = Integer.parseInt(numbers[2]);
                                    if (inputOne > 0 && inputOne <= 5 &&
                                            inputTwo > 0 && inputTwo <= 5 &&
                                            inputThree > 0 && inputThree <= 5) {
                                        oos.writeObject(new Packet(Packet.CLIENT_REDRAWS, r));
                                        break;
                                    }
                                }
                            } catch (Exception e) {
                
                            }
                            System.out.println("INVALID INPUT, PLEASE TRY AGAIN");
                        }
                    } else if (p.COMMAND == Packet.SERVER_PRINT_COMMAND) {
                        
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("SERVER MESSAGE NOT RECIEVED");
            }
        } catch (IOException e) {
            System.out.println("FAILED TO CONNECT TO SERVER");
        }

        try {
            client.close();
        } catch (IOException e) {

        }
        System.out.println("CLIENT DISCONNECT");
        
    }
    
}
