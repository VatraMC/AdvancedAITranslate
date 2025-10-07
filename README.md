# AdvancedTranslate Plugin

A Minecraft plugin that translates incoming chat messages using the Cerebras AI API. When enabled, you will see all other players' messages translated to your selected language in the format: `(Player Name) : (Translated Message)`, while your own messages are sent normally.

## Features

- **Real-time Translation**: Automatically translates chat messages using Cerebras AI
- **Multiple Languages**: Supports 30+ languages including English, Ukrainian, Russian, Spanish, French, German, and more
- **Auto Language Detection**: Automatically detects the source language of messages
- **Per-Player Settings**: Each player can set their own translation language
- **Admin Controls**: Administrators can manage translation settings for all players
- **Configurable**: Fully configurable API settings and messages

## Installation

1. Download the plugin JAR file
2. Place it in your server's `plugins` folder
3. Start your server to generate the configuration file
4. Edit `plugins/AdvancedTranslate/config.yml` and add your Cerebras API key
5. Restart your server

## Configuration

### API Setup

1. Get your Cerebras API key from [Cerebras AI](https://cerebras.ai)
2. Open `plugins/AdvancedTranslate/config.yml`
3. Replace `YOUR_API_KEY_HERE` with your actual API key:

```yaml
api:
  cerebras-key: "your_actual_api_key_here"
```

### Supported Languages

The plugin supports the following languages:
- english, ukrainian, russian, spanish, french, german
- italian, portuguese, chinese, japanese, korean, arabic
- hindi, dutch, swedish, norwegian, danish, finnish
- polish, czech, hungarian, romanian, bulgarian, croatian
- serbian, slovak, slovenian, estonian, latvian, lithuanian

## Commands

### Player Commands

- `/translate` - Toggle translation on/off
- `/translate <language>` - Set translation language and enable translation

### Admin Commands

- `/translateadmin reload` - Reload the configuration
- `/translateadmin toggle <player>` - Toggle translation for a specific player
- `/translateadmin setlanguage <player> <language>` - Set a player's translation language

## Permissions

- `advancedtranslate.use` - Allows players to use translation features (default: true)
- `advancedtranslate.admin` - Allows admin control over translation (default: op)

## Usage Examples

1. **Enable translation for English:**
   ```
   /translate english
   ```

2. **Enable translation for Ukrainian:**
   ```
   /translate ukrainian
   ```

3. **Toggle translation on/off:**
   ```
   /translate
   ```

4. **Admin: Set a player's language:**
   ```
   /translateadmin setlanguage PlayerName ukrainian
   ```

## How It Works

1. When any player sends a chat message, the plugin intercepts it
2. The original message is sent to all players normally
3. For each player who has translation enabled, the message is sent to the Cerebras AI API for translation
4. The translated message is formatted as `(Player Name) : (Translated Message)` and sent only to that specific player
5. Players without translation enabled see only the original message

## Building from Source

1. Clone this repository
2. Run `mvn clean package`
3. The compiled JAR will be in the `target` folder

## Dependencies

- Spigot/Paper API 1.16.5+
- OkHttp 4.12.0
- Gson 2.10.1

## Troubleshooting

### Translation Not Working

1. Check that your API key is correctly set in the configuration
2. Ensure you have a valid internet connection
3. Check the server console for error messages
4. Verify that the Cerebras API is accessible

### Performance Issues

- The plugin uses asynchronous processing to avoid blocking the main thread
- Translation requests are cached to improve performance
- Consider adjusting the `max-tokens` setting in the configuration for faster responses

## License

This project is licensed under the MIT License.

## Support

For support and bug reports, please create an issue on the GitHub repository.

