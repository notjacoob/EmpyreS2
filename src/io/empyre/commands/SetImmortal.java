package io.empyre.commands;

import io.empyre.Components;
import io.empyre.Keys;
import io.empyre.conf.Util;
import io.empyre.main.Empyre;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SetImmortal implements TabExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (sender instanceof Player) {
            if (sender.hasPermission("empyre.immortal")) {
                if (((LivingEntity) sender).getTargetEntity(5) != null) {
                    if (args.length > 0) {
                        boolean set = Boolean.parseBoolean(args[0]);
                        Entity e = ((Player) sender).getTargetEntity(5);
                        if (!(e instanceof HumanEntity)) {
                            try {
                                e.getPersistentDataContainer().set(Keys.immortalKey, PersistentDataType.SHORT, set ? (short) 1 : (short) 0);
                                Empyre.getPlugin().getAudiences().sender(sender).sendMessage(Component.text("Entity " + e.getName() + "'s immortal status set to " + set + "!").color(NamedTextColor.AQUA));
                            } catch (NullPointerException ex) {
                                Empyre.getPlugin().getAudiences().sender(sender).sendMessage(Component.text("Cannot apply NBT data to that entity").color(NamedTextColor.RED));
                            }
                        } else {
                            Empyre.getPlugin().getAudiences().sender(sender).sendMessage(Component.text("You can't immortalize a human!").color(NamedTextColor.RED));
                        }
                    }
                } else {
                    Empyre.getPlugin().getAudiences().sender(sender).sendMessage(Component.text("You aren't looking at an entity!").color(NamedTextColor.RED));
                }
            } else {
                Empyre.getPlugin().getAudiences().sender(sender).sendMessage(Components.NOPERMISSION);
            }
        } else {
            Empyre.getPlugin().getAudiences().sender(sender).sendMessage(Components.NOCONSOLE);
        }
        return true;
    }

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        return null;
    }
}
