package com.advancedtranslate.utils;

import com.advancedtranslate.AdvancedTranslatePlugin;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.bukkit.entity.Player;

import java.io.*;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerDataManager {
    
    private final AdvancedTranslatePlugin plugin;
    private final File playerDataFile;
    private final Gson gson;
    private final Map<UUID, PlayerData> playerDataMap;
    
    public PlayerDataManager(AdvancedTranslatePlugin plugin) {
        this.plugin = plugin;
        this.playerDataFile = new File(plugin.getDataFolder(), "playerdata.json");
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.playerDataMap = new HashMap<>();
        
        // Create data folder if it doesn't exist
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }
    }
    
    public void loadPlayerData() {
        if (!playerDataFile.exists()) {
            plugin.getLogger().info("No player data file found, creating new one.");
            savePlayerData();
            return;
        }
        
        try (FileReader reader = new FileReader(playerDataFile)) {
            JsonObject jsonObject = JsonParser.parseReader(reader).getAsJsonObject();
            
            for (String key : jsonObject.keySet()) {
                try {
                    UUID playerId = UUID.fromString(key);
                    JsonObject playerJson = jsonObject.getAsJsonObject(key);
                    
                    PlayerData data = new PlayerData();
                    data.language = playerJson.has("language") ? playerJson.get("language").getAsString() : "ukrainian";
                    data.translationEnabled = playerJson.has("translationEnabled") ? playerJson.get("translationEnabled").getAsBoolean() : false;
                    
                    playerDataMap.put(playerId, data);
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("Invalid UUID in player data: " + key);
                }
            }
            
            plugin.getLogger().info("Loaded player data for " + playerDataMap.size() + " players.");
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to load player data: " + e.getMessage());
        }
    }
    
    public void savePlayerData() {
        try (FileWriter writer = new FileWriter(playerDataFile)) {
            JsonObject jsonObject = new JsonObject();
            
            for (Map.Entry<UUID, PlayerData> entry : playerDataMap.entrySet()) {
                JsonObject playerJson = new JsonObject();
                playerJson.addProperty("language", entry.getValue().language);
                playerJson.addProperty("translationEnabled", entry.getValue().translationEnabled);
                jsonObject.add(entry.getKey().toString(), playerJson);
            }
            
            gson.toJson(jsonObject, writer);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save player data: " + e.getMessage());
        }
    }
    
    public String getPlayerLanguage(UUID playerId) {
        PlayerData data = playerDataMap.get(playerId);
        return data != null ? data.language : "ukrainian";
    }
    
    public void setPlayerLanguage(UUID playerId, String language) {
        PlayerData data = playerDataMap.computeIfAbsent(playerId, k -> new PlayerData());
        data.language = language;
        savePlayerData();
    }
    
    public boolean isPlayerTranslationEnabled(UUID playerId) {
        PlayerData data = playerDataMap.get(playerId);
        return data != null ? data.translationEnabled : false;
    }
    
    public void setPlayerTranslationEnabled(UUID playerId, boolean enabled) {
        PlayerData data = playerDataMap.computeIfAbsent(playerId, k -> new PlayerData());
        data.translationEnabled = enabled;
        savePlayerData();
    }
    
    public void onPlayerJoin(Player player) {
        UUID playerId = player.getUniqueId();
        PlayerData data = playerDataMap.get(playerId);
        
        if (data != null) {
            String language = data.language;
            boolean enabled = data.translationEnabled;
            
            if (enabled) {
                player.sendMessage("§eYour translation language is set to: §6" + language.substring(0, 1).toUpperCase() + language.substring(1));
                player.sendMessage("§eTranslation is currently §aenabled§e. Use §6/translate §eto toggle.");
            } else {
                player.sendMessage("§eYour translation language is set to: §6" + language.substring(0, 1).toUpperCase() + language.substring(1));
                player.sendMessage("§eTranslation is currently §cdisabled§e. Use §6/translate §eto enable.");
            }
        } else {
            // New player - set defaults
            setPlayerLanguage(playerId, "ukrainian");
            setPlayerTranslationEnabled(playerId, false);
            player.sendMessage("§eWelcome! Your translation language is set to: §6Ukrainian");
            player.sendMessage("§eUse §6/translate §eto enable translation or §6/translate <language> §eto change language.");
        }
    }
    
    private static class PlayerData {
        String language = "ukrainian";
        boolean translationEnabled = false;
    }
}

