package com.gym.dao;

import java.util.List;
import java.util.Optional;

import com.gym.model.Seance;
import com.gym.util.JPAUtil;

import jakarta.persistence.EntityManager;

public class SeanceDAO {

    public Seance save(Seance seance) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(seance);
            em.getTransaction().commit();
            return seance;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<Seance> findById(Long id) {
        if (id == null) return Optional.empty();
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT s FROM Seance s LEFT JOIN FETCH s.coach WHERE s.id = :id",
                Seance.class
            ).setParameter("id", id).getResultStream().findFirst();
        } finally {
            em.close();
        }
    }

    public List<Seance> findAllOrderByDate() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT DISTINCT s FROM Seance s LEFT JOIN FETCH s.coach ORDER BY s.date, s.heureDebut",
                Seance.class
            ).getResultList();
        } finally {
            em.close();
        }
    }
}