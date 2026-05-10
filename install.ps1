# Script de instalación para Gothic Vault Mod
# Copia el mod compilado a la carpeta de mods de Minecraft

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Gothic Vault Mod - Installer" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Verificar que el JAR existe
$jarPath = "build\libs\gothic-vault-mod-1.0.0.jar"
if (-not (Test-Path $jarPath)) {
    Write-Host "✗ No se encontró el archivo compilado" -ForegroundColor Red
    Write-Host ""
    Write-Host "Primero compila el mod con:" -ForegroundColor Yellow
    Write-Host "  .\build.ps1" -ForegroundColor Cyan
    exit 1
}

# Verificar carpeta de mods
$modsFolder = "$env:APPDATA\.minecraft\mods"
if (-not (Test-Path $modsFolder)) {
    Write-Host "✗ No se encontró la carpeta de mods de Minecraft" -ForegroundColor Red
    Write-Host ""
    Write-Host "Creando carpeta de mods..." -ForegroundColor Yellow
    New-Item -ItemType Directory -Path $modsFolder -Force | Out-Null
    Write-Host "✓ Carpeta creada: $modsFolder" -ForegroundColor Green
}

# Copiar el mod
Write-Host "Copiando mod a la carpeta de mods..." -ForegroundColor Yellow
try {
    Copy-Item $jarPath $modsFolder -Force
    Write-Host "✓ Mod instalado correctamente" -ForegroundColor Green
    Write-Host ""
    Write-Host "Ubicación: $modsFolder\gothic-vault-mod-1.0.0.jar" -ForegroundColor Cyan
} catch {
    Write-Host "✗ Error al copiar el archivo" -ForegroundColor Red
    Write-Host $_.Exception.Message -ForegroundColor Red
    exit 1
}

# Verificar Fabric API
Write-Host ""
Write-Host "Verificando dependencias..." -ForegroundColor Yellow
$fabricApiFound = Get-ChildItem $modsFolder -Filter "fabric-api*.jar" -ErrorAction SilentlyContinue

if ($fabricApiFound) {
    Write-Host "✓ Fabric API encontrado: $($fabricApiFound.Name)" -ForegroundColor Green
} else {
    Write-Host "⚠ Fabric API no encontrado" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "IMPORTANTE: Necesitas instalar Fabric API" -ForegroundColor Red
    Write-Host "Descárgalo desde: https://modrinth.com/mod/fabric-api/versions" -ForegroundColor Cyan
    Write-Host "Busca la versión para Minecraft 1.21.4" -ForegroundColor Cyan
}

# Resumen
Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "  ✓ INSTALACIÓN COMPLETA" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "Próximos pasos:" -ForegroundColor Cyan
Write-Host "  1. Asegúrate de tener Fabric Loader 0.16.9+ instalado" -ForegroundColor White
Write-Host "  2. Descarga Fabric API 0.112.0+1.21.4 si no lo tienes" -ForegroundColor White
Write-Host "  3. Inicia Minecraft 1.21.4 con el perfil de Fabric" -ForegroundColor White
Write-Host "  4. Verifica que el mod aparezca en la lista de mods" -ForegroundColor White
Write-Host "  5. Prueba con: /gothicvault test" -ForegroundColor White
Write-Host ""
Write-Host "Controles:" -ForegroundColor Cyan
Write-Host "  G - Activar selección de esquinas" -ForegroundColor White
Write-Host "  V - Ver preview de la bóveda" -ForegroundColor White
Write-Host "  C - Limpiar selección" -ForegroundColor White
Write-Host ""
Write-Host "¡Disfruta construyendo bóvedas góticas! 🏰" -ForegroundColor Magenta
