package org.example.snbiblio.util;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.stage.StageStyle;

import java.util.Optional;

/**
 * Classe utilitaire pour l'affichage de boîtes de dialogue.
 * Fournit des méthodes simplifiées pour les messages d'information,
 * d'erreur, d'avertissement et de confirmation.
 */
public class AlertUtil {

    private static final String APP_CSS = "/org/example/snbiblio/css/style.css";

    private static void appliquerStyle(Alert alert) {
        try {
            alert.getDialogPane().getStylesheets().add(
                    AlertUtil.class.getResource(APP_CSS).toExternalForm());
        } catch (Exception ignored) {
        }
    }

    /**
     * Affiche un message d'information.
     *
     * @param titre   le titre de la boîte de dialogue
     * @param message le message à afficher
     */
    public static void info(String titre, String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        appliquerStyle(alert);
        alert.setTitle("Information");
        alert.setHeaderText(titre);
        alert.setContentText(message);
        alert.initStyle(StageStyle.UTILITY);
        alert.showAndWait();
    }

    /**
     * Affiche un message d'erreur.
     *
     * @param titre   le titre de la boîte de dialogue
     * @param message le message d'erreur à afficher
     */
    public static void erreur(String titre, String message) {
        Alert alert = new Alert(AlertType.ERROR);
        appliquerStyle(alert);
        alert.setTitle("Erreur");
        alert.setHeaderText(titre);
        alert.setContentText(message);
        alert.initStyle(StageStyle.UTILITY);
        alert.showAndWait();
    }

    /**
     * Affiche un message d'avertissement.
     *
     * @param titre   le titre de la boîte de dialogue
     * @param message le message d'avertissement à afficher
     */
    public static void avertissement(String titre, String message) {
        Alert alert = new Alert(AlertType.WARNING);
        appliquerStyle(alert);
        alert.setTitle("Avertissement");
        alert.setHeaderText(titre);
        alert.setContentText(message);
        alert.initStyle(StageStyle.UTILITY);
        alert.showAndWait();
    }

    /**
     * Affiche une boîte de dialogue de confirmation.
     *
     * @param titre   le titre de la boîte de dialogue
     * @param message le message de confirmation
     * @return true si l'utilisateur confirme, false sinon
     */
    public static boolean confirmer(String titre, String message) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        appliquerStyle(alert);
        alert.setTitle("Confirmation");
        alert.setHeaderText(titre);
        alert.setContentText(message);
        alert.initStyle(StageStyle.UTILITY);

        // Boutons personnalisés en français
        ButtonType btnOui = new ButtonType("Oui", ButtonBar.ButtonData.YES);
        ButtonType btnNon = new ButtonType("Non", ButtonBar.ButtonData.NO);
        alert.getButtonTypes().setAll(btnOui, btnNon);

        Optional<ButtonType> resultat = alert.showAndWait();
        return resultat.isPresent() && resultat.get() == btnOui;
    }

    /**
     * Affiche un message de succès.
     *
     * @param titre   le titre de la boîte de dialogue
     * @param message le message de succès
     */
    public static void succes(String titre, String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        appliquerStyle(alert);
        alert.setTitle("Succès");
        alert.setHeaderText(titre);
        alert.setContentText(message);
        alert.initStyle(StageStyle.UTILITY);
        alert.showAndWait();
    }
}
