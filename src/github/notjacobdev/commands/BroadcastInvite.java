package github.notjacobdev.commands;

import github.notjacobdev.main.Empyre;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class BroadcastInvite implements CommandExecutor {


    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (sender.hasPermission("empyre.broadcastinvite")) {
            Empyre.getPlugin().broadcastInvite();
        }
        return true;
    }
}
