package io.empyre.commands;

import io.empyre.Components;
import io.empyre.CustomItems;
import io.empyre.conf.Util;
import io.empyre.main.Empyre;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class GivePants implements TabExecutor {


    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (sender instanceof Player) {
            if (sender.hasPermission("empyre.givepants")) {
                ItemStack stack = CustomItems.CUSTOM_LEGGINGS.clone();
                List<CustomItems.CustomStatusType> types = Arrays.stream(args).map(str -> CustomItems.CustomStatusType.valueOf(str)).collect(Collectors.toList());
                for (CustomItems.CustomStatusType t : types) {
                    CustomItems.add(stack, t);
                }
                boolean a = ((Player) sender).getInventory().addItem(stack).size() > 0;
                if (a) {
                    Empyre.getPlugin().getAudiences().sender(sender).sendMessage(Component.text("Your inventory was full!").color(NamedTextColor.RED));
                }
            } else {
                Empyre.getPlugin().getAudiences().sender(sender).sendMessage(Components.NOPERMISSION);
            }
        } else {
            Empyre.getPlugin().getAudiences().sender(sender).sendMessage(Components.NOCONSOLE);
        }
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length >= 1) {
            return Arrays.stream(CustomItems.CustomStatusType.values()).map(s -> s.name()).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
