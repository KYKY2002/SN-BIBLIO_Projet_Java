package org.example.snbiblio.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Classe utilitaire pour la gestion de la connexion JPA/Hibernate.
 * Fournit un EntityManagerFactory singleton et des méthodes
 * pour créer des EntityManager.
 */
public class HibernateUtil {

    /** Nom de l'unité de persistance définie dans persistence.xml */
    private static final String PERSISTENCE_UNIT = "biblio-pu";

    /** Instance unique de l'EntityManagerFactory */
    private static EntityManagerFactory entityManagerFactory;
    
    /** Exception capturée lors de l'initialisation (si échec) */
    private static Exception initializationException;

    // Bloc d'initialisation statique
    static {
        try {
            entityManagerFactory = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT);
            System.out.println("[HibernateUtil] Connexion à la base de données établie avec succès.");
        } catch (Exception e) {
            System.err.println("[HibernateUtil] Erreur lors de l'initialisation de la connexion : " + e.getMessage());
            e.printStackTrace();
            // Stocker l'exception pour l'afficher plus tard dans l'interface
            initializationException = e;
        }
    }

    /**
     * Retourne l'EntityManagerFactory singleton.
     */
    public static EntityManagerFactory getEntityManagerFactory() {
        if (entityManagerFactory == null && initializationException != null) {
            throw new IllegalStateException("Erreur de connexion à MySQL : " + getRootCause(initializationException));
        }
        return entityManagerFactory;
    }

    /**
     * Crée et retourne un nouvel EntityManager.
     * L'appelant est responsable de fermer l'EntityManager après utilisation.
     */
    public static EntityManager getEntityManager() {
        if (entityManagerFactory == null) {
            if (initializationException != null) {
                throw new IllegalStateException("Erreur de connexion à MySQL : " + getRootCause(initializationException));
            }
            throw new IllegalStateException("La connexion à la base de données n'est pas initialisée. "
                    + "Vérifiez la configuration dans persistence.xml.");
        }
        return entityManagerFactory.createEntityManager();
    }
    
    /**
     * Récupère la cause racine d'une exception pour afficher le vrai message d'erreur.
     */
    private static String getRootCause(Exception e) {
        Throwable cause = e;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        return cause.getMessage();
    }

    /**
     * Ferme l'EntityManagerFactory.
     * À appeler lors de la fermeture de l'application.
     */
    public static void shutdown() {
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
            System.out.println("[HibernateUtil] Connexion à la base de données fermée.");
        }
    }
}
