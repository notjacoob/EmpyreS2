package github.notjacobdev.commands;

import github.notjacobdev.conf.Util;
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
            BaseComponent comp = new TextComponent("This command does ");
            BaseComponent comp2 = new TextComponent("nothing");
            comp.setColor(ChatColor.GRAY);
            comp2.setColor(ChatColor.GRAY);
            comp2.setBold(true);
            comp2.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/isendmessage"));
            comp2.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text("Click me to do nothing")));
            sender.spigot().sendMessage(comp, comp2);
        } else {
            sender.sendMessage(Util.cl("&6Even in console, this does nothing"));
        }
        return true;
    }
}
