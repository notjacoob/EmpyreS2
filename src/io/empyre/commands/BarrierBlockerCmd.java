package io.empyre.commands;

import io.empyre.Components;
import io.empyre.conf.BConfig;
import io.empyre.conf.Util;
import io.empyre.main.Empyre;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.text.TextComponent;
import net.kyori.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static io.empyre.main.Empyre.getPlugin;

import static io.empyre.conf.Util.cl;

public class BarrierBlockerCmd implements CommandExecutor {
    public BarrierBlockerCmd(Empyre plugin) {
        plugin.getCommand("barrierblocker").setExecutor(this);
        plugin.getCommand("barrierblocker").setTabCompleter(new BCCompleter());
        pl = plugin;
    }
    private final Empyre pl;
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (sender.hasPermission("barrierblocker.reload") || sender.hasPermission("barrierblocker.toggle")) {
                sender.sendMessage(cl(((sender instanceof Player) ? "" : "\n") + "&6----------------------------\n" + "&bDeveloped by &6notjacob\n" + "&bVersion: &6" + pl.getDescription().getVersion() + "\n&6----------------------------"));
            } else {
                sender.sendMessage(cl("&cYou don't have permission to execute this command"));
            }
        } else if (args.length == 1 && args[0].equalsIgnoreCase("toggle")) {
            if (sender.hasPermission("barrierblocker.toggle")) {
                Empyre.getPlugin().getAudiences().sender(sender).sendMessage(Component.text("Loading").color(NamedTextColor.GOLD));
                Empyre.getPluginConfig().set(BConfig.Node.ENABLED, Util.boolReverse(Empyre.getPluginConfig().get(BConfig.Node.ENABLED)));
                Bukkit.getScheduler().scheduleSyncDelayedTask(pl, () -> {
                    String t = Empyre.getPluginConfig().get(BConfig.Node.ENABLED);
                    Empyre.getPlugin().getAudiences().sender(sender).sendMessage(Component.text("Plugin " + (t.equals("true") ? "enabled!" : "disabled!")).color(NamedTextColor.GOLD));
                }, 2L);
            } else {
                Empyre.getPlugin().getAudiences().sender(sender).sendMessage(Components.NOPERMISSION);
            }
        } else if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (sender.hasPermission("barrierblocker.reload")) {
                Empyre.getPluginConfig().reload();
                getPlugin().getAudiences().sender(sender).sendMessage(Component.text("Reloaded!").color(NamedTextColor.GOLD));
            } else {
                getPlugin().getAudiences().sender(sender).sendMessage(Components.NOPERMISSION);
            }
        } else {
            if (sender.hasPermission("barrierblocker.reload") || sender.hasPermission("barrierblocker.toggle")) {
                getPlugin().getAudiences().sender(sender).sendMessage(Component.text("/barrierblocker [toggle/reload]").color(NamedTextColor.RED));
            } else {
                getPlugin().getAudiences().sender(sender).sendMessage(Components.NOPERMISSION);
            }
        }
        return true;
    }
    public static final class BCCompleter implements TabCompleter {
        @Override
        public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
            List<String> ls = new ArrayList<>();
            if (args.length == 1) {
                ls.add("toggle");
                ls.add("reload");
                return ls;
            } else {
                return Collections.emptyList();
            }
        }
    }
}
