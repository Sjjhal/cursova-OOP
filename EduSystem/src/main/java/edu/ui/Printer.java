package edu.ui;

import edu.service.DatabaseWorker;
import java.util.List;

public class Printer {


    public static void printPortfolioLine(String line) {
        String[] p = line.split(";", -1);
        String[] labels = { "ID", "Створено", "Редаговано",
            "Назва", "Тип", "Рівень освіти", "Адреса",
            "Орган підпорядкування", "Рік заснування", "Контактна інформація" };
        for (int i = 0; i < labels.length; i++) {
            String value = (i < p.length && !p[i].isEmpty()) ? p[i] : "-";
            System.out.println("  " + labels[i] + ": " + value);
        }
    }

    public static void printSeparator() {
        System.out.println("─".repeat(50));
    }

    public static void printInstitutionList(List<String> list) {
        if (list.isEmpty()) {
            System.out.println("  (список порожній)");
            return;
        }
        for (String line : list) {
            printSeparator();
            printPortfolioLine(line);
        }
        printSeparator();
    }

    public static void printEvents(List<String> events) {
        if (events.isEmpty()) {
            System.out.println("  (подій немає)");
            return;
        }
        for (String line : events) {
            String[] p = line.split(";", -1);
            System.out.printf("  [%s] %s — %s (додано: %s)%n",
                get(p,0), get(p,2), get(p,4), get(p,5));
            if (!get(p,3).equals("-"))
                System.out.println("        " + get(p,3));
        }
    }

    private static String get(String[] arr, int i) {
        return (i < arr.length && !arr[i].isEmpty()) ? arr[i] : "-";
    }
}
