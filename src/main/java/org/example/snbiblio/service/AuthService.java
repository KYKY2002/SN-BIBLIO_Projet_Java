package org.example.snbiblio.service;

import org.example.snbiblio.dao.UtilisateurDao;
import org.example.snbiblio.model.Profil;
import org.example.snbiblio.model.Utilisateur;
import org.example.snbiblio.util.PasswordUtil;
import org.example.snbiblio.util.SessionManager;

import java.time.LocalDateTime;

/**
 * Service d'authentification.
 * Gère la connexion, la déconnexion et la création du compte admin par défaut.
 */
public class AuthService {

    private final UtilisateurDao utilisateurDao;

    public AuthService() {
        this.utilisateurDao = new UtilisateurDao();
    }

    /**
     * Authentifie un utilisateur avec son login et mot de passe.
     *
     * @param login      le login de l'utilisateur
     * @param motDePasse le mot de passe en clair
     * @return l'utilisateur authentifié, ou null si échec
     */
    public Utilisateur authentifier(String login, String motDePasse) {
        // Recherche de l'utilisateur par login
        Utilisateur utilisateur = utilisateurDao.findByLogin(login);

        if (utilisateur == null) {
            System.out.println("[Auth] Utilisateur non trouvé : " + login);
            return null;
        }

        // Vérification que le compte est actif
        if (!utilisateur.isActif()) {
            System.out.println("[Auth] Compte désactivé : " + login);
            return null;
        }

        // Vérification du mot de passe
        if (!PasswordUtil.verifier(motDePasse, utilisateur.getMotDePasse())) {
            System.out.println("[Auth] Mot de passe incorrect pour : " + login);
            return null;
        }

        // Mise à jour de la date de dernière connexion
        utilisateur.setDerniereConnexion(LocalDateTime.now());
        utilisateurDao.update(utilisateur);

        // Ouverture de la session
        SessionManager.getInstance().ouvrirSession(utilisateur);
        System.out.println("[Auth] Connexion réussie : " + utilisateur.getNomComplet());

        return utilisateur;
    }

    /**
     * Déconnecte l'utilisateur en cours.
     */
    public void deconnecter() {
        SessionManager.getInstance().fermerSession();
    }

    /**
     * Change le mot de passe de l'utilisateur connecté.
     *
     * @param ancienMotDePasse l'ancien mot de passe
     * @param nouveauMotDePasse le nouveau mot de passe
     * @return true si le changement a réussi
     */
    public boolean changerMotDePasse(String ancienMotDePasse, String nouveauMotDePasse) {
        Utilisateur utilisateur = SessionManager.getInstance().getUtilisateurConnecte();
        if (utilisateur == null) {
            return false;
        }

        // Vérification de l'ancien mot de passe
        if (!PasswordUtil.verifier(ancienMotDePasse, utilisateur.getMotDePasse())) {
            return false;
        }

        // Hashage et mise à jour du nouveau mot de passe
        utilisateur.setMotDePasse(PasswordUtil.hasher(nouveauMotDePasse));
        utilisateur.setPremierLogin(false);
        utilisateurDao.update(utilisateur);

        System.out.println("[Auth] Mot de passe modifié pour : " + utilisateur.getLogin());
        return true;
    }

    /**
     * Initialise le compte administrateur par défaut si aucun admin n'existe.
     * Login: admin / Mot de passe: admin123
     */
    public void initialiserCompteAdmin() {
        Utilisateur admin = utilisateurDao.findByLogin("admin");
        if (admin == null) {
            admin = new Utilisateur();
            admin.setLogin("admin");
            admin.setMotDePasse(PasswordUtil.hasher("admin123"));
            admin.setNom("Administrateur");
            admin.setPrenom("Super");
            admin.setEmail("admin@biblio-dakar.sn");
            admin.setProfil(Profil.ADMIN);
            admin.setActif(true);
            admin.setPremierLogin(true);
            admin.setDateCreation(LocalDateTime.now());

            utilisateurDao.save(admin);
            System.out.println("[Auth] Compte administrateur par défaut créé (login: admin / mdp: admin123)");
        } else {
            System.out.println("[Auth] Compte administrateur déjà existant.");
        }
    }
}
