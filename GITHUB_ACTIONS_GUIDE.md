# 🚀 Guía: Compilar con GitHub Actions (Automático y Gratis)

## ¿Qué es GitHub Actions?

GitHub Actions compila tu mod **automáticamente en la nube** cada vez que subes cambios. Es **100% gratis** para proyectos públicos.

## 📋 Requisitos

- Cuenta de GitHub (gratis)
- Git instalado en tu PC

## 🎯 Pasos para Configurar

### 1. Crear Repositorio en GitHub

1. Ve a: https://github.com/new
2. Nombre del repositorio: `gothic-vault-mod`
3. Descripción: `Minecraft mod for generating Gothic-style ribbed vaults`
4. Selecciona: **Public** (para usar GitHub Actions gratis)
5. **NO** marques "Add a README file"
6. Haz clic en **"Create repository"**

### 2. Subir tu Proyecto a GitHub

Abre PowerShell en la carpeta de tu proyecto (`C:\Users\cruzp\Documents\mod`) y ejecuta:

```powershell
# Inicializar Git (si no lo has hecho)
git init

# Añadir todos los archivos
git add .

# Crear primer commit
git commit -m "Initial commit: Gothic Vault Mod"

# Conectar con GitHub (reemplaza TU_USUARIO con tu nombre de usuario)
git remote add origin https://github.com/TU_USUARIO/gothic-vault-mod.git

# Subir a GitHub
git branch -M main
git push -u origin main
```

**Nota:** GitHub te pedirá autenticación. Usa tu usuario y contraseña (o token personal).

### 3. GitHub Actions Compilará Automáticamente

Una vez que subas el código:

1. Ve a tu repositorio en GitHub
2. Haz clic en la pestaña **"Actions"**
3. Verás que la compilación se está ejecutando automáticamente
4. Espera 3-5 minutos (primera vez puede tomar más)
5. Cuando termine, verás un ✅ verde

### 4. Descargar el JAR Compilado

1. En la pestaña **"Actions"**, haz clic en la compilación exitosa (✅)
2. Baja hasta la sección **"Artifacts"**
3. Haz clic en **"gothic-vault-mod"** para descargar
4. Descomprime el ZIP
5. ¡Tendrás tu `gothic-vault-mod-1.0.0.jar`!

## 🔄 Compilaciones Futuras

Cada vez que hagas cambios y los subas a GitHub:

```powershell
git add .
git commit -m "Descripción de tus cambios"
git push
```

GitHub Actions compilará automáticamente y tendrás un nuevo JAR disponible.

## 🎉 Ventajas

- ✅ **Gratis** para proyectos públicos
- ✅ **Automático** - no necesitas hacer nada
- ✅ **Funciona siempre** - entorno Linux limpio
- ✅ **Rápido** - 3-5 minutos por compilación
- ✅ **Historial** - puedes descargar compilaciones antiguas (30 días)

## 🐛 Solución de Problemas

### Error: "Permission denied"
```powershell
# En Linux/Mac, dale permisos al gradlew
chmod +x gradlew
git add gradlew
git commit -m "Fix gradlew permissions"
git push
```

### Error: "Authentication failed"
Necesitas crear un Personal Access Token:
1. GitHub → Settings → Developer settings → Personal access tokens → Tokens (classic)
2. Generate new token
3. Selecciona: `repo` (todos los permisos de repositorio)
4. Copia el token
5. Úsalo como contraseña cuando Git te lo pida

### La compilación falla en GitHub
- Revisa los logs en la pestaña "Actions"
- Asegúrate de que todos los archivos se subieron correctamente
- Verifica que `gradlew` y `gradlew.bat` estén en el repositorio

## 📦 Alternativa: Compilar Localmente con Docker

Si prefieres compilar localmente sin instalar IntelliJ:

```powershell
# Instalar Docker Desktop: https://www.docker.com/products/docker-desktop

# Compilar con Docker
docker run --rm -v ${PWD}:/project -w /project eclipse-temurin:21-jdk ./gradlew build --no-daemon

# El JAR estará en build/libs/
```

## 🎯 Resumen

1. **Crear repositorio en GitHub** (público, gratis)
2. **Subir código** con Git
3. **Esperar 3-5 minutos** a que compile
4. **Descargar JAR** desde "Actions" → "Artifacts"
5. **¡Listo para jugar!**

---

**¿Necesitas ayuda?** Abre un Issue en GitHub o consulta la documentación oficial:
- GitHub Actions: https://docs.github.com/en/actions
- Git: https://git-scm.com/doc
