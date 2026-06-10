package edu.ui;

import edu.model.Session;
import edu.service.DatabaseWorker;

import java.util.List;
import java.util.Scanner;

public class MainMenu {

    private final Scanner sc;
    private final Session session;

    public MainMenu(Scanner sc, Session session) {
        this.sc      = sc;
        this.session = session;
    }

    public void run() {
        showNotifications();

        while (true) {
            System.out.println("\n==== МЕНЮ КОРИСТУВАЧА [" + session.username
                               + " / " + session.role + "] ====");
            System.out.println("1. Навчальні заклади");
            System.out.println("2. Події");
            System.out.println("3. Сповіщення");
            if (session.isAdmin()) {
                System.out.println("9. Адміністрування");
            }
            System.out.println("0. Вийти з акаунту");
            System.out.print("> ");
            String c = sc.nextLine().trim();

            switch (c) {
                case "1" -> new InstitutionMenu(sc, session).run();
                case "2" -> new EventMenu(sc, session).run();
                case "3" -> showNotifications();
                case "9" -> { if (session.isAdmin()) new AdminMenu(sc, session).run(); }
                case "0" -> { System.out.println("До побачення!"); return; }
                default  -> System.out.println("Невірний вибір.");
            }
        }
    }

    private void showNotifications() {
        List<String> notifs = DatabaseWorker.popNotifications(session.userId);
        if (notifs.isEmpty()) return;
        System.out.println("\n🔔 Нові сповіщення (" + notifs.size() + "):");
        for (String n : notifs) {
            String[] p = n.split(";", -1);
            String msg  = p.length > 2 ? p[2] : n;
            String time = p.length > 3 ? p[3] : "";
            System.out.println("  [" + time + "] " + msg);
        }
    }
}
