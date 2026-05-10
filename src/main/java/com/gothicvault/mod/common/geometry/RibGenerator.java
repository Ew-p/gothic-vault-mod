package com.gothicvault.mod.common.geometry;

import com.gothicvault.mod.common.config.VaultConfiguration;
import com.gothicvault.mod.common.generator.GenerationContext;
import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Generates structural ribs for Gothic vaults.
 * Creates diagonal ribs (A-C, B-D) and perimeter ribs (A-B, B-C, C-D, D-A).
 */
public class RibGenerator {
    private final ParabolicArc arcCalculator;
    
    public RibGenerator() {
        this.arcCalculator = new ParabolicArc();
    }
    
    /**
     * Generates all ribs for a vault:
     * - 4 diagonal ribs connecting opposite corners through the keystone
     * - 4 perimeter ribs connecting adjacent corners
     * 
     * @param config Vault configuration
     * @param context Generation context
     * @return Set of all block positions for ribs
     */
    public Set<BlockPos> generateRibs(VaultConfiguration config, GenerationContext context) {
        Set<BlockPos> allRibs = new HashSet<>();
        
        BlockPos[] corners = config.getCorners();
        BlockPos keystone = context.getKeystonePosition();
        
        // Generate diagonal ribs (from each corner to keystone)
        allRibs.addAll(generateDiagonalRibs(corners, keystone, config));
        
        // Generate perimeter ribs (between adjacent corners)
        allRibs.addAll(generatePerimeterRibs(corners, config));
        
        return allRibs;
    }
    
    /**
     * Generates diagonal ribs from each corner to the keystone.
     * 
     * @param corners Array of [A, B, C, D] corners
     * @param keystone Keystone position
     * @param config Vault configuration
     * @return Set of block positions for diagonal ribs
     */
    private Set<BlockPos> generateDiagonalRibs(BlockPos[] corners, BlockPos keystone, VaultConfiguration config) {
        List<BlockPos> centerline = new ArrayList<>();
        
        // Generate rib from each corner to keystone
        for (BlockPos corner : corners) {
            // Calculate arc height based on keystone height
            // The arc should reach the keystone, so we use a parabolic curve
            // that elevates from the corner to the keystone
            double distance = GeometryUtils.distance(corner, keystone);
            double arcHeight = config.getKeystoneHeight() * 0.3; // 30% of keystone height for curvature
            
            List<BlockPos> ribArc = arcCalculator.calculateArc(corner, keystone, arcHeight);
            centerline.addAll(ribArc);
        }
        
        // Apply thickness
        return GeometryUtils.thickenLine(centerline, config.getRibThickness());
    }
    
    /**
     * Generates perimeter ribs connecting adjacent corners.
     * 
     * @param corners Array of [A, B, C, D] corners
     * @param config Vault configuration
     * @return Set of block positions for perimeter ribs
     */
    private Set<BlockPos> generatePerimeterRibs(BlockPos[] corners, VaultConfiguration config) {
        List<BlockPos> centerline = new ArrayList<>();
        
        // Generate ribs between adjacent corners: A-B, B-C, C-D, D-A
        BlockPos[][] edges = {
            {corners[0], corners[1]}, // A-B
            {corners[1], corners[2]}, // B-C
            {corners[2], corners[3]}, // C-D
            {corners[3], corners[0]}  // D-A
        };
        
        for (BlockPos[] edge : edges) {
            BlockPos start = edge[0];
            BlockPos end = edge[1];
            
            // Use perimeter height for the arc
            double arcHeight = config.getPerimeterHeight();
            
            List<BlockPos> ribArc = arcCalculator.calculateArc(start, end, arcHeight);
            centerline.addAll(ribArc);
        }
        
        // Apply thickness
        return GeometryUtils.thickenLine(centerline, config.getRibThickness());
    }
    
    /**
     * Generates a single rib between two points with specified arc height.
     * 
     * @param start Start position
     * @param end End position
     * @param arcHeight Height of the arc
     * @param thickness Thickness of the rib
     * @return Set of block positions for the rib
     */
    public Set<BlockPos> generateSingleRib(BlockPos start, BlockPos end, double arcHeight, int thickness) {
        List<BlockPos> centerline = arcCalculator.calculateArc(start, end, arcHeight);
        return GeometryUtils.thickenLine(centerline, thickness);
    }
}
