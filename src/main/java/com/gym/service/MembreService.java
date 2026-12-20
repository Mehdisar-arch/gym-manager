package com.gym.service;

import java.time.LocalDate;
import java.util.List;

import com.gym.dao.MembreDAO;
import com.gym.exception.MembreIntrouvableException;
import com.gym.exception.ValidationException;
import com.gym.model.Membre;
import com.gym.model.Role;
import com.gym.model.StatutAbonnement;

public class MembreService {

    private final MembreDAO membreDAO;
    private final AuthService authService;

    public MembreService(AuthService authService) {
        this(new MembreDAO(), authService);
    }

    public MembreService(MembreDAO membreDAO, AuthService authService) {
        this.membreDAO = membreDAO;
        this.authService = authService;
    }

    public Membre creerMembre(Membre membre) {
        validerMembre(membre);
        membre.setArchive(false);
        if (membre.getDateInscription() == null) {
            membre.setDateInscription(LocalDate.now());
        }
        return membreDAO.save(membre);
    }

    public Membre modifierMembre(Membre membre) {
        if (membre == null || membre.getId() == null) {
            throw new ValidationException("Identifiant membre requis pour la modification.");
        }
        validerMembre(membre);
        return membreDAO.update(membre);
    }

    public void archiverMembre(Long membreId) {
        authService.exigerRole(Role.ADMINISTRATEUR);
        Membre membre = membreDAO.findById(membreId)
            .orElseThrow(() -> new MembreIntrouvableException("Membre introuvable : " + membreId));
        membre.setArchive(true);
        membreDAO.update(membre);
    }

    public List<Membre> listerMembresActifs() {
        return membreDAO.findAllActifsNonArchives();
    }

    public List<Membre> rechercherMembres(String terme) {
        if (terme == null || terme.isBlank()) {
            return membreDAO.findAllActifsNonArchives();
        }
        return membreDAO.search(terme);
    }

    public List<Membre> listerMembresAvecAbonnementActif() {
        return membreDAO.findByStatutAbonnement(StatutAbonnement.ACTIF, LocalDate.now());
    }

    private void validerMembre(Membre membre) {
        if (membre == null) {
            throw new ValidationException("Les informations du membre sont obligatoires.");
        }
        if (membre.getNom() == null || membre.getNom().isBlank()) {
            throw new ValidationException("Le nom du membre est obligatoire.");
        }
        if (membre.getPrenom() == null || membre.getPrenom().isBlank()) {
            throw new ValidationException("Le prenom du membre est obligatoire.");
        }
        if (membre.getTelephone() == null || membre.getTelephone().isBlank()) {
            throw new ValidationException("Le telephone du membre est obligatoire.");
        }
    }
}