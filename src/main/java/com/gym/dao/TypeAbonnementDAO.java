package com.gym.dao;

import java.util.List;
import java.util.Optional;

import com.gym.model.TypeAbonnement;
import com.gym.util.JPAUtil;

import jakarta.persistence.EntityManager;

public class TypeAbonnementDAO {

    public TypeAbonnement save(TypeAbonnement type) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(type);
            em.getTransaction().commit();
            return type;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<TypeAbonnement> findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(TypeAbonnement.class, id));
        } finally {
            em.close();
        }
    }

    public List<TypeAbonnement> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT t FROM TypeAbonnement t ORDER BY t.dureeMois, t.nom",
                TypeAbonnement.class
            ).getResultList();
        } finally {
            em.close();
        }
    }
}