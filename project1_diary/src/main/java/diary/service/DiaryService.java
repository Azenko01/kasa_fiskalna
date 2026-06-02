package diary.service;

import diary.exceptions.InvalidGradeException;
import diary.exceptions.StudentNotFoundException;
import diary.exceptions.TaskNotFoundException;
import diary.interfaces.Saveable;
import diary.model.*;

import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Główna klasa serwisowa zarządzająca dzienniczkiem.
 * Implementuje Saveable – zapis/odczyt danych z pliku.
 */
public class DiaryService implements Saveable {

    private final Map<String, Student> students;
    private final Map<String, Teacher> teachers;
    private int taskCounter = 1;
    private int studentCounter = 1;

    public DiaryService() {
        this.students = new LinkedHashMap<>();
        this.teachers = new LinkedHashMap<>();
    }

    // ---- Zarządzanie uczniami ----

    public Student addStudent(String firstName, String lastName,
                              String email, String schoolClass) {
        String id = "STU" + String.format("%03d", studentCounter++);
        Student s = new Student(id, firstName, lastName, email, schoolClass);
        students.put(id, s);
        return s;
    }

    public Student addStudent(String firstName, String lastName, String schoolClass) {
        return addStudent(firstName, lastName, "", schoolClass);
    }

    public Student getStudent(String id) throws StudentNotFoundException {
        Student s = students.get(id);
        if (s == null) throw new StudentNotFoundException(id);
        return s;
    }

    public boolean removeStudent(String id) {
        return students.remove(id) != null;
    }

    public Collection<Student> getAllStudents() {
        return Collections.unmodifiableCollection(students.values());
    }

    public List<Student> getStudentsByClass(String schoolClass) {
        return students.values().stream()
                .filter(s -> s.getSchoolClass().equalsIgnoreCase(schoolClass))
                .collect(Collectors.toList());
    }

    // ---- Zarządzanie nauczycielami ----

    public Teacher addTeacher(String firstName, String lastName,
                              String email, String subject) {
        String id = "TCH" + String.format("%03d", teachers.size() + 1);
        Teacher t = new Teacher(id, firstName, lastName, email, subject);
        teachers.put(id, t);
        return t;
    }

    public Collection<Teacher> getAllTeachers() {
        return Collections.unmodifiableCollection(teachers.values());
    }

    // ---- Oceny ----

    public void addGrade(String studentId, String subject, double grade)
            throws StudentNotFoundException, InvalidGradeException {
        Student s = getStudent(studentId);
        s.addGradeChecked(subject, grade);
    }

    public List<Student> getTopStudents(int n) {
        return students.values().stream()
                .sorted((a, b) -> Double.compare(b.getAverageGrade(), a.getAverageGrade()))
                .limit(n)
                .collect(Collectors.toList());
    }

    // ---- Zadania ----

    public Task addTask(String studentId, String title, String description,
                        String subject, LocalDate dueDate, Task.Priority priority)
            throws StudentNotFoundException {
        Student s = getStudent(studentId);
        String taskId = "TASK" + String.format("%04d", taskCounter++);
        Task task = new Task(taskId, title, description, subject, dueDate, priority);
        s.addTask(task);
        return task;
    }

    public Task addTask(String studentId, String title, String subject, LocalDate dueDate)
            throws StudentNotFoundException {
        return addTask(studentId, title, "", subject, dueDate, Task.Priority.MEDIUM);
    }

    public void completeTask(String studentId, String taskId)
            throws StudentNotFoundException, TaskNotFoundException {
        Student s = getStudent(studentId);
        Task task = s.getTasks().stream()
                .filter(t -> t.getId().equals(taskId))
                .findFirst()
                .orElseThrow(() -> new TaskNotFoundException(taskId));
        task.setStatus(Task.Status.COMPLETED);
    }

    public void setTaskStatus(String studentId, String taskId, Task.Status status)
            throws StudentNotFoundException, TaskNotFoundException {
        Student s = getStudent(studentId);
        Task task = s.getTasks().stream()
                .filter(t -> t.getId().equals(taskId))
                .findFirst()
                .orElseThrow(() -> new TaskNotFoundException(taskId));
        task.setStatus(status);
    }

    public List<Task> getOverdueTasks(String studentId) throws StudentNotFoundException {
        Student s = getStudent(studentId);
        return s.getTasks().stream().filter(Task::isOverdue).collect(Collectors.toList());
    }

    // ---- Zapis / Odczyt (Saveable) ----

    @Override
    public void saveToFile(String filename) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.println("# Dzienniczek uczniów – plik danych");
            pw.println("# Wygenerowano: " + LocalDate.now());
            pw.println();

            // Uczniowie
            for (Student s : students.values()) {
                pw.println(s.toFileString());
                // Oceny
                for (Map.Entry<String, List<Double>> entry : s.getGradesMap().entrySet()) {
                    for (double g : entry.getValue()) {
                        pw.println("GRADE;" + s.getId() + ";" + entry.getKey() + ";" + g);
                    }
                }
                // Zadania
                for (Task t : s.getTasks()) {
                    pw.println("TASK;" + s.getId() + ";" + t.toFileString());
                }
            }

            // Nauczyciele
            for (Teacher t : teachers.values()) {
                pw.println(t.toFileString());
            }

            System.out.println("✓ Dane zapisano do pliku: " + filename);
        } catch (IOException e) {
            System.out.println("✗ Błąd zapisu: " + e.getMessage());
        }
    }

    @Override
    public void loadFromFile(String filename) {
        File file = new File(filename);
        if (!file.exists()) {
            System.out.println("✗ Plik nie istnieje: " + filename);
            return;
        }

        students.clear();
        teachers.clear();
        studentCounter = 1;

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] parts = line.split(";", -1);
                switch (parts[0]) {
                    case "STUDENT" -> {
                        // STUDENT;id;firstName;lastName;email;schoolClass
                        Student s = new Student(parts[1], parts[2], parts[3], parts[4], parts[5]);
                        students.put(parts[1], s);
                        int num = Integer.parseInt(parts[1].replace("STU", ""));
                        if (num >= studentCounter) studentCounter = num + 1;
                    }
                    case "TEACHER" -> {
                        Teacher t = new Teacher(parts[1], parts[2], parts[3], parts[4], parts[5]);
                        teachers.put(parts[1], t);
                    }
                    case "GRADE" -> {
                        // GRADE;studentId;subject;grade
                        Student s = students.get(parts[1]);
                        if (s != null) s.addGrade(parts[2], Double.parseDouble(parts[3]));
                    }
                    case "TASK" -> {
                        // TASK;studentId;taskFileString
                        Student s = students.get(parts[1]);
                        if (s != null) {
                            // rebuild task string without prefix TASK;studentId;
                            String taskStr = line.substring(parts[0].length() + 1 + parts[1].length() + 1);
                            try {
                                Task t = Task.fromFileString(taskStr);
                                s.addTask(t);
                                int tNum = Integer.parseInt(t.getId().replace("TASK", ""));
                                if (tNum >= taskCounter) taskCounter = tNum + 1;
                            } catch (Exception e) {
                                System.out.println("Pominięto błędne zadanie: " + e.getMessage());
                            }
                        }
                    }
                }
            }
            System.out.println("✓ Dane wczytano z pliku: " + filename);
        } catch (IOException e) {
            System.out.println("✗ Błąd odczytu: " + e.getMessage());
        }
    }
}
