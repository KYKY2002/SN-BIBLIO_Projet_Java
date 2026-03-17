package org.example.snbiblio.controller;

import org.example.snbiblio.model.Utilisateur;
import org.example.snbiblio.service.AuthService;
import org.example.snbiblio.util.AlertUtil;
import org.example.snbiblio.util.SessionManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Contrôleur principal de l'application.
 * Gère la sidebar de navigation, le chargement dynamique des vues
 * et la déconnexion.
 */
public class MainController {

    @FXML private VBox sidebarContainer;
    @FXML private Label userInitialLabel;
    @FXML private Label userNameLabel;
    @FXML private Label userRoleLabel;
    @FXML private Label pageTitleLabel;
    @FXML private Label dateLabel;
    @FXML private StackPane contentArea;

    // Boutons de navigation
    @FXML private Button btnDashboard;
    @FXML private Button btnLivres;
    @FXML private Button btnAdherents;
    @FXML private Button btnEmprunts;
    @FXML private Button btnUtilisateurs;
    @FXML private Button btnLogout;
    @FXML private Label adminSectionLabel;

    /** Service d'authentification pour la déconnexion */
    private final AuthService authService = new AuthService();

    /** Bouton actuellement actif dans la sidebar */
    private Button boutonActif;

    /**
     * Initialisation du contrôleur.
     * Configure l'interface en fonction du profil de l'utilisateur connecté.
     */
    @FXML
    public void initialize() {
        // Récupérer l'utilisateur connecté
        Utilisateur utilisateur = SessionManager.getInstance().getUtilisateurConnecte();

        if (utilisateur != null) {
            // Afficher les informations de l'utilisateur dans la sidebar
            userNameLabel.setText(utilisateur.getNomComplet());
            userRoleLabel.setText(utilisateur.getProfil().getLibelle());
            userInitialLabel.setText(utilisateur.getPrenom().substring(0, 1).toUpperCase());

            // Masquer le module utilisateurs pour les bibliothécaires
            if (!SessionManager.getInstance().isAdmin()) {
                btnUtilisateurs.setVisible(false);
                btnUtilisateurs.setManaged(false);
                adminSectionLabel.setVisible(false);
                adminSectionLabel.setManaged(false);
            }
        }

        // Afficher la date du jour
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy", Locale.FRENCH);
        dateLabel.setText(LocalDate.now().format(formatter));

        // Charger le tableau de bord par défaut et activer le bouton
        boutonActif = btnDashboard;
        btnDashboard.getStyleClass().add("active");
        chargerVue("/org/example/snbiblio/fxml/dashboard.fxml", "Tableau de bord");
    }

    /**
     * Gère la navigation entre les modules via les boutons de la sidebar.
     */
    @FXML
    private void handleNavigation(ActionEvent event) {
        Button boutonClique = (Button) event.getSource();

        // Déterminer quelle vue charger
        String fxmlPath;
        String titre;

        if (boutonClique == btnDashboard) {
            fxmlPath = "/org/example/snbiblio/fxml/dashboard.fxml";
            titre = "Tableau de bord";
        } else if (boutonClique == btnLivres) {
            fxmlPath = "/org/example/snbiblio/fxml/livres.fxml";
            titre = "Gestion des Livres";
        } else if (boutonClique == btnAdherents) {
            fxmlPath = "/org/example/snbiblio/fxml/adherents.fxml";
            titre = "Gestion des Adhérents";
        } else if (boutonClique == btnEmprunts) {
            fxmlPath = "/org/example/snbiblio/fxml/emprunts.fxml";
            titre = "Gestion des Emprunts";
        } else if (boutonClique == btnUtilisateurs) {
            fxmlPath = "/org/example/snbiblio/fxml/utilisateurs.fxml";
            titre = "Gestion des Utilisateurs";
        } else {
            return;
        }

        // Mettre à jour le style du bouton actif
        if (boutonActif != null) {
            boutonActif.getStyleClass().remove("active");
        }
        boutonClique.getStyleClass().add("active");
        boutonActif = boutonClique;

        // Charger la vue correspondante
        chargerVue(fxmlPath, titre);
    }

    /**
     * Charge une vue FXML dans la zone de contenu centrale.
     *
     * @param fxmlPath le chemin vers le fichier FXML
     * @param titre    le titre à afficher dans l'en-tête
     */
    private void chargerVue(String fxmlPath, String titre) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node vue = loader.load();
            contentArea.getChildren().clear();
            contentArea.getChildren().add(vue);
            pageTitleLabel.setText(titre);
        } catch (IOException e) {
            System.err.println("[MainController] Erreur lors du chargement de : " + fxmlPath);
            e.printStackTrace();
            AlertUtil.erreur("Erreur de navigation",
                    "Impossible de charger la page : " + titre);
        }
    }

    /**
     * Gère la déconnexion de l'utilisateur.
     * Ferme la session et retourne à l'écran de connexion.
     */
    @FXML
    private void handleLogout(ActionEvent event) {
        boolean confirme = AlertUtil.confirmer("Déconnexion",
                "Êtes-vous sûr de vouloir vous déconnecter ?");

        if (confirme) {
            // Fermer la session
            authService.deconnecter();

            try {
                // Recharger la page de connexion
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/snbiblio/fxml/login.fxml"));
                Parent root = loader.load();

                Scene scene = new Scene(root);
//                scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

                Stage loginStage = new Stage();
                loginStage.setTitle("SN-BIBLIO — Connexion");
                loginStage.setScene(scene);
                loginStage.setResizable(false);

                // Fermer la fenêtre principale
                Stage mainStage = (Stage) btnLogout.getScene().getWindow();
                mainStage.close();

                loginStage.show();
            } catch (IOException e) {
                System.err.println("[MainController] Erreur lors de la déconnexion : " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}
