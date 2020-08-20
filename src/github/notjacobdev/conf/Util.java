package github.notjacobdev.conf;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;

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

}
