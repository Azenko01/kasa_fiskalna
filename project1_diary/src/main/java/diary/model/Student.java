package diary.model;

import diary.exceptions.InvalidGradeException;
import diary.interfaces.Gradable;
import diary.interfaces.Taskable;

import java.util.*;

/**
 * Klasa reprezentująca ucznia – dziedziczy po Person,
 * implementuje Gradable i Taskable.
 */
public class Student extends Person implements Gradable, Taskable {
    private static final long serialVersionUID = 1L;

    private String schoolClass;
    // Mapa: przedmiot -> lista ocen
    private final Map<String, List<Double>> grades;
    private final List<Task> tasks;

    // Konstruktor pełny
    public Student(String id, String firstName, String lastName,
                   String email, String schoolClass) {
        super(id, firstName, lastName, email);
        this.schoolClass = schoolClass;
        this.grades = new HashMap<>();
        this.tasks = new ArrayList<>();
    }

    // Konstruktor bez emaila (przeciążenie)
    public Student(String id, String firstName, String lastName, String schoolClass) {
        this(id, firstName, lastName, "", schoolClass);
    }

    public String getSchoolClass() { return schoolClass; }
    public void setSchoolClass(String schoolClass) { this.schoolClass = schoolClass; }

    @Override
    public String getRole() { return "Uczeń"; }

    // ---- Gradable ----

    @Override
    public void addGrade(String subject, double grade) {
        try {
            if (grade < 1.0 || grade > 6.0) throw new InvalidGradeException(grade);
            grades.computeIfAbsent(subject, k -> new ArrayList<>()).add(grade);
        } catch (InvalidGradeException e) {
            System.out.println("BŁĄD: " + e.getMessage());
        }
    }

    /**
     * Dodaje ocenę z walidacją – wersja rzucająca wyjątek (przeciążenie).
     */
    public void addGradeChecked(String subject, double grade) throws InvalidGradeException {
        if (grade < 1.0 || grade > 6.0) throw new InvalidGradeException(grade);
        grades.computeIfAbsent(subject, k -> new ArrayList<>()).add(grade);
    }

    @Override
    public double getAverageGrade() {
        if (grades.isEmpty()) return 0.0;
        double sum = 0;
        int count = 0;
        for (List<Double> subjectGrades : grades.values()) {
            for (double g : subjectGrades) {
                sum += g;
                count++;
            }
        }
        return count == 0 ? 0.0 : Math.round((sum / count) * 100.0) / 100.0;
    }

    public double getAverageGradeForSubject(String subject) {
        List<Double> sg = grades.getOrDefault(subject, Collections.emptyList());
        if (sg.isEmpty()) return 0.0;
        return sg.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    @Override
    public void printGrades() {
        if (grades.isEmpty()) {
            System.out.println("  Brak ocen.");
            return;
        }
        for (Map.Entry<String, List<Double>> entry : grades.entrySet()) {
            double avg = entry.getValue().stream()
                    .mapToDouble(Double::doubleValue).average().orElse(0.0);
            System.out.printf("  %-20s: %s  (śr. %.2f)%n",
                    entry.getKey(),
                    entry.getValue().toString(),
                    avg);
        }
        System.out.printf("  %-20s: %.2f%n", "=== ŚREDNIA OGÓLNA ===", getAverageGrade());
    }

    public Map<String, List<Double>> getGradesMap() {
        return Collections.unmodifiableMap(grades);
    }

    // ---- Taskable ----

    @Override
    public void addTask(Task task) {
        tasks.add(task);
    }

    @Override
    public void removeTask(String taskId) {
        tasks.removeIf(t -> t.getId().equals(taskId));
    }

    @Override
    public List<Task> getTasks() {
        return Collections.unmodifiableList(tasks);
    }

    @Override
    public List<Task> getCompletedTasks() {
        return tasks.stream().filter(Task::isCompleted).toList();
    }

    @Override
    public List<Task> getPendingTasks() {
        return tasks.stream().filter(t -> !t.isCompleted()).toList();
    }

    @Override
    public String toFileString() {
        // Format: STUDENT;id;firstName;lastName;email;schoolClass
        return "STUDENT;" + id + ";" + firstName + ";" + lastName + ";" + email + ";" + schoolClass;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s %s | Klasa: %s | Śr. ocen: %.2f | Zadania: %d",
                id, firstName, lastName, schoolClass, getAverageGrade(), tasks.size());
    }
}
