package hospital.service;

import hospital.model.Appointment;
import hospital.util.*;

import java.util.*;

public class AppointmentService {
    private static final String FILE = "data/appointments.csv";
    private final PatientService patients;
    private final DoctorService doctors;

    public AppointmentService(PatientService patients, DoctorService doctors) {
        this.patients = patients;
        this.doctors = doctors;
    }

    public void schedule() {
        String patient = Input.text("Patient ID: "), doctor = Input.text("Doctor ID: ");
        if (!patients.exists(patient) || !doctors.exists(doctor)) {
            Input.reject("Patient or doctor ID does not exist.");
            return;
        }
        String date = Input.text("Date (YYYY-MM-DD): "), time = Input.text("Time (HH:MM): ");
        CsvUtil.withFileLock(
                FILE + ".lock",
                () -> {
                    String conflict = slotConflict(patient, doctor, date, time);
                    if (conflict != null) {
                        Input.reject(conflict);
                        return;
                    }
                    Appointment appointment =
                            new Appointment(
                                    IdGenerator.next(FILE, "A"),
                                    patient,
                                    doctor,
                                    date,
                                    time,
                                    "Scheduled");
                    CsvUtil.append(FILE, appointment.toCsv());
                    Input.println("Appointment scheduled. ID: " + appointment.toCsv()[0]);
                });
    }

    public List<Appointment> all() {
        List<Appointment> appointments = new ArrayList<>();
        for (String[] row : CsvUtil.read(FILE))
            if (row.length >= 6) appointments.add(Appointment.from(row));
        return appointments;
    }

    public void view() {
        print(all());
    }

    public void complete() {
        changeStatus("Completed");
    }

    public void cancel() {
        changeStatus("Cancelled");
    }

    private void changeStatus(String status) {
        String id = Input.text("Appointment ID: ");
        List<String[]> rows = new ArrayList<>();
        boolean found = false;
        for (Appointment appointment : all()) {
            String[] row = appointment.toCsv();
            if (row[0].equalsIgnoreCase(id)) {
                row[5] = status;
                found = true;
            }
            rows.add(row);
        }
        CsvUtil.writeAll(FILE, rows);
        if (found) Input.println("Status updated.");
        else Input.reject("Appointment not found.");
    }

    private String slotConflict(String patient, String doctor, String date, String time) {
        boolean doctorBusy = false, patientBusy = false;
        for (Appointment appointment : all()) {
            String[] row = appointment.toCsv();
            if (!"Scheduled".equalsIgnoreCase(row[5])
                    || !row[3].equalsIgnoreCase(date)
                    || !row[4].equalsIgnoreCase(time)) continue;
            doctorBusy |= row[2].equalsIgnoreCase(doctor);
            patientBusy |= row[1].equalsIgnoreCase(patient);
        }
        if (doctorBusy && patientBusy)
            return "The doctor and patient already have an appointment at this time.";
        if (doctorBusy) return "Doctor already has an appointment at this date and time.";
        if (patientBusy) return "Patient already has an appointment at this date and time.";
        return null;
    }

    private void print(List<Appointment> rows) {
        Input.table(
                List.of("ID", "Patient ID", "Doctor ID", "Date", "Time", "Status"),
                rows,
                "No appointments found.",
                Appointment::toCsv,
                Appointment::toString);
    }
}
