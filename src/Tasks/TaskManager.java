package Tasks;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class TaskManager{
    private List<Task> tasks;
   

    public TaskManager(){
        tasks = new ArrayList<>();
    }

    public void addTask(String description, int priority){
        tasks.add(new Task(description, priority));
    }

    public void showTaskList() {
        Collections.sort(tasks);
        int index = 1;
        for (Task task : tasks) {
            System.out.println(index + " : " + task);
                index++;
        }   
    }

    public void completeTask(String description){
        for (Task task : tasks) {
            if (task.getDescription().equals(description)) {
                task.markAsDone();
            }
        }
    }

    public void removeTask(String description) {
        boolean removed = false;

        for (Task task : tasks) {
            if (task.getDescription().equals(description)) {
                tasks.remove(task);
                removed = true;
                break; 
            }
        }
    }

    public void saveTask() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("tasks.txt"))) {
            int index = 1;
            for (Task task : tasks) {
                // index ve görev bilgilerini yazıyoruz, arada noktalı virgül ile ayırabiliriz
                writer.write(index + " : " + task.toFileString());
                writer.newLine();
                index++;
            }
            System.out.println("Görevler başarıyla kaydedildi.");
        } catch (IOException e) {
            System.out.println("Dosyaya yazarken hata oluştu: " + e.getMessage());
        }
    }


    public List<Task> getTasks() {
    return tasks;
}

}

