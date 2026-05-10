# Design Document: Minecraft Gothic Vault Mod

## Overview

Este documento describe el diseño técnico del mod de Minecraft que genera bóvedas góticas de crucería cuadripartita. El mod está diseñado para Minecraft Java Edition 26.1.2 utilizando Fabric como plataforma de modding, proporcionando una solución performante y moderna para la generación de estructuras arquitectónicas complejas.

### Design Goals

1. **Performance**: Generar estructuras de hasta 1000+ bloques sin causar lag perceptible
2. **Accuracy**: Implementar algoritmos matemáticos precisos para arcos parabólicos y superficies interpoladas
3. **Usability**: Proporcionar interfaces intuitivas tanto GUI como CLI para configuración
4. **Compatibility**: Integrarse perfectamente con el sistema de bloques y chunks de Minecraft
5. **Maintainability**: Arquitectura modular y bien documentada para facilitar futuras extensiones

### Technology Stack

- **Minecraft Version**: Java Edition 26.1.2
- **Mod Loader**: Fabric (elegido por su rendimiento superior, actualizaciones rápidas y API moderna)
- **Fabric API Version**: 0.146.1+26.1.2
- **Language**: Java 21 (requerido por Minecraft 26.1.2)
- **Build Tool**: Gradle 8.x con Loom plugin
- **Configuration Library**: Cloth Config API (para GUI de configuración multiplataforma)

### Rationale for Fabric

Basándose en la investigación realizada, Fabric es la elección óptima para este proyecto por:
- **Performance**: Menor overhead y tiempos de inicio más rápidos que Forge/NeoForge
- **Update Speed**: Fabric típicamente soporta nuevas versiones de Minecraft más rápidamente
- **Modern API**: API limpia y bien documentada para GUI, eventos y manipulación de mundo
- **Community**: Amplio ecosistema de mods y herramientas de desarrollo en 2026

## Architecture

### High-Level Architecture

```mermaid
graph TB
    subgraph "Client Side"
        GUI[Configuration GUI]
        Selector[Corner Selector Tool]
        Renderer[Visual Feedback Renderer]
    end
    
    subgraph "Core Logic"
        Config[Configuration Manager]
        Validator[Input Validator]
        Generator[Vault Generator]
        Geometry[Geometry Calculator]
    end
    
    subgraph "World Interaction"
        Placer[Block Placer]
        ChunkMgr[Chunk Manager]
        WorldAPI[Minecraft World API]
    end
    
    subgraph "Command Interface"
        CmdHandler[Command Handler]
        CmdParser[Command Parser]
    end
    
    GUI --> Config
    Selector --> Config
    CmdHandler --> Config
    Config --> Validator
    Validator --> Generator
    Generator --> Geometry
    Generator --> Placer
    Placer --> ChunkMgr
    ChunkMgr --> WorldAPI
    Geometry --> Placer
    CmdParser --> CmdHandler
    Renderer --> Selector
```

### Package Structure

```
com.gothicvault.mod/
├── client/
│   ├── gui/
│   │   ├── VaultConfigScreen.java          # Main configuration GUI
│   │   ├── widgets/
│   │   │   ├── BlockSelectorWidget.java    # Block material selector
│   │   │   ├── NumericInputWidget.java     # Validated numeric input
│   │   │   └── CornerDisplayWidget.java    # Visual corner status
│   │   └── renderer/
│   │       └── CornerHighlightRenderer.java # In-world corner visualization
│   ├── input/
│   │   ├── CornerSelectorTool.java         # Corner selection handler
│   │   └── KeyBindings.java                # Keyboard shortcuts
│   └── ClientModInitializer.java           # Client-side entry point
├── common/
│   ├── config/
│   │   ├── VaultConfiguration.java         # Configuration data model
│   │   ├── ConfigManager.java              # Persistence and loading
│   │   └── ConfigDefaults.java             # Default values
│   ├── geometry/
│   │   ├── VaultGeometry.java              # Main geometry coordinator
│   │   ├── ParabolicArc.java               # Parabolic arc calculator
│   │   ├── BilinearInterpolator.java       # Surface interpolation
│   │   ├── RibGenerator.java               # Rib structure generation
│   │   ├── WebbingGenerator.java           # Webbing surface generation
│   │   └── GeometryUtils.java              # Utility functions
│   ├── generator/
│   │   ├── VaultGenerator.java             # Main generation coordinator
│   │   ├── GenerationContext.java          # Generation state and parameters
│   │   ├── GenerationTask.java             # Async generation task
│   │   └── ProgressTracker.java            # Progress reporting
│   ├── world/
│   │   ├── BlockPlacer.java                # Block placement operations
│   │   ├── ChunkLoader.java                # Chunk loading management
│   │   ├── BatchPlacer.java                # Batch block operations
│   │   └── WorldValidator.java             # World boundary checks
│   ├── validation/
│   │   ├── InputValidator.java             # Input validation logic
│   │   ├── GeometryValidator.java          # Geometry validity checks
│   │   └── ValidationResult.java           # Validation result model
│   └── command/
│       ├── GothicVaultCommand.java         # Main command handler
│       ├── subcommands/
│       │   ├── SetCornerCommand.java       # Corner setting subcommand
│       │   ├── ConfigCommand.java          # Configuration subcommand
│       │   └── GenerateCommand.java        # Generation subcommand
│       └── CommandUtils.java               # Command utilities
└── GothicVaultMod.java                     # Main mod entry point
```

## Components and Interfaces

### 1. Configuration System

#### VaultConfiguration
```java
public class VaultConfiguration {
    // Corner points
    private BlockPos cornerA;
    private BlockPos cornerB;
    private BlockPos cornerC;
    private BlockPos cornerD;
    
    // Height parameters
    private int keystoneHeight;      // Default: 10
    private int perimeterHeight;     // Default: 5
    
    // Material configuration
    private Block ribMaterial;       // Default: STONE_BRICKS
    private Block webbingMaterial;   // Default: SMOOTH_STONE
    private int ribThickness;        // Default: 1
    
    // Generation options
    private boolean generateWebbing; // Default: true
    
    // Validation
    public boolean isComplete();
    public ValidationResult validate();
}
```

#### ConfigManager
```java
public class ConfigManager {
    private static final Path CONFIG_DIR = FabricLoader.getInstance()
        .getConfigDir().resolve("gothicvault");
    
    // Per-player configuration storage
    public VaultConfiguration loadConfig(UUID playerId);
    public void saveConfig(UUID playerId, VaultConfiguration config);
    public VaultConfiguration getDefaults();
}
```

### 2. Geometry Calculation System

#### ParabolicArc
```java
public class ParabolicArc {
    /**
     * Calcula un arco parabólico entre dos puntos.
     * Formula: height = 4 * h * t * (1 - t)
     * donde t ∈ [0, 1] es la posición normalizada a lo largo del arco
     * 
     * @param start Punto inicial del arco
     * @param end Punto final del arco
     * @param arcHeight Altura máxima del arco (h)
     * @param samples Número de puntos a generar (mínimo 20)
     * @return Lista de posiciones de bloques a lo largo del arco
     */
    public List<BlockPos> calculateArc(
        BlockPos start, 
        BlockPos end, 
        double arcHeight, 
        int samples
    );
    
    /**
     * Calcula la altura en un punto específico del arco
     */
    public double getHeightAt(double t, double arcHeight);
}
```

#### BilinearInterpolator
```java
public class BilinearInterpolator {
    /**
     * Interpola la altura Y para un punto (x, z) dentro del cuadrilátero ABCD.
     * 
     * Algoritmo:
     * 1. Normalizar (x, z) a coordenadas paramétricas (u, v) ∈ [0,1]²
     * 2. Aplicar interpolación bilineal:
     *    Y = (1-u)(1-v)Y_A + u(1-v)Y_B + (1-u)vY_C + uvY_D
     * 
     * @param point Punto (x, z) para interpolar
     * @param cornerA Esquina A con coordenada Y
     * @param cornerB Esquina B con coordenada Y
     * @param cornerC Esquina C con coordenada Y
     * @param cornerD Esquina D con coordenada Y
     * @return Altura Y interpolada
     */
    public double interpolateHeight(
        Vec2 point,
        BlockPos cornerA,
        BlockPos cornerB,
        BlockPos cornerC,
        BlockPos cornerD
    );
    
    /**
     * Convierte coordenadas mundiales (x, z) a paramétricas (u, v)
     */
    private Vec2 worldToParametric(Vec2 point, BlockPos[] corners);
}
```

#### RibGenerator
```java
public class RibGenerator {
    private final ParabolicArc arcCalculator;
    
    /**
     * Genera todos los nervios de la bóveda:
     * - 4 nervios diagonales (A-C, B-D)
     * - 4 nervios perimetrales (A-B, B-C, C-D, D-A)
     */
    public List<BlockPos> generateRibs(
        VaultConfiguration config,
        GenerationContext context
    );
    
    /**
     * Genera un nervio individual con engrosamiento
     */
    private List<BlockPos> generateSingleRib(
        BlockPos start,
        BlockPos end,
        double arcHeight,
        int thickness
    );
    
    /**
     * Engrosa un nervio expandiendo simétricamente en XZ o 3D
     */
    private List<BlockPos> thickenRib(
        List<BlockPos> centerline,
        int thickness
    );
}
```

#### WebbingGenerator
```java
public class WebbingGenerator {
    private final BilinearInterpolator interpolator;
    
    /**
     * Genera los plementos (superficie curva) entre los nervios.
     * 
     * Algoritmo:
     * 1. Iterar sobre todos los puntos (x, z) dentro del cuadrilátero ABCD
     * 2. Verificar si el punto está dentro del cuadrilátero (producto cruzado)
     * 3. Verificar que no colisiona con nervios existentes
     * 4. Calcular altura base usando interpolación bilineal
     * 5. Aplicar curvatura parabólica adicional
     */
    public List<BlockPos> generateWebbing(
        VaultConfiguration config,
        GenerationContext context,
        Set<BlockPos> ribPositions
    );
    
    /**
     * Verifica si un punto (x, z) está dentro del cuadrilátero
     */
    private boolean isPointInQuadrilateral(
        Vec2 point,
        BlockPos[] corners
    );
}
```

### 3. Generation System

#### VaultGenerator
```java
public class VaultGenerator {
    private final RibGenerator ribGenerator;
    private final WebbingGenerator webbingGenerator;
    private final BlockPlacer blockPlacer;
    private final ProgressTracker progressTracker;
    
    /**
     * Genera la bóveda completa de forma asíncrona.
     * 
     * Flujo:
     * 1. Validar configuración
     * 2. Calcular centro y keystone
     * 3. Generar nervios
     * 4. Generar plementos (si habilitado)
     * 5. Colocar bloques en batch
     * 6. Notificar completado
     */
    public CompletableFuture<GenerationResult> generateVault(
        ServerLevel world,
        VaultConfiguration config,
        UUID playerId
    );
    
    /**
     * Calcula la posición del keystone (centro superior)
     */
    private BlockPos calculateKeystonePosition(VaultConfiguration config);
}
```

#### GenerationContext
```java
public class GenerationContext {
    private final ServerLevel world;
    private final VaultConfiguration config;
    private final BlockPos keystonePos;
    private final UUID playerId;
    
    // Cached calculations
    private BoundingBox boundingBox;
    private Set<ChunkPos> affectedChunks;
    
    public BoundingBox getBoundingBox();
    public Set<ChunkPos> getAffectedChunks();
}
```

### 4. World Interaction System

#### BlockPlacer
```java
public class BlockPlacer {
    private final ChunkLoader chunkLoader;
    private final WorldValidator validator;
    
    /**
     * Coloca bloques en batch para mejor rendimiento.
     * 
     * Optimizaciones:
     * - Agrupa bloques por chunk
     * - Usa setBlock con flags optimizados
     * - Maneja carga de chunks automáticamente
     * - Respeta permisos y protecciones
     */
    public PlacementResult placeBatch(
        ServerLevel world,
        Map<BlockPos, BlockState> blocks,
        UUID playerId
    );
    
    /**
     * Coloca un bloque individual con validación
     */
    public boolean placeBlock(
        ServerLevel world,
        BlockPos pos,
        BlockState state,
        UUID playerId
    );
}
```

#### ChunkLoader
```java
public class ChunkLoader {
    /**
     * Asegura que todos los chunks necesarios estén cargados.
     * Usa el sistema de tickets de Minecraft para mantener chunks cargados.
     */
    public void ensureChunksLoaded(
        ServerLevel world,
        Set<ChunkPos> chunks,
        ChunkLoadCallback callback
    );
    
    /**
     * Libera tickets de chunks después de la generación
     */
    public void releaseChunks(ServerLevel world, Set<ChunkPos> chunks);
}
```

#### BatchPlacer
```java
public class BatchPlacer {
    private static final int BATCH_SIZE = 100; // Bloques por tick
    
    /**
     * Coloca bloques en múltiples ticks para evitar lag.
     * Procesa BATCH_SIZE bloques por tick del servidor.
     */
    public void placeAsync(
        ServerLevel world,
        List<BlockPos> positions,
        BlockState state,
        ProgressCallback progress
    );
}
```

### 5. GUI System

#### VaultConfigScreen
```java
public class VaultConfigScreen extends Screen {
    private final VaultConfiguration config;
    private final Screen parent;
    
    // Widgets
    private NumericInputWidget keystoneHeightInput;
    private NumericInputWidget perimeterHeightInput;
    private NumericInputWidget ribThicknessInput;
    private BlockSelectorWidget ribMaterialSelector;
    private BlockSelectorWidget webbingMaterialSelector;
    private Button generateButton;
    private CornerDisplayWidget cornerDisplay;
    
    @Override
    protected void init() {
        // Inicializar widgets usando Fabric Screen API
        // Posicionar elementos en grid layout
        // Configurar callbacks de validación
    }
    
    private void onGenerateClicked() {
        // Validar configuración
        // Enviar packet al servidor para iniciar generación
        // Cerrar GUI
    }
}
```

#### BlockSelectorWidget
```java
public class BlockSelectorWidget extends AbstractWidget {
    private Block selectedBlock;
    private List<Block> availableBlocks;
    
    /**
     * Widget personalizado para seleccionar bloques.
     * Muestra una lista filtrada de bloques sólidos colocables.
     * Incluye preview visual del bloque seleccionado.
     */
    public BlockSelectorWidget(int x, int y, int width, int height);
    
    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float delta);
    
    private List<Block> getPlaceableBlocks() {
        // Filtrar bloques del registro que sean:
        // - Sólidos
        // - Colocables
        // - No aire, agua, lava
    }
}
```

### 6. Command System

#### GothicVaultCommand
```java
public class GothicVaultCommand {
    /**
     * Registra el comando /gothicvault con subcomandos.
     * 
     * Sintaxis:
     * /gothicvault setcorner <A|B|C|D>
     * /gothicvault config <parameter> <value>
     * /gothicvault generate
     * /gothicvault clear
     */
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher);
    
    private static int setCorner(CommandContext<ServerCommandSource> context);
    private static int setConfig(CommandContext<ServerCommandSource> context);
    private static int generate(CommandContext<ServerCommandSource> context);
}
```

## Data Models

### Corner Point Selection State
```java
public class CornerSelectionState {
    private final Map<UUID, Map<Corner, BlockPos>> playerSelections;
    
    public enum Corner { A, B, C, D }
    
    public void setCorner(UUID playerId, Corner corner, BlockPos pos);
    public Optional<BlockPos> getCorner(UUID playerId, Corner corner);
    public boolean isComplete(UUID playerId);
    public void clear(UUID playerId);
}
```

### Generation Result
```java
public class GenerationResult {
    private final boolean success;
    private final int blocksPlaced;
    private final long durationMs;
    private final Optional<String> errorMessage;
    
    public static GenerationResult success(int blocks, long duration);
    public static GenerationResult failure(String error);
}
```

### Validation Result
```java
public class ValidationResult {
    private final boolean valid;
    private final List<String> errors;
    private final List<String> warnings;
    
    public boolean isValid();
    public List<String> getErrors();
    public List<String> getWarnings();
}
```

## Error Handling

### Validation Errors

1. **Incomplete Configuration**
   - Error: "Faltan esquinas por seleccionar"
   - Action: Deshabilitar botón de generación

2. **Invalid Height Parameters**
   - Error: "La altura de la clave debe ser mayor que la altura del perímetro"
   - Action: Mostrar warning en GUI

3. **Degenerate Geometry**
   - Error: "Las esquinas forman una geometría inválida (colineales o muy cercanas)"
   - Action: Rechazar generación, mostrar error

4. **World Boundary Violation**
   - Error: "La estructura excede los límites del mundo"
   - Action: Rechazar generación, mostrar error

### Runtime Errors

1. **Chunk Loading Failure**
   - Handling: Reintentar carga de chunk hasta 3 veces
   - Fallback: Omitir bloques en chunks no cargables, continuar

2. **Block Placement Failure**
   - Handling: Registrar error, continuar con bloques restantes
   - Logging: Log detallado para debugging

3. **Permission Denial**
   - Handling: Verificar permisos antes de colocar
   - Action: Mostrar mensaje de error al jugador

4. **Out of Memory**
   - Prevention: Limitar tamaño máximo de estructura
   - Handling: Cancelar generación, liberar recursos

## Testing Strategy

### Unit Testing

**Framework**: JUnit 5 + Mockito

**Test Coverage Areas**:

1. **Geometry Calculations**
   - Test parabolic arc formula with known values
   - Test bilinear interpolation with corner cases
   - Test point-in-quadrilateral detection
   - Test rib thickening algorithm

2. **Validation Logic**
   - Test configuration validation rules
   - Test geometry validity checks
   - Test boundary condition detection

3. **Configuration Management**
   - Test save/load operations
   - Test default value initialization
   - Test per-player isolation

**Example Unit Tests**:
```java
@Test
void testParabolicArcHeight() {
    ParabolicArc arc = new ParabolicArc();
    // At t=0.5, height should be maximum (h)
    assertEquals(10.0, arc.getHeightAt(0.5, 10.0), 0.001);
    // At t=0 and t=1, height should be 0
    assertEquals(0.0, arc.getHeightAt(0.0, 10.0), 0.001);
    assertEquals(0.0, arc.getHeightAt(1.0, 10.0), 0.001);
}

@Test
void testBilinearInterpolation() {
    BilinearInterpolator interp = new BilinearInterpolator();
    BlockPos a = new BlockPos(0, 0, 0);
    BlockPos b = new BlockPos(10, 0, 0);
    BlockPos c = new BlockPos(10, 10, 10);
    BlockPos d = new BlockPos(0, 10, 10);
    
    // Center point should average all corners
    Vec2 center = new Vec2(5, 5);
    double height = interp.interpolateHeight(center, a, b, c, d);
    assertEquals(5.0, height, 0.001);
}

@Test
void testConfigurationValidation() {
    VaultConfiguration config = new VaultConfiguration();
    config.setKeystoneHeight(5);
    config.setPerimeterHeight(10);
    
    ValidationResult result = config.validate();
    assertFalse(result.isValid());
    assertTrue(result.getErrors().contains(
        "Keystone height must be greater than perimeter height"
    ));
}
```

### Integration Testing

**Framework**: Fabric Test Mod + JUnit

**Test Scenarios**:

1. **End-to-End Generation**
   - Create test world
   - Configure vault parameters
   - Execute generation
   - Verify block placement
   - Verify structure integrity

2. **GUI Interaction**
   - Open configuration screen
   - Modify parameters
   - Verify validation feedback
   - Trigger generation

3. **Command Execution**
   - Execute corner selection commands
   - Execute configuration commands
   - Execute generation command
   - Verify feedback messages

4. **Chunk Loading**
   - Generate vault spanning multiple chunks
   - Verify all chunks load correctly
   - Verify blocks placed in all chunks

### Performance Testing

**Benchmarks**:

1. **Small Vault (20x20 blocks)**
   - Target: < 1 second generation time
   - Target: < 5ms frame time impact

2. **Medium Vault (50x50 blocks)**
   - Target: < 5 seconds generation time
   - Target: < 10ms frame time impact

3. **Large Vault (100x100 blocks)**
   - Target: < 15 seconds generation time
   - Target: < 20ms frame time impact

**Performance Metrics**:
- Generation time
- Memory usage
- Frame rate impact
- Chunk loading time

### Manual Testing Checklist

- [ ] Install mod in clean Minecraft instance
- [ ] Open configuration GUI
- [ ] Select four corners in world
- [ ] Configure all parameters
- [ ] Generate small vault (verify visually)
- [ ] Generate large vault (verify performance)
- [ ] Test with irregular terrain
- [ ] Test with different block materials
- [ ] Test command interface
- [ ] Test configuration persistence
- [ ] Test error messages
- [ ] Test with world protection plugins

## Deployment and Distribution

### Build Configuration

**build.gradle**:
```gradle
plugins {
    id 'fabric-loom' version '1.9+'
    id 'maven-publish'
}

version = project.mod_version
group = project.maven_group

dependencies {
    minecraft "com.mojang:minecraft:26.1.2"
    mappings "net.fabricmc:yarn:26.1.2+build.1:v2"
    modImplementation "net.fabricmc:fabric-loader:0.16.0"
    modImplementation "net.fabricmc.fabric-api:fabric-api:0.146.1+26.1.2"
    
    // Cloth Config for GUI
    modImplementation "me.shedaniel.cloth:cloth-config-fabric:15.0.140"
}
```

### Distribution Channels

1. **Modrinth** (Primary)
   - Modern platform with good API
   - Popular in Fabric community

2. **CurseForge** (Secondary)
   - Largest mod repository
   - Wide user base

3. **GitHub Releases** (Tertiary)
   - Direct download option
   - Source code access

### Version Numbering

Format: `MAJOR.MINOR.PATCH`
- MAJOR: Breaking changes to API or configuration
- MINOR: New features, non-breaking changes
- PATCH: Bug fixes, performance improvements

Initial release: `1.0.0`

## Future Enhancements

### Phase 2 Features (Post-MVP)

1. **Additional Vault Types**
   - Sexpartite vaults (6-part)
   - Fan vaults
   - Barrel vaults

2. **Advanced Customization**
   - Custom arc profiles (catenary, elliptical)
   - Decorative elements (bosses, corbels)
   - Texture variation

3. **Structure Library**
   - Save/load vault templates
   - Share designs with other players
   - Import/export to schematic format

4. **Multiplayer Enhancements**
   - Collaborative corner selection
   - Permission system integration
   - Server-side configuration presets

5. **Performance Optimizations**
   - GPU-accelerated geometry calculation
   - Parallel block placement
   - Incremental generation with preview

### Technical Debt to Address

1. **Localization**: Add i18n support for all UI strings
2. **Accessibility**: Improve keyboard navigation in GUI
3. **Documentation**: Create in-game tutorial system
4. **Telemetry**: Add optional usage analytics for improvement

## Appendix

### Mathematical Formulas

#### Parabolic Arc Formula
```
height(t) = 4 * h * t * (1 - t)
where:
  t ∈ [0, 1] = normalized position along arc
  h = maximum arc height
```

#### Bilinear Interpolation Formula
```
Y(u, v) = (1-u)(1-v)Y_A + u(1-v)Y_B + (1-u)vY_C + uvY_D
where:
  (u, v) ∈ [0, 1]² = parametric coordinates
  Y_A, Y_B, Y_C, Y_D = corner heights
```

#### Point-in-Quadrilateral Test
```
For point P and quadrilateral ABCD:
P is inside if:
  cross(AB, AP) > 0 AND
  cross(BC, BP) > 0 AND
  cross(CD, CP) > 0 AND
  cross(DA, DP) > 0
```

### References

- [Fabric Documentation](https://fabricmc.net/develop/)
- [Minecraft Wiki - Modding](https://minecraft.wiki/w/Tutorials/Creating_a_mod)
- [Gothic Architecture - Vault Systems](https://en.wikipedia.org/wiki/Rib_vault)
- [Cloth Config API](https://www.curseforge.com/minecraft/mc-mods/cloth-config)
