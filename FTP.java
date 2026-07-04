FTPSERVER
import java.io.*;
import java.net.*;

public class FTPServer {
    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(4000);
            System.out.println("Server waiting...");
            Socket socket = serverSocket.accept();

            DataInputStream in = new DataInputStream(socket.getInputStream());
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());

            String fileName = in.readUTF();

            File file = new File(fileName);
            if (file.exists()) {
                out.writeUTF("FOUND");

                BufferedReader fileReader = new BufferedReader(new FileReader(file));
                String content = "";
                String line;
                while ((line = fileReader.readLine()) != null) {
                    content += line + "\n";
                }
                fileReader.close();

                out.writeUTF(content); 
                System.out.println("File sent!");
            } else {
                out.writeUTF("NOT_FOUND");
            }

            socket.close();
            serverSocket.close();
        } catch (Exception e) {
            System.out.println("Error: " + e);
        }
    }
}
FTPCLIENT
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class FTPClient {
    public static void main(String[] args) {
        try {
            Scanner sc = new Scanner(System.in);
            Socket socket = new Socket("localhost", 4000);

            DataInputStream in = new DataInputStream(socket.getInputStream());
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());

            System.out.print("Enter filename to download: ");
            String fileName = sc.nextLine();

            out.writeUTF(fileName);

            String response = in.readUTF();
            if (response.equals("FOUND")) {
                String content = in.readUTF();

                FileWriter writer = new FileWriter("downloaded_" + fileName);
                writer.write(content);
                writer.close();

                System.out.println("Downloaded successfully!");
            } else {
                System.out.println("File not found on server.");
            }

            socket.close();
            sc.close();
        } catch (Exception e) {
            System.out.println("Error: " + e);
        }
    }
}