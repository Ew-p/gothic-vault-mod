# Implementation Plan: Minecraft Gothic Vault Mod

## Overview

Este plan de implementación desglosa el desarrollo del mod de bóvedas góticas en tareas incrementales y ejecutables. El enfoque prioriza la implementación de algoritmos geométricos core primero, seguido por la integración con Minecraft, GUI, y finalmente comandos y optimizaciones.

**Tecnologías**: Minecraft Java Edition 26.1.2, Fabric Loader 0.16.0, Fabric API 0.146.1+26.1.2, Java 21, Gradle 8.x

**Estrategia de implementación**: Cada tarea construye sobre las anteriores, validando funcionalidad core tempranamente mediante código ejecutable antes de añadir capas de UI y comandos.

## Tasks

- [x] 1. Setup del proyecto y estructura básica
  - Crear proyecto Gradle con Loom plugin para Fabric
  - Configurar `build.gradle` con dependencias: Fabric API 0.146.1+26.1.2, Cloth Config API 15.0.140
  - Crear estructura de paquetes: `com.gothicvault.mod/{client,common,GothicVaultMod.java}`
  - Crear archivos de metadatos: `fabric.mod.json` con entrypoints y dependencias
  - Configurar `gradle.properties` con versiones de Minecraft 26.1.2 y Java 21
  - Verificar que el mod compila y carga en Minecraft sin errores
  - _Requirements: 1.1, 1.2, 1.3_

- [x] 2. Implementar sistema de configuración y modelos de datos
  - [x] 2.1 Crear modelo de datos VaultConfiguration
    - Implementar clase `VaultConfiguration.java` con campos: cornerA/B/C/D (BlockPos), keystoneHeight, perimeterHeight, ribMaterial, webbingMaterial, ribThickness, generateWebbing
    - Implementar métodos `isComplete()` y `validate()` que retornan ValidationResult
    - Añadir valores por defecto: keystoneHeight=10, perimeterHeight=5, ribThickness=1, ribMaterial=STONE_BRICKS, webbingMaterial=SMOOTH_STONE
    - _Requirements: 3.1, 3.2, 3.3, 3.4, 3.5, 3.6, 10.4, 15.4_

  - [x] 2.2 Crear modelo ValidationResult
    - Implementar clase `ValidationResult.java` con campos: valid (boolean), errors (List<String>), warnings (List<String>)
    - Implementar métodos `isValid()`, `getErrors()`, `getWarnings()`
    - _Requirements: 11.1, 11.2, 11.3_

  - [x] 2.3 Implementar ConfigManager para persistencia
    - Crear clase `ConfigManager.java` que gestiona guardado/carga de configuraciones por jugador (UUID)
    - Implementar `loadConfig(UUID)` que lee desde `config/gothicvault/<uuid>.json`
    - Implementar `saveConfig(UUID, VaultConfiguration)` que serializa a JSON
    - Implementar `getDefaults()` que retorna configuración con valores por defecto
    - _Requirements: 10.1, 10.2, 10.3, 10.4_

  - [x] 2.4 Crear CornerSelectionState para gestión de esquinas
    - Implementar clase `CornerSelectionState.java` con Map<UUID, Map<Corner, BlockPos>>
    - Implementar enum `Corner { A, B, C, D }`
    - Implementar métodos: `setCorner()`, `getCorner()`, `isComplete()`, `clear()`
    - _Requirements: 2.1, 2.2, 2.4_

- [-] 3. Implementar algoritmos geométricos core
  - [x] 3.1 Implementar ParabolicArc para cálculo de arcos
    - Crear clase `ParabolicArc.java` en paquete `common.geometry`
    - Implementar método `getHeightAt(double t, double arcHeight)` usando fórmula: `4 * h * t * (1 - t)`
    - Implementar método `calculateArc(BlockPos start, BlockPos end, double arcHeight, int samples)` que retorna List<BlockPos>
    - Generar mínimo 20 puntos por arco interpolando linealmente en XZ y aplicando fórmula parabólica en Y
    - _Requirements: 4.1, 4.2, 4.5_

  - [ ]* 3.2 Escribir tests unitarios para ParabolicArc
    - Verificar que en t=0.5, altura es máxima (h)
    - Verificar que en t=0 y t=1, altura es 0
    - Verificar que arco genera exactamente el número de samples solicitado
    - _Requirements: 4.1_

  - [x] 3.3 Implementar BilinearInterpolator para superficies
    - Crear clase `BilinearInterpolator.java` en paquete `common.geometry`
    - Implementar método `worldToParametric(Vec2 point, BlockPos[] corners)` que convierte (x,z) a (u,v) ∈ [0,1]²
    - Implementar método `interpolateHeight(Vec2 point, BlockPos cornerA, BlockPos cornerB, BlockPos cornerC, BlockPos cornerD)` usando fórmula: `Y = (1-u)(1-v)Y_A + u(1-v)Y_B + (1-u)vY_C + uvY_D`
    - _Requirements: 5.1, 5.2, 5.3, 5.4_

  - [ ]* 3.4 Escribir tests unitarios para BilinearInterpolator
    - Verificar que punto central promedia las cuatro esquinas
    - Verificar que esquinas retornan sus propias alturas
    - Verificar interpolación con terreno irregular (Y diferentes en cada esquina)
    - _Requirements: 5.1, 5.3_

  - [x] 3.5 Implementar GeometryUtils con funciones auxiliares
    - Crear clase `GeometryUtils.java` en paquete `common.geometry`
    - Implementar `isPointInQuadrilateral(Vec2 point, BlockPos[] corners)` usando test de producto cruzado
    - Implementar `calculateBoundingBox(BlockPos[] corners)` que retorna BoundingBox
    - Implementar `thickenLine(List<BlockPos> centerline, int thickness)` que expande simétricamente en XZ
    - _Requirements: 6.6, 7.3_

  - [ ]* 3.6 Escribir tests unitarios para GeometryUtils
    - Verificar detección de punto dentro/fuera de cuadrilátero
    - Verificar cálculo de bounding box con esquinas arbitrarias
    - Verificar engrosamiento de línea con thickness=1,2,3
    - _Requirements: 6.6_

- [ ] 4. Checkpoint - Validar algoritmos geométricos
  - Ejecutar todos los tests unitarios de geometría
  - Verificar que ParabolicArc, BilinearInterpolator y GeometryUtils funcionan correctamente
  - Ensure all tests pass, ask the user if questions arise.

- [x] 5. Implementar generadores de estructura
  - [x] 5.1 Implementar RibGenerator para nervios
    - Crear clase `RibGenerator.java` en paquete `common.geometry`
    - Implementar `generateRibs(VaultConfiguration config, GenerationContext context)` que retorna List<BlockPos>
    - Generar 4 nervios diagonales: A-C y B-D usando ParabolicArc con altura calculada desde keystoneHeight
    - Generar 4 nervios perimetrales: A-B, B-C, C-D, D-A usando ParabolicArc con perimeterHeight
    - Aplicar engrosamiento usando `GeometryUtils.thickenLine()` según ribThickness
    - Asegurar que nervios diagonales se intersectan en el keystone
    - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5, 6.6, 4.3, 4.4_

  - [ ]* 5.2 Escribir tests unitarios para RibGenerator
    - Verificar que genera exactamente 8 nervios (4 diagonales + 4 perimetrales)
    - Verificar que nervios diagonales pasan por el centro
    - Verificar que engrosamiento se aplica correctamente
    - _Requirements: 6.1, 6.2, 6.6_

  - [x] 5.3 Implementar WebbingGenerator para plementos
    - Crear clase `WebbingGenerator.java` en paquete `common.geometry`
    - Implementar `generateWebbing(VaultConfiguration config, GenerationContext context, Set<BlockPos> ribPositions)` que retorna List<BlockPos>
    - Iterar sobre todos los puntos (x,z) dentro del bounding box
    - Filtrar puntos usando `isPointInQuadrilateral()`
    - Excluir posiciones que colisionan con nervios (verificar contra ribPositions)
    - Calcular altura base usando BilinearInterpolator
    - Aplicar curvatura parabólica adicional para crear superficie de domo
    - _Requirements: 7.1, 7.2, 7.3, 7.4, 7.5, 5.1, 5.2, 5.4_

  - [ ]* 5.4 Escribir tests unitarios para WebbingGenerator
    - Verificar que no genera bloques donde hay nervios
    - Verificar que solo genera dentro del cuadrilátero
    - Verificar que superficie es continua (sin huecos)
    - _Requirements: 7.3, 7.4_

  - [x] 5.5 Implementar GenerationContext para estado de generación
    - Crear clase `GenerationContext.java` en paquete `common.generator`
    - Almacenar: world (ServerLevel), config (VaultConfiguration), keystonePos (BlockPos), playerId (UUID)
    - Implementar `getBoundingBox()` que calcula y cachea el bounding box
    - Implementar `getAffectedChunks()` que calcula y cachea Set<ChunkPos> afectados
    - Implementar `calculateKeystonePosition()` que calcula centro (promedio XZ de esquinas) y altura (max Y + keystoneHeight)
    - _Requirements: 14.3, 14.4_

- [ ] 6. Implementar sistema de validación
  - [ ] 6.1 Crear InputValidator para validación de configuración
    - Crear clase `InputValidator.java` en paquete `common.validation`
    - Implementar `validateConfiguration(VaultConfiguration config)` que retorna ValidationResult
    - Validar que las 4 esquinas están definidas (no null)
    - Validar que keystoneHeight > perimeterHeight (error si no cumple)
    - Validar que keystoneHeight y perimeterHeight son positivos
    - Validar que ribThickness >= 1
    - _Requirements: 11.1, 11.2, 3.8_

  - [ ] 6.2 Crear GeometryValidator para validación geométrica
    - Crear clase `GeometryValidator.java` en paquete `common.validation`
    - Implementar `validateGeometry(BlockPos[] corners)` que retorna ValidationResult
    - Detectar esquinas colineales (producto cruzado cercano a 0)
    - Detectar esquinas muy cercanas (distancia < 3 bloques)
    - Detectar geometría degenerada (área < 9 bloques²)
    - _Requirements: 11.3_

  - [ ] 6.3 Crear WorldValidator para validación de mundo
    - Crear clase `WorldValidator.java` en paquete `common.world`
    - Implementar `validateWorldBounds(ServerLevel world, BoundingBox box)` que retorna ValidationResult
    - Verificar que bounding box no excede límites del mundo (Y: -64 a 320 en 1.18+)
    - Verificar que estructura no es excesivamente grande (máximo 100x100x100)
    - _Requirements: 11.4, 9.2_

  - [ ]* 6.4 Escribir tests de integración para validadores
    - Verificar rechazo de configuración incompleta
    - Verificar rechazo de geometría degenerada
    - Verificar rechazo de estructura fuera de límites
    - _Requirements: 11.1, 11.2, 11.3_

- [-] 7. Implementar sistema de colocación de bloques
  - [x] 7.1 Implementar ChunkLoader para gestión de chunks
    - Crear clase `ChunkLoader.java` en paquete `common.world`
    - Implementar `ensureChunksLoaded(ServerLevel world, Set<ChunkPos> chunks, ChunkLoadCallback callback)` usando sistema de tickets de Minecraft
    - Implementar `releaseChunks(ServerLevel world, Set<ChunkPos> chunks)` para liberar tickets
    - _Requirements: 9.4, 12.5_

  - [x] 7.2 Implementar BlockPlacer para colocación básica
    - Crear clase `BlockPlacer.java` en paquete `common.world`
    - Implementar `placeBlock(ServerLevel world, BlockPos pos, BlockState state, UUID playerId)` que retorna boolean
    - Verificar permisos del jugador antes de colocar (integración con Fabric Permissions API si disponible)
    - Usar `world.setBlock(pos, state, Block.UPDATE_CLIENTS)` para colocación
    - Manejar excepciones y retornar false en caso de fallo
    - _Requirements: 9.1, 9.2, 9.5, 11.4_

  - [ ] 7.3 Implementar BatchPlacer para colocación optimizada
    - Crear clase `BatchPlacer.java` en paquete `common.world`
    - Implementar `placeAsync(ServerLevel world, List<BlockPos> positions, BlockState state, ProgressCallback progress)` que coloca bloques en batches
    - Procesar 100 bloques por tick del servidor para evitar lag
    - Agrupar bloques por chunk para mejor localidad de caché
    - Invocar callback de progreso cada batch
    - _Requirements: 12.1, 12.2, 12.4, 8.3_

  - [ ] 7.4 Implementar BlockPlacer.placeBatch para operaciones batch
    - Implementar `placeBatch(ServerLevel world, Map<BlockPos, BlockState> blocks, UUID playerId)` que retorna PlacementResult
    - Agrupar bloques por chunk
    - Asegurar chunks cargados usando ChunkLoader
    - Delegar colocación individual a `placeBlock()`
    - Registrar errores pero continuar con bloques restantes
    - _Requirements: 9.1, 9.3, 9.4, 11.4, 12.2_

- [-] 8. Implementar coordinador de generación
  - [x] 8.1 Crear modelo GenerationResult
    - Crear clase `GenerationResult.java` en paquete `common.generator`
    - Implementar campos: success (boolean), blocksPlaced (int), durationMs (long), errorMessage (Optional<String>)
    - Implementar métodos estáticos: `success(int blocks, long duration)` y `failure(String error)`
    - _Requirements: 8.5_

  - [ ] 8.2 Crear ProgressTracker para reporte de progreso
    - Crear clase `ProgressTracker.java` en paquete `common.generator`
    - Implementar callback para actualizar progreso: `onProgress(int current, int total)`
    - Enviar mensajes de chat al jugador con porcentaje completado
    - _Requirements: 8.3_

  - [x] 8.3 Implementar VaultGenerator como coordinador principal
    - Crear clase `VaultGenerator.java` en paquete `common.generator`
    - Implementar `generateVault(ServerLevel world, VaultConfiguration config, UUID playerId)` que retorna CompletableFuture<GenerationResult>
    - Flujo: 1) Validar config con InputValidator, 2) Validar geometría con GeometryValidator, 3) Crear GenerationContext, 4) Validar límites con WorldValidator, 5) Generar nervios con RibGenerator, 6) Generar plementos con WebbingGenerator (si habilitado), 7) Colocar bloques con BatchPlacer, 8) Retornar GenerationResult
    - Ejecutar generación de forma asíncrona usando CompletableFuture para no bloquear servidor
    - Medir tiempo de generación y reportar en resultado
    - _Requirements: 8.1, 8.2, 8.4, 8.5, 12.3_

  - [ ]* 8.4 Escribir tests de integración para VaultGenerator
    - Crear mundo de test con Fabric Test Mod
    - Configurar vault pequeño (10x10)
    - Ejecutar generación completa
    - Verificar que bloques se colocaron correctamente
    - Verificar que nervios y plementos están presentes
    - _Requirements: 8.1, 8.2, 8.5_

- [ ] 9. Checkpoint - Validar generación core
  - Ejecutar tests de integración de VaultGenerator
  - Verificar que generación completa funciona end-to-end
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 10. Implementar GUI de configuración
  - [ ] 10.1 Crear widgets personalizados
    - Crear clase `NumericInputWidget.java` en paquete `client.gui.widgets` que extiende AbstractWidget
    - Implementar validación en tiempo real (solo números positivos)
    - Crear clase `BlockSelectorWidget.java` que muestra lista filtrada de bloques sólidos colocables
    - Implementar preview visual del bloque seleccionado usando renderizado de item
    - Crear clase `CornerDisplayWidget.java` que muestra estado de selección de esquinas (A/B/C/D)
    - _Requirements: 3.1, 3.2, 3.3, 3.4, 3.5, 3.8, 15.1, 15.3_

  - [ ] 10.2 Implementar VaultConfigScreen principal
    - Crear clase `VaultConfigScreen.java` en paquete `client.gui` que extiende Screen
    - Inicializar widgets en método `init()`: keystoneHeightInput, perimeterHeightInput, ribThicknessInput, ribMaterialSelector, webbingMaterialSelector, webbingToggle, cornerDisplay
    - Posicionar widgets en layout de grid centrado
    - Cargar valores actuales de configuración al abrir
    - Implementar botón "Generate Vault" que valida y envía packet al servidor
    - Deshabilitar botón si configuración incompleta o inválida
    - Mostrar mensajes de error/warning en pantalla
    - _Requirements: 3.1, 3.2, 3.3, 3.4, 3.5, 3.6, 3.7, 3.8, 3.9, 11.1, 11.2_

  - [ ] 10.3 Implementar filtrado de bloques en BlockSelectorWidget
    - Filtrar bloques del registro de Minecraft: `BuiltInRegistries.BLOCK`
    - Incluir solo bloques que son: sólidos (`Block.defaultBlockState().isSolid()`), colocables, no aire/agua/lava
    - Ordenar alfabéticamente por nombre traducido
    - _Requirements: 15.1, 15.2, 15.5_

  - [ ] 10.4 Crear sistema de packets para comunicación cliente-servidor
    - Crear packet `GenerateVaultC2SPacket` que serializa VaultConfiguration
    - Registrar packet handler en servidor que invoca VaultGenerator
    - Enviar packet desde VaultConfigScreen al hacer clic en "Generate Vault"
    - _Requirements: 8.1_

- [x] 11. Implementar sistema de selección de esquinas
  - [x] 11.1 Crear CornerSelectorTool para selección in-world
    - Crear clase `CornerSelectorTool.java` en paquete `client.input`
    - Registrar keybinding para activar modo de selección (default: tecla 'G')
    - Al hacer clic derecho en un bloque en modo selección, registrar posición como próxima esquina (A→B→C→D)
    - Almacenar selecciones en CornerSelectionState
    - Enviar feedback al jugador indicando qué esquina se seleccionó
    - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5_

  - [x] 11.2 Implementar CornerHighlightRenderer para feedback visual
    - Crear clase `CornerHighlightRenderer.java` en paquete `client.gui.renderer`
    - Renderizar partículas o outlines en las posiciones de esquinas seleccionadas
    - Usar colores diferentes para cada esquina (A=rojo, B=verde, C=azul, D=amarillo)
    - Registrar renderer en evento `WorldRenderEvents.AFTER_ENTITIES`
    - _Requirements: 2.3_

  - [x] 11.3 Crear KeyBindings para atajos de teclado
    - Crear clase `KeyBindings.java` en paquete `client.input`
    - Registrar keybinding para abrir GUI de configuración (default: 'H')
    - Registrar keybinding para activar modo de selección de esquinas (default: 'G')
    - Registrar keybinding para limpiar selección (default: 'Shift+G')
    - _Requirements: 2.4_

- [x] 12. Implementar sistema de comandos
  - [x] 12.1 Implementar comando base /gothicvault
    - Crear clase `GothicVaultCommand.java` en paquete `common.command`
    - Registrar comando en `CommandRegistrationCallback` de Fabric
    - Implementar estructura de subcomandos usando `CommandDispatcher`
    - _Requirements: 13.1_

  - [x] 12.2 Implementar subcomando setcorner
    - Crear clase `SetCornerCommand.java` en paquete `common.command.subcommands`
    - Sintaxis: `/gothicvault setcorner <A|B|C|D>`
    - Obtener posición actual del jugador y registrarla como esquina especificada
    - Enviar mensaje de confirmación al jugador
    - _Requirements: 13.2, 13.5_

  - [x] 12.3 Implementar subcomando config
    - Crear clase `ConfigCommand.java` en paquete `common.command.subcommands`
    - Sintaxis: `/gothicvault config <parameter> <value>`
    - Parámetros soportados: keystoneHeight, perimeterHeight, ribThickness, ribMaterial, webbingMaterial, generateWebbing
    - Validar valores antes de aplicar
    - Enviar mensaje de confirmación o error
    - _Requirements: 13.3, 13.5_

  - [x] 12.4 Implementar subcomando generate
    - Crear clase `GenerateCommand.java` en paquete `common.command.subcommands`
    - Sintaxis: `/gothicvault generate`
    - Validar que configuración está completa
    - Invocar VaultGenerator.generateVault()
    - Enviar mensaje de inicio y completado/error
    - _Requirements: 13.4, 13.5_

  - [x] 12.5 Implementar subcomando clear
    - Añadir subcomando `clear` a GothicVaultCommand
    - Limpiar selección de esquinas del jugador
    - Enviar mensaje de confirmación
    - _Requirements: 2.4_

  - [x] 12.6 Implementar ayuda de comandos
    - Implementar mensajes de ayuda para sintaxis incorrecta
    - Mostrar lista de subcomandos disponibles al ejecutar `/gothicvault` sin argumentos
    - _Requirements: 13.6_

- [-] 13. Implementar inicialización del mod
  - [x] 13.1 Crear GothicVaultMod como entry point principal
    - Crear clase `GothicVaultMod.java` en paquete raíz
    - Implementar `ModInitializer` de Fabric
    - Registrar comandos en método `onInitialize()`
    - Inicializar ConfigManager
    - Registrar packet handlers
    - Logging de inicialización exitosa
    - _Requirements: 1.3_

  - [x] 13.2 Crear ClientModInitializer para lógica cliente
    - Crear clase `ClientModInitializer.java` en paquete `client`
    - Implementar `ClientModInitializer` de Fabric
    - Registrar keybindings
    - Registrar renderers
    - Inicializar CornerSelectionState
    - _Requirements: 1.3_

  - [x] 13.3 Configurar fabric.mod.json con metadatos
    - Definir entrypoints: main (GothicVaultMod), client (ClientModInitializer)
    - Especificar dependencias: fabricloader>=0.16.0, fabric-api>=0.146.1, minecraft=26.1.2, java>=21
    - Añadir metadatos: id, version, name, description, authors, license, icon
    - _Requirements: 1.1, 1.2_

- [ ] 14. Testing y validación final
  - [ ]* 14.1 Ejecutar suite completa de tests unitarios
    - Ejecutar todos los tests de geometría (ParabolicArc, BilinearInterpolator, GeometryUtils)
    - Ejecutar todos los tests de generadores (RibGenerator, WebbingGenerator)
    - Ejecutar todos los tests de validadores
    - Verificar cobertura de código >80%
    - _Requirements: todos_

  - [ ]* 14.2 Ejecutar tests de integración
    - Test end-to-end: selección de esquinas → configuración → generación → verificación de bloques
    - Test de GUI: abrir pantalla → modificar parámetros → validación
    - Test de comandos: ejecutar todos los subcomandos y verificar resultados
    - _Requirements: todos_

  - [ ]* 14.3 Realizar pruebas de rendimiento
    - Benchmark vault pequeño (20x20): verificar <1s generación, <5ms frame time
    - Benchmark vault mediano (50x50): verificar <5s generación, <10ms frame time
    - Benchmark vault grande (100x100): verificar <15s generación, <20ms frame time
    - Medir uso de memoria durante generación
    - _Requirements: 12.1, 12.2, 12.3, 12.4, 8.2_

  - [ ]* 14.4 Testing manual en Minecraft
    - Instalar mod en instancia limpia de Minecraft 26.1.2
    - Probar selección de esquinas con feedback visual
    - Probar GUI de configuración con todos los parámetros
    - Generar vault pequeño y verificar visualmente estructura
    - Generar vault grande y verificar rendimiento
    - Probar con terreno irregular (diferentes alturas Y)
    - Probar con diferentes materiales de bloques
    - Probar comandos CLI
    - Verificar persistencia de configuración (cerrar/abrir juego)
    - Probar mensajes de error con configuraciones inválidas
    - _Requirements: todos_

- [ ] 15. Checkpoint final - Preparación para release
  - Verificar que todos los tests pasan
  - Verificar que mod compila sin warnings
  - Verificar que mod funciona en Minecraft 26.1.2
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 16. Documentación y empaquetado
  - [ ] 16.1 Crear README.md del proyecto
    - Descripción del mod y características
    - Requisitos de instalación (Minecraft 26.1.2, Fabric Loader 0.16.0)
    - Instrucciones de uso (GUI y comandos)
    - Screenshots de ejemplo
    - Créditos y licencia

  - [ ] 16.2 Crear CHANGELOG.md
    - Documentar versión 1.0.0 con todas las características implementadas
    - Listar requisitos cumplidos

  - [ ] 16.3 Configurar build para distribución
    - Configurar tarea `remapJar` en Gradle para generar JAR final
    - Verificar que JAR incluye todas las dependencias necesarias
    - Probar JAR en instalación limpia de Minecraft

  - [ ] 16.4 Preparar assets para distribución
    - Crear icono del mod (icon.png)
    - Crear screenshots para páginas de distribución
    - Preparar descripción para Modrinth/CurseForge

## Notes

- **Tareas marcadas con `*` son opcionales** y pueden omitirse para un MVP más rápido
- **Checkpoints** aseguran validación incremental y oportunidades para feedback del usuario
- **Cada tarea referencia requisitos específicos** para trazabilidad completa
- **Tests de propiedad no incluidos**: El diseño no define propiedades de corrección universales formales, por lo que se usan tests unitarios y de integración tradicionales
- **Orden de implementación**: Core algorithms → World integration → GUI → Commands → Testing
- **Dependencias entre tareas**: Cada tarea construye sobre las anteriores; no saltar tareas sin completar dependencias

## Estimated Complexity

- **Tareas 1-4**: Baja complejidad (setup y modelos de datos)
- **Tareas 5-9**: Alta complejidad (algoritmos geométricos y generación core)
- **Tareas 10-11**: Media complejidad (GUI y selección de esquinas)
- **Tareas 12-13**: Baja complejidad (comandos e inicialización)
- **Tareas 14-16**: Media complejidad (testing y documentación)

**Tiempo estimado total**: 40-60 horas de desarrollo para implementación completa con tests
