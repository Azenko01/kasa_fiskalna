package diary.exceptions;

/**
 * Wyjątek rzucany gdy zadanie o podanym ID nie istnieje.
 */
public class TaskNotFoundException extends Exception {
    private final String taskId;

    public TaskNotFoundException(String taskId) {
        super("Zadanie o ID '" + taskId + "' nie zostało znalezione.");
        this.taskId = taskId;
    }

    public String getTaskId() {
        return taskId;
    }
}
