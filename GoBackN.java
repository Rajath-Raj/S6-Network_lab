Sender
import java.io.*;
import java.net.*;

public class GBNSender {
    public static void main(String[] args) {
        try {
            Socket socket = new Socket("localhost", 5000);
            DataInputStream in = new DataInputStream(socket.getInputStream());
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());

            int totalPackets = 10;
            int windowSize = 4;
            int base = 0;       
            int nextSeqNum = 0; 
            
            while (base < totalPackets) {
                
                while (nextSeqNum < base + windowSize && nextSeqNum < totalPackets) {
                    System.out.println("Sending Packet: " + nextSeqNum);
                    out.writeInt(nextSeqNum); 
                    out.flush();
                    nextSeqNum++;
                }

                int response = in.readInt();
                
                if (response >= 100) {
                    int missingPacket = response - 100;
                    System.out.println("!!! NACK received !!! Packet " + missingPacket + " was lost.");
                    System.out.println(">>> Going BACK to packet " + missingPacket);
                    nextSeqNum = missingPacket; 
                } 
                else if (response >= 0) {
                    System.out.println("  -> Received ACK for: " + response);
                    if (response >= base) {
                        base = response + 1;
                    }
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

public class GBNReceiver {
    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(5000);
            System.out.println("Receiver running...");
            Socket clientSocket = serverSocket.accept();

            DataInputStream in = new DataInputStream(clientSocket.getInputStream());
            DataOutputStream out = new DataOutputStream(clientSocket.getOutputStream());

            int expectedSeqNum = 0; 
            Random rand = new Random();

            while (true) {
                int seqNum = in.readInt();
                
                if (seqNum == -1) {
                    System.out.println("Sender finished. Shutting down.");
                    break;
                }

                if (rand.nextInt(100) < 20) {
                    System.out.println("[DROP] Packet " + seqNum + " lost in transit!");
                    continue; 
                }

                if (seqNum == expectedSeqNum) {
                    System.out.println("Received expected packet: " + seqNum);
                    
                    out.writeInt(expectedSeqNum);
                    out.flush();
                    expectedSeqNum++; 
                } 
                else {
                    System.out.println("Out of order! Expected " + expectedSeqNum + " but got " + seqNum + ". Discarding.");
                    
                    out.writeInt(expectedSeqNum + 100); 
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


