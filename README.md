# Kasa Fiskalna – Projekt 2 (Aplikacja JavaFX)
## Podstawy Programowania Obiektowego w Języku Java – Wariant II

---

## Opis projektu

Graficzna aplikacja kasy fiskalnej w sklepie.
Umożliwia przeglądanie katalogu produktów, dodawanie pozycji do koszyka,
finalizowanie sprzedaży (gotówka / karta), wyświetlanie paragonów
i przeglądanie historii transakcji.

---

## Struktura projektu

```
project2_cashregister/
└── src/main/
    ├── java/cashregister/
    │   ├── CashRegisterApp.java          ← punkt wejścia (extends Application)
    │   ├── model/
    │   │   ├── Product.java              ← model produktu
    │   │   ├── CartItem.java             ← pozycja koszyka
    │   │   ├── Receipt.java              ← paragon fiskalny
    │   │   └── CashRegisterExceptions.java ← własne wyjątki
    │   ├── service/
    │   │   └── CashRegisterService.java  ← logika biznesowa, zapis/odczyt
    │   └── controller/
    │       └── MainController.java       ← cały interfejs JavaFX
    └── resources/cashregister/
        └── style.css                     ← style JavaFX CSS
```

---

## Wymagania OOP – spełnione elementy

| Wymaganie                        | Implementacja                                                          |
|----------------------------------|------------------------------------------------------------------------|
| Dziedziczenie                    | `CashRegisterApp extends Application` (JavaFX)                         |
| Polimorfizm                      | Klasy wierszy tabel (`ProductRow`, `CartItemRow`, `ReceiptRow`)        |
| Własne wyjątki                   | `ProductNotFoundException`, `EmptyCartException`, `InsufficientPaymentException`, `InvalidPriceException` |
| Obsługa wyjątków (try-catch)     | Przy płatności, dodawaniu produktów, wczytywaniu pliku                 |
| Kolekcje: HashMap, ArrayList     | `catalog: Map<String, Product>`, `cart: List<CartItem>`                |
| Zapis i odczyt z pliku           | `saveReceiptsToFile()` / `loadCatalogFromFile()` w CashRegisterService |
| GUI JavaFX                       | Tabele, przyciski, formularze, zakładki, dialogi                       |
| Przeciążenie konstruktorów       | `Product`, `CartItem` – wiele konstruktorów                            |

---

## Funkcje aplikacji

### Zakładka: Kasa
- Przeglądanie i wyszukiwanie produktów (z filtrem kategorii)
- Dodawanie produktów do koszyka (dwuklik lub przycisk)
- Zmiana ilości / usuwanie pozycji z koszyka
- Podsumowanie: suma, VAT, liczba produktów
- Finalizacja: gotówka (z resztą) lub karta
- Obsługa rabatu kwotowego
- Podgląd wygenerowanego paragonu

### Zakładka: Katalog produktów
- Pełna lista 20 produktów domyślnych (5 kategorii, różne stawki VAT)
- Dodawanie nowych produktów przez formularz
- Usuwanie produktów
- Wyświetlanie ceny netto i stawki VAT

### Zakładka: Historia paragonów
- Lista wszystkich transakcji z sesji
- Podgląd pełnego tekstu paragonu
- Zapis historii do pliku `paragony.txt`

---

## Jak uruchomić

### Wymagania
- Java 17+
- JavaFX 17+ (SDK pobierz z https://openjfx.io/)

### IntelliJ IDEA (zalecane)
1. Otwórz folder `project2_cashregister` jako projekt Java
2. Dodaj biblioteki JavaFX do projektu:
   - File → Project Structure → Libraries → ➕ → wskaż folder `lib` JavaFX SDK
3. W konfiguracji uruchomienia dodaj VM options:
   ```
   --module-path /ścieżka/do/javafx/lib --add-modules javafx.controls,javafx.fxml
   ```
4. Uruchom `cashregister.CashRegisterApp`

### Lub przez Maven/Gradle
Dodaj do `pom.xml`:
```xml
<dependency>
    <groupId>org.openjfx</groupId>
    <artifactId>javafx-controls</artifactId>
    <version>21</version>
</dependency>
```

---

## Pliki generowane przez aplikację
- `paragony.txt` – historia paragonów (zapis przy zamknięciu)
- `katalog.txt`  – katalog produktów (zapis przy zamknięciu)

---

## Autor
Projekt zaliczeniowy – Podstawy Programowania Obiektowego w Języku Java
