package org.example.snbiblio.model;

/**
 * Énumération des profils utilisateur de l'application.
 * Définit les deux rôles possibles : Administrateur et Bibliothécaire.
 */
public enum Profil {

    /** Administrateur - Accès complet à toutes les fonctionnalités */
    ADMIN("Administrateur"),

    /** Bibliothécaire - Accès limité (consultation livres, gestion adhérents/emprunts) */
    BIBLIOTHECAIRE("Bibliothécaire");

    /** Libellé affiché dans l'interface */
    private final String libelle;

    Profil(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
