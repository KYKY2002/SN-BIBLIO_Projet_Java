package org.example.snbiblio.dao;

import org.example.snbiblio.model.Categorie;
import org.example.snbiblio.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

import java.util.List;

/**
 * DAO spécifique pour la gestion des catégories de livres.
 */
public class CategorieDao extends GenericDao<Categorie> {

    public CategorieDao() {
        super(Categorie.class);
    }

    /**
     * Recherche une catégorie par son libellé exact.
     *
     * @param libelle le libellé recherché
     * @return la catégorie trouvée, ou null si non trouvée
     */
    public Categorie findByLibelle(String libelle) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            TypedQuery<Categorie> query = em.createQuery(
                    "SELECT c FROM Categorie c WHERE c.libelle = :libelle", Categorie.class);
            query.setParameter("libelle", libelle);
            return query.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    /**
     * Recherche des catégories par terme (recherche partielle).
     *
     * @param terme le terme de recherche
     * @return liste des catégories correspondantes
     */
    public List<Categorie> rechercher(String terme) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            TypedQuery<Categorie> query = em.createQuery(
                    "SELECT c FROM Categorie c WHERE LOWER(c.libelle) LIKE :terme "
                            + "OR LOWER(c.description) LIKE :terme", Categorie.class);
            query.setParameter("terme", "%" + terme.toLowerCase() + "%");
            return query.getResultList();
        } finally {
            em.close();
        }
    }
}
