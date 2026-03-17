package org.example.snbiblio.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Classe utilitaire pour le hashage et la vérification des mots de passe.
 * Utilise l'algorithme BCrypt pour un hashage sécurisé.
 */
public class PasswordUtil {

    /** Facteur de coût BCrypt (plus élevé = plus sécurisé mais plus lent) */
    private static final int BCRYPT_ROUNDS = 12;

    /**
     * Hashe un mot de passe en clair avec BCrypt.
     *
     * @param motDePasse le mot de passe en clair
     * @return le hash BCrypt du mot de passe
     */
    public static String hasher(String motDePasse) {
        return BCrypt.hashpw(motDePasse, BCrypt.gensalt(BCRYPT_ROUNDS));
    }

    /**
     * Vérifie si un mot de passe en clair correspond à un hash BCrypt.
     *
     * @param motDePasse le mot de passe en clair à vérifier
     * @param hash       le hash BCrypt stocké en base
     * @return true si le mot de passe correspond au hash
     */
    public static boolean verifier(String motDePasse, String hash) {
        try {
            return BCrypt.checkpw(motDePasse, hash);
        } catch (Exception e) {
            System.err.println("[PasswordUtil] Erreur lors de la vérification du mot de passe : " + e.getMessage());
            return false;
        }
    }
}
