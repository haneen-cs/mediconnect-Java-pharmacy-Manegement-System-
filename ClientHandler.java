package server;

import models.Medicine;

import java.io.*;

import java.net.Socket;

// Handles communication between server and one client
public class ClientHandler extends Thread {

    private Socket socket;
    private PharmacyInventory inventory;

    public ClientHandler(Socket socket,
                         PharmacyInventory inventory) {

        this.socket = socket;
        this.inventory = inventory;
    }

    @Override
    public void run() {

        try {

            // Reads data sent from client
            BufferedReader input =
                    new BufferedReader(
                            new InputStreamReader(socket.getInputStream()));

            // Sends responses back to client
            PrintWriter output =
                    new PrintWriter(socket.getOutputStream(), true);

            String request;

            // Continuously receives commands from client
            while ((request = input.readLine()) != null) {

                String[] parts = request.split(" ");

                // Adds new medicine or restocks existing medicine
                if (parts[0].equalsIgnoreCase("ADD")) {

                    int id = Integer.parseInt(parts[1]);
                    String name = parts[2];
                    double price = Double.parseDouble(parts[3]);
                    int qty = Integer.parseInt(parts[4]);

                    String result = inventory.addMedicine(
                            new Medicine(id, name, price, qty));

                    output.println(result);
                }

                // Sends all medicines available in stock
                else if (parts[0].equalsIgnoreCase("VIEW")) {

                    String medicinesData = inventory.viewMedicines();

                    String[] lines = medicinesData.split("\n");

                    for (String line : lines) {
                        output.println(line);
                    }
                }

                // Processes purchase of one medicine
                else if (parts[0].equalsIgnoreCase("BUY")) {

                    String name = parts[1];
                    int qty = Integer.parseInt(parts[2]);

                    output.println(
                            inventory.buyMedicine(name, qty));
                }

                // Processes purchase of multiple medicines
                else if (parts[0].equalsIgnoreCase("MULTIBUY")) {

                    int count = Integer.parseInt(parts[1]);

                    String[] names = new String[count];
                    int[] quantities = new int[count];

                    int index = 2;

                    // Stores medicine names and quantities
                    for (int i = 0; i < count; i++) {

                        names[i] = parts[index++];
                        quantities[i] =
                                Integer.parseInt(parts[index++]);
                    }

                    String result =
                            inventory.buyMultipleMedicines(
                                    names,
                                    quantities);

                    String[] lines = result.split("\n");

                    // Sends receipt data line by line to client
                    for (String line : lines) {
                        output.println(line);
                    }

                    output.println("END");
                }
                else {

                    // Handles invalid commands
                    output.println("Invalid command.");
                }
            }

            // Closes socket connection after client disconnects
            socket.close();

        }
        catch (Exception e) {

            // Prevents server from crashing if client disconnects unexpectedly
            System.out.println("Client disconnected.");
        }
    }
}