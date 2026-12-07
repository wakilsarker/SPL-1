package hospital.util;

import java.util.List;
import java.util.Scanner;
import java.util.function.Function;

/** The console is the default. Swing supplies a dialogue for one service call at a time. */
public final class Input {
    private static final Scanner CONSOLE = new Scanner(System.in);
    private static final ThreadLocal<Dialogue> ACTIVE = new ThreadLocal<>();

    private Input() {}

    public interface Dialogue {
        String read(String label);

        void message(String message);

        void records(List<String> columns, List<String[]> rows, String emptyMessage);

        void reject(String message);
    }

    public static void runWith(Dialogue dialogue, Runnable action) {
        Dialogue previous = ACTIVE.get();
        ACTIVE.set(dialogue);
        try {
            action.run();
        } finally {
            if (previous == null) ACTIVE.remove();
            else ACTIVE.set(previous);
        }
    }

    public static String text(String label) {
        Dialogue dialogue = ACTIVE.get();
        if (dialogue != null) return dialogue.read(label).trim();
        System.out.print(label);
        return CONSOLE.nextLine().trim();
    }

    public static int number(String label) {
        while (true) {
            try {
                return Integer.parseInt(text(label));
            } catch (NumberFormatException e) {
                reject("Please enter a whole number.");
            }
        }
    }

    public static double amount(String label) {
        while (true) {
            try {
                return Double.parseDouble(text(label));
            } catch (NumberFormatException e) {
                reject("Please enter a valid number.");
            }
        }
    }

    public static void pause() {
        text("Press Enter to continue...");
    }

    public static void println(String message) {
        Dialogue dialogue = ACTIVE.get();
        if (dialogue == null) System.out.println(message);
        else dialogue.message(message);
    }

    public static void printf(String format, Object... values) {
        Dialogue dialogue = ACTIVE.get();
        if (dialogue == null) System.out.printf(format, values);
        else dialogue.message(String.format(format, values).stripTrailing());
    }

    public static void reject(String message) {
        Dialogue dialogue = ACTIVE.get();
        if (dialogue == null) System.out.println(message);
        else dialogue.reject(message);
    }

    public static <T> void table(
            List<String> columns,
            List<T> rows,
            String emptyMessage,
            Function<T, String[]> toRow,
            Function<T, String> toText) {
        Dialogue dialogue = ACTIVE.get();
        if (dialogue != null) {
            dialogue.records(columns, rows.stream().map(toRow).toList(), emptyMessage);
        } else if (rows.isEmpty()) {
            System.out.println(emptyMessage);
        } else {
            for (T row : rows) System.out.println(toText.apply(row));
        }
    }
}
