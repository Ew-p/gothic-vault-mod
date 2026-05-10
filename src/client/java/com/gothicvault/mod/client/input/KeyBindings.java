package com.gothicvault.mod.client.input;

import com.gothicvault.mod.client.gui.renderer.VaultPreviewRenderer;
import com.gothicvault.mod.common.config.CornerSelectionState;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * Manages keybindings for the Gothic Vault mod.
 */
public class KeyBindings {
    public static final String CATEGORY = "key.categories.gothicvault";
    
    // Keybinding for toggling corner selection mode
    public static KeyMapping TOGGLE_CORNER_MODE;
    
    // Keybinding for toggling preview rendering
    public static KeyMapping TOGGLE_PREVIEW;
    
    // Keybinding for clearing selection
    public static KeyMapping CLEAR_SELECTION;
    
    /**
     * Registers all keybindings
     */
    public static void register() {
        TOGGLE_CORNER_MODE = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.gothicvault.toggle_corner_mode",
            GLFW.GLFW_KEY_G,
            CATEGORY
        ));
        
        TOGGLE_PREVIEW = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.gothicvault.toggle_preview",
            GLFW.GLFW_KEY_V,
            CATEGORY
        ));
        
        CLEAR_SELECTION = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.gothicvault.clear_selection",
            GLFW.GLFW_KEY_C,
            CATEGORY
        ));
        
        // Register tick handler for keybindings
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            handleKeybindings(client);
        });
    }
    
    /**
     * Handles keybinding presses
     */
    private static void handleKeybindings(Minecraft client) {
        if (client.player == null) return;
        
        // Toggle preview
        if (TOGGLE_PREVIEW.consumeClick()) {
            VaultPreviewRenderer.togglePreview();
        }
        
        // Clear selection
        if (CLEAR_SELECTION.consumeClick()) {
            CornerSelectionState state = CornerSelectionState.getInstance();
            int count = state.getCornerCount(client.player.getUUID());
            
            if (count > 0) {
                state.clear(client.player.getUUID());
                VaultPreviewRenderer.setPreviewEnabled(false);
                client.player.displayClientMessage(
                    Component.literal(String.format("§aCleared %d corner%s", count, count == 1 ? "" : "s")),
                    true
                );
            } else {
                client.player.displayClientMessage(
                    Component.literal("§eNo corners to clear"),
                    true
                );
            }
        }
    }
}
