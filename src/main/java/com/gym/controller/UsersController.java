package com.gym.controller;

import java.util.List;

import com.gym.dao.UtilisateurDAO;
import com.gym.model.Role;
import com.gym.model.Utilisateur;
import com.gym.service.AuthService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class UsersController {

    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<Role> roleCombo;

    @FXML private TableView<Utilisateur> usersTable;
    @FXML private TableColumn<Utilisateur, String> colId;
    @FXML private TableColumn<Utilisateur, String> colLogin;
    @FXML private TableColumn<Utilisateur, String> colRole;
    @FXML private TableColumn<Utilisateur, String> colActif;

    @FXML private ComboBox<Role> nouveauRoleCombo;
    @FXML private PasswordField resetPasswordField;
    @FXML private Button toggleActifButton;
    @FXML private Label statusLabel;

    private Utilisateur utilisateurConnecte;
    private AuthService authService;
    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private final ObservableList<Utilisateur> usersList = FXCollections.observableArrayList();

    public void initialiser(Utilisateur utilisateur, AuthService authService) {
        this.utilisateurConnecte = utilisateur;
        this.authService = (authService != null) ? authService : new AuthService();
        chargerDonnees();
    }

    @FXML
    private void initialize() {
        roleCombo.setItems(FXCollections.observableArrayList(Role.values()));
        roleCombo.getSelectionModel().select(Role.RECEPTIONNISTE);

        nouveauRoleCombo.setItems(FXCollections.observableArrayList(Role.values()));
        nouveauRoleCombo.getSelectionModel().select(Role.RECEPTIONNISTE);

        usersTable.setItems(usersList);

        colId.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getId() == null ? "" : String.valueOf(c.getValue().getId())
        ));
        colLogin.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getLogin() == null ? "" : c.getValue().getLogin()
        ));
        colRole.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getRole() == null ? "" : c.getValue().getRole().name()
        ));
        colActif.setCellValueFactory(c -> new SimpleStringProperty("ACTIF"));

        usersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, sel) -> {
            if (sel != null && sel.getRole() != null) {
                nouveauRoleCombo.getSelectionModel().select(sel.getRole());
            }
        });
    }

    @FXML
    private void chargerDonnees() {
        try {
            List<Utilisateur> utilisateurs = utilisateurDAO.findAll();
            usersList.setAll(utilisateurs);
            statusLabel.setText("Données chargées (" + usersList.size() + " utilisateur(s)).");
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Erreur chargement utilisateurs : " + e.getMessage());
        }
    }

    @FXML
    private void handleCreerUtilisateur() {
        if (!estAdmin()) {
            statusLabel.setText("Accès refusé : réservé à l'administrateur.");
            return;
        }
        String login = loginField.getText() == null ? "" : loginField.getText().trim();
        String mdp = passwordField.getText() == null ? "" : passwordField.getText();
        Role role = roleCombo.getValue();

        if (login.isEmpty() || mdp.length() < 4 || role == null) {
            statusLabel.setText("Renseignez un login, un mot de passe (4+ car.) et un rôle.");
            return;
        }

        try {
            if (utilisateurDAO.findByLogin(login).isPresent()) {
                statusLabel.setText("Refusé : ce login existe déjà.");
                return;
            }
            Utilisateur u = new Utilisateur();
            u.setLogin(login);
            u.setMotDePasse(hashMotDePasse(mdp));
            u.setRole(role);

            utilisateurDAO.save(u);
            loginField.clear();
            passwordField.clear();
            chargerDonnees();
            statusLabel.setText("Utilisateur créé.");
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Erreur création : " + e.getMessage());
        }
    }

    @FXML
    private void handleChangerRole() {
        Utilisateur sel = usersTable.getSelectionModel().getSelectedItem();
        Role role = nouveauRoleCombo.getValue();
        if (!estAdmin() || sel == null || role == null) {
            statusLabel.setText("Sélectionnez un compte et un rôle.");
            return;
        }
        try {
            sel.setRole(role);
            utilisateurDAO.update(sel);
            chargerDonnees();
            statusLabel.setText("Rôle mis à jour.");
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Erreur mise à jour : " + e.getMessage());
        }
    }

    @FXML
    private void handleResetPassword() {
        Utilisateur sel = usersTable.getSelectionModel().getSelectedItem();
        String nouveauMdp = resetPasswordField.getText() == null ? "" : resetPasswordField.getText();
        if (!estAdmin() || sel == null || nouveauMdp.length() < 4) {
            statusLabel.setText("Sélectionnez un compte et un mot de passe (4+ car.).");
            return;
        }
        try {
            sel.setMotDePasse(hashMotDePasse(nouveauMdp));
            utilisateurDAO.update(sel);
            resetPasswordField.clear();
            statusLabel.setText("Mot de passe mis à jour.");
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Erreur réinitialisation : " + e.getMessage());
        }
    }

    @FXML
    private void handleToggleActif() {
        statusLabel.setText("Aucun champ actif/statut sur Utilisateur pour le moment.");
    }

    @FXML
    private void handleSupprimer() {
        Utilisateur sel = usersTable.getSelectionModel().getSelectedItem();
        if (!estAdmin() || sel == null || sel.getId() == null) {
            statusLabel.setText("Sélectionnez un compte à supprimer.");
            return;
        }
        if (utilisateurConnecte != null && sel.getId().equals(utilisateurConnecte.getId())) {
            statusLabel.setText("Refusé : impossible de supprimer votre propre compte.");
            return;
        }
        try {
            utilisateurDAO.deleteById(sel.getId());
            chargerDonnees();
            statusLabel.setText("Utilisateur supprimé.");
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Erreur suppression : " + e.getMessage());
        }
    }

    private boolean estAdmin() {
        return utilisateurConnecte != null && utilisateurConnecte.getRole() == Role.ADMINISTRATEUR;
    }

    private String hashMotDePasse(String clair) {
        try {
            Class<?> bcrypt = Class.forName("org.mindrot.jbcrypt.BCrypt");
            String gensalt = (String) bcrypt.getMethod("gensalt", int.class).invoke(null, 12);
            return (String) bcrypt.getMethod("hashpw", String.class, String.class).invoke(null, clair, gensalt);
        } catch (Exception ignored) {
            return clair;
        }
    }
}