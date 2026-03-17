package org.example.snbiblio.dao;

import org.example.snbiblio.model.Categorie;
import org.example.snbiblio.model.Livre;
import org.example.snbiblio.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

import java.util.List;

/**
 * DAO spécifique pour la gestion des livres.
 * Fournit des méthodes de recherche par titre, auteur, ISBN et catégorie.
 */
public class LivreDao extends GenericDao<Livre> {

    public LivreDao() {
        super(Livre.class);
    }

    /**
     * Recherche un livre par son ISBN.
     *
     * @param isbn le numéro ISBN
     * @return le livre trouvé, ou null si non trouvé
     */
    public Livre findByIsbn(String isbn) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            TypedQuery<Livre> query = em.createQuery(
                    "SELECT l FROM Livre l WHERE l.isbn = :isbn", Livre.class);
            query.setParameter("isbn", isbn);
            return query.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    /**
     * Recherche des livres par titre (recherche partielle, insensible à la casse).
     *
     * @param titre le titre recherché
     * @return liste des livres correspondants
     */
    public List<Livre> findByTitre(String titre) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            TypedQuery<Livre> query = em.createQuery(
                    "SELECT l FROM Livre l WHERE LOWER(l.titre) LIKE :titre", Livre.class);
            query.setParameter("titre", "%" + titre.toLowerCase() + "%");
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Recherche des livres par auteur (recherche partielle, insensible à la casse).
     *
     * @param auteur l'auteur recherché
     * @return liste des livres correspondants
     */
    public List<Livre> findByAuteur(String auteur) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            TypedQuery<Livre> query = em.createQuery(
                    "SELECT l FROM Livre l WHERE LOWER(l.auteur) LIKE :auteur", Livre.class);
            query.setParameter("auteur", "%" + auteur.toLowerCase() + "%");
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Recherche des livres par catégorie.
     *
     * @param categorie la catégorie
     * @return liste des livres de cette catégorie
     */
    public List<Livre> findByCategorie(Categorie categorie) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            TypedQuery<Livre> query = em.createQuery(
                    "SELECT l FROM Livre l WHERE l.categorie = :categorie", Livre.class);
            query.setParameter("categorie", categorie);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Recherche globale de livres par titre, auteur ou ISBN.
     *
     * @param terme le terme de recherche
     * @return liste des livres correspondants
     */
    public List<Livre> rechercher(String terme) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            TypedQuery<Livre> query = em.createQuery(
                    "SELECT l FROM Livre l WHERE LOWER(l.titre) LIKE :terme "
                            + "OR LOWER(l.auteur) LIKE :terme "
                            + "OR LOWER(l.isbn) LIKE :terme", Livre.class);
            query.setParameter("terme", "%" + terme.toLowerCase() + "%");
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Recherche globale avec filtre par catégorie.
     *
     * @param terme     le terme de recherche
     * @param categorie la catégorie de filtre (peut être null)
     * @return liste des livres correspondants
     */
    public List<Livre> rechercher(String terme, Categorie categorie) {
        if (categorie == null) {
            return rechercher(terme);
        }
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            TypedQuery<Livre> query = em.createQuery(
                    "SELECT l FROM Livre l WHERE l.categorie = :categorie AND "
                            + "(LOWER(l.titre) LIKE :terme "
                            + "OR LOWER(l.auteur) LIKE :terme "
                            + "OR LOWER(l.isbn) LIKE :terme)", Livre.class);
            query.setParameter("terme", "%" + terme.toLowerCase() + "%");
            query.setParameter("categorie", categorie);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Retourne la liste des livres disponibles.
     */
    public List<Livre> findDisponibles() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            TypedQuery<Livre> query = em.createQuery(
                    "SELECT l FROM Livre l WHERE l.disponible = true", Livre.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Compte le nombre total de livres.
     */
    public long countLivres() {
        return count();
    }
}
