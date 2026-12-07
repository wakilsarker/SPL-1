package hospital.menu;

import hospital.menu.HospitalActions.Action;
import hospital.menu.HospitalActions.Department;
import hospital.util.Input;

import java.util.List;

public class MainMenu {
    private final String username;
    private final String role;
    private final List<Department> departments = HospitalActions.departments();

    public MainMenu() {
        this("Local user", "");
    }

    public MainMenu(String username, String role) {
        this.username = username;
        this.role = role;
    }

    public void start() {
        while (true) {
            title("HOSPITAL MANAGEMENT SYSTEM");
            for (int i = 0; i < departments.size(); i++) {
                System.out.println((i + 1) + ". " + departments.get(i).name());
            }
            System.out.println("0. Exit");
            int choice = Input.number("Enter choice: ");
            if (choice == 0) {
                System.out.println("Thank you for using CarePlus.");
                return;
            }
            if (choice < 1 || choice > departments.size()) {
                System.out.println("Invalid option.");
                continue;
            }
            Department department = departments.get(choice - 1);
            if (department.actions().size() == 1) {
                department.overview().run().run();
                Input.pause();
            } else {
                open(department);
            }
        }
    }

    private void open(Department department) {
        List<Action> actions = department.actions();
        while (true) {
            title(department.name().toUpperCase());
            for (int i = 0; i < actions.size(); i++) {
                System.out.println((i + 1) + ". " + actions.get(i).name());
            }
            System.out.println("0. Back");
            int choice = Input.number("Choice: ");
            if (choice == 0) return;
            if (choice > 0 && choice <= actions.size()) actions.get(choice - 1).run().run();
            else System.out.println("Invalid option.");
            Input.pause();
        }
    }

    private void title(String text) {
        String user = username + (role.isBlank() ? "" : " (" + role + ")");
        System.out.println(
                "\n========================================\n       "
                        + text
                        + "\n       User: "
                        + user
                        + "\n========================================");
    }
}
