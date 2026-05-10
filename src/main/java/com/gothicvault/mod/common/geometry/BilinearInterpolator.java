package com.gothicvault.mod.common.geometry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec2;

/**
 * Performs bilinear interpolation for calculating heights on a quadrilateral surface.
 * Used to create smooth webbing surfaces between vault ribs.
 * 
 * Formula: Y(u,v) = (1-u)(1-v)Y_A + u(1-v)Y_B + (1-u)vY_C + uvY_D
 * where (u,v) ∈ [0,1]² are parametric coordinates
 */
public class BilinearInterpolator {
    
    /**
     * Interpolates the Y height for a point (x, z) within a quadrilateral ABCD.
     * 
     * Algorithm:
     * 1. Convert world coordinates (x, z) to parametric coordinates (u, v) ∈ [0,1]²
     * 2. Apply bilinear interpolation formula using the four corner heights
     * 
     * Supports irregular terrain where each corner has a different Y coordinate.
     * 
     * @param point Point (x, z) to interpolate
     * @param cornerA Corner A with Y coordinate
     * @param cornerB Corner B with Y coordinate
     * @param cornerC Corner C with Y coordinate
     * @param cornerD Corner D with Y coordinate
     * @return Interpolated Y height
     */
    public double interpolateHeight(Vec2 point, BlockPos cornerA, BlockPos cornerB, 
                                   BlockPos cornerC, BlockPos cornerD) {
        // Convert to parametric coordinates
        Vec2 parametric = worldToParametric(point, new BlockPos[] {cornerA, cornerB, cornerC, cornerD});
        double u = parametric.x;
        double v = parametric.y;
        
        // Get Y coordinates of corners
        double yA = cornerA.getY();
        double yB = cornerB.getY();
        double yC = cornerC.getY();
        double yD = cornerD.getY();
        
        // Bilinear interpolation formula
        // Y = (1-u)(1-v)Y_A + u(1-v)Y_B + uv Y_C + (1-u)v Y_D
        double height = (1 - u) * (1 - v) * yA
                      + u * (1 - v) * yB
                      + u * v * yC
                      + (1 - u) * v * yD;
        
        return height;
    }
    
    /**
     * Converts world coordinates (x, z) to parametric coordinates (u, v) ∈ [0,1]².
     * 
     * Assumes the quadrilateral is axis-aligned or nearly so.
     * For a quadrilateral ABCD:
     * - u represents position along the A-B / D-C direction
     * - v represents position along the A-D / B-C direction
     * 
     * @param point World point (x, z)
     * @param corners Array of [A, B, C, D] corners
     * @return Parametric coordinates (u, v)
     */
    private Vec2 worldToParametric(Vec2 point, BlockPos[] corners) {
        BlockPos A = corners[0];
        BlockPos B = corners[1];
        BlockPos C = corners[2];
        BlockPos D = corners[3];
        
        // Get bounding box of the quadrilateral
        double xMin = Math.min(Math.min(A.getX(), B.getX()), Math.min(C.getX(), D.getX()));
        double xMax = Math.max(Math.max(A.getX(), B.getX()), Math.max(C.getX(), D.getX()));
        double zMin = Math.min(Math.min(A.getZ(), B.getZ()), Math.min(C.getZ(), D.getZ()));
        double zMax = Math.max(Math.max(A.getZ(), B.getZ()), Math.max(C.getZ(), D.getZ()));
        
        // Normalize to [0, 1]
        double u = 0.5;
        double v = 0.5;
        
        if (xMax - xMin > 0.001) {
            u = (point.x - xMin) / (xMax - xMin);
        }
        
        if (zMax - zMin > 0.001) {
            v = (point.y - zMin) / (zMax - zMin);
        }
        
        // Clamp to [0, 1]
        u = Math.max(0.0, Math.min(1.0, u));
        v = Math.max(0.0, Math.min(1.0, v));
        
        return new Vec2((float)u, (float)v);
    }
    
    /**
     * Interpolates height for a block position.
     * Convenience method that converts BlockPos to Vec2.
     * 
     * @param pos Block position to interpolate
     * @param cornerA Corner A
     * @param cornerB Corner B
     * @param cornerC Corner C
     * @param cornerD Corner D
     * @return Interpolated Y height
     */
    public double interpolateHeight(BlockPos pos, BlockPos cornerA, BlockPos cornerB,
                                   BlockPos cornerC, BlockPos cornerD) {
        Vec2 point = new Vec2(pos.getX(), pos.getZ());
        return interpolateHeight(point, cornerA, cornerB, cornerC, cornerD);
    }
}
