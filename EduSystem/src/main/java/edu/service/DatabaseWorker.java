package edu.service;

import edu.util.Constants;
import edu.util.FileUtil;

import java.time.LocalDateTime;
import java.util.*;

import static edu.util.Constants.*;
import static edu.util.FileUtil.*;

public class DatabaseWorker {




    public static String register(String username, String password, String role) {
        for (String line : readLines(DB_USERS))
            if (line.split(";")[0].equals(username))
                return "ERROR:Логін вже зайнятий";
        int id = countLines(DB_USERS) + 1;
        appendLine(DB_USERS, username + ";" + password + ";" + role);
        String now = LocalDateTime.now().format(FMT);
        return "OK;" + id;
    }


    public static String login(String username, String password) {
        List<String> lines = readLines(DB_USERS);
        for (int i = 0; i < lines.size(); i++) {
            String[] p = lines.get(i).split(";", -1);
            if (p[0].equals(username) && p[1].equals(password))
                return "OK;" + (i + 1) + ";" + p[2];
        }
        return "ERROR:Невірний логін або пароль";
    }




    public static String getPortfolio(int id) {
        List<String> lines = readLines(DB_INST);
        if (id < 1 || id > lines.size()) return "EMPTY";
        String line = lines.get(id - 1).trim();
        return line.isEmpty() ? "EMPTY" : line;
    }


    public static String updatePortfolio(int id, String[] newFields) {
        List<String> lines = readLines(DB_INST);
        if (id < 1 || id > lines.size())
            return "ERROR:Запис не знайдено";
        String now = LocalDateTime.now().format(FMT);
        String[] current = lines.get(id - 1).split(";", -1);
        String[] full = Arrays.copyOf(current, 14);
        full[0] = String.valueOf(id);
        full[1] = current.length > 1 && !current[1].isEmpty() ? current[1] : now;
        full[2] = now;
        for (int i = 0; i < newFields.length && i < 11; i++)
            if (!newFields[i].isEmpty()) full[3 + i] = newFields[i];
        lines.set(id - 1, String.join(";", full));
        writeLines(DB_INST, lines);
        return "OK";
    }


    public static String addInstitution(String[] fields) {
        String now = LocalDateTime.now().format(FMT);
        int id = countLines(DB_INST) + 1;
        String[] full = new String[14];
        Arrays.fill(full, "");
        full[0] = String.valueOf(id);
        full[1] = now;
        full[2] = now;
        for (int i = 0; i < fields.length && i < 11; i++)
            full[3 + i] = fields[i];
        appendLine(DB_INST, String.join(";", full));
        return "OK;" + id;
    }


    public static List<String> getAllInstitutions() {
        return readLines(DB_INST);
    }


    public static List<String> searchInstitutions(String query) {
        List<String> result = new ArrayList<>();
        String q = query.toLowerCase();
        for (String line : readLines(DB_INST))
            if (line.toLowerCase().contains(q))
                result.add(line);
        return result;
    }


    public static String deleteInstitution(int id) {
        List<String> lines = readLines(DB_INST);
        if (id < 1 || id > lines.size()) return "ERROR:Запис не знайдено";
        lines.remove(id - 1);

        for (int i = 0; i < lines.size(); i++) {
            String[] p = lines.get(i).split(";", -1);
            p[0] = String.valueOf(i + 1);
            lines.set(i, String.join(";", p));
        }
        writeLines(DB_INST, lines);
        return "OK";
    }




    public static String addEvent(int institutionId, String title, String description, String date) {
        int id = countLines(DB_EVENTS) + 1;
        String now = LocalDateTime.now().format(FMT);
        appendLine(DB_EVENTS,
            id + ";" + institutionId + ";" + title + ";" + description + ";" + date + ";" + now);
        notifySubscribers(institutionId, "Нова подія: " + title + " (" + date + ")");
        return "OK;" + id;
    }


    public static List<String> getEventsForInstitution(int institutionId) {
        List<String> result = new ArrayList<>();
        for (String line : readLines(DB_EVENTS)) {
            String[] p = line.split(";", -1);
            if (p.length > 1 && p[1].equals(String.valueOf(institutionId)))
                result.add(line);
        }
        return result;
    }




    public static String subscribe(int userId, int institutionId) {
        String key = userId + ";" + institutionId;
        for (String line : readLines(DB_SUBS))
            if (line.equals(key)) return "ERROR:Вже підписані";
        appendLine(DB_SUBS, key);
        return "OK";
    }


    public static String unsubscribe(int userId, int institutionId) {
        String key = userId + ";" + institutionId;
        List<String> lines = readLines(DB_SUBS);
        if (lines.remove(key)) {
            writeLines(DB_SUBS, lines);
            return "OK";
        }
        return "ERROR:Підписку не знайдено";
    }


    public static boolean isSubscribed(int userId, int institutionId) {
        return readLines(DB_SUBS).contains(userId + ";" + institutionId);
    }


    public static void notifySubscribers(int institutionId, String message) {
        String now = LocalDateTime.now().format(FMT);
        for (String line : readLines(DB_SUBS)) {
            String[] p = line.split(";", -1);
            if (p.length == 2 && p[1].equals(String.valueOf(institutionId))) {
                appendLine(DB_NOTIF, p[0] + ";" + institutionId + ";" + message + ";" + now);
            }
        }
    }


    public static List<String> popNotifications(int userId) {
        List<String> all = readLines(DB_NOTIF);
        List<String> mine = new ArrayList<>();
        List<String> rest = new ArrayList<>();
        for (String line : all) {
            String[] p = line.split(";", -1);
            if (p.length > 0 && p[0].equals(String.valueOf(userId)))
                mine.add(line);
            else
                rest.add(line);
        }
        writeLines(DB_NOTIF, rest);
        return mine;
    }



    public static List<String> getAllUsers() {
        return readLines(DB_USERS);
    }


    public static String changeRole(int userId, String newRole) {
        List<String> lines = readLines(DB_USERS);
        if (userId < 1 || userId > lines.size()) return "ERROR:Користувача не знайдено";
        String[] p = lines.get(userId - 1).split(";", -1);
        p[2] = newRole;
        lines.set(userId - 1, String.join(";", p));
        writeLines(DB_USERS, lines);
        return "OK";
    }

    public static String deleteUser(int userId) {
        List<String> lines = readLines(DB_USERS);
        if (userId < 1 || userId > lines.size()) return "ERROR:Користувача не знайдено";
        lines.remove(userId - 1);
        writeLines(DB_USERS, lines);
        return "OK";
    }
}
