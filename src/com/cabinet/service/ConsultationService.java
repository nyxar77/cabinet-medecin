package com.cabinet.service;

import com.cabinet.dao.impl.ConsultationDAOImpl;
import com.cabinet.dao.impl.RendezVousDAOImpl;
import com.cabinet.dao.interfaces.ConsultationDAO;
import com.cabinet.dao.interfaces.RendezVousDAO;
import com.cabinet.model.Consultation;
import com.cabinet.model.RendezVous;
import com.cabinet.model.enums.StatutRendezVous;

import java.time.LocalDate;
import java.util.Optional;

public class ConsultationService {

    private final ConsultationDAO consultationDAO;
    private final RendezVousDAO rendezVousDAO;

    public ConsultationService() {
        this.consultationDAO = new ConsultationDAOImpl();
        this.rendezVousDAO = new RendezVousDAOImpl();
    }

    /**
     * Effectue une consultation : crée l'enregistrement et passe le RDV associé en "HONORE"
     */
    public boolean genererConsultation(Long idRendezVous, String observations, String diagnostic, String ordonnance) {
        Optional<RendezVous> rdvOpt = rendezVousDAO.findById(idRendezVous);

        if (rdvOpt.isEmpty()) {
            System.out.println("Erreur : Aucun rendez-vous trouvé avec l'ID " + idRendezVous);
            return false;
        }

        RendezVous rdv = rdvOpt.get();


        Consultation consultation = new Consultation();
        consultation.setIdRendezVous(idRendezVous);
        consultation.setDateConsultation(LocalDate.now());
        consultation.setObservations(observations);
        consultation.setDiagnostic(diagnostic);
        consultation.setOrdonnance(ordonnance);

        if (consultationDAO.save(consultation)) {

            rdv.setStatut(StatutRendezVous.HONORE);
            rendezVousDAO.update(rdv);
            return true;
        }
        return false;
    }
}
