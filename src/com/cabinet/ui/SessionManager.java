package com.cabinet.ui;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Optional;
import java.util.Properties;

public final class SessionManager {
    private static final File SESSION_FILE = new File("data/session.properties");
    private static final String LOGIN_KEY = "login";
    private static final String NAME_KEY = "name";

    private SessionManager() {}

    public static Optional<String> getSavedLogin() {
        return readProperty(LOGIN_KEY);
    }

    public static Optional<String> getSavedName() {
        return readProperty(NAME_KEY);
    }

    private static Optional<String> readProperty(String key) {
        if (!SESSION_FILE.exists()) {
            return Optional.empty();
        }

        Properties properties = new Properties();
        try (FileInputStream input = new FileInputStream(SESSION_FILE)) {
            properties.load(input);
            String value = properties.getProperty(key);
            if (value != null && !value.isBlank()) {
                return Optional.of(value.trim());
            }
        } catch (IOException e) {
            System.err.println("Erreur lecture session: " + e.getMessage());
        }
        return Optional.empty();
    }

    public static void saveSession(String login, String name) {
        if (login == null || login.isBlank()) {
            return;
        }

        File parent = SESSION_FILE.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        Properties properties = new Properties();
        properties.setProperty(LOGIN_KEY, login.trim());
        properties.setProperty(NAME_KEY, name == null || name.isBlank() ? login.trim() : name.trim());
        try (FileOutputStream output = new FileOutputStream(SESSION_FILE)) {
            properties.store(output, "Cabinet medical remembered session");
        } catch (IOException e) {
            System.err.println("Erreur sauvegarde session: " + e.getMessage());
        }
    }

    public static void clearSession() {
        if (SESSION_FILE.exists() && !SESSION_FILE.delete()) {
            System.err.println("Impossible de supprimer la session locale.");
        }
    }
}
