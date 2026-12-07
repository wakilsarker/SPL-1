# CarePlus — Hospital Management System

A Core Java SPL-1 project with Swing and console interfaces. It requires JDK 17 or later. No database, Maven, framework, or external library is required.

## Run

From the project folder:

```bash
find src -name "*.java" -print | xargs javac -d bin
java -cp bin hospital.Main
```

You can also run `hospital.Main` from IntelliJ. Set the working directory to the project folder so it opens the existing `data/*.csv` files.

Choose **Open Standalone** for local access. For server access, start the login server and enter your credentials in the sign-in window. Choose a department from the left sidebar, then click an action. Forms open beside the records table. A validation error keeps the form open and preserves your entries. To save a prescription with multiple medicines, use **Add Another Medicine** in the prescription form.

## Share records across two PCs

Use the same CarePlus version on both computers. Choose one computer to host the shared `data/` folder. Start the server from that copy of the project and keep its terminal open:

```bash
find src -name "*.java" -print | xargs javac -d bin
java -cp bin hospital.Main server
```

On each computer, run the Swing app with `java -cp bin hospital.Main` (compile first), or run `hospital.Main` in IntelliJ. Enter the host computer’s **local IP address** in **Server host**, leave **Server port** at `5050`, and click **Connect to Login Server**. The host computer itself can use `127.0.0.1`. If the other computer cannot connect, check that both are on the same network and that the host firewall allows incoming TCP connections on port `5050`.

Use a different account on each computer. The first server launch creates `data/users.csv` with the demo accounts `admin/admin123`, `doctor/doctor123`, and `reception/reception123` if the file is empty. Each account can have one active session.

In the **Shared workspace**, both computers read and save records on the server. Click the relevant **View** action to see changes another user saved. The server processes record operations one at a time. **Open Standalone** uses the current computer’s local CSV files.

The shared connection is plain TCP. Use this demo on a trusted local network with sample records.

The console commands are still available. `java -cp bin hospital.Main standalone` opens the terminal menu. `java -cp bin hospital.Main client [host] [port]` signs in before opening the same terminal menu. Both console modes work with local CSV files.

Appointment scheduling also prevents an active doctor or patient from being booked twice at the same date and time. Cancelled appointments no longer reserve their slot.

The program stores its persistent data in `data/*.csv`. It includes a preloaded pharmacy catalogue of 100 medicines. Doctors can use **Prescription Management → Make Prescription & Health Report** to create one linked health report and one or more prescription lines for a patient. Updating a health report preserves every version in `data/medical_record_history.csv`.

## Structure

- `hospital.gui` — Swing windows, forms, and records tables
- `hospital.menu` — the list of hospital actions shared with Swing and the console menu
- `hospital.service` — application logic and CSV operations
- `hospital.model` — domain classes (`Patient`, `Doctor`, `Appointment`)
- `hospital.network` — sign-in and shared workspace requests over TCP
- `hospital.util` — reusable CSV, input, and ID utilities

To follow a feature through the code, start at `HospitalActions`, find its button or menu label, and follow the service method listed beside it. `Input` handles how the console and Swing supply values and display results.

## Automated tests

Run from a desktop session:

```bash
./scripts/test-careplus.sh
```

The script exercises the Swing controls and the console. It also starts a server in its own working directory, connects two Swing clients, and checks shared records, simultaneous saves, and disconnect behavior. All tests use temporary CSV files.
