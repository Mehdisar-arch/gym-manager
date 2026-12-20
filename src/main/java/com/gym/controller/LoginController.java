package com.gym.controller;

import com.gym.exception.AuthentificationException;
import com.gym.exception.ValidationException;
import com.gym.model.Role;
import com.gym.model.Utilisateur;
import com.gym.service.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML
    private TextField loginField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    private final AuthService authService = new AuthService();

    @FXML
    private void handleLogin() {
        clearError();
        try {
            Utilisateur utilisateur = authService.connecter(
                loginField.getText(),
                passwordField.getText()
            );
            ouvrirDashboard(utilisateur);
        } catch (ValidationException | AuthentificationException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError("Erreur inattendue lors de la connexion.");
        }
    }

    private void ouvrirDashboard(Utilisateur utilisateur) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
        Scene scene = new Scene(loader.load(), 1024, 680);

        var cssUrl = getClass().getResource("/css/app.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        DashboardController controller = loader.getController();
        if (controller != null) {
            controller.initialiserSession(utilisateur, utilisateur.getRole() == Role.ADMINISTRATEUR);
        }

        Stage stage = (Stage) loginField.getScene().getWindow();
        stage.setTitle("GymManager — " + utilisateur.getRole());
        stage.setScene(scene);
        stage.centerOnScreen();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void clearError() {
        errorLabel.setText("");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }
}