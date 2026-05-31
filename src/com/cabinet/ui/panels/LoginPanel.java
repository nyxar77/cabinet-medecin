package com.cabinet.ui.panels;

import com.cabinet.ui.MainFrame;
import com.cabinet.ui.SessionManager;
import com.cabinet.model.Utilisateur;
import com.cabinet.service.AuthentificationService;
import com.cabinet.ui.utils.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.Optional;

public class LoginPanel extends JPanel {

    private final JFrame parentFrame;
    private JTextField loginField;
    private JPasswordField passwordField;
    private JCheckBox keepConnectedBox;
    private JLabel errorLabel;
    private final AuthentificationService authService = new AuthentificationService();

    public LoginPanel(JFrame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_DARK);
        setPreferredSize(new Dimension(420, 520));
        buildUI();
    }

    private void buildUI() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(new EmptyBorder(30, 40, 30, 40));

        JLabel icon = new JLabel("EMSI", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI", Font.BOLD, 32));
        icon.setForeground(Color.WHITE);

        JLabel title = new JLabel("Cabinet Médical", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Système de Gestion", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(220, 255, 235));

        JPanel headerText = new JPanel(new GridLayout(3, 1, 0, 4));
        headerText.setOpaque(false);
        headerText.add(icon);
        headerText.add(title);
        headerText.add(subtitle);
        header.add(headerText, BorderLayout.CENTER);


        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(UITheme.BG_DARK);
        form.setBorder(new EmptyBorder(35, 40, 30, 40));

        loginField = createStyledField("Identifiant");
        passwordField = new JPasswordField();
        stylePasswordField(passwordField, "Mot de passe");

        errorLabel = new JLabel(" ");
        errorLabel.setForeground(new Color(255, 80, 80));
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton loginBtn = createLoginButton();
        keepConnectedBox = new JCheckBox("Rester connecté");
        keepConnectedBox.setOpaque(false);
        keepConnectedBox.setForeground(UITheme.TEXT_SECONDARY);
        keepConnectedBox.setFont(UITheme.FONT_BODY);
        keepConnectedBox.setFocusPainted(false);

        JLabel hintLabel = new JLabel("Compte de test : admin / admin123", SwingConstants.CENTER);
        hintLabel.setForeground(UITheme.TEXT_MUTED);
        hintLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hintLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        form.add(fieldBlock("Identifiant", loginField));
        form.add(Box.createVerticalStrut(16));
        form.add(fieldBlock("Mot de passe", passwordField));
        form.add(Box.createVerticalStrut(8));
        form.add(keepConnectedBox);
        form.add(Box.createVerticalStrut(8));
        form.add(errorLabel);
        form.add(Box.createVerticalStrut(20));
        form.add(loginBtn);
        form.add(Box.createVerticalStrut(16));
        form.add(hintLabel);

        add(header, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);

        loginBtn.addActionListener(e -> attemptLogin());
        addHierarchyListener(e -> {
            if (getRootPane() != null) getRootPane().setDefaultButton(loginBtn);
        });

        KeyAdapter enter = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) attemptLogin();
            }
        };
        loginField.addKeyListener(enter);
        passwordField.addKeyListener(enter);
    }

    private JPanel fieldBlock(String label, JComponent field) {
        JPanel block = new JPanel(new BorderLayout(0, 6));
        block.setOpaque(false);
        block.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));

        JLabel lbl = new JLabel(label);
        lbl.setForeground(UITheme.TEXT_SECONDARY);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));

        block.add(lbl, BorderLayout.NORTH);
        block.add(field, BorderLayout.CENTER);
        return block;
    }

    private JTextField createStyledField(String placeholder) {
        JTextField field = new JTextField();
        styleTextField(field);
        return field;
    }

    private void styleTextField(JTextField field) {
        UITheme.styleInput(field);
    }

    private void stylePasswordField(JPasswordField field, String placeholder) {
        UITheme.styleInput(field);
    }

    private JButton createLoginButton() {
        JButton btn = new JButton("Se connecter");
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(UITheme.PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(true);
        btn.setContentAreaFilled(true);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.PRIMARY_HOVER, 1),
            new EmptyBorder(11, 0, 11, 0)
        ));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(UITheme.PRIMARY_HOVER);
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0, 80, 42), 2),
                    new EmptyBorder(10, 0, 10, 0)
                ));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(UITheme.PRIMARY);
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UITheme.PRIMARY_HOVER, 1),
                    new EmptyBorder(11, 0, 11, 0)
                ));
            }
        });
        return btn;
    }

    private void attemptLogin() {
        String login = loginField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (login.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Veuillez remplir tous les champs.");
            return;
        }

        Optional<Utilisateur> userOpt = authService.authentifier(login, password);
        if (userOpt.isPresent()) {
            Utilisateur user = userOpt.get();
            if (keepConnectedBox.isSelected()) {
                SessionManager.saveSession(user.getLogin(), user.getNom());
            } else {
                SessionManager.clearSession();
            }
            parentFrame.dispose();
            SwingUtilities.invokeLater(() -> {
                MainFrame main = new MainFrame(user.getLogin(), user.getNom());
                main.setVisible(true);
            });
        } else {
            errorLabel.setText("Identifiant ou mot de passe incorrect.");
            passwordField.setText("");
            passwordField.requestFocus();
        }
    }
}
