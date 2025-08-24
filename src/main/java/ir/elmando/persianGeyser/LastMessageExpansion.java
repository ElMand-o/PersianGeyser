package ir.elmando.persianGeyser;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.geysermc.floodgate.api.FloodgateApi;

import java.util.concurrent.ConcurrentHashMap;

public class LastMessageExpansion extends PlaceholderExpansion {

    public record MessagePair(String normal, String reversed) {}
    private final ConcurrentHashMap<Player, MessagePair> lastMessages = new ConcurrentHashMap<>();

    public void setLastMessage(Player player, String normal, String reversed) {
        lastMessages.put(player, new MessagePair(normal, reversed));
    }

    @Override
    public boolean canRegister() {
        return true;
    }

    @Override
    public String getIdentifier() {
        return "last";
    }

    @Override
    public String getAuthor() {
        return "ElMando";
    }

    @Override
    public String getVersion() {
        return "1.0.0";
    }

    @Override
    public String onPlaceholderRequest(Player viewer, String identifier) {
        if (!identifier.equalsIgnoreCase("message")) return null;

        // viewer sees either normal or reversed
        MessagePair pair = lastMessages.get(viewer);
        if (pair == null) return "";

        return isBedrockPlayer(viewer) ? pair.reversed() : pair.normal();
    }

    private boolean isBedrockPlayer(Player player) {
        return FloodgateApi.getInstance().isFloodgatePlayer(player.getUniqueId());
    }
}
