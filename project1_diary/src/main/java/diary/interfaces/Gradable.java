package diary.interfaces;

/**
 * Interfejs dla obiektów, które mogą otrzymywać oceny.
 */
public interface Gradable {
    void addGrade(String subject, double grade);
    double getAverageGrade();
    void printGrades();
}
