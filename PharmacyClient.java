package client;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

// Client application used to communicate with pharmacy server
public class PharmacyClient {

    public static void main(String[] args) {

        try {

            // Connects client to server using port 5000
            Socket socket =
                    new Socket("localhost", 5000);

            // Reads responses sent from server
            BufferedReader input =
                    new BufferedReader(
                            new InputStreamReader(socket.getInputStream()));

            // Sends requests to server
            PrintWriter output =
                    new PrintWriter(socket.getOutputStream(), true);

            Scanner scanner = new Scanner(System.in);

            // Displays menu continuously until program closes
            while (true) {
                // Displays menu continuously until program closes
                System.out.println("\n1. Add Medicine");
                System.out.println("2. View Medicines");
                System.out.println("3. Buy Medicines");

                int choice = scanner.nextInt();
                scanner.nextLine();

                // Adds new medicine into pharmacy stock
                if (choice == 1) {

                    System.out.print("ID: ");
                    int id = scanner.nextInt();

                    scanner.nextLine();

                    System.out.print("Name: ");
                    String name = scanner.nextLine();

                    System.out.print("Price: ");
                    double price = scanner.nextDouble();

                    System.out.print("Quantity: ");
                    int qty = scanner.nextInt();

                    // Sends ADD command to server
                    output.println(
                            "ADD " + id + " " + name + " "
                                    + price + " " + qty);
                }

                // Requests all medicines from server
                else if (choice == 2) {

                    output.println("VIEW");

                }

                // Allows customer to buy multiple medicines
                else if (choice == 3) {

                    System.out.print("How many medicines? ");
                    int count = scanner.nextInt();

                    scanner.nextLine();

                    String command = "MULTIBUY " + count;

                    for (int i = 0; i < count; i++) {

                        System.out.print("Medicine Name: ");
                        String name = scanner.nextLine();

                        System.out.print("Quantity: ");
                        int qty = scanner.nextInt();

                        scanner.nextLine();

                        command += " " + name + " " + qty;
                    }

                    output.println(command);
                }

                System.out.println("\nSERVER RESPONSE:");

                String response;

                // Receives response from server line by line
                while (!(response = input.readLine()).equals("END")) {

                    System.out.println(response);

                    if (!input.ready()) {
                        break;
                    }
                }
            }

        }
        catch (Exception e) {

            // Handles connection problems between client and server
            System.out.println("Connection error.");
        }
    }
}