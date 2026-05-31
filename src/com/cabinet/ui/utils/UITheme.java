package com.cabinet.ui.utils;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicComboBoxRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Rectangle;

public class UITheme {


    public static final Color BG_DARK    = new Color(246, 250, 247);
    public static final Color BG_SIDEBAR = new Color(255, 255, 255);
    public static final Color BG_CARD    = new Color(255, 255, 255);
    public static final Color BG_HOVER   = new Color(230, 246, 237);
    public static final Color BG_INPUT   = new Color(250, 253, 251);


    public static final Color PRIMARY       = new Color(0, 137, 72);
    public static final Color PRIMARY_HOVER = new Color(0, 112, 59);
    public static final Color SUCCESS       = new Color(22, 163, 74);
    public static final Color WARNING       = new Color(251, 191, 36);
    public static final Color DANGER        = new Color(239, 68, 68);
    public static final Color INFO          = new Color(14, 116, 144);


    public static final Color TEXT_PRIMARY   = new Color(17, 24, 39);
    public static final Color TEXT_SECONDARY = new Color(55, 65, 81);
    public static final Color TEXT_MUTED     = new Color(107, 114, 128);


    public static final Color BORDER = new Color(209, 232, 219);
    public static final Color BORDER_FOCUS = new Color(0, 137, 72);


    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MONO    = new Font("Consolas", Font.PLAIN, 12);

    public static void installDefaults() {
        UIManager.put("Panel.background", BG_DARK);
        UIManager.put("OptionPane.background", BG_CARD);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("Button.background", PRIMARY);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("ComboBox.background", BG_INPUT);
        UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
        UIManager.put("TextField.background", BG_INPUT);
        UIManager.put("TextField.foreground", TEXT_PRIMARY);
        UIManager.put("TextArea.background", BG_INPUT);
        UIManager.put("TextArea.foreground", TEXT_PRIMARY);
        UIManager.put("ScrollBar.thumb", PRIMARY);
        UIManager.put("ScrollBar.track", BG_HOVER);
    }

    public static void styleInput(JTextField field) {
        field.setBackground(BG_INPUT);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(PRIMARY);
        field.setFont(FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_FOCUS, 1),
            new EmptyBorder(8, 10, 8, 10)
        ));
    }

    public static void styleTextArea(JTextArea area) {
        area.setBackground(BG_INPUT);
        area.setForeground(TEXT_PRIMARY);
        area.setCaretColor(PRIMARY);
        area.setFont(FONT_BODY);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(8, 10, 8, 10));
    }

    public static void styleCombo(JComboBox<?> box) {
        box.setBackground(BG_INPUT);
        box.setForeground(TEXT_PRIMARY);
        box.setFont(FONT_BODY);
        box.setBorder(BorderFactory.createLineBorder(BORDER_FOCUS, 1));
        box.setOpaque(true);
        box.setRenderer(new BasicComboBoxRenderer() {
            @Override
            public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setFont(FONT_BODY);
                label.setText(value == null ? "" : value.toString());
                label.setBackground(isSelected ? PRIMARY : BG_INPUT);
                label.setForeground(isSelected ? Color.WHITE : TEXT_PRIMARY);
                label.setBorder(new EmptyBorder(6, 10, 6, 10));
                return label;
            }
        });
    }

    public static void styleScrollPane(JScrollPane scroll) {
        scroll.setBackground(BG_DARK);
        scroll.getViewport().setBackground(BG_CARD);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        styleScrollBar(scroll.getVerticalScrollBar());
        styleScrollBar(scroll.getHorizontalScrollBar());
    }

    public static void styleScrollBar(JScrollBar bar) {
        if (bar == null) {
            return;
        }
        bar.setBackground(BG_HOVER);
        bar.setPreferredSize(new Dimension(10, 10));
        bar.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = PRIMARY;
                trackColor = BG_HOVER;
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
                if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                    return;
                }
                g.setColor(PRIMARY);
                g.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2,
                    thumbBounds.width - 4, thumbBounds.height - 4, 8, 8);
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
                g.setColor(BG_HOVER);
                g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
            }

            @Override
            protected javax.swing.JButton createDecreaseButton(int orientation) {
                return scrollButton();
            }

            @Override
            protected javax.swing.JButton createIncreaseButton(int orientation) {
                return scrollButton();
            }

            private javax.swing.JButton scrollButton() {
                javax.swing.JButton button = new javax.swing.JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                return button;
            }
        });
    }

    private UITheme() {}
}
