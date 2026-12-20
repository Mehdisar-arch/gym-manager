package com.gym.dao;

import java.math.BigDecimal;
import java.util.List;

import com.gym.model.Paiement;
import com.gym.util.JPAUtil;

import jakarta.persistence.EntityManager;

public class PaiementDAO {

    public Paiement save(Paiement paiement) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(paiement);
            em.getTransaction().commit();
            return paiement;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Paiement> findByAbonnementId(Long abonnementId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT p FROM Paiement p WHERE p.abonnement.id = :id ORDER BY p.date DESC",
                Paiement.class
            ).setParameter("id", abonnementId).getResultList();
        } finally {
            em.close();
        }
    }

    public BigDecimal sumMontantByAbonnementId(Long abonnementId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            BigDecimal total = em.createQuery(
                "SELECT COALESCE(SUM(p.montant), 0) FROM Paiement p WHERE p.abonnement.id = :id",
                BigDecimal.class
            ).setParameter("id", abonnementId).getSingleResult();
            return total != null ? total : BigDecimal.ZERO;
        } finally {
            em.close();
        }
    }
}