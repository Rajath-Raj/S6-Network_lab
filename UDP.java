UDP server 
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class UDPServer {
    public static void main(String args[]) {
        try {
            DatagramSocket server = new DatagramSocket(5555);
            Scanner sc = new Scanner(System.in);
            System.out.println("Server Started! Waiting for Client...");

            while (true) {
                byte[] rec = new byte[1024];
                DatagramPacket receivePacket = new DatagramPacket(rec, rec.length);
                server.receive(receivePacket);
                
                String clientMsg = new String(receivePacket.getData(), 0, receivePacket.getLength());
                System.out.println("Client: " + clientMsg);

                System.out.print("Server (You): ");
                String myMsg = sc.nextLine();
                byte[] send = myMsg.getBytes();
                
                DatagramPacket sendPacket = new DatagramPacket(
                    send, send.length, receivePacket.getAddress(), receivePacket.getPort()
                );
                server.send(sendPacket);
            }
        } catch (Exception e) {
            System.out.println("Error: " + e);
        }
    }
}

UDPclient 
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class UDPClient {
    public static void main(String args[]) {
        try {
            DatagramSocket client = new DatagramSocket();
            InetAddress ip = InetAddress.getByName("localhost");
            Scanner sc = new Scanner(System.in);
            System.out.println("Client Started! You can type first.");

            while (true) {
                System.out.print("Client (You): ");
                String myMsg = sc.nextLine();
                byte[] send = myMsg.getBytes();
                
                DatagramPacket sendPacket = new DatagramPacket(send, send.length, ip, 5555);
                client.send(sendPacket);

                byte[] rec = new byte[1024];
                DatagramPacket receivePacket = new DatagramPacket(rec, rec.length);
                client.receive(receivePacket);
                
                String serverMsg = new String(receivePacket.getData(), 0, receivePacket.getLength());
                System.out.println("Server: " + serverMsg);
            }
        } catch (Exception e) {
            System.out.println("Error: " + e);
        }
    }
}