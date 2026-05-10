package com.gothicvault.mod.client.input;

import com.gothicvault.mod.common.config.CornerSelectionState;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Handles in-world corner selection with visual feedback.
 * Players can click blocks to set corners A, B, C, D in sequence.
 */
public class CornerSelectorTool {
    private static boolean selectionModeActive = false;
    private static boolean wasRightClickPressed = false;
    
    /**
     * Initializes the corner selector tool.
     * Registers tick event to handle input.
     */
    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            
            // Toggle selection mode with keybinding
            if (KeyBindings.TOGGLE_CORNER_MODE.consumeClick()) {
                toggleSelectionMode(client.player);
            }
            
            // Handle right-click in selection mode
            if (selectionModeActive && client.options.keyUse.isDown()) {
                if (!wasRightClickPressed) {
                    wasRightClickPressed = true;
                    handleRightClick(client);
                }
            } else {
                wasRightClickPressed = false;
            }
        });
    }
    
    /**
     * Toggles corner selection mode on/off
     */
    private static void toggleSelectionMode(LocalPlayer player) {
        selectionModeActive = !selectionModeActive;
        
        if (selectionModeActive) {
            CornerSelectionState.Corner next = CornerSelectionState.getInstance()
                .getNextCorner(player.getUUID());
            
            if (next != null) {
                player.displayClientMessage(
                    Component.literal("§aCorner selection mode activated. Right-click to set corner " + next.name()),
                    false
                );
            } else {
                player.displayClientMessage(
                    Component.literal("§aCorner selection mode activated. All corners already set."),
                    false
                );
            }
        } else {
            player.displayClientMessage(
                Component.literal("§7Corner selection mode deactivated"),
                false
            );
        }
    }
    
    /**
     * Handles right-click in selection mode
     */
    private static void handleRightClick(Minecraft client) {
        if (client.player == null || client.level == null) return;
        
        // Get the block the player is looking at
        HitResult hitResult = client.hitResult;
        if (hitResult == null || hitResult.getType() != HitResult.Type.BLOCK) {
            return;
        }
        
        BlockHitResult blockHit = (BlockHitResult) hitResult;
        BlockPos pos = blockHit.getBlockPos();
        
        // Get next corner to set
        CornerSelectionState state = CornerSelectionState.getInstance();
        CornerSelectionState.Corner next = state.getNextCorner(client.player.getUUID());
        
        if (next == null) {
            client.player.displayClientMessage(
                Component.literal("§eAll corners already set. Use /gothicvault clear to reset."),
                true
            );
            return;
        }
        
        // Set corner locally
        state.setCorner(client.player.getUUID(), next, pos);
        
        // Send to server
        sendCornerToServer(next, pos);
        
        // Show feedback
        client.player.displayClientMessage(
            Component.literal(String.format("§aCorner %s set at §7(%d, %d, %d)", 
                next.name(), pos.getX(), pos.getY(), pos.getZ())),
            true
        );
        
        // Check if all corners are set
        int count = state.getCornerCount(client.player.getUUID());
        if (count < 4) {
            CornerSelectionState.Corner nextCorner = state.getNextCorner(client.player.getUUID());
            client.player.displayClientMessage(
                Component.literal(String.format("§e%d/4 corners set. Next: %s", count, nextCorner.name())),
                false
            );
        } else {
            client.player.displayClientMessage(
                Component.literal("§a✓ All 4 corners set! Press V to preview or use /gothicvault generate"),
                false
            );
            // Auto-disable selection mode when all corners are set
            selectionModeActive = false;
        }
    }
    
    /**
     * Sends corner selection to server
     */
    private static void sendCornerToServer(CornerSelectionState.Corner corner, BlockPos pos) {
        // TODO: Implement packet sending when packet system is ready
        // For now, corners are stored client-side only
    }
    
    /**
     * Checks if selection mode is currently active
     */
    public static boolean isSelectionModeActive() {
        return selectionModeActive;
    }
}
