package diary.exceptions;

/**
 * Wyjątek rzucany gdy uczeń o podanym ID nie istnieje.
 */
public class StudentNotFoundException extends Exception {
    private final String studentId;

    public StudentNotFoundException(String studentId) {
        super("Uczeń o ID '" + studentId + "' nie został znaleziony.");
        this.studentId = studentId;
    }

    public String getStudentId() {
        return studentId;
    }
}
