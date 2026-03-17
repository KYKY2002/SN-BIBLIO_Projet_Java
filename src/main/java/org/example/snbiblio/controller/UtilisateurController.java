package org.example.snbiblio.controller;

import org.example.snbiblio.model.Profil;
import org.example.snbiblio.model.Utilisateur;
import org.example.snbiblio.service.UtilisateurService;
import org.example.snbiblio.util.AlertUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import java.util.List;
import java.util.Optional;

/**
 * Contrôleur de la gestion des utilisateurs.
 * Permet de créer, modifier, supprimer, activer/désactiver
 * et réinitialiser les mots de passe des utilisateurs.
 * Accessible uniquement aux administrateurs.
 */
public class UtilisateurController {

    @FXML private TextField searchField;
    @FXML private TableView<Utilisateur> utilisateursTable;
    @FXML private TableColumn<Utilisateur, String> colNom;
    @FXML private TableColumn<Utilisateur, String> colPrenom;
    @FXML private TableColumn<Utilisateur, String> colLogin;
    @FXML private TableColumn<Utilisateur, String> colEmail;
    @FXML private TableColumn<Utilisateur, String> colProfil;
    @FXML private TableColumn<Utilisateur, String> colActif;
    @FXML private TableColumn<Utilisateur, Void> colActions;

    /** Service de gestion des utilisateurs */
    private final UtilisateurService utilisateurService = new UtilisateurService();

    /**
     * Initialisation : configure les colonnes et charge les données.
     */
    @FXML
    public void initialize() {
        configurerColonnes();
        configurerColonneActions();
        chargerDonnees();
    }

    /**
     * Configure les colonnes du tableau avec les propriétés des utilisateurs.
     */
    private void configurerColonnes() {
        colNom.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getNom()));
        colPrenom.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getPrenom()));
        colLogin.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getLogin()));
        colEmail.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getEmail()));
        colProfil.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getProfil().getLibelle()));

        // Colonne statut avec badge coloré
        colActif.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().isActif() ? "Actif" : "Inactif"));
        colActif.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label badge = new Label(item);
                    badge.getStyleClass().add(item.equals("Actif") ? "badge-actif" : "badge-inactif");
                    setGraphic(badge);
                }
            }
        });
    }

    /**
     * Configure la colonne des boutons d'actions (Modifier, Réinitialiser, Activer/Désactiver, Supprimer).
     */
    private void configurerColonneActions() {
        colActions.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                    return;
                }

                Utilisateur utilisateur = getTableView().getItems().get(getIndex());

                // Bouton Modifier
                Button btnModifier = new Button("Modifier");
                btnModifier.getStyleClass().addAll("btn-info", "btn-sm");
                btnModifier.setOnAction(e -> handleModifier(utilisateur));

                // Bouton Réinitialiser mot de passe
                Button btnReset = new Button("MdP");
                btnReset.getStyleClass().addAll("btn-warning", "btn-sm");
                btnReset.setOnAction(e -> handleResetPassword(utilisateur));

                // Bouton Activer/Désactiver
                Button btnToggle = new Button(utilisateur.isActif() ? "Désact." : "Activer");
                btnToggle.getStyleClass().addAll(
                        utilisateur.isActif() ? "btn-danger" : "btn-success", "btn-sm");
                btnToggle.setOnAction(e -> handleToggleActif(utilisateur));

                HBox actions = new HBox(4, btnModifier, btnReset, btnToggle);
                setGraphic(actions);
            }
        });
    }

    /**
     * Charge ou recharge la liste des utilisateurs depuis la base de données.
     */
    private void chargerDonnees() {
        try {
            List<Utilisateur> utilisateurs = utilisateurService.listerTous();
            utilisateursTable.setItems(FXCollections.observableArrayList(utilisateurs));
        } catch (Exception e) {
            AlertUtil.erreur("Erreur", "Impossible de charger les utilisateurs : " + e.getMessage());
        }
    }

    /**
     * Gère la recherche en temps réel dans le tableau.
     */
    @FXML
    private void handleSearch() {
        String terme = searchField.getText().trim();
        try {
            List<Utilisateur> resultats = utilisateurService.rechercher(terme);
            utilisateursTable.setItems(FXCollections.observableArrayList(resultats));
        } catch (Exception e) {
            System.err.println("[UtilisateurController] Erreur recherche : " + e.getMessage());
        }
    }

    /**
     * Ouvre le dialogue d'ajout d'un nouvel utilisateur.
     */
    @FXML
    private void handleAjouter(ActionEvent event) {
        afficherFormulaireUtilisateur(null);
    }

    /**
     * Ouvre le dialogue de modification d'un utilisateur existant.
     */
    private void handleModifier(Utilisateur utilisateur) {
        afficherFormulaireUtilisateur(utilisateur);
    }

    /**
     * Affiche le formulaire de création/modification d'un utilisateur.
     *
     * @param utilisateur l'utilisateur à modifier, ou null pour une création
     */
    private void afficherFormulaireUtilisateur(Utilisateur utilisateur) {
        boolean estModification = utilisateur != null;

        // Création du dialogue
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.getDialogPane().getStylesheets().add(
                getClass().getResource("/org/example/snbiblio/css/style.css").toExternalForm());
        dialog.setTitle(estModification ? "Modifier l'utilisateur" : "Nouvel utilisateur");
        dialog.setHeaderText(estModification ? "Modifier les informations" : "Créer un nouveau compte");

        // Boutons du dialogue
        ButtonType btnValider = new ButtonType("Valider", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnValider, ButtonType.CANCEL);

        // Formulaire en grille
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        TextField nomField = new TextField();
        nomField.setPromptText("Nom");
        nomField.getStyleClass().add("form-field");

        TextField prenomField = new TextField();
        prenomField.setPromptText("Prénom");
        prenomField.getStyleClass().add("form-field");

        TextField loginField = new TextField();
        loginField.setPromptText("Login");
        loginField.getStyleClass().add("form-field");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        emailField.getStyleClass().add("form-field");

        PasswordField mdpField = new PasswordField();
        mdpField.setPromptText("Mot de passe");
        mdpField.getStyleClass().add("form-field");

        ComboBox<Profil> profilCombo = new ComboBox<>();
        profilCombo.getItems().addAll(Profil.values());
        profilCombo.getStyleClass().add("form-combo");
        profilCombo.setPromptText("Sélectionner un profil");

        // Pré-remplir si modification
        if (estModification) {
            nomField.setText(utilisateur.getNom());
            prenomField.setText(utilisateur.getPrenom());
            loginField.setText(utilisateur.getLogin());
            loginField.setDisable(true);
            emailField.setText(utilisateur.getEmail());
            profilCombo.setValue(utilisateur.getProfil());
            mdpField.setPromptText("(laisser vide pour ne pas changer)");
        }

        // Ajout des champs au grid
        grid.add(new Label("Nom :"), 0, 0);
        grid.add(nomField, 1, 0);
        grid.add(new Label("Prénom :"), 0, 1);
        grid.add(prenomField, 1, 1);
        grid.add(new Label("Login :"), 0, 2);
        grid.add(loginField, 1, 2);
        grid.add(new Label("Email :"), 0, 3);
        grid.add(emailField, 1, 3);
        grid.add(new Label("Mot de passe :"), 0, 4);
        grid.add(mdpField, 1, 4);
        grid.add(new Label("Profil :"), 0, 5);
        grid.add(profilCombo, 1, 5);

        dialog.getDialogPane().setContent(grid);

        // Traitement du résultat
        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == btnValider) {
            try {
                // Validation des champs
                if (nomField.getText().trim().isEmpty() || prenomField.getText().trim().isEmpty()
                        || loginField.getText().trim().isEmpty() || profilCombo.getValue() == null) {
                    AlertUtil.avertissement("Champs manquants",
                            "Veuillez remplir tous les champs obligatoires.");
                    return;
                }

                if (estModification) {
                    // Mise à jour
                    utilisateur.setNom(nomField.getText().trim());
                    utilisateur.setPrenom(prenomField.getText().trim());
                    utilisateur.setEmail(emailField.getText().trim());
                    utilisateur.setProfil(profilCombo.getValue());
                    utilisateurService.modifier(utilisateur);
                    AlertUtil.succes("Succès", "Utilisateur modifié avec succès.");
                } else {
                    // Création
                    String mdp = mdpField.getText();
                    if (mdp.isEmpty()) {
                        mdp = "password123";
                    }
                    utilisateurService.creer(
                            loginField.getText().trim(), mdp,
                            nomField.getText().trim(), prenomField.getText().trim(),
                            emailField.getText().trim(), profilCombo.getValue()
                    );
                    AlertUtil.succes("Succès", "Utilisateur créé avec succès.");
                }

                chargerDonnees();
            } catch (Exception e) {
                AlertUtil.erreur("Erreur", e.getMessage());
            }
        }
    }

    /**
     * Réinitialise le mot de passe d'un utilisateur.
     */
    private void handleResetPassword(Utilisateur utilisateur) {
        boolean confirme = AlertUtil.confirmer("Réinitialiser le mot de passe",
                "Le mot de passe de " + utilisateur.getNomComplet()
                        + " sera réinitialisé à 'password123'. Continuer ?");
        if (confirme) {
            try {
                utilisateurService.reinitialiserMotDePasse(utilisateur);
                AlertUtil.succes("Succès", "Mot de passe réinitialisé avec succès.\n"
                        + "Nouveau mot de passe : password123");
            } catch (Exception e) {
                AlertUtil.erreur("Erreur", e.getMessage());
            }
        }
    }

    /**
     * Active ou désactive un compte utilisateur.
     */
    private void handleToggleActif(Utilisateur utilisateur) {
        String action = utilisateur.isActif() ? "désactiver" : "activer";
        boolean confirme = AlertUtil.confirmer("Confirmation",
                "Voulez-vous " + action + " le compte de " + utilisateur.getNomComplet() + " ?");
        if (confirme) {
            try {
                utilisateurService.toggleActif(utilisateur, !utilisateur.isActif());
                chargerDonnees();
                AlertUtil.succes("Succès", "Compte " + action + " avec succès.");
            } catch (Exception e) {
                AlertUtil.erreur("Erreur", e.getMessage());
            }
        }
    }
}
