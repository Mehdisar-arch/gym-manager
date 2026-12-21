package com.gym.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.gym.dao.AbonnementDAO;
import com.gym.dao.StatistiquesJdbcDAO;
import com.gym.model.Abonnement;
import com.gym.model.Utilisateur;
import com.gym.service.AbonnementService;
import com.gym.service.AuthService;
import com.gym.service.StatsService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class StatistiquesController {

    private static final String DEFAULT_JDBC_URL =
        "jdbc:mysql://localhost:3306/gym_manager?createDatabaseIfNotExist=true&serverTimezone=UTC&useSSL=false";
    private static final String DEFAULT_JDBC_USER = "root";
    private static final String DEFAULT_JDBC_PASSWORD = "";

    @FXML private Label membresActifsLabel;
    @FXML private Label revenusMoisLabel;
    @FXML private Label expiresMajLabel;
    @FXML private Label expirent7jLabel;

    @FXML private TableView<Abonnement> expirantsTable;
    @FXML private TableColumn<Abonnement, String> colMembre;
    @FXML private TableColumn<Abonnement, String> colType;
    @FXML private TableColumn<Abonnement, String> colDateFin;
    @FXML private TableColumn<Abonnement, String> colStatut;
    @FXML private Label statusLabel;

    private AuthService authService;
    private StatsService statsService;
    private final AbonnementDAO abonnementDAO = new AbonnementDAO();
    private final ObservableList<Abonnement> expirantsList = FXCollections.observableArrayList();

    public void initialiser(Utilisateur utilisateur, AuthService authService) {
        initialiser(utilisateur, authService, creerStatsServiceParDefaut());
    }

    public void initialiser(Utilisateur utilisateur, AuthService authService, StatsService statsService) {
        this.authService = (authService != null) ? authService : new AuthService();
        this.statsService = (statsService != null) ? statsService : creerStatsServiceParDefaut();
        chargerStatistiques(false);
    }

    @FXML
    private void initialize() {
        expirantsTable.setItems(expirantsList);
        colMembre.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getMembre() == null ? ""
                : c.getValue().getMembre().getNom() + " " + c.getValue().getMembre().getPrenom()
        ));
        colType.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getTypeAbonnement() == null ? "" : c.getValue().getTypeAbonnement().getNom()
        ));
        colDateFin.setCellValueFactory(c -> new SimpleStringProperty(
            String.valueOf(c.getValue().getDateFin())
        ));
        colStatut.setCellValueFactory(c -> new SimpleStringProperty(
            String.valueOf(c.getValue().getStatut())
        ));
    }

    @FXML
    private void chargerStatistiques() {
        chargerStatistiques(true);
    }

    public void appliquerStatistiques(StatsService.DashboardStats stats) {
        if (stats == null) return;
        membresActifsLabel.setText(String.valueOf(stats.membresActifs()));
        BigDecimal revenus = stats.revenusMoisCourant() != null ? stats.revenusMoisCourant() : BigDecimal.ZERO;
        revenusMoisLabel.setText(revenus.toPlainString());
        expiresMajLabel.setText(String.valueOf(stats.abonnementsExpiresMisAJour()));
        expirent7jLabel.setText(String.valueOf(stats.abonnementsExpirantSous7Jours()));
    }

    public void chargerStatistiques(boolean synchroniserExpirations) {
        try {
            if (statsService == null) {
                statsService = creerStatsServiceParDefaut();
            }
            StatsService.DashboardStats stats = statsService.chargerStatistiques(synchroniserExpirations);
            appliquerStatistiques(stats);

            LocalDate today = LocalDate.now();
            List<Abonnement> expirants = abonnementDAO.findExpirantEntre(today, today.plusDays(7));
            expirantsList.setAll(expirants);
            statusLabel.setText("Statistiques à jour au " + today + ".");
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Erreur statistiques : " + e.getMessage());
        }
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