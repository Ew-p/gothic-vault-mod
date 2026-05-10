package com.gothicvault.mod.client.gui.renderer;

import com.gothicvault.mod.common.config.CornerSelectionState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.Optional;

/**
 * Renders visual highlights for selected corners.
 * Shows colored outlines and labels for each corner (A=red, B=green, C=blue, D=yellow).
 */
public class CornerHighlightRenderer {
    
    // Colors for each corner (RGBA)
    private static final float[] COLOR_A = {1.0f, 0.0f, 0.0f, 0.8f}; // Red
    private static final float[] COLOR_B = {0.0f, 1.0f, 0.0f, 0.8f}; // Green
    private static final float[] COLOR_C = {0.0f, 0.5f, 1.0f, 0.8f}; // Blue
    private static final float[] COLOR_D = {1.0f, 1.0f, 0.0f, 0.8f}; // Yellow
    
    private static boolean renderingEnabled = true;
    
    /**
     * Registers the renderer to the world render event
     */
    public static void register() {
        WorldRenderEvents.AFTER_TRANSLUCENT.register(CornerHighlightRenderer::render);
    }
    
    /**
     * Renders corner highlights
     */
    private static void render(WorldRenderContext context) {
        if (!renderingEnabled) return;
        
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        
        CornerSelectionState state = CornerSelectionState.getInstance();
        
        PoseStack poseStack = context.matrixStack();
        MultiBufferSource.BufferSource bufferSource = client.renderBuffers().bufferSource();
        Vec3 camera = context.camera().getPosition();
        
        // Render each corner
        renderCorner(poseStack, bufferSource, camera, state, client.player.getUUID(), 
            CornerSelectionState.Corner.A, COLOR_A);
        renderCorner(poseStack, bufferSource, camera, state, client.player.getUUID(), 
            CornerSelectionState.Corner.B, COLOR_B);
        renderCorner(poseStack, bufferSource, camera, state, client.player.getUUID(), 
            CornerSelectionState.Corner.C, COLOR_C);
        renderCorner(poseStack, bufferSource, camera, state, client.player.getUUID(), 
            CornerSelectionState.Corner.D, COLOR_D);
    }
    
    /**
     * Renders a single corner highlight
     */
    private static void renderCorner(PoseStack poseStack, MultiBufferSource.BufferSource bufferSource,
                                     Vec3 camera, CornerSelectionState state, 
                                     java.util.UUID playerId, CornerSelectionState.Corner corner,
                                     float[] color) {
        Optional<BlockPos> posOpt = state.getCorner(playerId, corner);
        if (posOpt.isEmpty()) return;
        
        BlockPos pos = posOpt.get();
        
        poseStack.pushPose();
        
        // Translate to block position relative to camera
        poseStack.translate(
            pos.getX() - camera.x,
            pos.getY() - camera.y,
            pos.getZ() - camera.z
        );
        
        // Render outline box
        renderOutlineBox(poseStack, bufferSource, color);
        
        // Render filled box (semi-transparent)
        renderFilledBox(poseStack, bufferSource, color);
        
        poseStack.popPose();
    }
    
    /**
     * Renders an outline box around a block
     */
    private static void renderOutlineBox(PoseStack poseStack, MultiBufferSource.BufferSource bufferSource, 
                                         float[] color) {
        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.lines());
        Matrix4f matrix = poseStack.last().pose();
        
        float minX = 0.0f;
        float minY = 0.0f;
        float minZ = 0.0f;
        float maxX = 1.0f;
        float maxY = 1.0f;
        float maxZ = 1.0f;
        
        // Draw the 12 edges of the cube
        // Bottom face
        addLine(vertexConsumer, matrix, minX, minY, minZ, maxX, minY, minZ, color);
        addLine(vertexConsumer, matrix, maxX, minY, minZ, maxX, minY, maxZ, color);
        addLine(vertexConsumer, matrix, maxX, minY, maxZ, minX, minY, maxZ, color);
        addLine(vertexConsumer, matrix, minX, minY, maxZ, minX, minY, minZ, color);
        
        // Top face
        addLine(vertexConsumer, matrix, minX, maxY, minZ, maxX, maxY, minZ, color);
        addLine(vertexConsumer, matrix, maxX, maxY, minZ, maxX, maxY, maxZ, color);
        addLine(vertexConsumer, matrix, maxX, maxY, maxZ, minX, maxY, maxZ, color);
        addLine(vertexConsumer, matrix, minX, maxY, maxZ, minX, maxY, minZ, color);
        
        // Vertical edges
        addLine(vertexConsumer, matrix, minX, minY, minZ, minX, maxY, minZ, color);
        addLine(vertexConsumer, matrix, maxX, minY, minZ, maxX, maxY, minZ, color);
        addLine(vertexConsumer, matrix, maxX, minY, maxZ, maxX, maxY, maxZ, color);
        addLine(vertexConsumer, matrix, minX, minY, maxZ, minX, maxY, maxZ, color);
    }
    
    /**
     * Renders a semi-transparent filled box
     */
    private static void renderFilledBox(PoseStack poseStack, MultiBufferSource.BufferSource bufferSource,
                                        float[] color) {
        AABB box = new AABB(0, 0, 0, 1, 1, 1);
        
        // Use a semi-transparent color for the fill
        float[] fillColor = {color[0], color[1], color[2], 0.2f};
        
        LevelRenderer.renderLineBox(
            poseStack,
            bufferSource.getBuffer(RenderType.lines()),
            box,
            fillColor[0], fillColor[1], fillColor[2], fillColor[3]
        );
    }
    
    /**
     * Adds a line to the vertex consumer
     */
    private static void addLine(VertexConsumer consumer, Matrix4f matrix,
                                float x1, float y1, float z1,
                                float x2, float y2, float z2,
                                float[] color) {
        consumer.addVertex(matrix, x1, y1, z1)
            .setColor(color[0], color[1], color[2], color[3])
            .setNormal(0, 1, 0);
        
        consumer.addVertex(matrix, x2, y2, z2)
            .setColor(color[0], color[1], color[2], color[3])
            .setNormal(0, 1, 0);
    }
    
    /**
     * Toggles rendering on/off
     */
    public static void toggleRendering() {
        renderingEnabled = !renderingEnabled;
    }
    
    /**
     * Sets rendering enabled state
     */
    public static void setRenderingEnabled(boolean enabled) {
        renderingEnabled = enabled;
    }
    
    /**
     * Checks if rendering is enabled
     */
    public static boolean isRenderingEnabled() {
        return renderingEnabled;
    }
}
