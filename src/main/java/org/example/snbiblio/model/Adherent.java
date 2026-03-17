package org.example.snbiblio.model;

import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * Entité représentant un adhérent de la bibliothèque.
 * Un adhérent peut emprunter des livres après inscription.
 */
@Entity
@Table(name = "adherents")
public class Adherent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Matricule unique de l'adhérent (généré automatiquement) */
    @Column(unique = true, nullable = false, length = 20)
    private String matricule;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 100)
    private String prenom;

    @Column(length = 150)
    private String email;

    @Column(length = 20)
    private String telephone;

    @Column(length = 300)
    private String adresse;

    /** Date d'inscription à la bibliothèque */
    @Column(name = "date_inscription")
    private LocalDate dateInscription;

    /** Indique si l'adhérent est actif (non suspendu) */
    @Column(nullable = false)
    private boolean actif = true;

    // ===================== Constructeurs =====================

    public Adherent() {
        this.dateInscription = LocalDate.now();
    }

    public Adherent(String matricule, String nom, String prenom, String email,
                    String telephone, String adresse) {
        this();
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.telephone = telephone;
        this.adresse = adresse;
    }

    // ===================== Getters & Setters =====================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public LocalDate getDateInscription() {
        return dateInscription;
    }

    public void setDateInscription(LocalDate dateInscription) {
        this.dateInscription = dateInscription;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    /** Retourne le nom complet de l'adhérent */
    public String getNomComplet() {
        return prenom + " " + nom;
    }

    @Override
    public String toString() {
        return matricule + " - " + getNomComplet();
    }
}
