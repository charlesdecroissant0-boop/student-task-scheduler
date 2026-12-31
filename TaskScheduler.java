import java.time.LocalDate;
import java.util.List;

public class TaskScheduler {
    private final TaskService service;

    public TaskScheduler(TaskService service) {
        this.service = service;
    }

    public void run() {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║     STUDENT TASK SCHEDULER          ║");
        System.out.println("╚══════════════════════════════════════╝");

        while (true) {
            printMainMenu();
            int choice = InputHelper.readIntInRange("Choose option: ", 1, 8);

            switch (choice) {
                case 1 -> addTask();
                case 2 -> listTasksMenu();
                case 3 -> markComplete();
                case 4 -> deleteTask();
                case 5 -> printTasks("OVERDUE TASKS", service.getOverdue());
                case 6 -> printTasks("DUE TODAY", service.getDueToday());
                case 7 -> printTasks("DUE THIS WEEK", service.getDueThisWeek());
                case 8 -> {
                    System.out.println("Goodbye!");
                    return;
                }
            }
        }
    }

    private void printMainMenu() {
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("1. Add new task");
        System.out.println("2. List tasks (with filters)");
        System.out.println("3. Mark task complete");
        System.out.println("4. Delete task");
        System.out.println("5. Show overdue tasks");
        System.out.println("6. Show tasks due today");
        System.out.println("7. Show tasks due this week");
        System.out.println("8. Exit");
    }

    private void addTask() {
        System.out.println("\n--- ADD TASK ---");
        String title = InputHelper.readNonEmptyString("Title: ");
        String subject = InputHelper.readNonEmptyString("Subject: ");
        LocalDate dueDate = InputHelper.readDate("Due date");
        Task.Priority priority = InputHelper.readPriority("Priority");

        Task task = service.addTask(title, subject, dueDate, priority);
        System.out.printf("Task added! ID: #%d%n", task.getId());
    }

    private void listTasksMenu() {
        System.out.println("\n--- FILTER ---");
        System.out.println("1. All tasks");
        System.out.println("2. Active only");
        System.out.println("3. Completed only");
        System.out.println("4. Overdue");
        System.out.println("5. Due today");
        System.out.println("6. Due this week");
        System.out.println("7. Back");

        int choice = InputHelper.readIntInRange("Choose filter: ", 1, 7);
        TaskService.Filter filter = switch (choice) {
            case 1 -> TaskService.Filter.ALL;
            case 2 -> TaskService.Filter.ACTIVE;
            case 3 -> TaskService.Filter.COMPLETED;
            case 4 -> TaskService.Filter.OVERDUE;
            case 5 -> TaskService.Filter.TODAY;
            case 6 -> TaskService.Filter.THIS_WEEK;
            default -> null;
        };

        if (filter != null) {
            printTasks(filter.name(), service.listTasks(filter));
        }
    }

    private void markComplete() {
        System.out.println("\n--- MARK COMPLETE ---");
        int id = InputHelper.readInt("Task ID: ");
        if (service.completeTask(id)) {
            System.out.println("Task marked complete!");
        } else {
            System.out.println("Task not found or already completed.");
        }
    }

    private void deleteTask() {
        System.out.println("\n--- DELETE TASK ---");
        int id = InputHelper.readInt("Task ID: ");
        Task task = service.findById(id);
        if (task == null) {
            System.out.println("Task not found.");
            return;
        }
        System.out.println("Task: " + task);
        if (InputHelper.readYesNo("Delete this task?")) {
            service.deleteTask(id);
            System.out.println("Task deleted.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    private void printTasks(String title, List<Task> tasks) {
        System.out.println("\n--- " + title + " ---");
        if (tasks.isEmpty()) {
            System.out.println("(no tasks)");
        } else {
            for (Task t : tasks) {
                System.out.println(t);
            }
        }
    }

    public static void main(String[] args) {
        TaskRepository repo = new TaskRepository();
        TaskService service = new TaskService(repo);
        new TaskScheduler(service).run();
    }
}