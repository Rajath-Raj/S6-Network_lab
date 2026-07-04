import java.io.*;
import java.net.*;
import java.util.ArrayList;

public class MultiClientServer {
    
    static ArrayList<DataOutputStream> allClients = new ArrayList<>();

    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(5000);
            System.out.println("Server is running. Waiting for connections...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("A new client connected from " + clientSocket.getInetAddress());

                ClientWorker worker = new ClientWorker(clientSocket);
                worker.start();
            }
        } catch (Exception e) {
            System.out.println("Server Error: " + e.getMessage());
        }
    }

    static class ClientWorker extends Thread {
        Socket socket;

        public ClientWorker(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                DataInputStream in = new DataInputStream(socket.getInputStream());
                DataOutputStream out = new DataOutputStream(socket.getOutputStream());

                allClients.add(out);

                while (true) {
                    String message = in.readUTF();
                    
                    if (message.equalsIgnoreCase("exit")) {
                        break;
                    }

                    System.out.println("Client says: " + message);

                    for (DataOutputStream clientOut : allClients) {
                        clientOut.writeUTF("Broadcast: " + message);
                        clientOut.flush();
                    }
                }

                allClients.remove(out);
                socket.close();
                System.out.println("A client disconnected.");

            } catch (Exception e) {
                System.out.println("Client connection dropped.");
            }
        }
    }
}



tcpclient 
import java.util.*;
import java.net.*;
import java.io.*;

public class TCPServer{
    public static void main(String[] args)
    {
        try{
            Scanner sc=new Scanner(System.in);
             ServerSocket server=new ServerSocket(5000);
             Socket client=server.accept();
             DataInputStream in=new DataInputStream(client.getInputStream());
             DataOutputStream out=new DataOutputStream(client.getOutputStream());
             BufferedReader bf = new BufferedReader(in);
            String servermessage="";
            String clientmessage="";
             while(true)
             {
                clientmessage=(String) in.readUTF();
                if(clientmessage.equals("exit"))
                {
                    break;
                }
                System.out.println("from client:"+clientmessage);
                servermessage=sc.nextLine();
                out.writeUTF(servermessage);
                out.flush();
                if(servermessage.equals("exit"))
                {
                    break;
                }



             }
             in.close();
             out.close();
             client.close();
             server.close();
             sc.close();


        }catch(Exception e){
            System.out.println(e);
        }
    }
}