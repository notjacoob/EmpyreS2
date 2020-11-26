package io.empyre.commands;

import io.empyre.conf.Util;
import io.empyre.main.Empyre;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class InternalSendMessage implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Empyre.getPlugin().getAudiences().sender(sender).sendMessage(Component.text("Nope, still does nothing").color(NamedTextColor.GOLD));
        return true;
    }
}
