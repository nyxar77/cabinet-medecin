package com.cabinet.ui.components;

import com.cabinet.ui.utils.UITheme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class StatCard extends JPanel {

    public StatCard(String icon, String title, String value, Color accentColor) {
        setLayout(new BorderLayout(0, 8));
        setBackground(UITheme.BG_CARD);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1),
            new EmptyBorder(20, 22, 20, 22)
        ));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JLabel titleLabel = new JLabel(title.toUpperCase());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        titleLabel.setForeground(UITheme.TEXT_MUTED);

        top.add(iconLabel);
        top.add(titleLabel);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(accentColor);
        valueLabel.setBorder(new EmptyBorder(4, 0, 0, 0));

        JPanel accent = new JPanel();
        accent.setBackground(accentColor);
        accent.setPreferredSize(new Dimension(0, 3));
        accent.setBorder(new EmptyBorder(0, 0, 0, 0));

        add(top, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
        add(accent, BorderLayout.SOUTH);
    }
}
