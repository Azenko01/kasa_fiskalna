package diary;

import diary.exceptions.InvalidGradeException;
import diary.exceptions.StudentNotFoundException;
import diary.exceptions.TaskNotFoundException;
import diary.model.*;
import diary.service.DiaryService;
import diary.util.ConsoleHelper;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Collection;
import java.util.List;
import java.util.Scanner;

/**
 * Punkt wejścia aplikacji – Dzienniczek Ucznia.
 * Aplikacja konsolowa demonstrująca zasady OOP w Javie.
 */
public class Main {

    private static final DiaryService service = new DiaryService();
    private static final Scanner scanner = new Scanner(System.in);
    private static final String DATA_FILE = "dzienniczek.txt";

    public static void main(String[] args) {
        ConsoleHelper.printHeader("DZIENNICZEK UCZNIA  v1.0");
        System.out.println("  System zarządzania zadaniami i ocenami");

        // Próba wczytania danych z pliku
        service.loadFromFile(DATA_FILE);
        if (service.getAllStudents().isEmpty()) {
            loadSampleData();
        }

        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = ConsoleHelper.readLine("Twój wybór");
            running = handleMainMenu(choice);
        }

        // Zapis przed wyjściem
        service.saveToFile(DATA_FILE);
        System.out.println("\nDo widzenia!");
    }

    // ========== MENU GŁÓWNE ==========

    private static void printMainMenu() {
        ConsoleHelper.printHeader("MENU GŁÓWNE");
        System.out.println("  1. Zarządzanie uczniami");
        System.out.println("  2. Zarządzanie ocenami");
        System.out.println("  3. Zarządzanie zadaniami");
        System.out.println("  4. Nauczyciele");
        System.out.println("  5. Raporty i statystyki");
        System.out.println("  6. Zapis / Odczyt danych");
        System.out.println("  0. Wyjście");
    }

    private static boolean handleMainMenu(String choice) {
        return switch (choice) {
            case "1" -> { studentsMenu(); yield true; }
            case "2" -> { gradesMenu(); yield true; }
            case "3" -> { tasksMenu(); yield true; }
            case "4" -> { teachersMenu(); yield true; }
            case "5" -> { reportsMenu(); yield true; }
            case "6" -> { fileMenu(); yield true; }
            case "0" -> false;
            default -> { ConsoleHelper.printError("Nieznana opcja."); yield true; }
        };
    }

    // ========== UCZNIOWIE ==========

    private static void studentsMenu() {
        boolean back = false;
        while (!back) {
            ConsoleHelper.printHeader("ZARZĄDZANIE UCZNIAMI");
            System.out.println("  1. Lista wszystkich uczniów");
            System.out.println("  2. Dodaj ucznia");
            System.out.println("  3. Usuń ucznia");
            System.out.println("  4. Szczegóły ucznia");
            System.out.println("  5. Filtruj po klasie");
            System.out.println("  0. Powrót");
            String choice = ConsoleHelper.readLine("Twój wybór");
            switch (choice) {
                case "1" -> listAllStudents();
                case "2" -> addStudent();
                case "3" -> removeStudent();
                case "4" -> studentDetails();
                case "5" -> filterByClass();
                case "0" -> back = true;
                default -> ConsoleHelper.printError("Nieznana opcja.");
            }
        }
    }

    private static void listAllStudents() {
        ConsoleHelper.printSection("LISTA UCZNIÓW");
        Collection<Student> students = service.getAllStudents();
        if (students.isEmpty()) {
            ConsoleHelper.printWarning("Brak uczniów w systemie.");
            return;
        }
        int i = 1;
        for (Student s : students) {
            System.out.printf("  %2d. %s%n", i++, s);
        }
        ConsoleHelper.pause();
    }

    private static void addStudent() {
        ConsoleHelper.printSection("DODAJ UCZNIA");
        String firstName = ConsoleHelper.readLine("Imię");
        String lastName  = ConsoleHelper.readLine("Nazwisko");
        String email     = ConsoleHelper.readLine("E-mail (opcjonalnie)");
        String cls       = ConsoleHelper.readLine("Klasa (np. 3A)");

        Student s = service.addStudent(firstName, lastName, email, cls);
        ConsoleHelper.printSuccess("Dodano ucznia: " + s.getFullName() + " [ID: " + s.getId() + "]");
        ConsoleHelper.pause();
    }

    private static void removeStudent() {
        ConsoleHelper.printSection("USUŃ UCZNIA");
        String id = ConsoleHelper.readLine("ID ucznia");
        if (service.removeStudent(id)) {
            ConsoleHelper.printSuccess("Usunięto ucznia o ID: " + id);
        } else {
            ConsoleHelper.printError("Nie znaleziono ucznia o ID: " + id);
        }
        ConsoleHelper.pause();
    }

    private static void studentDetails() {
        ConsoleHelper.printSection("SZCZEGÓŁY UCZNIA");
        String id = ConsoleHelper.readLine("ID ucznia");
        try {
            Student s = service.getStudent(id);
            System.out.println();
            System.out.println(ConsoleHelper.BOLD + "  Imię i nazwisko: " + ConsoleHelper.RESET + s.getFullName());
            System.out.println(ConsoleHelper.BOLD + "  ID:              " + ConsoleHelper.RESET + s.getId());
            System.out.println(ConsoleHelper.BOLD + "  Klasa:           " + ConsoleHelper.RESET + s.getSchoolClass());
            System.out.println(ConsoleHelper.BOLD + "  E-mail:          " + ConsoleHelper.RESET + s.getEmail());
            System.out.println(ConsoleHelper.BOLD + "  Śr. ocen:        " + ConsoleHelper.RESET + s.getAverageGrade());

            ConsoleHelper.printSection("Oceny");
            s.printGrades();

            ConsoleHelper.printSection("Zadania oczekujące");
            List<Task> pending = s.getPendingTasks();
            if (pending.isEmpty()) System.out.println("  Brak zadań oczekujących.");
            else pending.forEach(t -> System.out.println("  " + t));

            ConsoleHelper.printSection("Zadania ukończone");
            List<Task> completed = s.getCompletedTasks();
            if (completed.isEmpty()) System.out.println("  Brak ukończonych zadań.");
            else completed.forEach(t -> System.out.println("  " + t));

            List<Task> overdue = service.getOverdueTasks(id);
            if (!overdue.isEmpty()) {
                ConsoleHelper.printSection("Zadania PRZETERMINOWANE");
                overdue.forEach(t -> System.out.println(ConsoleHelper.RED + "  " + t + ConsoleHelper.RESET));
            }
        } catch (StudentNotFoundException e) {
            ConsoleHelper.printError(e.getMessage());
        }
        ConsoleHelper.pause();
    }

    private static void filterByClass() {
        ConsoleHelper.printSection("FILTRUJ PO KLASIE");
        String cls = ConsoleHelper.readLine("Klasa");
        List<Student> list = service.getStudentsByClass(cls);
        if (list.isEmpty()) {
            ConsoleHelper.printWarning("Brak uczniów w klasie: " + cls);
        } else {
            list.forEach(s -> System.out.println("  " + s));
        }
        ConsoleHelper.pause();
    }

    // ========== OCENY ==========

    private static void gradesMenu() {
        boolean back = false;
        while (!back) {
            ConsoleHelper.printHeader("ZARZĄDZANIE OCENAMI");
            System.out.println("  1. Dodaj ocenę");
            System.out.println("  2. Pokaż oceny ucznia");
            System.out.println("  0. Powrót");
            String choice = ConsoleHelper.readLine("Twój wybór");
            switch (choice) {
                case "1" -> addGrade();
                case "2" -> showGrades();
                case "0" -> back = true;
                default -> ConsoleHelper.printError("Nieznana opcja.");
            }
        }
    }

    private static void addGrade() {
        ConsoleHelper.printSection("DODAJ OCENĘ");
        String id      = ConsoleHelper.readLine("ID ucznia");
        String subject = ConsoleHelper.readLine("Przedmiot");
        double grade   = ConsoleHelper.readDouble("Ocena (1.0 - 6.0)");
        try {
            service.addGrade(id, subject, grade);
            ConsoleHelper.printSuccess("Dodano ocenę " + grade + " z " + subject);
        } catch (StudentNotFoundException e) {
            ConsoleHelper.printError(e.getMessage());
        } catch (InvalidGradeException e) {
            ConsoleHelper.printError(e.getMessage());
        }
        ConsoleHelper.pause();
    }

    private static void showGrades() {
        ConsoleHelper.printSection("OCENY UCZNIA");
        String id = ConsoleHelper.readLine("ID ucznia");
        try {
            Student s = service.getStudent(id);
            System.out.println("  Oceny ucznia: " + s.getFullName());
            s.printGrades();
        } catch (StudentNotFoundException e) {
            ConsoleHelper.printError(e.getMessage());
        }
        ConsoleHelper.pause();
    }

    // ========== ZADANIA ==========

    private static void tasksMenu() {
        boolean back = false;
        while (!back) {
            ConsoleHelper.printHeader("ZARZĄDZANIE ZADANIAMI");
            System.out.println("  1. Dodaj zadanie");
            System.out.println("  2. Zmień status zadania");
            System.out.println("  3. Lista zadań ucznia");
            System.out.println("  4. Przeterminowane zadania");
            System.out.println("  0. Powrót");
            String choice = ConsoleHelper.readLine("Twój wybór");
            switch (choice) {
                case "1" -> addTask();
                case "2" -> changeTaskStatus();
                case "3" -> listStudentTasks();
                case "4" -> listOverdueTasks();
                case "0" -> back = true;
                default -> ConsoleHelper.printError("Nieznana opcja.");
            }
        }
    }

    private static void addTask() {
        ConsoleHelper.printSection("DODAJ ZADANIE");
        String studentId = ConsoleHelper.readLine("ID ucznia");
        String title     = ConsoleHelper.readLine("Tytuł zadania");
        String desc      = ConsoleHelper.readLine("Opis (opcjonalnie)");
        String subject   = ConsoleHelper.readLine("Przedmiot");
        String dateStr   = ConsoleHelper.readLine("Termin (YYYY-MM-DD)");
        System.out.println("  Priorytet: 1=Niski  2=Średni  3=Wysoki");
        int prioNum = ConsoleHelper.readInt("Priorytet");

        try {
            LocalDate dueDate = LocalDate.parse(dateStr);
            Task.Priority prio = switch (prioNum) {
                case 1 -> Task.Priority.LOW;
                case 3 -> Task.Priority.HIGH;
                default -> Task.Priority.MEDIUM;
            };
            Task task = service.addTask(studentId, title, desc, subject, dueDate, prio);
            ConsoleHelper.printSuccess("Dodano zadanie: " + task.getId() + " – " + task.getTitle());
        } catch (DateTimeParseException e) {
            ConsoleHelper.printError("Nieprawidłowy format daty. Użyj: YYYY-MM-DD");
        } catch (StudentNotFoundException e) {
            ConsoleHelper.printError(e.getMessage());
        }
        ConsoleHelper.pause();
    }

    private static void changeTaskStatus() {
        ConsoleHelper.printSection("ZMIEŃ STATUS ZADANIA");
        String studentId = ConsoleHelper.readLine("ID ucznia");
        String taskId    = ConsoleHelper.readLine("ID zadania");
        System.out.println("  Status: 1=Oczekujące  2=W toku  3=Ukończone");
        int statusNum = ConsoleHelper.readInt("Nowy status");
        try {
            Task.Status status = switch (statusNum) {
                case 2 -> Task.Status.IN_PROGRESS;
                case 3 -> Task.Status.COMPLETED;
                default -> Task.Status.PENDING;
            };
            service.setTaskStatus(studentId, taskId, status);
            ConsoleHelper.printSuccess("Zmieniono status zadania " + taskId);
        } catch (StudentNotFoundException | TaskNotFoundException e) {
            ConsoleHelper.printError(e.getMessage());
        }
        ConsoleHelper.pause();
    }

    private static void listStudentTasks() {
        ConsoleHelper.printSection("ZADANIA UCZNIA");
        String id = ConsoleHelper.readLine("ID ucznia");
        try {
            Student s = service.getStudent(id);
            List<Task> tasks = s.getTasks();
            if (tasks.isEmpty()) {
                ConsoleHelper.printWarning("Brak zadań.");
            } else {
                tasks.forEach(t -> System.out.println("  " + t));
            }
        } catch (StudentNotFoundException e) {
            ConsoleHelper.printError(e.getMessage());
        }
        ConsoleHelper.pause();
    }

    private static void listOverdueTasks() {
        ConsoleHelper.printSection("PRZETERMINOWANE ZADANIA");
        String id = ConsoleHelper.readLine("ID ucznia");
        try {
            List<Task> overdue = service.getOverdueTasks(id);
            if (overdue.isEmpty()) {
                ConsoleHelper.printSuccess("Brak przeterminowanych zadań!");
            } else {
                overdue.forEach(t -> System.out.println(ConsoleHelper.RED + "  " + t + ConsoleHelper.RESET));
            }
        } catch (StudentNotFoundException e) {
            ConsoleHelper.printError(e.getMessage());
        }
        ConsoleHelper.pause();
    }

    // ========== NAUCZYCIELE ==========

    private static void teachersMenu() {
        boolean back = false;
        while (!back) {
            ConsoleHelper.printHeader("NAUCZYCIELE");
            System.out.println("  1. Lista nauczycieli");
            System.out.println("  2. Dodaj nauczyciela");
            System.out.println("  0. Powrót");
            String choice = ConsoleHelper.readLine("Twój wybór");
            switch (choice) {
                case "1" -> {
                    ConsoleHelper.printSection("LISTA NAUCZYCIELI");
                    Collection<Teacher> teachers = service.getAllTeachers();
                    if (teachers.isEmpty()) ConsoleHelper.printWarning("Brak nauczycieli.");
                    else teachers.forEach(t -> System.out.println("  " + t));
                    ConsoleHelper.pause();
                }
                case "2" -> {
                    String fn = ConsoleHelper.readLine("Imię");
                    String ln = ConsoleHelper.readLine("Nazwisko");
                    String em = ConsoleHelper.readLine("E-mail");
                    String su = ConsoleHelper.readLine("Przedmiot");
                    Teacher t = service.addTeacher(fn, ln, em, su);
                    ConsoleHelper.printSuccess("Dodano: " + t.getFullName());
                    ConsoleHelper.pause();
                }
                case "0" -> back = true;
            }
        }
    }

    // ========== RAPORTY ==========

    private static void reportsMenu() {
        boolean back = false;
        while (!back) {
            ConsoleHelper.printHeader("RAPORTY I STATYSTYKI");
            System.out.println("  1. Top 5 uczniów (najwyższe średnie)");
            System.out.println("  2. Statystyki klas");
            System.out.println("  0. Powrót");
            String choice = ConsoleHelper.readLine("Twój wybór");
            switch (choice) {
                case "1" -> {
                    ConsoleHelper.printSection("TOP 5 UCZNIÓW");
                    List<Student> top = service.getTopStudents(5);
                    if (top.isEmpty()) ConsoleHelper.printWarning("Brak danych.");
                    else {
                        int rank = 1;
                        for (Student s : top) {
                            System.out.printf("  %d. %-25s  śr: %.2f%n",
                                    rank++, s.getFullName(), s.getAverageGrade());
                        }
                    }
                    ConsoleHelper.pause();
                }
                case "2" -> {
                    ConsoleHelper.printSection("STATYSTYKI PO KLASACH");
                    service.getAllStudents().stream()
                            .map(Student::getSchoolClass)
                            .distinct()
                            .sorted()
                            .forEach(cls -> {
                                List<Student> cl = service.getStudentsByClass(cls);
                                double avg = cl.stream()
                                        .mapToDouble(Student::getAverageGrade)
                                        .average().orElse(0.0);
                                System.out.printf("  Klasa %-5s: %2d uczniów, śr. ocen: %.2f%n",
                                        cls, cl.size(), avg);
                            });
                    ConsoleHelper.pause();
                }
                case "0" -> back = true;
            }
        }
    }

    // ========== PLIKI ==========

    private static void fileMenu() {
        ConsoleHelper.printHeader("ZAPIS / ODCZYT");
        System.out.println("  1. Zapisz do pliku");
        System.out.println("  2. Wczytaj z pliku");
        System.out.println("  0. Powrót");
        String choice = ConsoleHelper.readLine("Twój wybór");
        switch (choice) {
            case "1" -> {
                service.saveToFile(DATA_FILE);
                ConsoleHelper.pause();
            }
            case "2" -> {
                service.loadFromFile(DATA_FILE);
                ConsoleHelper.pause();
            }
        }
    }

    // ========== DANE PRZYKŁADOWE ==========

    private static void loadSampleData() {
        ConsoleHelper.printSection("Ładowanie danych przykładowych...");

        // Uczniowie
        Student s1 = service.addStudent("Anna",    "Kowalska",  "anna@szkola.pl",  "3A");
        Student s2 = service.addStudent("Marcin",  "Wiśniewski","marcin@szkola.pl","3A");
        Student s3 = service.addStudent("Katarzyna","Nowak",    "kasia@szkola.pl", "2B");
        Student s4 = service.addStudent("Piotr",   "Zając",     "piotr@szkola.pl", "2B");
        Student s5 = service.addStudent("Zofia",   "Lewandowska","zofia@szkola.pl","3A");

        // Nauczyciel
        Teacher t1 = service.addTeacher("Jan", "Malinowski", "j.malinowski@szkola.pl", "Matematyka");
        t1.addManagedClass("3A");
        t1.addManagedClass("2B");

        // Oceny
        try {
            service.addGrade(s1.getId(), "Matematyka", 5.0);
            service.addGrade(s1.getId(), "Matematyka", 4.5);
            service.addGrade(s1.getId(), "Język polski", 5.0);
            service.addGrade(s1.getId(), "Historia", 4.0);

            service.addGrade(s2.getId(), "Matematyka", 3.0);
            service.addGrade(s2.getId(), "Matematyka", 3.5);
            service.addGrade(s2.getId(), "Język polski", 4.0);

            service.addGrade(s3.getId(), "Matematyka", 6.0);
            service.addGrade(s3.getId(), "Fizyka", 5.5);
            service.addGrade(s3.getId(), "Chemia", 5.0);

            service.addGrade(s4.getId(), "Matematyka", 2.0);
            service.addGrade(s4.getId(), "Język polski", 3.0);

            service.addGrade(s5.getId(), "Matematyka", 4.0);
            service.addGrade(s5.getId(), "Biologia", 5.0);
            service.addGrade(s5.getId(), "Chemia", 4.5);

        } catch (Exception e) {
            System.out.println("Błąd ocen: " + e.getMessage());
        }

        // Zadania
        try {
            service.addTask(s1.getId(), "Rozwiązać równania kwadratowe",
                    "Zadania z podręcznika str. 45", "Matematyka",
                    LocalDate.now().plusDays(3), Task.Priority.HIGH);
            service.addTask(s1.getId(), "Wypracowanie o Mickiewiczu",
                    "Język polski", LocalDate.now().plusDays(7));

            service.addTask(s2.getId(), "Powtórzyć działania na ułamkach",
                    "Matematyka", LocalDate.now().minusDays(2)); // przeterminowane

            service.addTask(s3.getId(), "Laboratorium z fizyki",
                    "Sprawozdanie z doświadczenia", "Fizyka",
                    LocalDate.now().plusDays(5), Task.Priority.HIGH);

            service.addTask(s4.getId(), "Lektura obowiązkowa",
                    "Język polski", LocalDate.now().plusDays(14));

            // Oznacz jedno jako ukończone
            service.completeTask(s1.getId(), s1.getTasks().get(0).getId());

        } catch (Exception e) {
            System.out.println("Błąd zadań: " + e.getMessage());
        }

        ConsoleHelper.printSuccess("Załadowano dane przykładowe.");
    }
}
