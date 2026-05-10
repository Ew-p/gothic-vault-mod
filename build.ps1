# Script de compilación para Gothic Vault Mod
# Automatiza el proceso de compilación con Java 21

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Gothic Vault Mod - Build Script" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Función para buscar Java 21
function Find-Java21 {
    Write-Host "Buscando Java 21..." -ForegroundColor Yellow
    
    # Rutas comunes de instalación de Java
    $commonPaths = @(
        "C:\Program Files\Java\jdk-21",
        "C:\Program Files\Java\jdk-21.0.1",
        "C:\Program Files\Java\jdk-21.0.2",
        "C:\Program Files\Eclipse Adoptium\jdk-21",
        "C:\Program Files\Eclipse Adoptium\jdk-21.0.1",
        "C:\Program Files\Eclipse Adoptium\jdk-21.0.2",
        "$env:USERPROFILE\.jdks\openjdk-21",
        "$env:USERPROFILE\.jdks\temurin-21"
    )
    
    foreach ($path in $commonPaths) {
        if (Test-Path "$path\bin\java.exe") {
            $version = & "$path\bin\java.exe" -version 2>&1 | Select-String "version" | Select-Object -First 1
            if ($version -match "21\.") {
                Write-Host "✓ Java 21 encontrado en: $path" -ForegroundColor Green
                return $path
            }
        }
    }
    
    # Verificar JAVA_HOME
    if ($env:JAVA_HOME) {
        if (Test-Path "$env:JAVA_HOME\bin\java.exe") {
            $version = & "$env:JAVA_HOME\bin\java.exe" -version 2>&1 | Select-String "version" | Select-Object -First 1
            if ($version -match "21\.") {
                Write-Host "✓ Java 21 encontrado en JAVA_HOME: $env:JAVA_HOME" -ForegroundColor Green
                return $env:JAVA_HOME
            }
        }
    }
    
    return $null
}

# Buscar Java 21
$java21Path = Find-Java21

if (-not $java21Path) {
    Write-Host "✗ Java 21 no encontrado" -ForegroundColor Red
    Write-Host ""
    Write-Host "Por favor instala Java 21 desde:" -ForegroundColor Yellow
    Write-Host "  - Oracle: https://www.oracle.com/java/technologies/downloads/#java21" -ForegroundColor Cyan
    Write-Host "  - Adoptium: https://adoptium.net/temurin/releases/?version=21" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "O especifica la ruta manualmente:" -ForegroundColor Yellow
    Write-Host '  .\build.ps1 -JavaPath "C:\ruta\a\jdk-21"' -ForegroundColor Cyan
    exit 1
}

# Limpiar compilación anterior
Write-Host ""
Write-Host "Limpiando compilación anterior..." -ForegroundColor Yellow
& .\gradlew.bat clean --no-daemon -Dorg.gradle.java.home="$java21Path" 2>&1 | Out-Null

# Compilar
Write-Host "Compilando mod..." -ForegroundColor Yellow
Write-Host ""

$buildOutput = & .\gradlew.bat build --no-daemon -Dorg.gradle.java.home="$java21Path" 2>&1

# Mostrar output
$buildOutput | ForEach-Object {
    if ($_ -match "BUILD SUCCESSFUL") {
        Write-Host $_ -ForegroundColor Green
    } elseif ($_ -match "BUILD FAILED") {
        Write-Host $_ -ForegroundColor Red
    } elseif ($_ -match "error|Error|ERROR") {
        Write-Host $_ -ForegroundColor Red
    } elseif ($_ -match "warning|Warning|WARNING") {
        Write-Host $_ -ForegroundColor Yellow
    } else {
        Write-Host $_
    }
}

# Verificar resultado
if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Green
    Write-Host "  ✓ COMPILACIÓN EXITOSA" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
    Write-Host ""
    
    $jarPath = "build\libs\gothic-vault-mod-1.0.0.jar"
    if (Test-Path $jarPath) {
        $jarSize = (Get-Item $jarPath).Length / 1KB
        Write-Host "Archivo generado:" -ForegroundColor Cyan
        Write-Host "  $jarPath" -ForegroundColor White
        Write-Host "  Tamaño: $([math]::Round($jarSize, 2)) KB" -ForegroundColor White
        Write-Host ""
        
        # Preguntar si copiar a carpeta de mods
        $modsFolder = "$env:APPDATA\.minecraft\mods"
        if (Test-Path $modsFolder) {
            Write-Host "¿Copiar a la carpeta de mods de Minecraft? (S/N)" -ForegroundColor Yellow
            $response = Read-Host
            
            if ($response -eq "S" -or $response -eq "s") {
                Copy-Item $jarPath $modsFolder -Force
                Write-Host "✓ Copiado a: $modsFolder" -ForegroundColor Green
                Write-Host ""
                Write-Host "¡Listo para jugar! Inicia Minecraft con Fabric Loader 1.21.4" -ForegroundColor Cyan
            }
        }
        
        Write-Host ""
        Write-Host "Próximos pasos:" -ForegroundColor Cyan
        Write-Host "  1. Copia el JAR a: %APPDATA%\.minecraft\mods" -ForegroundColor White
        Write-Host "  2. Asegúrate de tener Fabric API instalado" -ForegroundColor White
        Write-Host "  3. Inicia Minecraft 1.21.4 con Fabric Loader" -ForegroundColor White
        Write-Host "  4. Prueba con: /gothicvault test" -ForegroundColor White
    }
} else {
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Red
    Write-Host "  ✗ COMPILACIÓN FALLIDA" -ForegroundColor Red
    Write-Host "========================================" -ForegroundColor Red
    Write-Host ""
    Write-Host "Revisa los errores arriba para más detalles." -ForegroundColor Yellow
    Write-Host "Consulta BUILD_AND_INSTALL.md para solución de problemas." -ForegroundColor Yellow
    exit 1
}
