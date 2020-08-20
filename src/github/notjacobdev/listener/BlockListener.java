package github.notjacobdev.listener;

import github.notjacobdev.main.Empyre;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;

public class BlockListener implements Listener {

    @EventHandler
    public void on(BlockPlaceEvent e) {
        if (e.getBlockPlaced().getType() == Material.LAVA || e.getBlockPlaced().getType() == Material.WATER) {
            Empyre.getPlugin().getLogger().info("[PROTECTION] " + e.getPlayer().getName() + "(uuid " + e.getPlayer().getUniqueId().toString() + ") placed " + e.getBlockPlaced().getType().toString() + " at " + e.getPlayer().getLocation().toString());
        }
    }

}
