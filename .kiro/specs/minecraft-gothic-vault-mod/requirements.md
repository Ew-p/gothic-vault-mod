# Requirements Document

## Introduction

Este documento especifica los requisitos para un mod de Minecraft Java Edition 1.26.1.2 que genera bóvedas góticas de crucería cuadripartita. El mod permite a los jugadores crear estructuras arquitectónicas góticas complejas mediante la configuración de cuatro puntos de esquina y parámetros de altura, generando automáticamente nervios estructurales, arcos parabólicos y plementos utilizando bloques existentes del juego.

## Glossary

- **Mod**: Modificación del código de Minecraft que añade funcionalidad al juego
- **Vault_Generator**: Sistema que calcula y coloca bloques para formar la bóveda gótica
- **Gothic_Vault**: Estructura arquitectónica con nervios diagonales y perimetrales que soportan plementos curvos
- **Corner_Point**: Uno de los cuatro puntos (A, B, C, D) que definen las esquinas de la bóveda
- **Rib**: Nervio estructural de la bóveda (diagonal o perimetral)
- **Webbing**: Plementos o superficie curva entre los nervios
- **Keystone_Height**: Altura de la clave (punto más alto en el centro de la bóveda)
- **Perimeter_Height**: Altura de los arcos en el perímetro de la bóveda
- **Configuration_GUI**: Interfaz gráfica in-game para configurar parámetros de la bóveda
- **Corner_Selector**: Herramienta o mecanismo para seleccionar las posiciones de las esquinas
- **Parabolic_Arc**: Curva parabólica calculada con la fórmula 4 * h * t * (1 - t)
- **Bilinear_Interpolation**: Método matemático para calcular alturas intermedias entre cuatro puntos
- **Block_Placement**: Operación de colocar un bloque en coordenadas específicas del mundo

## Requirements

### Requirement 1: Mod Initialization and Compatibility

**User Story:** Como jugador de Minecraft, quiero instalar el mod en la versión 1.26.1.2, para que pueda generar bóvedas góticas sin conflictos con el juego base.

#### Acceptance Criteria

1. THE Mod SHALL initialize successfully on Minecraft Java Edition version 1.26.1.2
2. THE Mod SHALL use Fabric or Forge modloader (whichever is more appropriate for version 1.26.1.2)
3. WHEN the game starts with the mod installed, THE Mod SHALL register all necessary commands and items without errors
4. THE Mod SHALL NOT add new block types or mob types to the game
5. THE Mod SHALL only use existing Minecraft blocks for structure generation

### Requirement 2: Corner Point Selection

**User Story:** Como jugador, quiero seleccionar cuatro puntos de esquina en el mundo, para que defina dónde se generará la bóveda.

#### Acceptance Criteria

1. THE Corner_Selector SHALL allow players to select exactly four Corner_Points (A, B, C, D)
2. WHEN a player selects a Corner_Point, THE Corner_Selector SHALL record the X, Y, and Z coordinates
3. THE Corner_Selector SHALL provide visual feedback showing which corners have been selected
4. THE Corner_Selector SHALL allow players to clear and reselect corners before generation
5. WHEN all four Corner_Points are selected, THE Corner_Selector SHALL enable the generation option

### Requirement 3: Configuration Interface

**User Story:** Como jugador, quiero configurar los parámetros de la bóveda mediante una interfaz gráfica, para que pueda personalizar la estructura sin editar archivos.

#### Acceptance Criteria

1. THE Configuration_GUI SHALL display input fields for Keystone_Height
2. THE Configuration_GUI SHALL display input fields for Perimeter_Height
3. THE Configuration_GUI SHALL display input fields for Rib thickness (in blocks)
4. THE Configuration_GUI SHALL provide a block selector for Rib material
5. THE Configuration_GUI SHALL provide a block selector for Webbing material
6. THE Configuration_GUI SHALL provide a toggle to enable or disable Webbing generation
7. WHEN a player opens the Configuration_GUI, THE Configuration_GUI SHALL display current parameter values
8. WHEN a player modifies parameters, THE Configuration_GUI SHALL validate numeric inputs are positive integers
9. THE Configuration_GUI SHALL provide a "Generate Vault" button that triggers vault creation

### Requirement 4: Parabolic Arc Calculation

**User Story:** Como desarrollador del sistema, quiero calcular arcos parabólicos precisos, para que los nervios y arcos de la bóveda tengan forma arquitectónicamente correcta.

#### Acceptance Criteria

1. THE Vault_Generator SHALL calculate parabolic arcs using the formula: height = 4 * h * t * (1 - t), where h is arc height and t is normalized position [0,1]
2. WHEN generating a Rib between two Corner_Points, THE Vault_Generator SHALL apply the Parabolic_Arc formula
3. WHEN generating perimeter arcs, THE Vault_Generator SHALL use Perimeter_Height as the h parameter
4. WHEN generating diagonal ribs, THE Vault_Generator SHALL calculate appropriate height based on Keystone_Height
5. FOR ALL arc calculations, THE Vault_Generator SHALL sample at least 20 points per arc to ensure smooth curves

### Requirement 5: Bilinear Interpolation for Webbing

**User Story:** Como desarrollador del sistema, quiero calcular alturas intermedias para los plementos, para que la superficie de la bóveda sea suave y continua.

#### Acceptance Criteria

1. THE Vault_Generator SHALL use Bilinear_Interpolation to calculate heights for Webbing blocks
2. WHEN calculating a Webbing block position, THE Vault_Generator SHALL interpolate based on the four Corner_Points
3. THE Vault_Generator SHALL support irregular terrain where each Corner_Point has different Y coordinates
4. FOR ALL Webbing positions, THE Vault_Generator SHALL ensure calculated heights create a smooth dome surface

### Requirement 6: Rib Structure Generation

**User Story:** Como jugador, quiero que la bóveda tenga nervios estructurales visibles, para que la estructura sea arquitectónicamente auténtica.

#### Acceptance Criteria

1. THE Vault_Generator SHALL generate four diagonal Ribs connecting opposite Corner_Points (A-C and B-D)
2. THE Vault_Generator SHALL generate four perimeter Ribs connecting adjacent Corner_Points (A-B, B-C, C-D, D-A)
3. WHEN generating Ribs, THE Vault_Generator SHALL use the configured Rib material block
4. WHEN generating Ribs, THE Vault_Generator SHALL apply the configured Rib thickness
5. THE Vault_Generator SHALL ensure diagonal Ribs intersect at the center keystone position
6. WHEN Rib thickness is greater than 1, THE Vault_Generator SHALL expand Ribs symmetrically around the centerline

### Requirement 7: Webbing Generation

**User Story:** Como jugador, quiero que la bóveda tenga plementos entre los nervios, para que la estructura tenga una superficie completa.

#### Acceptance Criteria

1. WHERE Webbing generation is enabled, THE Vault_Generator SHALL fill areas between Ribs with Webbing blocks
2. WHERE Webbing generation is enabled, THE Vault_Generator SHALL use the configured Webbing material block
3. THE Vault_Generator SHALL NOT place Webbing blocks where Ribs already exist
4. WHERE Webbing generation is disabled, THE Vault_Generator SHALL generate only Ribs
5. WHEN generating Webbing, THE Vault_Generator SHALL create a smooth curved surface using Bilinear_Interpolation

### Requirement 8: Real-Time Structure Generation

**User Story:** Como jugador, quiero que la bóveda se genere en tiempo real cuando confirmo la configuración, para que pueda ver el resultado inmediatamente.

#### Acceptance Criteria

1. WHEN a player clicks "Generate Vault" in the Configuration_GUI, THE Vault_Generator SHALL begin Block_Placement immediately
2. THE Vault_Generator SHALL complete generation within 10 seconds for vaults up to 50x50 blocks
3. WHEN generation is in progress, THE Vault_Generator SHALL provide visual progress feedback to the player
4. IF generation fails due to world constraints, THEN THE Vault_Generator SHALL display an error message explaining the failure
5. WHEN generation completes successfully, THE Vault_Generator SHALL notify the player

### Requirement 9: World Integration and Block Placement

**User Story:** Como jugador, quiero que la bóveda se integre correctamente en el mundo, para que no cause problemas con bloques existentes.

#### Acceptance Criteria

1. WHEN placing blocks, THE Vault_Generator SHALL replace existing blocks at target positions
2. THE Vault_Generator SHALL NOT place blocks outside the world boundaries
3. THE Vault_Generator SHALL handle block placement in loaded chunks only
4. IF a target chunk is not loaded, THEN THE Vault_Generator SHALL load the chunk before Block_Placement
5. THE Vault_Generator SHALL respect world protection plugins and permissions

### Requirement 10: Configuration Persistence

**User Story:** Como jugador, quiero que mis configuraciones se guarden, para que no tenga que reconfigurar los parámetros cada vez.

#### Acceptance Criteria

1. WHEN a player modifies configuration parameters, THE Mod SHALL save the configuration to a local file
2. WHEN a player opens the Configuration_GUI, THE Mod SHALL load previously saved configuration values
3. THE Mod SHALL store separate configurations per player profile
4. THE Mod SHALL provide default values for first-time users (Keystone_Height: 10, Perimeter_Height: 5, Rib thickness: 1)

### Requirement 11: Error Handling and Validation

**User Story:** Como jugador, quiero recibir mensajes claros cuando algo sale mal, para que pueda corregir el problema.

#### Acceptance Criteria

1. IF fewer than four Corner_Points are selected, THEN THE Configuration_GUI SHALL disable the "Generate Vault" button
2. IF Keystone_Height is less than Perimeter_Height, THEN THE Configuration_GUI SHALL display a warning message
3. IF Corner_Points form a degenerate shape (collinear or too close), THEN THE Vault_Generator SHALL display an error and refuse generation
4. IF Block_Placement fails for any block, THEN THE Vault_Generator SHALL log the error and continue with remaining blocks
5. WHEN any error occurs, THE Mod SHALL display user-friendly error messages in the game chat

### Requirement 12: Performance Optimization

**User Story:** Como jugador, quiero que la generación de bóvedas no cause lag, para que mi experiencia de juego no se vea afectada.

#### Acceptance Criteria

1. THE Vault_Generator SHALL generate structures without causing frame rate drops below 30 FPS on minimum system requirements
2. THE Vault_Generator SHALL use batch Block_Placement operations when possible
3. THE Vault_Generator SHALL limit calculations to necessary blocks only (no redundant calculations)
4. WHEN generating large vaults (>1000 blocks), THE Vault_Generator SHALL process blocks in chunks to avoid freezing the game
5. THE Vault_Generator SHALL release memory resources after generation completes

### Requirement 13: Command Interface (Alternative to GUI)

**User Story:** Como jugador avanzado, quiero poder generar bóvedas mediante comandos, para que pueda automatizar o script la generación.

#### Acceptance Criteria

1. THE Mod SHALL register a command `/gothicvault` for vault operations
2. THE Mod SHALL provide subcommands for setting Corner_Points: `/gothicvault setcorner <A|B|C|D>`
3. THE Mod SHALL provide subcommands for configuration: `/gothicvault config <parameter> <value>`
4. THE Mod SHALL provide a generation subcommand: `/gothicvault generate`
5. WHEN a command is executed successfully, THE Mod SHALL send confirmation feedback to the player
6. IF a command has invalid syntax, THEN THE Mod SHALL display usage help

### Requirement 14: Coordinate System and Orientation

**User Story:** Como jugador, quiero que la bóveda se oriente correctamente según los puntos que selecciono, para que pueda controlar la dirección de la estructura.

#### Acceptance Criteria

1. THE Vault_Generator SHALL treat Corner_Points A and C as opposite diagonal corners
2. THE Vault_Generator SHALL treat Corner_Points B and D as opposite diagonal corners
3. THE Vault_Generator SHALL calculate the center keystone position as the average of all four Corner_Points in X and Z
4. THE Vault_Generator SHALL calculate the keystone Y coordinate based on the maximum Corner_Point Y plus Keystone_Height
5. THE Vault_Generator SHALL support non-axis-aligned vaults (corners not aligned to cardinal directions)

### Requirement 15: Material Selection Validation

**User Story:** Como jugador, quiero que el mod valide los bloques que selecciono, para que no cause errores al generar la estructura.

#### Acceptance Criteria

1. THE Configuration_GUI SHALL display only placeable solid blocks in material selectors
2. THE Configuration_GUI SHALL exclude air, water, lava, and non-solid blocks from material selection
3. WHEN a player selects a block material, THE Configuration_GUI SHALL display a preview of the selected block
4. THE Mod SHALL provide sensible defaults (Ribs: stone bricks, Webbing: smooth stone)
5. THE Configuration_GUI SHALL allow players to select any valid block from the Minecraft block registry

