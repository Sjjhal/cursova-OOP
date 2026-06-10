package edu.ui;

import edu.model.Session;
import edu.service.DatabaseWorker;

import java.util.Scanner;

public class EventMenu {

    private final Scanner sc;
    private final Session session;

    public EventMenu(Scanner sc, Session session) {
        this.sc      = sc;
        this.session = session;
    }

    public void run() {
        while (true) {
            System.out.println("\n==== ПОДІЇ ====");
            if (session.canEdit()) {
                System.out.println("1. Додати подію до закладу");
            }
            System.out.println("2. Переглянути події закладу");
            System.out.println("0. Назад");
            System.out.print("> ");
            String c = sc.nextLine().trim();

            switch (c) {
                case "1" -> { if (session.canEdit()) addEvent(); }
                case "2" -> viewEvents();
                case "0" -> { return; }
                default  -> System.out.println("Невірний вибір.");
            }
        }
    }

    private void addEvent() {
        System.out.print("ID закладу: ");
        try {
            int instId = Integer.parseInt(sc.nextLine().trim());
            System.out.print("Назва події: ");
            String title = sc.nextLine().trim();
            System.out.print("Опис (Enter — пропустити): ");
            String desc = sc.nextLine().trim();
            System.out.print("Дата проведення (ДД.ММ.РР): ");
            String date = sc.nextLine().trim();

            String r = DatabaseWorker.addEvent(instId, title, desc, date);
            if (r.startsWith("OK")) {
                System.out.println("Подію додано (ID=" + r.split(";")[1] + "). Підписники сповіщені.");
            } else {
                System.out.println("Помилка: " + r);
            }
        } catch (NumberFormatException e) {
            System.out.println("Невірний ID.");
        }
    }

    private void viewEvents() {
        System.out.print("ID закладу: ");
        try {
            int instId = Integer.parseInt(sc.nextLine().trim());
            Printer.printEvents(DatabaseWorker.getEventsForInstitution(instId));
        } catch (NumberFormatException e) {
            System.out.println("Невірний ID.");
        }
    }
}
