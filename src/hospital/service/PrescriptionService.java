package hospital.service;

import hospital.util.CsvUtil;
import hospital.util.IdGenerator;
import hospital.util.Input;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

public class PrescriptionService extends TableService {
    private final PatientService patients;
    private final DoctorService doctors;
    private final PharmacyService pharmacy;
    private final MedicalRecordService records;

    private record PrescribedMedicine(String id, String name, String dosage, String instructions) {}

    public PrescriptionService(
            PatientService patients,
            DoctorService doctors,
            PharmacyService pharmacy,
            MedicalRecordService records) {
        super(
                "data/prescriptions.csv",
                "PR",
                "Prescription",
                "Patient ID",
                "Doctor ID",
                "Date",
                "Medicine ID",
                "Medicine",
                "Dosage",
                "Instructions");
        this.patients = patients;
        this.doctors = doctors;
        this.pharmacy = pharmacy;
        this.records = records;
    }

    /**
     * Lets a doctor create one health report and one or more prescription lines in the same
     * consultation.
     */
    public void makePrescriptionAndHealthReport() {
        String patient = Input.text("Patient ID: "), doctor = Input.text("Doctor ID: ");
        if (!patients.exists(patient) || !doctors.exists(doctor)) {
            Input.reject("Patient or doctor ID does not exist.");
            return;
        }
        String date = Input.text("Date (YYYY-MM-DD): ");
        String diagnosis = Input.text("Diagnosis: ");
        String notes = Input.text("Health report / clinical notes: ");
        int count;
        do {
            count = Input.number("Number of medicines: ");
            if (count < 1) Input.reject("Enter at least one medicine.");
        } while (count < 1);
        List<PrescribedMedicine> medicines = new ArrayList<>();
        while (medicines.size() < count) {
            String medicineId =
                    Input.text("Medicine ID (" + (medicines.size() + 1) + " of " + count + "): ");
            String[] medicine = pharmacy.findMedicine(medicineId);
            if (medicine == null) {
                Input.reject(
                        "Medicine not found. Use Pharmacy Management to view or search the medicine"
                                + " list.");
                continue;
            }
            medicines.add(
                    new PrescribedMedicine(
                            medicine[0],
                            medicine[1],
                            Input.text("Dosage: "),
                            Input.text("Instructions: ")));
        }
        StringJoiner treatment = new StringJoiner("; ");
        for (PrescribedMedicine medicine : medicines) {
            treatment.add(medicine.name() + " (" + medicine.dosage() + ")");
        }
        String reportId =
                records.createReport(patient, doctor, date, diagnosis, treatment.toString(), notes);
        for (PrescribedMedicine medicine : medicines)
            CsvUtil.append(
                    file,
                    new String[] {
                        IdGenerator.next(file, prefix),
                        patient,
                        doctor,
                        date,
                        medicine.id(),
                        medicine.name(),
                        medicine.dosage(),
                        medicine.instructions()
                    });
        Input.println(
                "Prescription saved with "
                        + medicines.size()
                        + " medicine(s). Health report ID: "
                        + reportId);
    }

    @Override
    public void add() {
        makePrescriptionAndHealthReport();
    }
}
