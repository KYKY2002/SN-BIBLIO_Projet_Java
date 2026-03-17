package org.example.snbiblio.controller;

import org.example.snbiblio.model.Adherent;
import org.example.snbiblio.model.Emprunt;
import org.example.snbiblio.service.AdherentService;
import org.example.snbiblio.util.AlertUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Contrôleur de la gestion des adhérents.
 * Permet d'inscrire, modifier, suspendre/réactiver et consulter
 * l'historique des emprunts d'un adhérent.
 */
public class AdherentController {

    @FXML private TextField searchField;
    @FXML private TableView<Adherent> adherentsTable;

    @FXML private TableColumn<Adherent, String> colMatricule;
    @FXML private TableColumn<Adherent, String> colNom;
    @FXML private TableColumn<Adherent, String> colPrenom;
    @FXML private TableColumn<Adherent, String> colEmail;
    @FXML private TableColumn<Adherent, String> colTelephone;
    @FXML private TableColumn<Adherent, String> colDateInscription;
    @FXML private TableColumn<Adherent, String> colActif;
    @FXML private TableColumn<Adherent, Void> colActions;

    /** Format de date pour l'affichage */
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Service de gestion des adhérents */
    private final AdherentService adherentService = new AdherentService();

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
     * Configure les colonnes du tableau des adhérents.
     */
    private void configurerColonnes() {
        colMatricule.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getMatricule()));
        colNom.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getNom()));
        colPrenom.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getPrenom()));
        colEmail.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getEmail()));
        colTelephone.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getTelephone()));
        colDateInscription.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getDateInscription() != null
                                ? cell.getValue().getDateInscription().format(DATE_FORMAT) : ""));

        // Colonne statut avec badge coloré
        colActif.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().isActif() ? "Actif" : "Suspendu"));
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
     * Configure la colonne des boutons d'actions.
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

                Adherent adherent = getTableView().getItems().get(getIndex());

                // Bouton Modifier
                Button btnModifier = new Button("Modifier");
                btnModifier.getStyleClass().addAll("btn-info", "btn-sm");
                btnModifier.setOnAction(e -> handleModifier(adherent));

                // Bouton Historique
                Button btnHistorique = new Button("Emprunts");
                btnHistorique.getStyleClass().addAll("btn-warning", "btn-sm");
                btnHistorique.setOnAction(e -> handleHistorique(adherent));

                // Bouton Suspendre/Réactiver
                Button btnToggle = new Button(adherent.isActif() ? "Suspendre" : "Réactiver");
                btnToggle.getStyleClass().addAll(
                        adherent.isActif() ? "btn-danger" : "btn-success", "btn-sm");
                btnToggle.setOnAction(e -> handleToggleActif(adherent));

                HBox actions = new HBox(4, btnModifier, btnHistorique, btnToggle);
                setGraphic(actions);
            }
        });
    }

    /**
     * Charge ou recharge la liste des adhérents.
     */
    private void chargerDonnees() {
        try {
            List<Adherent> adherents = adherentService.listerTous();
            adherentsTable.setItems(FXCollections.observableArrayList(adherents));
        } catch (Exception e) {
            AlertUtil.erreur("Erreur", "Impossible de charger les adhérents : " + e.getMessage());
        }
    }

    /**
     * Gère la recherche en temps réel.
     */
    @FXML
    private void handleSearch() {
        String terme = searchField.getText().trim();
        try {
            List<Adherent> resultats = adherentService.rechercher(terme);
            adherentsTable.setItems(FXCollections.observableArrayList(resultats));
        } catch (Exception e) {
            System.err.println("[AdherentController] Erreur recherche : " + e.getMessage());
        }
    }

    /**
     * Ouvre le dialogue d'inscription d'un nouvel adhérent.
     */
    @FXML
    private void handleAjouter(ActionEvent event) {
        afficherFormulaireAdherent(null);
    }

    /**
     * Ouvre le dialogue de modification d'un adhérent.
     */
    private void handleModifier(Adherent adherent) {
        afficherFormulaireAdherent(adherent);
    }

    /**
     * Affiche le formulaire d'inscription/modification d'un adhérent.
     *
     * @param adherent l'adhérent à modifier, ou null pour une inscription
     */
    private void afficherFormulaireAdherent(Adherent adherent) {
        boolean estModification = adherent != null;

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.getDialogPane().getStylesheets().add(
                getClass().getResource("/org/example/snbiblio/css/style.css").toExternalForm());
        dialog.setTitle(estModification ? "Modifier l'adhérent" : "Inscrire un adhérent");
        dialog.setHeaderText(estModification
                ? "Modifier les informations de " + adherent.getNomComplet()
                : "Inscrire un nouvel adhérent à la bibliothèque");

        ButtonType btnValider = new ButtonType("Valider", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnValider, ButtonType.CANCEL);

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

        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        emailField.getStyleClass().add("form-field");

        TextField telephoneField = new TextField();
        telephoneField.setPromptText("Téléphone");
        telephoneField.getStyleClass().add("form-field");

        TextField adresseField = new TextField();
        adresseField.setPromptText("Adresse");
        adresseField.getStyleClass().add("form-field");

        // Pré-remplir si modification
        if (estModification) {
            nomField.setText(adherent.getNom());
            prenomField.setText(adherent.getPrenom());
            emailField.setText(adherent.getEmail());
            telephoneField.setText(adherent.getTelephone());
            adresseField.setText(adherent.getAdresse());
        }

        grid.add(new Label("Nom :"), 0, 0);
        grid.add(nomField, 1, 0);
        grid.add(new Label("Prénom :"), 0, 1);
        grid.add(prenomField, 1, 1);
        grid.add(new Label("Email :"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Téléphone :"), 0, 3);
        grid.add(telephoneField, 1, 3);
        grid.add(new Label("Adresse :"), 0, 4);
        grid.add(adresseField, 1, 4);

        if (estModification) {
            // Afficher le matricule en lecture seule
            TextField matriculeField = new TextField(adherent.getMatricule());
            matriculeField.setDisable(true);
            matriculeField.getStyleClass().add("form-field");
            grid.add(new Label("Matricule :"), 0, 5);
            grid.add(matriculeField, 1, 5);
        }

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == btnValider) {
            try {
                if (nomField.getText().trim().isEmpty() || prenomField.getText().trim().isEmpty()) {
                    AlertUtil.avertissement("Champs manquants",
                            "Le nom et le prénom sont obligatoires.");
                    return;
                }

                if (estModification) {
                    adherent.setNom(nomField.getText().trim());
                    adherent.setPrenom(prenomField.getText().trim());
                    adherent.setEmail(emailField.getText().trim());
                    adherent.setTelephone(telephoneField.getText().trim());
                    adherent.setAdresse(adresseField.getText().trim());
                    adherentService.modifier(adherent);
                    AlertUtil.succes("Succès", "Adhérent modifié avec succès.");
                } else {
                    Adherent nouvel = adherentService.inscrire(
                            nomField.getText().trim(), prenomField.getText().trim(),
                            emailField.getText().trim(), telephoneField.getText().trim(),
                            adresseField.getText().trim()
                    );
                    AlertUtil.succes("Inscription réussie",
                            "Adhérent inscrit avec le matricule : " + nouvel.getMatricule());
                }

                chargerDonnees();
            } catch (Exception e) {
                AlertUtil.erreur("Erreur", e.getMessage());
            }
        }
    }

    /**
     * Affiche l'historique des emprunts d'un adhérent.
     */
    private void handleHistorique(Adherent adherent) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Historique des emprunts");
        dialog.setHeaderText("Emprunts de " + adherent.getNomComplet()
                + " (" + adherent.getMatricule() + ")");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        // Tableau de l'historique
        TableView<Emprunt> historiqueTable = new TableView<>();
        historiqueTable.setPrefHeight(350);
        historiqueTable.setPrefWidth(650);

        TableColumn<Emprunt, String> colLivre = new TableColumn<>("Livre");
        colLivre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLivreTitre()));
        colLivre.setPrefWidth(180);

        TableColumn<Emprunt, String> colDate = new TableColumn<>("Date emprunt");
        colDate.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getDateEmprunt().format(DATE_FORMAT)));
        colDate.setPrefWidth(100);

        TableColumn<Emprunt, String> colRetourPrevu = new TableColumn<>("Retour prévu");
        colRetourPrevu.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getDateRetourPrevue().format(DATE_FORMAT)));
        colRetourPrevu.setPrefWidth(100);

        TableColumn<Emprunt, String> colRetourEffectif = new TableColumn<>("Retour effectif");
        colRetourEffectif.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getDateRetourEffective() != null
                        ? c.getValue().getDateRetourEffective().format(DATE_FORMAT) : "—"));
        colRetourEffectif.setPrefWidth(110);

        TableColumn<Emprunt, String> colStatut = new TableColumn<>("Statut");
        colStatut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatut()));
        colStatut.setPrefWidth(130);

        historiqueTable.getColumns().addAll(colLivre, colDate, colRetourPrevu, colRetourEffectif, colStatut);

        try {
            List<Emprunt> emprunts = adherentService.getHistoriqueEmprunts(adherent);
            historiqueTable.setItems(FXCollections.observableArrayList(emprunts));
        } catch (Exception e) {
            System.err.println("[AdherentController] Erreur historique : " + e.getMessage());
        }

        historiqueTable.setPlaceholder(new Label("Aucun emprunt pour cet adhérent"));

        VBox container = new VBox(8, historiqueTable);
        container.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(container);
        dialog.showAndWait();
    }

    /**
     * Suspend ou réactive un adhérent.
     */
    private void handleToggleActif(Adherent adherent) {
        String action = adherent.isActif() ? "suspendre" : "réactiver";
        boolean confirme = AlertUtil.confirmer("Confirmation",
                "Voulez-vous " + action + " l'adhérent " + adherent.getNomComplet() + " ?");
        if (confirme) {
            try {
                adherentService.toggleActif(adherent, !adherent.isActif());
                chargerDonnees();
                String etat = adherent.isActif() ? "réactivé" : "suspendu";
                AlertUtil.succes("Succès", "Adhérent " + etat + " avec succès.");
            } catch (Exception e) {
                AlertUtil.erreur("Erreur", e.getMessage());
            }
        }
    }
}
