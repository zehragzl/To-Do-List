package Tasks;

public class Task implements Comparable<Task> {
    private String description;
    private boolean isCompleted;
    private int priority;


    public Task(String description, int priority){
        this.description = description;
        this.priority = priority;
        this.isCompleted = false;
    }


    public String getDescription() {
    return description;
}


public void markAsDone() {
    this.isCompleted = true;
}

public String toFileString() {

    String status = isCompleted ? "X" : " ";
    return description + " " + status;
}

    @Override
    public int compareTo(Task other) {
        return Integer.compare(other.priority, this.priority);
    }



    @Override
    public String toString(){
        if(isCompleted){
            return  description + "  X";
        }
        else {
            return description;
        }
    }
}