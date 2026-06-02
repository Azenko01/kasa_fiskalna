package diary.util;

import java.util.Scanner;

/**
 * Klasa pomocnicza do obsługi wejścia/wyjścia konsoli.
 */
public class ConsoleHelper {
    private static final Scanner scanner = new Scanner(System.in);

    public static final String RESET  = "\u001B[0m";
    public static final String BOLD   = "\u001B[1m";
    public static final String GREEN  = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String CYAN   = "\u001B[36m";
    public static final String RED    = "\u001B[31m";
    public static final String BLUE   = "\u001B[34m";

    public static void printHeader(String title) {
        String line = "=".repeat(55);
        System.out.println();
        System.out.println(CYAN + line + RESET);
        System.out.println(CYAN + "  " + BOLD + title + RESET);
        System.out.println(CYAN + line + RESET);
    }

    public static void printSection(String title) {
        System.out.println();
        System.out.println(BLUE + "--- " + title + " ---" + RESET);
    }

    public static void printSuccess(String msg) {
        System.out.println(GREEN + "✓ " + msg + RESET);
    }

    public static void printError(String msg) {
        System.out.println(RED + "✗ " + msg + RESET);
    }

    public static void printWarning(String msg) {
        System.out.println(YELLOW + "⚠ " + msg + RESET);
    }

    public static String readLine(String prompt) {
        System.out.print(BOLD + prompt + RESET + ": ");
        return scanner.nextLine().trim();
    }

    public static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(BOLD + prompt + RESET + ": ");
                int val = Integer.parseInt(scanner.nextLine().trim());
                return val;
            } catch (NumberFormatException e) {
                printError("Podaj liczbę całkowitą.");
            }
        }
    }

    public static double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(BOLD + prompt + RESET + ": ");
                return Double.parseDouble(scanner.nextLine().trim().replace(",", "."));
            } catch (NumberFormatException e) {
                printError("Podaj liczbę (np. 4.5).");
            }
        }
    }

    public static void pause() {
        System.out.print(YELLOW + "\nNaciśnij Enter, aby kontynuować..." + RESET);
        scanner.nextLine();
    }
}
