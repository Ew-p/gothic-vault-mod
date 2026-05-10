package com.gothicvault.mod.common.command;

import com.gothicvault.mod.common.config.VaultConfiguration;
import com.gothicvault.mod.common.generator.GenerationResult;
import com.gothicvault.mod.common.generator.VaultGenerator;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * Handles /gothicvault test command
 * Quick test command that generates a small vault at the player's position
 */
public class TestCommand {
    
    private static final VaultGenerator GENERATOR = new VaultGenerator();
    
    /**
     * Registers the test subcommand
     */
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("gothicvault")
                .then(Commands.literal("test")
                    .executes(TestCommand::execute)
                )
        );
    }
    
    /**
     * Executes the test command
     * Creates a small 20x20 vault at the player's position
     */
    private static int execute(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel world = source.getLevel();
        
        // Get player position
        BlockPos playerPos = player.blockPosition();
        
        // Create a 20x20 square around the player
        BlockPos cornerA = playerPos.offset(-10, 0, -10);
        BlockPos cornerB = playerPos.offset(10, 0, -10);
        BlockPos cornerC = playerPos.offset(10, 0, 10);
        BlockPos cornerD = playerPos.offset(-10, 0, 10);
        
        // Create test configuration
        VaultConfiguration config = new VaultConfiguration();
        config.setCornerA(cornerA);
        config.setCornerB(cornerB);
        config.setCornerC(cornerC);
        config.setCornerD(cornerD);
        config.setKeystoneHeight(10);
        config.setPerimeterHeight(5);
        config.setRibThickness(1);
        config.setGenerateWebbing(true);
        
        source.sendSuccess(() -> Component.literal("§aGenerating test vault (20x20)..."), true);
        source.sendSuccess(() -> Component.literal(String.format("§7Corners: A%s, B%s, C%s, D%s",
            formatPos(cornerA), formatPos(cornerB), formatPos(cornerC), formatPos(cornerD)
        )), false);
        
        // Generate asynchronously
        GENERATOR.generateVault(world, config, player.getUUID())
            .thenAccept(result -> {
                if (result.isSuccess()) {
                    source.sendSuccess(() -> Component.literal(
                        String.format("§a✓ Test vault generated! Placed %d blocks in %.2fs",
                            result.getBlocksPlaced(),
                            result.getDurationMs() / 1000.0)
                    ), true);
                } else {
                    source.sendFailure(Component.literal(
                        "§c✗ Test generation failed: " + result.getErrorMessage().orElse("Unknown error")
                    ));
                }
            })
            .exceptionally(throwable -> {
                source.sendFailure(Component.literal(
                    "§c✗ Test generation error: " + throwable.getMessage()
                ));
                return null;
            });
        
        return 1;
    }
    
    /**
     * Formats a BlockPos for display
     */
    private static String formatPos(BlockPos pos) {
        return String.format("(%d,%d,%d)", pos.getX(), pos.getY(), pos.getZ());
    }
}
