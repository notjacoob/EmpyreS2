package io.empyre.commands;

import io.empyre.Components;
import io.empyre.conf.Util;
import io.empyre.main.Empyre;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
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
                         Empyre.getPlugin().getAudiences().sender(sender).sendMessage(Component.text("Changed " + num.get() + " villagers!").color(NamedTextColor.GOLD));
                     } catch (IllegalArgumentException ex) {
                         Empyre.getPlugin().getAudiences().sender(sender).sendMessage(Component.text("No such profession").color(NamedTextColor.RED));
                     }
                 } else {
                     Empyre.getPlugin().getAudiences().sender(sender).sendMessage(Component.text("Please input a profession").color(NamedTextColor.RED));
                 }
             } else {
                 Empyre.getPlugin().getAudiences().sender(sender).sendMessage(Component.text("This command can only be run ingame").color(NamedTextColor.RED));
             }
         } else {
             Empyre.getPlugin().getAudiences().sender(sender).sendMessage(Components.NOPERMISSION);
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
