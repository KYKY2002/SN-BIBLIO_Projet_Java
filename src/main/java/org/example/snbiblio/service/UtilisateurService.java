package org.example.snbiblio.service;

import org.example.snbiblio.dao.UtilisateurDao;
import org.example.snbiblio.model.Profil;
import org.example.snbiblio.model.Utilisateur;
import org.example.snbiblio.util.PasswordUtil;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service de gestion des utilisateurs.
 * Fournit les opérations CRUD et la gestion des comptes (activation, réinitialisation).
 */
public class UtilisateurService {

    private final UtilisateurDao utilisateurDao;

    public UtilisateurService() {
        this.utilisateurDao = new UtilisateurDao();
    }

    /**
     * Crée un nouvel utilisateur avec un mot de passe hashé.
     *
     * @param login      identifiant de connexion
     * @param motDePasse mot de passe en clair (sera hashé)
     * @param nom        nom de famille
     * @param prenom     prénom
     * @param email      adresse email
     * @param profil     profil (ADMIN ou BIBLIOTHECAIRE)
     * @return l'utilisateur créé
     * @throws IllegalArgumentException si le login existe déjà
     */
    public Utilisateur creer(String login, String motDePasse, String nom,
                             String prenom, String email, Profil profil) {
        // Vérification de l'unicité du login
        if (utilisateurDao.findByLogin(login) != null) {
            throw new IllegalArgumentException("Le login '" + login + "' est déjà utilisé.");
        }

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setLogin(login);
        utilisateur.setMotDePasse(PasswordUtil.hasher(motDePasse));
        utilisateur.setNom(nom);
        utilisateur.setPrenom(prenom);
        utilisateur.setEmail(email);
        utilisateur.setProfil(profil);
        utilisateur.setActif(true);
        utilisateur.setPremierLogin(true);
        utilisateur.setDateCreation(LocalDateTime.now());

        utilisateurDao.save(utilisateur);
        System.out.println("[UtilisateurService] Utilisateur créé : " + utilisateur.getLogin());
        return utilisateur;
    }

    /**
     * Met à jour les informations d'un utilisateur existant.
     * Le mot de passe n'est pas modifié par cette méthode.
     *
     * @param utilisateur l'utilisateur à mettre à jour
     * @return l'utilisateur mis à jour
     */
    public Utilisateur modifier(Utilisateur utilisateur) {
        Utilisateur updated = utilisateurDao.update(utilisateur);
        System.out.println("[UtilisateurService] Utilisateur modifié : " + utilisateur.getLogin());
        return updated;
    }

    /**
     * Supprime un utilisateur.
     *
     * @param utilisateur l'utilisateur à supprimer
     */
    public void supprimer(Utilisateur utilisateur) {
        utilisateurDao.delete(utilisateur);
        System.out.println("[UtilisateurService] Utilisateur supprimé : " + utilisateur.getLogin());
    }

    /**
     * Réinitialise le mot de passe d'un utilisateur.
     * Le nouveau mot de passe par défaut est "password123".
     *
     * @param utilisateur l'utilisateur dont on réinitialise le mot de passe
     */
    public void reinitialiserMotDePasse(Utilisateur utilisateur) {
        String motDePasseParDefaut = "password123";
        utilisateur.setMotDePasse(PasswordUtil.hasher(motDePasseParDefaut));
        utilisateur.setPremierLogin(true);
        utilisateurDao.update(utilisateur);
        System.out.println("[UtilisateurService] Mot de passe réinitialisé pour : " + utilisateur.getLogin());
    }

    /**
     * Active ou désactive un compte utilisateur.
     *
     * @param utilisateur l'utilisateur concerné
     * @param actif       true pour activer, false pour désactiver
     */
    public void toggleActif(Utilisateur utilisateur, boolean actif) {
        utilisateur.setActif(actif);
        utilisateurDao.update(utilisateur);
        String etat = actif ? "activé" : "désactivé";
        System.out.println("[UtilisateurService] Compte " + etat + " : " + utilisateur.getLogin());
    }

    /**
     * Retourne la liste de tous les utilisateurs.
     */
    public List<Utilisateur> listerTous() {
        return utilisateurDao.findAll();
    }

    /**
     * Recherche des utilisateurs par terme.
     *
     * @param terme le terme de recherche
     * @return liste des utilisateurs correspondants
     */
    public List<Utilisateur> rechercher(String terme) {
        if (terme == null || terme.trim().isEmpty()) {
            return listerTous();
        }
        return utilisateurDao.rechercher(terme.trim());
    }

    /**
     * Recherche un utilisateur par son identifiant.
     */
    public Utilisateur trouverParId(Long id) {
        return utilisateurDao.findById(id);
    }

    /**
     * Recherche un utilisateur par son login.
     */
    public Utilisateur trouverParLogin(String login) {
        return utilisateurDao.findByLogin(login);
    }
}
