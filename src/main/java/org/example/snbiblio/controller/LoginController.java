package org.example.snbiblio.controller;

import javafx.scene.image.Image;
import org.example.snbiblio.model.Utilisateur;
import org.example.snbiblio.service.AuthService;
import org.example.snbiblio.util.AlertUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Contrôleur de la page de connexion.
 * Gère l'authentification des utilisateurs et la navigation vers l'écran principal.
 */
public class LoginController {

    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;

    /** Service d'authentification */
    private final AuthService authService = new AuthService();

    /**
     * Initialisation du contrôleur.
     * Configure la touche Entrée pour soumettre le formulaire.
     */
    @FXML
    public void initialize() {
        // Permettre la connexion avec la touche Entrée
        passwordField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                handleLogin(null);
            }
        });
        loginField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                passwordField.requestFocus();
            }
        });

        // Masquer le message d'erreur au démarrage
        errorLabel.setText("");
    }

    /**
     * Gère la tentative de connexion.
     * Vérifie les identifiants et redirige vers l'écran principal en cas de succès.
     */
    @FXML
    private void handleLogin(ActionEvent event) {
        String login = loginField.getText().trim();
        String motDePasse = passwordField.getText();

        // Validation des champs
        if (login.isEmpty() || motDePasse.isEmpty()) {
            afficherErreur("Veuillez remplir tous les champs.");
            return;
        }

        try {
            // Tentative d'authentification
            Utilisateur utilisateur = authService.authentifier(login, motDePasse);

            if (utilisateur == null) {
                afficherErreur("Identifiant ou mot de passe incorrect.");
                passwordField.clear();
                return;
            }

            // Vérifier si c'est la première connexion (changement de mot de passe)
            if (utilisateur.isPremierLogin()) {
                demanderChangementMotDePasse();
            }

            // Ouvrir la fenêtre principale
            ouvrirFenetrePrincipale();

        } catch (Exception e) {
            afficherErreur("Erreur de connexion : " + e.getMessage());
            System.err.println("[LoginController] Erreur : " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Demande à l'utilisateur de changer son mot de passe lors de la première connexion.
     */
    private void demanderChangementMotDePasse() {
        javafx.scene.control.TextInputDialog dialog = new javafx.scene.control.TextInputDialog();
        try {
            dialog.getDialogPane().getStylesheets().add(
                    getClass().getResource("/org/example/snbiblio/css/style.css").toExternalForm());
        } catch (Exception ignored) {
        }
        dialog.setTitle("Changement de mot de passe");
        dialog.setHeaderText("Première connexion détectée");
        dialog.setContentText("Nouveau mot de passe :");

        dialog.showAndWait().ifPresent(nouveauMdp -> {
            if (nouveauMdp.length() < 6) {
                AlertUtil.avertissement("Mot de passe trop court",
                        "Le mot de passe doit contenir au moins 6 caractères.");
                return;
            }
            String ancienMdp = passwordField.getText();
            if (authService.changerMotDePasse(ancienMdp, nouveauMdp)) {
                AlertUtil.succes("Mot de passe modifié",
                        "Votre mot de passe a été modifié avec succès.");
            } else {
                AlertUtil.erreur("Erreur", "Impossible de modifier le mot de passe.");
            }
        });
    }

    /**
     * Ouvre la fenêtre principale de l'application et ferme la fenêtre de connexion.
     */
    private void ouvrirFenetrePrincipale() throws IOException {
        // Charger la vue principale
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/snbiblio/fxml/main.fxml"));
        Parent root = loader.load();

        // Créer la scène avec le CSS
        Scene scene = new Scene(root);
//        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

        // Configurer la nouvelle fenêtre
        Stage mainStage = new Stage();
        Image icon = new Image(getClass().getResourceAsStream("/org/example/snbiblio/Book_icon.png"));
        mainStage.getIcons().add(icon);
        mainStage.setTitle("SN-BIBLIO — Bibliothèque Municipale de Dakar");
        mainStage.setScene(scene);
        mainStage.setMinWidth(1100);
        mainStage.setMinHeight(700);
        mainStage.setMaximized(true);

        // Fermer la fenêtre de connexion
        Stage loginStage = (Stage) loginButton.getScene().getWindow();
        loginStage.close();

        // Afficher la fenêtre principale
        mainStage.show();
    }

    /**
     * Affiche un message d'erreur sous le formulaire.
     */
    private void afficherErreur(String message) {
        errorLabel.setText(message);
    }
}
