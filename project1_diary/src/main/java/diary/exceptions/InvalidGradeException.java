package diary.exceptions;

/**
 * Wyjątek rzucany gdy ocena jest poza dozwolonym zakresem (1.0 - 6.0).
 */
public class InvalidGradeException extends Exception {
    private final double grade;

    public InvalidGradeException(double grade) {
        super("Nieprawidłowa ocena: " + grade + ". Ocena musi być w zakresie 1.0 - 6.0.");
        this.grade = grade;
    }

    public double getGrade() {
        return grade;
    }
}
