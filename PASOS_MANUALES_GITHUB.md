# 📋 Pasos Manuales para Subir a GitHub

Sigue estos pasos **uno por uno** en PowerShell:

## Paso 1: Verificar Git

```powershell
git --version
```

Si ves un error, instala Git desde: https://git-scm.com/download/win

---

## Paso 2: Crear Repositorio en GitHub

1. Ve a: https://github.com/new
2. **Repository name:** `gothic-vault-mod`
3. **Description:** `Minecraft mod for generating Gothic-style ribbed vaults`
4. **Visibility:** Selecciona **Public**
5. **NO marques** ninguna opción adicional
6. Haz clic en **"Create repository"**

---

## Paso 3: Configurar Git (solo primera vez)

```powershell
git config user.name "Tu Nombre"
git config user.email "tu-email@ejemplo.com"
```

Reemplaza con tu nombre y el email de tu cuenta de GitHub.

---

## Paso 4: Inicializar Repositorio

```powershell
git init
```

---

## Paso 5: Añadir Archivos

```powershell
git add .
```

---

## Paso 6: Crear Commit

```powershell
git commit -m "Initial commit: Gothic Vault Mod"
```

---

## Paso 7: Conectar con GitHub

**IMPORTANTE:** Reemplaza `TU_USUARIO` con tu nombre de usuario de GitHub:

```powershell
git remote add origin https://github.com/TU_USUARIO/gothic-vault-mod.git
```

Ejemplo: Si tu usuario es `juanperez`, sería:
```powershell
git remote add origin https://github.com/juanperez/gothic-vault-mod.git
```

---

## Paso 8: Cambiar a Branch Main

```powershell
git branch -M main
```

---

## Paso 9: Subir a GitHub

```powershell
git push -u origin main
```

**GitHub te pedirá autenticación:**
- **Usuario:** Tu nombre de usuario de GitHub
- **Contraseña:** Tu contraseña de GitHub (o Personal Access Token)

### Si te pide Personal Access Token:

1. Ve a: https://github.com/settings/tokens
2. Click en **"Generate new token"** → **"Tokens (classic)"**
3. Selecciona: **`repo`** (todos los permisos de repositorio)
4. Click en **"Generate token"**
5. **Copia el token** (solo se muestra una vez)
6. Úsalo como **contraseña** cuando Git te lo pida

---

## Paso 10: Verificar en GitHub

1. Ve a: `https://github.com/TU_USUARIO/gothic-vault-mod`
2. Deberías ver todos tus archivos
3. Haz clic en la pestaña **"Actions"**
4. Verás una compilación en progreso 🟡
5. Espera 3-5 minutos
6. Cuando termine verás ✅ verde

---

## Paso 11: Descargar el JAR

1. En **"Actions"**, haz clic en la compilación exitosa (✅)
2. Baja hasta **"Artifacts"**
3. Haz clic en **"gothic-vault-mod"** para descargar
4. Descomprime el ZIP
5. Dentro está: `gothic-vault-mod-1.0.0.jar`

---

## 🎉 ¡Listo!

Ahora tienes tu mod compilado. Para instalarlo:

1. Instala Fabric Loader 0.16.9+ para Minecraft 1.21.4
2. Descarga Fabric API 0.112.0+1.21.4
3. Copia ambos JARs a `%APPDATA%\.minecraft\mods`
4. Inicia Minecraft con perfil Fabric
5. Prueba con: `/gothicvault test`

---

## 🔄 Para Futuras Actualizaciones

Cuando hagas cambios al código:

```powershell
git add .
git commit -m "Descripción de tus cambios"
git push
```

GitHub Actions compilará automáticamente.

---

## 🆘 Errores Comunes

### "fatal: not a git repository"
→ Ejecuta: `git init`

### "fatal: remote origin already exists"
→ Ejecuta: `git remote set-url origin https://github.com/TU_USUARIO/gothic-vault-mod.git`

### "Authentication failed"
→ Necesitas un Personal Access Token (ver Paso 9)

### "rejected - non-fast-forward"
→ Ejecuta: `git pull origin main --rebase` y luego `git push`

---

**¿Problemas?** Dime en qué paso estás y qué error te sale.
