package com.cabinet.ui.components;

import com.cabinet.ui.utils.UITheme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class StyledButton extends JButton {

    public enum Variant { PRIMARY, SUCCESS, DANGER, SECONDARY }

    private final Color base;
    private final Color hover;

    public StyledButton(String text, Variant variant) {
        super(text);
        base  = resolveBase(variant);
        hover = resolveHover(variant);
        setup();
    }

    public StyledButton(String text) {
        this(text, Variant.PRIMARY);
    }

    private Color resolveBase(Variant v) {
        return switch (v) {
            case SUCCESS   -> UITheme.SUCCESS;
            case DANGER    -> UITheme.DANGER;
            case SECONDARY -> UITheme.PRIMARY;
            default        -> UITheme.PRIMARY;
        };
    }

    private Color resolveHover(Variant v) {
        return switch (v) {
            case SUCCESS   -> new Color(22, 163, 74);
            case DANGER    -> new Color(220, 38, 38);
            case SECONDARY -> UITheme.PRIMARY_HOVER;
            default        -> UITheme.PRIMARY_HOVER;
        };
    }

    private void setup() {
        setFont(new Font("Segoe UI", Font.BOLD, 12));
        Color border = base.darker();
        Color hoverBorder = hover.darker();

        setForeground(Color.WHITE);
        setBackground(base);
        setFocusPainted(false);
        setBorderPainted(true);
        setContentAreaFilled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(border, 1, true),
            new EmptyBorder(8, 17, 8, 17)
        ));
        setOpaque(true);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackground(hover);
                setForeground(Color.WHITE);
                setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(hoverBorder, 2, true),
                    new EmptyBorder(7, 16, 7, 16)
                ));
            }

            @Override
            public void mouseExited(MouseEvent e)  {
                setBackground(base);
                setForeground(Color.WHITE);
                setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(border, 1, true),
                    new EmptyBorder(8, 17, 8, 17)
                ));
            }
        });
    }
}
