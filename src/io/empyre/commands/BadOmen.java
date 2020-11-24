package io.empyre.commands;

import io.empyre.Components;
import io.empyre.conf.Util;
import io.empyre.main.Empyre;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class BadOmen implements CommandExecutor {

    private final Map<Player, Long> tracker = new HashMap<>();
    private static final long MIN15 = 900000L;

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (sender instanceof Player) {
            Player p = (Player) sender;
            if (args.length < 1) {
                if (sender.hasPermission("empyre.badomen")) {
                    if (tracker.get(p) == null || (System.currentTimeMillis() - tracker.get(p)) >= MIN15) {
                        p.addPotionEffect(new PotionEffect(PotionEffectType.BAD_OMEN, 1200, 0));
                        tracker.put(p, System.currentTimeMillis());
                        final TextComponent comp = Component.empty().append(Component.text("Applied effect ").color(NamedTextColor.AQUA))
                                .append(Component.text("Bad Omen").color(NamedTextColor.DARK_GRAY))
                                .append(Component.text(" for 60 seconds!").color(NamedTextColor.AQUA));
                        Empyre.getPlugin().getAudiences().player(p).sendMessage(comp);
                        Bukkit.getScheduler().scheduleSyncDelayedTask(Empyre.getPlugin(), () -> {
                            if (p.isOnline()) {
                                final TextComponent comp2 = Component.empty().append(Component.text("You can now use effect ").color(NamedTextColor.AQUA))
                                        .append(Component.text("Bad Omen").color(NamedTextColor.DARK_GRAY))
                                        .append(Component.text(" again!").color(NamedTextColor.AQUA));
                                Empyre.getPlugin().getAudiences().player(p).sendMessage(comp2);
                            }
                        }, 18000L);
                    } else {
                        final TextComponent component = Component.text("That effect is on cooldown! " + (tracker.get(p) != null ? (Util.formatMs(Util.getTimeRemaining(tracker.get(p), MIN15)) + " remaining.") : "")).color(NamedTextColor.RED);
                        Empyre.getPlugin().getAudiences().player(p).sendMessage(component);
                    }
                }
            } else {
                Empyre.getPlugin().getAudiences().player(p).sendMessage(Components.NOPERMISSION);
            }
        } else {
            sender.sendMessage(Util.cl("&cThat command must be run in game"));
        }
        return true;
    }
}
