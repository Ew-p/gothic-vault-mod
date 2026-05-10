package com.gothicvault.mod.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/**
 * Main command handler for /gothicvault
 * Provides base command structure and help text
 */
public class GothicVaultCommand {
    
    /**
     * Registers the /gothicvault command and all subcommands
     */
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        // Register base command with help
        dispatcher.register(
            Commands.literal("gothicvault")
                .executes(GothicVaultCommand::showHelp)
        );
        
        // Register all subcommands
        SetCornerCommand.register(dispatcher);
        ConfigCommand.register(dispatcher);
        GenerateCommand.register(dispatcher);
        ClearCommand.register(dispatcher);
        TestCommand.register(dispatcher);
    }
    
    /**
     * Shows help text when /gothicvault is executed without arguments
     */
    private static int showHelp(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        
        source.sendSuccess(() -> Component.literal("§6=== Gothic Vault Mod ==="), false);
        source.sendSuccess(() -> Component.literal("§eAvailable commands:"), false);
        source.sendSuccess(() -> Component.literal("§7/gothicvault setcorner <A|B|C|D> §f- Set a corner at your position"), false);
        source.sendSuccess(() -> Component.literal("§7/gothicvault config <parameter> <value> §f- Configure vault parameters"), false);
        source.sendSuccess(() -> Component.literal("§7/gothicvault generate §f- Generate the vault"), false);
        source.sendSuccess(() -> Component.literal("§7/gothicvault clear §f- Clear corner selection"), false);
        source.sendSuccess(() -> Component.literal("§7/gothicvault test §f- Quick test with default configuration"), false);
        
        return 1;
    }
}
