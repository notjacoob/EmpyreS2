package github.notjacobdev.main;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import github.notjacobdev.commands.*;
import github.notjacobdev.conf.BConfig;
import github.notjacobdev.conf.Util;
import github.notjacobdev.conf.sequel.Database;
import github.notjacobdev.listener.*;
import github.notjacobdev.protocol.ChatHandler;
import github.notjacobdev.protocol.PacketHandler;
import github.notjacobdev.schedule.AsyncTimedChecker;
import github.scarsz.discordsrv.DiscordSRV;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.node.Node;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.*;
import net.md_5.bungee.api.chat.hover.content.Text;
import net.milkbowl.vault.chat.Chat;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;
import java.util.Random;

public class Empyre extends JavaPlugin {
    private static Empyre blocker;
    private static BConfig config;
    private Chat chathook;
    private ChatHandler internal;
    private final MessageInterceptor chatLogs = new MessageInterceptor();
    private ProtocolManager protocol;
    private final BukkitRunnable lateInit = new BukkitRunnable() {
        @Override
        public void run() {
            DiscordSRV.getPlugin().getJda().addEventListener(new DiscordCommands());
        }
    };
    @Override
    public void onEnable() {
        blocker = this;
        protocol = ProtocolLibrary.getProtocolManager();
        Util.getThread().execute(() -> {
            File f = new File("plugins/Empyre/");
            if (!f.exists()) {
                Boolean mk = f.mkdir();
            }
            config = new BConfig();
            Database.get();
        });
        PacketHandler.initAll();
        Bukkit.getPluginManager().registerEvents(new PlayerListener(), this);
        new AsyncTimedChecker();
        new BarrierBlockerCmd(this);
        getCommand("nothing").setExecutor(new WhyAmIAddingThis());
        getCommand("isendmessage").setExecutor(new InternalSendMessage());
        getCommand("resetcartographers").setExecutor(new ResetCartographers());
        getCommand("changenear").setExecutor(new ChangeNear());
        getCommand("changenear").setTabCompleter(new ChangeNear.Tab());
        getServer().getPluginManager().registerEvents(new BlockListener(), this);
        getServer().getPluginManager().registerEvents(new CareerDisabler(), this);
        getServer().getPluginManager().registerEvents(new EntityListener(), this);
        if (Bukkit.getPluginManager().getPlugin("Spartan") != null && Bukkit.getPluginManager().getPlugin("DiscordSRV") != null) {
            getServer().getPluginManager().registerEvents(new ExternalAPIListener(), this);
        }
        discordInviteBroadcast.runTaskTimer(this, 0L, 6000L);
        if (checkChat()) {
            lateInit.runTaskLaterAsynchronously(this, 200L);
        }
        checkVillagers.runTaskTimer(Empyre.getPlugin(), 3600L, 3600L);
    }
    public Chat getChathook() {
        return chathook;
    }
    public ChatHandler getInternalChatHook() { return internal; }
    public static Empyre getPlugin() {
        return blocker;
    }
    public static BConfig getPluginConfig() {
        return config;
    }

    public enum Alerts {
        HaveDiscord(false, "&6We have a discord! Join it at &b&lhttps://discord.gg/zAMCmC9"),
        LinkRewards(false, "&9You can get $5000 ingame money for linking! Just do &b&l/discord link &r&9and dm our bot the code it gives you."),
        BugSuggestion(true, "&cBug reports and suggestions can be reported by running &b&l=open &r&cin our discord!"),
        Report(true, "&aYou can report someone by doing &b&l?modhelp (reason) &r&ain our discord!");
        final boolean canBeLinked;
        final String message;
        Alerts(boolean canBeLinked, String text) {
            this.canBeLinked=canBeLinked; this.message = text;
        }
    }

    public ProtocolManager getProtocol() {
        return protocol;
    }
    public MessageInterceptor getChatLogsHandler() {
        return chatLogs;
    }
    private final BukkitRunnable discordInviteBroadcast = new BukkitRunnable() {
        @Override
        public void run() {
            Random r = new Random();
            Alerts a = Alerts.values()[r.nextInt(4)];
            Bukkit.getOnlinePlayers().forEach(p -> {
                if (a.canBeLinked) {
                    p.sendMessage(Util.cl("&8[System Alerts] " + a.message));
                } else if (DiscordSRV.getPlugin().getAccountLinkManager().getDiscordId(p.getUniqueId()) == null) {
                    p.sendMessage(Util.cl("&8[System Alerts] " + a.message));
                }
            });
        }
    };
    private boolean checkChat() {
        if (Bukkit.getPluginManager().getPlugin("Vault") != null) {
            RegisteredServiceProvider<Chat> provider = getServer().getServicesManager().getRegistration(Chat.class);
            if (provider != null) {
                chathook = provider.getProvider();
                return true;
            }
        }
        return false;
    }
    private final BukkitRunnable checkVillagers = new BukkitRunnable() {
        @Override
        public void run() {
            Util.resetCartographers();
        }
    };
    public void onDisable() {
        if (Util.checkPlugin("LuckPerms")) {
            RegisteredServiceProvider<LuckPerms> lp = Bukkit.getServicesManager().getRegistration(LuckPerms.class);
            if (lp != null) {
                DiscordCommands.silent.forEach(user -> {
                    if (user.getNodes().contains(Node.builder("essentials.silentjoin").value(true).build())) {
                        user.data().add(Node.builder("essentials.silentjoin").value(false).build());
                    }
                    if (user.getNodes().contains(Node.builder("essentials.silentleave").value(true).build())) {
                        user.data().add(Node.builder("essentials.silentleave").value(false).build());
                    }
                    lp.getProvider().getUserManager().saveUser(user);
                });
            }
        }
    }
}
