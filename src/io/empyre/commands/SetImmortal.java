package io.empyre.commands;

import io.empyre.Keys;
import io.empyre.conf.Util;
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
                                sender.sendMessage(Util.cl("&bEntity " + e.getName() + "'s immortal status set to " + set + "!"));
                            } catch (NullPointerException ex) {
                                sender.sendMessage(Util.cl("&cCannot apply NBT data to that entity"));
                            }
                        } else {
                            sender.sendMessage(Util.cl("&cCannot immortalize a HumanEntity"));
                        }
                    }
                } else {
                    sender.sendMessage(Util.cl("&cYou aren't looking at an entity!"));
                }
            } else {
                sender.sendMessage(Util.cl("&cYou don't have permission"));
            }
        } else {
            sender.sendMessage("This command must be run in game");
        }
        return true;
    }

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        return null;
    }
}
