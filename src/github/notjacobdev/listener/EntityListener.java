package github.notjacobdev.listener;

import org.bukkit.entity.Dolphin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;

public class EntityListener implements Listener {

    @EventHandler
    public void on(PlayerInteractEntityEvent ev) {
        if (ev.getRightClicked() instanceof Dolphin) {
            ev.setCancelled(true);
        }
    }

}
