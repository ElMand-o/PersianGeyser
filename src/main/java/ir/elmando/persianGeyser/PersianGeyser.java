package ir.elmando.persianGeyser;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class PersianGeyser extends JavaPlugin {

    ConfigManager config = new ConfigManager(this);
    LastMessageExpansion lastMessageExpansion = null;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            lastMessageExpansion = new LastMessageExpansion();
        }

        lastMessageExpansion.register();
        getCommand("chatreload").setExecutor(new ReloadCommand(config));
        Bukkit.getPluginManager().registerEvents(new ChatListener(config, lastMessageExpansion), this);

        getLogger().info("PersianGeyser is enabled");
    }

    @Override
    public void onDisable() {
        getLogger().info("PersianGeyser is disabled");
    }
}
