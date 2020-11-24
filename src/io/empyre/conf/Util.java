package io.empyre.conf;

import io.empyre.main.Empyre;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Text;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Villager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Util {
    // working with strings to reduce use of casting
    public static void cset(YamlConfiguration yml, String path, Object set) {
        if (!yml.isSet(path)) {
            yml.set(path, String.valueOf(set));
        }
    }
    public static String cl(String msg) {
        return ChatColor.translateAlternateColorCodes('&', msg);
    }
    public static String boolReverse(String bl) {
        return bl.equals("false") ? "true" : "false";
    }
    private static final ExecutorService thread = Executors.newSingleThreadExecutor();
    public static ExecutorService getThread() {
        return thread;
    }
    public static Location parseLocation(String enc) {
        String[] split = enc.split(";");
        return new Location(Bukkit.getWorld(split[0]), Double.parseDouble(split[1]), Double.parseDouble(split[2]), Double.parseDouble(split[3]), Float.parseFloat(split[4]), Float.parseFloat(split[5]));
    }
    public static String encryptLocation(Location loc) {
        return loc.getWorld().getName() + ";" + loc.getX() + ";" + loc.getY() + ";" + loc.getZ() + ";" + loc.getYaw() + ";" + loc.getPitch();

    }
    public static BaseComponent generateLocationComponent(Location loc) {
        TextComponent t = new TextComponent("^     (x" + loc.getX() + ",y" + loc.getY() + ",z" + loc.getZ() + "," + loc.getWorld().getName() + ")\n");
        t.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text("Click to teleport")));
        t.setColor(net.md_5.bungee.api.ChatColor.AQUA);
        t.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tp " + loc.getX() + " " + loc.getY() + " " + loc.getZ()));
        return t;
    }
    public static void resetCartographers() {
        Util.getThread().execute(() -> {
            Bukkit.getWorlds().forEach(wld -> {
                wld.getEntities().forEach(entity -> {
                    if (entity instanceof Villager) {
                        Villager e = (Villager) entity;
                        if (e.getProfession() == Villager.Profession.CARTOGRAPHER) {
                            Bukkit.getScheduler().runTask(Empyre.getPlugin(), () -> e.setProfession(Villager.Profession.NONE));
                        }
                    }
                });
            });
        });
    }
    public static boolean checkPlugin(String name) {
        return Bukkit.getPluginManager().getPlugin(name) != null;
    }
    public static String formatMs(long ms) {
        int ms2 = (int) ((ms % 1000) / 100);
        int seconds = (int) ((ms / 1000) % 60);
        int minutes = (int) ((ms /(1000*60))%60);
        int hours = (int) ((ms/(1000*60*60))%24);

        String hFormatted = (hours < 10) ? "0" + hours : String.valueOf(hours);
        String mFormatted = (minutes < 10) ? "0" + minutes : String.valueOf(minutes);
        String sFormatted = (seconds < 10) ? "0" + seconds : String.valueOf(seconds);

        return hFormatted + ":" + mFormatted + ":" + sFormatted + "." + ms2;
    }
    public static long getTimeRemaining(long startMs, long diff) {
        return ((startMs - System.currentTimeMillis()) + diff);
    }

}
