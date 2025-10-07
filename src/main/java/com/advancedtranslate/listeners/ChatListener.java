package com.advancedtranslate.listeners;

import com.advancedtranslate.AdvancedTranslatePlugin;
import com.advancedtranslate.utils.ConfigManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.UUID;

public class ChatListener implements Listener {
    
    private final AdvancedTranslatePlugin plugin;
    private final ConfigManager configManager;
    
    public ChatListener(AdvancedTranslatePlugin plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
    }
    
    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player sender = event.getPlayer();
        String originalMessage = event.getMessage();
        
        // Cancel the original event to prevent the message from being sent normally
        event.setCancelled(true);
        
        // Send the original message to all players first
        String formattedOriginalMessage = String.format(event.getFormat(), 
            sender.getDisplayName(), originalMessage);
        
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            player.sendMessage(formattedOriginalMessage);
        }
        plugin.getServer().getConsoleSender().sendMessage(formattedOriginalMessage);
        
        // Now check if any players have translation enabled and send them translated versions
        for (Player recipient : plugin.getServer().getOnlinePlayers()) {
            UUID recipientId = recipient.getUniqueId();
            
            // Skip if translation is not enabled for this recipient
            if (!configManager.isPlayerTranslationEnabled(recipientId)) {
                continue;
            }
            
            // Skip if the recipient is the sender (don't translate their own message)
            if (recipient.equals(sender)) {
                continue;
            }
            
            String targetLanguage = configManager.getPlayerLanguage(recipientId);
            
            // Translate the message for this specific recipient
            plugin.getTranslationService().translateMessage(originalMessage, targetLanguage, sender)
                .thenAccept(translatedMessage -> {
                    // Run on main thread for Bukkit operations
                    plugin.getServer().getScheduler().runTask(plugin, () -> {
                        if (translatedMessage != null) {
                            // Add (TRANSLATED) prefix with language
                            String languageDisplay = targetLanguage.substring(0, 1).toUpperCase() + targetLanguage.substring(1);
                            String prefixedMessage = "&8[&6TRANSLATED&8]&r &7(" + languageDisplay + ")&r " + translatedMessage;
                            
                            // Send the translated message only to this specific recipient
                            recipient.sendMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', prefixedMessage));
                        }
                    });
                })
                .exceptionally(throwable -> {
                    // Handle translation errors silently for individual recipients
                    plugin.getLogger().warning("Translation failed for recipient " + recipient.getName() + ": " + throwable.getMessage());
                    return null;
                });
        }
    }
}

