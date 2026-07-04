TCPServer 
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class TCPServer {
    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(5000);
            System.out.println("Server booting up... waiting for client.");
            
            Socket clientSocket = serverSocket.accept();
            System.out.println("Client connected!");

            DataInputStream in = new DataInputStream(clientSocket.getInputStream());
            DataOutputStream out = new DataOutputStream(clientSocket.getOutputStream());
            Scanner scanner = new Scanner(System.in);

            String clientMessage = "", serverMessage = "";

            while (!clientMessage.equals("exit")) {
                clientMessage = in.readUTF();
                System.out.println("Client says: " + clientMessage);

                if (clientMessage.equals("exit")) {
                    break;
                }

                System.out.print("Enter your reply: ");
                serverMessage = scanner.nextLine();
                out.writeUTF(serverMessage);
                out.flush();
            }

            System.out.println("Closing connection.");
            scanner.close();
            serverSocket.close();
            clientSocket.close();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}

TCP CLIent 
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class TCPClient {
    public static void main(String[] args) {
        try {
            Socket socket = new Socket("localhost", 5000);
            
            DataInputStream in = new DataInputStream(socket.getInputStream());
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            Scanner scanner = new Scanner(System.in);

            String clientMessage = "", serverReply = "";

            while (!clientMessage.equals("exit")) {
                System.out.print("Enter message (type 'exit' to quit): ");
                clientMessage = scanner.nextLine();
                out.writeUTF(clientMessage);
                out.flush();

                if (clientMessage.equals("exit")) {
                    break;
                }

                serverReply = in.readUTF();
                System.out.println("Server replied: " + serverReply);
            }

            System.out.println("Disconnecting.");
            scanner.close();
            out.close();
            socket.close();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}