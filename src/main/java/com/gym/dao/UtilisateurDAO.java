package com.gym.dao;

import java.util.List;
import java.util.Optional;

import com.gym.model.Utilisateur;
import com.gym.util.JPAUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

public class UtilisateurDAO {

    public Utilisateur save(Utilisateur utilisateur) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(utilisateur);
            em.getTransaction().commit();
            return utilisateur;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<Utilisateur> findByLogin(String login) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Utilisateur> q = em.createQuery(
                "SELECT u FROM Utilisateur u WHERE u.login = :login", Utilisateur.class);
            q.setParameter("login", login);
            return q.getResultStream().findFirst();
        } finally {
            em.close();
        }
    }

    public List<Utilisateur> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT u FROM Utilisateur u ORDER BY u.login", Utilisateur.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }
}