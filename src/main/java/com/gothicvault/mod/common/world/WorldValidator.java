package com.gothicvault.mod.common.world;

import com.gothicvault.mod.common.validation.ValidationResult;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * Validates world-related constraints for vault generation.
 */
public class WorldValidator {
    
    // Minecraft world height limits (1.18+)
    private static final int MIN_WORLD_Y = -64;
    private static final int MAX_WORLD_Y = 320;
    
    // Maximum structure size to prevent performance issues
    private static final int MAX_STRUCTURE_SIZE = 100;
    
    /**
     * Validates that a bounding box is within world bounds.
     * 
     * @param world Server world
     * @param box Bounding box to validate
     * @return ValidationResult
     */
    public ValidationResult validateWorldBounds(ServerLevel world, BoundingBox box) {
        ValidationResult result = new ValidationResult();
        
        // Check Y bounds
        if (box.minY() < MIN_WORLD_Y) {
            result.addError("Structure extends below world minimum (Y < " + MIN_WORLD_Y + ")");
        }
        if (box.maxY() > MAX_WORLD_Y) {
            result.addError("Structure extends above world maximum (Y > " + MAX_WORLD_Y + ")");
        }
        
        // Check structure size
        int sizeX = box.maxX() - box.minX();
        int sizeY = box.maxY() - box.minY();
        int sizeZ = box.maxZ() - box.minZ();
        
        if (sizeX > MAX_STRUCTURE_SIZE || sizeY > MAX_STRUCTURE_SIZE || sizeZ > MAX_STRUCTURE_SIZE) {
            result.addError("Structure too large (max " + MAX_STRUCTURE_SIZE + " blocks per dimension)");
        }
        
        return result;
    }
    
    /**
     * Checks if a position is within world bounds.
     * 
     * @param world Server world
     * @param pos Position to check
     * @return true if within bounds
     */
    public boolean isWithinWorldBounds(ServerLevel world, BlockPos pos) {
        return pos.getY() >= MIN_WORLD_Y && pos.getY() <= MAX_WORLD_Y;
    }
}
