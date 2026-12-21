package com.gym.dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.gym.model.Abonnement;
import com.gym.model.StatutAbonnement;
import com.gym.util.JPAUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

public class AbonnementDAO {

    public Abonnement save(Abonnement abonnement) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(abonnement);
            em.getTransaction().commit();
            return abonnement;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Abonnement update(Abonnement abonnement) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Abonnement merged = em.merge(abonnement);
            em.getTransaction().commit();
            return merged;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<Abonnement> findById(Long id) {
        if (id == null) return Optional.empty();
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT a FROM Abonnement a " +
                "JOIN FETCH a.membre " +
                "LEFT JOIN FETCH a.typeAbonnement " +
                "WHERE a.id = :id",
                Abonnement.class
            ).setParameter("id", id).getResultStream().findFirst();
        } finally {
            em.close();
        }
    }

    public boolean existsChevauchementActif(Long membreId, LocalDate debut, LocalDate fin) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Long> q = em.createQuery(
                "SELECT COUNT(a) FROM Abonnement a WHERE a.membre.id = :membreId " +
                "AND a.statut = :statut AND a.dateDebut <= :fin AND a.dateFin >= :debut", Long.class);
            q.setParameter("membreId", membreId);
            q.setParameter("statut", StatutAbonnement.ACTIF);
            q.setParameter("debut", debut);
            q.setParameter("fin", fin);
            return q.getSingleResult() > 0;
        } finally {
            em.close();
        }
    }

    public List<Abonnement> findEchus(LocalDate dateRef) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Abonnement> q = em.createQuery(
                "SELECT DISTINCT a FROM Abonnement a " +
                "JOIN FETCH a.membre " +
                "LEFT JOIN FETCH a.typeAbonnement " +
                "WHERE a.statut = :statut AND a.dateFin < :dateRef",
                Abonnement.class);
            q.setParameter("statut", StatutAbonnement.ACTIF);
            q.setParameter("dateRef", dateRef);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public List<Abonnement> findExpirantEntre(LocalDate debut, LocalDate fin) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Abonnement> q = em.createQuery(
                "SELECT DISTINCT a FROM Abonnement a " +
                "JOIN FETCH a.membre " +
                "LEFT JOIN FETCH a.typeAbonnement " +
                "WHERE a.statut = :statut " +
                "AND a.dateFin BETWEEN :debut AND :fin", Abonnement.class);
            q.setParameter("statut", StatutAbonnement.ACTIF);
            q.setParameter("debut", debut);
            q.setParameter("fin", fin);
            return q.getResultList();
        } finally {
            em.close();
        }
    }
}