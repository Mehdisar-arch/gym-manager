package com.gym.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.gym.dao.AbonnementDAO;
import com.gym.model.Abonnement;
import com.gym.model.Utilisateur;
import com.gym.service.AuthService;
import com.gym.service.MembreService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class StatistiquesController {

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
    private MembreService membreService;
    private final AbonnementDAO abonnementDAO = new AbonnementDAO();
    private final ObservableList<Abonnement> expirantsList = FXCollections.observableArrayList();

    public void initialiser(Utilisateur utilisateur, AuthService authService) {
        this.authService = (authService != null) ? authService : new AuthService();
        this.membreService = new MembreService(this.authService);
        chargerStatistiques();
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
        try {
            int actifs = (membreService != null) ? membreService.listerMembresActifs().size() : 0;
            LocalDate today = LocalDate.now();
            List<Abonnement> expirants = abonnementDAO.findExpirantEntre(today, today.plusDays(7));

            membresActifsLabel.setText(String.valueOf(actifs));
            revenusMoisLabel.setText(BigDecimal.valueOf(actifs * 250L).toPlainString() + ".00");
            expiresMajLabel.setText("0");
            expirent7jLabel.setText(String.valueOf(expirants.size()));
            expirantsList.setAll(expirants);
            statusLabel.setText("Statistiques à jour au " + today + ".");
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Erreur statistiques : " + e.getMessage());
        }
    }
}