package com.gym.service;

import java.time.LocalDate;
import java.util.List;

import com.gym.dao.AbonnementDAO;
import com.gym.dao.MembreDAO;
import com.gym.exception.MembreIntrouvableException;
import com.gym.exception.ValidationException;
import com.gym.model.Abonnement;
import com.gym.model.Membre;
import com.gym.model.StatutAbonnement;
import com.gym.model.TypeAbonnement;

public class AbonnementService {

    private final AbonnementDAO abonnementDAO;
    private final MembreDAO membreDAO;

    public AbonnementService() {
        this(new AbonnementDAO(), new MembreDAO());
    }

    public AbonnementService(AbonnementDAO abonnementDAO, MembreDAO membreDAO) {
        this.abonnementDAO = abonnementDAO;
        this.membreDAO = membreDAO;
    }

    public Abonnement souscrireAbonnement(Long membreId, TypeAbonnement type, LocalDate dateDebut) {
        if (type == null || type.getDureeMois() <= 0) {
            throw new ValidationException("Type d'abonnement invalide.");
        }
        LocalDate debut = (dateDebut != null) ? dateDebut : LocalDate.now();
        LocalDate fin = debut.plusMonths(type.getDureeMois());

        Membre membre = membreDAO.findById(membreId)
            .filter(m -> !m.isArchive())
            .orElseThrow(() -> new MembreIntrouvableException("Membre actif introuvable : " + membreId));

        if (abonnementDAO.existsChevauchementActif(membreId, debut, fin)) {
            throw new ValidationException("Un abonnement actif chevauche deja cette periode.");
        }

        Abonnement abonnement = new Abonnement();
        abonnement.setMembre(membre);
        abonnement.setTypeAbonnement(type);
        abonnement.setDateDebut(debut);
        abonnement.setDateFin(fin);
        abonnement.setStatut(StatutAbonnement.ACTIF);
        return abonnementDAO.save(abonnement);
    }

    public int marquerAbonnementsExpires() {
        LocalDate aujourdHui = LocalDate.now();
        List<Abonnement> echus = abonnementDAO.findEchus(aujourdHui);
        for (Abonnement a : echus) {
            a.setStatut(StatutAbonnement.EXPIRE);
            abonnementDAO.update(a);
        }
        return echus.size();
    }

    public List<Abonnement> listerExpirantSous(int jours) {
        LocalDate debut = LocalDate.now();
        LocalDate fin = debut.plusDays(Math.max(0, jours));
        return abonnementDAO.findExpirantEntre(debut, fin);
    }
}