package server;
import interfaces.FileManager;
import models.Medicine;
import java.io.*;
import java.util.ArrayList;

// Manages pharmacy stock and file operations
public class PharmacyInventory implements FileManager {

    private ArrayList<Medicine> medicines;

    public PharmacyInventory() {

        medicines = new ArrayList<>();

        // Clears old stock data for fresh testing
        clearFile();

        // Loads medicines from file when server starts
        loadFromFile();
    }
    // synchronized prevents stock conflicts between multiple clients
    // Adds new medicine or updates quantity if medicine already exists
    public synchronized String addMedicine(Medicine medicine) {

        for (Medicine existingMedicine : medicines) {

            // Checks if medicine ID already exists
            if (existingMedicine.getId() == medicine.getId()) {

                // Updates quantity instead of creating duplicate medicine
                existingMedicine.setQuantity(
                        existingMedicine.getQuantity()
                                + medicine.getQuantity());

                saveToFile();

                return "Medicine already exists.\n"
                        + "Quantity updated successfully.";
            }
        }

        // Adds new medicine into inventory
        medicines.add(medicine);

        saveToFile();

        return "New medicine added successfully.";
    }

    // synchronized prevents stock conflicts between multiple clients
    // Returns formatted list of all medicines in stock
    public synchronized String viewMedicines() {

        if (medicines.isEmpty()) {
            return "No medicines available.";
        }

        StringBuilder data = new StringBuilder();

        data.append("\n========== MEDICINES ==========\n");

        // Formats medicine information for display
        for (Medicine medicine : medicines) {

            data.append("ID: ")
                    .append(medicine.getId())
                    .append(" | Name: ")
                    .append(medicine.getName())
                    .append(" | Price: ")
                    .append(medicine.getPrice())
                    .append(" | Quantity: ")
                    .append(medicine.getQuantity())
                    .append("\n");
        }

        data.append("END");

        return data.toString();
    }

    // synchronized prevents stock conflicts between multiple clients
    // Processes purchase of one medicine
    public synchronized String buyMedicine(String name, int qty) {

        for (Medicine medicine : medicines) {

            // Searches for requested medicine
            if (medicine.getName().equalsIgnoreCase(name)) {

                // Checks if requested quantity is available
                if (medicine.getQuantity() >= qty) {

                    // Updates stock after purchase
                    medicine.setQuantity(
                            medicine.getQuantity() - qty);

                    saveToFile();

                    double total =
                            medicine.getPrice() * qty;

                    return "Purchase successful.\n"
                            + "Total = " + total;
                }
                else {
                    return "Not enough quantity.";
                }
            }
        }

        return "Medicine not found.";
    }

    // synchronized prevents stock conflicts between multiple clients
    // Processes multiple medicine purchases and generates receipt
    public synchronized String buyMultipleMedicines(
            String[] names,
            int[] quantities) {

        double totalBill = 0;

        StringBuilder receipt = new StringBuilder();

        receipt.append("\n======= RECEIPT =======\n");

        // Loops through all requested medicines
        for (int i = 0; i < names.length; i++) {

            boolean found = false;

            for (Medicine medicine : medicines) {

                // Searches for medicine by name
                if (medicine.getName()
                        .equalsIgnoreCase(names[i])) {

                    found = true;

                    // Checks stock availability
                    if (medicine.getQuantity()
                            >= quantities[i]) {

                        // Updates stock after purchase
                        medicine.setQuantity(
                                medicine.getQuantity()
                                        - quantities[i]);

                        double itemTotal =
                                medicine.getPrice()
                                        * quantities[i];

                        totalBill += itemTotal;

                        // Adds item details into receipt
                        receipt.append(medicine.getName())
                                .append(" x")
                                .append(quantities[i])
                                .append(" = ")
                                .append(itemTotal)
                                .append("\n");
                    }
                    else {

                        receipt.append(medicine.getName())
                                .append(" -> Not enough stock\n");
                    }
                }
            }

            // Handles medicine names that do not exist
            if (!found) {

                receipt.append(names[i])
                        .append(" -> Medicine not found\n");
            }
        }

        receipt.append("\nTOTAL BILL = ")
                .append(totalBill);

        saveToFile();

        return receipt.toString();
    }

    @Override

    // Saves updated inventory into text file
    public void saveToFile() {

        try {

            BufferedWriter writer =
                    new BufferedWriter(
                            new FileWriter("medicines.txt"));

            // Writes each medicine into file
            for (Medicine medicine : medicines) {

                writer.write(medicine.toString());

                writer.newLine();
            }

            writer.close();
        }
        catch (IOException e) {

            System.out.println("File save error.");
        }
    }

    @Override

    // Loads medicines from text file
    public void loadFromFile() {

        try {

            File file = new File("medicines.txt");

            // Creates file if it does not exist
            if (!file.exists()) {
                file.createNewFile();
            }

            BufferedReader reader =
                    new BufferedReader(
                            new FileReader(file));

            String line;

            // Reads medicines line by line from file
            while ((line = reader.readLine()) != null) {

                String[] data = line.split(",");

                int id = Integer.parseInt(data[0]);

                String name = data[1];

                double price =
                        Double.parseDouble(data[2]);

                int quantity =
                        Integer.parseInt(data[3]);

                medicines.add(
                        new Medicine(
                                id,
                                name,
                                price,
                                quantity));
            }

            reader.close();
        }
        catch (Exception e) {

            System.out.println("File load error.");
        }
    }

    // Clears previous stock data for testing
    public void clearFile() {

        try {

            BufferedWriter writer =
                    new BufferedWriter(
                            new FileWriter("medicines.txt"));

            writer.write("");

            writer.close();
        }
        catch (IOException e) {

            System.out.println("Error clearing file.");
        }
    }
}