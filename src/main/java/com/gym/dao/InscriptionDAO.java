package com.gym.dao;

import java.util.List;
import java.util.Optional;

import com.gym.model.Inscription;
import com.gym.util.JPAUtil;

import jakarta.persistence.EntityManager;

public class InscriptionDAO {

    public Inscription save(Inscription inscription) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(inscription);
            em.getTransaction().commit();
            return inscription;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Inscription update(Inscription inscription) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Inscription merged = em.merge(inscription);
            em.getTransaction().commit();
            return merged;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<Inscription> findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Inscription.class, id));
        } finally {
            em.close();
        }
    }

    public boolean existsByMembreAndSeance(Long membreId, Long seanceId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long count = em.createQuery(
                "SELECT COUNT(i) FROM Inscription i WHERE i.membre.id = :membreId AND i.seance.id = :seanceId",
                Long.class
            )
            .setParameter("membreId", membreId)
            .setParameter("seanceId", seanceId)
            .getSingleResult();
            return count > 0;
        } finally {
            em.close();
        }
    }

    public long countBySeance(Long seanceId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT COUNT(i) FROM Inscription i WHERE i.seance.id = :seanceId",
                Long.class
            ).setParameter("seanceId", seanceId).getSingleResult();
        } finally {
            em.close();
        }
    }

    public List<Inscription> findBySeance(Long seanceId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT i FROM Inscription i WHERE i.seance.id = :seanceId ORDER BY i.dateInscription",
                Inscription.class
            ).setParameter("seanceId", seanceId).getResultList();
        } finally {
            em.close();
        }
    }
}