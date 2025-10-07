package com.advancedtranslate.utils;

import com.advancedtranslate.AdvancedTranslatePlugin;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.UUID;

public class ConfigManager {
    
    private final AdvancedTranslatePlugin plugin;
    private FileConfiguration config;
    private PlayerDataManager playerDataManager;
    
    public ConfigManager(AdvancedTranslatePlugin plugin) {
        this.plugin = plugin;
    }
    
    public void loadConfig() {
        plugin.saveDefaultConfig();
        config = plugin.getConfig();
        
        // Set default values if not present
        config.addDefault("api.cerebras-key", "YOUR_API_KEY_HERE");
        config.addDefault("api.base-url", "https://api.cerebras.ai/v1/chat/completions");
        config.addDefault("api.model", "llama-4-maverick-17b-128e-instruct");
        config.addDefault("api.max-tokens", 32768);
        config.addDefault("api.temperature", 0.6);
        config.addDefault("api.top-p", 0.9);
        config.addDefault("translation.default-language", "ukrainian");
        config.addDefault("translation.auto-detect", true);
        config.addDefault("messages.prefix", "&8[&6Translate&8]&r ");
        config.addDefault("messages.translation-enabled", "&aIncoming message translation enabled for {language}");
        config.addDefault("messages.translation-disabled", "&cIncoming message translation disabled");
        config.addDefault("messages.invalid-language", "&cInvalid language. Use: /translate <language>");
        config.addDefault("messages.api-error", "&cTranslation failed. Please try again later.");
        config.addDefault("messages.no-permission", "&cYou don't have permission to use this command.");
        
        config.options().copyDefaults(true);
        plugin.saveConfig();
        
        // Initialize player data manager
        playerDataManager = new PlayerDataManager(plugin);
        playerDataManager.loadPlayerData();
    }
    
    public String getCerebrasApiKey() {
        return config.getString("api.cerebras-key");
    }
    
    public String getApiBaseUrl() {
        return config.getString("api.base-url");
    }
    
    public String getModel() {
        return config.getString("api.model");
    }
    
    public int getMaxTokens() {
        return config.getInt("api.max-tokens");
    }
    
    public double getTemperature() {
        return config.getDouble("api.temperature");
    }
    
    public double getTopP() {
        return config.getDouble("api.top-p");
    }
    
    public String getReasoningEffort() {
        return config.getString("api.reasoning-effort");
    }
    
    public String getDefaultLanguage() {
        return config.getString("translation.default-language");
    }
    
    public boolean isAutoDetectEnabled() {
        return config.getBoolean("translation.auto-detect");
    }
    
    public String getMessage(String key) {
        return config.getString("messages." + key, "&cMessage not found: " + key);
    }
    
    public void setPlayerLanguage(UUID playerId, String language) {
        if (playerDataManager != null) {
            playerDataManager.setPlayerLanguage(playerId, language);
        }
    }
    
    public String getPlayerLanguage(UUID playerId) {
        if (playerDataManager != null) {
            return playerDataManager.getPlayerLanguage(playerId);
        }
        return getDefaultLanguage();
    }
    
    public void setPlayerTranslationEnabled(UUID playerId, boolean enabled) {
        if (playerDataManager != null) {
            playerDataManager.setPlayerTranslationEnabled(playerId, enabled);
        }
    }
    
    public boolean isPlayerTranslationEnabled(UUID playerId) {
        if (playerDataManager != null) {
            return playerDataManager.isPlayerTranslationEnabled(playerId);
        }
        return false;
    }
    
    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }
    
    public void reloadConfig() {
        plugin.reloadConfig();
        config = plugin.getConfig();
    }
}

