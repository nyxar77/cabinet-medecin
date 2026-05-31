package com.cabinet.ui.dialogs;

import com.cabinet.ui.components.StyledButton;
import com.cabinet.ui.utils.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class PatientDialog extends JDialog {

    private boolean confirmed = false;
    private JTextField nomField, dateField, adresseField, telField;
    private JComboBox<String> sexeBox, assuranceBox;

    public PatientDialog(JFrame parent, String[] existingData) {
        super(parent, existingData == null ? "Nouveau patient" : "Modifier patient", true);
        setSize(480, 500);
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
        JLabel title = new JLabel(data == null ? "Nouveau patient" : "Modifier : " + data[1]);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);


        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.BG_DARK);
        form.setBorder(new EmptyBorder(24, 28, 24, 28));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);

        nomField        = field(data != null ? data[1] : "");
        dateField       = field(data != null ? data[2] : "jj/mm/aaaa");
        adresseField    = field(data != null ? data[4] : "");
        telField        = field(data != null ? data[5] : "");
        sexeBox         = combo(new String[]{"Masculin", "Féminin"}, data != null ? data[3] : "Masculin");
        assuranceBox    = combo(new String[]{"CNSS", "CNOPS", "RAMED", "AMO", "Aucune"}, data != null ? data[6] : "CNSS");

        addRow(form, gbc, 0, "Nom complet *",       nomField);
        addRow(form, gbc, 1, "Date de naissance *",  dateField);
        addRow(form, gbc, 2, "Sexe *",               sexeBox);
        addRow(form, gbc, 3, "Adresse",              adresseField);
        addRow(form, gbc, 4, "Téléphone",            telField);
        addRow(form, gbc, 5, "Assurance",            assuranceBox);


        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 16));
        buttons.setBackground(UITheme.BG_CARD);
        buttons.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));

        StyledButton cancelBtn = new StyledButton("Annuler", StyledButton.Variant.SECONDARY);
        StyledButton saveBtn   = new StyledButton(data == null ? "Enregistrer" : "Modifier");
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

    private JTextField field(String value) {
        JTextField f = new JTextField(value);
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
        if (nomField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le nom est obligatoire.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() { return confirmed; }

    public String[] getPatientData(String id) {
        return new String[]{
            id,
            nomField.getText().trim(),
            dateField.getText().trim(),
            (String) sexeBox.getSelectedItem(),
            adresseField.getText().trim(),
            telField.getText().trim(),
            (String) assuranceBox.getSelectedItem()
        };
    }
}
