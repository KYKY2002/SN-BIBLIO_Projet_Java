package org.example.snbiblio.model;


import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant une catégorie de livres.
 * Permet de classer les livres par genre ou thématique.
 */
@Entity
@Table(name = "categories")
public class Categorie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nom de la catégorie (ex: Roman, Science, Histoire...) */
    @Column(nullable = false, unique = true, length = 100)
    private String libelle;

    /** Description détaillée de la catégorie */
    @Column(length = 500)
    private String description;

    /** Liste des livres appartenant à cette catégorie */
    @OneToMany(mappedBy = "categorie", fetch = FetchType.LAZY)
    private List<Livre> livres = new ArrayList<>();

    // ===================== Constructeurs =====================

    public Categorie() {
    }

    public Categorie(String libelle, String description) {
        this.libelle = libelle;
        this.description = description;
    }

    // ===================== Getters & Setters =====================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Livre> getLivres() {
        return livres;
    }

    public void setLivres(List<Livre> livres) {
        this.livres = livres;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
