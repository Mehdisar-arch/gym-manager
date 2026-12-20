package com.gym.controller;

import com.gym.exception.AuthentificationException;
import com.gym.exception.MembreIntrouvableException;
import com.gym.exception.ValidationException;
import com.gym.model.Membre;
import com.gym.model.Role;
import com.gym.model.Utilisateur;
import com.gym.service.AuthService;
import com.gym.service.MembreService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class MembresController {

    @FXML private TextField searchField;
    @FXML private Button archiveButton;
    @FXML private TableView<Membre> membresTable;
    @FXML private TableColumn<Membre, String> nomCol;
    @FXML private TableColumn<Membre, String> prenomCol;
    @FXML private TableColumn<Membre, String> telephoneCol;
    @FXML private TableColumn<Membre, String> emailCol;
    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField telephoneField;
    @FXML private TextField emailField;
    @FXML private Label feedbackLabel;

    private AuthService authService;
    private MembreService membreService;

    @FXML
    public void initialize() {
        nomCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNom()));
        prenomCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPrenom()));
        telephoneCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelephone()));
        emailCol.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getEmail() == null ? "" : c.getValue().getEmail()
        ));
    }

    public void initialiser(Utilisateur utilisateur, AuthService authService) {
        this.authService = authService;
        this.membreService = new MembreService(authService);
        boolean isAdmin = utilisateur != null && utilisateur.getRole() == Role.ADMINISTRATEUR;
        archiveButton.setVisible(isAdmin);
        archiveButton.setManaged(isAdmin);
        rafraichirTable();
    }

    @FXML
    private void handleSearch() {
        if (membreService == null) return;
        membresTable.setItems(FXCollections.observableArrayList(
            membreService.rechercherMembres(searchField.getText())
        ));
    }

    @FXML
    private void handleAdd() {
        if (membreService == null) return;
        try {
            Membre m = new Membre();
            m.setNom(nomField.getText());
            m.setPrenom(prenomField.getText());
            m.setTelephone(telephoneField.getText());
            m.setEmail(emailField.getText());
            membreService.creerMembre(m);
            nomField.clear();
            prenomField.clear();
            telephoneField.clear();
            emailField.clear();
            feedbackLabel.setText("Membre ajouté.");
            rafraichirTable();
        } catch (ValidationException e) {
            feedbackLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void handleArchive() {
        if (membreService == null || authService == null) return;
        Membre selection = membresTable.getSelectionModel().getSelectedItem();
        if (selection == null) {
            feedbackLabel.setText("Sélectionnez un membre à archiver.");
            return;
        }
        try {
            membreService.archiverMembre(selection.getId());
            feedbackLabel.setText("Membre archivé.");
            rafraichirTable();
        } catch (AuthentificationException | MembreIntrouvableException | ValidationException e) {
            feedbackLabel.setText(e.getMessage());
        }
    }

    private void rafraichirTable() {
        membresTable.setItems(FXCollections.observableArrayList(membreService.listerMembresActifs()));
    }
}