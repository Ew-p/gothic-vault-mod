package com.gothicvault.mod.common.generator;

import com.gothicvault.mod.GothicVaultMod;
import com.gothicvault.mod.common.config.VaultConfiguration;
import com.gothicvault.mod.common.geometry.RibGenerator;
import com.gothicvault.mod.common.geometry.WebbingGenerator;
import com.gothicvault.mod.common.validation.ValidationResult;
import com.gothicvault.mod.common.world.BlockPlacer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Main coordinator for vault generation.
 * Orchestrates the entire generation process from validation to block placement.
 */
public class VaultGenerator {
    private final RibGenerator ribGenerator;
    private final WebbingGenerator webbingGenerator;
    private final BlockPlacer blockPlacer;
    
    public VaultGenerator() {
        this.ribGenerator = new RibGenerator();
        this.webbingGenerator = new WebbingGenerator();
        this.blockPlacer = new BlockPlacer();
    }
    
    /**
     * Generates a complete vault structure asynchronously.
     * 
     * Process:
     * 1. Validate configuration
     * 2. Create generation context
     * 3. Generate ribs
     * 4. Generate webbing (if enabled)
     * 5. Place blocks in batch
     * 6. Return result
     * 
     * @param world Server world
     * @param config Vault configuration
     * @param playerId UUID of player generating the vault
     * @return CompletableFuture with GenerationResult
     */
    public CompletableFuture<GenerationResult> generateVault(ServerLevel world, VaultConfiguration config, UUID playerId) {
        return CompletableFuture.supplyAsync(() -> {
            long startTime = System.currentTimeMillis();
            
            try {
                // Step 1: Validate configuration
                GothicVaultMod.LOGGER.info("Starting vault generation for player {}", playerId);
                ValidationResult validation = config.validate();
                
                if (!validation.isValid()) {
                    String errors = String.join(", ", validation.getErrors());
                    GothicVaultMod.LOGGER.error("Configuration validation failed: {}", errors);
                    return GenerationResult.failure("Invalid configuration: " + errors);
                }
                
                // Step 2: Create generation context
                GenerationContext context = new GenerationContext(world, config, playerId);
                GothicVaultMod.LOGGER.info("Keystone position: {}", context.getKeystonePosition());
                GothicVaultMod.LOGGER.info("Bounding box: {}", context.getBoundingBox());
                
                // Step 3: Generate ribs
                GothicVaultMod.LOGGER.info("Generating ribs...");
                Set<BlockPos> ribPositions = ribGenerator.generateRibs(config, context);
                GothicVaultMod.LOGGER.info("Generated {} rib blocks", ribPositions.size());
                
                // Step 4: Generate webbing (if enabled)
                Set<BlockPos> webbingPositions = Set.of();
                if (config.isGenerateWebbing()) {
                    GothicVaultMod.LOGGER.info("Generating webbing...");
                    webbingPositions = webbingGenerator.generateWebbing(config, context, ribPositions);
                    GothicVaultMod.LOGGER.info("Generated {} webbing blocks", webbingPositions.size());
                }
                
                // Step 5: Prepare blocks for placement
                Map<BlockPos, BlockState> blocksToPlace = new HashMap<>();
                
                // Add ribs
                BlockState ribState = config.getRibMaterial().defaultBlockState();
                for (BlockPos pos : ribPositions) {
                    blocksToPlace.put(pos, ribState);
                }
                
                // Add webbing
                BlockState webbingState = config.getWebbingMaterial().defaultBlockState();
                for (BlockPos pos : webbingPositions) {
                    blocksToPlace.put(pos, webbingState);
                }
                
                int totalBlocks = blocksToPlace.size();
                GothicVaultMod.LOGGER.info("Placing {} total blocks...", totalBlocks);
                
                // Step 6: Place blocks
                BlockPlacer.PlacementResult placementResult = blockPlacer.placeBatch(world, blocksToPlace, playerId);
                
                long duration = System.currentTimeMillis() - startTime;
                
                if (placementResult.getBlocksFailed() > 0) {
                    GothicVaultMod.LOGGER.warn("Placement completed with {} failures", placementResult.getBlocksFailed());
                }
                
                GothicVaultMod.LOGGER.info("Vault generation complete in {}ms", duration);
                return GenerationResult.success(placementResult.getBlocksPlaced(), duration);
                
            } catch (Exception e) {
                long duration = System.currentTimeMillis() - startTime;
                GothicVaultMod.LOGGER.error("Vault generation failed after {}ms", duration, e);
                return GenerationResult.failure("Generation error: " + e.getMessage());
            }
        });
    }
    
    /**
     * Generates a vault synchronously (blocking).
     * Use this for testing or when async is not needed.
     * 
     * @param world Server world
     * @param config Vault configuration
     * @param playerId UUID of player
     * @return GenerationResult
     */
    public GenerationResult generateVaultSync(ServerLevel world, VaultConfiguration config, UUID playerId) {
        try {
            return generateVault(world, config, playerId).get();
        } catch (Exception e) {
            GothicVaultMod.LOGGER.error("Synchronous generation failed", e);
            return GenerationResult.failure("Sync generation error: " + e.getMessage());
        }
    }
}
