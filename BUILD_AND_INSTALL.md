# Guía de Compilación e Instalación - Gothic Vault Mod

## 🔧 Requisitos Previos

### 1. Instalar Java 21 (JDK)

El proyecto requiere **Java 21** para compilar. Actualmente tienes Java 25, que no es compatible con Gradle 8.11.1.

#### Opción A: Descargar Java 21 de Oracle
1. Ve a: https://www.oracle.com/java/technologies/downloads/#java21
2. Descarga **Java 21 (JDK)** para Windows
3. Instala el JDK en una carpeta (ej: `C:\Program Files\Java\jdk-21`)

#### Opción B: Usar Adoptium (OpenJDK)
1. Ve a: https://adoptium.net/temurin/releases/?version=21
2. Descarga **JDK 21** para Windows x64
3. Instala el JDK

### 2. Configurar JAVA_HOME (Opcional pero Recomendado)

**Opción 1: Variable de entorno temporal (solo para esta sesión)**
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
```

**Opción 2: Variable de entorno permanente**
1. Abre "Variables de entorno" en Windows
2. Crea una nueva variable de sistema:
   - Nombre: `JAVA_HOME`
   - Valor: `C:\Program Files\Java\jdk-21` (o donde instalaste Java 21)
3. Edita la variable `Path` y añade: `%JAVA_HOME%\bin`

### 3. Verificar Instalación

```powershell
# Verifica que Java 21 esté disponible
java -version
# Debería mostrar: java version "21.x.x"
```

## 🏗️ Compilar el Mod

### Paso 1: Abrir PowerShell en la carpeta del proyecto

```powershell
cd C:\Users\cruzp\Documents\mod
```

### Paso 2: Compilar con Gradle

```powershell
# Si configuraste JAVA_HOME:
./gradlew build --no-daemon

# Si NO configuraste JAVA_HOME, especifica la ruta de Java 21:
./gradlew build --no-daemon -Dorg.gradle.java.home="C:\Program Files\Java\jdk-21"
```

**Nota:** La primera vez tomará varios minutos porque Gradle descarga todas las dependencias.

### Paso 3: Verificar la compilación

Si todo salió bien, verás:
```
BUILD SUCCESSFUL in Xs
```

El archivo JAR compilado estará en:
```
build/libs/gothic-vault-mod-1.0.0.jar
```

## 📥 Instalar el Mod en Minecraft

### Requisitos de Minecraft

- **Minecraft Java Edition 1.21.4**
- **Fabric Loader 0.16.9 o superior**
- **Fabric API 0.112.0+1.21.4 o superior**

### Paso 1: Instalar Fabric Loader

Si aún no tienes Fabric instalado:

1. Descarga el instalador de Fabric: https://fabricmc.net/use/installer/
2. Ejecuta el instalador
3. Selecciona la versión **1.21.4**
4. Haz clic en "Install"
5. Abre el Minecraft Launcher y verás un nuevo perfil "fabric-loader-1.21.4"

### Paso 2: Descargar Fabric API

1. Ve a: https://modrinth.com/mod/fabric-api/versions
2. Busca la versión para **Minecraft 1.21.4**
3. Descarga el archivo JAR (ej: `fabric-api-0.112.0+1.21.4.jar`)

### Paso 3: Instalar los Mods

1. **Localiza la carpeta de mods de Minecraft:**
   ```
   Windows: %APPDATA%\.minecraft\mods
   ```
   
   O desde PowerShell:
   ```powershell
   explorer $env:APPDATA\.minecraft\mods
   ```

2. **Si la carpeta `mods` no existe, créala**

3. **Copia los archivos JAR a la carpeta mods:**
   - `fabric-api-0.112.0+1.21.4.jar` (Fabric API)
   - `gothic-vault-mod-1.0.0.jar` (Tu mod)

### Paso 4: Iniciar Minecraft

1. Abre el **Minecraft Launcher**
2. Selecciona el perfil **fabric-loader-1.21.4**
3. Haz clic en **Jugar**
4. Espera a que cargue

### Paso 5: Verificar que el Mod Está Instalado

En el menú principal de Minecraft:
1. Haz clic en **Mods** (botón en la esquina inferior izquierda)
2. Busca **"Gothic Vault Mod"** en la lista
3. Debería aparecer con la versión 1.0.0

## 🎮 Probar el Mod

### En un Mundo Nuevo o Existente

1. **Crea o abre un mundo** (modo Creativo recomendado para pruebas)

2. **Prueba rápida:**
   ```
   /gothicvault test
   ```
   Esto genera una bóveda de 20x20 en tu posición actual.

3. **Prueba con visualización:**
   - Presiona **G** para activar modo de selección
   - Haz clic derecho en 4 bloques diferentes
   - Presiona **V** para ver el preview
   - Usa `/gothicvault generate` para construir

## 🐛 Solución de Problemas de Compilación

### Error: "Unsupported class file major version 69"

**Causa:** Gradle está usando Java 25 en lugar de Java 21.

**Solución:**
```powershell
# Especifica la ruta de Java 21 directamente
./gradlew build --no-daemon -Dorg.gradle.java.home="C:\Program Files\Java\jdk-21"
```

### Error: "Could not find or load main class org.gradle.wrapper.GradleWrapperMain"

**Causa:** Falta el archivo gradle-wrapper.jar

**Solución:** Ya está resuelto, pero si vuelve a ocurrir:
```powershell
Invoke-WebRequest -Uri "https://raw.githubusercontent.com/gradle/gradle/master/gradle/wrapper/gradle-wrapper.jar" -OutFile "gradle/wrapper/gradle-wrapper.jar"
```

### Error: "Task 'build' not found"

**Causa:** No estás en la carpeta correcta del proyecto.

**Solución:**
```powershell
cd C:\Users\cruzp\Documents\mod
./gradlew build --no-daemon
```

### Error de Memoria: "OutOfMemoryError"

**Solución:** Aumenta la memoria de Gradle en `gradle.properties`:
```properties
org.gradle.jvmargs=-Xmx4G
```

## 🐛 Solución de Problemas de Instalación

### El Mod No Aparece en la Lista

**Verifica:**
1. ¿Está el archivo JAR en la carpeta `mods`?
2. ¿Tienes Fabric Loader instalado?
3. ¿Tienes Fabric API instalado?
4. ¿Estás usando Minecraft 1.21.4?

**Revisa los logs:**
```
%APPDATA%\.minecraft\logs\latest.log
```
Busca errores relacionados con "gothicvault"

### Minecraft Crashea al Iniciar

**Causa común:** Falta Fabric API o versión incorrecta.

**Solución:**
1. Asegúrate de tener `fabric-api-0.112.0+1.21.4.jar` en la carpeta mods
2. Verifica que la versión de Minecraft sea exactamente 1.21.4

### Los Comandos No Funcionan

**Verifica:**
1. ¿Estás en un mundo con comandos habilitados?
2. ¿Tienes permisos de operador? Usa `/op tu_nombre` en un servidor

## 📦 Distribución del Mod

### Para Compartir con Otros

El archivo compilado está listo para compartir:
```
build/libs/gothic-vault-mod-1.0.0.jar
```

**Instrucciones para usuarios:**
1. Instalar Minecraft 1.21.4
2. Instalar Fabric Loader 0.16.9+
3. Descargar Fabric API 0.112.0+1.21.4
4. Copiar ambos JARs a la carpeta `mods`
5. Iniciar Minecraft con el perfil de Fabric

### Subir a Modrinth o CurseForge

Si quieres publicar el mod:

**Modrinth:**
1. Crea una cuenta en https://modrinth.com
2. Haz clic en "Create a project"
3. Sube el archivo JAR
4. Completa la descripción y screenshots

**CurseForge:**
1. Crea una cuenta en https://www.curseforge.com
2. Ve a "Create Project"
3. Selecciona "Minecraft Mods"
4. Sube el archivo JAR

## 🔄 Recompilar Después de Cambios

Si haces cambios al código:

```powershell
# Limpia la compilación anterior
./gradlew clean

# Compila de nuevo
./gradlew build --no-daemon -Dorg.gradle.java.home="C:\Program Files\Java\jdk-21"

# El nuevo JAR estará en build/libs/
```

## 📝 Checklist de Instalación

- [ ] Java 21 instalado
- [ ] Proyecto compilado sin errores
- [ ] JAR generado en `build/libs/`
- [ ] Minecraft 1.21.4 instalado
- [ ] Fabric Loader 0.16.9+ instalado
- [ ] Fabric API descargado
- [ ] Ambos JARs copiados a carpeta `mods`
- [ ] Minecraft inicia sin errores
- [ ] Mod aparece en lista de mods
- [ ] Comando `/gothicvault` funciona

## 🎉 ¡Listo!

Si seguiste todos los pasos, tu mod debería estar funcionando. 

**Prueba rápida final:**
```
/gothicvault test
```

Si ves una bóveda generándose, ¡todo funciona correctamente! 🎊

---

**¿Problemas?** Revisa los logs en `%APPDATA%\.minecraft\logs\latest.log`
