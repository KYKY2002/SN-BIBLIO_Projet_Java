package org.example.snbiblio.model;


import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Entité représentant un utilisateur du système (Administrateur ou Bibliothécaire).
 * Gère l'authentification et les droits d'accès à l'application.
 */
@Entity
@Table(name = "utilisateurs")
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Identifiant de connexion unique */
    @Column(unique = true, nullable = false, length = 50)
    private String login;

    /** Mot de passe hashé avec BCrypt */
    @Column(name = "mot_de_passe", nullable = false, length = 255)
    private String motDePasse;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 100)
    private String prenom;

    @Column(length = 150)
    private String email;

    /** Profil de l'utilisateur : ADMIN ou BIBLIOTHECAIRE */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Profil profil;

    /** Indique si le compte est actif */
    @Column(nullable = false)
    private boolean actif = true;

    /** Date de création du compte */
    @Column(name = "date_creation")
    private LocalDateTime dateCreation;

    /** Date et heure de la dernière connexion */
    @Column(name = "derniere_connexion")
    private LocalDateTime derniereConnexion;

    /** Indique si c'est la première connexion (changement de mot de passe requis) */
    @Column(name = "premier_login")
    private boolean premierLogin = true;

    // ===================== Constructeurs =====================

    public Utilisateur() {
        this.dateCreation = LocalDateTime.now();
    }

    public Utilisateur(String login, String motDePasse, String nom, String prenom, String email, Profil profil) {
        this();
        this.login = login;
        this.motDePasse = motDePasse;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.profil = profil;
    }

    // ===================== Getters & Setters =====================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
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

    public Profil getProfil() {
        return profil;
    }

    public void setProfil(Profil profil) {
        this.profil = profil;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDerniereConnexion() {
        return derniereConnexion;
    }

    public void setDerniereConnexion(LocalDateTime derniereConnexion) {
        this.derniereConnexion = derniereConnexion;
    }

    public boolean isPremierLogin() {
        return premierLogin;
    }

    public void setPremierLogin(boolean premierLogin) {
        this.premierLogin = premierLogin;
    }

    /** Retourne le nom complet de l'utilisateur */
    public String getNomComplet() {
        return prenom + " " + nom;
    }

    @Override
    public String toString() {
        return getNomComplet() + " (" + profil.getLibelle() + ")";
    }
}
