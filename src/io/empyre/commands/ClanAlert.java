package io.empyre.commands;

import io.empyre.main.Empyre;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.sacredlabyrinth.phaed.simpleclans.Clan;
import net.sacredlabyrinth.phaed.simpleclans.ClanPlayer;
import net.sacredlabyrinth.phaed.simpleclans.SimpleClans;
import net.sacredlabyrinth.phaed.simpleclans.events.ChatEvent;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class ClanAlert implements TabExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player)) return false;
        if (sender.hasPermission("empyre.clanalert")) {
            if (args.length > 1){
                String clanName = args[0];
                String message = IntStream.range(1, args.length).boxed().map(i -> args[i]).collect(Collectors.joining(" "));
                SimpleClans smp = SimpleClans.getInstance();
                if (smp.getClanManager().isClan(clanName)) {
                    Clan clan = smp.getClanManager().getClan(clanName);
                    TextComponent t = Component.text("[" + clan.getTag() + "] ").color(NamedTextColor.AQUA)
                            .append(Component.text("STAFF CLAN ALERT : ").color(NamedTextColor.DARK_RED).decorate(TextDecoration.BOLD))
                            .append(Component.text(message).decoration(TextDecoration.BOLD, false).color(NamedTextColor.AQUA));
                    Bukkit.getOnlinePlayers().forEach(p -> {
                        ClanPlayer pl = smp.getClanManager().getClanPlayer(p);
                        if (pl != null) {
                            Clan pclan = smp.getClanManager().getClanPlayer(p).getClan();
                            if (pclan != null && pclan.equals(clan)) {
                                Empyre.getPlugin().getAudiences().player(p).sendMessage(t);
                            }
                        } else if (p.hasPermission("simpleclans.admin.all-seeing-eye")) {
                            Empyre.getPlugin().getAudiences().player(p).sendMessage(t.color(NamedTextColor.DARK_GRAY));
                        }
                    });
                    ChatEvent event = new ChatEvent("[STAFF ALERTS] " + message, smp.getClanManager().getClanPlayer((Player) sender), clan.getOnlineMembers(), ChatEvent.Type.CLAN);
                    event.callEvent();
                }
            }
        }
        return true;
    }

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return SimpleClans.getInstance().getClanManager().getClans().stream().map(Clan::getTag).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
