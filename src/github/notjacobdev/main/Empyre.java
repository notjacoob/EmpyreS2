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
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.*;
import net.md_5.bungee.api.chat.hover.content.Text;
import net.milkbowl.vault.chat.Chat;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;

public class Empyre extends JavaPlugin {
    private static Empyre blocker;
    private static BConfig config;
    private Chat chathook;
    private ChatHandler internal;
    private MessageInterceptor chatLogs = new MessageInterceptor();
    private ProtocolManager protocol;
    private BukkitRunnable lateInit = new BukkitRunnable() {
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
        setupComp();
        new BarrierBlockerCmd(this);
        getCommand("nothing").setExecutor(new WhyAmIAddingThis());
        getCommand("isendmessage").setExecutor(new InternalSendMessage());
        getCommand("broadcastinvite").setExecutor(new BroadcastInvite());
        getCommand("resetcartographers").setExecutor(new ResetCartographers());
        getServer().getPluginManager().registerEvents(new BlockListener(), this);
        getServer().getPluginManager().registerEvents(new CareerDisabler(), this);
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
    private final BaseComponent alertsComponent = new TextComponent("[System Alerts] ");
    private final BaseComponent baseDiscordComponent = new TextComponent("We have a discord! Join it at ");
    private final BaseComponent discordComponent = new TextComponent("https://discord.gg/zAMCmC9");
    private void setupComp() {
        alertsComponent.setColor(ChatColor.DARK_GRAY);
        baseDiscordComponent.setColor(ChatColor.GOLD);
        discordComponent.setColor(ChatColor.RED);
        discordComponent.setBold(true);
        discordComponent.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, "https://discord.gg/zAMCmC9"));
        discordComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text("Click here to join our discord!")));
    }
    public ProtocolManager getProtocol() {
        return protocol;
    }
    public void broadcastInvite() {
        Bukkit.spigot().broadcast(alertsComponent, baseDiscordComponent, discordComponent);
    }
    public MessageInterceptor getChatLogsHandler() {
        return chatLogs;
    }
    private final BukkitRunnable discordInviteBroadcast = new BukkitRunnable() {
        @Override
        public void run() {
            broadcastInvite();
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

}
