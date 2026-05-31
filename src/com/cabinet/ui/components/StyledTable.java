package com.cabinet.ui.components;

import com.cabinet.ui.utils.UITheme;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

public class StyledTable extends JTable {

    public StyledTable(Object[][] data, String[] columns) {
        super(new DefaultTableModel(data, columns) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
        styleTable();
    }

    public StyledTable(String[] columns) {
        super(new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
        styleTable();
    }

    private void styleTable() {
        setBackground(UITheme.BG_CARD);
        setForeground(UITheme.TEXT_PRIMARY);
        setFont(new Font("Segoe UI", Font.PLAIN, 13));
        setRowHeight(42);
        setSelectionBackground(new Color(210, 242, 225));
        setSelectionForeground(UITheme.TEXT_PRIMARY);
        setGridColor(UITheme.BORDER);
        setShowVerticalLines(false);
        setIntercellSpacing(new Dimension(0, 1));
        setFillsViewportHeight(true);
        setBorder(null);
        getTableHeader().setReorderingAllowed(false);
        getTableHeader().setResizingAllowed(true);

        JTableHeader header = getTableHeader();
        header.setBackground(UITheme.PRIMARY);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 11));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER));
        header.setPreferredSize(new Dimension(0, 38));

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                lbl.setBackground(UITheme.PRIMARY);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
                lbl.setBorder(new javax.swing.border.EmptyBorder(0, 14, 0, 14));
                lbl.setText(value == null ? "" : value.toString().toUpperCase());
                return lbl;
            }
        };
        for (int i = 0; i < getColumnCount(); i++) {
            getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }

        setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                lbl.setBorder(new javax.swing.border.EmptyBorder(0, 14, 0, 14));
                if (isSelected) {
                    lbl.setBackground(new Color(210, 242, 225));
                    lbl.setForeground(UITheme.TEXT_PRIMARY);
                } else {
                    lbl.setBackground(row % 2 == 0 ? UITheme.BG_CARD : new Color(249, 252, 250));
                    lbl.setForeground(UITheme.TEXT_PRIMARY);
                }
                return lbl;
            }
        });
    }

    public void addRow(Object... values) {
        ((DefaultTableModel) getModel()).addRow(values);
    }

    public void clearRows() {
        ((DefaultTableModel) getModel()).setRowCount(0);
    }

    public JScrollPane inScrollPane() {
        JScrollPane scroll = new JScrollPane(this);
        UITheme.styleScrollPane(scroll);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }
}
