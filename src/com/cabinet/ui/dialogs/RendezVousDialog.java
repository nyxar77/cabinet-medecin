package com.cabinet.ui.dialogs;

import com.cabinet.ui.components.StyledButton;
import com.cabinet.ui.utils.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RendezVousDialog extends JDialog {

    private boolean confirmed = false;
    private JTextField patientField, medecinField, dateField, heureField, motifField;
    private JComboBox<String> patientBox, statutBox;
    private final String[] patientOptions;

    public RendezVousDialog(JFrame parent, String[] existingData) {
        this(parent, existingData, null);
    }

    public RendezVousDialog(JFrame parent, String[] existingData, String[] patientOptions) {
        super(parent, existingData == null ? "Nouveau rendez-vous" : "Modifier rendez-vous", true);
        this.patientOptions = patientOptions;
        setSize(460, 440);
        setLocationRelativeTo(parent);
        setResizable(false);
        buildUI(existingData);
    }

    private void buildUI(String[] data) {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_DARK);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(new EmptyBorder(16, 24, 16, 24));
        JLabel title = new JLabel(data == null ? "Nouveau rendez-vous" : "Modifier rendez-vous");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.BG_DARK);
        form.setBorder(new EmptyBorder(24, 28, 24, 28));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(7, 4, 7, 4);

        if (patientOptions != null && patientOptions.length > 0) {
            patientBox = combo(patientOptions, data != null ? data[1] : patientOptions[0]);
        } else {
            patientField = field(data != null ? data[1] : "");
        }
        medecinField = field(data != null ? data[2] : "Dr. Hassan");
        dateField    = field(data != null ? data[3] : java.time.LocalDate.now().toString());
        heureField   = field(data != null ? data[4] : "09:00");
        motifField   = field(data != null ? data[5] : "");
        statutBox    = combo(new String[]{"PLANIFIÉ", "CONFIRMÉ", "TERMINÉ", "ANNULÉ"}, data != null ? data[6] : "PLANIFIÉ");

        addRow(form, gbc, 0, "Patient *",    patientBox != null ? patientBox : patientField);
        addRow(form, gbc, 1, "Médecin *",    medecinField);
        addRow(form, gbc, 2, "Date *",       dateField);
        addRow(form, gbc, 3, "Heure *",      heureField);
        addRow(form, gbc, 4, "Motif",        motifField);
        addRow(form, gbc, 5, "Statut",       statutBox);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 14));
        buttons.setBackground(UITheme.BG_CARD);
        buttons.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));

        StyledButton cancelBtn = new StyledButton("Annuler", StyledButton.Variant.SECONDARY);
        StyledButton saveBtn   = new StyledButton(data == null ? "Planifier" : "Modifier");
        cancelBtn.addActionListener(e -> dispose());
        saveBtn.addActionListener(e -> save());

        buttons.add(cancelBtn);
        buttons.add(saveBtn);

        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row, String label, JComponent comp) {
        gbc.gridy = row;
        gbc.gridx = 0; gbc.weightx = 0.3;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(UITheme.TEXT_SECONDARY);
        form.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        form.add(comp, gbc);
    }

    private JTextField field(String val) {
        JTextField f = new JTextField(val);
        UITheme.styleInput(f);
        return f;
    }

    private JComboBox<String> combo(String[] items, String selected) {
        JComboBox<String> box = new JComboBox<>(items);
        box.setSelectedItem(selected);
        UITheme.styleCombo(box);
        return box;
    }

    private void save() {
        if (getPatientValue().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le patient est obligatoire.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() { return confirmed; }

    public String[] getRdvData(String id) {
        return new String[]{
            id,
            getPatientValue(),
            medecinField.getText().trim(),
            dateField.getText().trim(),
            heureField.getText().trim(),
            motifField.getText().trim(),
            (String) statutBox.getSelectedItem()
        };
    }

    private String getPatientValue() {
        if (patientBox != null) {
            Object selected = patientBox.getSelectedItem();
            return selected == null ? "" : selected.toString().trim();
        }
        return patientField == null ? "" : patientField.getText().trim();
    }
}
