package com.gothicvault.mod.common.command;

import com.gothicvault.mod.common.config.ConfigManager;
import com.gothicvault.mod.common.config.CornerSelectionState;
import com.gothicvault.mod.common.config.VaultConfiguration;
import com.gothicvault.mod.common.generator.GenerationResult;
import com.gothicvault.mod.common.generator.VaultGenerator;
import com.gothicvault.mod.common.validation.ValidationResult;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * Handles /gothicvault generate command
 * Triggers vault generation with current configuration
 */
public class GenerateCommand {
    
    private static final ConfigManager CONFIG_MANAGER = new ConfigManager();
    private static final VaultGenerator GENERATOR = new VaultGenerator();
    
    /**
     * Registers the generate subcommand
     */
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("gothicvault")
                .then(Commands.literal("generate")
                    .executes(GenerateCommand::execute)
                )
        );
    }
    
    /**
     * Executes the generate command
     */
    private static int execute(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel world = source.getLevel();
        
        // Load configuration
        VaultConfiguration config = CONFIG_MANAGER.loadConfig(player.getUUID());
        
        // Apply corner selections to config
        CornerSelectionState cornerState = CornerSelectionState.getInstance();
        if (!cornerState.applyToConfig(player.getUUID(), config)) {
            source.sendFailure(Component.literal("§cAll 4 corners must be set before generating!"));
            source.sendFailure(Component.literal(String.format(
                "§cCurrently %d/4 corners set. Use §7/gothicvault setcorner <A|B|C|D>",
                cornerState.getCornerCount(player.getUUID())
            )));
            return 0;
        }
        
        // Validate configuration
        ValidationResult validation = config.validate();
        if (!validation.isValid()) {
            source.sendFailure(Component.literal("§cConfiguration is invalid:"));
            for (String error : validation.getErrors()) {
                source.sendFailure(Component.literal("§c  - " + error));
            }
            return 0;
        }
        
        // Show warnings if any
        if (!validation.getWarnings().isEmpty()) {
            for (String warning : validation.getWarnings()) {
                source.sendSuccess(() -> Component.literal("§e⚠ " + warning), false);
            }
        }
        
        // Start generation
        source.sendSuccess(() -> Component.literal("§aStarting vault generation..."), true);
        
        // Generate asynchronously
        GENERATOR.generateVault(world, config, player.getUUID())
            .thenAccept(result -> {
                // Send result to player
                if (result.isSuccess()) {
                    source.sendSuccess(() -> Component.literal(
                        String.format("§a✓ Vault generated! Placed %d blocks in %.2fs",
                            result.getBlocksPlaced(),
                            result.getDurationMs() / 1000.0)
                    ), true);
                } else {
                    source.sendFailure(Component.literal(
                        "§c✗ Generation failed: " + result.getErrorMessage().orElse("Unknown error")
                    ));
                }
            })
            .exceptionally(throwable -> {
                source.sendFailure(Component.literal(
                    "§c✗ Generation error: " + throwable.getMessage()
                ));
                return null;
            });
        
        return 1;
    }
}
