package com.gym.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.gym.dao.AbonnementDAO;
import com.gym.dao.TypeAbonnementDAO;
import com.gym.model.Abonnement;
import com.gym.model.Membre;
import com.gym.model.ModePaiement;
import com.gym.model.StatutAbonnement;
import com.gym.model.TypeAbonnement;
import com.gym.model.Utilisateur;
import com.gym.service.AbonnementService;
import com.gym.service.AuthService;
import com.gym.service.MembreService;
import com.gym.service.PaiementService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class AbonnementsController {

    @FXML private ComboBox<Membre> membreCombo;
    @FXML private ComboBox<TypeAbonnement> typeCombo;
    @FXML private DatePicker dateDebutPicker;
    @FXML private TableView<Abonnement> abonnementsTable;
    @FXML private TableColumn<Abonnement, String> colMembre;
    @FXML private TableColumn<Abonnement, String> colType;
    @FXML private TableColumn<Abonnement, String> colDebut;
    @FXML private TableColumn<Abonnement, String> colFin;
    @FXML private TableColumn<Abonnement, String> colStatut;
    @FXML private TextField montantField;
    @FXML private ComboBox<ModePaiement> modePaiementCombo;
    @FXML private Label statusLabel;

    private Utilisateur utilisateurConnecte;
    private AuthService authService;
    private MembreService membreService;

    private final AbonnementService abonnementService = new AbonnementService();
    private final PaiementService paiementService = new PaiementService();
    private final TypeAbonnementDAO typeAbonnementDAO = new TypeAbonnementDAO();
    private final AbonnementDAO abonnementDAO = new AbonnementDAO();
    private final ObservableList<Abonnement> abonnementsList = FXCollections.observableArrayList();

    public void initialiser(Utilisateur utilisateur, AuthService authService) {
        this.utilisateurConnecte = utilisateur;
        this.authService = (authService != null) ? authService : new AuthService();
        this.membreService = new MembreService(this.authService);
        chargerDonnees();
    }

    @FXML
    private void initialize() {
        dateDebutPicker.setValue(LocalDate.now());
        modePaiementCombo.setItems(FXCollections.observableArrayList(ModePaiement.values()));
        modePaiementCombo.getSelectionModel().selectFirst();
        abonnementsTable.setItems(abonnementsList);

        membreCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Membre item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String suffix = (item.getId() != null) ? " (#" + item.getId() + ")" : "";
                    setText(item.getNom() + " " + item.getPrenom() + suffix);
                }
            }
        });
        membreCombo.setButtonCell(membreCombo.getCellFactory().call(null));

        typeCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(TypeAbonnement item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNom() + " (" + item.getPrix() + " DH)");
            }
        });
        typeCombo.setButtonCell(typeCombo.getCellFactory().call(null));

        typeCombo.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && newVal.getPrix() != null) {
                montantField.setText(newVal.getPrix().toPlainString());
            }
        });

        colMembre.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getMembre() == null ? ""
                : c.getValue().getMembre().getNom() + " " + c.getValue().getMembre().getPrenom()
        ));
        colType.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getTypeAbonnement() == null ? "" : c.getValue().getTypeAbonnement().getNom()
        ));
        colDebut.setCellValueFactory(c -> new SimpleStringProperty(
            String.valueOf(c.getValue().getDateDebut())
        ));
        colFin.setCellValueFactory(c -> new SimpleStringProperty(
            String.valueOf(c.getValue().getDateFin())
        ));
        colStatut.setCellValueFactory(c -> new SimpleStringProperty(
            String.valueOf(c.getValue().getStatut())
        ));
    }

    @FXML
    private void chargerDonnees() {
        StringBuilder erreurs = new StringBuilder();

        if (membreService == null) {
            erreurs.append("Session non initialisée pour charger les membres. ");
        } else {
            try {
                List<Membre> membres = membreService.listerMembresActifs();
                membreCombo.setItems(FXCollections.observableArrayList(membres));
                if (!membres.isEmpty() && membreCombo.getValue() == null) {
                    membreCombo.getSelectionModel().selectFirst();
                }
            } catch (Exception e) {
                e.printStackTrace();
                erreurs.append("Membres : ").append(e.getMessage()).append(" ");
            }
        }

        try {
            List<TypeAbonnement> types = typeAbonnementDAO.findAll();
            typeCombo.setItems(FXCollections.observableArrayList(types));
            if (!types.isEmpty() && typeCombo.getValue() == null) {
                typeCombo.getSelectionModel().selectFirst();
            }
        } catch (Exception e) {
            e.printStackTrace();
            erreurs.append("Types : ").append(e.getMessage()).append(" ");
        }

        try {
            abonnementService.marquerAbonnementsExpires();
            List<Abonnement> expirantBientot = abonnementService.listerExpirantSous(30);
            for (Abonnement abo : expirantBientot) {
                boolean dejaPresent = abonnementsList.stream()
                    .anyMatch(a -> a.getId() != null && a.getId().equals(abo.getId()));
                if (!dejaPresent) {
                    abonnementsList.add(abo);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            erreurs.append("Abonnements : ").append(e.getMessage()).append(" ");
        }

        if (erreurs.length() > 0) {
            statusLabel.setText("Erreur chargement : " + erreurs.toString().trim());
        } else {
            statusLabel.setText("Données chargées (" + membreCombo.getItems().size() + " membre(s)).");
        }
    }

    @FXML
    private void handleCreerAbonnement() {
        Membre membre = membreCombo.getValue();
        TypeAbonnement type = typeCombo.getValue();
        LocalDate debut = dateDebutPicker.getValue();
        if (membre == null || type == null || debut == null) {
            statusLabel.setText("Sélectionnez un membre, un type et une date de début.");
            return;
        }
        try {
            Abonnement cree = abonnementService.souscrireAbonnement(membre.getId(), type, debut);
            abonnementsList.removeIf(a -> a.getId() != null && a.getId().equals(cree.getId()));
            abonnementsList.add(0, cree);
            abonnementsTable.getSelectionModel().select(cree);
            statusLabel.setText("Abonnement créé.");
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Refusé : " + e.getMessage());
        }
    }

    @FXML
    private void handleEnregistrerPaiement() {
        Abonnement selection = abonnementsTable.getSelectionModel().getSelectedItem();
        ModePaiement mode = modePaiementCombo.getValue();
        if (selection == null || mode == null) {
            statusLabel.setText("Sélectionnez un abonnement dans la table.");
            return;
        }
        try {
            BigDecimal montant = new BigDecimal(montantField.getText().trim());
            paiementService.enregistrerPaiement(selection.getId(), montant, mode, LocalDate.now());
            statusLabel.setText("Paiement enregistré.");
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Erreur paiement : " + e.getMessage());
        }
    }

    @FXML
    private void handleAnnulerAbonnement() {
        Abonnement selection = abonnementsTable.getSelectionModel().getSelectedItem();
        if (selection == null || selection.getId() == null) {
            statusLabel.setText("Sélectionnez un abonnement à annuler.");
            return;
        }
        try {
            Abonnement abo = abonnementDAO.findById(selection.getId()).orElse(selection);
            abo.setStatut(StatutAbonnement.ANNULE);
            Abonnement maj = abonnementDAO.update(abo);
            abonnementsList.removeIf(a -> a.getId() != null && a.getId().equals(maj.getId()));
            abonnementsList.add(0, maj);
            statusLabel.setText("Abonnement annulé.");
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Erreur annulation : " + e.getMessage());
        }
    }
}