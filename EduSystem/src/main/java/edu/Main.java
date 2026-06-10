package edu;

import edu.model.Session;
import edu.service.DatabaseWorker;
import edu.ui.AuthMenu;
import edu.ui.MainMenu;
import edu.util.FileUtil;

import java.util.Scanner;

import static edu.util.Constants.*;

public class Main {

    public static void main(String[] args) {

        FileUtil.ensureFile(DB_USERS);
        FileUtil.ensureFile(DB_INST);
        FileUtil.ensureFile(DB_EVENTS);
        FileUtil.ensureFile(DB_SUBS);
        FileUtil.ensureFile(DB_NOTIF);


        seedAdmin();

        Scanner sc = new Scanner(System.in);

        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║  Система обліку навчальних закладів  ║");
        System.out.println("╚══════════════════════════════════════╝");

        AuthMenu auth = new AuthMenu(sc);
        while (true) {
            Session session = auth.run();
            if (session == null) {
                System.out.println("Завершення роботи.");
                break;
            }
            new MainMenu(sc, session).run();
        }
        sc.close();
    }


    private static void seedAdmin() {
        if (FileUtil.countLines(DB_USERS) == 0) {
            DatabaseWorker.register("admin", "admin123", ROLE_ADMIN);
            System.out.println("[Система] Створено акаунт адміністратора: admin / admin123");
        }
    }
}
