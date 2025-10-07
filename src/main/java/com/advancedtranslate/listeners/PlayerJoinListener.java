package com.advancedtranslate.listeners;

import com.advancedtranslate.AdvancedTranslatePlugin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {
    
    private final AdvancedTranslatePlugin plugin;
    
    public PlayerJoinListener(AdvancedTranslatePlugin plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        // Show welcome message with language settings
        plugin.getConfigManager().getPlayerDataManager().onPlayerJoin(event.getPlayer());
    }
}

