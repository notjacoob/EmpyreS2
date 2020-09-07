package github.notjacobdev.commands;

import github.notjacobdev.conf.Util;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class ChangeNear implements CommandExecutor {


    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
         if (sender.hasPermission("empyre.test")) {
             if (sender instanceof Player) {
                 if (args.length > 0) {
                     try {
                         Villager.Profession pr = Villager.Profession.valueOf(args[0]);
                         AtomicInteger num = new AtomicInteger();
                         ((Player) sender).getNearbyEntities(10, 10, 10).forEach(entity -> {
                             if (entity instanceof Villager) {
                                 ((Villager) entity).setProfession(pr);
                                 num.getAndIncrement();
                             }
                         });
                         sender.sendMessage(Util.cl("&6Changed " + num.get() + " villagers"));
                     } catch (IllegalArgumentException ex) {
                         sender.sendMessage(Util.cl("&cNo such profession"));
                     }
                 } else {
                     sender.sendMessage(Util.cl("&cPlease input a profession"));
                 }
             } else {
                 sender.sendMessage(Util.cl("&cThis command can only be run ingame"));
             }
         } else {
             sender.sendMessage(Util.cl("&cYou don't have permission to do that"));
         }
         return true;
    }
    public static class Tab implements TabCompleter {
        @Override
        public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
            if (args.length == 1) {
                return Arrays.stream(Villager.Profession.values()).map(Enum::name).collect(Collectors.toList());
            } else {
                return Collections.emptyList();
            }
        }
    }
}
