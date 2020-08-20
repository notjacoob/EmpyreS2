package github.notjacobdev.schedule;

import github.notjacobdev.conf.BConfig;
import github.notjacobdev.conf.Util;
import github.notjacobdev.main.Empyre;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

public class AsyncTimedChecker {
    public AsyncTimedChecker() {
        BukkitRunnable runn = new BukkitRunnable() {
            @Override
            public void run() {
                Util.getThread().execute(() -> {
                    if (Empyre.getPluginConfig().get(BConfig.Node.ENABLED).equalsIgnoreCase("true")) {
                        for (Player p : Bukkit.getOnlinePlayers()) {
                            checkPlayer(p);
                        }
                    }
                });
            }
        };
        runn.runTaskTimer(Empyre.getPlugin(), 0L, 20L);
    }
    public static void checkPlayer(Player p) {
        for (ItemStack ii : p.getInventory().getContents()) {
            if (ii != null) {
                if (ii.getType().equals(Material.BARRIER)) {
                    Bukkit.getScheduler().runTask(Empyre.getPlugin(), () -> p.getInventory().remove(ii));
                }
            }
        }
    }
}
