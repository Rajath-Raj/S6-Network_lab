Sender
import java.io.*;
import java.net.*;

public class SWSender {
    public static void main(String[] args) {
        try {
            Socket socket = new Socket("localhost", 5000);
            DataInputStream in = new DataInputStream(socket.getInputStream());
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());

            int totalPackets = 5;
            int currentPacket = 0;

            socket.setSoTimeout(2000);

            while (currentPacket < totalPackets) {
                System.out.println("Sending Packet: " + currentPacket);
                out.writeInt(currentPacket);
                out.flush();

                try {
                    int ack = in.readInt();
                    
                    if (ack == currentPacket) {
                        System.out.println("  -> Received ACK for: " + ack + "\n");
                        currentPacket++;
                    }
                } catch (SocketTimeoutException e) {
                    System.out.println("!!! TIMEOUT !!! No ACK received. Resending packet " + currentPacket);
                }
            }

            System.out.println("Transmission complete.");
            out.writeInt(-1);
            out.flush();
            socket.close();

        } catch (Exception e) {
            System.out.println("Sender Error: " + e.getMessage());
        }
    }
}

receiver 

import java.io.*;
import java.net.*;
import java.util.Random;

public class SWReceiver {
    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(5000);
            System.out.println("Receiver running...");
            Socket clientSocket = serverSocket.accept();

            DataInputStream in = new DataInputStream(clientSocket.getInputStream());
            DataOutputStream out = new DataOutputStream(clientSocket.getOutputStream());

            int expectedPacket = 0;
            Random rand = new Random();

            while (true) {
                int seqNum = in.readInt();

                if (seqNum == -1) {
                    System.out.println("Sender finished. Shutting down.");
                    break;
                }

                if (rand.nextInt(100) < 30) {
                    System.out.println("[DROP] Packet " + seqNum + " destroyed!");
                    continue; 
                }

                if (seqNum == expectedPacket) {
                    System.out.println("Received expected packet: " + seqNum);
                    
                    out.writeInt(expectedPacket);
                    out.flush();
                    
                    expectedPacket++;
                } else {
                    System.out.println("Duplicate packet " + seqNum + " received. Re-ACKing.");
                    out.writeInt(expectedPacket - 1);
                    out.flush();
                }
            }

            clientSocket.close();
            serverSocket.close();

        } catch (Exception e) {
            System.out.println("Receiver Error: " + e.getMessage());
        }
    }
}


