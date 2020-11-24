package io.empyre.listener;

import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.VillagerCareerChangeEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;

public class CareerDisabler implements Listener {
    @EventHandler
    public void on(VillagerCareerChangeEvent e) {
        if (e.getProfession() == Villager.Profession.CARTOGRAPHER) {
            e.setCancelled(true);
        }
    }
    @EventHandler
    public void on(PlayerInteractAtEntityEvent e) {
        if (e.getRightClicked() instanceof Villager) {
            if (((Villager) e.getRightClicked()).getProfession() == Villager.Profession.CARTOGRAPHER) e.setCancelled(true);
        }
    }

}
