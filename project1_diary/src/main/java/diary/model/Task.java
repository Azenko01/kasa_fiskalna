package diary.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Klasa reprezentująca zadanie ucznia.
 */
public class Task implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public enum Priority { LOW, MEDIUM, HIGH }
    public enum Status { PENDING, IN_PROGRESS, COMPLETED }

    private final String id;
    private String title;
    private String description;
    private String subject;
    private LocalDate dueDate;
    private Priority priority;
    private Status status;

    // Konstruktor pełny
    public Task(String id, String title, String description, String subject,
                LocalDate dueDate, Priority priority) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.subject = subject;
        this.dueDate = dueDate;
        this.priority = priority;
        this.status = Status.PENDING;
    }

    // Konstruktor skrócony (przeciążenie)
    public Task(String id, String title, String subject, LocalDate dueDate) {
        this(id, title, "", subject, dueDate, Priority.MEDIUM);
    }

    // Konstruktor minimalny (przeciążenie)
    public Task(String id, String title, String subject) {
        this(id, title, "", subject, LocalDate.now().plusDays(7), Priority.LOW);
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public boolean isOverdue() {
        return status != Status.COMPLETED && LocalDate.now().isAfter(dueDate);
    }

    public boolean isCompleted() {
        return status == Status.COMPLETED;
    }

    @Override
    public String toString() {
        String overdueMarker = isOverdue() ? " [PRZETERMINOWANE]" : "";
        return String.format("[%s] %s | Przedmiot: %s | Termin: %s | Priorytet: %s | Status: %s%s",
                id, title, subject, dueDate.format(FORMATTER),
                priorityToPolish(priority), statusToPolish(status), overdueMarker);
    }

    public String toFileString() {
        return id + ";" + title + ";" + description + ";" + subject + ";"
                + dueDate.toString() + ";" + priority.name() + ";" + status.name();
    }

    public static Task fromFileString(String line) {
        String[] parts = line.split(";", -1);
        if (parts.length < 7) throw new IllegalArgumentException("Nieprawidłowy format danych zadania.");
        Task task = new Task(
                parts[0], parts[1], parts[2], parts[3],
                LocalDate.parse(parts[4]),
                Priority.valueOf(parts[5])
        );
        task.setStatus(Status.valueOf(parts[6]));
        return task;
    }

    private String priorityToPolish(Priority p) {
        return switch (p) {
            case LOW -> "Niski";
            case MEDIUM -> "Średni";
            case HIGH -> "Wysoki";
        };
    }

    private String statusToPolish(Status s) {
        return switch (s) {
            case PENDING -> "Oczekujące";
            case IN_PROGRESS -> "W toku";
            case COMPLETED -> "Ukończone";
        };
    }
}
