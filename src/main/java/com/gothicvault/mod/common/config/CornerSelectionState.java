package com.gothicvault.mod.common.config;

import net.minecraft.core.BlockPos;

import java.util.*;

/**
 * Manages corner selection state for all players.
 * Tracks which corners (A, B, C, D) have been selected by each player.
 */
public class CornerSelectionState {
    private static final CornerSelectionState INSTANCE = new CornerSelectionState();
    
    private final Map<UUID, Map<Corner, BlockPos>> playerSelections;
    
    /**
     * Corner identifiers for the vault quadrilateral.
     */
    public enum Corner {
        A, B, C, D
    }
    
    private CornerSelectionState() {
        this.playerSelections = new HashMap<>();
    }
    
    /**
     * Gets the singleton instance.
     * @return CornerSelectionState instance
     */
    public static CornerSelectionState getInstance() {
        return INSTANCE;
    }
    
    /**
     * Sets a corner position for a player.
     * 
     * @param playerId UUID of the player
     * @param corner Corner to set (A, B, C, or D)
     * @param pos Position of the corner
     */
    public void setCorner(UUID playerId, Corner corner, BlockPos pos) {
        playerSelections
                .computeIfAbsent(playerId, k -> new EnumMap<>(Corner.class))
                .put(corner, pos);
    }
    
    /**
     * Gets a corner position for a player.
     * 
     * @param playerId UUID of the player
     * @param corner Corner to get (A, B, C, or D)
     * @return Optional containing the position, or empty if not set
     */
    public Optional<BlockPos> getCorner(UUID playerId, Corner corner) {
        Map<Corner, BlockPos> corners = playerSelections.get(playerId);
        if (corners == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(corners.get(corner));
    }
    
    /**
     * Checks if all four corners are selected for a player.
     * 
     * @param playerId UUID of the player
     * @return true if all corners (A, B, C, D) are set
     */
    public boolean isComplete(UUID playerId) {
        Map<Corner, BlockPos> corners = playerSelections.get(playerId);
        if (corners == null) {
            return false;
        }
        return corners.containsKey(Corner.A)
                && corners.containsKey(Corner.B)
                && corners.containsKey(Corner.C)
                && corners.containsKey(Corner.D);
    }
    
    /**
     * Clears all corner selections for a player.
     * 
     * @param playerId UUID of the player
     */
    public void clear(UUID playerId) {
        playerSelections.remove(playerId);
    }
    
    /**
     * Gets all corners for a player as an array.
     * 
     * @param playerId UUID of the player
     * @return Array of [A, B, C, D] positions, or null if not complete
     */
    public BlockPos[] getAllCorners(UUID playerId) {
        if (!isComplete(playerId)) {
            return null;
        }
        
        Map<Corner, BlockPos> corners = playerSelections.get(playerId);
        return new BlockPos[] {
                corners.get(Corner.A),
                corners.get(Corner.B),
                corners.get(Corner.C),
                corners.get(Corner.D)
        };
    }
    
    /**
     * Gets the next corner that needs to be set for a player.
     * Returns corners in order: A → B → C → D
     * 
     * @param playerId UUID of the player
     * @return Next corner to set, or null if all are set
     */
    public Corner getNextCorner(UUID playerId) {
        Map<Corner, BlockPos> corners = playerSelections.get(playerId);
        if (corners == null || corners.isEmpty()) {
            return Corner.A;
        }
        
        if (!corners.containsKey(Corner.A)) return Corner.A;
        if (!corners.containsKey(Corner.B)) return Corner.B;
        if (!corners.containsKey(Corner.C)) return Corner.C;
        if (!corners.containsKey(Corner.D)) return Corner.D;
        
        return null; // All corners set
    }
    
    /**
     * Gets the number of corners set for a player.
     * 
     * @param playerId UUID of the player
     * @return Number of corners set (0-4)
     */
    public int getCornerCount(UUID playerId) {
        Map<Corner, BlockPos> corners = playerSelections.get(playerId);
        return corners == null ? 0 : corners.size();
    }
    
    /**
     * Applies the selected corners to a VaultConfiguration.
     * 
     * @param playerId UUID of the player
     * @param config Configuration to update
     * @return true if all corners were applied, false if incomplete
     */
    public boolean applyToConfig(UUID playerId, VaultConfiguration config) {
        if (!isComplete(playerId)) {
            return false;
        }
        
        Map<Corner, BlockPos> corners = playerSelections.get(playerId);
        config.setCornerA(corners.get(Corner.A));
        config.setCornerB(corners.get(Corner.B));
        config.setCornerC(corners.get(Corner.C));
        config.setCornerD(corners.get(Corner.D));
        
        return true;
    }
}
