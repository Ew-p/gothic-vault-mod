package com.gothicvault.mod.common.geometry;

import com.gothicvault.mod.common.config.VaultConfiguration;
import com.gothicvault.mod.common.generator.GenerationContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec2;

import java.util.HashSet;
import java.util.Set;

/**
 * Generates webbing (plementos) - the curved surface between vault ribs.
 * Uses bilinear interpolation to create a smooth dome surface.
 */
public class WebbingGenerator {
    private final BilinearInterpolator interpolator;
    private final ParabolicArc arcCalculator;
    
    public WebbingGenerator() {
        this.interpolator = new BilinearInterpolator();
        this.arcCalculator = new ParabolicArc();
    }
    
    /**
     * Generates webbing surface between ribs.
     * 
     * Algorithm:
     * 1. Iterate over all points (x, z) in the bounding box
     * 2. Check if point is inside the quadrilateral
     * 3. Skip if point collides with existing ribs
     * 4. Calculate base height using bilinear interpolation
     * 5. Add parabolic curvature to create dome surface
     * 
     * @param config Vault configuration
     * @param context Generation context
     * @param ribPositions Positions occupied by ribs (to avoid collision)
     * @return Set of block positions for webbing
     */
    public Set<BlockPos> generateWebbing(VaultConfiguration config, GenerationContext context, 
                                        Set<BlockPos> ribPositions) {
        Set<BlockPos> webbing = new HashSet<>();
        
        if (!config.isGenerateWebbing()) {
            return webbing; // Return empty if webbing disabled
        }
        
        BlockPos[] corners = config.getCorners();
        BlockPos keystone = context.getKeystonePosition();
        BoundingBox box = context.getBoundingBox();
        
        // Iterate over XZ plane within bounding box
        for (int x = box.minX(); x <= box.maxX(); x++) {
            for (int z = box.minZ(); z <= box.maxZ(); z++) {
                Vec2 point = new Vec2(x, z);
                
                // Check if point is inside the quadrilateral
                if (!GeometryUtils.isPointInQuadrilateral(point, corners)) {
                    continue;
                }
                
                // Calculate height for this point
                int y = calculateWebbingHeight(point, corners, keystone, config);
                
                BlockPos pos = new BlockPos(x, y, z);
                
                // Skip if this position is occupied by a rib
                if (ribPositions.contains(pos)) {
                    continue;
                }
                
                webbing.add(pos);
            }
        }
        
        return webbing;
    }
    
    /**
     * Calculates the height of the webbing surface at a given (x, z) point.
     * 
     * Combines:
     * 1. Bilinear interpolation of base heights from corners
     * 2. Parabolic curvature to create dome shape
     * 
     * @param point Point (x, z) to calculate height for
     * @param corners Array of corner positions
     * @param keystone Keystone position
     * @param config Vault configuration
     * @return Y coordinate for the webbing at this point
     */
    private int calculateWebbingHeight(Vec2 point, BlockPos[] corners, BlockPos keystone, 
                                      VaultConfiguration config) {
        // Get base height using bilinear interpolation
        double baseHeight = interpolator.interpolateHeight(point, corners[0], corners[1], 
                                                          corners[2], corners[3]);
        
        // Calculate distance from center for curvature
        double centerX = keystone.getX();
        double centerZ = keystone.getZ();
        double dx = point.x - centerX;
        double dz = point.y - centerZ;
        
        // Calculate normalized distance from center [0, 1]
        // 0 = at center, 1 = at edge
        double maxRadius = calculateMaxRadius(corners, keystone);
        double distance = Math.sqrt(dx * dx + dz * dz);
        double normalizedDistance = Math.min(1.0, distance / maxRadius);
        
        // Apply parabolic curvature
        // At center (distance=0): full keystone height
        // At edge (distance=1): perimeter height
        double t = normalizedDistance;
        double curvature = arcCalculator.getHeightAt(1.0 - t, config.getKeystoneHeight());
        
        // Blend between perimeter and keystone height
        double perimeterContribution = config.getPerimeterHeight() * t;
        double totalElevation = curvature + perimeterContribution;
        
        return (int)Math.round(baseHeight + totalElevation);
    }
    
    /**
     * Calculates the maximum radius from keystone to corners.
     * Used for normalizing distances.
     * 
     * @param corners Array of corner positions
     * @param keystone Keystone position
     * @return Maximum radius in blocks
     */
    private double calculateMaxRadius(BlockPos[] corners, BlockPos keystone) {
        double maxRadius = 0;
        
        for (BlockPos corner : corners) {
            double dx = corner.getX() - keystone.getX();
            double dz = corner.getZ() - keystone.getZ();
            double radius = Math.sqrt(dx * dx + dz * dz);
            maxRadius = Math.max(maxRadius, radius);
        }
        
        return maxRadius;
    }
}
