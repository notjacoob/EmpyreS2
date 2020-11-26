package io.empyre.commands;

import io.empyre.conf.Util;
import io.empyre.main.Empyre;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Text;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class WhyAmIAddingThis implements CommandExecutor {


    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player) {
            final Component c = Component.text("This command does ").color(NamedTextColor.GRAY).append(Component.text("nothing").color(NamedTextColor.GRAY).decorate(TextDecoration.BOLD));
            Empyre.getPlugin().getAudiences().sender(sender).sendMessage(c);
        } else {
            sender.sendMessage(Util.cl("&6Even in console, this does nothing"));
        }
        return true;
    }
}
