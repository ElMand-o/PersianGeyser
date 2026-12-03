
package ir.elmando.persianGeyser;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.geysermc.geyser.api.GeyserApi;

public class ChatListener implements Listener {

    private final ConfigManager config;
    private final LastMessageExpansion lastMessageExpansion;

    public ChatListener(ConfigManager config, LastMessageExpansion lastMessageExpansion) {
        this.config = config;
        this.lastMessageExpansion = lastMessageExpansion;
    }

    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player sender = event.getPlayer();
        String message = event.getMessage();

        event.setCancelled(true);

        String format = config.getGroupFormat(PlaceholderAPI.setPlaceholders(sender, "%vault_group%"))
                .replace("{prefix}", "%vault_prefix%")
                .replace("{suffix}", "%vault_suffix%")
                .replace("{username}", "%player_name%")
                .replace("{message}", "%message%");

        String parsedFormat = PlaceholderAPI.setPlaceholders(sender, format)
                .replace("%vault_prefix%", "")
                .replace("%vault_suffix%", "")
                .replaceAll("&", "§");

        String reversed_message = TextUtils.makeRTL(message);

        for (Player target : Bukkit.getOnlinePlayers()) {
            String finalMessage;

            if (isBedrockPlayer(target)) {
                finalMessage = parsedFormat.replace("%message%", reversed_message);
            } else {
                finalMessage = parsedFormat.replace("%message%", message);
            }

            target.sendMessage(finalMessage);
        }

        if (lastMessageExpansion != null) {
            lastMessageExpansion.setLastMessage(sender, message, reversed_message);
        }
    }

    private boolean isBedrockPlayer(Player player) {
        GeyserApi api = GeyserApi.api();
        return api != null && api.isBedrockPlayer(player.getUniqueId());
    }
}
