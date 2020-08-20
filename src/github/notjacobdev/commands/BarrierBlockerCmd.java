package github.notjacobdev.commands;

import github.notjacobdev.conf.BConfig;
import github.notjacobdev.conf.Util;
import github.notjacobdev.main.Empyre;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static github.notjacobdev.conf.Util.cl;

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
                sender.sendMessage(cl(Empyre.getPluginConfig().get(BConfig.Node.PREFIX) + "&6Loading..."));
                Empyre.getPluginConfig().set(BConfig.Node.ENABLED, Util.boolReverse(Empyre.getPluginConfig().get(BConfig.Node.ENABLED)));
                Bukkit.getScheduler().scheduleSyncDelayedTask(pl, () -> {
                    String t = Empyre.getPluginConfig().get(BConfig.Node.ENABLED);
                    sender.sendMessage(cl(Empyre.getPluginConfig().get(BConfig.Node.PREFIX) + "&6Plugin " + (t.equals("true") ? "enabled!" : "disabled!")));
                }, 2L);
            } else {
                sender.sendMessage(cl("&cYou don't have permission to execute this command"));
            }
        } else if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (sender.hasPermission("barrierblocker.reload")) {
                Empyre.getPluginConfig().reload();
                sender.sendMessage(cl(Empyre.getPluginConfig().get(BConfig.Node.PREFIX) + "&6reloaded!"));
            } else {
                sender.sendMessage(cl("&cYou don't have permission to execute this command"));
            }
        } else {
            if (sender.hasPermission("barrierblocker.reload") || sender.hasPermission("barrierblocker.toggle")) {
                sender.sendMessage(cl("&c/barrierblocker [toggle/reload]"));
            } else {
                sender.sendMessage(cl("&cYou don't have permission to execute this command"));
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
