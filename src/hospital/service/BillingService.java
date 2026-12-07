package hospital.service;

import hospital.util.*;

import java.util.*;

public class BillingService extends TableService {
    private final PatientService patients;

    public BillingService(PatientService patients) {
        super(
                "data/bills.csv",
                "BL",
                "Bill",
                "Patient ID",
                "Date",
                "Description",
                "Amount",
                "Paid",
                "Status");
        this.patients = patients;
    }

    @Override
    public void add() {
        String patient = Input.text("Patient ID: ");
        if (!patients.exists(patient)) {
            Input.reject("Patient not found.");
            return;
        }
        double amount = Input.amount("Amount: "), paid = Input.amount("Paid amount: ");
        if (paid > amount || amount < 0 || paid < 0) {
            Input.reject("Invalid payment values.");
            return;
        }
        String status = paid == 0 ? "Unpaid" : paid == amount ? "Paid" : "Partial";
        String[] row = {
            IdGenerator.next(file, prefix),
            patient,
            Input.text("Date (YYYY-MM-DD): "),
            Input.text("Description: "),
            String.valueOf(amount),
            String.valueOf(paid),
            status
        };
        CsvUtil.append(file, row);
        Input.println("Bill created. ID: " + row[0]);
    }

    public void receivePayment() {
        String id = Input.text("Bill ID: ");
        double payment = Input.amount("Payment amount: ");
        List<String[]> updated = new ArrayList<>();
        boolean found = false;
        for (String[] row : rows()) {
            if (row.length >= 7 && row[0].equalsIgnoreCase(id)) {
                double amount = Double.parseDouble(row[4]), paid = Double.parseDouble(row[5]);
                if (payment <= 0 || paid + payment > amount) {
                    Input.reject("Payment must be positive and no more than due.");
                    return;
                }
                paid += payment;
                row[5] = String.valueOf(paid);
                row[6] = paid == amount ? "Paid" : "Partial";
                found = true;
            }
            updated.add(row);
        }
        if (found) CsvUtil.writeAll(file, updated);
        if (found) Input.println("Payment recorded.");
        else Input.reject("Bill not found.");
    }

    public double totalDue() {
        double due = 0;
        for (String[] row : rows())
            if (row.length >= 6)
                try {
                    due += Double.parseDouble(row[4]) - Double.parseDouble(row[5]);
                } catch (NumberFormatException ignored) {
                }
        return due;
    }
}
