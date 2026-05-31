package com.cabinet.ui.panels;

import com.cabinet.model.Patient;
import com.cabinet.model.enums.Assurance;
import com.cabinet.model.enums.Sexe;
import com.cabinet.service.PatientService;
import com.cabinet.ui.components.StyledButton;
import com.cabinet.ui.components.StyledTable;
import com.cabinet.ui.dialogs.PatientDialog;
import com.cabinet.ui.utils.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PatientsPanel extends JPanel {

    private StyledTable table;
    private final List<String[]> patients = new ArrayList<>();
    private JLabel countLabel;
    private final PatientService patientService = new PatientService();
    private static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public PatientsPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(UITheme.BG_DARK);
        setBorder(new EmptyBorder(28, 32, 28, 32));
        loadPatients();
        buildUI();
    }

    private void loadPatients() {
        patients.clear();
        for (Patient patient : patientService.récupérerTousLesPatients()) {
            patients.add(toRow(patient));
        }
    }

    private void buildUI() {

        JPanel header = new JPanel(new BorderLayout(0, 0));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBlock.setOpaque(false);

        JLabel title = new JLabel("Gestion des Patients");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(UITheme.TEXT_PRIMARY);

        countLabel = new JLabel(patients.size() + " patient(s) enregistré(s)");
        countLabel.setFont(UITheme.FONT_BODY);
        countLabel.setForeground(UITheme.TEXT_MUTED);

        titleBlock.add(title);
        titleBlock.add(countLabel);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);

        JTextField searchField = new JTextField(18);
        styleSearchField(searchField);

        StyledButton addBtn = new StyledButton("+ Nouveau patient", StyledButton.Variant.PRIMARY);
        addBtn.addActionListener(e -> openAddDialog());

        actions.add(searchField);
        actions.add(addBtn);

        header.add(titleBlock, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);


        JPanel tableCard = new JPanel(new BorderLayout(0, 0));
        tableCard.setBackground(UITheme.BG_CARD);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1),
            new EmptyBorder(0, 0, 0, 0)
        ));

        table = new StyledTable(new String[]{"ID", "Nom complet", "Date naissance", "Sexe", "Adresse", "Téléphone", "Assurance"});
        refreshTable();

        JScrollPane scroll = table.inScrollPane();
        tableCard.add(scroll, BorderLayout.CENTER);


        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        bottomBar.setBackground(UITheme.BG_CARD);
        bottomBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));

        StyledButton editBtn   = new StyledButton("Modifier",  StyledButton.Variant.SECONDARY);
        StyledButton deleteBtn = new StyledButton("Supprimer", StyledButton.Variant.DANGER);
        StyledButton viewBtn   = new StyledButton("Détails",   StyledButton.Variant.SECONDARY);

        editBtn.addActionListener(e -> editSelected());
        deleteBtn.addActionListener(e -> deleteSelected());
        viewBtn.addActionListener(e -> viewSelected());

        bottomBar.add(viewBtn);
        bottomBar.add(editBtn);
        bottomBar.add(deleteBtn);
        tableCard.add(bottomBar, BorderLayout.SOUTH);


        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterTable(searchField.getText()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterTable(searchField.getText()); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) {}
        });

        add(header, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }

    private void refreshTable() {
        table.clearRows();
        for (String[] p : patients) {
            table.addRow((Object[]) p);
        }
    }

    private void filterTable(String query) {
        table.clearRows();
        String q = query.toLowerCase();
        for (String[] p : patients) {
            boolean match = false;
            for (String val : p) if (val.toLowerCase().contains(q)) { match = true; break; }
            if (match) table.addRow((Object[]) p);
        }
    }

    private void openAddDialog() {
        PatientDialog dialog = new PatientDialog((JFrame) SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            Patient patient = fromRow(dialog.getPatientData(""));
            if (patientService.enregistrerPatient(patient)) {
                loadPatients();
                refreshTable();
                updateCount();
            } else {
                JOptionPane.showMessageDialog(this, "Impossible d'enregistrer le patient.", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showNoSelection(); return; }
        String[] current = getRowData(row);
        PatientDialog dialog = new PatientDialog((JFrame) SwingUtilities.getWindowAncestor(this), current);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            String id = (String) table.getValueAt(row, 0);
            Patient updated = fromRow(dialog.getPatientData(id));
            updated.setIdPatient(Long.parseLong(id));
            if (patientService.modifierPatient(updated)) {
                loadPatients();
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Impossible de modifier le patient.", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showNoSelection(); return; }
        String nom = (String) table.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Supprimer le patient « " + nom + " » ?",
            "Confirmer la suppression", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            String id = (String) table.getValueAt(row, 0);
            if (patientService.supprimerPatient(Long.parseLong(id))) {
                loadPatients();
                refreshTable();
                updateCount();
            } else {
                JOptionPane.showMessageDialog(this, "Impossible de supprimer le patient.", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void viewSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showNoSelection(); return; }
        StringBuilder sb = new StringBuilder("<html><body style='font-family:Segoe UI;padding:10px'>");
        String[] cols = {"ID", "Nom", "Date de naissance", "Sexe", "Adresse", "Téléphone", "Assurance"};
        for (int i = 0; i < cols.length; i++) {
            sb.append("<b>").append(cols[i]).append(" :</b> ")
              .append(table.getValueAt(row, i)).append("<br>");
        }
        sb.append("</body></html>");
        JOptionPane.showMessageDialog(this, sb.toString(), "Détails du patient", JOptionPane.INFORMATION_MESSAGE);
    }

    private String[] getRowData(int row) {
        String[] data = new String[table.getColumnCount()];
        for (int i = 0; i < data.length; i++) data[i] = (String) table.getValueAt(row, i);
        return data;
    }

    private void showNoSelection() {
        JOptionPane.showMessageDialog(this, "Veuillez sélectionner un patient.", "Aucune sélection", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateCount() {
        countLabel.setText(patients.size() + " patient(s) enregistré(s)");
    }

    private String[] toRow(Patient patient) {
        LocalDate date = patient.getDateDeNaissance();
        return new String[]{
            String.valueOf(patient.getIdPatient()),
            value(patient.getNom()),
            date != null ? date.format(DISPLAY_DATE) : "",
            patient.getSexe() == Sexe.FEMININ ? "Féminin" : "Masculin",
            value(patient.getAdresse()),
            value(patient.getTelephone()),
            patient.getAssurance() != null ? patient.getAssurance().name() : "AUCUNE"
        };
    }

    private Patient fromRow(String[] row) {
        Patient patient = new Patient();
        patient.setNom(row[1]);
        patient.setDateDeNaissance(parseDate(row[2]).orElse(null));
        patient.setSexe("Féminin".equalsIgnoreCase(row[3]) ? Sexe.FEMININ : Sexe.MASCULIN);
        patient.setAdresse(row[4]);
        patient.setTelephone(row[5]);
        patient.setAssurance(parseAssurance(row[6]));
        patient.setCreePar("UI");
        patient.setDateCreation(LocalDate.now());
        return patient;
    }

    private Optional<LocalDate> parseDate(String text) {
        if (text == null || text.isBlank() || "jj/mm/aaaa".equalsIgnoreCase(text.trim())) {
            return Optional.empty();
        }
        try {
            return Optional.of(LocalDate.parse(text.trim(), DISPLAY_DATE));
        } catch (DateTimeParseException ignored) {
            try {
                return Optional.of(LocalDate.parse(text.trim()));
            } catch (DateTimeParseException e) {
                return Optional.empty();
            }
        }
    }

    private Assurance parseAssurance(String text) {
        if (text == null || text.isBlank() || "Aucune".equalsIgnoreCase(text) || "RAMED".equalsIgnoreCase(text)) {
            return Assurance.AUCUNE;
        }
        try {
            return Assurance.valueOf(text.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return Assurance.AUCUNE;
        }
    }

    private String value(String text) {
        return text == null ? "" : text;
    }

    private void styleSearchField(JTextField field) {
        UITheme.styleInput(field);
    }
}
