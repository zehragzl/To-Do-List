package Tasks;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.io.*;

/**
 * Manages a collection of Task objects.
 * Provides functionality to add, remove, complete, save, and load tasks.
 * Tasks are automatically sorted by priority when displayed.
 * 
 * @author Zehra Güzel
 * @version 2.0
 */
public class TaskManager {
    
    private List<Task> tasks;
    private static final String FILE_PATH = "tasks.txt";

    /**
     * Creates a new TaskManager and loads existing tasks from file.
     */
    public TaskManager() {
        tasks = new ArrayList<>();
        loadTasks();
    }

    /**
     * Adds a new task with the specified description and priority.
     * Automatically saves to file after adding.
     * 
     * @param description The task description
     * @param priority The priority level (1=Low, 2=Medium, 3=High)
     */
    public void addTask(String description, int priority) {
        tasks.add(new Task(description, priority));
        saveTasks();
    }
    
    /**
     * Adds a new task with Priority enum.
     * 
     * @param description The task description
     * @param priority The Priority enum value
     */
    public void addTask(String description, Task.Priority priority) {
        tasks.add(new Task(description, priority));
        saveTasks();
    }

    /**
     * Displays all tasks in the console, sorted by priority.
     */
    public void showTaskList() {
        Collections.sort(tasks);
        int index = 1;
        for (Task task : tasks) {
            System.out.println(index + " : " + task);
            index++;
        }
    }

    /**
     * Marks a task as completed based on its description.
     * 
     * @param description The description of the task to complete
     */
    public void completeTask(String description) {
        for (Task task : tasks) {
            if (task.getDescription().equals(description)) {
                task.markAsDone();
                saveTasks();
                return;
            }
        }
    }

    /**
     * Removes a task based on its description.
     * 
     * @param description The description of the task to remove
     */
    public void removeTask(String description) {
        for (Task task : tasks) {
            if (task.getDescription().equals(description)) {
                tasks.remove(task);
                saveTasks();
                return;
            }
        }
    }

    /**
     * Saves all tasks to the file.
     * Each task is stored in the format: description|priority|completed
     */
    public void saveTasks() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
            for (Task task : tasks) {
                writer.write(task.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving tasks: " + e.getMessage());
        }
    }

    /**
     * Loads tasks from the file.
     * Clears existing tasks and loads fresh from file.
     */
    public void loadTasks() {
        tasks.clear();
        File file = new File(FILE_PATH);
        
        if (!file.exists()) {
            return;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    Task task = Task.fromFileString(line);
                    if (task != null) {
                        tasks.add(task);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading tasks: " + e.getMessage());
        }
    }

    /**
     * Returns the list of all tasks.
     * 
     * @return List of Task objects
     */
    public List<Task> getTasks() {
        return tasks;
    }
    
    /**
     * Returns the number of tasks.
     * 
     * @return The total number of tasks
     */
    public int getTaskCount() {
        return tasks.size();
    }
    
    /**
     * Returns the number of completed tasks.
     * 
     * @return The number of completed tasks
     */
    public int getCompletedCount() {
        int count = 0;
        for (Task task : tasks) {
            if (task.isCompleted()) count++;
        }
        return count;
    }
}
