package org.example.snbiblio.controller;

import org.example.snbiblio.model.Emprunt;
import org.example.snbiblio.service.AdherentService;
import org.example.snbiblio.service.EmpruntService;
import org.example.snbiblio.service.LivreService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Contrôleur du tableau de bord.
 * Affiche les statistiques générales, les emprunts récents et les retards.
 */
public class DashboardController {

    // Labels des statistiques
    @FXML private Label totalLivresLabel;
    @FXML private Label totalAdherentsLabel;
    @FXML private Label empruntsEnCoursLabel;
    @FXML private Label retardsLabel;
    @FXML private Label empruntsMoisLabel;

    // Tableau des emprunts récents du mois
    @FXML private TableView<Emprunt> empruntsRecentTable;
    @FXML private TableColumn<Emprunt, String> colRecentLivre;
    @FXML private TableColumn<Emprunt, String> colRecentAdherent;
    @FXML private TableColumn<Emprunt, String> colRecentDate;
    @FXML private TableColumn<Emprunt, String> colRecentRetour;
    @FXML private TableColumn<Emprunt, String> colRecentStatut;

    // Tableau des retards
    @FXML private TableView<Emprunt> retardsTable;
    @FXML private TableColumn<Emprunt, String> colRetardLivre;
    @FXML private TableColumn<Emprunt, String> colRetardAdherent;
    @FXML private TableColumn<Emprunt, String> colRetardDateEmprunt;
    @FXML private TableColumn<Emprunt, String> colRetardDateRetour;
    @FXML private TableColumn<Emprunt, String> colRetardJours;
    @FXML private TableColumn<Emprunt, String> colRetardPenalite;

    /** Format de date pour l'affichage */
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Services métier */
    private final LivreService livreService = new LivreService();
    private final AdherentService adherentService = new AdherentService();
    private final EmpruntService empruntService = new EmpruntService();

    /**
     * Initialisation du tableau de bord.
     * Charge les statistiques et configure les tableaux.
     */
    @FXML
    public void initialize() {
        configurerColonnesEmpruntsRecents();
        configurerColonnesRetards();
        chargerStatistiques();
        chargerEmpruntsRecents();
        chargerRetards();
    }

    /**
     * Configure les colonnes du tableau des emprunts récents.
     */
    private void configurerColonnesEmpruntsRecents() {
        colRecentLivre.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getLivreTitre()));
        colRecentAdherent.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getAdherentNom()));
        colRecentDate.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDateEmprunt().format(DATE_FORMAT)));
        colRecentRetour.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDateRetourPrevue().format(DATE_FORMAT)));
        colRecentStatut.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getStatut()));
    }

    /**
     * Configure les colonnes du tableau des retards.
     */
    private void configurerColonnesRetards() {
        colRetardLivre.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getLivreTitre()));
        colRetardAdherent.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getAdherentNom()));
        colRetardDateEmprunt.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDateEmprunt().format(DATE_FORMAT)));
        colRetardDateRetour.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDateRetourPrevue().format(DATE_FORMAT)));
        colRetardJours.setCellValueFactory(cell ->
                new SimpleStringProperty(String.valueOf(cell.getValue().getJoursRetard()) + " jours"));
        colRetardPenalite.setCellValueFactory(cell -> {
            cell.getValue().calculerPenalite();
            return new SimpleStringProperty(String.format("%.0f FCFA", cell.getValue().getPenalite()));
        });
    }

    /**
     * Charge les statistiques globales dans les cartes.
     */
    private void chargerStatistiques() {
        try {
            long totalLivres = livreService.compterTotal();
            long totalAdherents = adherentService.compterTotal();
            long empruntsEnCours = empruntService.compterEnCours();
            long retards = empruntService.compterRetards();
            long empruntsMois = empruntService.compterEmpruntsDuMois();

            totalLivresLabel.setText(String.valueOf(totalLivres));
            totalAdherentsLabel.setText(String.valueOf(totalAdherents));
            empruntsEnCoursLabel.setText(String.valueOf(empruntsEnCours));
            retardsLabel.setText(String.valueOf(retards));
            empruntsMoisLabel.setText(empruntsMois + " emprunt(s)");
        } catch (Exception e) {
            System.err.println("[DashboardController] Erreur lors du chargement des statistiques : " + e.getMessage());
        }
    }

    /**
     * Charge les emprunts du mois en cours dans le tableau.
     */
    private void chargerEmpruntsRecents() {
        try {
            List<Emprunt> emprunts = empruntService.listerEmpruntsDuMois();
            empruntsRecentTable.setItems(FXCollections.observableArrayList(emprunts));
        } catch (Exception e) {
            System.err.println("[DashboardController] Erreur emprunts récents : " + e.getMessage());
        }
    }

    /**
     * Charge la liste des emprunts en retard dans le tableau.
     */
    private void chargerRetards() {
        try {
            List<Emprunt> retards = empruntService.listerRetards();
            retardsTable.setItems(FXCollections.observableArrayList(retards));
        } catch (Exception e) {
            System.err.println("[DashboardController] Erreur retards : " + e.getMessage());
        }
    }
}
