#!/usr/bin/env pwsh
<#
.SYNOPSIS
    Lance SonarQube via Docker et effectue une analyse de vulnérabilité du projet CamerQuiz.

.DESCRIPTION
    Ce script :
      1. Démarre SonarQube (Docker Compose)
      2. Attend que SonarQube soit opérationnel
      3. Génère le rapport de couverture JaCoCo (mvn verify)
      4. Lance l'analyse Sonar (mvn sonar:sonar)
      5. Affiche l'URL du rapport

.PARAMETER Token
    Token d'authentification SonarQube (généré après la première connexion).
    Si non fourni, utilise admin/admin (première connexion uniquement).

.PARAMETER SkipTests
    Passe la phase de tests (utile si déjà exécutés).

.EXAMPLE
    .\run-sonar.ps1
    .\run-sonar.ps1 -Token "sqp_abc123..."
    .\run-sonar.ps1 -SkipTests
#>

param(
    [string]$Token = "",
    [switch]$SkipTests
)

$ErrorActionPreference = "Stop"
$ProjectDir = $PSScriptRoot
$SonarUrl   = "http://localhost:9000"
$ProjectKey = "camerquiz"

Write-Host ""
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "   CamerQuiz - Analyse SonarQube           " -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

# ─────────────────────────────────────────────
# 1. Démarrer SonarQube via Docker Compose
# ─────────────────────────────────────────────
Write-Host "[ 1/4 ] Démarrage de SonarQube (Docker)..." -ForegroundColor Yellow

Set-Location $ProjectDir
docker compose -f docker-compose.sonar.yml up -d

Write-Host "       Conteneurs démarrés." -ForegroundColor Green

# ─────────────────────────────────────────────
# 2. Attendre que SonarQube soit UP
# ─────────────────────────────────────────────
Write-Host ""
Write-Host "[ 2/4 ] Attente du démarrage de SonarQube..." -ForegroundColor Yellow
Write-Host "        (peut prendre 1 à 2 minutes la première fois)" -ForegroundColor DarkGray

$maxWait   = 180  # secondes
$waited    = 0
$isUp      = $false

while ($waited -lt $maxWait) {
    try {
        $resp = Invoke-RestMethod -Uri "$SonarUrl/api/system/status" -TimeoutSec 5 -ErrorAction SilentlyContinue
        if ($resp.status -eq "UP") {
            $isUp = $true
            break
        }
    } catch { }

    Write-Host "        En attente... ($waited s / $maxWait s)" -ForegroundColor DarkGray
    Start-Sleep -Seconds 10
    $waited += 10
}

if (-not $isUp) {
    Write-Host ""
    Write-Host "ERREUR : SonarQube n'a pas démarré dans le délai imparti ($maxWait s)." -ForegroundColor Red
    Write-Host "Vérifiez les logs : docker compose -f docker-compose.sonar.yml logs sonarqube" -ForegroundColor Red
    exit 1
}

Write-Host "        SonarQube est UP !" -ForegroundColor Green

# ─────────────────────────────────────────────
# 3. Générer le rapport JaCoCo (mvn verify)
# ─────────────────────────────────────────────
Write-Host ""
Write-Host "[ 3/4 ] Compilation + tests + rapport JaCoCo..." -ForegroundColor Yellow

$mvnArgs = @("verify")
if ($SkipTests) {
    $mvnArgs += "-DskipTests"
    Write-Host "        (tests ignorés)" -ForegroundColor DarkGray
}

& "$ProjectDir\mvnw.cmd" @mvnArgs

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "ERREUR : La phase mvn verify a échoué." -ForegroundColor Red
    Write-Host "Corrigez les erreurs de compilation / test avant de relancer." -ForegroundColor Red
    exit 1
}

Write-Host "        Rapport JaCoCo généré." -ForegroundColor Green

# ─────────────────────────────────────────────
# 4. Lancer l'analyse SonarQube
# ─────────────────────────────────────────────
Write-Host ""
Write-Host "[ 4/4 ] Analyse SonarQube en cours..." -ForegroundColor Yellow

$sonarArgs = @(
    "sonar:sonar",
    "-Dsonar.host.url=$SonarUrl",
    "-Dsonar.projectKey=$ProjectKey"
)

if ($Token -ne "") {
    $sonarArgs += "-Dsonar.token=$Token"
} else {
    # Première connexion admin/admin
    $sonarArgs += "-Dsonar.login=admin"
    $sonarArgs += "-Dsonar.password=admin"
    Write-Host "        (utilisation du compte admin par défaut)" -ForegroundColor DarkGray
    Write-Host "        Pensez à générer un token après la première connexion !" -ForegroundColor DarkYellow
}

& "$ProjectDir\mvnw.cmd" @sonarArgs

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "ERREUR : L'analyse SonarQube a échoué." -ForegroundColor Red
    exit 1
}

# ─────────────────────────────────────────────
# Résumé final
# ─────────────────────────────────────────────
Write-Host ""
Write-Host "============================================" -ForegroundColor Green
Write-Host "   Analyse terminée avec succès !          " -ForegroundColor Green
Write-Host "============================================" -ForegroundColor Green
Write-Host ""
Write-Host "  Ouvrez le rapport dans votre navigateur :" -ForegroundColor Cyan
Write-Host "  $SonarUrl/dashboard?id=$ProjectKey"        -ForegroundColor White
Write-Host ""
Write-Host "  Identifiants par défaut : admin / admin"   -ForegroundColor DarkGray
Write-Host "  (changez le mot de passe dès la 1ère connexion)" -ForegroundColor DarkGray
Write-Host ""
