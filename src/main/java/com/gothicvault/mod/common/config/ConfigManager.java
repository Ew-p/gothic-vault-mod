package com.gothicvault.mod.common.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.gothicvault.mod.GothicVaultMod;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/**
 * Manages persistence and loading of vault configurations.
 * Stores per-player configurations as JSON files.
 */
public class ConfigManager {
    private static final Path CONFIG_DIR = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("gothicvault");
    
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();
    
    /**
     * Loads configuration for a specific player.
     * If no configuration exists, returns default configuration.
     * 
     * @param playerId UUID of the player
     * @return VaultConfiguration for the player
     */
    public VaultConfiguration loadConfig(UUID playerId) {
        Path configFile = getConfigPath(playerId);
        
        if (!Files.exists(configFile)) {
            GothicVaultMod.LOGGER.debug("No config found for player {}, using defaults", playerId);
            return getDefaults();
        }
        
        try {
            String json = Files.readString(configFile);
            return deserializeConfig(json);
        } catch (IOException e) {
            GothicVaultMod.LOGGER.error("Failed to load config for player {}", playerId, e);
            return getDefaults();
        }
    }
    
    /**
     * Saves configuration for a specific player.
     * 
     * @param playerId UUID of the player
     * @param config Configuration to save
     */
    public void saveConfig(UUID playerId, VaultConfiguration config) {
        try {
            // Ensure config directory exists
            Files.createDirectories(CONFIG_DIR);
            
            Path configFile = getConfigPath(playerId);
            String json = serializeConfig(config);
            Files.writeString(configFile, json);
            
            GothicVaultMod.LOGGER.debug("Saved config for player {}", playerId);
        } catch (IOException e) {
            GothicVaultMod.LOGGER.error("Failed to save config for player {}", playerId, e);
        }
    }
    
    /**
     * Gets default configuration values.
     * 
     * @return VaultConfiguration with default values
     */
    public VaultConfiguration getDefaults() {
        return new VaultConfiguration();
    }
    
    /**
     * Gets the config file path for a player.
     * 
     * @param playerId UUID of the player
     * @return Path to the player's config file
     */
    private Path getConfigPath(UUID playerId) {
        return CONFIG_DIR.resolve(playerId.toString() + ".json");
    }
    
    /**
     * Serializes a VaultConfiguration to JSON.
     * 
     * @param config Configuration to serialize
     * @return JSON string
     */
    private String serializeConfig(VaultConfiguration config) {
        JsonObject json = new JsonObject();
        
        // Serialize corners
        if (config.getCornerA() != null) {
            json.add("cornerA", serializeBlockPos(config.getCornerA()));
        }
        if (config.getCornerB() != null) {
            json.add("cornerB", serializeBlockPos(config.getCornerB()));
        }
        if (config.getCornerC() != null) {
            json.add("cornerC", serializeBlockPos(config.getCornerC()));
        }
        if (config.getCornerD() != null) {
            json.add("cornerD", serializeBlockPos(config.getCornerD()));
        }
        
        // Serialize height parameters
        json.addProperty("keystoneHeight", config.getKeystoneHeight());
        json.addProperty("perimeterHeight", config.getPerimeterHeight());
        
        // Serialize materials
        json.addProperty("ribMaterial", getBlockId(config.getRibMaterial()));
        json.addProperty("webbingMaterial", getBlockId(config.getWebbingMaterial()));
        json.addProperty("ribThickness", config.getRibThickness());
        
        // Serialize options
        json.addProperty("generateWebbing", config.isGenerateWebbing());
        
        return GSON.toJson(json);
    }
    
    /**
     * Deserializes a VaultConfiguration from JSON.
     * 
     * @param json JSON string
     * @return VaultConfiguration
     */
    private VaultConfiguration deserializeConfig(String json) {
        JsonObject jsonObj = GSON.fromJson(json, JsonObject.class);
        VaultConfiguration config = new VaultConfiguration();
        
        // Deserialize corners
        if (jsonObj.has("cornerA")) {
            config.setCornerA(deserializeBlockPos(jsonObj.getAsJsonObject("cornerA")));
        }
        if (jsonObj.has("cornerB")) {
            config.setCornerB(deserializeBlockPos(jsonObj.getAsJsonObject("cornerB")));
        }
        if (jsonObj.has("cornerC")) {
            config.setCornerC(deserializeBlockPos(jsonObj.getAsJsonObject("cornerC")));
        }
        if (jsonObj.has("cornerD")) {
            config.setCornerD(deserializeBlockPos(jsonObj.getAsJsonObject("cornerD")));
        }
        
        // Deserialize height parameters
        if (jsonObj.has("keystoneHeight")) {
            config.setKeystoneHeight(jsonObj.get("keystoneHeight").getAsInt());
        }
        if (jsonObj.has("perimeterHeight")) {
            config.setPerimeterHeight(jsonObj.get("perimeterHeight").getAsInt());
        }
        
        // Deserialize materials
        if (jsonObj.has("ribMaterial")) {
            config.setRibMaterial(getBlockFromId(jsonObj.get("ribMaterial").getAsString()));
        }
        if (jsonObj.has("webbingMaterial")) {
            config.setWebbingMaterial(getBlockFromId(jsonObj.get("webbingMaterial").getAsString()));
        }
        if (jsonObj.has("ribThickness")) {
            config.setRibThickness(jsonObj.get("ribThickness").getAsInt());
        }
        
        // Deserialize options
        if (jsonObj.has("generateWebbing")) {
            config.setGenerateWebbing(jsonObj.get("generateWebbing").getAsBoolean());
        }
        
        return config;
    }
    
    /**
     * Serializes a BlockPos to JSON.
     */
    private JsonObject serializeBlockPos(BlockPos pos) {
        JsonObject json = new JsonObject();
        json.addProperty("x", pos.getX());
        json.addProperty("y", pos.getY());
        json.addProperty("z", pos.getZ());
        return json;
    }
    
    /**
     * Deserializes a BlockPos from JSON.
     */
    private BlockPos deserializeBlockPos(JsonObject json) {
        int x = json.get("x").getAsInt();
        int y = json.get("y").getAsInt();
        int z = json.get("z").getAsInt();
        return new BlockPos(x, y, z);
    }
    
    /**
     * Gets the resource location ID for a block.
     */
    private String getBlockId(Block block) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        return id.toString();
    }
    
    /**
     * Gets a block from its resource location ID.
     */
    private Block getBlockFromId(String id) {
        ResourceLocation resourceLocation = ResourceLocation.parse(id);
        Block block = BuiltInRegistries.BLOCK.get(resourceLocation);
        return block != null ? block : Blocks.STONE_BRICKS;
    }
}
