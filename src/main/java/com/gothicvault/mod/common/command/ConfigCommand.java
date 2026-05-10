package com.gothicvault.mod.common.command;

import com.gothicvault.mod.common.config.ConfigManager;
import com.gothicvault.mod.common.config.VaultConfiguration;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Handles /gothicvault config <parameter> <value> command
 * Allows configuration of vault parameters
 */
public class ConfigCommand {
    
    private static final ConfigManager CONFIG_MANAGER = new ConfigManager();
    
    private static final SuggestionProvider<CommandSourceStack> PARAMETER_SUGGESTIONS = 
        (context, builder) -> {
            builder.suggest("keystoneHeight");
            builder.suggest("perimeterHeight");
            builder.suggest("ribThickness");
            builder.suggest("ribMaterial");
            builder.suggest("webbingMaterial");
            builder.suggest("generateWebbing");
            return builder.buildFuture();
        };
    
    /**
     * Registers the config subcommand
     */
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("gothicvault")
                .then(Commands.literal("config")
                    // Show current config
                    .executes(ConfigCommand::showConfig)
                    // Set keystoneHeight
                    .then(Commands.literal("keystoneHeight")
                        .then(Commands.argument("value", IntegerArgumentType.integer(1, 100))
                            .executes(ctx -> setKeystoneHeight(ctx, IntegerArgumentType.getInteger(ctx, "value")))
                        )
                    )
                    // Set perimeterHeight
                    .then(Commands.literal("perimeterHeight")
                        .then(Commands.argument("value", IntegerArgumentType.integer(1, 100))
                            .executes(ctx -> setPerimeterHeight(ctx, IntegerArgumentType.getInteger(ctx, "value")))
                        )
                    )
                    // Set ribThickness
                    .then(Commands.literal("ribThickness")
                        .then(Commands.argument("value", IntegerArgumentType.integer(1, 5))
                            .executes(ctx -> setRibThickness(ctx, IntegerArgumentType.getInteger(ctx, "value")))
                        )
                    )
                    // Set ribMaterial
                    .then(Commands.literal("ribMaterial")
                        .then(Commands.argument("block", StringArgumentType.greedyString())
                            .executes(ctx -> setRibMaterial(ctx, StringArgumentType.getString(ctx, "block")))
                        )
                    )
                    // Set webbingMaterial
                    .then(Commands.literal("webbingMaterial")
                        .then(Commands.argument("block", StringArgumentType.greedyString())
                            .executes(ctx -> setWebbingMaterial(ctx, StringArgumentType.getString(ctx, "block")))
                        )
                    )
                    // Set generateWebbing
                    .then(Commands.literal("generateWebbing")
                        .then(Commands.argument("value", BoolArgumentType.bool())
                            .executes(ctx -> setGenerateWebbing(ctx, BoolArgumentType.getBool(ctx, "value")))
                        )
                    )
                )
        );
    }
    
    /**
     * Shows current configuration
     */
    private static int showConfig(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        
        VaultConfiguration config = CONFIG_MANAGER.loadConfig(player.getUUID());
        
        source.sendSuccess(() -> Component.literal("§6=== Current Vault Configuration ==="), false);
        source.sendSuccess(() -> Component.literal(String.format("§eKeystone Height: §7%d", config.getKeystoneHeight())), false);
        source.sendSuccess(() -> Component.literal(String.format("§ePerimeter Height: §7%d", config.getPerimeterHeight())), false);
        source.sendSuccess(() -> Component.literal(String.format("§eRib Thickness: §7%d", config.getRibThickness())), false);
        source.sendSuccess(() -> Component.literal(String.format("§eRib Material: §7%s", getBlockName(config.getRibMaterial()))), false);
        source.sendSuccess(() -> Component.literal(String.format("§eWebbing Material: §7%s", getBlockName(config.getWebbingMaterial()))), false);
        source.sendSuccess(() -> Component.literal(String.format("§eGenerate Webbing: §7%s", config.isGenerateWebbing())), false);
        
        return 1;
    }
    
    /**
     * Sets keystone height
     */
    private static int setKeystoneHeight(CommandContext<CommandSourceStack> context, int value) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        
        VaultConfiguration config = CONFIG_MANAGER.loadConfig(player.getUUID());
        config.setKeystoneHeight(value);
        CONFIG_MANAGER.saveConfig(player.getUUID(), config);
        
        source.sendSuccess(() -> Component.literal(String.format("§aKeystone height set to §7%d", value)), false);
        return 1;
    }
    
    /**
     * Sets perimeter height
     */
    private static int setPerimeterHeight(CommandContext<CommandSourceStack> context, int value) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        
        VaultConfiguration config = CONFIG_MANAGER.loadConfig(player.getUUID());
        
        // Validate that perimeter height is less than keystone height
        if (value >= config.getKeystoneHeight()) {
            source.sendFailure(Component.literal(String.format(
                "§cPerimeter height (%d) must be less than keystone height (%d)", 
                value, config.getKeystoneHeight()
            )));
            return 0;
        }
        
        config.setPerimeterHeight(value);
        CONFIG_MANAGER.saveConfig(player.getUUID(), config);
        
        source.sendSuccess(() -> Component.literal(String.format("§aPerimeter height set to §7%d", value)), false);
        return 1;
    }
    
    /**
     * Sets rib thickness
     */
    private static int setRibThickness(CommandContext<CommandSourceStack> context, int value) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        
        VaultConfiguration config = CONFIG_MANAGER.loadConfig(player.getUUID());
        config.setRibThickness(value);
        CONFIG_MANAGER.saveConfig(player.getUUID(), config);
        
        source.sendSuccess(() -> Component.literal(String.format("§aRib thickness set to §7%d", value)), false);
        return 1;
    }
    
    /**
     * Sets rib material
     */
    private static int setRibMaterial(CommandContext<CommandSourceStack> context, String blockId) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        
        Block block = parseBlock(blockId);
        if (block == null || block == Blocks.AIR) {
            source.sendFailure(Component.literal(String.format("§cInvalid block: %s", blockId)));
            return 0;
        }
        
        VaultConfiguration config = CONFIG_MANAGER.loadConfig(player.getUUID());
        config.setRibMaterial(block);
        CONFIG_MANAGER.saveConfig(player.getUUID(), config);
        
        source.sendSuccess(() -> Component.literal(String.format("§aRib material set to §7%s", getBlockName(block))), false);
        return 1;
    }
    
    /**
     * Sets webbing material
     */
    private static int setWebbingMaterial(CommandContext<CommandSourceStack> context, String blockId) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        
        Block block = parseBlock(blockId);
        if (block == null || block == Blocks.AIR) {
            source.sendFailure(Component.literal(String.format("§cInvalid block: %s", blockId)));
            return 0;
        }
        
        VaultConfiguration config = CONFIG_MANAGER.loadConfig(player.getUUID());
        config.setWebbingMaterial(block);
        CONFIG_MANAGER.saveConfig(player.getUUID(), config);
        
        source.sendSuccess(() -> Component.literal(String.format("§aWebbing material set to §7%s", getBlockName(block))), false);
        return 1;
    }
    
    /**
     * Sets generate webbing flag
     */
    private static int setGenerateWebbing(CommandContext<CommandSourceStack> context, boolean value) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        
        VaultConfiguration config = CONFIG_MANAGER.loadConfig(player.getUUID());
        config.setGenerateWebbing(value);
        CONFIG_MANAGER.saveConfig(player.getUUID(), config);
        
        source.sendSuccess(() -> Component.literal(String.format("§aGenerate webbing set to §7%s", value)), false);
        return 1;
    }
    
    /**
     * Parses a block from a string ID
     */
    private static Block parseBlock(String blockId) {
        try {
            // Try with minecraft: namespace if not specified
            if (!blockId.contains(":")) {
                blockId = "minecraft:" + blockId;
            }
            
            ResourceLocation resourceLocation = ResourceLocation.parse(blockId);
            return BuiltInRegistries.BLOCK.get(resourceLocation);
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Gets the display name of a block
     */
    private static String getBlockName(Block block) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        return id.toString();
    }
}
