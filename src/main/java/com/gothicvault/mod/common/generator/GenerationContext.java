package com.gothicvault.mod.common.generator;

import com.gothicvault.mod.common.config.VaultConfiguration;
import com.gothicvault.mod.common.geometry.GeometryUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Context for vault generation containing all necessary state and cached calculations.
 */
public class GenerationContext {
    private final ServerLevel world;
    private final VaultConfiguration config;
    private final UUID playerId;
    
    // Cached calculations
    private BlockPos keystonePos;
    private BoundingBox boundingBox;
    private Set<ChunkPos> affectedChunks;
    
    /**
     * Creates a new generation context.
     * 
     * @param world Server world where vault will be generated
     * @param config Vault configuration
     * @param playerId UUID of the player generating the vault
     */
    public GenerationContext(ServerLevel world, VaultConfiguration config, UUID playerId) {
        this.world = world;
        this.config = config;
        this.playerId = playerId;
    }
    
    /**
     * Gets the keystone position (center top of the vault).
     * Calculated as:
     * - X, Z: Average of all four corners
     * - Y: Average Y of corners + keystone height
     * 
     * @return Keystone position
     */
    public BlockPos getKeystonePosition() {
        if (keystonePos == null) {
            keystonePos = calculateKeystonePosition();
        }
        return keystonePos;
    }
    
    /**
     * Calculates the keystone position.
     */
    private BlockPos calculateKeystonePosition() {
        BlockPos[] corners = config.getCorners();
        
        // Calculate center in X and Z
        double centerX = (corners[0].getX() + corners[1].getX() + 
                         corners[2].getX() + corners[3].getX()) / 4.0;
        double centerZ = (corners[0].getZ() + corners[1].getZ() + 
                         corners[2].getZ() + corners[3].getZ()) / 4.0;
        
        // Calculate average Y of corners
        double avgY = (corners[0].getY() + corners[1].getY() + 
                      corners[2].getY() + corners[3].getY()) / 4.0;
        
        // Add keystone height
        double keystoneY = avgY + config.getKeystoneHeight();
        
        return new BlockPos((int)Math.round(centerX), (int)Math.round(keystoneY), (int)Math.round(centerZ));
    }
    
    /**
     * Gets the bounding box containing the entire vault structure.
     * 
     * @return Bounding box
     */
    public BoundingBox getBoundingBox() {
        if (boundingBox == null) {
            boundingBox = calculateBoundingBox();
        }
        return boundingBox;
    }
    
    /**
     * Calculates the bounding box.
     */
    private BoundingBox calculateBoundingBox() {
        BlockPos[] corners = config.getCorners();
        BlockPos keystone = getKeystonePosition();
        
        // Include corners and keystone
        BlockPos[] allPoints = new BlockPos[corners.length + 1];
        System.arraycopy(corners, 0, allPoints, 0, corners.length);
        allPoints[corners.length] = keystone;
        
        BoundingBox box = GeometryUtils.calculateBoundingBox(allPoints);
        
        // Expand by rib thickness to ensure all blocks are included
        int expansion = config.getRibThickness();
        return new BoundingBox(
            box.minX() - expansion,
            box.minY() - expansion,
            box.minZ() - expansion,
            box.maxX() + expansion,
            box.maxY() + expansion,
            box.maxZ() + expansion
        );
    }
    
    /**
     * Gets all chunks affected by the vault generation.
     * 
     * @return Set of chunk positions
     */
    public Set<ChunkPos> getAffectedChunks() {
        if (affectedChunks == null) {
            affectedChunks = calculateAffectedChunks();
        }
        return affectedChunks;
    }
    
    /**
     * Calculates all chunks that will be affected.
     */
    private Set<ChunkPos> calculateAffectedChunks() {
        BoundingBox box = getBoundingBox();
        Set<ChunkPos> chunks = new HashSet<>();
        
        int minChunkX = box.minX() >> 4;
        int maxChunkX = box.maxX() >> 4;
        int minChunkZ = box.minZ() >> 4;
        int maxChunkZ = box.maxZ() >> 4;
        
        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                chunks.add(new ChunkPos(chunkX, chunkZ));
            }
        }
        
        return chunks;
    }
    
    // Getters
    
    public ServerLevel getWorld() {
        return world;
    }
    
    public VaultConfiguration getConfig() {
        return config;
    }
    
    public UUID getPlayerId() {
        return playerId;
    }
}
