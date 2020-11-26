package io.empyre.commands;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import io.empyre.Components;
import io.empyre.conf.Util;
import io.empyre.main.Empyre;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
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
                        Empyre.getPlugin().getAudiences().sender(sender).sendMessage(Component.text((u.isVanished() ? "V" : "Unv") + "anished you").color(NamedTextColor.DARK_GRAY));
                    } else {
                        Empyre.getPlugin().getAudiences().sender(sender).sendMessage(Component.text("Essentials is not installed!").color(NamedTextColor.RED));
                    }
                }
            }
        } else {
            Empyre.getPlugin().getAudiences().sender(sender).sendMessage(Components.NOPERMISSION);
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
