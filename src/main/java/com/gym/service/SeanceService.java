package com.gym.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.gym.dao.CoachDAO;
import com.gym.dao.InscriptionDAO;
import com.gym.dao.MembreDAO;
import com.gym.dao.SeanceDAO;
import com.gym.exception.DoublonInscriptionException;
import com.gym.exception.MembreIntrouvableException;
import com.gym.exception.SeanceCompleteException;
import com.gym.exception.ValidationException;
import com.gym.model.Coach;
import com.gym.model.Inscription;
import com.gym.model.Membre;
import com.gym.model.Seance;
import com.gym.model.StatutPresence;

public class SeanceService {

    private final CoachDAO coachDAO;
    private final SeanceDAO seanceDAO;
    private final InscriptionDAO inscriptionDAO;
    private final MembreDAO membreDAO;

    public SeanceService() {
        this(new CoachDAO(), new SeanceDAO(), new InscriptionDAO(), new MembreDAO());
    }

    public SeanceService(CoachDAO coachDAO, SeanceDAO seanceDAO, InscriptionDAO inscriptionDAO, MembreDAO membreDAO) {
        this.coachDAO = coachDAO;
        this.seanceDAO = seanceDAO;
        this.inscriptionDAO = inscriptionDAO;
        this.membreDAO = membreDAO;
    }

    public Seance creerSeance(Seance seance, Long coachId) {
        if (seance == null || seance.getTitre() == null || seance.getTitre().isBlank()) {
            throw new ValidationException("Le titre de la seance est obligatoire.");
        }
        if (seance.getCapacite() <= 0) {
            throw new ValidationException("La capacite de la seance doit etre superieure a 0.");
        }
        Coach coach = coachDAO.findById(coachId)
            .orElseThrow(() -> new ValidationException("Coach introuvable : " + coachId));
        seance.setCoach(coach);
        if (seance.getDate() == null) {
            seance.setDate(LocalDate.now());
        }
        return seanceDAO.save(seance);
    }

    public Inscription inscrireMembre(Long membreId, Long seanceId) {
        Membre membre = membreDAO.findById(membreId)
            .filter(m -> !m.isArchive())
            .orElseThrow(() -> new MembreIntrouvableException("Membre actif introuvable : " + membreId));

        Seance seance = seanceDAO.findById(seanceId)
            .orElseThrow(() -> new ValidationException("Seance introuvable : " + seanceId));

        if (inscriptionDAO.existsByMembreAndSeance(membreId, seanceId)) {
            throw new DoublonInscriptionException("Le membre est deja inscrit a cette seance.");
        }

        long inscrits = inscriptionDAO.countBySeance(seanceId);
        if (inscrits >= seance.getCapacite()) {
            throw new SeanceCompleteException("Capacite maximale atteinte pour cette seance.");
        }

        Inscription inscription = new Inscription();
        inscription.setMembre(membre);
        inscription.setSeance(seance);
        inscription.setDateInscription(LocalDateTime.now());
        inscription.setStatutPresence(StatutPresence.INSCRIT);
        return inscriptionDAO.save(inscription);
    }

    public Inscription marquerPresence(Long inscriptionId, StatutPresence statut) {
        if (statut == null) {
            throw new ValidationException("Statut de presence obligatoire.");
        }
        Inscription inscription = inscriptionDAO.findById(inscriptionId)
            .orElseThrow(() -> new ValidationException("Inscription introuvable : " + inscriptionId));
        inscription.setStatutPresence(statut);
        return inscriptionDAO.update(inscription);
    }

    public List<Seance> listerSeances() {
        return seanceDAO.findAllOrderByDate();
    }

    public List<Inscription> listerInscriptions(Long seanceId) {
        return inscriptionDAO.findBySeance(seanceId);
    }
}