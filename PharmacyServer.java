package server;

import java.net.ServerSocket;
import java.net.Socket;

// Main server class responsible for accepting client connections
public class PharmacyServer {

    public static void main(String[] args) {

        try {

            // Creating server socket on port 5000
            ServerSocket serverSocket =
                    new ServerSocket(5000);

            // Creates shared pharmacy inventory for all clients
            PharmacyInventory inventory =
                    new PharmacyInventory();

            System.out.println("Server started...");

            // Server continuously waits for new clients
            while (true) {

                // Accepts incoming client connection
                Socket socket = serverSocket.accept();

                System.out.println("Client connected.");

                // Creates separate thread for each connected client
                ClientHandler handler =
                        new ClientHandler(socket, inventory);

                // Starts client thread
                handler.start();
            }
        }
        catch (Exception e) {

            // Handles server-side connection errors
            System.out.println("Server error.");
        }
    }
}