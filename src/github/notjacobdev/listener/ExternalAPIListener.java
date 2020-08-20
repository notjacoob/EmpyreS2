package github.notjacobdev.listener;


import github.notjacobdev.main.Empyre;
import github.scarsz.discordsrv.DiscordSRV;
import github.scarsz.discordsrv.api.Subscribe;
import github.scarsz.discordsrv.api.events.AccountLinkedEvent;
import github.scarsz.discordsrv.api.events.AccountUnlinkedEvent;
import github.scarsz.discordsrv.dependencies.jda.api.EmbedBuilder;
import github.scarsz.discordsrv.dependencies.jda.api.entities.TextChannel;
import me.vagdedes.spartan.api.PlayerViolationEvent;
import me.vagdedes.spartan.system.Enums;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.stream.Collectors;

public class ExternalAPIListener implements Listener {
    private Map<Player, Long> lastPost = new HashMap<>();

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

    private List<ViolationMessageData> data = new ArrayList<>();

    @Subscribe
    public void accountsLinked(AccountLinkedEvent event) {
        if (checkPlugin("DiscordSRV")) {
            TextChannel ch = DiscordSRV.getPlugin().getDestinationTextChannelForGameChannelName("logs");
            if (ch != null) {
                ch.sendMessage(event.getPlayer().getName() + "Linked discord (discord uid " + event.getUser().getId() + ", tag " + event.getUser().getAsTag() + ")").queue();
            }
        }
    }

    @Subscribe
    public void accountsUnlinked(AccountUnlinkedEvent event) {
        if (checkPlugin("DiscordSRV")) {
            TextChannel ch = DiscordSRV.getPlugin().getDestinationTextChannelForGameChannelName("logs");
            if (ch != null) {
                ch.sendMessage(event.getPlayer().getName() + "Linked discord (discord uid " + event.getDiscordUser().getId() + ", tag " + event.getDiscordUser().getAsTag() + ")").queue();
            }
        }
    }
    private final Map<Player, Enums.HackType> sentFor = new HashMap<>();
    @EventHandler
    public void on(PlayerViolationEvent event) {
        if (checkPlugin("Spartan") && checkPlugin("DiscordSRV")) {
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
                    if (event.getViolation() > 20) {
                        if (sentFor.get(event.getPlayer()) != event.getHackType() || sentFor.get(event.getPlayer()) == null) {
                            ch.sendMessage("<@735572701288333433>").queue();
                            sentFor.replace(event.getPlayer(), event.getHackType());
                        }
                    }
                }
            }
        }
    }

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

    private boolean checkPlugin(String name) {
        return Bukkit.getPluginManager().getPlugin(name) != null;
    }

    {
        runnable.runTaskTimer(Empyre.getPlugin(), 5L, 5L);
    }

}
