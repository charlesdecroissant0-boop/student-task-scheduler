import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Task implements Comparable<Task> {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static int nextId = 1;

    private final int id;
    private String title;
    private String subject;
    private LocalDate dueDate;
    private Priority priority;
    private boolean completed;

    public enum Priority { HIGH, MEDIUM, LOW }

    public Task(String title, String subject, LocalDate dueDate, Priority priority) {
        this.id = nextId++;
        this.title = title;
        this.subject = subject;
        this.dueDate = dueDate;
        this.priority = priority;
        this.completed = false;
    }

    // Package-private constructor for loading from CSV
    Task(int id, String title, String subject, LocalDate dueDate, Priority priority, boolean completed) {
        this.id = id;
        this.title = title;
        this.subject = subject;
        this.dueDate = dueDate;
        this.priority = priority;
        this.completed = completed;
        if (id >= nextId) nextId = id + 1;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    @Override
    public int compareTo(Task other) {
        int dateCmp = this.dueDate.compareTo(other.dueDate);
        if (dateCmp != 0) return dateCmp;
        return other.priority.compareTo(this.priority); // HIGH first
    }

    public String toCSV() {
        return String.join(",",
            String.valueOf(id),
            escape(title),
            escape(subject),
            dueDate.format(DATE_FMT),
            priority.name(),
            String.valueOf(completed)
        );
    }

    public static Task fromCSV(String line) {
        String[] parts = parseCSV(line);
        if (parts.length != 6) throw new IllegalArgumentException("Invalid CSV line: " + line);
        int id = Integer.parseInt(parts[0]);
        String title = unescape(parts[1]);
        String subject = unescape(parts[2]);
        LocalDate dueDate = LocalDate.parse(parts[3], DATE_FMT);
        Priority priority = Priority.valueOf(parts[4]);
        boolean completed = Boolean.parseBoolean(parts[5]);
        return new Task(id, title, subject, dueDate, priority, completed);
    }

    private static String[] parseCSV(String line) {
        // Simple CSV parse: split on comma, but handle quoted fields
        return line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
    }

    private static String escape(String s) {
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private static String unescape(String s) {
        if (s.startsWith("\"") && s.endsWith("\"")) {
            return s.substring(1, s.length() - 1).replace("\"\"", "\"");
        }
        return s;
    }

    @Override
    public String toString() {
        String status = completed ? "[x]" : "[ ]";
        return String.format("%s #%-3d %-20s %-12s %s %s",
            status, id, truncate(title, 20), subject, dueDate, priority);
    }

    private static String truncate(String s, int max) {
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }
}