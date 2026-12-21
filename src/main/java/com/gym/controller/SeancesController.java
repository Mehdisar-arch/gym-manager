package com.gym.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.gym.dao.CoachDAO;
import com.gym.model.Coach;
import com.gym.model.Inscription;
import com.gym.model.Membre;
import com.gym.model.Seance;
import com.gym.model.StatutPresence;
import com.gym.model.Utilisateur;
import com.gym.service.AuthService;
import com.gym.service.MembreService;
import com.gym.service.SeanceService;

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

public class SeancesController {

    private static final String DEFAULT_SALLE = "Salle A";
    private static final int DEFAULT_DUREE_MINUTES = 60;

    @FXML private TextField titreField;
    @FXML private ComboBox<Coach> coachCombo;
    @FXML private DatePicker dateSeancePicker;
    @FXML private TextField heureField;
    @FXML private TextField capaciteField;

    @FXML private TableView<Seance> seancesTable;
    @FXML private TableColumn<Seance, String> colTitre;
    @FXML private TableColumn<Seance, String> colCoach;
    @FXML private TableColumn<Seance, String> colDate;
    @FXML private TableColumn<Seance, String> colHeure;
    @FXML private TableColumn<Seance, String> colCapacite;

    @FXML private ComboBox<Membre> membreCombo;
    @FXML private TableView<Inscription> inscriptionsTable;
    @FXML private TableColumn<Inscription, String> colInscritMembre;
    @FXML private TableColumn<Inscription, String> colPresence;
    @FXML private ComboBox<StatutPresence> presenceCombo;

    @FXML private Label statusLabel;

    private Utilisateur utilisateurConnecte;
    private AuthService authService;
    private MembreService membreService;

    private final SeanceService seanceService = new SeanceService();
    private final CoachDAO coachDAO = new CoachDAO();
    private final ObservableList<Seance> seancesList = FXCollections.observableArrayList();
    private final ObservableList<Inscription> inscriptionsList = FXCollections.observableArrayList();

    public void initialiser(Utilisateur utilisateur, AuthService authService) {
        this.utilisateurConnecte = utilisateur;
        this.authService = (authService != null) ? authService : new AuthService();
        this.membreService = new MembreService(this.authService);
        chargerDonnees();
    }

    @FXML
    private void initialize() {
        dateSeancePicker.setValue(LocalDate.now());
        heureField.setText("18:00");
        capaciteField.setText("20");

        presenceCombo.setItems(FXCollections.observableArrayList(StatutPresence.values()));
        presenceCombo.getSelectionModel().select(StatutPresence.PRESENT);

        seancesTable.setItems(seancesList);
        inscriptionsTable.setItems(inscriptionsList);

        coachCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Coach item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String suffix = (item.getId() != null) ? " (#" + item.getId() + ")" : "";
                    setText(item.getNom() + " " + item.getPrenom() + suffix);
                }
            }
        });
        coachCombo.setButtonCell(coachCombo.getCellFactory().call(null));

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

        colTitre.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getTitre() == null ? "" : c.getValue().getTitre()
        ));
        colCoach.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getCoach() == null ? ""
                : c.getValue().getCoach().getNom() + " " + c.getValue().getCoach().getPrenom()
        ));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(
            String.valueOf(c.getValue().getDate())
        ));
        colHeure.setCellValueFactory(c -> new SimpleStringProperty(
            String.valueOf(c.getValue().getHeureDebut())
        ));
        colCapacite.setCellValueFactory(c -> new SimpleStringProperty(
            String.valueOf(c.getValue().getCapacite())
        ));

        colInscritMembre.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getMembre() == null ? ""
                : c.getValue().getMembre().getNom() + " " + c.getValue().getMembre().getPrenom()
        ));
        colPresence.setCellValueFactory(c -> new SimpleStringProperty(
            String.valueOf(c.getValue().getStatutPresence())
        ));

        seancesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            chargerInscriptions(newVal);
        });
    }

    @FXML
    private void chargerDonnees() {
        StringBuilder erreurs = new StringBuilder();

        try {
            List<Coach> coaches = coachDAO.findAll();
            coachCombo.setItems(FXCollections.observableArrayList(coaches));
            if (!coaches.isEmpty() && coachCombo.getValue() == null) {
                coachCombo.getSelectionModel().selectFirst();
            }
        } catch (Exception e) {
            e.printStackTrace();
            erreurs.append("Coachs : ").append(e.getMessage()).append(" ");
        }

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
            List<Seance> seances = seanceService.listerSeances();
            seancesList.setAll(seances);
            if (!seances.isEmpty() && seancesTable.getSelectionModel().getSelectedItem() == null) {
                seancesTable.getSelectionModel().selectFirst();
            }
            chargerInscriptions(seancesTable.getSelectionModel().getSelectedItem());
        } catch (Exception e) {
            e.printStackTrace();
            erreurs.append("Séances : ").append(e.getMessage()).append(" ");
        }

        if (erreurs.length() > 0) {
            statusLabel.setText("Erreur chargement : " + erreurs.toString().trim());
        } else {
            statusLabel.setText("Données chargées (" + seancesList.size() + " séance(s)).");
        }
    }

    private void chargerInscriptions(Seance seance) {
        if (seance == null || seance.getId() == null) {
            inscriptionsList.clear();
            return;
        }
        try {
            inscriptionsList.setAll(seanceService.listerInscriptions(seance.getId()));
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Erreur inscriptions : " + e.getMessage());
        }
    }

    @FXML
    private void handleCreerSeance() {
        String titre = titreField.getText() == null ? "" : titreField.getText().trim();
        Coach coach = coachCombo.getValue();
        LocalDate date = dateSeancePicker.getValue();
        if (titre.isEmpty() || coach == null || coach.getId() == null || date == null) {
            statusLabel.setText("Renseignez le titre, le coach et la date.");
            return;
        }

        try {
            LocalTime heure = LocalTime.parse(heureField.getText().trim());
            int capacite = Integer.parseInt(capaciteField.getText().trim());

            Seance seance = new Seance();
            seance.setTitre(titre);
            seance.setDate(date);
            seance.setHeureDebut(heure);
            seance.setDuree(DEFAULT_DUREE_MINUTES);
            seance.setSalle(DEFAULT_SALLE);
            seance.setCapacite(capacite);

            Seance cree = seanceService.creerSeance(seance, coach.getId());
            seancesList.add(0, cree);
            seancesTable.getSelectionModel().select(cree);
            titreField.clear();
            statusLabel.setText("Séance créée.");
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Refusé : " + e.getMessage());
        }
    }

    @FXML
    private void handleInscrireMembre() {
        Seance seance = seancesTable.getSelectionModel().getSelectedItem();
        Membre membre = membreCombo.getValue();
        if (seance == null || seance.getId() == null || membre == null || membre.getId() == null) {
            statusLabel.setText("Sélectionnez une séance et un membre.");
            return;
        }
        try {
            Inscription insc = seanceService.inscrireMembre(membre.getId(), seance.getId());
            inscriptionsList.add(insc);
            statusLabel.setText("Membre inscrit.");
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Refusé : " + e.getMessage());
        }
    }

    @FXML
    private void handleMarquerPresence() {
        Inscription selection = inscriptionsTable.getSelectionModel().getSelectedItem();
        StatutPresence statut = presenceCombo.getValue();
        if (selection == null || selection.getId() == null || statut == null) {
            statusLabel.setText("Sélectionnez une inscription et un statut.");
            return;
        }
        try {
            Inscription maj = seanceService.marquerPresence(selection.getId(), statut);
            int idx = inscriptionsList.indexOf(selection);
            if (idx >= 0) {
                inscriptionsList.set(idx, maj);
            } else {
                chargerInscriptions(seancesTable.getSelectionModel().getSelectedItem());
            }
            statusLabel.setText("Présence mise à jour.");
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Erreur présence : " + e.getMessage());
        }
    }
}