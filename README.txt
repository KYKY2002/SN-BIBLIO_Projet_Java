text
                    SN-BIBLIO
     Système de Gestion de Bibliothèque Municipale
                  Version 1.0.0
             Bibliothèque de Dakar - 2026

📋 DESCRIPTION

SN-Biblio est un logiciel complet de gestion de bibliothèque développé en JavaFX 21 + Hibernate 6 + MySQL 8. Il permet la gestion complète des utilisateurs, prêts, retours, et statistiques.
✅ PRÉ-REQUIS

    Windows 10/11 (64-bit)

    MySQL Server 8.3 installé et démarré



🔧 INSTALLATION ÉTAPE PAR ÉTAPE
ÉTAPE 1 : Installer MySQL (5 min)

text
1. Télécharger : mysql-installer-community-8.3.0.0.msi
   https://dev.mysql.com/downloads/installer/

2. Installation Type : "Server only"
3. Port : 3306
4. Root Password : admin123 (ou votre choix)

4. Démarrer MySQL80 → Service RUNNING (vert)

5. ⚠️ CONFIGURATION MYSQL IMPORTANTE

Par défaut, l'application se connecte avec :
- Utilisateur : root
- Mot de passe : passer@1
- Base de données : sn_biblio
- Serveur : localhost:3306

Si vos identifiants MySQL sont différents :
1. Contactez l'administrateur pour obtenir les bons identifiants
2. OU modifiez le fichier persistence.xml avant de générer le setup

ÉTAPE 2 : Installer SN-Biblio (2 min)

text
1. Double-clique : SN-BIBLIO-1.0.exe
   (fichier généré dans : .\target\installer\dist\SN-BIBLIO-1.0.exe)
2. Suivant → Choisir le répertoire d'installation → Installer
3. ✅ Installation terminée

ÉTAPE 3 : Configurer base de données (3 min)

text
1. Ouvrir phpMyAdmin (http://localhost/phpmyadmin)
2. Utilisateur : root / admin123
3. Importer : <Dossier d'installation>\sn_biblio.sql
4. Vérifier : Base "sn_biblio" + table "utilisateurs"

ÉTAPE 4 : Premier lancement

text
1. Bureau → "SN-Biblio" OU Menu Démarrer → SN-Biblio
2. Connexion :
   Login : admin
   Mot de passe : admin123
3. ✅ Dashboard administrateur

👤 COMPTES PAR DÉFAUT
Profil	Login	Mot de passe	Permissions
Administrateur	admin	admin123	Tout
Bibliothécaire	biblio1	biblio123	Prêts/Retours
⚙️ CONFIGURATION AVANCÉE
Modifier connexion base (optionnel)

text
<Dossier d'installation>\resources\META-INF\persistence.xml

<property name="javax.persistence.jdbc.user" value="root"/>
<property name="javax.persistence.jdbc.password" value="admin123"/>
<property name="javax.persistence.jdbc.url" value="jdbc:mysql://localhost:3306/sn_biblio"/>

🚀 FONCTIONNALITÉS

text
✅ Gestion utilisateurs (CRUD complet)
✅ Authentification sécurisée (BCrypt)
✅ Interface moderne BootstrapFX
✅ Hibernate ORM + MySQL 8.3
✅ Logs de session
✅ Raccourcis clavier
✅ Interface multilingue (FR)

📊 NAVIGATION

text
Dashboard Principal :
• Gestion Utilisateurs ← Cliquez ici
• Prêts & Retours (à implémenter)
• Statistiques (à implémenter)

Gestion Utilisateurs :
• ➕ Nouveau utilisateur
• ✏️ Modifier
• 🗑️ Supprimer
• 🔍 Recherche

🛠️ DÉPANNAGE
❌ Erreur "Connexion base échouée"

text
✓ MySQL Server démarré (Services Windows)
✓ Base sn_biblio existe
✓ persistence.xml : user/pass corrects
✓ Port 3306 libre

❌ Erreur "JAR manquant"

text
✓ Réinstaller SN-Biblio-Setup-v1.0.0.exe
✓ <Dossier d'installation>\lib\*.jar (18 JARs)

❌ App ne démarre pas

text
1. CMD → <Dossier d'installation>
2. Double-clique : SN-Biblio.bat
3. Lis l'erreur → Contact support


🧰 GÉNÉRER LE SETUP (pour les livrables)

text
Prérequis build : JDK 21 installé (JAVA_HOME) et PowerShell.

1. Ouvrir PowerShell dans le dossier du projet
2. Exécuter : powershell -ExecutionPolicy Bypass -File .\build-installer.ps1
3. Le setup est généré ici : .\target\installer\dist\SN-BIBLIO-1.0.exe


🔒 SÉCURITÉ

text
✅ Chiffrement mots de passe : BCrypt
✅ Sessions traçables
✅ Logs d'activité
✅ Sauvegarde automatique base
⚠️  Changez admin/admin123 après 1er login !


⚖️ LICENCE

text
© 2026 Bibliothèque Municipale de Dakar
Licence : Usage interne uniquement
Distribution : Autorisation écrite requise

text
                    🙏 MERCI D'AVOIR CHOISI SN-BIBLIO !
           Système développé localement à Dakar, Sénégal 🇸🇳