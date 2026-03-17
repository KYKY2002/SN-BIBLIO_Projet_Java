package org.example.snbiblio.controller;

import org.example.snbiblio.model.Categorie;
import org.example.snbiblio.model.Livre;
import org.example.snbiblio.service.LivreService;
import org.example.snbiblio.util.AlertUtil;
import org.example.snbiblio.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;

/**
 * Contrôleur de la gestion des livres.
 * Permet d'ajouter, modifier, supprimer et rechercher des livres.
 * Gère également les catégories de livres.
 */
public class LivreController {

    @FXML private TextField searchField;
    @FXML private ComboBox<Categorie> categorieFilter;
    @FXML private Button btnAjouter;
    @FXML private Button btnCategories;
    @FXML private TableView<Livre> livresTable;

    @FXML private TableColumn<Livre, String> colIsbn;
    @FXML private TableColumn<Livre, String> colTitre;
    @FXML private TableColumn<Livre, String> colAuteur;
    @FXML private TableColumn<Livre, String> colCategorie;
    @FXML private TableColumn<Livre, String> colAnnee;
    @FXML private TableColumn<Livre, String> colExemplaires;
    @FXML private TableColumn<Livre, String> colDisponible;
    @FXML private TableColumn<Livre, Void> colActions;

    /** Service de gestion des livres */
    private final LivreService livreService = new LivreService();

    /**
     * Initialisation : configure les colonnes, les filtres et charge les données.
     */
    @FXML
    public void initialize() {
        configurerColonnes();
        configurerColonneActions();
        chargerCategories();
        chargerDonnees();

        // Masquer le bouton ajouter pour les bibliothécaires
        if (!SessionManager.getInstance().isAdmin()) {
            btnAjouter.setText("+ Ajouter un livre");
        }
    }

    /**
     * Configure les colonnes du tableau des livres.
     */
    private void configurerColonnes() {
        colIsbn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getIsbn()));
        colTitre.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getTitre()));
        colAuteur.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getAuteur()));
        colCategorie.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getCategorieNom()));
        colAnnee.setCellValueFactory(cell ->
                new SimpleStringProperty(String.valueOf(cell.getValue().getAnneePublication())));
        colExemplaires.setCellValueFactory(cell ->
                new SimpleStringProperty(String.valueOf(cell.getValue().getNombreExemplaires())));

        // Colonne disponibilité avec badge coloré
        colDisponible.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().isDisponible() ? "Oui" : "Non"));
        colDisponible.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label badge = new Label(item);
                    badge.getStyleClass().add(item.equals("Oui") ? "badge-actif" : "badge-inactif");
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

                Livre livre = getTableView().getItems().get(getIndex());
                boolean isAdmin = SessionManager.getInstance().isAdmin();

                // Bouton Modifier
                Button btnModifier = new Button("Modifier");
                btnModifier.getStyleClass().addAll("btn-info", "btn-sm");
                btnModifier.setOnAction(e -> handleModifier(livre));

                HBox actions = new HBox(4, btnModifier);

                // Bouton Supprimer (admin uniquement)
                if (isAdmin) {
                    Button btnSupprimer = new Button("Supprimer");
                    btnSupprimer.getStyleClass().addAll("btn-danger", "btn-sm");
                    btnSupprimer.setOnAction(e -> handleSupprimer(livre));
                    actions.getChildren().add(btnSupprimer);
                }

                setGraphic(actions);
            }
        });
    }

    /**
     * Charge les catégories dans le filtre ComboBox.
     */
    private void chargerCategories() {
        try {
            List<Categorie> categories = livreService.listerCategories();
            categorieFilter.getItems().clear();
            categorieFilter.getItems().add(null); // Option "Toutes"
            categorieFilter.getItems().addAll(categories);

            // Affichage personnalisé avec "Toutes les catégories" pour null
            categorieFilter.setButtonCell(new ListCell<>() {
                @Override
                protected void updateItem(Categorie item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(item == null ? "Toutes les catégories" : item.getLibelle());
                }
            });
            categorieFilter.setCellFactory(lv -> new ListCell<>() {
                @Override
                protected void updateItem(Categorie item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setText(null);
                    } else {
                        setText(item == null ? "Toutes les catégories" : item.getLibelle());
                    }
                }
            });
        } catch (Exception e) {
            System.err.println("[LivreController] Erreur chargement catégories : " + e.getMessage());
        }
    }

    /**
     * Charge ou recharge la liste des livres.
     */
    private void chargerDonnees() {
        try {
            List<Livre> livres = livreService.listerTous();
            livresTable.setItems(FXCollections.observableArrayList(livres));
        } catch (Exception e) {
            AlertUtil.erreur("Erreur", "Impossible de charger les livres : " + e.getMessage());
        }
    }

    /**
     * Gère la recherche en temps réel.
     */
    @FXML
    private void handleSearch() {
        String terme = searchField.getText().trim();
        Categorie categorie = categorieFilter.getValue();
        try {
            List<Livre> resultats = livreService.rechercher(terme, categorie);
            livresTable.setItems(FXCollections.observableArrayList(resultats));
        } catch (Exception e) {
            System.err.println("[LivreController] Erreur recherche : " + e.getMessage());
        }
    }

    /**
     * Gère le filtre par catégorie.
     */
    @FXML
    private void handleFilterCategorie(ActionEvent event) {
        handleSearch();
    }

    /**
     * Ouvre le dialogue d'ajout d'un nouveau livre.
     */
    @FXML
    private void handleAjouter(ActionEvent event) {
        afficherFormulaireLivre(null);
    }

    /**
     * Ouvre le dialogue de modification d'un livre.
     */
    private void handleModifier(Livre livre) {
        afficherFormulaireLivre(livre);
    }

    /**
     * Supprime un livre après confirmation.
     */
    private void handleSupprimer(Livre livre) {
        boolean confirme = AlertUtil.confirmer("Supprimer le livre",
                "Voulez-vous vraiment supprimer le livre '" + livre.getTitre() + "' ?");
        if (confirme) {
            try {
                livreService.supprimer(livre);
                chargerDonnees();
                AlertUtil.succes("Succès", "Livre supprimé avec succès.");
            } catch (Exception e) {
                AlertUtil.erreur("Erreur", e.getMessage());
            }
        }
    }

    /**
     * Affiche le formulaire de création/modification d'un livre.
     *
     * @param livre le livre à modifier, ou null pour une création
     */
    private void afficherFormulaireLivre(Livre livre) {
        boolean estModification = livre != null;

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.getDialogPane().getStylesheets().add(
                getClass().getResource("/org/example/snbiblio/css/style.css").toExternalForm());
        dialog.setTitle(estModification ? "Modifier le livre" : "Nouveau livre");
        dialog.setHeaderText(estModification ? "Modifier les informations du livre" : "Ajouter un nouveau livre");

        ButtonType btnValider = new ButtonType("Valider", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnValider, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        TextField isbnField = new TextField();
        isbnField.setPromptText("ISBN");
        isbnField.getStyleClass().add("form-field");

        TextField titreField = new TextField();
        titreField.setPromptText("Titre");
        titreField.getStyleClass().add("form-field");

        TextField auteurField = new TextField();
        auteurField.setPromptText("Auteur");
        auteurField.getStyleClass().add("form-field");

        ComboBox<Categorie> categorieCombo = new ComboBox<>();
        categorieCombo.getItems().addAll(livreService.listerCategories());
        categorieCombo.getStyleClass().add("form-combo");
        categorieCombo.setPromptText("Catégorie");

        TextField anneeField = new TextField();
        anneeField.setPromptText("Année de publication");
        anneeField.getStyleClass().add("form-field");

        TextField exemplairesField = new TextField();
        exemplairesField.setPromptText("Nombre d'exemplaires");
        exemplairesField.getStyleClass().add("form-field");

        // Pré-remplir si modification
        if (estModification) {
            isbnField.setText(livre.getIsbn());
            isbnField.setDisable(true);
            titreField.setText(livre.getTitre());
            auteurField.setText(livre.getAuteur());
            categorieCombo.setValue(livre.getCategorie());
            anneeField.setText(String.valueOf(livre.getAnneePublication()));
            exemplairesField.setText(String.valueOf(livre.getNombreExemplaires()));
        }

        grid.add(new Label("ISBN :"), 0, 0);
        grid.add(isbnField, 1, 0);
        grid.add(new Label("Titre :"), 0, 1);
        grid.add(titreField, 1, 1);
        grid.add(new Label("Auteur :"), 0, 2);
        grid.add(auteurField, 1, 2);
        grid.add(new Label("Catégorie :"), 0, 3);
        grid.add(categorieCombo, 1, 3);
        grid.add(new Label("Année :"), 0, 4);
        grid.add(anneeField, 1, 4);
        grid.add(new Label("Exemplaires :"), 0, 5);
        grid.add(exemplairesField, 1, 5);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == btnValider) {
            try {
                // Validation des champs obligatoires
                if (isbnField.getText().trim().isEmpty() || titreField.getText().trim().isEmpty()
                        || auteurField.getText().trim().isEmpty()) {
                    AlertUtil.avertissement("Champs manquants",
                            "ISBN, titre et auteur sont obligatoires.");
                    return;
                }

                int annee = Integer.parseInt(anneeField.getText().trim());
                int exemplaires = Integer.parseInt(exemplairesField.getText().trim());

                if (estModification) {
                    livre.setTitre(titreField.getText().trim());
                    livre.setAuteur(auteurField.getText().trim());
                    livre.setCategorie(categorieCombo.getValue());
                    livre.setAnneePublication(annee);
                    livre.setNombreExemplaires(exemplaires);
                    livreService.modifier(livre);
                    AlertUtil.succes("Succès", "Livre modifié avec succès.");
                } else {
                    livreService.ajouter(
                            isbnField.getText().trim(), titreField.getText().trim(),
                            auteurField.getText().trim(), categorieCombo.getValue(),
                            annee, exemplaires
                    );
                    AlertUtil.succes("Succès", "Livre ajouté avec succès.");
                }

                chargerDonnees();
            } catch (NumberFormatException e) {
                AlertUtil.erreur("Erreur de saisie", "L'année et le nombre d'exemplaires doivent être des nombres.");
            } catch (Exception e) {
                AlertUtil.erreur("Erreur", e.getMessage());
            }
        }
    }

    /**
     * Ouvre le dialogue de gestion des catégories.
     */
    @FXML
    private void handleGererCategories(ActionEvent event) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Gestion des catégories");
        dialog.setHeaderText("Ajouter ou gérer les catégories de livres");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        VBox container = new VBox(12);
        container.setPadding(new Insets(16));

        // Formulaire d'ajout
        HBox ajoutBox = new HBox(8);
        TextField libelleField = new TextField();
        libelleField.setPromptText("Nom de la catégorie");
        libelleField.getStyleClass().add("form-field");
        libelleField.setPrefWidth(200);

        TextField descField = new TextField();
        descField.setPromptText("Description");
        descField.getStyleClass().add("form-field");
        descField.setPrefWidth(200);

        Button btnAjout = new Button("Ajouter");
        btnAjout.getStyleClass().add("btn-primary");

        ajoutBox.getChildren().addAll(libelleField, descField, btnAjout);

        // Liste des catégories existantes
        ListView<Categorie> listView = new ListView<>();
        listView.setPrefHeight(250);
        listView.getItems().addAll(livreService.listerCategories());

        listView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Categorie item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox cellBox = new HBox(12);
                    Label label = new Label(item.getLibelle()
                            + (item.getDescription() != null ? " — " + item.getDescription() : ""));
                    label.setMaxWidth(300);

                    Button btnDel = new Button("Supprimer");
                    btnDel.getStyleClass().addAll("btn-danger", "btn-sm");
                    btnDel.setOnAction(e -> {
                        try {
                            livreService.supprimerCategorie(item);
                            listView.getItems().remove(item);
                        } catch (Exception ex) {
                            AlertUtil.erreur("Erreur", ex.getMessage());
                        }
                    });

                    cellBox.getChildren().addAll(label, btnDel);
                    setGraphic(cellBox);
                }
            }
        });

        // Action d'ajout
        btnAjout.setOnAction(e -> {
            String libelle = libelleField.getText().trim();
            if (!libelle.isEmpty()) {
                try {
                    Categorie cat = livreService.ajouterCategorie(libelle, descField.getText().trim());
                    listView.getItems().add(cat);
                    libelleField.clear();
                    descField.clear();
                } catch (Exception ex) {
                    AlertUtil.erreur("Erreur", ex.getMessage());
                }
            }
        });

        container.getChildren().addAll(new Label("Ajouter une catégorie :"), ajoutBox,
                new Separator(), new Label("Catégories existantes :"), listView);

        dialog.getDialogPane().setContent(container);
        dialog.getDialogPane().setPrefWidth(550);
        dialog.showAndWait();

        // Recharger les catégories après fermeture
        chargerCategories();
        chargerDonnees();
    }
}
