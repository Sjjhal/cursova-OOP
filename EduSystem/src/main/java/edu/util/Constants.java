package edu.util;

import java.time.format.DateTimeFormatter;

public class Constants {
    public static final String DB_USERS = "data/db_users.txt";
    public static final String DB_INST  = "data/db_institutions.txt";
    public static final String DB_EVENTS= "data/db_events.txt";
    public static final String DB_SUBS  = "data/db_subscriptions.txt";
    public static final String DB_NOTIF = "data/db_notifications.txt";


    public static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("HH:mm, dd.MM.yy");

    public static final String ROLE_ADMIN    = "admin";
    public static final String ROLE_DIRECTOR = "director";
    public static final String ROLE_RECTOR   = "rector";
    public static final String ROLE_VISITOR  = "visitor";

    public static final String[] FIELD_NAMES = {
        "Назва",
        "Тип закладу",
        "Рівень освіти",
        "Адреса",
        "Рік заснування",
        "Орган підпорядкування",
        "Контактна інформація",
        "Опис"
    };
}
