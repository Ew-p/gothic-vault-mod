# Script para configurar y subir el proyecto a GitHub
# Ejecuta este script después de crear tu repositorio en GitHub

Write-Host "=== Gothic Vault Mod - Setup GitHub ===" -ForegroundColor Cyan
Write-Host ""

# Verificar si Git está instalado
$gitInstalled = Get-Command git -ErrorAction SilentlyContinue
if ($gitInstalled) {
    $gitVersion = git --version
    Write-Host "✓ Git detectado: $gitVersion" -ForegroundColor Green
} else {
    Write-Host "✗ Git no está instalado" -ForegroundColor Red
    Write-Host ""
    Write-Host "Por favor instala Git desde: https://git-scm.com/download/win" -ForegroundColor Yellow
    Write-Host "Después de instalar, reinicia PowerShell y ejecuta este script de nuevo" -ForegroundColor Yellow
    exit 1
}

Write-Host ""
Write-Host "Antes de continuar, asegúrate de haber:" -ForegroundColor Yellow
Write-Host "1. Creado una cuenta en GitHub (https://github.com)" -ForegroundColor White
Write-Host "2. Creado un repositorio público llamado 'gothic-vault-mod'" -ForegroundColor White
Write-Host ""

$continue = Read-Host "¿Ya creaste el repositorio en GitHub? (s/n)"
if ($continue -ne "s" -and $continue -ne "S") {
    Write-Host ""
    Write-Host "Pasos para crear el repositorio:" -ForegroundColor Cyan
    Write-Host "1. Ve a: https://github.com/new" -ForegroundColor White
    Write-Host "2. Nombre: gothic-vault-mod" -ForegroundColor White
    Write-Host "3. Descripción: Minecraft mod for generating Gothic-style ribbed vaults" -ForegroundColor White
    Write-Host "4. Selecciona: Public" -ForegroundColor White
    Write-Host "5. NO marques 'Add a README file'" -ForegroundColor White
    Write-Host "6. Haz clic en 'Create repository'" -ForegroundColor White
    Write-Host ""
    Write-Host "Ejecuta este script de nuevo cuando hayas creado el repositorio" -ForegroundColor Yellow
    exit 0
}

Write-Host ""
$username = Read-Host "Ingresa tu nombre de usuario de GitHub"

if ([string]::IsNullOrWhiteSpace($username)) {
    Write-Host "✗ Nombre de usuario no puede estar vacío" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "Configurando Git..." -ForegroundColor Yellow

# Inicializar Git si no existe
if (-not (Test-Path ".git")) {
    Write-Host "Inicializando repositorio Git..." -ForegroundColor Cyan
    git init
    Write-Host "✓ Repositorio inicializado" -ForegroundColor Green
} else {
    Write-Host "✓ Repositorio Git ya existe" -ForegroundColor Green
}

# Configurar usuario (si no está configurado)
$gitUser = git config user.name 2>$null
if ([string]::IsNullOrWhiteSpace($gitUser)) {
    Write-Host ""
    $name = Read-Host "Ingresa tu nombre para Git (ej: Juan Pérez)"
    $email = Read-Host "Ingresa tu email de GitHub"
    
    git config user.name "$name"
    git config user.email "$email"
    Write-Host "✓ Usuario Git configurado" -ForegroundColor Green
}

Write-Host ""
Write-Host "Añadiendo archivos..." -ForegroundColor Yellow
git add .

Write-Host "Creando commit..." -ForegroundColor Yellow
git commit -m "Initial commit: Gothic Vault Mod - Complete implementation"

Write-Host ""
Write-Host "Conectando con GitHub..." -ForegroundColor Yellow
$repoUrl = "https://github.com/$username/gothic-vault-mod.git"

# Verificar si ya existe el remote
$existingRemote = git remote get-url origin 2>$null
if ($existingRemote) {
    Write-Host "✓ Remote 'origin' ya existe: $existingRemote" -ForegroundColor Green
    
    $change = Read-Host "¿Quieres cambiarlo a $repoUrl? (s/n)"
    if ($change -eq "s" -or $change -eq "S") {
        git remote set-url origin $repoUrl
        Write-Host "✓ Remote actualizado" -ForegroundColor Green
    }
} else {
    git remote add origin $repoUrl
    Write-Host "✓ Remote añadido: $repoUrl" -ForegroundColor Green
}

Write-Host ""
Write-Host "Subiendo a GitHub..." -ForegroundColor Yellow
Write-Host "Nota: GitHub te pedirá autenticación" -ForegroundColor Cyan

# Intentar push
git branch -M main
git push -u origin main

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "=== ¡ÉXITO! ===" -ForegroundColor Green
    Write-Host ""
    Write-Host "Tu código se subió correctamente a GitHub" -ForegroundColor Green
    Write-Host ""
    Write-Host "Próximos pasos:" -ForegroundColor Cyan
    Write-Host "1. Ve a: https://github.com/$username/gothic-vault-mod" -ForegroundColor White
    Write-Host "2. Haz clic en la pestaña 'Actions'" -ForegroundColor White
    Write-Host "3. Espera 3-5 minutos a que compile" -ForegroundColor White
    Write-Host "4. Cuando veas ✓ verde, haz clic en la compilación" -ForegroundColor White
    Write-Host "5. Baja a 'Artifacts' y descarga 'gothic-vault-mod'" -ForegroundColor White
    Write-Host "6. Descomprime el ZIP y tendrás tu JAR" -ForegroundColor White
    Write-Host ""
    Write-Host "¡Disfruta tu mod!" -ForegroundColor Green
} else {
    Write-Host ""
    Write-Host "=== ERROR AL SUBIR ===" -ForegroundColor Red
    Write-Host ""
    Write-Host "Posibles causas:" -ForegroundColor Yellow
    Write-Host "1. Credenciales incorrectas" -ForegroundColor White
    Write-Host "2. Repositorio no existe o nombre incorrecto" -ForegroundColor White
    Write-Host "3. Necesitas crear un Personal Access Token" -ForegroundColor White
    Write-Host ""
    Write-Host "Para crear un Personal Access Token:" -ForegroundColor Cyan
    Write-Host "1. Ve a: https://github.com/settings/tokens" -ForegroundColor White
    Write-Host "2. Click en 'Generate new token' → 'Tokens (classic)'" -ForegroundColor White
    Write-Host "3. Selecciona: 'repo' (todos los permisos)" -ForegroundColor White
    Write-Host "4. Copia el token" -ForegroundColor White
    Write-Host "5. Úsalo como contraseña cuando Git te lo pida" -ForegroundColor White
    Write-Host ""
    Write-Host "Intenta ejecutar manualmente:" -ForegroundColor Yellow
    Write-Host "git push -u origin main" -ForegroundColor White
}
