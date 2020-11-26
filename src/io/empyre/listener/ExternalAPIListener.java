package io.empyre.listener;


import github.scarsz.discordsrv.DiscordSRV;
import github.scarsz.discordsrv.api.Subscribe;
import github.scarsz.discordsrv.api.events.AccountLinkedEvent;
import github.scarsz.discordsrv.api.events.AccountUnlinkedEvent;
import github.scarsz.discordsrv.dependencies.jda.api.EmbedBuilder;
import github.scarsz.discordsrv.dependencies.jda.api.entities.TextChannel;
import io.empyre.conf.Util;
import io.empyre.main.Empyre;
import me.vagdedes.spartan.api.PlayerViolationEvent;
import net.sacredlabyrinth.phaed.simpleclans.ClanPlayer;
import net.sacredlabyrinth.phaed.simpleclans.events.ChatEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExternalAPIListener implements Listener {
    private final Map<Player, Long> lastPost = new HashMap<>();
    static class ViolationMessageData {
        PlayerViolationEvent event;
        final Long reportedAt;
        final Long messageId;

        public ViolationMessageData(PlayerViolationEvent event, Long repAt, Long msgId) {
            this.event = event;
            reportedAt = repAt;
            messageId = msgId;
        }
    }



    private final List<ViolationMessageData> data = new ArrayList<>();

    @Subscribe
    public void accountsLinked(AccountLinkedEvent event) {
        if (Util.checkPlugin("DiscordSRV")) {
            TextChannel ch = DiscordSRV.getPlugin().getDestinationTextChannelForGameChannelName("logs");
            if (ch != null) {
                ch.sendMessage(event.getPlayer().getName() + "Linked discord (discord uid " + event.getUser().getId() + ", tag " + event.getUser().getAsTag() + ")").queue();
            }
        }
    }

    @Subscribe
    public void accountsUnlinked(AccountUnlinkedEvent event) {
        if (Util.checkPlugin("DiscordSRV")) {
            TextChannel ch = DiscordSRV.getPlugin().getDestinationTextChannelForGameChannelName("logs");
            if (ch != null) {
                ch.sendMessage(event.getPlayer().getName() + "Linked discord (discord uid " + event.getDiscordUser().getId() + ", tag " + event.getDiscordUser().getAsTag() + ")").queue();
            }
        }
    }
    @EventHandler
    public void on(ChatEvent ev) {
        if (Util.checkPlugin("DiscordSRV")) {
            TextChannel ch = DiscordSRV.getPlugin().getDestinationTextChannelForGameChannelName("global");
            if (ch != null) {
                ClanPlayer name = ev.getSender();
                ch.sendMessage("**Clan Chat: **[" + ev.getSender().getClan().getTag() + "] <" + ev.getSender().getCleanName() + "> " + ev.getMessage()).queue();
            }
        }
    }
    //@EventHandler
    //public void on(ChatEvent ev) {
     //   ConsoleClanChatEvent event = new ConsoleClanChatEvent(ev.getSender(), ev.getReceivers(), ev.getMessage());
     //   ev.callEvent();
    //}
    @EventHandler
    public void on(PlayerViolationEvent event) {
        if (Util.checkPlugin("Spartan") && Util.checkPlugin("DiscordSRV")) {
            if (event.getViolation() >= 5) {
                TextChannel ch = DiscordSRV.getPlugin().getDestinationTextChannelForGameChannelName("anticheat-logs");
                if (ch != null) {
                    Long last = lastPost.get(event.getPlayer());
                    if (last != null) {
                        if ((System.currentTimeMillis() - last) >= 2000) {
                            ch.sendMessage(new EmbedBuilder().setTitle("Check failed").addField("Player", event.getPlayer().getName(), false).addField("HackType", event.getHackType().name(), false).addField("Violation Level", "VL:" + event.getViolation(), false).setFooter(event.getMessage()).build()).queue();
                            lastPost.replace(event.getPlayer(), System.currentTimeMillis());
                        }
                    } else {
                        ch.sendMessage(new EmbedBuilder().setTitle("Check failed").addField("Player", event.getPlayer().getName(), false).addField("HackType", event.getHackType().name(), false).addField("Violation Level", "VL:" + event.getViolation(), false).setFooter(event.getMessage()).build()).queue();
                        lastPost.put(event.getPlayer(), System.currentTimeMillis());
                    }
                }
            }
        }
    }
    //@EventHandler
    //public void on(AsyncStaffChatEvent ev) {
    //    if (Util.checkPlugin("DiscordSRV")) {
    //        TextChannel ch = DiscordSRV.getPlugin().getDestinationTextChannelForGameChannelName("global");
    //        if (ch != null) {
    //            ch.sendMessage("[**Staff Chat**] " + ev.getSender().getName() + " » " + ev.getMessage()).queue();
    //        }
    //    }
    //}
    /*@EventHandler(ignoreCancelled = true)
    public void on(AsyncPlayerChatEvent ev) {
        if (spartanConfig != null) {
            String prefix = spartanConfig.getString("Chat.staff_chat_character");
            if (prefix != null) {
                if (ev.getMessage().startsWith(prefix) && ev.getPlayer().hasPermission("spartan.staff_chat")) {
                    AsyncStaffChatEvent ev2 = new AsyncStaffChatEvent(ev.getPlayer(), ev.getMessage());
                    ev2.callEvent();
                }
            }
        }
    }*/

    BukkitRunnable runnable = new BukkitRunnable() {
        @Override
        public void run() {
            data.forEach(dataV -> {
                if ((System.currentTimeMillis() - dataV.reportedAt) >= 30000) {
                    data.remove(dataV);
                }
            });
        }
    };

    {
        runnable.runTaskTimer(Empyre.getPlugin(), 5L, 5L);
    }

}
