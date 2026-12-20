package com.gym.controller;

import java.io.IOException;

import com.gym.model.Utilisateur;
import com.gym.service.AuthService;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class DashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Button membresButton;
    @FXML private Button adminUsersButton;
    @FXML private Button statsButton;
    @FXML private StackPane contentArea;

    private Utilisateur utilisateurConnecte;
    private AuthService authService;

    public void initialiserSession(Utilisateur utilisateur, boolean estAdministrateur) {
        initialiserSession(utilisateur, estAdministrateur, new AuthService());
    }

    public void initialiserSession(Utilisateur utilisateur, boolean estAdministrateur, AuthService authService) {
        this.utilisateurConnecte = utilisateur;
        this.authService = authService;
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

    @FXML
    private void afficherMembres() {
        if (contentArea == null) return;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/membres.fxml"));
            Parent vue = loader.load();
            MembresController controller = loader.getController();
            if (controller != null) {
                controller.initialiser(utilisateurConnecte, authService);
            }
            contentArea.getChildren().setAll(vue);
        } catch (IOException e) {
            if (welcomeLabel != null) {
                welcomeLabel.setText("Impossible de charger la vue Membres.");
            }
        }
    }

    public Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }
}