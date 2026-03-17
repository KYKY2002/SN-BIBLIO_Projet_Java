package org.example.snbiblio.dao;

import org.example.snbiblio.model.Adherent;
import org.example.snbiblio.model.Emprunt;
import org.example.snbiblio.model.Livre;
import org.example.snbiblio.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.util.List;

/**
 * DAO spécifique pour la gestion des emprunts.
 * Fournit des méthodes pour rechercher les emprunts en cours,
 * les retards, et les emprunts par adhérent ou livre.
 */
public class EmpruntDao extends GenericDao<Emprunt> {

    public EmpruntDao() {
        super(Emprunt.class);
    }

    /**
     * Retourne la liste des emprunts en cours (non rendus).
     */
    public List<Emprunt> findEnCours() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            TypedQuery<Emprunt> query = em.createQuery(
                    "SELECT e FROM Emprunt e WHERE e.dateRetourEffective IS NULL "
                            + "ORDER BY e.dateEmprunt DESC", Emprunt.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Retourne la liste des emprunts en retard (date retour prévue dépassée et non rendus).
     */
    public List<Emprunt> findRetards() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            TypedQuery<Emprunt> query = em.createQuery(
                    "SELECT e FROM Emprunt e WHERE e.dateRetourEffective IS NULL "
                            + "AND e.dateRetourPrevue < :today "
                            + "ORDER BY e.dateRetourPrevue ASC", Emprunt.class);
            query.setParameter("today", LocalDate.now());
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Retourne les emprunts d'un adhérent spécifique.
     *
     * @param adherent l'adhérent concerné
     * @return liste des emprunts de l'adhérent
     */
    public List<Emprunt> findByAdherent(Adherent adherent) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            TypedQuery<Emprunt> query = em.createQuery(
                    "SELECT e FROM Emprunt e WHERE e.adherent = :adherent "
                            + "ORDER BY e.dateEmprunt DESC", Emprunt.class);
            query.setParameter("adherent", adherent);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Retourne les emprunts en cours d'un adhérent.
     */
    public List<Emprunt> findEnCoursByAdherent(Adherent adherent) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            TypedQuery<Emprunt> query = em.createQuery(
                    "SELECT e FROM Emprunt e WHERE e.adherent = :adherent "
                            + "AND e.dateRetourEffective IS NULL "
                            + "ORDER BY e.dateEmprunt DESC", Emprunt.class);
            query.setParameter("adherent", adherent);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Retourne les emprunts d'un livre spécifique.
     *
     * @param livre le livre concerné
     * @return liste des emprunts du livre
     */
    public List<Emprunt> findByLivre(Livre livre) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            TypedQuery<Emprunt> query = em.createQuery(
                    "SELECT e FROM Emprunt e WHERE e.livre = :livre "
                            + "ORDER BY e.dateEmprunt DESC", Emprunt.class);
            query.setParameter("livre", livre);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Compte le nombre d'emprunts en cours (non rendus) pour un livre donné.
     *
     * @param livre le livre concerné
     * @return nombre d'exemplaires actuellement empruntés
     */
    public long countEmpruntsEnCoursPourLivre(Livre livre) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT COUNT(e) FROM Emprunt e WHERE e.livre = :livre "
                            + "AND e.dateRetourEffective IS NULL", Long.class)
                    .setParameter("livre", livre)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    /**
     * Retourne les emprunts du mois en cours.
     */
    public List<Emprunt> findEmpruntsDuMois() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            LocalDate debutMois = LocalDate.now().withDayOfMonth(1);
            LocalDate finMois = debutMois.plusMonths(1).minusDays(1);
            TypedQuery<Emprunt> query = em.createQuery(
                    "SELECT e FROM Emprunt e WHERE e.dateEmprunt BETWEEN :debut AND :fin "
                            + "ORDER BY e.dateEmprunt DESC", Emprunt.class);
            query.setParameter("debut", debutMois);
            query.setParameter("fin", finMois);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Compte le nombre d'emprunts en cours.
     */
    public long countEnCours() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT COUNT(e) FROM Emprunt e WHERE e.dateRetourEffective IS NULL", Long.class)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    /**
     * Compte le nombre d'emprunts en retard.
     */
    public long countRetards() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT COUNT(e) FROM Emprunt e WHERE e.dateRetourEffective IS NULL "
                            + "AND e.dateRetourPrevue < :today", Long.class)
                    .setParameter("today", LocalDate.now())
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    /**
     * Compte le nombre d'emprunts du mois en cours.
     */
    public long countEmpruntsDuMois() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            LocalDate debutMois = LocalDate.now().withDayOfMonth(1);
            LocalDate finMois = debutMois.plusMonths(1).minusDays(1);
            return em.createQuery(
                    "SELECT COUNT(e) FROM Emprunt e WHERE e.dateEmprunt BETWEEN :debut AND :fin",
                    Long.class)
                    .setParameter("debut", debutMois)
                    .setParameter("fin", finMois)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    /**
     * Recherche globale d'emprunts par nom d'adhérent ou titre de livre.
     *
     * @param terme le terme de recherche
     * @return liste des emprunts correspondants
     */
    public List<Emprunt> rechercher(String terme) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            TypedQuery<Emprunt> query = em.createQuery(
                    "SELECT e FROM Emprunt e WHERE LOWER(e.livre.titre) LIKE :terme "
                            + "OR LOWER(e.adherent.nom) LIKE :terme "
                            + "OR LOWER(e.adherent.prenom) LIKE :terme "
                            + "OR LOWER(e.adherent.matricule) LIKE :terme "
                            + "ORDER BY e.dateEmprunt DESC", Emprunt.class);
            query.setParameter("terme", "%" + terme.toLowerCase() + "%");
            return query.getResultList();
        } finally {
            em.close();
        }
    }
}
