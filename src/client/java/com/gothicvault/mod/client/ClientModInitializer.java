package com.gothicvault.mod.client;

import net.fabricmc.api.ClientModInitializer;
import com.gothicvault.mod.GothicVaultMod;
import com.gothicvault.mod.client.gui.renderer.CornerHighlightRenderer;
import com.gothicvault.mod.client.gui.renderer.VaultPreviewRenderer;
import com.gothicvault.mod.client.input.CornerSelectorTool;
import com.gothicvault.mod.client.input.KeyBindings;

/**
 * Client-side entry point for the Gothic Vault Mod.
 * Handles client-specific initialization like GUI, keybindings, and renderers.
 */
public class ClientModInitializer implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		GothicVaultMod.LOGGER.info("Initializing Gothic Vault Mod (Client)");
		
		// Register keybindings
		KeyBindings.register();
		GothicVaultMod.LOGGER.info("Registered keybindings");
		
		// Register renderers
		CornerHighlightRenderer.register();
		VaultPreviewRenderer.register();
		GothicVaultMod.LOGGER.info("Registered renderers");
		
		// Initialize corner selector tool
		CornerSelectorTool.initialize();
		GothicVaultMod.LOGGER.info("Initialized corner selector tool");
		
		GothicVaultMod.LOGGER.info("Gothic Vault Mod (Client) initialized successfully");
	}
}
