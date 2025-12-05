import java.util.*;
import java.util.stream.Collectors;

public class TodoManager {
    private final List<Task> tasks;

    public TodoManager() {
        this.tasks = TaskSerializer.loadTasks();
    }

    public void addTask(String desc, String cat, String prio, String date, boolean remind) {
        if (!desc.trim().isEmpty()) {
            tasks.add(new Task(desc, cat, prio, date, remind));
            save();
        }
    }

    public void removeTask(int index) {
        if (index >= 0 && index < tasks.size()) {
            tasks.remove(index);
            save();
        }
    }

    public void toggleTask(int index) {
        if (index >= 0 && index < tasks.size()) {
            tasks.get(index).setComplete(!tasks.get(index).isComplete());
            save();
        }
    }

    public void editTask(int index, String newDesc) {
        if (index >= 0 && index < tasks.size() && !newDesc.trim().isEmpty()) {
            tasks.get(index).setDescription(newDesc);
            save();
        }
    }

    public void clearCompleted() {
        tasks.removeIf(Task::isComplete);
        save();
    }

    public void sortTasks(String criteria) {
        if (criteria.equals("Priority")) {
            tasks.sort((t1, t2) -> getPrioVal(t1.getPriority()) - getPrioVal(t2.getPriority()));
        } else if (criteria.equals("Date")) {
            tasks.sort(Comparator.comparing(Task::getDueDate));
        }
        save();
    }

    private int getPrioVal(String p) {
        if (p.equals("High")) return 1;
        if (p.equals("Med")) return 2;
        return 3;
    }

    public List<Task> searchTasks(String query) {
        if (query == null || query.isEmpty()) return tasks;
        return tasks.stream()
            .filter(t -> t.getDescription().toLowerCase().contains(query.toLowerCase()))
            .collect(Collectors.toList());
    }

    public int getPendingCount() { return (int) tasks.stream().filter(t -> !t.isComplete()).count(); }
    public int getDoneCount() { return (int) tasks.stream().filter(Task::isComplete).count(); }

    public List<Task> getAllTasks() { return tasks; }
    private void save() { TaskSerializer.saveTasks(tasks); }
}