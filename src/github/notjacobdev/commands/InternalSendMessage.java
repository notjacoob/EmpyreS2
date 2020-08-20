package github.notjacobdev.commands;

import github.notjacobdev.conf.Util;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class InternalSendMessage implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage(Util.cl("&6Nope, still does nothing"));
        return true;
    }
}
