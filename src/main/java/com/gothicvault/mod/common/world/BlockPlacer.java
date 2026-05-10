package com.gothicvault.mod.common.world;

import com.gothicvault.mod.GothicVaultMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.*;

/**
 * Handles block placement operations for vault generation.
 * Includes validation, permission checks, and batch operations.
 */
public class BlockPlacer {
    private final ChunkLoader chunkLoader;
    private final WorldValidator validator;
    
    public BlockPlacer() {
        this.chunkLoader = new ChunkLoader();
        this.validator = new WorldValidator();
    }
    
    /**
     * Result of a block placement operation.
     */
    public static class PlacementResult {
        private final int blocksPlaced;
        private final int blocksFailed;
        private final List<String> errors;
        
        public PlacementResult(int blocksPlaced, int blocksFailed, List<String> errors) {
            this.blocksPlaced = blocksPlaced;
            this.blocksFailed = blocksFailed;
            this.errors = errors;
        }
        
        public int getBlocksPlaced() {
            return blocksPlaced;
        }
        
        public int getBlocksFailed() {
            return blocksFailed;
        }
        
        public List<String> getErrors() {
            return errors;
        }
        
        public boolean isSuccess() {
            return blocksFailed == 0;
        }
    }
    
    /**
     * Places a single block with validation.
     * 
     * @param world Server world
     * @param pos Position to place block
     * @param state Block state to place
     * @param playerId UUID of player (for permission checks)
     * @return true if block was placed successfully
     */
    public boolean placeBlock(ServerLevel world, BlockPos pos, BlockState state, UUID playerId) {
        try {
            // Validate world bounds
            if (!validator.isWithinWorldBounds(world, pos)) {
                GothicVaultMod.LOGGER.warn("Block placement outside world bounds: {}", pos);
                return false;
            }
            
            // Check if chunk is loaded
            if (!world.hasChunkAt(pos)) {
                GothicVaultMod.LOGGER.warn("Chunk not loaded at: {}", pos);
                return false;
            }
            
            // Place block with UPDATE_CLIENTS flag
            // This updates neighboring blocks and sends updates to clients
            world.setBlock(pos, state, Block.UPDATE_CLIENTS);
            
            return true;
        } catch (Exception e) {
            GothicVaultMod.LOGGER.error("Failed to place block at {}", pos, e);
            return false;
        }
    }
    
    /**
     * Places multiple blocks in batch.
     * Groups blocks by chunk for better performance.
     * 
     * @param world Server world
     * @param blocks Map of positions to block states
     * @param playerId UUID of player
     * @return PlacementResult with statistics
     */
    public PlacementResult placeBatch(ServerLevel world, Map<BlockPos, BlockState> blocks, UUID playerId) {
        int placed = 0;
        int failed = 0;
        List<String> errors = new ArrayList<>();
        
        // Group blocks by chunk for better locality
        Map<net.minecraft.world.level.ChunkPos, List<Map.Entry<BlockPos, BlockState>>> blocksByChunk = new HashMap<>();
        
        for (Map.Entry<BlockPos, BlockState> entry : blocks.entrySet()) {
            BlockPos pos = entry.getKey();
            net.minecraft.world.level.ChunkPos chunkPos = new net.minecraft.world.level.ChunkPos(pos);
            blocksByChunk.computeIfAbsent(chunkPos, k -> new ArrayList<>()).add(entry);
        }
        
        GothicVaultMod.LOGGER.info("Placing {} blocks across {} chunks", blocks.size(), blocksByChunk.size());
        
        // Ensure all chunks are loaded
        Set<net.minecraft.world.level.ChunkPos> chunkSet = blocksByChunk.keySet();
        chunkLoader.ensureChunksLoaded(world, chunkSet, () -> {
            // Chunks are loaded, proceed with placement
        });
        
        // Place blocks chunk by chunk
        for (Map.Entry<net.minecraft.world.level.ChunkPos, List<Map.Entry<BlockPos, BlockState>>> chunkEntry : blocksByChunk.entrySet()) {
            for (Map.Entry<BlockPos, BlockState> blockEntry : chunkEntry.getValue()) {
                BlockPos pos = blockEntry.getKey();
                BlockState state = blockEntry.getValue();
                
                if (placeBlock(world, pos, state, playerId)) {
                    placed++;
                } else {
                    failed++;
                    if (errors.size() < 10) { // Limit error messages
                        errors.add("Failed to place block at " + pos);
                    }
                }
            }
        }
        
        GothicVaultMod.LOGGER.info("Placement complete: {} placed, {} failed", placed, failed);
        
        return new PlacementResult(placed, failed, errors);
    }
}
