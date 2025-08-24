package ir.elmando.persianGeyser;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class ConfigManager {

    private final JavaPlugin plugin;
    private FileConfiguration config;

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
    }

    /**
     * Reload config.yml from disk (read-only)
     */
    public void reload() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();
    }

    /**
     * Get the chat format for a Vault group
     */
    public String getGroupFormat(String group) {
        return config.getString("groups." + group + ".format",
                "%vault_prefix%%player_name%%vault_suffix%: %message%");
    }
}
