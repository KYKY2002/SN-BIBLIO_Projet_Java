package org.example.snbiblio.model;


import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Entité représentant un emprunt de livre par un adhérent.
 * Gère les dates d'emprunt, de retour et les pénalités de retard.
 */
@Entity
@Table(name = "emprunts")
public class Emprunt {

    /** Montant de la pénalité par jour de retard (en FCFA) */
    public static final double PENALITE_PAR_JOUR = 200.0;

    /** Durée par défaut d'un emprunt en jours */
    public static final int DUREE_EMPRUNT_JOURS = 14;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Livre emprunté */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "livre_id", nullable = false)
    private Livre livre;

    /** Adhérent qui emprunte le livre */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "adherent_id", nullable = false)
    private Adherent adherent;

    /** Utilisateur (bibliothécaire/admin) qui a enregistré l'emprunt */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    /** Date à laquelle l'emprunt a été effectué */
    @Column(name = "date_emprunt", nullable = false)
    private LocalDate dateEmprunt;

    /** Date prévue pour le retour du livre */
    @Column(name = "date_retour_prevue", nullable = false)
    private LocalDate dateRetourPrevue;

    /** Date effective du retour (null si le livre n'est pas encore rendu) */
    @Column(name = "date_retour_effective")
    private LocalDate dateRetourEffective;

    /** Montant de la pénalité de retard en FCFA */
    @Column(nullable = false)
    private double penalite = 0.0;

    // ===================== Constructeurs =====================

    public Emprunt() {
    }

    /**
     * Crée un nouvel emprunt avec les dates calculées automatiquement.
     * La date de retour prévue est fixée à 14 jours après l'emprunt.
     */
    public Emprunt(Livre livre, Adherent adherent, Utilisateur utilisateur) {
        this.livre = livre;
        this.adherent = adherent;
        this.utilisateur = utilisateur;
        this.dateEmprunt = LocalDate.now();
        this.dateRetourPrevue = this.dateEmprunt.plusDays(DUREE_EMPRUNT_JOURS);
    }

    // ===================== Méthodes métier =====================

    /**
     * Vérifie si l'emprunt est en retard.
     * Un emprunt est en retard si la date de retour prévue est dépassée
     * et que le livre n'a pas encore été rendu.
     */
    public boolean isEnRetard() {
        if (dateRetourEffective != null) {
            // Le livre a été rendu : vérifier s'il était en retard
            return dateRetourEffective.isAfter(dateRetourPrevue);
        }
        // Le livre n'est pas encore rendu : vérifier si la date est dépassée
        return LocalDate.now().isAfter(dateRetourPrevue);
    }

    /**
     * Vérifie si l'emprunt est encore en cours (livre non rendu).
     */
    public boolean isEnCours() {
        return dateRetourEffective == null;
    }

    /**
     * Calcule le nombre de jours de retard.
     * Retourne 0 si l'emprunt n'est pas en retard.
     */
    public long getJoursRetard() {
        LocalDate dateReference = dateRetourEffective != null ? dateRetourEffective : LocalDate.now();
        long jours = ChronoUnit.DAYS.between(dateRetourPrevue, dateReference);
        return Math.max(0, jours);
    }

    /**
     * Calcule automatiquement la pénalité de retard.
     * Pénalité = nombre de jours de retard × tarif journalier.
     */
    public double calculerPenalite() {
        long joursRetard = getJoursRetard();
        this.penalite = joursRetard * PENALITE_PAR_JOUR;
        return this.penalite;
    }

    /**
     * Retourne le statut de l'emprunt sous forme de texte.
     */
    public String getStatut() {
        if (dateRetourEffective != null) {
            return "Rendu";
        } else if (isEnRetard()) {
            return "En retard (" + getJoursRetard() + " jours)";
        } else {
            return "En cours";
        }
    }

    // ===================== Getters & Setters =====================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Livre getLivre() {
        return livre;
    }

    public void setLivre(Livre livre) {
        this.livre = livre;
    }

    public Adherent getAdherent() {
        return adherent;
    }

    public void setAdherent(Adherent adherent) {
        this.adherent = adherent;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

    public LocalDate getDateEmprunt() {
        return dateEmprunt;
    }

    public void setDateEmprunt(LocalDate dateEmprunt) {
        this.dateEmprunt = dateEmprunt;
    }

    public LocalDate getDateRetourPrevue() {
        return dateRetourPrevue;
    }

    public void setDateRetourPrevue(LocalDate dateRetourPrevue) {
        this.dateRetourPrevue = dateRetourPrevue;
    }

    public LocalDate getDateRetourEffective() {
        return dateRetourEffective;
    }

    public void setDateRetourEffective(LocalDate dateRetourEffective) {
        this.dateRetourEffective = dateRetourEffective;
    }

    public double getPenalite() {
        return penalite;
    }

    public void setPenalite(double penalite) {
        this.penalite = penalite;
    }

    /** Retourne le titre du livre emprunté */
    public String getLivreTitre() {
        return livre != null ? livre.getTitre() : "";
    }

    /** Retourne le nom complet de l'adhérent */
    public String getAdherentNom() {
        return adherent != null ? adherent.getNomComplet() : "";
    }

    @Override
    public String toString() {
        return "Emprunt #" + id + " - " + getLivreTitre() + " par " + getAdherentNom();
    }
}
