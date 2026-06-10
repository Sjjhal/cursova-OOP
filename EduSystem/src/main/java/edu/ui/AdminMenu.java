package edu.ui;

import edu.model.Session;
import edu.service.DatabaseWorker;

import java.util.List;
import java.util.Scanner;

import static edu.util.Constants.*;

public class AdminMenu {

    private final Scanner sc;
    private final Session session;

    public AdminMenu(Scanner sc, Session session) {
        this.sc      = sc;
        this.session = session;
    }

    public void run() {
        while (true) {
            System.out.println("\n==== АДМІНІСТРУВАННЯ ====");
            System.out.println("1. Список користувачів");
            System.out.println("2. Змінити роль користувача");
            System.out.println("3. Видалити користувача");
            System.out.println("0. Назад");
            System.out.print("> ");
            String c = sc.nextLine().trim();

            switch (c) {
                case "1" -> listUsers();
                case "2" -> changeRole();
                case "3" -> deleteUser();
                case "0" -> { return; }
                default  -> System.out.println("Невірний вибір.");
            }
        }
    }

    private void listUsers() {
        System.out.println("\n── Користувачі ──");
        List<String> users = DatabaseWorker.getAllUsers();
        for (int i = 0; i < users.size(); i++) {
            String[] p = users.get(i).split(";", -1);
            System.out.printf("  %d. %-20s роль: %s%n",
                i + 1, p[0], p.length > 2 ? p[2] : "?");
        }
    }

    private void changeRole() {
        System.out.print("ID користувача: ");
        try {
            int uid = Integer.parseInt(sc.nextLine().trim());
            System.out.println("Ролі: " + ROLE_ADMIN + ", " + ROLE_DIRECTOR +
                               ", " + ROLE_RECTOR + ", " + ROLE_VISITOR);
            System.out.print("Нова роль: ");
            String role = sc.nextLine().trim();
            String r = DatabaseWorker.changeRole(uid, role);
            System.out.println(r.equals("OK") ? "Роль змінено." : "Помилка: " + r);
        } catch (NumberFormatException e) {
            System.out.println("Невірний ID.");
        }
    }

    private void deleteUser() {
        System.out.print("ID користувача: ");
        try {
            int uid = Integer.parseInt(sc.nextLine().trim());
            System.out.print("Підтвердити? (y/n): ");
            if ("y".equalsIgnoreCase(sc.nextLine().trim())) {
                String r = DatabaseWorker.deleteUser(uid);
                System.out.println(r.equals("OK") ? "Користувача видалено." : "Помилка: " + r);
            }
        } catch (NumberFormatException e) {
            System.out.println("Невірний ID.");
        }
    }
}
