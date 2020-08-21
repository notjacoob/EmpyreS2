package github.notjacobdev.listener;

import github.notjacobdev.conf.BConfig;
import github.notjacobdev.conf.Util;
import github.notjacobdev.conf.sequel.Database;
import github.notjacobdev.conf.sequel.DeathLog;
import github.notjacobdev.main.Empyre;
import github.notjacobdev.schedule.AsyncTimedChecker;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerListener implements Listener {
    @EventHandler
    public void on(BlockPlaceEvent e) {
        Util.getThread().submit(() -> {
            if (Empyre.getPluginConfig().get(BConfig.Node.ENABLED).equalsIgnoreCase("true")) {
                if (e.getBlock().getType().equals(Material.BARRIER)) {
                    Bukkit.getScheduler().runTask(Empyre.getPlugin(), () -> e.setCancelled(true));
                    AsyncTimedChecker.checkPlayer(e.getPlayer());
                }
            }
        });
    }
    @EventHandler
    public void on(PlayerJoinEvent e) {
        Bukkit.getScheduler().scheduleSyncDelayedTask(Empyre.getPlugin(), () -> {
            if (!e.getPlayer().hasPlayedBefore()) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "warp spawn " + e.getPlayer().getName());
                Bukkit.getLogger().info("Registered " + e.getPlayer().getName() + " as new, warped them");
            }
        }, 20L);
    }
    @EventHandler
    public void on(PlayerDeathEvent e) {
        Database.get().submit(new DeathLog(e.getEntity().getLocation(), e.getDeathMessage(), e.getEntity().getUniqueId(), System.currentTimeMillis(), e.getEntity().getName()));
    }

}
