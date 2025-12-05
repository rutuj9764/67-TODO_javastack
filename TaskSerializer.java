import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class TaskSerializer {
    private static final String FILE_NAME = "tasks.json";

    public static void saveTasks(List<Task> tasks) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            writer.println("[");
            for (int i = 0; i < tasks.size(); i++) {
                Task t = tasks.get(i);
                String json = String.format("  {\"description\": \"%s\", \"isComplete\": %b, \"category\": \"%s\", \"priority\": \"%s\", \"dueDate\": \"%s\", \"hasReminder\": %b}", 
                    t.getDescription().replace("\"", "\\\""), 
                    t.isComplete(), 
                    t.getCategory(), 
                    t.getPriority(),
                    t.getDueDate() == null ? "" : t.getDueDate(),
                    t.hasReminder());
                writer.print(json);
                if (i < tasks.size() - 1) writer.println(",");
                else writer.println();
            }
            writer.println("]");
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static List<Task> loadTasks() {
        List<Task> tasks = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists()) return tasks;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains("\"description\":")) {
                    String desc = parse(line, "\"description\": \"", "\"");
                    String cat = parse(line, "\"category\": \"", "\"");
                    String prio = parse(line, "\"priority\": \"", "\"");
                    String date = parse(line, "\"dueDate\": \"", "\"");
                    boolean done = line.contains("\"isComplete\": true");
                    boolean remind = line.contains("\"hasReminder\": true");
                    
                    if (desc != null) {
                        tasks.add(new Task(desc, done, 
                            cat == null ? "General" : cat, 
                            prio == null ? "Low" : prio,
                            date == null ? "" : date,
                            remind));
                    }
                }
            }
        } catch (Exception e) { }
        return tasks;
    }

    private static String parse(String src, String start, String end) {
        int s = src.indexOf(start);
        if (s == -1) return null;
        s += start.length();
        int e = src.indexOf(end, s);
        return (e == -1) ? null : src.substring(s, e);
    }
}