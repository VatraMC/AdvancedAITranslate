package com.advancedtranslate.commands;

import com.advancedtranslate.AdvancedTranslatePlugin;
import com.advancedtranslate.utils.ConfigManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public class TranslateAdminCommand implements CommandExecutor {
    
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
    
    public TranslateAdminCommand(AdvancedTranslatePlugin plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("advancedtranslate.admin")) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', 
                configManager.getMessage("no-permission")));
            return true;
        }
        
        if (args.length == 0) {
            sender.sendMessage(ChatColor.RED + "Usage: /translateadmin <reload|toggle> [player]");
            return true;
        }
        
        String subCommand = args[0].toLowerCase();
        
        switch (subCommand) {
            case "reload":
                configManager.reloadConfig();
                sender.sendMessage(ChatColor.GREEN + "Configuration reloaded!");
                return true;
                
            case "toggle":
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Usage: /translateadmin toggle <player>");
                    return true;
                }
                
                String playerName = args[1];
                Player targetPlayer = Bukkit.getPlayer(playerName);
                
                if (targetPlayer == null) {
                    sender.sendMessage(ChatColor.RED + "Player not found: " + playerName);
                    return true;
                }
                
                boolean currentlyEnabled = configManager.isPlayerTranslationEnabled(targetPlayer.getUniqueId());
                configManager.setPlayerTranslationEnabled(targetPlayer.getUniqueId(), !currentlyEnabled);
                
                String status = !currentlyEnabled ? "enabled" : "disabled";
                sender.sendMessage(ChatColor.GREEN + "Translation " + status + " for " + targetPlayer.getName());
                
                if (!currentlyEnabled) {
                    String language = configManager.getPlayerLanguage(targetPlayer.getUniqueId());
                    targetPlayer.sendMessage(ChatColor.translateAlternateColorCodes('&', 
                        configManager.getMessage("translation-enabled").replace("{language}", language)));
                } else {
                    targetPlayer.sendMessage(ChatColor.translateAlternateColorCodes('&', 
                        configManager.getMessage("translation-disabled")));
                }
                return true;
                
            case "setlanguage":
                if (args.length < 3) {
                    sender.sendMessage(ChatColor.RED + "Usage: /translateadmin setlanguage <player> <language>");
                    return true;
                }
                
                String targetPlayerName = args[1];
                String language = args[2].toLowerCase();
                
                Player target = Bukkit.getPlayer(targetPlayerName);
                if (target == null) {
                    sender.sendMessage(ChatColor.RED + "Player not found: " + targetPlayerName);
                    return true;
                }
                
                if (!supportedLanguages.contains(language)) {
                    sender.sendMessage(ChatColor.RED + "Invalid language: " + language);
                    sender.sendMessage(ChatColor.YELLOW + "Supported languages: " + 
                        String.join(", ", supportedLanguages));
                    return true;
                }
                
                configManager.setPlayerLanguage(target.getUniqueId(), language);
                sender.sendMessage(ChatColor.GREEN + "Set " + target.getName() + "'s language to " + language);
                target.sendMessage(ChatColor.GREEN + "Your translation language has been set to " + language);
                return true;
                
            default:
                sender.sendMessage(ChatColor.RED + "Unknown subcommand: " + subCommand);
                sender.sendMessage(ChatColor.YELLOW + "Available commands: reload, toggle, setlanguage");
                return true;
        }
    }
}

