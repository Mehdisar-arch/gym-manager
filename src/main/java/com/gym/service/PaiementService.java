package com.gym.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.gym.dao.AbonnementDAO;
import com.gym.dao.PaiementDAO;
import com.gym.exception.ValidationException;
import com.gym.model.Abonnement;
import com.gym.model.ModePaiement;
import com.gym.model.Paiement;

public class PaiementService {

    private final PaiementDAO paiementDAO;
    private final AbonnementDAO abonnementDAO;

    public PaiementService() {
        this(new PaiementDAO(), new AbonnementDAO());
    }

    public PaiementService(PaiementDAO paiementDAO, AbonnementDAO abonnementDAO) {
        this.paiementDAO = paiementDAO;
        this.abonnementDAO = abonnementDAO;
    }

    public Paiement enregistrerPaiement(Long abonnementId, BigDecimal montant, ModePaiement mode, LocalDate date) {
        if (abonnementId == null) {
            throw new ValidationException("Abonnement requis pour enregistrer un paiement.");
        }
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Le montant du paiement doit etre strictement positif.");
        }
        if (mode == null) {
            throw new ValidationException("Le mode de paiement est obligatoire.");
        }

        Abonnement abonnement = abonnementDAO.findById(abonnementId)
            .orElseThrow(() -> new ValidationException("Abonnement introuvable : " + abonnementId));

        Paiement paiement = new Paiement();
        paiement.setAbonnement(abonnement);
        paiement.setMontant(montant);
        paiement.setMode(mode);
        paiement.setDate(date != null ? date : LocalDate.now());
        return paiementDAO.save(paiement);
    }

    public List<Paiement> listerPaiements(Long abonnementId) {
        return paiementDAO.findByAbonnementId(abonnementId);
    }

    public BigDecimal totalPaye(Long abonnementId) {
        return paiementDAO.sumMontantByAbonnementId(abonnementId);
    }
}