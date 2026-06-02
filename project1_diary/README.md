# Dzienniczek Ucznia – Projekt 1 (Aplikacja konsolowa)
## Podstawy Programowania Obiektowego w Języku Java – Wariant II

---

## Opis projektu

Konsolowa aplikacja do zarządzania zadaniami i ocenami uczniów.
Umożliwia dodawanie uczniów, przypisywanie ocen z różnych przedmiotów,
zarządzanie zadaniami domowymi oraz generowanie raportów.
Dane są zapisywane i wczytywane z pliku tekstowego.

---

## Struktura projektu

```
project1_diary/
└── src/main/java/diary/
    ├── Main.java                          ← punkt wejścia
    ├── interfaces/
    │   ├── Gradable.java                  ← interfejs: oceny
    │   ├── Taskable.java                  ← interfejs: zadania
    │   └── Saveable.java                  ← interfejs: zapis/odczyt
    ├── model/
    │   ├── Person.java                    ← klasa abstrakcyjna
    │   ├── Student.java                   ← dziedziczy po Person
    │   ├── Teacher.java                   ← dziedziczy po Person
    │   └── Task.java                      ← model zadania
    ├── service/
    │   └── DiaryService.java              ← logika biznesowa
    ├── exceptions/
    │   ├── InvalidGradeException.java     ← własny wyjątek
    │   ├── TaskNotFoundException.java     ← własny wyjątek
    │   └── StudentNotFoundException.java  ← własny wyjątek
    └── util/
        └── ConsoleHelper.java             ← pomocnik konsoli
```

---

## Wymagania OOP – spełnione elementy

| Wymaganie                              | Implementacja                                                   |
|----------------------------------------|-----------------------------------------------------------------|
| Dziedziczenie                          | `Student extends Person`, `Teacher extends Person`              |
| Klasy abstrakcyjne                     | `Person` (abstrakcyjna), metody `getRole()`, `toFileString()`   |
| Interfejsy                             | `Gradable`, `Taskable`, `Saveable`                              |
| Polimorfizm                            | Kolekcja `Person`, wywołania przez interfejsy                   |
| Przeciążenie metod i konstruktorów     | Klasy `Task`, `Student`, `DiaryService` – wiele konstruktorów   |
| Własne wyjątki                         | `InvalidGradeException`, `TaskNotFoundException`, `StudentNotFoundException` |
| Obsługa wyjątków (try-catch)           | W `DiaryService`, `Main`, przy dodawaniu ocen i zadań           |
| Kolekcje: ArrayList, HashMap           | `grades: Map<String, List<Double>>`, `tasks: List<Task>`       |
| Zapis i odczyt z pliku                 | `DiaryService.saveToFile()` / `loadFromFile()` – plik tekstowy  |
| Interakcja konsolowa                   | Menu wielopoziomowe w `Main.java` + `ConsoleHelper`             |

---

## Jak uruchomić

### Wymagania
- Java 17+

### Kompilacja i uruchomienie

```bash
# Kompilacja wszystkich plików
find src -name "*.java" > sources.txt
javac -d out @sources.txt

# Uruchomienie
java -cp out diary.Main
```

### Lub przez IDE (IntelliJ IDEA / Eclipse)
1. Otwórz folder `project1_diary` jako projekt Java
2. Ustaw `src/main/java` jako Source Root
3. Uruchom klasę `diary.Main`

---

## Funkcje aplikacji

### Zarządzanie uczniami
- Dodawanie / usuwanie uczniów
- Przeglądanie listy i szczegółów
- Filtrowanie po klasie

### Oceny
- Dodawanie ocen z walidacją (1.0 – 6.0)
- Obliczanie średniej ogólnej i per-przedmiot
- Obsługa błędnych ocen przez `InvalidGradeException`

### Zadania
- Dodawanie zadań z priorytetem (Niski/Średni/Wysoki)
- Zmiana statusu (Oczekujące/W toku/Ukończone)
- Wykrywanie przeterminowanych zadań

### Raporty
- Ranking top 5 uczniów
- Statystyki klas

### Zapis danych
- Automatyczny zapis do `dzienniczek.txt` przy wyjściu
- Wczytywanie danych przy starcie

---

## Autor
Projekt zaliczeniowy – Podstawy Programowania Obiektowego w Języku Java
