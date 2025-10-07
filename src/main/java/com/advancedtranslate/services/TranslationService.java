package com.advancedtranslate.services;

import com.advancedtranslate.utils.ConfigManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.*;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class TranslationService {
    
    private final ConfigManager configManager;
    private final OkHttpClient httpClient;
    private final Gson gson;
    
    public TranslationService(ConfigManager configManager) {
        this.configManager = configManager;
        this.gson = new Gson();
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
    }
    
    public CompletableFuture<String> translateMessage(String message, String targetLanguage, Player sender) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // Detect source language if auto-detect is enabled
                String sourceLanguage = configManager.isAutoDetectEnabled() ? 
                    detectLanguage(message) : "auto";
                
                // Skip translation if already in target language
                if (sourceLanguage.equalsIgnoreCase(targetLanguage)) {
                    return null;
                }
                
                String translatedMessage = callCerebrasAPI(message, sourceLanguage, targetLanguage);
                
                if (translatedMessage != null && !translatedMessage.trim().isEmpty()) {
                    // Format the message as requested: (Name of the user) : (translated message)
                    return sender.getName() + " : " + translatedMessage;
                }
                
                return null;
            } catch (Exception e) {
                Bukkit.getLogger().warning("Translation error: " + e.getMessage());
                return null;
            }
        });
    }
    
    private String detectLanguage(String message) {
        // Simple language detection based on common patterns
        // This is a basic implementation - you might want to use a more sophisticated approach
        
        // Check for common Ukrainian patterns
        if (message.matches(".*[а-яіїєґ].*") || 
            message.matches(".*[А-ЯІЇЄҐ].*")) {
            return "ukrainian";
        }
        
        // Check for common Russian patterns
        if (message.matches(".*[а-яё].*") || 
            message.matches(".*[А-ЯЁ].*")) {
            return "russian";
        }
        
        // Check for common English patterns
        if (message.matches(".*[a-zA-Z].*")) {
            return "english";
        }
        
        // Default to auto-detect
        return "auto";
    }
    
    private String callCerebrasAPI(String message, String sourceLanguage, String targetLanguage) {
        try {
            String apiKey = configManager.getCerebrasApiKey();
            if (apiKey == null || apiKey.equals("YOUR_API_KEY_HERE")) {
                Bukkit.getLogger().warning("Cerebras API key not configured!");
                return null;
            }
            
            // Create the request body
            JsonObject requestBody = new JsonObject();
            requestBody.addProperty("model", configManager.getModel());
            requestBody.addProperty("stream", false);
            requestBody.addProperty("max_tokens", configManager.getMaxTokens());
            requestBody.addProperty("temperature", configManager.getTemperature());
            requestBody.addProperty("top_p", configManager.getTopP());
            
            // Create messages array
            JsonObject systemMessage = new JsonObject();
            systemMessage.addProperty("role", "system");
            
            String systemPrompt = String.format(
                "Translate the following Minecraft in-game chat message from %s to %s.\n– Keep the tone casual and friendly, like players chatting during a game.\n– Use everyday gamer/slang where it fits, not formal or official language.\n– Output only the translated sentence, nothing else. If your not sure what language it is it should anyways write down the translation to my language. If a person inputs a punctuation thing or a letter you dont understand, YOU MUST KEEP IT AS IT IS!",
                sourceLanguage.equals("auto") ? "English" : sourceLanguage,
                targetLanguage
            );
            systemMessage.addProperty("content", systemPrompt);
            
            JsonObject userMessage = new JsonObject();
            userMessage.addProperty("role", "user");
            userMessage.addProperty("content", message);
            
            // Add messages to request body
            requestBody.add("messages", gson.toJsonTree(new JsonObject[]{systemMessage, userMessage}));
            
            RequestBody body = RequestBody.create(
                requestBody.toString(),
                MediaType.get("application/json; charset=utf-8")
            );
            
            Request request = new Request.Builder()
                    .url(configManager.getApiBaseUrl())
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .post(body)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    Bukkit.getLogger().warning("API request failed: " + response.code() + " " + response.message());
                    return null;
                }
                
                String responseBody = response.body().string();
                JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();
                
                if (jsonResponse.has("choices") && jsonResponse.getAsJsonArray("choices").size() > 0) {
                    JsonObject choice = jsonResponse.getAsJsonArray("choices").get(0).getAsJsonObject();
                    if (choice.has("message")) {
                        JsonObject messageObj = choice.getAsJsonObject("message");
                        if (messageObj.has("content")) {
                            return messageObj.get("content").getAsString().trim();
                        }
                    }
                }
                
                Bukkit.getLogger().warning("Unexpected API response format: " + responseBody);
                return null;
            }
            
        } catch (IOException e) {
            Bukkit.getLogger().warning("Failed to call Cerebras API: " + e.getMessage());
            return null;
        }
    }
    
    public void shutdown() {
        if (httpClient != null) {
            httpClient.dispatcher().executorService().shutdown();
            httpClient.connectionPool().evictAll();
        }
    }
}
