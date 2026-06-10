package edu.ui;

import edu.model.Session;
import edu.service.DatabaseWorker;

import java.util.Scanner;

import static edu.util.Constants.*;

public class AuthMenu {

    private final Scanner sc;

    public AuthMenu(Scanner sc) { this.sc = sc; }


    public Session run() {
        while (true) {
            System.out.println("\n==== ГОЛОВНЕ МЕНЮ ====");
            System.out.println("1. Реєстрація");
            System.out.println("2. Вхід");
            System.out.println("0. Вихід");
            System.out.print("> ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> doRegister();
                case "2" -> {
                    Session s = doLogin();
                    if (s != null) return s;
                }
                case "0" -> { return null; }
                default  -> System.out.println("Невірний вибір.");
            }
        }
    }

    private void doRegister() {
        System.out.print("Логін: ");
        String username = sc.nextLine().trim();
        System.out.print("Пароль: ");
        String password = sc.nextLine().trim();


        String result = DatabaseWorker.register(username, password, ROLE_VISITOR);
        if (result.startsWith("OK")) {
            String id = result.split(";")[1];
            System.out.println("Зареєстровано! Ваш ID: " + id);
            System.out.println("Тепер увійдіть та додайте навчальний заклад.");
        } else {
            System.out.println("Помилка: " + result.replace("ERROR:", ""));
        }
    }

    private Session doLogin() {
        System.out.print("Логін: ");
        String username = sc.nextLine().trim();
        System.out.print("Пароль: ");
        String password = sc.nextLine().trim();

        String result = DatabaseWorker.login(username, password);
        if (result.startsWith("OK")) {
            String[] parts = result.split(";");
            int id     = Integer.parseInt(parts[1]);
            String role = parts[2];
            System.out.println("Вітаємо, " + username + "! Роль: " + role);
            return new Session(id, username, role);
        } else {
            System.out.println("Помилка: " + result.replace("ERROR:", ""));
            return null;
        }
    }
}
