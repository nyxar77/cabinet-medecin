package com.cabinet.ui;

import com.cabinet.ui.panels.*;
import com.cabinet.ui.utils.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class MainFrame extends JFrame {

    private final String userLogin;
    private final String userName;
    private JPanel contentArea;
    private final ButtonGroup navGroup = new ButtonGroup();

    public MainFrame(String userLogin, String userName) {
        super("Cabinet Médical — " + userName);
        this.userLogin = userLogin;
        this.userName = userName;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_DARK);

        JPanel contentWrapper = buildContentWrapper();
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(contentWrapper, BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UITheme.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UITheme.BORDER));


        JPanel logoArea = new JPanel();
        logoArea.setLayout(new BoxLayout(logoArea, BoxLayout.Y_AXIS));
        logoArea.setBackground(UITheme.PRIMARY);
        logoArea.setBorder(new EmptyBorder(18, 22, 18, 22));
        logoArea.setMaximumSize(new Dimension(240, 86));

        JLabel logoLabel = new JLabel("Cabinet");
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logoLabel.setForeground(Color.WHITE);
        logoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Gestion du cabinet");
        subtitleLabel.setFont(UITheme.FONT_SMALL);
        subtitleLabel.setForeground(new Color(220, 255, 235));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        logoArea.add(logoLabel);
        logoArea.add(Box.createVerticalStrut(4));
        logoArea.add(subtitleLabel);

        JPanel navPanel = new JPanel();
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBackground(UITheme.BG_SIDEBAR);
        navPanel.setBorder(new EmptyBorder(16, 0, 0, 0));


        JToggleButton btnDashboard   = navButton("Tableau de bord", "dashboard");
        JToggleButton btnPatients    = navButton("Patients", "patients");
        JToggleButton btnRendezVous  = navButton("Rendez-vous", "rendezvous");
        JToggleButton btnConsultations = navButton("Consultations", "consultations");

        navGroup.add(btnDashboard);
        navGroup.add(btnPatients);
        navGroup.add(btnRendezVous);
        navGroup.add(btnConsultations);

        navPanel.add(btnDashboard);
        navPanel.add(btnPatients);
        navPanel.add(btnRendezVous);
        navPanel.add(btnConsultations);
        navPanel.add(Box.createVerticalGlue());

        btnDashboard.addActionListener(e -> showPanel("dashboard"));
        btnPatients.addActionListener(e -> showPanel("patients"));
        btnRendezVous.addActionListener(e -> showPanel("rendezvous"));
        btnConsultations.addActionListener(e -> showPanel("consultations"));

        btnDashboard.doClick();

        sidebar.add(logoArea, BorderLayout.NORTH);
        sidebar.add(navPanel, BorderLayout.CENTER);
        sidebar.add(buildUserCard(), BorderLayout.SOUTH);

        return sidebar;
    }

    private JToggleButton navButton(String text, String id) {
        JToggleButton btn = new JToggleButton(text);
        btn.setFont(UITheme.FONT_BODY);
        btn.setForeground(UITheme.TEXT_SECONDARY);
        btn.setBackground(UITheme.BG_SIDEBAR);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(true);
        btn.setOpaque(true);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(13, 24, 13, 24));
        btn.setPreferredSize(new Dimension(240, 48));
        btn.setMaximumSize(new Dimension(240, 48));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addItemListener(e -> {
            if (btn.isSelected()) {
                btn.setForeground(Color.WHITE);
                btn.setBackground(UITheme.PRIMARY);
                btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 4, 0, 0, UITheme.PRIMARY_HOVER),
                    new EmptyBorder(13, 20, 13, 24)
                ));
            } else {
                btn.setForeground(UITheme.TEXT_SECONDARY);
                btn.setBackground(UITheme.BG_SIDEBAR);
                btn.setFont(UITheme.FONT_BODY);
                btn.setBorder(new EmptyBorder(13, 24, 13, 24));
            }
        });

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!btn.isSelected()) {
                    btn.setForeground(Color.WHITE);
                    btn.setBackground(UITheme.PRIMARY_HOVER);
                    btn.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 3, 0, 0, UITheme.PRIMARY),
                        new EmptyBorder(13, 21, 13, 24)
                    ));
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (!btn.isSelected()) {
                    btn.setForeground(UITheme.TEXT_SECONDARY);
                    btn.setBackground(UITheme.BG_SIDEBAR);
                    btn.setBorder(new EmptyBorder(13, 24, 13, 24));
                }
            }
        });

        return btn;
    }

    private JPanel buildUserCard() {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(UITheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER),
            new EmptyBorder(14, 18, 14, 18)
        ));
        card.setMaximumSize(new Dimension(240, 74));

        JLabel avatar = new JLabel(initials(userName));
        avatar.setHorizontalAlignment(SwingConstants.CENTER);
        avatar.setVerticalAlignment(SwingConstants.CENTER);
        avatar.setPreferredSize(new Dimension(34, 34));
        avatar.setOpaque(true);
        avatar.setBackground(UITheme.PRIMARY);
        avatar.setForeground(Color.WHITE);
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JPanel info = new JPanel(new GridLayout(2, 1, 0, 2));
        info.setOpaque(false);

        JLabel nameLabel = new JLabel(userName);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nameLabel.setForeground(UITheme.TEXT_PRIMARY);

        JLabel roleLabel = new JLabel(userLogin);
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        roleLabel.setForeground(UITheme.TEXT_MUTED);

        info.add(nameLabel);
        info.add(roleLabel);

        JButton logoutBtn = new JButton("Quitter");
        logoutBtn.setFont(UITheme.FONT_SMALL);
        logoutBtn.setForeground(UITheme.PRIMARY);
        logoutBtn.setBackground(new Color(238, 247, 242));
        logoutBtn.setBorderPainted(true);
        logoutBtn.setContentAreaFilled(true);
        logoutBtn.setOpaque(true);
        logoutBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_FOCUS, 1),
            new EmptyBorder(5, 10, 5, 10)
        ));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.setToolTipText("Déconnexion");
        logoutBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                logoutBtn.setForeground(Color.WHITE);
                logoutBtn.setBackground(UITheme.PRIMARY);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                logoutBtn.setForeground(UITheme.PRIMARY);
                logoutBtn.setBackground(new Color(238, 247, 242));
            }
        });
        logoutBtn.addActionListener(e -> logout());

        card.add(avatar, BorderLayout.WEST);
        card.add(info, BorderLayout.CENTER);
        card.add(logoutBtn, BorderLayout.EAST);
        return card;
    }

    private String initials(String name) {
        if (name == null || name.isBlank()) {
            return "U";
        }
        String[] parts = name.trim().split("\\s+");
        String first = parts[0].substring(0, 1);
        String second = parts.length > 1 ? parts[1].substring(0, 1) : "";
        return (first + second).toUpperCase();
    }

    private JPanel buildContentWrapper() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UITheme.BG_DARK);

        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(UITheme.BG_DARK);
        wrapper.add(contentArea, BorderLayout.CENTER);
        return wrapper;
    }

    public void showPanel(String panel) {
        contentArea.removeAll();
        switch (panel) {
            case "dashboard"     -> contentArea.add(new DashboardPanel(), BorderLayout.CENTER);
            case "patients"      -> contentArea.add(new PatientsPanel(), BorderLayout.CENTER);
            case "rendezvous"    -> contentArea.add(new RendezVousPanel(), BorderLayout.CENTER);
            case "consultations" -> contentArea.add(new ConsultationsPanel(), BorderLayout.CENTER);
        }
        contentArea.revalidate();
        contentArea.repaint();
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Voulez-vous vraiment vous déconnecter ?",
            "Déconnexion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            SessionManager.clearSession();
            dispose();
            SwingUtilities.invokeLater(() -> {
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
}
