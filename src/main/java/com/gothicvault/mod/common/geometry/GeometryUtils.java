package com.gothicvault.mod.common.geometry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec2;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Utility functions for geometric calculations.
 * Includes point-in-quadrilateral tests, bounding box calculations, and line thickening.
 */
public class GeometryUtils {
    
    /**
     * Tests if a point is inside a quadrilateral using the cross product method.
     * 
     * Algorithm:
     * For point P and quadrilateral ABCD:
     * P is inside if all cross products have the same sign:
     * - cross(AB, AP) > 0
     * - cross(BC, BP) > 0
     * - cross(CD, CP) > 0
     * - cross(DA, DP) > 0
     * 
     * @param point Point to test (x, z)
     * @param corners Array of [A, B, C, D] corners
     * @return true if point is inside the quadrilateral
     */
    public static boolean isPointInQuadrilateral(Vec2 point, BlockPos[] corners) {
        if (corners.length != 4) {
            throw new IllegalArgumentException("Exactly 4 corners required");
        }
        
        Vec2 a = new Vec2(corners[0].getX(), corners[0].getZ());
        Vec2 b = new Vec2(corners[1].getX(), corners[1].getZ());
        Vec2 c = new Vec2(corners[2].getX(), corners[2].getZ());
        Vec2 d = new Vec2(corners[3].getX(), corners[3].getZ());
        
        // Calculate cross products for each edge
        double cross1 = crossProduct(a, b, point);
        double cross2 = crossProduct(b, c, point);
        double cross3 = crossProduct(c, d, point);
        double cross4 = crossProduct(d, a, point);
        
        // Check if all have the same sign (all positive or all negative)
        boolean allPositive = cross1 >= 0 && cross2 >= 0 && cross3 >= 0 && cross4 >= 0;
        boolean allNegative = cross1 <= 0 && cross2 <= 0 && cross3 <= 0 && cross4 <= 0;
        
        return allPositive || allNegative;
    }
    
    /**
     * Calculates the 2D cross product for point-in-polygon test.
     * 
     * For edge from O to A and point B:
     * cross = (A.x - O.x) * (B.y - O.y) - (A.y - O.y) * (B.x - O.x)
     * 
     * @param o Origin point
     * @param a End point of edge
     * @param b Point to test
     * @return Cross product value
     */
    private static double crossProduct(Vec2 o, Vec2 a, Vec2 b) {
        return (a.x - o.x) * (b.y - o.y) - (a.y - o.y) * (b.x - o.x);
    }
    
    /**
     * Calculates a bounding box that contains all given corners.
     * 
     * @param corners Array of corner positions
     * @return BoundingBox containing all corners
     */
    public static BoundingBox calculateBoundingBox(BlockPos[] corners) {
        if (corners.length == 0) {
            throw new IllegalArgumentException("At least one corner required");
        }
        
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;
        
        for (BlockPos corner : corners) {
            minX = Math.min(minX, corner.getX());
            minY = Math.min(minY, corner.getY());
            minZ = Math.min(minZ, corner.getZ());
            maxX = Math.max(maxX, corner.getX());
            maxY = Math.max(maxY, corner.getY());
            maxZ = Math.max(maxZ, corner.getZ());
        }
        
        return new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }
    
    /**
     * Thickens a line by expanding it symmetrically in the XZ plane.
     * 
     * For thickness = 1: returns original line
     * For thickness = 3: expands by 1 block in each direction (total 3x3 in XZ)
     * For thickness = 5: expands by 2 blocks in each direction (total 5x5 in XZ)
     * 
     * @param centerline List of positions along the centerline
     * @param thickness Thickness in blocks (must be odd for symmetry)
     * @return Set of all positions in the thickened line
     */
    public static Set<BlockPos> thickenLine(List<BlockPos> centerline, int thickness) {
        if (thickness <= 1) {
            return new HashSet<>(centerline);
        }
        
        Set<BlockPos> thickened = new HashSet<>();
        int radius = thickness / 2;
        
        for (BlockPos pos : centerline) {
            // Expand in XZ plane
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    thickened.add(pos.offset(dx, 0, dz));
                }
            }
        }
        
        return thickened;
    }
    
    /**
     * Thickens a line by expanding it in all three dimensions (creates a cube).
     * 
     * @param centerline List of positions along the centerline
     * @param thickness Thickness in blocks
     * @return Set of all positions in the thickened line
     */
    public static Set<BlockPos> thickenLine3D(List<BlockPos> centerline, int thickness) {
        if (thickness <= 1) {
            return new HashSet<>(centerline);
        }
        
        Set<BlockPos> thickened = new HashSet<>();
        int radius = thickness / 2;
        
        for (BlockPos pos : centerline) {
            // Expand in all three dimensions
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dy = -radius; dy <= radius; dy++) {
                    for (int dz = -radius; dz <= radius; dz++) {
                        thickened.add(pos.offset(dx, dy, dz));
                    }
                }
            }
        }
        
        return thickened;
    }
    
    /**
     * Calculates the Euclidean distance between two positions.
     * 
     * @param pos1 First position
     * @param pos2 Second position
     * @return Distance in blocks
     */
    public static double distance(BlockPos pos1, BlockPos pos2) {
        double dx = pos2.getX() - pos1.getX();
        double dy = pos2.getY() - pos1.getY();
        double dz = pos2.getZ() - pos1.getZ();
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
    
    /**
     * Calculates the 2D distance between two positions (ignoring Y).
     * 
     * @param pos1 First position
     * @param pos2 Second position
     * @return Distance in blocks (XZ plane only)
     */
    public static double distance2D(BlockPos pos1, BlockPos pos2) {
        double dx = pos2.getX() - pos1.getX();
        double dz = pos2.getZ() - pos1.getZ();
        return Math.sqrt(dx * dx + dz * dz);
    }
}
