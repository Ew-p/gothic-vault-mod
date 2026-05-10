package com.gothicvault.mod.common.command;

import com.gothicvault.mod.common.config.CornerSelectionState;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.concurrent.CompletableFuture;

/**
 * Handles /gothicvault setcorner <A|B|C|D> command
 * Sets a corner at the player's current position
 */
public class SetCornerCommand {
    
    private static final SuggestionProvider<CommandSourceStack> CORNER_SUGGESTIONS = 
        (context, builder) -> {
            builder.suggest("A");
            builder.suggest("B");
            builder.suggest("C");
            builder.suggest("D");
            return builder.buildFuture();
        };
    
    /**
     * Registers the setcorner subcommand
     */
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("gothicvault")
                .then(Commands.literal("setcorner")
                    .then(Commands.argument("corner", StringArgumentType.word())
                        .suggests(CORNER_SUGGESTIONS)
                        .executes(SetCornerCommand::execute)
                    )
                )
        );
    }
    
    /**
     * Executes the setcorner command
     */
    private static int execute(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        String cornerArg = StringArgumentType.getString(context, "corner").toUpperCase();
        
        // Parse corner argument
        CornerSelectionState.Corner corner;
        try {
            corner = CornerSelectionState.Corner.valueOf(cornerArg);
        } catch (IllegalArgumentException e) {
            source.sendFailure(Component.literal("§cInvalid corner! Use A, B, C, or D"));
            return 0;
        }
        
        // Get player position
        BlockPos pos = player.blockPosition();
        
        // Set corner
        CornerSelectionState state = CornerSelectionState.getInstance();
        state.setCorner(player.getUUID(), corner, pos);
        
        // Send confirmation
        source.sendSuccess(() -> Component.literal(
            String.format("§aCorner %s set at §7(%d, %d, %d)", 
                corner.name(), pos.getX(), pos.getY(), pos.getZ())
        ), false);
        
        // Show progress
        int count = state.getCornerCount(player.getUUID());
        if (count < 4) {
            CornerSelectionState.Corner next = state.getNextCorner(player.getUUID());
            source.sendSuccess(() -> Component.literal(
                String.format("§e%d/4 corners set. Next: %s", count, next.name())
            ), false);
        } else {
            source.sendSuccess(() -> Component.literal(
                "§a✓ All 4 corners set! Use §7/gothicvault generate §ato create the vault"
            ), false);
        }
        
        return 1;
    }
}
