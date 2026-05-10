package com.gothicvault.mod;

import com.gothicvault.mod.common.command.GothicVaultCommand;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main entry point for the Gothic Vault Mod.
 * Handles server-side and common initialization.
 */
public class GothicVaultMod implements ModInitializer {
	public static final String MOD_ID = "gothicvault";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Initializing Gothic Vault Mod");
		
		// Register commands
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			GothicVaultCommand.register(dispatcher);
			LOGGER.info("Registered /gothicvault command");
		});
		
		// TODO: Register packet handlers (for future GUI implementation)
		
		LOGGER.info("Gothic Vault Mod initialized successfully");
	}
}
