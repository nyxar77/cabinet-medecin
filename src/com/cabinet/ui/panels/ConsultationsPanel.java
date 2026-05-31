package com.cabinet.ui.panels;

import com.cabinet.dao.impl.ConsultationDAOImpl;
import com.cabinet.dao.impl.RendezVousDAOImpl;
import com.cabinet.dao.interfaces.ConsultationDAO;
import com.cabinet.dao.interfaces.RendezVousDAO;
import com.cabinet.model.Consultation;
import com.cabinet.model.Patient;
import com.cabinet.model.RendezVous;
import com.cabinet.service.ConsultationService;
import com.cabinet.service.PatientService;
import com.cabinet.ui.components.StyledButton;
import com.cabinet.ui.components.StyledTable;
import com.cabinet.ui.dialogs.ConsultationDialog;
import com.cabinet.ui.utils.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ConsultationsPanel extends JPanel {

    private StyledTable table;
    private final List<String[]> consultations = new ArrayList<>();
    private final ConsultationDAO consultationDAO = new ConsultationDAOImpl();
    private final RendezVousDAO rendezVousDAO = new RendezVousDAOImpl();
    private final PatientService patientService = new PatientService();
    private final ConsultationService consultationService = new ConsultationService();
    private JLabel subtitle;

    public ConsultationsPanel() {
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_DARK);
        setBorder(new EmptyBorder(28, 32, 28, 32));
        loadConsultations();
        buildUI();
    }

    private void loadConsultations() {
        consultations.clear();
        for (Consultation consultation : consultationDAO.findAll()) {
            consultations.add(toRow(consultation));
        }
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBlock.setOpaque(false);
        JLabel title = new JLabel("Consultations");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(UITheme.TEXT_PRIMARY);
        subtitle = new JLabel(consultations.size() + " consultation(s) enregistrée(s)");
        subtitle.setFont(UITheme.FONT_BODY);
        subtitle.setForeground(UITheme.TEXT_MUTED);
        titleBlock.add(title);
        titleBlock.add(subtitle);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);

        JTextField searchField = new JTextField(18);
        styleSearch(searchField);

        StyledButton newBtn = new StyledButton("+ Nouvelle consultation");
        newBtn.addActionListener(e -> openAddDialog());

        actions.add(searchField);
        actions.add(newBtn);

        header.add(titleBlock, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);


        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split.setDividerLocation(320);
        split.setDividerSize(6);
        split.setBackground(UITheme.BG_DARK);
        split.setBorder(null);


        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(UITheme.BG_CARD);
        tableCard.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));

        table = new StyledTable(new String[]{"ID", "Patient", "Médecin", "Date", "Diagnostic", "Ordonnance"});
        refreshTable();

        JScrollPane scroll = table.inScrollPane();
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        bottomBar.setBackground(UITheme.BG_CARD);
        bottomBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));

        StyledButton viewBtn   = new StyledButton("Détails",   StyledButton.Variant.SECONDARY);
        StyledButton deleteBtn = new StyledButton("Supprimer", StyledButton.Variant.DANGER);

        viewBtn.addActionListener(e -> viewDetail());
        deleteBtn.addActionListener(e -> deleteSelected());

        bottomBar.add(viewBtn);
        bottomBar.add(deleteBtn);
        tableCard.add(bottomBar, BorderLayout.SOUTH);


        JPanel detailCard = buildDetailCard();

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateDetailCard(detailCard);
        });

        split.setTopComponent(tableCard);
        split.setBottomComponent(detailCard);

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterTable(searchField.getText()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterTable(searchField.getText()); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) {}
        });

        add(header, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
    }

    private JPanel buildDetailCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(UITheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1),
            new EmptyBorder(20, 24, 20, 24)
        ));

        JLabel placeholder = new JLabel("Sélectionnez une consultation pour voir les détails", SwingConstants.CENTER);
        placeholder.setFont(UITheme.FONT_BODY);
        placeholder.setForeground(UITheme.TEXT_MUTED);
        placeholder.setName("placeholder");
        card.add(placeholder, BorderLayout.CENTER);
        return card;
    }

    private void updateDetailCard(JPanel card) {
        int row = table.getSelectedRow();
        card.removeAll();

        if (row < 0) {
            JLabel ph = new JLabel("Sélectionnez une consultation pour voir les détails", SwingConstants.CENTER);
            ph.setFont(UITheme.FONT_BODY);
            ph.setForeground(UITheme.TEXT_MUTED);
            card.add(ph, BorderLayout.CENTER);
        } else {
            String patient    = (String) table.getValueAt(row, 1);
            String medecin    = (String) table.getValueAt(row, 2);
            String date       = (String) table.getValueAt(row, 3);
            String diagnostic = (String) table.getValueAt(row, 4);
            String ordonnance = (String) table.getValueAt(row, 5);

            JPanel detail = new JPanel(new GridLayout(1, 2, 20, 0));
            detail.setOpaque(false);

            JPanel left = infoBlock(
                new String[]{"Patient", "Médecin", "Date"},
                new String[]{patient, medecin, date}
            );
            JPanel right = infoBlock(
                new String[]{"Diagnostic", "Ordonnance"},
                new String[]{diagnostic, ordonnance}
            );

            detail.add(left);
            detail.add(right);

            JLabel headerLabel = new JLabel("Détail de la consultation - " + patient);
            headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            headerLabel.setForeground(UITheme.TEXT_PRIMARY);
            headerLabel.setBorder(new EmptyBorder(0, 0, 12, 0));

            card.add(headerLabel, BorderLayout.NORTH);
            card.add(detail, BorderLayout.CENTER);
        }

        card.revalidate();
        card.repaint();
    }

    private JPanel infoBlock(String[] labels, String[] values) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        for (int i = 0; i < labels.length; i++) {
            JLabel lbl = new JLabel(labels[i].toUpperCase());
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
            lbl.setForeground(UITheme.TEXT_MUTED);

            JLabel val = new JLabel(values[i]);
            val.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            val.setForeground(UITheme.TEXT_PRIMARY);

            panel.add(lbl);
            panel.add(val);
            panel.add(Box.createVerticalStrut(10));
        }
        return panel;
    }

    private void refreshTable() {
        table.clearRows();
        for (String[] c : consultations) table.addRow((Object[]) c);
    }

    private void filterTable(String query) {
        table.clearRows();
        String q = query.toLowerCase();
        for (String[] c : consultations) {
            boolean match = false;
            for (String v : c) if (v.toLowerCase().contains(q)) { match = true; break; }
            if (match) table.addRow((Object[]) c);
        }
    }

    private void openAddDialog() {
        ConsultationDialog dialog = new ConsultationDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this),
            rendezVousOptions()
        );
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            String[] data = dialog.getConsultationData("");
            Optional<Long> idRdv = parseLong(data[1]);
            if (idRdv.isPresent() && consultationService.genererConsultation(idRdv.get(), dialog.getObservations(), data[4], data[5])) {
                loadConsultations();
                refreshTable();
                subtitle.setText(consultations.size() + " consultation(s) enregistrée(s)");
            } else {
                JOptionPane.showMessageDialog(this, "Impossible d'enregistrer. Sélectionnez un rendez-vous existant.", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void viewDetail() {
        int row = table.getSelectedRow();
        if (row < 0) { showNoSelection(); return; }
        String html = "<html><body style='font-family:Segoe UI;padding:10px;font-size:12px'>" +
            "<b>Patient :</b> " + table.getValueAt(row, 1) + "<br><br>" +
            "<b>Médecin :</b> " + table.getValueAt(row, 2) + "<br>" +
            "<b>Date :</b> " + table.getValueAt(row, 3) + "<br><br>" +
            "<b>Diagnostic :</b><br>" + table.getValueAt(row, 4) + "<br><br>" +
            "<b>Ordonnance :</b><br>" + table.getValueAt(row, 5) +
            "</body></html>";
        JOptionPane.showMessageDialog(this, html, "Détails de la consultation", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showNoSelection(); return; }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Supprimer cette consultation ?", "Confirmer",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(this, "La suppression des consultations n'existe pas encore dans le backend.", "Non disponible", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showNoSelection() {
        JOptionPane.showMessageDialog(this, "Veuillez sélectionner une consultation.", "Aucune sélection", JOptionPane.INFORMATION_MESSAGE);
    }

    private String[] toRow(Consultation consultation) {
        Optional<RendezVous> rdv = rendezVousDAO.findById(consultation.getIdRendezVous());
        String patientName = rdv
            .flatMap(r -> patientService.trouverPatientParId(r.getIdPatient()))
            .map(Patient::getNom)
            .orElse("RDV #" + consultation.getIdRendezVous());
        String medecin = rdv.map(r -> "Médecin #" + r.getIdMedecin()).orElse("");

        return new String[]{
            String.valueOf(consultation.getIdConsultation()),
            patientName,
            medecin,
            consultation.getDateConsultation() != null ? consultation.getDateConsultation().toString() : "",
            consultation.getDiagnostic() != null ? consultation.getDiagnostic() : "",
            consultation.getOrdonnance() != null ? consultation.getOrdonnance() : ""
        };
    }

    private Optional<Long> parseLong(String text) {
        if (text == null || text.isBlank()) {
            return Optional.empty();
        }
        String trimmed = text.trim();
        StringBuilder digits = new StringBuilder();
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (Character.isDigit(c)) {
                digits.append(c);
            } else {
                break;
            }
        }
        if (digits.length() > 0) {
            trimmed = digits.toString();
        }
        try {
            return Optional.of(Long.parseLong(trimmed));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private String[] rendezVousOptions() {
        List<RendezVous> rendezVous = rendezVousDAO.findAll();
        String[] options = new String[rendezVous.size()];
        for (int i = 0; i < rendezVous.size(); i++) {
            RendezVous rdv = rendezVous.get(i);
            String patient = patientService.trouverPatientParId(rdv.getIdPatient())
                .map(Patient::getNom)
                .orElse("Patient #" + rdv.getIdPatient());
            options[i] = rdv.getIdRendezVous() + " - " + patient + " - " + rdv.getDateRendezVous() + " " + rdv.getHeureRendezVous();
        }
        return options;
    }

    private void styleSearch(JTextField field) {
        UITheme.styleInput(field);
    }
}
