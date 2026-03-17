package org.example.snbiblio.dao;

import org.example.snbiblio.model.Profil;
import org.example.snbiblio.model.Utilisateur;
import org.example.snbiblio.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

import java.util.List;

/**
 * DAO spécifique pour la gestion des utilisateurs.
 * Fournit des méthodes de recherche par login, profil, etc.
 */
public class UtilisateurDao extends GenericDao<Utilisateur> {

    public UtilisateurDao() {
        super(Utilisateur.class);
    }

    /**
     * Recherche un utilisateur par son login.
     *
     * @param login le login à rechercher
     * @return l'utilisateur trouvé, ou null si non trouvé
     */
    public Utilisateur findByLogin(String login) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            TypedQuery<Utilisateur> query = em.createQuery(
                    "SELECT u FROM Utilisateur u WHERE u.login = :login", Utilisateur.class);
            query.setParameter("login", login);
            return query.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    /**
     * Recherche les utilisateurs par profil.
     *
     * @param profil le profil recherché (ADMIN ou BIBLIOTHECAIRE)
     * @return liste des utilisateurs ayant ce profil
     */
    public List<Utilisateur> findByProfil(Profil profil) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            TypedQuery<Utilisateur> query = em.createQuery(
                    "SELECT u FROM Utilisateur u WHERE u.profil = :profil", Utilisateur.class);
            query.setParameter("profil", profil);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Recherche des utilisateurs par nom ou prénom (recherche partielle).
     *
     * @param terme le terme de recherche
     * @return liste des utilisateurs correspondants
     */
    public List<Utilisateur> rechercher(String terme) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            TypedQuery<Utilisateur> query = em.createQuery(
                    "SELECT u FROM Utilisateur u WHERE LOWER(u.nom) LIKE :terme "
                            + "OR LOWER(u.prenom) LIKE :terme "
                            + "OR LOWER(u.login) LIKE :terme "
                            + "OR LOWER(u.email) LIKE :terme", Utilisateur.class);
            query.setParameter("terme", "%" + terme.toLowerCase() + "%");
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Retourne le nombre d'utilisateurs actifs.
     */
    public long countActifs() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT COUNT(u) FROM Utilisateur u WHERE u.actif = true", Long.class)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }
}
