package com.cabinet.ui.panels;

import com.cabinet.dao.impl.RendezVousDAOImpl;
import com.cabinet.dao.interfaces.RendezVousDAO;
import com.cabinet.model.Patient;
import com.cabinet.model.RendezVous;
import com.cabinet.model.enums.StatutRendezVous;
import com.cabinet.service.PatientService;
import com.cabinet.ui.components.StyledButton;
import com.cabinet.ui.components.StyledTable;
import com.cabinet.ui.dialogs.RendezVousDialog;
import com.cabinet.ui.utils.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RendezVousPanel extends JPanel {

    private StyledTable table;
    private final List<String[]> rdvList = new ArrayList<>();
    private JLabel countLabel;
    private final RendezVousDAO rendezVousDAO = new RendezVousDAOImpl();
    private final PatientService patientService = new PatientService();

    public RendezVousPanel() {
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_DARK);
        setBorder(new EmptyBorder(28, 32, 28, 32));
        loadRendezVous();
        buildUI();
    }

    private void loadRendezVous() {
        rdvList.clear();
        for (RendezVous rdv : rendezVousDAO.findAll()) {
            rdvList.add(toRow(rdv));
        }
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBlock.setOpaque(false);
        JLabel title = new JLabel("Rendez-vous");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(UITheme.TEXT_PRIMARY);
        countLabel = new JLabel(rdvList.size() + " rendez-vous");
        countLabel.setFont(UITheme.FONT_BODY);
        countLabel.setForeground(UITheme.TEXT_MUTED);
        titleBlock.add(title);
        titleBlock.add(countLabel);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);

        String[] statuts = {"Tous", "PLANIFIE", "CONFIRME", "HONORE", "ANNULE"};
        JComboBox<String> filterBox = new JComboBox<>(statuts);
        styleCombo(filterBox);

        StyledButton addBtn = new StyledButton("+ Nouveau rendez-vous");
        addBtn.addActionListener(e -> openAddDialog());

        actions.add(new JLabel("Filtrer : ") {{ setForeground(UITheme.TEXT_MUTED); setFont(UITheme.FONT_BODY); }});
        actions.add(filterBox);
        actions.add(addBtn);

        header.add(titleBlock, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(UITheme.BG_CARD);
        tableCard.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));

        table = new StyledTable(new String[]{"ID", "Patient", "Médecin", "Date", "Heure", "Motif", "Statut"});
        refreshTable();
        tableCard.add(table.inScrollPane(), BorderLayout.CENTER);


        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        bottomBar.setBackground(UITheme.BG_CARD);
        bottomBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));

        StyledButton confirmBtn  = new StyledButton("Confirmer", StyledButton.Variant.SUCCESS);
        StyledButton cancelBtn   = new StyledButton("Annuler",   StyledButton.Variant.DANGER);
        StyledButton completeBtn = new StyledButton("Honorer",   StyledButton.Variant.SECONDARY);
        StyledButton deleteBtn   = new StyledButton("Supprimer", StyledButton.Variant.DANGER);

        confirmBtn.addActionListener(e  -> updateStatus(StatutRendezVous.CONFIRME));
        cancelBtn.addActionListener(e   -> updateStatus(StatutRendezVous.ANNULE));
        completeBtn.addActionListener(e -> updateStatus(StatutRendezVous.HONORE));
        deleteBtn.addActionListener(e   -> deleteSelected());

        bottomBar.add(completeBtn);
        bottomBar.add(confirmBtn);
        bottomBar.add(cancelBtn);
        bottomBar.add(deleteBtn);
        tableCard.add(bottomBar, BorderLayout.SOUTH);

        filterBox.addActionListener(e -> {
            String selected = (String) filterBox.getSelectedItem();
            filterTable("Tous".equals(selected) ? "" : selected);
        });

        add(header, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }

    private void refreshTable() {
        table.clearRows();
        for (String[] r : rdvList) table.addRow((Object[]) r);
    }

    private void filterTable(String statut) {
        table.clearRows();
        for (String[] r : rdvList) {
            if (statut.isEmpty() || r[6].equals(statut)) table.addRow((Object[]) r);
        }
    }

    private void openAddDialog() {
        RendezVousDialog dialog = new RendezVousDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this),
            null,
            patientOptions()
        );
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            Optional<RendezVous> rdv = fromRow(dialog.getRdvData(""));
            if (rdv.isPresent() && rendezVousDAO.save(rdv.get())) {
                loadRendezVous();
                refreshTable();
                countLabel.setText(rdvList.size() + " rendez-vous");
            } else {
                JOptionPane.showMessageDialog(this, "Impossible d'enregistrer le rendez-vous. Utilisez un ID patient existant ou un nom exact.", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateStatus(StatutRendezVous newStatus) {
        int row = table.getSelectedRow();
        if (row < 0) { showNoSelection(); return; }
        String id = (String) table.getValueAt(row, 0);
        Optional<RendezVous> rdv = rendezVousDAO.findById(Long.parseLong(id));
        if (rdv.isPresent()) {
            rdv.get().setStatut(newStatus);
            rendezVousDAO.update(rdv.get());
        }
        loadRendezVous();
        refreshTable();
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showNoSelection(); return; }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Supprimer ce rendez-vous ?", "Confirmer",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            String id = (String) table.getValueAt(row, 0);
            if (rendezVousDAO.delete(Long.parseLong(id))) {
                loadRendezVous();
                refreshTable();
                countLabel.setText(rdvList.size() + " rendez-vous");
            } else {
                JOptionPane.showMessageDialog(this, "Impossible de supprimer le rendez-vous.", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showNoSelection() {
        JOptionPane.showMessageDialog(this, "Veuillez sélectionner un rendez-vous.", "Aucune sélection", JOptionPane.INFORMATION_MESSAGE);
    }

    private String[] toRow(RendezVous rdv) {
        String patientName = patientService.trouverPatientParId(rdv.getIdPatient())
            .map(Patient::getNom)
            .orElse("Patient #" + rdv.getIdPatient());
        return new String[]{
            String.valueOf(rdv.getIdRendezVous()),
            patientName,
            "Médecin #" + rdv.getIdMedecin(),
            rdv.getDateRendezVous() != null ? rdv.getDateRendezVous().toString() : "",
            rdv.getHeureRendezVous() != null ? rdv.getHeureRendezVous().toString() : "",
            rdv.getMotif() != null ? rdv.getMotif() : "",
            rdv.getStatut() != null ? rdv.getStatut().name() : StatutRendezVous.PLANIFIE.name()
        };
    }

    private Optional<RendezVous> fromRow(String[] row) {
        Optional<Long> patientId = findPatientId(row[1]);
        if (patientId.isEmpty()) {
            return Optional.empty();
        }

        try {
            RendezVous rdv = new RendezVous();
            rdv.setIdPatient(patientId.get());
            rdv.setIdMedecin(parseLong(row[2]).orElse(1L));
            rdv.setDateRendezVous(LocalDate.parse(row[3]));
            rdv.setHeureRendezVous(LocalTime.parse(row[4]));
            rdv.setMotif(row[5]);
            rdv.setStatut(parseStatut(row[6]));
            return Optional.of(rdv);
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    private Optional<Long> findPatientId(String text) {
        Optional<Long> asId = parseLong(text);
        if (asId.isPresent() && patientService.trouverPatientParId(asId.get()).isPresent()) {
            return asId;
        }
        return patientService.récupérerTousLesPatients().stream()
            .filter(p -> p.getNom() != null && p.getNom().equalsIgnoreCase(text.trim()))
            .map(Patient::getIdPatient)
            .findFirst();
    }

    private String[] patientOptions() {
        List<Patient> patients = patientService.récupérerTousLesPatients();
        String[] options = new String[patients.size()];
        for (int i = 0; i < patients.size(); i++) {
            Patient patient = patients.get(i);
            options[i] = patient.getIdPatient() + " - " + patient.getNom();
        }
        return options;
    }

    private Optional<Long> parseLong(String text) {
        if (text == null) {
            return Optional.empty();
        }
        String digits = text.replaceAll("[^0-9]", "");
        if (digits.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Long.parseLong(digits));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private StatutRendezVous parseStatut(String text) {
        if (text == null) {
            return StatutRendezVous.PLANIFIE;
        }
        String normalized = text.trim()
            .replace("É", "E")
            .replace("é", "e")
            .replace("È", "E")
            .replace("è", "e")
            .replace("À", "A")
            .replace("à", "a")
            .toUpperCase();
        return switch (normalized) {
            case "CONFIRME" -> StatutRendezVous.CONFIRME;
            case "ANNULE" -> StatutRendezVous.ANNULE;
            case "TERMINE", "HONORE" -> StatutRendezVous.HONORE;
            default -> StatutRendezVous.PLANIFIE;
        };
    }

    private void styleCombo(JComboBox<?> box) {
        UITheme.styleCombo(box);
    }
}
