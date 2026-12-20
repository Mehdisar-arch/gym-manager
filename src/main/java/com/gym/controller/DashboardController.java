package com.gym.controller;

import com.gym.model.Utilisateur;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class DashboardController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private Button adminUsersButton;

    @FXML
    private Button statsButton;

    private Utilisateur utilisateurConnecte;

    public void initialiserSession(Utilisateur utilisateur, boolean estAdministrateur) {
        this.utilisateurConnecte = utilisateur;
        if (welcomeLabel != null && utilisateur != null) {
            welcomeLabel.setText("Connecté : " + utilisateur.getLogin() + " (" + utilisateur.getRole() + ")");
        }
        if (adminUsersButton != null) {
            adminUsersButton.setVisible(estAdministrateur);
            adminUsersButton.setManaged(estAdministrateur);
        }
        if (statsButton != null) {
            statsButton.setVisible(estAdministrateur);
            statsButton.setManaged(estAdministrateur);
        }
    }

    public Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }
}