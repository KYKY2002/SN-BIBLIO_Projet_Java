package org.example.snbiblio.service;

import org.example.snbiblio.dao.AdherentDao;
import org.example.snbiblio.dao.EmpruntDao;
import org.example.snbiblio.model.Adherent;
import org.example.snbiblio.model.Emprunt;

import java.time.LocalDate;
import java.util.List;

/**
 * Service de gestion des adhérents de la bibliothèque.
 * Fournit les opérations CRUD, la recherche et la gestion des suspensions.
 */
public class AdherentService {

    private final AdherentDao adherentDao;
    private final EmpruntDao empruntDao;

    public AdherentService() {
        this.adherentDao = new AdherentDao();
        this.empruntDao = new EmpruntDao();
    }

    /**
     * Inscrit un nouvel adhérent à la bibliothèque.
     * Le matricule est généré automatiquement.
     *
     * @param nom       nom de famille
     * @param prenom    prénom
     * @param email     adresse email
     * @param telephone numéro de téléphone
     * @param adresse   adresse postale
     * @return l'adhérent inscrit
     */
    public Adherent inscrire(String nom, String prenom, String email,
                             String telephone, String adresse) {
        // Génération automatique du matricule
        String matricule = adherentDao.genererMatricule();

        Adherent adherent = new Adherent();
        adherent.setMatricule(matricule);
        adherent.setNom(nom);
        adherent.setPrenom(prenom);
        adherent.setEmail(email);
        adherent.setTelephone(telephone);
        adherent.setAdresse(adresse);
        adherent.setDateInscription(LocalDate.now());
        adherent.setActif(true);

        adherentDao.save(adherent);
        System.out.println("[AdherentService] Adhérent inscrit : " + adherent.getNomComplet()
                + " (Matricule: " + matricule + ")");
        return adherent;
    }

    /**
     * Met à jour les informations d'un adhérent existant.
     *
     * @param adherent l'adhérent à mettre à jour
     * @return l'adhérent mis à jour
     */
    public Adherent modifier(Adherent adherent) {
        Adherent updated = adherentDao.update(adherent);
        System.out.println("[AdherentService] Adhérent modifié : " + adherent.getNomComplet());
        return updated;
    }

    /**
     * Supprime un adhérent de la bibliothèque.
     *
     * @param adherent l'adhérent à supprimer
     * @throws IllegalStateException si l'adhérent a des emprunts en cours
     */
    public void supprimer(Adherent adherent) {
        // Vérifier qu'il n'y a pas d'emprunts en cours
        List<Emprunt> empruntsEnCours = empruntDao.findEnCoursByAdherent(adherent);
        if (!empruntsEnCours.isEmpty()) {
            throw new IllegalStateException(
                    "Impossible de supprimer cet adhérent : " + empruntsEnCours.size()
                            + " emprunt(s) en cours.");
        }

        adherentDao.delete(adherent);
        System.out.println("[AdherentService] Adhérent supprimé : " + adherent.getNomComplet());
    }

    /**
     * Suspend ou réactive un adhérent.
     *
     * @param adherent l'adhérent concerné
     * @param actif    true pour activer, false pour suspendre
     */
    public void toggleActif(Adherent adherent, boolean actif) {
        adherent.setActif(actif);
        adherentDao.update(adherent);
        String etat = actif ? "réactivé" : "suspendu";
        System.out.println("[AdherentService] Adhérent " + etat + " : " + adherent.getNomComplet());
    }

    /**
     * Retourne la liste de tous les adhérents.
     */
    public List<Adherent> listerTous() {
        return adherentDao.findAll();
    }

    /**
     * Retourne la liste des adhérents actifs.
     */
    public List<Adherent> listerActifs() {
        return adherentDao.findActifs();
    }

    /**
     * Recherche des adhérents par terme.
     *
     * @param terme le terme de recherche
     * @return liste des adhérents correspondants
     */
    public List<Adherent> rechercher(String terme) {
        if (terme == null || terme.trim().isEmpty()) {
            return listerTous();
        }
        return adherentDao.rechercher(terme.trim());
    }

    /**
     * Recherche un adhérent par son identifiant.
     */
    public Adherent trouverParId(Long id) {
        return adherentDao.findById(id);
    }

    /**
     * Recherche un adhérent par son matricule.
     */
    public Adherent trouverParMatricule(String matricule) {
        return adherentDao.findByMatricule(matricule);
    }

    /**
     * Retourne l'historique des emprunts d'un adhérent.
     *
     * @param adherent l'adhérent concerné
     * @return liste de tous les emprunts (passés et en cours)
     */
    public List<Emprunt> getHistoriqueEmprunts(Adherent adherent) {
        return empruntDao.findByAdherent(adherent);
    }

    /**
     * Compte le nombre total d'adhérents.
     */
    public long compterTotal() {
        return adherentDao.countAdherents();
    }
}
