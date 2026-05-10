# Gothic Vault Mod - Guía de Uso

## 🎮 Controles

### Teclas (Keybindings)

- **G** - Activar/Desactivar modo de selección de esquinas
- **V** - Activar/Desactivar vista previa de la bóveda (holograma)
- **C** - Limpiar selección de esquinas

*Nota: Puedes cambiar estas teclas en Opciones > Controles > Gothic Vault*

## 📝 Uso Básico

### Método 1: Modo Visual (Recomendado)

1. **Activar modo de selección** - Presiona **G**
   - Verás un mensaje: "Corner selection mode activated"

2. **Seleccionar las 4 esquinas** - Haz clic derecho en 4 bloques diferentes
   - Esquina A (Rojo) → Esquina B (Verde) → Esquina C (Azul) → Esquina D (Amarillo)
   - Cada esquina se marcará con un cubo de color brillante
   - El progreso se muestra: "2/4 corners set. Next: C"

3. **Ver vista previa** - Presiona **V**
   - Verás un "holograma" semi-transparente de la bóveda completa
   - Nervios en color dorado/naranja
   - Plementos en azul claro (si están habilitados)
   - La vista previa se actualiza automáticamente si cambias la configuración

4. **Ajustar configuración** (opcional)
   ```
   /gothicvault config keystoneHeight 15
   /gothicvault config perimeterHeight 8
   /gothicvault config ribThickness 2
   /gothicvault config generateWebbing true
   ```

5. **Generar la bóveda** - Cuando estés satisfecho con la vista previa:
   ```
   /gothicvault generate
   ```

6. **Limpiar y empezar de nuevo** - Presiona **C** o usa:
   ```
   /gothicvault clear
   ```

### Método 2: Solo Comandos

1. **Establecer esquinas manualmente**:
   ```
   /gothicvault setcorner A
   /gothicvault setcorner B
   /gothicvault setcorner C
   /gothicvault setcorner D
   ```
   *Nota: Cada comando establece la esquina en tu posición actual*

2. **Configurar parámetros**:
   ```
   /gothicvault config keystoneHeight 12
   /gothicvault config perimeterHeight 6
   /gothicvault config ribMaterial stone_bricks
   /gothicvault config webbingMaterial smooth_stone
   ```

3. **Generar**:
   ```
   /gothicvault generate
   ```

### Método 3: Prueba Rápida

Para probar rápidamente el mod sin configurar nada:

```
/gothicvault test
```

Esto genera una bóveda de 20x20 bloques centrada en tu posición actual con configuración por defecto.

## ⚙️ Comandos Disponibles

### `/gothicvault` o `/gothicvault help`
Muestra la lista de comandos disponibles.

### `/gothicvault setcorner <A|B|C|D>`
Establece una esquina en tu posición actual.

**Ejemplo:**
```
/gothicvault setcorner A
```

### `/gothicvault config [parámetro] [valor]`
Configura parámetros de la bóveda.

**Sin argumentos** - Muestra la configuración actual:
```
/gothicvault config
```

**Parámetros disponibles:**

- `keystoneHeight <1-100>` - Altura del keystone (punto más alto del centro)
  ```
  /gothicvault config keystoneHeight 15
  ```

- `perimeterHeight <1-100>` - Altura de los arcos perimetrales
  ```
  /gothicvault config perimeterHeight 8
  ```
  *Nota: Debe ser menor que keystoneHeight*

- `ribThickness <1-5>` - Grosor de los nervios en bloques
  ```
  /gothicvault config ribThickness 2
  ```

- `ribMaterial <bloque>` - Material de los nervios
  ```
  /gothicvault config ribMaterial stone_bricks
  /gothicvault config ribMaterial dark_oak_planks
  ```

- `webbingMaterial <bloque>` - Material de los plementos (superficie)
  ```
  /gothicvault config webbingMaterial smooth_stone
  /gothicvault config webbingMaterial white_concrete
  ```

- `generateWebbing <true|false>` - Generar plementos o solo nervios
  ```
  /gothicvault config generateWebbing true
  /gothicvault config generateWebbing false
  ```

### `/gothicvault generate`
Genera la bóveda con la configuración actual.

**Requisitos:**
- Las 4 esquinas deben estar establecidas
- keystoneHeight debe ser mayor que perimeterHeight
- Todos los parámetros deben ser válidos

**Ejemplo:**
```
/gothicvault generate
```

### `/gothicvault clear`
Limpia la selección de esquinas actual.

**Ejemplo:**
```
/gothicvault clear
```

### `/gothicvault test`
Genera una bóveda de prueba de 20x20 en tu posición actual.

**Ejemplo:**
```
/gothicvault test
```

## 🎨 Sistema de Visualización

### Colores de Esquinas

Cuando activas el modo de selección (tecla **G**), cada esquina se marca con un color diferente:

- 🔴 **Esquina A** - Rojo
- 🟢 **Esquina B** - Verde
- 🔵 **Esquina C** - Azul
- 🟡 **Esquina D** - Amarillo

### Vista Previa (Holograma)

Cuando presionas **V** con las 4 esquinas establecidas:

- **Nervios** - Líneas doradas/naranjas que muestran la estructura principal
  - 4 nervios diagonales (A-C y B-D)
  - 4 nervios perimetrales (A-B, B-C, C-D, D-A)

- **Plementos** - Superficie azul semi-transparente entre los nervios
  - Solo se muestra si `generateWebbing` está en `true`

La vista previa se actualiza automáticamente cada segundo si cambias la configuración.

## 💡 Consejos y Trucos

### 1. Planificación
- Usa la vista previa (**V**) antes de generar para asegurarte de que la bóveda se ve como quieres
- Experimenta con diferentes valores de `keystoneHeight` y `perimeterHeight` para diferentes estilos

### 2. Materiales
- Usa bloques contrastantes para nervios y plementos (ej: stone_bricks + smooth_stone)
- Prueba con madera para bóvedas más cálidas (oak_planks, dark_oak_planks)
- Usa bloques de colores para efectos artísticos (concrete, terracotta)

### 3. Tamaños
- **Pequeña** (10-20 bloques): Perfecta para habitaciones
- **Mediana** (30-50 bloques): Ideal para salones
- **Grande** (60-100 bloques): Impresionante para catedrales

### 4. Estilos
- **Solo nervios** (`generateWebbing false`): Estilo esquelético, más ligero
- **Con plementos** (`generateWebbing true`): Bóveda completa, más realista

### 5. Terreno Irregular
- Las esquinas pueden estar a diferentes alturas Y
- La bóveda se adaptará automáticamente usando interpolación bilineal
- Perfecto para terrenos naturales o construcciones en montañas

## 🐛 Solución de Problemas

### "All 4 corners must be set before generating!"
- Asegúrate de haber establecido las 4 esquinas (A, B, C, D)
- Verifica con `/gothicvault config` o presiona **V** para ver la vista previa

### "Keystone height must be greater than perimeter height"
- Aumenta `keystoneHeight` o disminuye `perimeterHeight`
- Ejemplo: `keystoneHeight=12`, `perimeterHeight=6`

### "Invalid block: <nombre>"
- Verifica que el nombre del bloque sea correcto
- Usa el formato: `minecraft:stone_bricks` o simplemente `stone_bricks`
- Lista de bloques: https://minecraft.wiki/w/Java_Edition_data_values

### No veo los hologramas de las esquinas
- Asegúrate de haber activado el modo de selección (tecla **G**)
- Verifica que hayas establecido al menos una esquina
- Intenta alejarte y acercarte a las esquinas

### La vista previa no se muestra
- Presiona **V** para activarla
- Asegúrate de tener las 4 esquinas establecidas
- Espera 1 segundo para que se genere el preview

## 📊 Ejemplos de Configuración

### Bóveda Pequeña de Piedra
```
/gothicvault config keystoneHeight 8
/gothicvault config perimeterHeight 4
/gothicvault config ribThickness 1
/gothicvault config ribMaterial stone_bricks
/gothicvault config webbingMaterial smooth_stone
/gothicvault config generateWebbing true
```

### Bóveda Grande de Catedral
```
/gothicvault config keystoneHeight 20
/gothicvault config perimeterHeight 10
/gothicvault config ribThickness 2
/gothicvault config ribMaterial dark_oak_planks
/gothicvault config webbingMaterial white_concrete
/gothicvault config generateWebbing true
```

### Estructura Esquelética (Solo Nervios)
```
/gothicvault config keystoneHeight 15
/gothicvault config perimeterHeight 7
/gothicvault config ribThickness 2
/gothicvault config ribMaterial quartz_block
/gothicvault config generateWebbing false
```

### Bóveda Colorida
```
/gothicvault config keystoneHeight 12
/gothicvault config perimeterHeight 6
/gothicvault config ribThickness 1
/gothicvault config ribMaterial gold_block
/gothicvault config webbingMaterial light_blue_concrete
/gothicvault config generateWebbing true
```

## 🎯 Workflow Recomendado

1. **Explora** el área donde quieres construir
2. **Activa** el modo de selección (**G**)
3. **Marca** las 4 esquinas haciendo clic derecho
4. **Activa** la vista previa (**V**)
5. **Ajusta** la configuración hasta que te guste
6. **Genera** con `/gothicvault generate`
7. **Disfruta** tu bóveda gótica!

## 📚 Recursos Adicionales

- **Arquitectura Gótica**: https://es.wikipedia.org/wiki/Arquitectura_gótica
- **Bóvedas de Crucería**: https://es.wikipedia.org/wiki/Bóveda_de_crucería
- **Bloques de Minecraft**: https://minecraft.wiki/w/Block

---

¿Preguntas o problemas? Abre un issue en GitHub!
