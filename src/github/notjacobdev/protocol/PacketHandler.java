package github.notjacobdev.protocol;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public abstract class PacketHandler {

    public static List<PacketHandler> cache = new ArrayList<>();
    public static void initAll() {
        cache.forEach(PacketHandler::initHandler);
    }
    {
        Bukkit.getLogger().info(getName() + " handler initialized!");
        cache.add(this);
    }
    public static List<String> mapNames() {
        return cache.stream().map(PacketHandler::getName).collect(Collectors.toList());
    }

    protected List<CommandSender> sendAlerts = new ArrayList<>();
    public abstract String getName();
    public abstract void initHandler();
    public void addAlerts(CommandSender pl) {
        if (!sendAlerts.contains(pl)) {
            sendAlerts.add(pl);
        }
    }
    public void removeAlerts(CommandSender pl) {
        sendAlerts.remove(pl);
    }
    public boolean hasPlayer(CommandSender pl) {
        return sendAlerts.contains(pl);
    }
}
