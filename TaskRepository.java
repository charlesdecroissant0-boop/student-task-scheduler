import java.io.*;
import java.nio.file.*;
import java.util.*;

public class TaskRepository {
    private static final String FILENAME = "tasks.csv";
    private final Path filePath;

    public TaskRepository() {
        this.filePath = Paths.get(FILENAME);
    }

    public List<Task> loadAll() {
        List<Task> tasks = new ArrayList<>();
        if (!Files.exists(filePath)) return tasks;

        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                try {
                    tasks.add(Task.fromCSV(line));
                } catch (Exception e) {
                    System.err.println("Skipping corrupt line: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading tasks: " + e.getMessage());
        }
        return tasks;
    }

    public void saveAll(List<Task> tasks) {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            for (Task t : tasks) {
                writer.write(t.toCSV());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving tasks: " + e.getMessage());
        }
    }
}