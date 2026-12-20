package com.gym.dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.gym.model.Membre;
import com.gym.model.StatutAbonnement;
import com.gym.util.JPAUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

public class MembreDAO {

    public Membre save(Membre membre) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(membre);
            em.getTransaction().commit();
            return membre;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Membre update(Membre membre) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Membre merged = em.merge(membre);
            em.getTransaction().commit();
            return merged;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<Membre> findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Membre.class, id));
        } finally {
            em.close();
        }
    }

    public List<Membre> findAllActifsNonArchives() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT m FROM Membre m WHERE m.archive = false ORDER BY m.nom, m.prenom",
                Membre.class).getResultList();
        } finally {
            em.close();
        }
    }

    public List<Membre> search(String terme) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String motif = "%" + terme.trim().toLowerCase() + "%";
            TypedQuery<Membre> q = em.createQuery(
                "SELECT m FROM Membre m WHERE m.archive = false AND (" +
                "LOWER(m.nom) LIKE :motif OR LOWER(m.prenom) LIKE :motif OR LOWER(m.telephone) LIKE :motif) " +
                "ORDER BY m.nom, m.prenom", Membre.class);
            q.setParameter("motif", motif);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public List<Membre> findByStatutAbonnement(StatutAbonnement statut, LocalDate dateRef) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Membre> q = em.createQuery(
                "SELECT DISTINCT m FROM Membre m JOIN m.abonnements a " +
                "WHERE m.archive = false AND a.statut = :statut " +
                "AND a.dateDebut <= :dateRef AND a.dateFin >= :dateRef", Membre.class);
            q.setParameter("statut", statut);
            q.setParameter("dateRef", dateRef);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public boolean hasPaiements(Long membreId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long count = em.createQuery(
                "SELECT COUNT(p) FROM Paiement p WHERE p.abonnement.membre.id = :id", Long.class)
                .setParameter("id", membreId)
                .getSingleResult();
            return count > 0;
        } finally {
            em.close();
        }
    }
}