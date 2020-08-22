package github.notjacobdev.commands;

import github.notjacobdev.conf.Util;
import github.notjacobdev.main.Empyre;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Villager;
import org.jetbrains.annotations.NotNull;

public class ResetCartographers implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (sender.hasPermission("empyre.killcartographers")) {
            Util.resetCartographers();
        }
        return true;
    }
}
