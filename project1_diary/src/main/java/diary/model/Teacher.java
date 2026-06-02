package diary.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Klasa reprezentująca nauczyciela – dziedziczy po Person.
 * Demonstracja dziedziczenia wielopoziomowego.
 */
public class Teacher extends Person {
    private static final long serialVersionUID = 1L;

    private String subject;
    private final List<String> managedClasses;

    public Teacher(String id, String firstName, String lastName,
                   String email, String subject) {
        super(id, firstName, lastName, email);
        this.subject = subject;
        this.managedClasses = new ArrayList<>();
    }

    public Teacher(String id, String firstName, String lastName, String subject) {
        this(id, firstName, lastName, "", subject);
    }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public void addManagedClass(String className) {
        managedClasses.add(className);
    }

    public List<String> getManagedClasses() { return managedClasses; }

    @Override
    public String getRole() { return "Nauczyciel"; }

    @Override
    public String toFileString() {
        return "TEACHER;" + id + ";" + firstName + ";" + lastName + ";" + email + ";" + subject;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s %s | Przedmiot: %s | Klasy: %s",
                id, firstName, lastName, subject, managedClasses);
    }
}
