package hospital.service;

import hospital.util.Input;

public class ReportService {
    private final PatientService patients;
    private final DoctorService doctors;
    private final AppointmentService appointments;
    private final BedService beds;
    private final BillingService bills;
    private final AccountingService accounting;

    public ReportService(
            PatientService patients,
            DoctorService doctors,
            AppointmentService appointments,
            BedService beds,
            BillingService bills,
            AccountingService accounting) {
        this.patients = patients;
        this.doctors = doctors;
        this.appointments = appointments;
        this.beds = beds;
        this.bills = bills;
        this.accounting = accounting;
    }

    public void show() {
        int occupied = 0, available = 0;
        for (String[] row : beds.rows())
            if (row.length >= 4) {
                if ("Occupied".equalsIgnoreCase(row[3])) occupied++;
                if ("Available".equalsIgnoreCase(row[3])) available++;
            }
        double revenue = accounting.totalRevenue(), expenses = accounting.totalExpenses();
        Input.println("\n========== HOSPITAL REPORT ==========");
        Input.println("Total Patients       : " + patients.all().size());
        Input.println("Total Doctors        : " + doctors.all().size());
        Input.println("Total Appointments   : " + appointments.all().size());
        Input.println("Occupied Beds        : " + occupied);
        Input.println("Available Beds       : " + available);
        Input.printf(
                "Total Revenue        : %.2f%nTotal Expenses       : %.2f%nNet Revenue          :"
                        + " %.2f%nOutstanding Bills    : %.2f%n",
                revenue, expenses, revenue - expenses, bills.totalDue());
        Input.println("=====================================");
    }
}
