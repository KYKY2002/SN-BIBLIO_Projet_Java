package org.example.snbiblio.dao;

import org.example.snbiblio.model.Adherent;
import org.example.snbiblio.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

import java.util.List;

/**
 * DAO spécifique pour la gestion des adhérents.
 * Fournit des méthodes de recherche par matricule, nom, etc.
 */
public class AdherentDao extends GenericDao<Adherent> {

    public AdherentDao() {
        super(Adherent.class);
    }

    /**
     * Recherche un adhérent par son matricule.
     *
     * @param matricule le matricule unique de l'adhérent
     * @return l'adhérent trouvé, ou null si non trouvé
     */
    public Adherent findByMatricule(String matricule) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            TypedQuery<Adherent> query = em.createQuery(
                    "SELECT a FROM Adherent a WHERE a.matricule = :matricule", Adherent.class);
            query.setParameter("matricule", matricule);
            return query.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    /**
     * Recherche globale d'adhérents par nom, prénom, matricule ou email.
     *
     * @param terme le terme de recherche
     * @return liste des adhérents correspondants
     */
    public List<Adherent> rechercher(String terme) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            TypedQuery<Adherent> query = em.createQuery(
                    "SELECT a FROM Adherent a WHERE LOWER(a.nom) LIKE :terme "
                            + "OR LOWER(a.prenom) LIKE :terme "
                            + "OR LOWER(a.matricule) LIKE :terme "
                            + "OR LOWER(a.email) LIKE :terme "
                            + "OR LOWER(a.telephone) LIKE :terme", Adherent.class);
            query.setParameter("terme", "%" + terme.toLowerCase() + "%");
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Retourne la liste des adhérents actifs.
     */
    public List<Adherent> findActifs() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            TypedQuery<Adherent> query = em.createQuery(
                    "SELECT a FROM Adherent a WHERE a.actif = true", Adherent.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Compte le nombre total d'adhérents.
     */
    public long countAdherents() {
        return count();
    }

    /**
     * Génère un nouveau matricule unique pour un adhérent.
     * Format : ADH-XXXXX (numéro séquentiel).
     */
    public String genererMatricule() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            Long maxId = em.createQuery(
                    "SELECT COALESCE(MAX(a.id), 0) FROM Adherent a", Long.class)
                    .getSingleResult();
            return String.format("ADH-%05d", maxId + 1);
        } finally {
            em.close();
        }
    }
}
