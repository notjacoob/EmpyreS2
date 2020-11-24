package io.empyre.commands;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import io.empyre.conf.Util;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Fake implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (sender instanceof Player && sender.hasPermission("empyre.fakejoin") && args.length > 0) {
            Bukkit.broadcastMessage(Util.cl("&e" + sender.getName() + " " + (args[0].equalsIgnoreCase("join") ? "joined" : "left") + " the game"));
            if (args.length > 1) {
                if (args[1].equals("-v")) {
                    if (Bukkit.getPluginManager().getPlugin("Essentials") != null) {
                        Essentials ess = Essentials.getPlugin(Essentials.class);
                        User u = ess.getUser(((Player) sender).getUniqueId());
                        u.setVanished(!u.isVanished());
                        sender.sendMessage(Util.cl("&8" + (u.isVanished() ? "v" : "unv") + "anished you."));
                    } else {
                        sender.sendMessage(Util.cl("&cEssentials is not installed"));
                    }
                }
            }
        } else {
            sender.sendMessage(Util.cl("&cYou can't do that"));
        }
        return true;
    }
    public static final class Tab implements TabCompleter {
        @Override
        public @NotNull List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
            if (args.length == 1) {
                return Arrays.asList("join", "leave");
            } else if (args.length == 2) {
                return Collections.singletonList("-v");
            } else {
                return Collections.emptyList();
            }
        }
    }
}
