package hospital.service;

import hospital.util.*;

import java.util.*;

/** Reusable service for small CSV tables whose first column is an ID. */
public class TableService {
    protected final String file, prefix, title;
    protected final String[] fields;

    public TableService(String file, String prefix, String title, String... fields) {
        this.file = file;
        this.prefix = prefix;
        this.title = title;
        this.fields = fields;
    }

    public List<String[]> rows() {
        return CsvUtil.read(file);
    }

    public void add() {
        String[] row = new String[fields.length + 1];
        row[0] = IdGenerator.next(file, prefix);
        for (int i = 0; i < fields.length; i++) row[i + 1] = Input.text(fields[i] + ": ");
        CsvUtil.append(file, row);
        Input.println(title + " saved. ID: " + row[0]);
    }

    public void view() {
        print(rows());
    }

    public void search() {
        String term = Input.text("Search text: ").toLowerCase();
        List<String[]> found = new ArrayList<>();
        for (String[] row : rows())
            if (String.join(" ", row).toLowerCase().contains(term)) found.add(row);
        print(found);
    }

    public void delete() {
        String id = Input.text(title + " ID to delete: ");
        List<String[]> remaining = new ArrayList<>();
        boolean found = false;
        for (String[] row : rows())
            if (row.length > 0 && row[0].equalsIgnoreCase(id)) found = true;
            else remaining.add(row);
        CsvUtil.writeAll(file, remaining);
        if (found) Input.println("Deleted.");
        else Input.reject("ID not found.");
    }

    protected void print(List<String[]> rows) {
        List<String> columns = new ArrayList<>();
        columns.add("ID");
        Collections.addAll(columns, fields);
        Input.table(
                columns,
                rows,
                "No " + title.toLowerCase() + " records found.",
                row -> row,
                this::format);
    }

    protected String format(String[] row) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < row.length && i <= fields.length; i++) {
            if (i > 0) text.append(" | ");
            text.append(i == 0 ? "ID" : fields[i - 1]).append(": ").append(row[i]);
        }
        return text.toString();
    }
}
