package hospital.service;

import hospital.model.Patient;
import hospital.util.*;

import java.util.*;

public class PatientService {
    public static final String FILE = "data/patients.csv";

    public void register() {
        Patient patient =
                new Patient(
                        IdGenerator.next(FILE, "P"),
                        Input.text("Name: "),
                        Input.number("Age: "),
                        Input.text("Gender: "),
                        Input.text("Blood group: "),
                        Input.text("Phone: "),
                        Input.text("Address: "));
        CsvUtil.append(FILE, patient.toCsv());
        Input.println("Patient registered. ID: " + patient.getId());
    }

    public List<Patient> all() {
        List<Patient> patients = new ArrayList<>();
        for (String[] row : CsvUtil.read(FILE))
            if (row.length >= 7)
                try {
                    patients.add(Patient.from(row));
                } catch (NumberFormatException ignored) {
                }
        return patients;
    }

    public Patient find(String id) {
        for (Patient patient : all()) if (patient.getId().equalsIgnoreCase(id)) return patient;
        return null;
    }

    public boolean exists(String id) {
        return find(id) != null;
    }

    public void view() {
        print(all());
    }

    public void search() {
        String term = Input.text("Patient ID or name: ").toLowerCase();
        List<Patient> found = new ArrayList<>();
        for (Patient patient : all())
            if (patient.getId().toLowerCase().contains(term)
                    || patient.getName().toLowerCase().contains(term)) found.add(patient);
        print(found);
    }

    public void update() {
        String id = Input.text("Patient ID to update: ");
        Patient old = find(id);
        if (old == null) {
            Input.reject("Patient not found.");
            return;
        }
        Patient replacement =
                new Patient(
                        old.getId(),
                        Input.text("New name: "),
                        Input.number("New age: "),
                        Input.text("New gender: "),
                        Input.text("New blood group: "),
                        Input.text("New phone: "),
                        Input.text("New address: "));
        List<String[]> rows = new ArrayList<>();
        for (Patient patient : all())
            rows.add(patient.getId().equalsIgnoreCase(id) ? replacement.toCsv() : patient.toCsv());
        CsvUtil.writeAll(FILE, rows);
        Input.println("Patient updated.");
    }

    public void delete() {
        String id = Input.text("Patient ID to delete: ");
        List<String[]> rows = new ArrayList<>();
        boolean removed = false;
        for (Patient patient : all())
            if (patient.getId().equalsIgnoreCase(id)) removed = true;
            else rows.add(patient.toCsv());
        CsvUtil.writeAll(FILE, rows);
        if (removed) Input.println("Patient deleted.");
        else Input.reject("Patient not found.");
    }

    private void print(List<Patient> rows) {
        Input.table(
                List.of("ID", "Name", "Age", "Gender", "Blood group", "Phone", "Address"),
                rows,
                "No patient found.",
                Patient::toCsv,
                Patient::toString);
    }
}
