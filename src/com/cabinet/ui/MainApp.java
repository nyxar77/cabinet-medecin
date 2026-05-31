package com.cabinet.ui;

import com.cabinet.ui.panels.LoginPanel;
import com.cabinet.ui.utils.UITheme;

import javax.swing.*;
import java.util.Optional;

public class MainApp {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        UITheme.installDefaults();

        SwingUtilities.invokeLater(() -> {
            Optional<String> savedLogin = SessionManager.getSavedLogin();
            if (savedLogin.isPresent()) {
                String name = SessionManager.getSavedName().orElse(savedLogin.get());
                MainFrame main = new MainFrame(savedLogin.get(), name);
                main.setVisible(true);
                return;
            }

            JFrame loginFrame = new JFrame("Cabinet Médical — Connexion");
            loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            loginFrame.setResizable(false);
            loginFrame.setContentPane(new LoginPanel(loginFrame));
            loginFrame.pack();
            loginFrame.setLocationRelativeTo(null);
            loginFrame.setVisible(true);
        });
    }
}
