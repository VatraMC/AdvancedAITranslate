package com.advancedtranslate.commands;

import com.advancedtranslate.AdvancedTranslatePlugin;
import com.advancedtranslate.utils.ConfigManager;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public class TranslateCommand implements CommandExecutor {
    
    private final AdvancedTranslatePlugin plugin;
    private final ConfigManager configManager;
    
    // List of supported languages
    private final List<String> supportedLanguages = Arrays.asList(
        "english", "ukrainian", "spanish", "french", "german", 
        "italian", "portuguese", "chinese", "japanese", "korean", "arabic",
        "hindi", "dutch", "swedish", "norwegian", "danish", "finnish",
        "polish", "czech", "hungarian", "romanian", "bulgarian", "croatian",
        "serbian", "slovak", "slovenian", "estonian", "latvian", "lithuanian"
    );
    
    public TranslateCommand(AdvancedTranslatePlugin plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by players!");
            return true;
        }
        
        
        Player player = (Player) sender;
        
        if (!player.hasPermission("advancedtranslate.use")) {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', 
                configManager.getMessage("no-permission")));
            return true;
        }
        
        if (args.length == 0) {
            // Toggle translation on/off
            boolean currentlyEnabled = configManager.isPlayerTranslationEnabled(player.getUniqueId());
            configManager.setPlayerTranslationEnabled(player.getUniqueId(), !currentlyEnabled);
            
            if (!currentlyEnabled) {
                String language = configManager.getPlayerLanguage(player.getUniqueId());
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', 
                    configManager.getMessage("translation-enabled").replace("{language}", language)));
            } else {
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', 
                    configManager.getMessage("translation-disabled")));
            }
            return true;
        }
        
        if (args.length == 1) {
            String language = args[0].toLowerCase();
            
            if (!supportedLanguages.contains(language)) {
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', 
                    configManager.getMessage("invalid-language")));
                player.sendMessage(ChatColor.YELLOW + "Supported languages: " + 
                    String.join(", ", supportedLanguages));
                return true;
            }
            
            // Set language and enable translation
            configManager.setPlayerLanguage(player.getUniqueId(), language);
            configManager.setPlayerTranslationEnabled(player.getUniqueId(), true);
            
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', 
                configManager.getMessage("translation-enabled").replace("{language}", language)));
            return true;
        }
        
        player.sendMessage(ChatColor.RED + "Usage: /translate [language]");
        return true;
    }
}

