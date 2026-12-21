package com.gym.controller;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.gym.dao.StatistiquesJdbcDAO;
import com.gym.model.Utilisateur;
import com.gym.service.AbonnementService;
import com.gym.service.AuthService;
import com.gym.service.StatsService;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class DashboardController {

    private static final String DEFAULT_JDBC_URL =
        "jdbc:mysql://localhost:3306/gym_manager?createDatabaseIfNotExist=true&serverTimezone=UTC&useSSL=false";
    private static final String DEFAULT_JDBC_USER = "root";
    private static final String DEFAULT_JDBC_PASSWORD = "";

    @FXML private Label welcomeLabel;
    @FXML private Button membresButton;
    @FXML private Button adminUsersButton;
    @FXML private Button statsButton;
    @FXML private StackPane contentArea;

    private Node homeView;
    private Utilisateur utilisateurConnecte;
    private AuthService authService;
    private StatsService statsService;

    private final ExecutorService statsExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "gym-stats-loader");
        t.setDaemon(true);
        return t;
    });

    @FXML
    private void initialize() {
        if (contentArea != null && !contentArea.getChildren().isEmpty()) {
            homeView = contentArea.getChildren().get(0);
        }
    }

    public void initialiserSession(Utilisateur utilisateur, boolean estAdministrateur) {
        initialiserSession(utilisateur, estAdministrateur, new AuthService());
    }

    public void initialiserSession(Utilisateur utilisateur, boolean estAdministrateur, AuthService authService) {
        initialiserSession(utilisateur, estAdministrateur, authService, creerStatsServiceParDefaut());
    }

    public void initialiserSession(
        Utilisateur utilisateur,
        boolean estAdministrateur,
        AuthService authService,
        StatsService statsService
    ) {
        this.utilisateurConnecte = utilisateur;
        this.authService = authService;
        this.statsService = statsService;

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

        if (estAdministrateur) {
            chargerStatistiquesAsync(true);
        }
    }

    @FXML
    private void afficherMembres() {
        if (contentArea == null) return;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/members.fxml"));
            Parent vue = loader.load();
            MembresController controller = loader.getController();
            if (controller != null) {
                controller.initialiser(utilisateurConnecte, authService);
            }
            contentArea.getChildren().setAll(vue);
        } catch (IOException e) {
            e.printStackTrace();
            if (welcomeLabel != null) {
                welcomeLabel.setText("Impossible de charger la vue Membres.");
            }
        }
    }

    @FXML
    private void afficherAbonnements() {
        if (contentArea == null) return;
        var url = getClass().getResource("/fxml/abonnements.fxml");
        if (url == null) {
            chargerVueOuPlaceholder("/fxml/abonnements.fxml", "Module Abonnements — en cours de développement.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(url);
            Parent vue = loader.load();
            AbonnementsController controller = loader.getController();
            if (controller != null) {
                controller.initialiser(utilisateurConnecte, authService);
            }
            contentArea.getChildren().setAll(vue);
        } catch (IOException e) {
            e.printStackTrace();
            if (welcomeLabel != null) {
                Throwable cause = (e.getCause() != null) ? e.getCause() : e;
                welcomeLabel.setText("Erreur Abonnements : " + cause.getMessage());
            }
        }
    }

    @FXML
    private void afficherSeances() {
        if (contentArea == null) return;
        var url = getClass().getResource("/fxml/seances.fxml");
        if (url == null) {
            chargerVueOuPlaceholder("/fxml/seances.fxml", "Module Séances — en cours de développement.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(url);
            Parent vue = loader.load();
            SeancesController controller = loader.getController();
            if (controller != null) {
                controller.initialiser(utilisateurConnecte, authService);
            }
            contentArea.getChildren().setAll(vue);
        } catch (IOException e) {
            e.printStackTrace();
            if (welcomeLabel != null) {
                Throwable cause = (e.getCause() != null) ? e.getCause() : e;
                welcomeLabel.setText("Erreur Séances : " + cause.getMessage());
            }
        }
    }

    @FXML
    private void afficherStatistiques() {
        if (contentArea == null) return;
        var url = getClass().getResource("/fxml/statistiques.fxml");
        if (url == null) {
            handleRefreshStats();
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(url);
            Parent vue = loader.load();
            StatistiquesController controller = loader.getController();
            if (controller != null) {
                controller.initialiser(utilisateurConnecte, authService);
            }
            contentArea.getChildren().setAll(vue);
            chargerStatistiquesAsync(true);
        } catch (Exception e) {
            e.printStackTrace();
            if (welcomeLabel != null) {
                Throwable cause = (e.getCause() != null) ? e.getCause() : e;
                welcomeLabel.setText("Erreur Statistiques : " + cause.getMessage());
            }
        }
    }

    @FXML
    private void afficherUtilisateurs() {
        if (contentArea == null) return;
        var url = getClass().getResource("/fxml/users.fxml");
        if (url == null) {
            chargerVueOuPlaceholder("/fxml/users.fxml", "Module Utilisateurs — en cours de développement.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(url);
            Parent vue = loader.load();
            UsersController controller = loader.getController();
            if (controller != null) {
                controller.initialiser(utilisateurConnecte, authService);
            }
            contentArea.getChildren().setAll(vue);
        } catch (Exception e) {
            e.printStackTrace();
            if (welcomeLabel != null) {
                Throwable cause = (e.getCause() != null) ? e.getCause() : e;
                welcomeLabel.setText("Erreur Utilisateurs : " + cause.getMessage());
            }
        }
    }

    private void chargerVueOuPlaceholder(String resourcePath, String fallbackText) {
        if (contentArea == null) {
            return;
        }
        var url = getClass().getResource(resourcePath);
        if (url == null) {
            Label placeholder = new Label(fallbackText);
            placeholder.setStyle("-fx-font-size: 16px; -fx-padding: 24;");
            contentArea.getChildren().setAll(placeholder);
            return;
        }
        try {
            Parent vue = FXMLLoader.load(url);
            contentArea.getChildren().setAll(vue);
        } catch (IOException e) {
            e.printStackTrace();
            if (welcomeLabel != null) {
                welcomeLabel.setText("Erreur de chargement : " + resourcePath);
            }
        }
    }

    @FXML
    private void handleRefreshStats() {
        if (contentArea != null && homeView != null) {
            contentArea.getChildren().setAll(homeView);
        }
        chargerStatistiquesAsync(true);
    }

    public void chargerStatistiquesAsync(boolean synchroniserExpirations) {
        if (statsService == null) {
            statsService = creerStatsServiceParDefaut();
        }
        if (statsButton != null) {
            statsButton.setDisable(true);
        }
        if (welcomeLabel != null) {
            welcomeLabel.setText("Chargement des statistiques...");
        }

        Task<StatsService.DashboardStats> task = new Task<>() {
            @Override
            protected StatsService.DashboardStats call() {
                return statsService.chargerStatistiques(synchroniserExpirations);
            }
        };

        task.setOnSucceeded(event -> {
            StatsService.DashboardStats s = task.getValue();
            if (welcomeLabel != null && s != null) {
                welcomeLabel.setText(
                    "Membres actifs : " + s.membresActifs()
                        + " | Revenus du mois : " + s.revenusMoisCourant()
                        + " | Expirés MAJ : " + s.abonnementsExpiresMisAJour()
                        + " | Expirent sous 7j : " + s.abonnementsExpirantSous7Jours()
                );
            }
            if (statsButton != null) {
                statsButton.setDisable(false);
            }
        });

        task.setOnFailed(event -> {
            Throwable ex = task.getException();
            if (ex != null) {
                ex.printStackTrace();
            }
            if (welcomeLabel != null) {
                String msg = (ex != null && ex.getMessage() != null) ? ex.getMessage() : "erreur inconnue";
                welcomeLabel.setText("Stats KO : " + msg);
            }
            if (statsButton != null) {
                statsButton.setDisable(false);
            }
        });

        statsExecutor.submit(task);
    }

    public void arreterExecuteurStats() {
        statsExecutor.shutdownNow();
    }

    public Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    private StatsService creerStatsServiceParDefaut() {
        StatistiquesJdbcDAO jdbcDAO = new StatistiquesJdbcDAO(
            DEFAULT_JDBC_URL,
            DEFAULT_JDBC_USER,
            DEFAULT_JDBC_PASSWORD
        );
        return new StatsService(jdbcDAO, new AbonnementService());
    }
}