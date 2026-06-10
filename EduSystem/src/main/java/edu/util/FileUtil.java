package edu.util;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class FileUtil {

    public static List<String> readLines(String path) {
        try {
            File f = new File(path);
            if (!f.exists()) return new ArrayList<>();
            return new ArrayList<>(Files.readAllLines(f.toPath()));
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    public static void writeLines(String path, List<String> lines) {
        try {
            Files.write(Paths.get(path), lines);
        } catch (IOException e) {
            System.err.println("Помилка запису файлу: " + path);
        }
    }

    public static void appendLine(String path, String line) {
        try {
            File f = new File(path);
            f.getParentFile().mkdirs();
            try (FileWriter fw = new FileWriter(f, true);
                 PrintWriter pw = new PrintWriter(fw)) {
                pw.println(line);
            }
        } catch (IOException e) {
            System.err.println("Помилка додавання рядка: " + path);
        }
    }

    public static int countLines(String path) {
        return readLines(path).size();
    }

    public static void ensureFile(String path) {
        File f = new File(path);
        f.getParentFile().mkdirs();
        if (!f.exists()) {
            try { f.createNewFile(); }
            catch (IOException e) { /* ignore */ }
        }
    }
}
