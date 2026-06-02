package diary.model;

import java.io.Serializable;

/**
 * Abstrakcyjna klasa bazowa dla wszystkich osób w systemie.
 */
public abstract class Person implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String id;
    protected String firstName;
    protected String lastName;
    protected String email;

    public Person(String id, String firstName, String lastName, String email) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    public Person(String id, String firstName, String lastName) {
        this(id, firstName, lastName, "");
    }

    public String getId() { return id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public abstract String getRole();

    public abstract String toFileString();

    @Override
    public String toString() {
        return String.format("[%s] %s %s (%s)", id, firstName, lastName, getRole());
    }
}
