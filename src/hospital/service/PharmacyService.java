package hospital.service;

import hospital.util.*;

import java.util.*;

public class PharmacyService extends TableService {
    public PharmacyService() {
        super("data/medicines.csv", "M", "Medicine", "Name", "Price", "Quantity");
    }

    /** Returns the medicine row (ID, name, price, quantity), or null when the ID is unknown. */
    public String[] findMedicine(String id) {
        for (String[] row : rows()) if (row.length >= 4 && row[0].equalsIgnoreCase(id)) return row;
        return null;
    }

    public void dispense() {
        String id = Input.text("Medicine ID: ");
        int sold = Input.number("Quantity to dispense: ");
        List<String[]> updated = new ArrayList<>();
        boolean found = false;
        for (String[] row : rows()) {
            if (row.length >= 4 && row[0].equalsIgnoreCase(id)) {
                try {
                    int stock = Integer.parseInt(row[3]);
                    if (sold <= 0 || sold > stock) {
                        Input.reject("Insufficient stock.");
                        return;
                    }
                    row[3] = String.valueOf(stock - sold);
                    found = true;
                } catch (NumberFormatException e) {
                    Input.reject("Invalid stock data.");
                    return;
                }
            }
            updated.add(row);
        }
        if (found) CsvUtil.writeAll(file, updated);
        if (found) Input.println("Medicine dispensed.");
        else Input.reject("Medicine not found.");
    }

    public void updateStock() {
        String id = Input.text("Medicine ID: ");
        int quantity = Input.number("New quantity: ");
        List<String[]> updated = new ArrayList<>();
        boolean found = false;
        for (String[] row : rows()) {
            if (row.length >= 4 && row[0].equalsIgnoreCase(id)) {
                row[3] = String.valueOf(quantity);
                found = true;
            }
            updated.add(row);
        }
        if (found) CsvUtil.writeAll(file, updated);
        if (found) Input.println("Stock updated.");
        else Input.reject("Medicine not found.");
    }
}
