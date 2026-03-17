# =============================================================================================
# SN-BIBLIO - Script de generation du setup Windows (.exe)
# =============================================================================================
# Ce script automatise la creation d'un installateur Windows pour l'application SN-BIBLIO.
# Il utilise jpackage (JDK 14+) pour creer un .exe avec runtime Java embarque.
#
# PREREQUIS:
#   - JDK 21 installe (chemin configure dans $jdkHome ci-dessous)
#   - Maven Wrapper (mvnw.cmd) present dans le projet
#   - Icone icon_app.ico a la racine du projet
#   - Script SQL sn_biblio.sql a la racine du projet
#
# SORTIE:
#   - Installateur: .\target\installer\dist\SN-BIBLIO-1.0.exe (~100 MB)
#   - Inclut: JRE complet, toutes les dependances, script SQL, raccourcis Bureau/Menu Demarrer
#
# UTILISATION:
#   powershell -ExecutionPolicy Bypass -File .\build-installer.ps1

# Commande de teste:
# cd "C:\Program Files\SN-BIBLIO\runtime\bin" ; .\java.exe -cp "C:\Program Files\SN-BIBLIO\app\*" org.example.snbiblio.HelloApplication 2>&1 | Select-Object -First 100
# PS C:\Program Files\SN-BIBLIO\runtime\bin> cd "C:\Program Files\SN-BIBLIO\runtime\bin" ; .\java.exe --module-path "C:\Program Files\SN-BIBLIO\app" --add-modules ALL-MODULE-PATH -jar "C:\Program Files\SN-BIBLIO\app\SN-BIBLIO-1.0-SNAPSHOT.jar" 2>&1 | Select-Object -First 50
# =============================================================================================

$ErrorActionPreference = 'Stop'

# Recuperer le chemin absolu du projet (dossier contenant ce script)
$projectDir = Split-Path -Parent $MyInvocation.MyCommand.Path

# =============================================================================================
# ETAPE 0: Configuration de l'environnement Java
# =============================================================================================
# PROBLEME RENCONTRE: Maven Wrapper utilisait Java 8 par defaut -> erreurs de compilation
# SOLUTION: Forcer l'utilisation de JDK 21 via JAVA_HOME pour Maven ET jpackage
#
# NOTE TECHNIQUE:
# - Le projet cible Java 21 (pom.xml: <release>21</release>)
# - JavaFX 21.0.2 necessite Java 11+ (compatible avec 21)
# - jpackage est disponible depuis JDK 14 (inclus dans JDK 21)

$jdkHome = 'C:\Program Files\Java\jdk-21.0.10'
if (-not (Test-Path $jdkHome)) {
  throw "JDK 21 introuvable: $jdkHome (modifie la variable `$jdkHome dans build-installer.ps1)"
}

Write-Host "[CONFIG] Utilisation de JDK 21: $jdkHome" -ForegroundColor Yellow
$env:JAVA_HOME = $jdkHome
$env:Path = (Join-Path $env:JAVA_HOME 'bin') + ';' + $env:Path

# Metadonnees de l'application (utilisees par jpackage)
$appName = 'SN-BIBLIO'                                    # Nom affiche dans Windows
$vendor = 'Bibliotheque Municipale de Dakar'              # Editeur de l'application
$mainClass = 'org.example.snbiblio.HelloApplication'      # Classe principale JavaFX

# Structure des dossiers de build
$targetDir = Join-Path $projectDir 'target'               # Dossier de sortie Maven
$installerDir = Join-Path $targetDir 'installer'          # Dossier de travail jpackage
$inputDir = Join-Path $installerDir 'input'               # JARs a inclure dans l'installateur
$resourceDir = Join-Path $installerDir 'resources'        # Ressources additionnelles (SQL, etc.)
$distDir = Join-Path $installerDir 'dist'                 # Dossier de sortie final (.exe)

# =============================================================================================
# ETAPE 1: Compilation du projet Maven
# =============================================================================================
# Compile le code source et genere 2 JARs:
#   - SN-BIBLIO-1.0-SNAPSHOT.jar (JAR modular normal)
#   - SN-BIBLIO-1.0-SNAPSHOT-all.jar (uber-jar avec toutes les dependances, non utilise ici)
#
# NOTE: On utilise mvnw.cmd (Maven Wrapper) pour garantir la version Maven correcte

Write-Host "[1/4] Build Maven package (jar)" -ForegroundColor Cyan
& (Join-Path $projectDir 'mvnw.cmd') -q -DskipTests clean package

# =============================================================================================
# ETAPE 2: Extraction des dependances runtime
# =============================================================================================
# Copie toutes les dependances (JavaFX, Hibernate, MySQL Connector, jbcrypt, etc.)
# dans target/dependency/ pour les inclure dans l'installateur.
#
# DEPENDANCES PRINCIPALES:
#   - javafx-controls, javafx-fxml (interface graphique)
#   - hibernate-core, jakarta.persistence-api (ORM)
#   - mysql-connector-j (driver MySQL)
#   - jbcrypt (hashage securise des mots de passe)
#   - bootstrapfx-core (styles CSS)

Write-Host "[2/4] Copy runtime dependencies" -ForegroundColor Cyan
& (Join-Path $projectDir 'mvnw.cmd') -q -DskipTests dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target/dependency

# =============================================================================================
# ETAPE 2.5: Configuration du runtime Java embarque
# =============================================================================================
# PROBLEME RENCONTRE: javafx:jlink echouait avec l'erreur:
#   "automatic module cannot be used with jlink: jbcrypt"
#
# EXPLICATION:
#   - jlink cree un runtime Java minimal en analysant les modules utilises
#   - jbcrypt-0.4.jar n'est PAS un module Java (pas de module-info.java)
#   - jlink refuse les "automatic modules" (JARs non-modulaires sur le module-path)
#
# SOLUTION RETENUE:
#   - Utiliser le JDK 21 COMPLET comme runtime (via --runtime-image)
#   - Avantage: 100% compatible, aucun probleme de modules manquants
#   - Inconvenient: Setup plus gros (~100 MB au lieu de ~50 MB avec jlink)
#   - Pour un livrable de projet, c'est acceptable et plus fiable

$runtimeImage = $env:JAVA_HOME
$runtimeJava = Join-Path $runtimeImage 'bin\java.exe'
if (-not (Test-Path $runtimeJava)) {
  throw "Runtime image invalide (java.exe introuvable): $runtimeJava"
}
Write-Host "[CONFIG] Runtime embarque: JDK 21 complet ($runtimeImage)" -ForegroundColor Yellow

# Identifier le JAR principal (exclure le uber-jar -all.jar)
$jar = Get-ChildItem -Path $targetDir -Filter '*.jar' | Where-Object { $_.Name -notmatch '-all\.jar$' } | Select-Object -First 1
if (-not $jar) {
  throw "Impossible de trouver le JAR principal dans $targetDir"
}

Write-Host "JAR principal: $($jar.Name)" -ForegroundColor DarkGray

# =============================================================================================
# ETAPE 3: Preparation des fichiers pour jpackage
# =============================================================================================
# jpackage necessite une structure specifique:
#   - input/        : tous les JARs (application + dependances)
#   - resources/    : fichiers additionnels a inclure dans l'installation
#   - dist/         : dossier de sortie pour le .exe genere

if (Test-Path $installerDir) { Remove-Item -Recurse -Force $installerDir }
New-Item -ItemType Directory -Force -Path $inputDir | Out-Null
New-Item -ItemType Directory -Force -Path $resourceDir | Out-Null
New-Item -ItemType Directory -Force -Path $distDir | Out-Null

# Copier le JAR principal
Copy-Item -Force $jar.FullName (Join-Path $inputDir $jar.Name)

# Copier TOUTES les dependances (JavaFX, Hibernate, MySQL, jbcrypt, etc.)
# IMPORTANT: Sans ces JARs, l'application ne pourra pas demarrer!
Copy-Item -Force (Join-Path $targetDir 'dependency\*.jar') $inputDir -ErrorAction SilentlyContinue

# Inclure le script SQL dans l'installation (livrable obligatoire)
# Il sera copie dans le dossier d'installation choisi par l'utilisateur
Copy-Item -Force (Join-Path $projectDir 'sn_biblio.sql') (Join-Path $resourceDir 'sn_biblio.sql')

# Verifier la presence de l'icone de l'application
$iconPath = Join-Path $projectDir 'icon_app.ico'
if (-not (Test-Path $iconPath)) {
  throw "Icone introuvable: $iconPath"
}

# Extraire la version depuis pom.xml (utilisee pour le nom du .exe)
[xml]$pom = Get-Content (Join-Path $projectDir 'pom.xml')
$pomVersion = $pom.project.version
if (-not $pomVersion) { $pomVersion = '1.0.0' }
$version = $pomVersion -replace '-SNAPSHOT$',''  # Retirer le suffixe -SNAPSHOT

# =============================================================================================
# ETAPE 4: Generation de l'installateur Windows via jpackage
# =============================================================================================
# jpackage (JDK 14+) cree un installateur natif Windows (.exe) avec:
#   - Runtime Java embarque (pas besoin d'installer Java sur la machine cible)
#   - Tous les JARs de l'application
#   - Raccourcis Bureau et Menu Demarrer
#   - Choix du repertoire d'installation
#   - Desinstalleur automatique
#
# OPTIONS UTILISEES:
#   --type exe              : Format Windows .exe (alternative: msi, necessite WiX Toolset)
#   --dest                  : Dossier de sortie pour le .exe
#   --name                  : Nom de l'application (affiche dans Windows)
#   --vendor                : Editeur (affiche dans Panneau de configuration)
#   --app-version           : Version (extraite de pom.xml)
#   --input                 : Dossier contenant tous les JARs
#   --main-jar              : JAR principal a lancer
#   --main-class            : Classe principale (point d'entree)
#   --runtime-image         : Runtime Java a embarquer (JDK 21 complet)
#   --icon                  : Icone .ico pour l'application
#   --resource-dir          : Ressources additionnelles (sn_biblio.sql)
#   --java-options          : Options JVM pour configurer le module-path
#   --win-shortcut          : Creer raccourci Bureau
#   --win-menu              : Creer raccourci Menu Demarrer
#   --win-dir-chooser       : Permettre choix du dossier d'installation
#
# PROBLEME RESOLU: Application modulaire avec dependances non-modulaires
#   - L'application utilise module-info.java (module org.example.snbiblio)
#   - Certaines dependances ne sont PAS modulaires (jbcrypt, mysql-connector, etc.)
#   - Solution: --module-path pour mettre toutes les dependances sur le module-path
#             + --add-modules ALL-MODULE-PATH pour charger tous les modules disponibles
#
# CONFORMITE CAHIER DES CHARGES:
#   - Inclut le JRE necessaire a l'execution
#   - Cree un raccourci sur le bureau et dans le menu demarrer
#   - Permet le choix du repertoire d'installation

Write-Host "[3/4] Build EXE installer via jpackage" -ForegroundColor Cyan
jpackage `
  --type exe `
  --dest $distDir `
  --name $appName `
  --vendor "$vendor" `
  --app-version $version `
  --input $inputDir `
  --main-jar $jar.Name `
  --main-class $mainClass `
  --runtime-image $runtimeImage `
  --icon $iconPath `
  --resource-dir $resourceDir `
  --java-options '--module-path "$APPDIR"' `
  --java-options '--add-modules javafx.controls,javafx.fxml' `
  --java-options '-cp "$APPDIR/*"' `
  --win-shortcut `
  --win-menu `
  --win-dir-chooser

# =============================================================================================
# FIN: Setup genere avec succes
# =============================================================================================
Write-Host "" 
Write-Host "[4/4] Setup genere avec succes!" -ForegroundColor Green
Write-Host "" 
Write-Host "Fichier de sortie: $distDir\$appName-$version.exe" -ForegroundColor Yellow
Write-Host "Taille approximative: ~100 MB (runtime Java inclus)" -ForegroundColor Gray
Write-Host "" 
Write-Host "CONTENU DE L'INSTALLATEUR:" -ForegroundColor Cyan
Write-Host "  - Runtime Java 21 (JRE complet embarque)" -ForegroundColor Gray
Write-Host "  - Application SN-BIBLIO + toutes dependances" -ForegroundColor Gray
Write-Host "  - Script SQL (sn_biblio.sql avec donnees de test)" -ForegroundColor Gray
Write-Host "  - Raccourcis Bureau + Menu Demarrer" -ForegroundColor Gray
Write-Host "  - Desinstalleur Windows" -ForegroundColor Gray
Write-Host "" 
Write-Host "PROCHAINES ETAPES:" -ForegroundColor Cyan
Write-Host "  1. Tester l'installation sur une machine Windows propre" -ForegroundColor Gray
Write-Host "  2. Verifier que MySQL est installe et demarre" -ForegroundColor Gray
Write-Host "  3. Importer sn_biblio.sql dans MySQL" -ForegroundColor Gray
Write-Host "  4. Lancer SN-BIBLIO depuis le raccourci Bureau" -ForegroundColor Gray
Write-Host "  5. Se connecter avec: admin / admin123" -ForegroundColor Gray
Write-Host ""
