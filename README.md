# 🏰 Gothic Vault Mod

Un mod para Minecraft Java Edition que te permite generar bóvedas góticas de crucería con visualización en tiempo real, similar a Litematica.

![Minecraft Version](https://img.shields.io/badge/Minecraft-1.21.4-brightgreen)
![Fabric](https://img.shields.io/badge/Fabric-0.16.9+-blue)
![Java](https://img.shields.io/badge/Java-21-orange)
![License](https://img.shields.io/badge/License-MIT-yellow)

## ✨ Características

### 🎨 Visualización en Tiempo Real
- **Hologramas de esquinas** con colores distintivos (Rojo, Verde, Azul, Amarillo)
- **Preview completo** de la estructura antes de generarla
- **Renderizado semi-transparente** para ver a través de bloques
- **Actualización automática** cuando cambias la configuración

### 🎮 Controles Intuitivos
- **G** - Activar/Desactivar modo de selección de esquinas
- **V** - Activar/Desactivar vista previa (holograma)
- **C** - Limpiar selección de esquinas
- **Clic derecho** - Seleccionar esquinas en el mundo

### ⚙️ Configuración Flexible
- **4 esquinas configurables** en cualquier posición (X, Y, Z)
- **Altura del keystone** ajustable (1-100 bloques)
- **Altura del perímetro** ajustable (1-100 bloques)
- **Grosor de nervios** configurable (1-5 bloques)
- **Materiales personalizables** para nervios y plementos
- **Modo solo nervios** o con plementos completos

### 🏗️ Generación Avanzada
- **8 nervios estructurales** (4 diagonales + 4 perimetrales)
- **Superficie curva** con interpolación bilinear
- **Arcos parabólicos** matemáticamente precisos
- **Adaptación a terreno irregular** (diferentes alturas Y)
- **Generación asíncrona** sin lag del servidor

## 📦 Instalación

### Requisitos
- Minecraft Java Edition **1.21.4**
- Fabric Loader **0.16.9+**
- Fabric API **0.112.0+1.21.4**

### Instalación Rápida

1. **Instala Fabric Loader**
   - Descarga desde: https://fabricmc.net/use/installer/
   - Ejecuta el instalador y selecciona Minecraft 1.21.4

2. **Descarga Fabric API**
   - Desde: https://modrinth.com/mod/fabric-api/versions
   - Busca la versión para Minecraft 1.21.4

3. **Instala los mods**
   - Copia `fabric-api-0.112.0+1.21.4.jar` a `%APPDATA%\.minecraft\mods`
   - Copia `gothic-vault-mod-1.0.0.jar` a `%APPDATA%\.minecraft\mods`

4. **Inicia Minecraft**
   - Selecciona el perfil "fabric-loader-1.21.4"
   - ¡Juega!

📖 **Guía detallada:** Ver [BUILD_AND_INSTALL.md](BUILD_AND_INSTALL.md)

## 🎮 Uso Rápido

### Método Visual (Recomendado)

```
1. Presiona G → Activa modo de selección
2. Haz clic derecho en 4 bloques → Establece las esquinas
3. Presiona V → Ve el preview de la bóveda
4. /gothicvault generate → Construye la bóveda
```

### Prueba Rápida

```
/gothicvault test
```
Genera una bóveda de 20x20 en tu posición actual.

## 📝 Comandos

| Comando | Descripción |
|---------|-------------|
| `/gothicvault` | Muestra ayuda |
| `/gothicvault setcorner <A\|B\|C\|D>` | Establece una esquina |
| `/gothicvault config [param] [value]` | Configura parámetros |
| `/gothicvault generate` | Genera la bóveda |
| `/gothicvault clear` | Limpia selección |
| `/gothicvault test` | Prueba rápida |

### Parámetros de Configuración

```bash
# Alturas
/gothicvault config keystoneHeight 15
/gothicvault config perimeterHeight 8

# Materiales
/gothicvault config ribMaterial stone_bricks
/gothicvault config webbingMaterial smooth_stone

# Opciones
/gothicvault config ribThickness 2
/gothicvault config generateWebbing true
```

📖 **Guía completa:** Ver [USAGE.md](USAGE.md)

## 🏗️ Compilación desde Código Fuente

### Requisitos
- Java 21 (JDK)
- Git (opcional)

### Compilación Automática (Windows)

```powershell
# Compila el mod automáticamente
.\build.ps1

# Instala en Minecraft
.\install.ps1
```

### Compilación Manual

```powershell
# Con JAVA_HOME configurado
./gradlew build --no-daemon

# Sin JAVA_HOME (especifica ruta de Java 21)
./gradlew build --no-daemon -Dorg.gradle.java.home="C:\Program Files\Java\jdk-21"
```

El JAR compilado estará en: `build/libs/gothic-vault-mod-1.0.0.jar`

📖 **Guía detallada:** Ver [BUILD_AND_INSTALL.md](BUILD_AND_INSTALL.md)

## 🎨 Ejemplos de Configuración

### Bóveda Pequeña de Piedra
```bash
/gothicvault config keystoneHeight 8
/gothicvault config perimeterHeight 4
/gothicvault config ribMaterial stone_bricks
/gothicvault config webbingMaterial smooth_stone
```

### Catedral Grande
```bash
/gothicvault config keystoneHeight 20
/gothicvault config perimeterHeight 10
/gothicvault config ribMaterial dark_oak_planks
/gothicvault config webbingMaterial white_concrete
```

### Estructura Esquelética
```bash
/gothicvault config keystoneHeight 15
/gothicvault config ribThickness 2
/gothicvault config generateWebbing false
```

## 🎯 Características Técnicas

### Algoritmos Geométricos
- **Arcos parabólicos** con fórmula: `h = 4 * height * t * (1 - t)`
- **Interpolación bilinear** para superficies curvas
- **Detección de puntos** dentro de cuadriláteros
- **Engrosamiento de líneas** simétrico en XZ

### Renderizado
- **Outlines 3D** con colores RGBA personalizados
- **Renderizado eficiente** usando VertexConsumer
- **Visible a través de bloques** con RenderType.lines()
- **Cache inteligente** con actualización cada 1 segundo

### Generación
- **Asíncrona** usando CompletableFuture
- **Validación completa** antes de generar
- **Gestión de chunks** automática
- **Colocación por lotes** optimizada

## 📁 Estructura del Proyecto

```
gothic-vault-mod/
├── src/
│   ├── main/java/com/gothicvault/mod/
│   │   ├── common/           # Lógica compartida
│   │   │   ├── command/      # Comandos
│   │   │   ├── config/       # Configuración
│   │   │   ├── generator/    # Generación
│   │   │   ├── geometry/     # Algoritmos geométricos
│   │   │   ├── validation/   # Validación
│   │   │   └── world/        # Interacción con mundo
│   │   └── GothicVaultMod.java
│   └── client/java/com/gothicvault/mod/client/
│       ├── gui/renderer/     # Renderizado visual
│       ├── input/            # Controles y keybindings
│       └── ClientModInitializer.java
├── build.gradle              # Configuración de Gradle
├── gradle.properties         # Propiedades del proyecto
├── README.md                 # Este archivo
├── USAGE.md                  # Guía de uso detallada
├── BUILD_AND_INSTALL.md      # Guía de compilación
├── build.ps1                 # Script de compilación
└── install.ps1               # Script de instalación
```

## 🤝 Contribuir

¡Las contribuciones son bienvenidas! Si encuentras un bug o tienes una idea:

1. Abre un **Issue** describiendo el problema o sugerencia
2. Haz un **Fork** del repositorio
3. Crea una **rama** para tu feature (`git checkout -b feature/AmazingFeature`)
4. **Commit** tus cambios (`git commit -m 'Add some AmazingFeature'`)
5. **Push** a la rama (`git push origin feature/AmazingFeature`)
6. Abre un **Pull Request**

## 📜 Licencia

Este proyecto está bajo la Licencia MIT. Ver [LICENSE](LICENSE) para más detalles.

## 🙏 Agradecimientos

- **Fabric** - Framework de modding
- **Litematica** - Inspiración para el sistema de visualización
- **Minecraft** - El juego que hace todo esto posible
- **Arquitectura Gótica** - La inspiración histórica

## 📞 Soporte

- **Issues:** [GitHub Issues](https://github.com/gothicvault/mod/issues)
- **Documentación:** Ver archivos `.md` en el repositorio
- **Logs:** `%APPDATA%\.minecraft\logs\latest.log`

## 🗺️ Roadmap

- [x] Sistema de comandos completo
- [x] Visualización en tiempo real
- [x] Preview con hologramas
- [x] Selección interactiva de esquinas
- [ ] GUI de configuración (opcional)
- [ ] Presets de configuración
- [ ] Exportar/Importar configuraciones
- [ ] Soporte para estructuras guardadas
- [ ] Más estilos de bóvedas (gótico flamígero, perpendicular, etc.)

## 📊 Estado del Proyecto

**Versión:** 1.0.0  
**Estado:** ✅ Funcional y listo para usar  
**Última actualización:** Mayo 2026

---

**Hecho con ❤️ para la comunidad de Minecraft**

¿Te gusta el mod? ¡Dale una ⭐ en GitHub!
