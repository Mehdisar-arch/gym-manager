package com.gym.dao;

import java.util.List;
import java.util.Optional;

import com.gym.model.Coach;
import com.gym.util.JPAUtil;

import jakarta.persistence.EntityManager;

public class CoachDAO {

    public Coach save(Coach coach) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(coach);
            em.getTransaction().commit();
            return coach;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<Coach> findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Coach.class, id));
        } finally {
            em.close();
        }
    }

    public List<Coach> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT c FROM Coach c ORDER BY c.nom, c.prenom",
                Coach.class
            ).getResultList();
        } finally {
            em.close();
        }
    }
}