package com.cabinet.ui.dialogs;

import com.cabinet.ui.components.StyledButton;
import com.cabinet.ui.utils.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ConsultationDialog extends JDialog {

    private boolean confirmed = false;
    private JTextField medecinField, dateField;
    private JComboBox<String> rendezVousBox;
    private JTextArea observationsArea, diagnosticArea, ordonnanceArea;
    private final String[] rendezVousOptions;

    public ConsultationDialog(JFrame parent) {
        this(parent, null);
    }

    public ConsultationDialog(JFrame parent, String[] rendezVousOptions) {
        super(parent, "Nouvelle consultation", true);
        this.rendezVousOptions = rendezVousOptions;
        setSize(560, 580);
        setLocationRelativeTo(parent);
        setResizable(true);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_DARK);


        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(new EmptyBorder(16, 24, 16, 24));
        JLabel title = new JLabel("Saisie de consultation");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);


        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.BG_DARK);
        form.setBorder(new EmptyBorder(20, 24, 10, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 4, 5, 4);

        rendezVousBox = combo(rendezVousOptions != null ? rendezVousOptions : new String[0]);
        medecinField = field("Dr. Hassan");
        dateField    = field(java.time.LocalDate.now().toString());

        observationsArea = textArea();
        diagnosticArea   = textArea();
        ordonnanceArea   = textArea();

        addRow(form, gbc, 0, "Rendez-vous *", rendezVousBox);
        addRow(form, gbc, 1, "Médecin *",     medecinField);
        addRow(form, gbc, 2, "Date *",        dateField);

        gbc.insets = new Insets(8, 4, 4, 4);
        addAreaRow(form, gbc, 3, "Observations", observationsArea);
        addAreaRow(form, gbc, 4, "Diagnostic *", diagnosticArea);
        addAreaRow(form, gbc, 5, "Ordonnance",   ordonnanceArea);

        JScrollPane formScroll = new JScrollPane(form);
        UITheme.styleScrollPane(formScroll);
        formScroll.getViewport().setBackground(UITheme.BG_DARK);
        formScroll.setBorder(null);


        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 14));
        buttons.setBackground(UITheme.BG_CARD);
        buttons.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));

        StyledButton cancelBtn = new StyledButton("Annuler", StyledButton.Variant.SECONDARY);
        StyledButton saveBtn   = new StyledButton("Enregistrer la consultation", StyledButton.Variant.SUCCESS);
        cancelBtn.addActionListener(e -> dispose());
        saveBtn.addActionListener(e -> save());

        buttons.add(cancelBtn);
        buttons.add(saveBtn);

        root.add(header, BorderLayout.NORTH);
        root.add(formScroll, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row, String label, JComponent comp) {
        gbc.gridy = row; gbc.gridx = 0; gbc.weightx = 0.3; gbc.weighty = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(UITheme.TEXT_SECONDARY);
        form.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        form.add(comp, gbc);
    }

    private void addAreaRow(JPanel form, GridBagConstraints gbc, int row, String label, JTextArea area) {
        gbc.gridy = row; gbc.gridx = 0; gbc.weightx = 0.3; gbc.weighty = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(UITheme.TEXT_SECONDARY);
        form.add(lbl, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7; gbc.fill = GridBagConstraints.BOTH; gbc.weighty = 1.0;
        JScrollPane scroll = new JScrollPane(area);
        UITheme.styleScrollPane(scroll);
        scroll.setPreferredSize(new Dimension(0, 70));
        form.add(scroll, gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weighty = 0;
    }

    private JTextField field(String val) {
        JTextField f = new JTextField(val);
        UITheme.styleInput(f);
        return f;
    }

    private JComboBox<String> combo(String[] values) {
        JComboBox<String> box = new JComboBox<>(values);
        UITheme.styleCombo(box);
        return box;
    }

    private JTextArea textArea() {
        JTextArea area = new JTextArea(3, 20);
        UITheme.styleTextArea(area);
        return area;
    }

    private void save() {
        if (rendezVousBox.getSelectedItem() == null || diagnosticArea.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le rendez-vous et le diagnostic sont obligatoires.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() { return confirmed; }

    public String[] getConsultationData(String id) {
        return new String[]{
            id,
            rendezVousBox.getSelectedItem().toString(),
            medecinField.getText().trim(),
            dateField.getText().trim(),
            diagnosticArea.getText().trim(),
            ordonnanceArea.getText().trim()
        };
    }

    public String getObservations() {
        return observationsArea.getText().trim();
    }
}
