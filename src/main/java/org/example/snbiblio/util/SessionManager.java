package org.example.snbiblio.util;

import org.example.snbiblio.model.Profil;
import org.example.snbiblio.model.Utilisateur;

/**
 * Gestionnaire de session utilisateur (Singleton).
 * Stocke les informations de l'utilisateur connecté
 * et permet de vérifier ses droits d'accès.
 */
public class SessionManager {

    /** Instance unique du gestionnaire de session */
    private static SessionManager instance;

    /** Utilisateur actuellement connecté */
    private Utilisateur utilisateurConnecte;

    private SessionManager() {
    }

    /**
     * Retourne l'instance unique du SessionManager.
     */
    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    /**
     * Ouvre une session pour l'utilisateur spécifié.
     *
     * @param utilisateur l'utilisateur qui se connecte
     */
    public void ouvrirSession(Utilisateur utilisateur) {
        this.utilisateurConnecte = utilisateur;
        System.out.println("[Session] Connexion de : " + utilisateur.getNomComplet()
                + " (" + utilisateur.getProfil().getLibelle() + ")");
    }

    /**
     * Ferme la session en cours et déconnecte l'utilisateur.
     */
    public void fermerSession() {
        if (utilisateurConnecte != null) {
            System.out.println("[Session] Déconnexion de : " + utilisateurConnecte.getNomComplet());
        }
        this.utilisateurConnecte = null;
    }

    /**
     * Retourne l'utilisateur actuellement connecté.
     *
     * @return l'utilisateur connecté, ou null si aucune session active
     */
    public Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    /**
     * Vérifie si une session est active.
     */
    public boolean isConnecte() {
        return utilisateurConnecte != null;
    }

    /**
     * Vérifie si l'utilisateur connecté est un administrateur.
     */
    public boolean isAdmin() {
        return utilisateurConnecte != null && utilisateurConnecte.getProfil() == Profil.ADMIN;
    }

    /**
     * Vérifie si l'utilisateur connecté est un bibliothécaire.
     */
    public boolean isBibliothecaire() {
        return utilisateurConnecte != null && utilisateurConnecte.getProfil() == Profil.BIBLIOTHECAIRE;
    }
}
