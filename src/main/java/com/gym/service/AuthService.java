package com.gym.service;

import com.gym.dao.UtilisateurDAO;
import com.gym.exception.AuthentificationException;
import com.gym.exception.ValidationException;
import com.gym.model.Role;
import com.gym.model.Utilisateur;
import com.gym.util.PasswordUtil;

public class AuthService {

    private final UtilisateurDAO utilisateurDAO;
    private Utilisateur utilisateurConnecte;

    public AuthService() {
        this(new UtilisateurDAO());
    }

    public AuthService(UtilisateurDAO utilisateurDAO) {
        this.utilisateurDAO = utilisateurDAO;
    }

    public Utilisateur connecter(String login, String motDePasse) {
        if (login == null || login.isBlank() || motDePasse == null || motDePasse.isBlank()) {
            throw new ValidationException("Login et mot de passe obligatoires.");
        }

        Utilisateur utilisateur = utilisateurDAO.findByLogin(login.trim())
            .orElseThrow(() -> new AuthentificationException("Identifiants invalides."));

        if (!PasswordUtil.verifyPassword(motDePasse, utilisateur.getMotDePasse())) {
            throw new AuthentificationException("Identifiants invalides.");
        }

        this.utilisateurConnecte = utilisateur;
        return utilisateur;
    }

    public void deconnecter() {
        this.utilisateurConnecte = null;
    }

    public Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    public void exigerRole(Role roleRequis) {
        if (utilisateurConnecte == null) {
            throw new AuthentificationException("Aucun utilisateur connecte.");
        }
        if (utilisateurConnecte.getRole() != roleRequis) {
            throw new AuthentificationException("Acces refuse pour le role " + utilisateurConnecte.getRole() + ".");
        }
    }
}