package edu.ui;

import edu.model.Session;
import edu.service.DatabaseWorker;

import java.util.List;
import java.util.Scanner;

import static edu.util.Constants.FIELD_NAMES;

public class InstitutionMenu {

    private final Scanner sc;
    private final Session session;

    public InstitutionMenu(Scanner sc, Session session) {
        this.sc      = sc;
        this.session = session;
    }

    public void run() {
        while (true) {
            System.out.println("\n==== ЗАКЛАДИ ====");
            System.out.println("1. Переглянути всі заклади");
            System.out.println("2. Пошук закладу");
            System.out.println("3. Переглянути заклад за ID");
            if (session.canEdit()) {
                System.out.println("4. Додати заклад");
                System.out.println("5. Редагувати заклад");
            }
            if (session.isAdmin()) {
                System.out.println("6. Видалити заклад");
            }
            System.out.println("7. Підписки");
            System.out.println("8. Події закладу");
            System.out.println("0. Назад");
            System.out.print("> ");
            String c = sc.nextLine().trim();

            switch (c) {
                case "1" -> viewAll();
                case "2" -> search();
                case "3" -> viewById();
                case "4" -> { if (session.canEdit()) addInstitution(); }
                case "5" -> { if (session.canEdit()) editInstitution(); }
                case "6" -> { if (session.isAdmin()) deleteInstitution(); }
                case "7" -> manageSubscriptions();
                case "8" -> viewEvents();
                case "0" -> { return; }
                default  -> System.out.println("Невірний вибір.");
            }
        }
    }



    private void viewAll() {
        System.out.println("\n── Всі заклади ──");
        Printer.printInstitutionList(DatabaseWorker.getAllInstitutions());
    }

    private void search() {
        System.out.print("Пошуковий запит: ");
        String q = sc.nextLine().trim();
        List<String> found = DatabaseWorker.searchInstitutions(q);
        System.out.println("Знайдено: " + found.size());
        Printer.printInstitutionList(found);
    }

    private void viewById() {
        System.out.print("ID закладу: ");
        try {
            int id = Integer.parseInt(sc.nextLine().trim());
            String line = DatabaseWorker.getPortfolio(id);
            if (line.equals("EMPTY")) { System.out.println("Заклад не знайдено."); return; }
            Printer.printSeparator();
            Printer.printPortfolioLine(line);
            Printer.printSeparator();
        } catch (NumberFormatException e) {
            System.out.println("Невірний ID.");
        }
    }



    private void addInstitution() {
        System.out.println("\n-- Додавання закладу -- (Enter - залишити порожнім)");
        String[] fields = readFields(new String[FIELD_NAMES.length]);
        String res = DatabaseWorker.addInstitution(fields);
        if (res.startsWith("OK")) {
            int id = Integer.parseInt(res.split(";")[1]);
            System.out.println("Заклад додано з ID: " + id);
            DatabaseWorker.notifySubscribers(id, "Додано новий заклад: " + fields[0]);
        } else {
            System.out.println("Помилка: " + res);
        }
    }



    public void editProfile(int instId) {
        String existing = DatabaseWorker.getPortfolio(instId);
        String[] current = existing.equals("EMPTY")
            ? new String[14]
            : existing.split(";", -1);
        String[] newFields = new String[FIELD_NAMES.length];
        for (int i = 0; i < FIELD_NAMES.length; i++) {
            String cur = (current.length > 3 + i && current[3 + i] != null && !current[3 + i].isEmpty())
                ? current[3 + i] : "-";
            System.out.print(FIELD_NAMES[i] + " [" + cur + "]: ");
            newFields[i] = sc.nextLine().trim();
        }
        String response = DatabaseWorker.updatePortfolio(instId, newFields);
        if (response.equals("OK")) {
            System.out.println("Профіль збережено. Час редагування оновлено.");
            DatabaseWorker.notifySubscribers(instId,
                "Оновлено інформацію про заклад ID=" + instId);
        } else {
            System.out.println("Помилка: " + response);
        }
    }

    private void editInstitution() {
        System.out.print("ID закладу для редагування: ");
        try {
            int id = Integer.parseInt(sc.nextLine().trim());
            editProfile(id);
        } catch (NumberFormatException e) {
            System.out.println("Невірний ID.");
        }
    }

    private void deleteInstitution() {
        System.out.print("ID закладу для видалення: ");
        try {
            int id = Integer.parseInt(sc.nextLine().trim());
            System.out.print("Підтвердити видалення? (y/n): ");
            if ("y".equalsIgnoreCase(sc.nextLine().trim())) {
                String r = DatabaseWorker.deleteInstitution(id);
                System.out.println(r.equals("OK") ? "Заклад видалено." : "Помилка: " + r);
            }
        } catch (NumberFormatException e) {
            System.out.println("Невірний ID.");
        }
    }



    private void manageSubscriptions() {
        System.out.println("\n-- Підписки --");
        System.out.println("1. Підписатися на заклад");
        System.out.println("2. Відписатися від закладу");
        System.out.println("0. Назад");
        System.out.print("> ");
        String c = sc.nextLine().trim();
        if (c.equals("0")) return;

        System.out.print("ID закладу: ");
        try {
            int instId = Integer.parseInt(sc.nextLine().trim());
            if (c.equals("1")) {
                String r = DatabaseWorker.subscribe(session.userId, instId);
                System.out.println(r.equals("OK") ? "Підписано!" : "Помилка: " + r.replace("ERROR:",""));
            } else if (c.equals("2")) {
                String r = DatabaseWorker.unsubscribe(session.userId, instId);
                System.out.println(r.equals("OK") ? "Відписано." : "Помилка: " + r.replace("ERROR:",""));
            }
        } catch (NumberFormatException e) {
            System.out.println("Невірний ID.");
        }
    }



    private void viewEvents() {
        System.out.print("ID закладу: ");
        try {
            int instId = Integer.parseInt(sc.nextLine().trim());
            List<String> events = DatabaseWorker.getEventsForInstitution(instId);
            System.out.println("\n-- Події закладу ID=" + instId + " --");
            Printer.printEvents(events);
        } catch (NumberFormatException e) {
            System.out.println("Невірний ID.");
        }
    }



    private String[] readFields(String[] defaults) {
        String[] out = new String[FIELD_NAMES.length];
        for (int i = 0; i < FIELD_NAMES.length; i++) {
            String def = (defaults != null && i < defaults.length && defaults[i] != null) ? defaults[i] : "";
            System.out.print(FIELD_NAMES[i] + (def.isEmpty() ? "" : " [" + def + "]") + ": ");
            String val = sc.nextLine().trim();
            out[i] = val.isEmpty() ? def : val;
        }
        return out;
    }
}
