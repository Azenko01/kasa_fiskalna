package diary.interfaces;

import diary.model.Task;
import java.util.List;

/**
 * Interfejs dla obiektów posiadających zadania.
 */
public interface Taskable {
    void addTask(Task task);
    void removeTask(String taskId);
    List<Task> getTasks();
    List<Task> getCompletedTasks();
    List<Task> getPendingTasks();
}
