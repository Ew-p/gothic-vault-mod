package com.gothicvault.mod.common.config;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Default configuration values for vault generation.
 */
public class ConfigDefaults {
    // Default height parameters
    public static final int DEFAULT_KEYSTONE_HEIGHT = 10;
    public static final int DEFAULT_PERIMETER_HEIGHT = 5;
    
    // Default material configuration
    public static final Block DEFAULT_RIB_MATERIAL = Blocks.STONE_BRICKS;
    public static final Block DEFAULT_WEBBING_MATERIAL = Blocks.SMOOTH_STONE;
    public static final int DEFAULT_RIB_THICKNESS = 1;
    
    // Default generation options
    public static final boolean DEFAULT_GENERATE_WEBBING = true;
    
    private ConfigDefaults() {
        // Utility class, no instantiation
    }
}
