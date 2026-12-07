package hospital.service;

import hospital.model.Doctor;
import hospital.util.*;

import java.util.*;

public class DoctorService {
    public static final String FILE = "data/doctors.csv";

    public void add() {
        Doctor doctor =
                new Doctor(
                        IdGenerator.next(FILE, "D"),
                        Input.text("Name: "),
                        Input.text("Specialization: "),
                        Input.text("Phone: "));
        CsvUtil.append(FILE, doctor.toCsv());
        Input.println("Doctor added. ID: " + doctor.getId());
    }

    public List<Doctor> all() {
        List<Doctor> doctors = new ArrayList<>();
        for (String[] row : CsvUtil.read(FILE)) if (row.length >= 4) doctors.add(Doctor.from(row));
        return doctors;
    }

    public Doctor find(String id) {
        for (Doctor doctor : all()) if (doctor.getId().equalsIgnoreCase(id)) return doctor;
        return null;
    }

    public boolean exists(String id) {
        return find(id) != null;
    }

    public void view() {
        print(all());
    }

    public void search() {
        String term = Input.text("Doctor ID, name, or specialization: ").toLowerCase();
        List<Doctor> found = new ArrayList<>();
        for (Doctor doctor : all())
            if (doctor.toString().toLowerCase().contains(term)) found.add(doctor);
        print(found);
    }

    public void update() {
        String id = Input.text("Doctor ID to update: ");
        Doctor old = find(id);
        if (old == null) {
            Input.reject("Doctor not found.");
            return;
        }
        Doctor replacement =
                new Doctor(
                        old.getId(),
                        Input.text("New name: "),
                        Input.text("New specialization: "),
                        Input.text("New phone: "));
        List<String[]> rows = new ArrayList<>();
        for (Doctor doctor : all())
            rows.add(doctor.getId().equalsIgnoreCase(id) ? replacement.toCsv() : doctor.toCsv());
        CsvUtil.writeAll(FILE, rows);
        Input.println("Doctor updated.");
    }

    public void delete() {
        String id = Input.text("Doctor ID to delete: ");
        List<String[]> rows = new ArrayList<>();
        boolean found = false;
        for (Doctor doctor : all())
            if (doctor.getId().equalsIgnoreCase(id)) found = true;
            else rows.add(doctor.toCsv());
        CsvUtil.writeAll(FILE, rows);
        if (found) Input.println("Doctor deleted.");
        else Input.reject("Doctor not found.");
    }

    private void print(List<Doctor> rows) {
        Input.table(
                List.of("ID", "Name", "Specialization", "Phone"),
                rows,
                "No doctor found.",
                Doctor::toCsv,
                Doctor::toString);
    }
}
