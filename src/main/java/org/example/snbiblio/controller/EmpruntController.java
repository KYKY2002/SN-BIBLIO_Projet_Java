package org.example.snbiblio.controller;

import org.example.snbiblio.model.Adherent;
import org.example.snbiblio.model.Emprunt;
import org.example.snbiblio.model.Livre;
import org.example.snbiblio.service.AdherentService;
import org.example.snbiblio.service.EmpruntService;
import org.example.snbiblio.service.LivreService;
import org.example.snbiblio.util.AlertUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Contrôleur de la gestion des emprunts.
 * Permet d'enregistrer des emprunts, des retours,
 * de consulter les emprunts en cours et les retards.
 */
public class EmpruntController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private TableView<Emprunt> empruntsTable;

    @FXML private TableColumn<Emprunt, String> colLivre;
    @FXML private TableColumn<Emprunt, String> colAdherent;
    @FXML private TableColumn<Emprunt, String> colDateEmprunt;
    @FXML private TableColumn<Emprunt, String> colDateRetourPrevue;
    @FXML private TableColumn<Emprunt, String> colDateRetourEffective;
    @FXML private TableColumn<Emprunt, String> colStatut;
    @FXML private TableColumn<Emprunt, String> colPenalite;
    @FXML private TableColumn<Emprunt, Void> colActions;

    /** Format de date pour l'affichage */
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Services métier */
    private final EmpruntService empruntService = new EmpruntService();
    private final LivreService livreService = new LivreService();
    private final AdherentService adherentService = new AdherentService();

    /**
     * Initialisation : configure les colonnes, les filtres et charge les données.
     */
    @FXML
    public void initialize() {
        configurerColonnes();
        configurerColonneActions();
        configurerFiltreStatut();
        chargerDonnees();
    }

    /**
     * Configure les colonnes du tableau des emprunts.
     */
    private void configurerColonnes() {
        colLivre.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getLivreTitre()));
        colAdherent.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getAdherentNom()));
        colDateEmprunt.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDateEmprunt().format(DATE_FORMAT)));
        colDateRetourPrevue.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDateRetourPrevue().format(DATE_FORMAT)));
        colDateRetourEffective.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDateRetourEffective() != null
                        ? cell.getValue().getDateRetourEffective().format(DATE_FORMAT) : "—"));

        // Colonne statut avec badge coloré
        colStatut.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getStatut()));
        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label badge = new Label(item);
                    if (item.equals("Rendu")) {
                        badge.getStyleClass().add("badge-rendu");
                    } else if (item.startsWith("En retard")) {
                        badge.getStyleClass().add("badge-retard");
                    } else {
                        badge.getStyleClass().add("badge-en-cours");
                    }
                    setGraphic(badge);
                }
            }
        });

        // Colonne pénalité
        colPenalite.setCellValueFactory(cell -> {
            Emprunt e = cell.getValue();
            e.calculerPenalite();
            return new SimpleStringProperty(
                    e.getPenalite() > 0 ? String.format("%.0f FCFA", e.getPenalite()) : "—");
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

                Emprunt emprunt = getTableView().getItems().get(getIndex());

                if (emprunt.isEnCours()) {
                    // Bouton Retourner pour les emprunts en cours
                    Button btnRetour = new Button("Retourner");
                    btnRetour.getStyleClass().addAll("btn-success", "btn-sm");
                    btnRetour.setOnAction(e -> handleRetour(emprunt));
                    setGraphic(new HBox(4, btnRetour));
                } else {
                    // Emprunt déjà rendu
                    Label label = new Label("Terminé");
                    label.setStyle("-fx-text-fill: #636E72; -fx-font-size: 12px;");
                    setGraphic(label);
                }
            }
        });
    }

    /**
     * Configure le filtre de statut dans la barre d'outils.
     */
    private void configurerFiltreStatut() {
        statusFilter.getItems().addAll("Tous", "En cours", "En retard", "Rendus");
        statusFilter.setValue("Tous");
    }

    /**
     * Charge ou recharge la liste des emprunts.
     */
    private void chargerDonnees() {
        try {
            List<Emprunt> emprunts = empruntService.listerTous();
            empruntsTable.setItems(FXCollections.observableArrayList(emprunts));
        } catch (Exception e) {
            AlertUtil.erreur("Erreur", "Impossible de charger les emprunts : " + e.getMessage());
        }
    }

    /**
     * Gère la recherche en temps réel.
     */
    @FXML
    private void handleSearch() {
        appliquerFiltres();
    }

    /**
     * Gère le filtre par statut.
     */
    @FXML
    private void handleFilterStatus(ActionEvent event) {
        appliquerFiltres();
    }

    /**
     * Applique la recherche et le filtre de statut simultanément.
     */
    private void appliquerFiltres() {
        String terme = searchField.getText().trim();
        String statut = statusFilter.getValue();

        try {
            List<Emprunt> resultats;

            // Filtrer par statut d'abord
            if ("En cours".equals(statut)) {
                resultats = empruntService.listerEnCours();
            } else if ("En retard".equals(statut)) {
                resultats = empruntService.listerRetards();
            } else if ("Rendus".equals(statut)) {
                resultats = empruntService.listerTous().stream()
                        .filter(e -> !e.isEnCours())
                        .toList();
            } else {
                resultats = empruntService.listerTous();
            }

            // Appliquer la recherche textuelle si un terme est saisi
            if (!terme.isEmpty()) {
                String termeLower = terme.toLowerCase();
                resultats = resultats.stream()
                        .filter(e -> e.getLivreTitre().toLowerCase().contains(termeLower)
                                || e.getAdherentNom().toLowerCase().contains(termeLower))
                        .toList();
            }

            empruntsTable.setItems(FXCollections.observableArrayList(resultats));
        } catch (Exception e) {
            System.err.println("[EmpruntController] Erreur filtrage : " + e.getMessage());
        }
    }

    /**
     * Ouvre le dialogue pour enregistrer un nouvel emprunt.
     */
    @FXML
    private void handleNouvelEmprunt(ActionEvent event) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.getDialogPane().getStylesheets().add(
                getClass().getResource("/org/example/snbiblio/css/style.css").toExternalForm());
        dialog.setTitle("Nouvel emprunt");
        dialog.setHeaderText("Enregistrer un emprunt de livre");

        ButtonType btnValider = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnValider, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        // ComboBox pour sélectionner le livre disponible
        ComboBox<Livre> livreCombo = new ComboBox<>();
        livreCombo.getStyleClass().add("form-combo");
        livreCombo.setPromptText("Sélectionner un livre");
        livreCombo.setPrefWidth(350);

        // Charger uniquement les livres disponibles
        List<Livre> livresDisponibles = livreService.listerDisponibles();
        livreCombo.getItems().addAll(livresDisponibles);

        // Affichage personnalisé des livres dans la ComboBox
        livreCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Livre item, boolean empty) {
                super.updateItem(item, empty);
                setText(item == null ? "" : item.getTitre() + " — " + item.getAuteur());
            }
        });
        livreCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Livre item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getTitre() + " — " + item.getAuteur()
                            + " (ISBN: " + item.getIsbn() + ")");
                }
            }
        });

        // ComboBox pour sélectionner l'adhérent actif
        ComboBox<Adherent> adherentCombo = new ComboBox<>();
        adherentCombo.getStyleClass().add("form-combo");
        adherentCombo.setPromptText("Sélectionner un adhérent");
        adherentCombo.setPrefWidth(350);

        // Charger uniquement les adhérents actifs
        List<Adherent> adherentsActifs = adherentService.listerActifs();
        adherentCombo.getItems().addAll(adherentsActifs);

        // Affichage personnalisé des adhérents
        adherentCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Adherent item, boolean empty) {
                super.updateItem(item, empty);
                setText(item == null ? "" : item.getMatricule() + " — " + item.getNomComplet());
            }
        });
        adherentCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Adherent item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getMatricule() + " — " + item.getNomComplet());
                }
            }
        });

        // Information sur la durée d'emprunt
        Label infoLabel = new Label("Durée de l'emprunt : " + Emprunt.DUREE_EMPRUNT_JOURS + " jours");
        infoLabel.setStyle("-fx-text-fill: #636E72; -fx-font-size: 12px; -fx-font-style: italic;");

        grid.add(new Label("Livre :"), 0, 0);
        grid.add(livreCombo, 1, 0);
        grid.add(new Label("Adhérent :"), 0, 1);
        grid.add(adherentCombo, 1, 1);
        grid.add(infoLabel, 1, 2);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == btnValider) {
            Livre livreSelectionne = livreCombo.getValue();
            Adherent adherentSelectionne = adherentCombo.getValue();

            if (livreSelectionne == null || adherentSelectionne == null) {
                AlertUtil.avertissement("Sélection manquante",
                        "Veuillez sélectionner un livre et un adhérent.");
                return;
            }

            try {
                Emprunt emprunt = empruntService.enregistrerEmprunt(livreSelectionne, adherentSelectionne);
                chargerDonnees();
                AlertUtil.succes("Emprunt enregistré",
                        "Le livre '" + livreSelectionne.getTitre() + "' a été emprunté par "
                                + adherentSelectionne.getNomComplet() + ".\n"
                                + "Retour prévu le : " + emprunt.getDateRetourPrevue().format(DATE_FORMAT));
            } catch (Exception e) {
                AlertUtil.erreur("Erreur", e.getMessage());
            }
        }
    }

    /**
     * Enregistre le retour d'un livre emprunté.
     */
    private void handleRetour(Emprunt emprunt) {
        boolean confirme = AlertUtil.confirmer("Enregistrer le retour",
                "Confirmer le retour du livre '" + emprunt.getLivreTitre() + "' ?");

        if (confirme) {
            try {
                Emprunt empruntMaj = empruntService.enregistrerRetour(emprunt);
                chargerDonnees();

                // Afficher un message avec info sur les pénalités éventuelles
                if (empruntMaj.getPenalite() > 0) {
                    AlertUtil.avertissement("Retour avec retard",
                            "Livre rendu avec " + empruntMaj.getJoursRetard() + " jour(s) de retard.\n"
                                    + "Pénalité : " + String.format("%.0f", empruntMaj.getPenalite()) + " FCFA");
                } else {
                    AlertUtil.succes("Retour enregistré",
                            "Le livre a été rendu dans les délais.");
                }
            } catch (Exception e) {
                AlertUtil.erreur("Erreur", e.getMessage());
            }
        }
    }
}
