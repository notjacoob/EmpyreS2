package github.notjacobdev.listener;

import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.VillagerCareerChangeEvent;

public class CareerDisabler implements Listener {

    @EventHandler
    public void on(VillagerCareerChangeEvent e) {
        if (e.getProfession() == Villager.Profession.CARTOGRAPHER) {
            e.setCancelled(true);
        }
    }

}
