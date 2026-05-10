package com.gothicvault.mod.common.command;

import com.gothicvault.mod.common.config.CornerSelectionState;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Handles /gothicvault clear command
 * Clears all corner selections for the player
 */
public class ClearCommand {
    
    /**
     * Registers the clear subcommand
     */
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("gothicvault")
                .then(Commands.literal("clear")
                    .executes(ClearCommand::execute)
                )
        );
    }
    
    /**
     * Executes the clear command
     */
    private static int execute(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        
        CornerSelectionState state = CornerSelectionState.getInstance();
        int previousCount = state.getCornerCount(player.getUUID());
        
        if (previousCount == 0) {
            source.sendSuccess(() -> Component.literal("§eNo corners to clear"), false);
            return 1;
        }
        
        state.clear(player.getUUID());
        
        source.sendSuccess(() -> Component.literal(
            String.format("§aCleared %d corner selection%s", 
                previousCount, 
                previousCount == 1 ? "" : "s")
        ), false);
        
        return 1;
    }
}
