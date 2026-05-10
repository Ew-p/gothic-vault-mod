package com.gothicvault.mod.common.world;

import com.gothicvault.mod.GothicVaultMod;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

import java.util.Set;

/**
 * Manages chunk loading for vault generation.
 * Ensures all necessary chunks are loaded before block placement.
 */
public class ChunkLoader {
    
    /**
     * Callback interface for chunk loading completion.
     */
    @FunctionalInterface
    public interface ChunkLoadCallback {
        void onChunksLoaded();
    }
    
    /**
     * Ensures all specified chunks are loaded.
     * 
     * In Minecraft 1.21+, chunks are loaded on-demand by the server.
     * This method verifies chunks are loaded and forces loading if needed.
     * 
     * @param world Server world
     * @param chunks Set of chunk positions to load
     * @param callback Callback to invoke when all chunks are loaded
     */
    public void ensureChunksLoaded(ServerLevel world, Set<ChunkPos> chunks, ChunkLoadCallback callback) {
        GothicVaultMod.LOGGER.debug("Ensuring {} chunks are loaded", chunks.size());
        
        // Check if all chunks are already loaded
        boolean allLoaded = true;
        for (ChunkPos chunkPos : chunks) {
            if (!world.hasChunk(chunkPos.x, chunkPos.z)) {
                allLoaded = false;
                break;
            }
        }
        
        if (allLoaded) {
            GothicVaultMod.LOGGER.debug("All chunks already loaded");
            callback.onChunksLoaded();
            return;
        }
        
        // Force load chunks that aren't loaded
        for (ChunkPos chunkPos : chunks) {
            if (!world.hasChunk(chunkPos.x, chunkPos.z)) {
                // Force chunk to load
                world.getChunk(chunkPos.x, chunkPos.z);
            }
        }
        
        GothicVaultMod.LOGGER.debug("Chunks loaded successfully");
        callback.onChunksLoaded();
    }
    
    /**
     * Releases chunk loading tickets.
     * In modern Minecraft, this is handled automatically by the server.
     * 
     * @param world Server world
     * @param chunks Set of chunk positions to release
     */
    public void releaseChunks(ServerLevel world, Set<ChunkPos> chunks) {
        // In Minecraft 1.21+, chunk unloading is handled automatically
        // by the server's chunk management system
        GothicVaultMod.LOGGER.debug("Released {} chunks (automatic management)", chunks.size());
    }
}
