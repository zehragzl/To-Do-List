package Tasks;

/**
 * Represents a single task in the To-Do List application.
 * Each task has a description, priority level, and completion status.
 * Tasks are comparable based on their priority for sorting purposes.
 * 
 * @author Zehra Güzel
 * @version 2.0
 */
public class Task implements Comparable<Task> {
    
    /**
     * Priority levels for tasks.
     * HIGH = 3 (most urgent), MEDIUM = 2, LOW = 1 (least urgent)
     */
    public enum Priority {
        LOW(1, "Low", "🟢"),
        MEDIUM(2, "Medium", "🟡"),
        HIGH(3, "High", "🔴");
        
        private final int value;
        private final String label;
        private final String icon;
        
        Priority(int value, String label, String icon) {
            this.value = value;
            this.label = label;
            this.icon = icon;
        }
        
        public int getValue() { return value; }
        public String getLabel() { return label; }
        public String getIcon() { return icon; }
        
        public static Priority fromValue(int value) {
            for (Priority p : values()) {
                if (p.value == value) return p;
            }
            return MEDIUM;
        }
    }
    
    private String description;
    private boolean isCompleted;
    private Priority priority;

    /**
     * Creates a new task with the specified description and priority.
     * 
     * @param description The task description
     * @param priority The priority level (1=Low, 2=Medium, 3=High)
     */
    public Task(String description, int priority) {
        this.description = description;
        this.priority = Priority.fromValue(priority);
        this.isCompleted = false;
    }
    
    /**
     * Creates a new task with Priority enum.
     * 
     * @param description The task description
     * @param priority The Priority enum value
     */
    public Task(String description, Priority priority) {
        this.description = description;
        this.priority = priority;
        this.isCompleted = false;
    }

    /**
     * Gets the task description.
     * @return The description of this task
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Gets the priority of this task.
     * @return The Priority enum value
     */
    public Priority getPriority() {
        return priority;
    }
    
    /**
     * Checks if the task is completed.
     * @return true if completed, false otherwise
     */
    public boolean isCompleted() {
        return isCompleted;
    }

    /**
     * Marks this task as completed.
     */
    public void markAsDone() {
        this.isCompleted = true;
    }
    
    /**
     * Toggles the completion status of this task.
     */
    public void toggleComplete() {
        this.isCompleted = !this.isCompleted;
    }

    /**
     * Converts the task to a string format suitable for file storage.
     * Format: description|priority|completed
     * 
     * @return A string representation for file storage
     */
    public String toFileString() {
        return description + "|" + priority.getValue() + "|" + (isCompleted ? "1" : "0");
    }
    
    /**
     * Creates a Task from a file string format.
     * 
     * @param line The line from file in format: description|priority|completed
     * @return A new Task object, or null if parsing fails
     */
    public static Task fromFileString(String line) {
        try {
            String[] parts = line.split("\\|");
            if (parts.length >= 3) {
                String desc = parts[0];
                int priority = Integer.parseInt(parts[1]);
                boolean completed = parts[2].equals("1");
                
                Task task = new Task(desc, priority);
                if (completed) task.markAsDone();
                return task;
            }
        } catch (Exception e) {
            System.err.println("Error parsing task: " + line);
        }
        return null;
    }

    /**
     * Compares tasks based on priority (higher priority first).
     */
    @Override
    public int compareTo(Task other) {
        return Integer.compare(other.priority.getValue(), this.priority.getValue());
    }

    /**
     * Returns a user-friendly string representation of the task.
     */
    @Override
    public String toString() {
        String status = isCompleted ? " ✓" : "";
        return priority.getIcon() + " " + description + status;
    }
}