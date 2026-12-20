package com.gym.dao;

import java.time.LocalDate;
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
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Seance.class, id));
        } finally {
            em.close();
        }
    }

    public List<Seance> findAllOrderByDate() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT s FROM Seance s ORDER BY s.date, s.heureDebut",
                Seance.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public List<Seance> findByDate(LocalDate date) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT s FROM Seance s WHERE s.date = :date ORDER BY s.heureDebut",
                Seance.class
            ).setParameter("date", date).getResultList();
        } finally {
            em.close();
        }
    }
}