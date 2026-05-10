package com.gothicvault.mod.client.gui.renderer;

import com.gothicvault.mod.common.config.ConfigManager;
import com.gothicvault.mod.common.config.CornerSelectionState;
import com.gothicvault.mod.common.config.VaultConfiguration;
import com.gothicvault.mod.common.generator.GenerationContext;
import com.gothicvault.mod.common.geometry.RibGenerator;
import com.gothicvault.mod.common.geometry.WebbingGenerator;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.HashSet;
import java.util.Set;

/**
 * Renders a preview of the vault structure before generation.
 * Shows a semi-transparent "hologram" of ribs and webbing.
 */
public class VaultPreviewRenderer {
    
    private static boolean previewEnabled = false;
    private static Set<BlockPos> cachedRibPositions = new HashSet<>();
    private static Set<BlockPos> cachedWebbingPositions = new HashSet<>();
    private static long lastUpdateTime = 0;
    private static final long UPDATE_INTERVAL_MS = 1000; // Update every second
    
    // Colors for preview
    private static final float[] RIB_COLOR = {0.8f, 0.6f, 0.2f, 0.6f}; // Golden/orange
    private static final float[] WEBBING_COLOR = {0.6f, 0.6f, 0.8f, 0.3f}; // Light blue, more transparent
    
    /**
     * Registers the preview renderer
     */
    public static void register() {
        WorldRenderEvents.AFTER_TRANSLUCENT.register(VaultPreviewRenderer::render);
    }
    
    /**
     * Renders the vault preview
     */
    private static void render(WorldRenderContext context) {
        if (!previewEnabled) return;
        
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) return;
        
        // Update cache if needed
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastUpdateTime > UPDATE_INTERVAL_MS || cachedRibPositions.isEmpty()) {
            updatePreviewCache(client);
            lastUpdateTime = currentTime;
        }
        
        PoseStack poseStack = context.matrixStack();
        MultiBufferSource.BufferSource bufferSource = client.renderBuffers().bufferSource();
        Vec3 camera = context.camera().getPosition();
        
        // Render ribs
        renderBlocks(poseStack, bufferSource, camera, cachedRibPositions, RIB_COLOR);
        
        // Render webbing
        renderBlocks(poseStack, bufferSource, camera, cachedWebbingPositions, WEBBING_COLOR);
    }
    
    /**
     * Updates the preview cache by generating the structure
     */
    private static void updatePreviewCache(Minecraft client) {
        if (client.player == null || client.level == null) return;
        
        CornerSelectionState cornerState = CornerSelectionState.getInstance();
        
        // Check if all corners are set
        if (!cornerState.isComplete(client.player.getUUID())) {
            cachedRibPositions.clear();
            cachedWebbingPositions.clear();
            return;
        }
        
        try {
            // Load configuration
            ConfigManager configManager = new ConfigManager();
            VaultConfiguration config = configManager.loadConfig(client.player.getUUID());
            
            // Apply corners
            cornerState.applyToConfig(client.player.getUUID(), config);
            
            // Validate
            if (!config.isComplete()) {
                cachedRibPositions.clear();
                cachedWebbingPositions.clear();
                return;
            }
            
            // Create generation context (using client level - this is just for preview)
            GenerationContext context = new GenerationContext(
                null, // We don't need the actual world for preview
                config,
                client.player.getUUID()
            );
            
            // Generate ribs
            RibGenerator ribGenerator = new RibGenerator();
            cachedRibPositions = ribGenerator.generateRibs(config, context);
            
            // Generate webbing if enabled
            if (config.isGenerateWebbing()) {
                WebbingGenerator webbingGenerator = new WebbingGenerator();
                cachedWebbingPositions = webbingGenerator.generateWebbing(config, context, cachedRibPositions);
            } else {
                cachedWebbingPositions.clear();
            }
            
        } catch (Exception e) {
            // If generation fails, clear cache
            cachedRibPositions.clear();
            cachedWebbingPositions.clear();
        }
    }
    
    /**
     * Renders a set of blocks as semi-transparent cubes
     */
    private static void renderBlocks(PoseStack poseStack, MultiBufferSource.BufferSource bufferSource,
                                     Vec3 camera, Set<BlockPos> positions, float[] color) {
        if (positions.isEmpty()) return;
        
        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.lines());
        
        for (BlockPos pos : positions) {
            poseStack.pushPose();
            
            // Translate to block position relative to camera
            poseStack.translate(
                pos.getX() - camera.x,
                pos.getY() - camera.y,
                pos.getZ() - camera.z
            );
            
            // Render outline
            renderBlockOutline(poseStack, vertexConsumer, color);
            
            poseStack.popPose();
        }
    }
    
    /**
     * Renders a single block outline
     */
    private static void renderBlockOutline(PoseStack poseStack, VertexConsumer consumer, float[] color) {
        Matrix4f matrix = poseStack.last().pose();
        
        float minX = 0.0f;
        float minY = 0.0f;
        float minZ = 0.0f;
        float maxX = 1.0f;
        float maxY = 1.0f;
        float maxZ = 1.0f;
        
        // Draw simplified outline (just 4 vertical edges for performance)
        addLine(consumer, matrix, minX, minY, minZ, minX, maxY, minZ, color);
        addLine(consumer, matrix, maxX, minY, minZ, maxX, maxY, minZ, color);
        addLine(consumer, matrix, maxX, minY, maxZ, maxX, maxY, maxZ, color);
        addLine(consumer, matrix, minX, minY, maxZ, minX, maxY, maxZ, color);
        
        // Top and bottom edges
        addLine(consumer, matrix, minX, minY, minZ, maxX, minY, minZ, color);
        addLine(consumer, matrix, minX, maxY, minZ, maxX, maxY, minZ, color);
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
     * Toggles preview rendering
     */
    public static void togglePreview() {
        previewEnabled = !previewEnabled;
        
        Minecraft client = Minecraft.getInstance();
        if (client.player != null) {
            if (previewEnabled) {
                // Force immediate update
                lastUpdateTime = 0;
                client.player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal("§aVault preview enabled"),
                    true
                );
            } else {
                client.player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal("§7Vault preview disabled"),
                    true
                );
            }
        }
    }
    
    /**
     * Sets preview enabled state
     */
    public static void setPreviewEnabled(boolean enabled) {
        previewEnabled = enabled;
        if (!enabled) {
            cachedRibPositions.clear();
            cachedWebbingPositions.clear();
        }
    }
    
    /**
     * Checks if preview is enabled
     */
    public static boolean isPreviewEnabled() {
        return previewEnabled;
    }
    
    /**
     * Forces a preview update
     */
    public static void forceUpdate() {
        lastUpdateTime = 0;
    }
}
