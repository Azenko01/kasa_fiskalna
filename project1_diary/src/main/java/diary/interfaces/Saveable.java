package diary.interfaces;

/**
 * Interfejs dla obiektów obsługujących zapis i odczyt danych.
 */
public interface Saveable {
    void saveToFile(String filename);
    void loadFromFile(String filename);
}
