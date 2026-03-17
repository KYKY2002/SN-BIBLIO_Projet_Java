package org.example.snbiblio.service;

import org.example.snbiblio.dao.CategorieDao;
import org.example.snbiblio.dao.EmpruntDao;
import org.example.snbiblio.dao.LivreDao;
import org.example.snbiblio.model.Categorie;
import org.example.snbiblio.model.Livre;

import java.util.List;

/**
 * Service de gestion des livres.
 * Fournit les opérations CRUD, la recherche et la gestion de disponibilité.
 */
public class LivreService {

    private final LivreDao livreDao;
    private final CategorieDao categorieDao;
    private final EmpruntDao empruntDao;

    public LivreService() {
        this.livreDao = new LivreDao();
        this.categorieDao = new CategorieDao();
        this.empruntDao = new EmpruntDao();
    }

    /**
     * Ajoute un nouveau livre dans la bibliothèque.
     *
     * @param isbn              numéro ISBN unique
     * @param titre             titre du livre
     * @param auteur            auteur du livre
     * @param categorie         catégorie du livre
     * @param anneePublication  année de publication
     * @param nombreExemplaires nombre d'exemplaires
     * @return le livre créé
     * @throws IllegalArgumentException si l'ISBN existe déjà
     */
    public Livre ajouter(String isbn, String titre, String auteur, Categorie categorie,
                         int anneePublication, int nombreExemplaires) {
        // Vérification de l'unicité de l'ISBN
        if (livreDao.findByIsbn(isbn) != null) {
            throw new IllegalArgumentException("Un livre avec l'ISBN '" + isbn + "' existe déjà.");
        }

        Livre livre = new Livre(isbn, titre, auteur, categorie, anneePublication, nombreExemplaires);
        livreDao.save(livre);
        System.out.println("[LivreService] Livre ajouté : " + titre);
        return livre;
    }

    /**
     * Met à jour les informations d'un livre existant.
     *
     * @param livre le livre à mettre à jour
     * @return le livre mis à jour
     */
    public Livre modifier(Livre livre) {
        // Recalculer la disponibilité
        mettreAJourDisponibilite(livre);
        Livre updated = livreDao.update(livre);
        System.out.println("[LivreService] Livre modifié : " + livre.getTitre());
        return updated;
    }

    /**
     * Supprime un livre de la bibliothèque.
     *
     * @param livre le livre à supprimer
     * @throws IllegalStateException si le livre a des emprunts en cours
     */
    public void supprimer(Livre livre) {
        // Vérifier qu'il n'y a pas d'emprunts en cours
        long empruntsEnCours = empruntDao.countEmpruntsEnCoursPourLivre(livre);
        if (empruntsEnCours > 0) {
            throw new IllegalStateException(
                    "Impossible de supprimer ce livre : " + empruntsEnCours + " emprunt(s) en cours.");
        }

        livreDao.delete(livre);
        System.out.println("[LivreService] Livre supprimé : " + livre.getTitre());
    }

    /**
     * Met à jour le statut de disponibilité d'un livre
     * en fonction du nombre d'emprunts en cours.
     *
     * @param livre le livre à vérifier
     */
    public void mettreAJourDisponibilite(Livre livre) {
        long empruntsEnCours = empruntDao.countEmpruntsEnCoursPourLivre(livre);
        boolean estDisponible = (livre.getNombreExemplaires() - empruntsEnCours) > 0;
        livre.setDisponible(estDisponible);
    }

    /**
     * Retourne le nombre d'exemplaires actuellement disponibles pour un livre.
     *
     * @param livre le livre concerné
     * @return nombre d'exemplaires disponibles
     */
    public int getExemplairesDisponibles(Livre livre) {
        long empruntsEnCours = empruntDao.countEmpruntsEnCoursPourLivre(livre);
        return (int) Math.max(0, livre.getNombreExemplaires() - empruntsEnCours);
    }

    /**
     * Retourne la liste de tous les livres.
     */
    public List<Livre> listerTous() {
        return livreDao.findAll();
    }

    /**
     * Recherche des livres par terme (titre, auteur ou ISBN).
     *
     * @param terme le terme de recherche
     * @return liste des livres correspondants
     */
    public List<Livre> rechercher(String terme) {
        if (terme == null || terme.trim().isEmpty()) {
            return listerTous();
        }
        return livreDao.rechercher(terme.trim());
    }

    /**
     * Recherche des livres avec filtre par catégorie.
     *
     * @param terme     le terme de recherche
     * @param categorie la catégorie (peut être null pour toutes)
     * @return liste des livres correspondants
     */
    public List<Livre> rechercher(String terme, Categorie categorie) {
        if (terme == null || terme.trim().isEmpty()) {
            if (categorie == null) {
                return listerTous();
            }
            return livreDao.findByCategorie(categorie);
        }
        return livreDao.rechercher(terme.trim(), categorie);
    }

    /**
     * Retourne la liste des livres disponibles pour emprunt.
     */
    public List<Livre> listerDisponibles() {
        return livreDao.findDisponibles();
    }

    /**
     * Recherche un livre par son identifiant.
     */
    public Livre trouverParId(Long id) {
        return livreDao.findById(id);
    }

    /**
     * Compte le nombre total de livres.
     */
    public long compterTotal() {
        return livreDao.countLivres();
    }

    // ===================== Gestion des catégories =====================

    /**
     * Retourne la liste de toutes les catégories.
     */
    public List<Categorie> listerCategories() {
        return categorieDao.findAll();
    }

    /**
     * Ajoute une nouvelle catégorie.
     *
     * @param libelle     le nom de la catégorie
     * @param description la description
     * @return la catégorie créée
     */
    public Categorie ajouterCategorie(String libelle, String description) {
        if (categorieDao.findByLibelle(libelle) != null) {
            throw new IllegalArgumentException("La catégorie '" + libelle + "' existe déjà.");
        }
        Categorie categorie = new Categorie(libelle, description);
        categorieDao.save(categorie);
        System.out.println("[LivreService] Catégorie ajoutée : " + libelle);
        return categorie;
    }

    /**
     * Modifie une catégorie existante.
     */
    public Categorie modifierCategorie(Categorie categorie) {
        return categorieDao.update(categorie);
    }

    /**
     * Supprime une catégorie.
     */
    public void supprimerCategorie(Categorie categorie) {
        categorieDao.delete(categorie);
    }
}
