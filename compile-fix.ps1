# Script mejorado para compilar el mod con configuraciones específicas
# Este script intenta varias estrategias para resolver problemas de dependencias

Write-Host "=== Gothic Vault Mod - Script de Compilación Mejorado ===" -ForegroundColor Cyan
Write-Host ""

# Verificar Java 21
Write-Host "Verificando Java..." -ForegroundColor Yellow
$javaVersion = java -version 2>&1 | Select-String "version"
Write-Host "Java detectado: $javaVersion"

# Ruta de Java 21 (ajusta si es necesario)
$javaHome = "C:\Program Files\Java\jdk-21.0.11"

if (-not (Test-Path $javaHome)) {
    Write-Host "ERROR: No se encuentra Java 21 en $javaHome" -ForegroundColor Red
    Write-Host "Por favor, ajusta la variable `$javaHome en este script" -ForegroundColor Red
    exit 1
}

Write-Host "Usando Java en: $javaHome" -ForegroundColor Green
Write-Host ""

# Paso 1: Limpiar cache de Gradle
Write-Host "Paso 1: Limpiando cache de Gradle..." -ForegroundColor Yellow
$gradleCache = "$env:USERPROFILE\.gradle\caches"
if (Test-Path "$gradleCache\fabric-loom") {
    Write-Host "Eliminando cache de Fabric Loom..."
    Remove-Item -Recurse -Force "$gradleCache\fabric-loom" -ErrorAction SilentlyContinue
}
Write-Host "Cache limpiado" -ForegroundColor Green
Write-Host ""

# Paso 2: Limpiar proyecto
Write-Host "Paso 2: Limpiando proyecto..." -ForegroundColor Yellow
& ./gradlew clean --no-daemon "-Dorg.gradle.java.home=$javaHome"
if ($LASTEXITCODE -ne 0) {
    Write-Host "Advertencia: Clean falló, continuando..." -ForegroundColor Yellow
}
Write-Host ""

# Paso 3: Forzar descarga de dependencias
Write-Host "Paso 3: Descargando dependencias..." -ForegroundColor Yellow
& ./gradlew --refresh-dependencies build --no-daemon "-Dorg.gradle.java.home=$javaHome" --stacktrace
if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "ERROR: La compilación falló" -ForegroundColor Red
    Write-Host ""
    Write-Host "=== SOLUCIONES ALTERNATIVAS ===" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "1. USAR INTELLIJ IDEA (RECOMENDADO):" -ForegroundColor Yellow
    Write-Host "   - Descargar: https://www.jetbrains.com/idea/download/" -ForegroundColor White
    Write-Host "   - Abrir el proyecto en IntelliJ" -ForegroundColor White
    Write-Host "   - Esperar a que Gradle sincronice" -ForegroundColor White
    Write-Host "   - Build > Build Project" -ForegroundColor White
    Write-Host ""
    Write-Host "2. USAR TEMPLATE DE FABRIC:" -ForegroundColor Yellow
    Write-Host "   - Ir a: https://fabricmc.net/develop/template/" -ForegroundColor White
    Write-Host "   - Descargar template para Minecraft 1.21.4" -ForegroundColor White
    Write-Host "   - Copiar el código de este proyecto al template" -ForegroundColor White
    Write-Host ""
    Write-Host "3. PEDIR AYUDA EN DISCORD DE FABRIC:" -ForegroundColor Yellow
    Write-Host "   - https://discord.gg/v6v4pMv" -ForegroundColor White
    Write-Host ""
    Write-Host "Consulta COMPILATION_ISSUE.md para más detalles" -ForegroundColor Cyan
    exit 1
}

Write-Host ""
Write-Host "=== COMPILACIÓN EXITOSA ===" -ForegroundColor Green
Write-Host ""
Write-Host "El archivo JAR está en: build\libs\gothic-vault-mod-1.0.0.jar" -ForegroundColor Cyan
Write-Host ""
Write-Host "Para instalar:" -ForegroundColor Yellow
Write-Host "1. Copia el JAR a: %APPDATA%\.minecraft\mods" -ForegroundColor White
Write-Host "2. Descarga Fabric API 0.112.0+1.21.4 de Modrinth" -ForegroundColor White
Write-Host "3. Copia Fabric API a la carpeta mods también" -ForegroundColor White
Write-Host "4. Inicia Minecraft 1.21.4 con Fabric Loader" -ForegroundColor White
Write-Host ""
Write-Host "Consulta BUILD_AND_INSTALL.md para instrucciones completas" -ForegroundColor Cyan
