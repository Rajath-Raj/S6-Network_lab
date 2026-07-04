Sender
import java.io.*;
import java.net.*;

public class SRSender {
    public static void main(String[] args) {
        try {
            Socket socket = new Socket("localhost", 5000);
            DataInputStream in = new DataInputStream(socket.getInputStream());
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());

            int totalPackets = 10;
            int windowSize = 4;
            int base = 0;
            int nextSeqNum = 0;
            
            boolean[] acked = new boolean[totalPackets];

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
                    System.out.println("!!! NACK received !!! Resending missing packet: " + missingPacket);
                    
                    out.writeInt(missingPacket);
                    out.flush();
                } 
                else if (response >= 0) {
                    System.out.println("  -> Received ACK for: " + response);
                    acked[response] = true;

                    while (base < totalPackets && acked[base] == true) {
                        System.out.println("     [Window Sliding Forward past " + base + "]");
                        base++; 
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

public class SRReceiver {
    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(5000);
            System.out.println("Receiver running...");
            Socket clientSocket = serverSocket.accept();

            DataInputStream in = new DataInputStream(clientSocket.getInputStream());
            DataOutputStream out = new DataOutputStream(clientSocket.getOutputStream());

            int totalPackets = 10;
            int expectedBase = 0; 
            boolean[] received = new boolean[totalPackets];
            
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

                if (seqNum > expectedBase) {
                    for (int i = expectedBase; i < seqNum; i++) {
                        if (!received[i]) {
                            System.out.println("Gap detected! Sending NACK for missing packet: " + i);
                            out.writeInt(i + 100);
                            out.flush();
                        }
                    }
                }

                if (!received[seqNum]) {
                    System.out.println("Received and buffered packet: " + seqNum);
                    received[seqNum] = true;
                    
                    out.writeInt(seqNum);
                    out.flush();
                } else {
                    System.out.println("Received duplicate packet: " + seqNum + ". Re-ACKing.");
                    out.writeInt(seqNum);
                    out.flush();
                }

                while (expectedBase < totalPackets && received[expectedBase] == true) {
                    System.out.println("     [Processing in order] Handing Packet " + expectedBase + " up to application.");
                    expectedBase++;
                }
            }

            clientSocket.close();
            serverSocket.close();

        } catch (Exception e) {
            System.out.println("Receiver Error: " + e.getMessage());
        }
    }
}