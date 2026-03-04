import java.io.*;

/**
 * PharmacyData manages inventory and sales data for a pharmacy system.
 * <p>
 * This class provides methods for adding, removing, and modifying medicines in the inventory,
 * as well as logging and retrieving sales transactions.
 * Data persistence is handled through text files for both inventory and sales logs.
 * </p>
 */
public class PharmacyData {

    /** File path for inventory data storage. */
    private static final String INVENTORY_FILE = "data/inventory.txt";
    /** File path for sales log data storage. */
    private static final String SALES_LOG_FILE = "data/sales_log.txt";

    // Inventory data arrays and counters
    /** Array holding medicine names. */
    static String[] mednames = new String[100];
    /** Array holding unique medicine IDs. */
    static int[] RxID = new int[100];
    /** Array holding quantities of each medicine. */
    static int[] quantity = new int[100];
    /** Array holding expiration dates for each medicine. */
    static String[] exp_date = new String[100];
    /** Counter for the number of medicines in inventory. */
    static int drugIDCounter = 0;

    // Sales log data arrays and counters
    /** Array holding sold medicine IDs. */
    static int[] sold_med_id = new int[100];
    /** Array holding quantities sold for each transaction. */
    static int[] qua_sold = new int[100];
    /** Array holding date and time for each sale transaction. */
    static String[] date_time = new String[100];
    /** Counter for the number of sales logged. */
    static int soldIDCounter = 0;

    // --- Inventory Methods ---

    /**
     * Adds quantity to an existing medicine in the inventory by its ID.
     *
     * @param medId         The ID of the medicine to update.
     * @param quantityToAdd The quantity to add to the existing stock.
     * @return A success or error message indicating the result.
     */
    public static String addExistingMedicine(int medId, int quantityToAdd) {
        for (int i = 0; i < drugIDCounter; i++) {
            if (RxID[i] == medId) {
                quantity[i] += quantityToAdd;
                saveInventoryToFile(); // Persist changes
                return "Successfully added " + quantityToAdd + " to " + mednames[i] + " (ID: " + medId + "). New quantity: " + quantity[i];
            }
        }
        return "Medicine ID " + medId + " not found in inventory.";
    }

    /**
     * Adds a new medicine to the inventory.
     *
     * @param medId   Unique ID for the new medicine.
     * @param name    Name of the medicine.
     * @param qty     Initial quantity.
     * @param expDate Expiration date in string format.
     * @return A success or error message indicating the result.
     */
    public static String addNewMedicine(int medId, String name, int qty, String expDate) {
        if (drugIDCounter >= RxID.length) {
            return "Inventory is full. Cannot add new medicine.";
        }
        // Check for duplicate Med ID
        for (int i = 0; i < drugIDCounter; i++) {
            if (RxID[i] == medId) {
                return "Error: Medicine ID " + medId + " already exists for " + mednames[i] + ".";
            }
        }

        // Add new medicine data
        RxID[drugIDCounter] = medId;
        mednames[drugIDCounter] = name;
        quantity[drugIDCounter] = qty;
        exp_date[drugIDCounter] = expDate;
        drugIDCounter++;

        saveInventoryToFile(); // Persist changes
        return "Medicine '" + name + "' successfully added to Inventory!";
    }

    /**
     * Removes a medicine from the inventory by its ID.
     * Shifts arrays to fill the gap left by the removed medicine.
     *
     * @param medIdToRemove The ID of the medicine to remove.
     * @return A success or error message indicating the result.
     */
    public static String removeMedicine(int medIdToRemove) {
        for (int i = 0; i < drugIDCounter; i++) {
            if (RxID[i] == medIdToRemove) {
                String removedMedName = mednames[i];
                // Shift elements left to remove the entry
                for (int j = i; j < drugIDCounter - 1; j++) {
                    RxID[j] = RxID[j + 1];
                    mednames[j] = mednames[j + 1];
                    quantity[j] = quantity[j + 1];
                    exp_date[j] = exp_date[j + 1];
                }
                // Clear last entry and update counter
                RxID[drugIDCounter - 1] = 0;
                mednames[drugIDCounter - 1] = null;
                quantity[drugIDCounter - 1] = 0;
                exp_date[drugIDCounter - 1] = null;
                drugIDCounter--;

                saveInventoryToFile(); // Persist changes
                return "Medicine '" + removedMedName + "' (ID: " + medIdToRemove + ") successfully removed from inventory!";
            }
        }
        return "Medicine ID " + medIdToRemove + " not found for removal.";
    }

    /**
     * Prepares inventory data in a format suitable for table display.
     *
     * @return A two-dimensional Object array containing inventory data.
     */
    public static Object[][] getInventoryForTable() {
        Object[][] data = new Object[drugIDCounter][4];
        for (int i = 0; i < drugIDCounter; i++) {
            data[i][0] = RxID[i];
            data[i][1] = mednames[i];
            data[i][2] = quantity[i];
            data[i][3] = exp_date[i];
        }
        return data;
    }

    /**
     * Returns the column names for the inventory table.
     *
     * @return An array of column names.
     */
    public static String[] getInventoryColumnNames() {
        return new String[]{"Med_ID", "Med_Name", "Quantity", "Expiration Date"};
    }

    /**
     * Checks whether the inventory is empty.
     *
     * @return true if there are no medicines in inventory, false otherwise.
     */
    public static boolean isInventoryEmpty() {
        return drugIDCounter == 0;
    }

    // --- Sales Log Methods ---

    /**
     * Retrieves the medicine name by its ID.
     *
     * @param medId The medicine ID.
     * @return The name of the medicine, or "Unknown Medicine" if not found.
     */
    public static String getMedicineNameById(int medId) {
        for (int i = 0; i < drugIDCounter; i++) {
            if (RxID[i] == medId) {
                return mednames[i];
            }
        }
        return "Unknown Medicine";
    }

    /**
     * Logs a sale transaction: reduces inventory and records sale details.
     *
     * @param medId      The ID of the medicine sold.
     * @param reducedQty The quantity sold.
     * @param dateTime   The date and time of the sale.
     * @return A success or error message indicating the result.
     */
    public static String logSaleTransaction(int medId, int reducedQty, String dateTime) {
        for (int i = 0; i < drugIDCounter; i++) {
            if (RxID[i] == medId) {
                if (quantity[i] >= reducedQty) {
                    quantity[i] -= reducedQty;

                    // Add sale record if space available
                    if (soldIDCounter >= sold_med_id.length) return "Sales log is full.";

                    sold_med_id[soldIDCounter] = medId;
                    qua_sold[soldIDCounter] = reducedQty;
                    date_time[soldIDCounter] = dateTime;
                    soldIDCounter++;

                    // Save updated inventory and sales log
                    saveInventoryToFile();
                    saveSalesLogToFile();

                    return "Sale logged successfully for Med_ID " + medId + ". Inventory updated.";
                } else {
                    return "Error: Not enough stock for " + mednames[i] + " (ID: " + medId + "). Available: " + quantity[i];
                }
            }
        }
        return "Error: Medicine ID " + medId + " not found in inventory.";
    }

    /**
     * Prepares sales log data in a format suitable for table display.
     *
     * @return A two-dimensional Object array containing sales log data.
     */
    public static Object[][] getSalesLogForTable() {
        Object[][] data = new Object[soldIDCounter][4]; // includes medicine name
        for (int i = 0; i < soldIDCounter; i++) {
            int medId = sold_med_id[i];
            data[i][0] = medId;
            data[i][1] = getMedicineNameById(medId);
            data[i][2] = qua_sold[i];
            data[i][3] = date_time[i];
        }
        return data;
    }

    /**
     * Returns the column names for the sales log table.
     *
     * @return An array of column names.
     */
    public static String[] getSalesLogColumnNames() {
        return new String[]{"Med_ID Sold", "Medicine Name", "Quantity Sold", "Date & Time"};
    }

    // --- File IO Methods ---

    /**
     * Saves the current inventory data to the inventory file.
     * Each line contains Med_ID, Med_Name, Quantity, and Expiration Date, separated by commas.
     */
    public static void saveInventoryToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(INVENTORY_FILE))) {
            for (int i = 0; i < drugIDCounter; i++) {
                writer.write(RxID[i] + "," + mednames[i] + "," + quantity[i] + "," + exp_date[i]);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error writing inventory to file.");
            e.printStackTrace();
        }
    }

    /**
     * Loads inventory data from the inventory file.
     * Populates the arrays and updates the drugIDCounter.
     * If the file is not found, starts with an empty inventory.
     */
    public static void loadInventoryFromFile() {
        try (BufferedReader reader = new BufferedReader(new FileReader(INVENTORY_FILE))) {
            String line;
            drugIDCounter = 0;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", 4);
                if (parts.length == 4) {
                    RxID[drugIDCounter] = Integer.parseInt(parts[0]);
                    mednames[drugIDCounter] = parts[1];
                    quantity[drugIDCounter] = Integer.parseInt(parts[2]);
                    exp_date[drugIDCounter] = parts[3];
                    drugIDCounter++;
                }
            }
        } catch (IOException e) {
            System.out.println("Inventory file not found. Starting with empty inventory.");
        }
    }

    /**
     * Saves the sales log data to the sales log file.
     * Each line contains Med_ID Sold, Quantity Sold, and Date & Time, separated by commas.
     */
    public static void saveSalesLogToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(SALES_LOG_FILE))) {
            for (int i = 0; i < soldIDCounter; i++) {
                writer.write(sold_med_id[i] + "," + qua_sold[i] + "," + date_time[i]);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error writing sales log to file.");
            e.printStackTrace();
        }
    }

    /**
     * Loads sales log data from the sales log file.
     * Populates the arrays and updates the soldIDCounter.
     * If the file is not found, starts with an empty sales log.
     */
    public static void loadSalesLogFromFile() {
        try (BufferedReader reader = new BufferedReader(new FileReader(SALES_LOG_FILE))) {
            String line;
            soldIDCounter = 0;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", 3);
                if (parts.length == 3) {
                    sold_med_id[soldIDCounter] = Integer.parseInt(parts[0]);
                    qua_sold[soldIDCounter] = Integer.parseInt(parts[1]);
                    date_time[soldIDCounter] = parts[2];
                    soldIDCounter++;
                }
            }
        } catch (IOException e) {
            System.out.println("Sales log file not found. Starting with empty log.");
        }
    }
}