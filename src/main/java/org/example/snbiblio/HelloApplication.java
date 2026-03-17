package org.example.snbiblio;

import javafx.scene.image.Image;
import org.example.snbiblio.service.AuthService;
import org.example.snbiblio.util.HibernateUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Classe principale de l'application SN-BIBLIO.
 * Initialise la connexion à la base de données, crée le compte admin
 * par défaut si nécessaire, et lance l'interface de connexion.
 */
public class HelloApplication extends Application {

    /**
     * Point d'entrée de l'application JavaFX.
     * Charge la vue de connexion et l'affiche.
     */
    @Override
    public void start(Stage primaryStage) {
        try {
            // Initialiser la base de données et le compte admin par défaut
            initialiserApplication();

            // Charger la vue de connexion
            FXMLLoader loader = new FXMLLoader(getClass().getResource("fxml/login.fxml"));
            Parent root = loader.load();

            // Créer la scène et appliquer le CSS
            Scene scene = new Scene(root);
//            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

            Image icon = new Image(getClass().getResourceAsStream("Book_icon.png"));
            primaryStage.getIcons().add(icon);

            // Configurer la fenêtre de connexion
            primaryStage.setTitle("SN-BIBLIO — Connexion");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.setWidth(900);
            primaryStage.setHeight(600);

            // Centrer la fenêtre sur l'écran
            primaryStage.centerOnScreen();

            primaryStage.show();
            System.out.println("[App] Application SN-BIBLIO démarrée avec succès.");

        } catch (Exception e) {
            System.err.println("[App] Erreur fatale lors du démarrage : " + e.getMessage());
            e.printStackTrace();

            // Afficher une alerte d'erreur basique
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle("Erreur de démarrage");
            alert.setHeaderText("Impossible de démarrer l'application");
            alert.setContentText("Vérifiez que MySQL est démarré et que la base de données "
                    + "'sn_biblio' existe.\n\nDétail : " + e.getMessage());
            alert.showAndWait();

            System.exit(1);
        }
    }

    /**
     * Initialise l'application : connexion à la BDD et création du compte admin.
     */
    private void initialiserApplication() {
        System.out.println("=================================================");
        System.out.println("  SN-BIBLIO — Bibliothèque Municipale de Dakar  ");
        System.out.println("  Version 1.0.0                                 ");
        System.out.println("=================================================");

        // Forcer l'initialisation de la connexion Hibernate
        HibernateUtil.getEntityManagerFactory();

        // Créer le compte administrateur par défaut si absent
        AuthService authService = new AuthService();
        authService.initialiserCompteAdmin();
    }

    /**
     * Appelé à la fermeture de l'application.
     * Ferme proprement la connexion à la base de données.
     */
    @Override
    public void stop() {
        System.out.println("[App] Fermeture de l'application...");
        HibernateUtil.shutdown();
    }

    /**
     * Méthode main pour lancer l'application.
     */
    public static void main(String[] args) {
        launch(args);
    }
}
