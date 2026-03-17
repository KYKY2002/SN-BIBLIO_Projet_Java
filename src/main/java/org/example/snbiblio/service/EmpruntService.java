package org.example.snbiblio.service;

import org.example.snbiblio.dao.EmpruntDao;
import org.example.snbiblio.dao.LivreDao;
import org.example.snbiblio.model.Adherent;
import org.example.snbiblio.model.Emprunt;
import org.example.snbiblio.model.Livre;
import org.example.snbiblio.model.Utilisateur;
import org.example.snbiblio.util.SessionManager;

import java.time.LocalDate;
import java.util.List;

/**
 * Service de gestion des emprunts.
 * Gère l'enregistrement des emprunts, les retours, les retards et les pénalités.
 */
public class EmpruntService {

    private final EmpruntDao empruntDao;
    private final LivreDao livreDao;

    public EmpruntService() {
        this.empruntDao = new EmpruntDao();
        this.livreDao = new LivreDao();
    }

    /**
     * Enregistre un nouvel emprunt après vérification de la disponibilité.
     *
     * @param livre    le livre à emprunter
     * @param adherent l'adhérent qui emprunte
     * @return l'emprunt créé
     * @throws IllegalStateException si le livre n'est pas disponible ou l'adhérent est inactif
     */
    public Emprunt enregistrerEmprunt(Livre livre, Adherent adherent) {
        // Vérification que l'adhérent est actif
        if (!adherent.isActif()) {
            throw new IllegalStateException("L'adhérent " + adherent.getNomComplet()
                    + " est suspendu et ne peut pas emprunter.");
        }

        // Vérification de la disponibilité du livre
        long empruntsEnCours = empruntDao.countEmpruntsEnCoursPourLivre(livre);
        if (empruntsEnCours >= livre.getNombreExemplaires()) {
            throw new IllegalStateException("Le livre '" + livre.getTitre()
                    + "' n'a plus d'exemplaires disponibles.");
        }

        // Récupération de l'utilisateur connecté (bibliothécaire/admin)
        Utilisateur utilisateur = SessionManager.getInstance().getUtilisateurConnecte();
        if (utilisateur == null) {
            throw new IllegalStateException("Aucun utilisateur connecté.");
        }

        // Création de l'emprunt
        Emprunt emprunt = new Emprunt(livre, adherent, utilisateur);
        empruntDao.save(emprunt);

        // Mise à jour de la disponibilité du livre
        mettreAJourDisponibiliteLivre(livre);

        System.out.println("[EmpruntService] Emprunt enregistré : " + livre.getTitre()
                + " par " + adherent.getNomComplet());
        return emprunt;
    }

    /**
     * Enregistre le retour d'un livre emprunté.
     * Calcule automatiquement les pénalités de retard.
     *
     * @param emprunt l'emprunt à retourner
     * @return l'emprunt mis à jour avec la date de retour et les pénalités
     */
    public Emprunt enregistrerRetour(Emprunt emprunt) {
        if (emprunt.getDateRetourEffective() != null) {
            throw new IllegalStateException("Ce livre a déjà été rendu.");
        }

        // Enregistrement de la date de retour
        emprunt.setDateRetourEffective(LocalDate.now());

        // Calcul automatique de la pénalité
        emprunt.calculerPenalite();

        empruntDao.update(emprunt);

        // Mise à jour de la disponibilité du livre
        mettreAJourDisponibiliteLivre(emprunt.getLivre());

        System.out.println("[EmpruntService] Retour enregistré : " + emprunt.getLivreTitre()
                + " - Pénalité : " + emprunt.getPenalite() + " FCFA");
        return emprunt;
    }

    /**
     * Met à jour le statut de disponibilité d'un livre.
     */
    private void mettreAJourDisponibiliteLivre(Livre livre) {
        long empruntsEnCours = empruntDao.countEmpruntsEnCoursPourLivre(livre);
        boolean disponible = (livre.getNombreExemplaires() - empruntsEnCours) > 0;
        livre.setDisponible(disponible);
        livreDao.update(livre);
    }

    /**
     * Retourne la liste de tous les emprunts.
     */
    public List<Emprunt> listerTous() {
        return empruntDao.findAll();
    }

    /**
     * Retourne la liste des emprunts en cours (non rendus).
     */
    public List<Emprunt> listerEnCours() {
        return empruntDao.findEnCours();
    }

    /**
     * Retourne la liste des emprunts en retard.
     */
    public List<Emprunt> listerRetards() {
        return empruntDao.findRetards();
    }

    /**
     * Retourne les emprunts du mois en cours.
     */
    public List<Emprunt> listerEmpruntsDuMois() {
        return empruntDao.findEmpruntsDuMois();
    }

    /**
     * Retourne les emprunts d'un adhérent spécifique.
     */
    public List<Emprunt> listerParAdherent(Adherent adherent) {
        return empruntDao.findByAdherent(adherent);
    }

    /**
     * Recherche des emprunts par terme (nom adhérent ou titre livre).
     *
     * @param terme le terme de recherche
     * @return liste des emprunts correspondants
     */
    public List<Emprunt> rechercher(String terme) {
        if (terme == null || terme.trim().isEmpty()) {
            return listerTous();
        }
        return empruntDao.rechercher(terme.trim());
    }

    /**
     * Compte le nombre d'emprunts en cours.
     */
    public long compterEnCours() {
        return empruntDao.countEnCours();
    }

    /**
     * Compte le nombre d'emprunts en retard.
     */
    public long compterRetards() {
        return empruntDao.countRetards();
    }

    /**
     * Compte le nombre d'emprunts du mois.
     */
    public long compterEmpruntsDuMois() {
        return empruntDao.countEmpruntsDuMois();
    }
}
