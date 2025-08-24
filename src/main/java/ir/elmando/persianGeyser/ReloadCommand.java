package ir.elmando.persianGeyser;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class ReloadCommand implements CommandExecutor {

    private final ConfigManager config;

    ReloadCommand(ConfigManager config) {
        this.config = config;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (!commandSender.hasPermission("persiangeyser.reload") || !commandSender.isOp()) {
            commandSender.sendMessage("&cYou don't have permission to execute this command.");
            return false;
        }
        config.reload();
        commandSender.sendMessage("&aReloaded PersianGeyser!");
        return true;
    }
}
