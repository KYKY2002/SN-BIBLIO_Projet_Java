package org.example.snbiblio.dao;

import org.example.snbiblio.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

/**
 * DAO générique fournissant les opérations CRUD de base.
 * Toutes les classes DAO spécifiques héritent de cette classe.
 *
 * @param <T> le type d'entité géré par ce DAO
 */
public class GenericDao<T> {

    /** Classe de l'entité gérée */
    private final Class<T> entityClass;

    public GenericDao(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    /**
     * Persiste une nouvelle entité en base de données.
     *
     * @param entity l'entité à sauvegarder
     */
    public void save(T entity) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(entity);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Met à jour une entité existante en base de données.
     *
     * @param entity l'entité à mettre à jour
     * @return l'entité mise à jour (entité managée)
     */
    public T update(T entity) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            T merged = em.merge(entity);
            em.getTransaction().commit();
            return merged;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Supprime une entité de la base de données.
     *
     * @param entity l'entité à supprimer
     */
    public void delete(T entity) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            T managed = em.merge(entity);
            em.remove(managed);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Recherche une entité par son identifiant.
     *
     * @param id l'identifiant de l'entité
     * @return l'entité trouvée, ou null si non trouvée
     */
    public T findById(Long id) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            return em.find(entityClass, id);
        } finally {
            em.close();
        }
    }

    /**
     * Retourne la liste de toutes les entités de ce type.
     *
     * @return liste de toutes les entités
     */
    public List<T> findAll() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            String jpql = "SELECT e FROM " + entityClass.getSimpleName() + " e";
            TypedQuery<T> query = em.createQuery(jpql, entityClass);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Compte le nombre total d'entités de ce type.
     *
     * @return le nombre d'entités
     */
    public long count() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            String jpql = "SELECT COUNT(e) FROM " + entityClass.getSimpleName() + " e";
            return em.createQuery(jpql, Long.class).getSingleResult();
        } finally {
            em.close();
        }
    }

    /**
     * Retourne la classe de l'entité gérée.
     */
    protected Class<T> getEntityClass() {
        return entityClass;
    }
}
