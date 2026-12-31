import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class TaskService {
    private final TaskRepository repo;
    private List<Task> tasks;

    public TaskService(TaskRepository repo) {
        this.repo = repo;
        this.tasks = repo.loadAll();
    }

    public Task addTask(String title, String subject, LocalDate dueDate, Task.Priority priority) {
        Task task = new Task(title, subject, dueDate, priority);
        tasks.add(task);
        save();
        return task;
    }

    public List<Task> listTasks(Filter filter) {
        LocalDate today = LocalDate.now();
        LocalDate weekEnd = today.plusDays(7);

        return tasks.stream()
            .filter(t -> matchesFilter(t, filter, today, weekEnd))
            .sorted()
            .collect(Collectors.toList());
    }

    private boolean matchesFilter(Task t, Filter filter, LocalDate today, LocalDate weekEnd) {
        switch (filter) {
            case ALL: return true;
            case ACTIVE: return !t.isCompleted();
            case COMPLETED: return t.isCompleted();
            case OVERDUE: return !t.isCompleted() && t.getDueDate().isBefore(today);
            case TODAY: return !t.isCompleted() && t.getDueDate().equals(today);
            case THIS_WEEK: return !t.isCompleted() && !t.getDueDate().isBefore(today) && !t.getDueDate().isAfter(weekEnd);
            default: return true;
        }
    }

    public boolean completeTask(int id) {
        Task task = findById(id);
        if (task != null && !task.isCompleted()) {
            task.setCompleted(true);
            save();
            return true;
        }
        return false;
    }

    public boolean deleteTask(int id) {
        Task task = findById(id);
        if (task != null) {
            tasks.remove(task);
            save();
            return true;
        }
        return false;
    }

    public Task findById(int id) {
        return tasks.stream().filter(t -> t.getId() == id).findFirst().orElse(null);
    }

    public List<Task> getOverdue() { return listTasks(Filter.OVERDUE); }
    public List<Task> getDueToday() { return listTasks(Filter.TODAY); }
    public List<Task> getDueThisWeek() { return listTasks(Filter.THIS_WEEK); }

    private void save() { repo.saveAll(tasks); }

    public enum Filter { ALL, ACTIVE, COMPLETED, OVERDUE, TODAY, THIS_WEEK }
}