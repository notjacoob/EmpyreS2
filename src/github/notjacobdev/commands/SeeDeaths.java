package github.notjacobdev.commands;

import github.notjacobdev.conf.Util;
import github.notjacobdev.conf.sequel.DeathLog;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.ocpsoft.prettytime.PrettyTime;

import java.util.*;

public class SeeDeaths implements CommandExecutor {
    private static final Map<CommandSender, InstancePages> instancePagesList = new HashMap<>();
    private static final PrettyTime time = new PrettyTime();
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (sender.hasPermission("empyre.deathlogs")) {
            if (args.length > 0) {
                if (args.length == 1) {
                    if (instancePagesList.containsKey(sender)) {
                        int pageNum = Integer.parseInt(args[0]);
                        if (pageNum > 0 && pageNum <= instancePagesList.get(sender).getPageCount()) {
                            List<DeathLog> d = instancePagesList.get(sender).getPage(pageNum);
                            List<BaseComponent> cc = new ArrayList<>();
                            cc.add(new ComponentBuilder("----------------- Lookup Results -----------------").color(ChatColor.AQUA).getComponent(0));
                            d.forEach(dl -> {
                                ComponentBuilder c = new ComponentBuilder();
                                c.append(time.format(new Date(dl.when)) + " - ").append(dl.message);
                                c.getComponent(0).setColor(ChatColor.DARK_GRAY);
                                c.getComponent(1).setColor(ChatColor.AQUA);
                                c.append("\n");
                                c.append(Util.generateLocationComponent(dl.where));
                                c.getComponent(3).setColor(ChatColor.GRAY);
                            });
                            TextComponent aa = new TextComponent();
                            cc.forEach(aa::addExtra);
                            sender.spigot().sendMessage(aa);
                        } else {
                            sender.sendMessage(Util.cl("&cInvalid page! Valid: 1 - " + instancePagesList.get(sender).getPageCount()));
                        }
                    } else {
                        sender.sendMessage(Util.cl("&cThere are no pages to shift"));
                    }
                } else if (args.length == 2) {

                }
            } else {

            }
        }
        return true;
    }

    private static class InstancePages {
        private final List<List<DeathLog>> paged = new ArrayList<>();
        public InstancePages(List<DeathLog> raw) {
            int len = (int) Math.ceil(raw.size() > 5 ? raw.size() : 1);
            for (int i = 0; i < len; i++) {
                paged.set(i, new ArrayList<>());
            }
            int done = 0;
            int page = 0;
            for (DeathLog dl : raw) {
                paged.get(page).set(done, dl);
                if (done == 5) {
                    done = 0;
                    page++;
                } else {
                    done++;
                }
            }
        }
        public int getPageCount() {
            return paged.size();
        }
        public int getTotalLength() {
            return paged.stream().mapToInt(List::size).sum();
        }
        public List<DeathLog> getPage(int index) {
            return paged.get(index);
        }
    }

}
