package com.advancedtranslate;

import com.advancedtranslate.commands.TranslateCommand;
import com.advancedtranslate.commands.TranslateAdminCommand;
import com.advancedtranslate.listeners.ChatListener;
import com.advancedtranslate.listeners.PlayerJoinListener;
import com.advancedtranslate.services.TranslationService;
import com.advancedtranslate.utils.ConfigManager;
import org.bukkit.plugin.java.JavaPlugin;

public class AdvancedTranslatePlugin extends JavaPlugin {
    
    private ConfigManager configManager;
    private TranslationService translationService;
    
    @Override
    public void onEnable() {
        // Initialize configuration
        configManager = new ConfigManager(this);
        configManager.loadConfig();
        
        // Initialize translation service
        translationService = new TranslationService(configManager);
        
        // Register commands
        getCommand("translate").setExecutor(new TranslateCommand(this));
        getCommand("translateadmin").setExecutor(new TranslateAdminCommand(this));
        
        // Register listeners
        getServer().getPluginManager().registerEvents(new ChatListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(this), this);
        
        getLogger().info("AdvancedTranslate plugin has been enabled!");
    }
    
    @Override
    public void onDisable() {
        // Save player data before shutdown
        if (configManager != null && configManager.getPlayerDataManager() != null) {
            configManager.getPlayerDataManager().savePlayerData();
        }
        
        // Shutdown translation service
        if (translationService != null) {
            translationService.shutdown();
        }
        
        getLogger().info("AdvancedTranslate plugin has been disabled!");
    }
    
    public ConfigManager getConfigManager() {
        return configManager;
    }
    
    public TranslationService getTranslationService() {
        return translationService;
    }
}

