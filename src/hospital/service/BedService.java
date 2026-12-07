package hospital.service;

import hospital.util.*;

import java.util.*;

public class BedService extends TableService {
    private final PatientService patients;

    public BedService(PatientService patients) {
        super("data/beds.csv", "B", "Bed", "Ward", "Bed number", "Status", "Patient ID");
        this.patients = patients;
    }

    public void assign() {
        String id = Input.text("Bed ID: "), patient = Input.text("Patient ID: ");
        if (!patients.exists(patient)) {
            Input.reject("Patient not found.");
            return;
        }
        List<String[]> updated = new ArrayList<>();
        boolean found = false;
        for (String[] row : rows()) {
            if (row.length >= 5 && row[0].equalsIgnoreCase(id)) {
                if (!"Available".equalsIgnoreCase(row[3])) {
                    Input.reject("Bed is not available.");
                    return;
                }
                row[3] = "Occupied";
                row[4] = patient;
                found = true;
            }
            updated.add(row);
        }
        if (found) CsvUtil.writeAll(file, updated);
        if (found) Input.println("Bed assigned.");
        else Input.reject("Bed not found.");
    }

    public void release() {
        String id = Input.text("Bed ID: ");
        List<String[]> updated = new ArrayList<>();
        boolean found = false;
        for (String[] row : rows()) {
            if (row.length >= 5 && row[0].equalsIgnoreCase(id)) {
                row[3] = "Available";
                row[4] = "-";
                found = true;
            }
            updated.add(row);
        }
        if (found) CsvUtil.writeAll(file, updated);
        if (found) Input.println("Bed released.");
        else Input.reject("Bed not found.");
    }

    public void available() {
        List<String[]> found = new ArrayList<>();
        for (String[] row : rows())
            if (row.length >= 4 && "Available".equalsIgnoreCase(row[3])) found.add(row);
        print(found);
    }
}
