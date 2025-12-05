public class Task {
    private String description;
    private boolean isComplete;
    private String category; 
    private String priority;
    private String dueDate;
    private boolean hasReminder;

    public Task(String description, String category, String priority, String dueDate, boolean hasReminder) {
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.dueDate = dueDate;
        this.hasReminder = hasReminder;
        this.isComplete = false;
    }

    public Task(String description, boolean isComplete, String category, String priority, String dueDate, boolean hasReminder) {
        this.description = description;
        this.isComplete = isComplete;
        this.category = category;
        this.priority = priority;
        this.dueDate = dueDate;
        this.hasReminder = hasReminder;
    }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isComplete() { return isComplete; }
    public void setComplete(boolean complete) { isComplete = complete; }
    public String getCategory() { return category; }
    public String getPriority() { return priority; }
    public String getDueDate() { return dueDate; }
    public boolean hasReminder() { return hasReminder; }
}