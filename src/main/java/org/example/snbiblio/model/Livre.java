package org.example.snbiblio.model;

import jakarta.persistence.*;


/**
 * Entité représentant un livre dans la bibliothèque.
 * Contient les informations bibliographiques et la disponibilité.
 */
@Entity
@Table(name = "livres")
public class Livre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Numéro ISBN unique du livre */
    @Column(unique = true, nullable = false, length = 20)
    private String isbn;

    /** Titre du livre */
    @Column(nullable = false, length = 200)
    private String titre;

    /** Auteur du livre */
    @Column(nullable = false, length = 150)
    private String auteur;

    /** Catégorie à laquelle appartient le livre */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categorie_id")
    private Categorie categorie;

    /** Année de publication */
    @Column(name = "annee_publication")
    private int anneePublication;

    /** Nombre total d'exemplaires disponibles dans la bibliothèque */
    @Column(name = "nombre_exemplaires")
    private int nombreExemplaires;

    /** Indique si au moins un exemplaire est disponible pour emprunt */
    @Column(nullable = false)
    private boolean disponible = true;

    // ===================== Constructeurs =====================

    public Livre() {
    }

    public Livre(String isbn, String titre, String auteur, Categorie categorie,
                 int anneePublication, int nombreExemplaires) {
        this.isbn = isbn;
        this.titre = titre;
        this.auteur = auteur;
        this.categorie = categorie;
        this.anneePublication = anneePublication;
        this.nombreExemplaires = nombreExemplaires;
        this.disponible = nombreExemplaires > 0;
    }

    // ===================== Getters & Setters =====================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getAuteur() {
        return auteur;
    }

    public void setAuteur(String auteur) {
        this.auteur = auteur;
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public void setCategorie(Categorie categorie) {
        this.categorie = categorie;
    }

    public int getAnneePublication() {
        return anneePublication;
    }

    public void setAnneePublication(int anneePublication) {
        this.anneePublication = anneePublication;
    }

    public int getNombreExemplaires() {
        return nombreExemplaires;
    }

    public void setNombreExemplaires(int nombreExemplaires) {
        this.nombreExemplaires = nombreExemplaires;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    /** Retourne le nom de la catégorie ou "Non classé" */
    public String getCategorieNom() {
        return categorie != null ? categorie.getLibelle() : "Non classé";
    }

    @Override
    public String toString() {
        return titre + " - " + auteur;
    }
}
