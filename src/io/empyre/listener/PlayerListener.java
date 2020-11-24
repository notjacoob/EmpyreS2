package io.empyre.listener;

import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent;
import io.empyre.CustomEnchantsGui;
import io.empyre.CustomItems;
import io.empyre.Keys;
import io.empyre.conf.BConfig;
import io.empyre.conf.Util;
import io.empyre.conf.sequel.Database;
import io.empyre.conf.sequel.DeathLog;
import io.empyre.main.Empyre;
import io.empyre.schedule.AsyncTimedChecker;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.enchantment.PrepareItemEnchantEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.inventory.PrepareSmithingEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Objects;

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
    private final NamespacedKey oeKey = new NamespacedKey(Empyre.getPlugin(), "owned");
    @EventHandler
    public void on(PlayerJoinEvent e) {
        Bukkit.getScheduler().scheduleSyncDelayedTask(Empyre.getPlugin(), () -> {
            if (!e.getPlayer().hasPlayedBefore()) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "warp spawn " + e.getPlayer().getName());
                Bukkit.getLogger().info("Registered " + e.getPlayer().getName() + " as new, warped them");
                e.getPlayer().getPersistentDataContainer().set(oeKey, PersistentDataType.STRING, "");
            }
        }, 20L);
    }
    @EventHandler
    public void on(PlayerDeathEvent e) {
        Database.get().submit(new DeathLog(e.getEntity().getLocation(), e.getDeathMessage(), e.getEntity().getUniqueId(), System.currentTimeMillis(), e.getEntity().getName()));
    }
    @EventHandler
    public void on(PlayerArmorChangeEvent ev) {
        try {
            if (ev.getOldItem().getType() == Material.DIAMOND_LEGGINGS) {
                if (ev.getOldItem().hasItemMeta()) {
                    if (CustomItems.hasTag(ev.getOldItem())) {
                        for (String s : ev.getOldItem().getItemMeta().getPersistentDataContainer().get(Keys.itemCustomEnchantsKey, PersistentDataType.STRING).split("&")) {
                            if (!s.equals("") && ev.getPlayer().hasPotionEffect(PotionEffectType.getByName(s))) {
                                ev.getPlayer().removePotionEffect(PotionEffectType.getByName(s));
                            }
                        }
                    }
                }
            }
            if (ev.getNewItem().getType() == Material.DIAMOND_LEGGINGS) {
                if (ev.getNewItem().hasItemMeta()) {
                    if (CustomItems.hasTag(ev.getNewItem())) {
                        for (String s : ev.getNewItem().getItemMeta().getPersistentDataContainer().get(Keys.itemCustomEnchantsKey, PersistentDataType.STRING).split("&")) {
                            System.out.println(s);
                            if (!s.equals("") && !ev.getPlayer().hasPotionEffect(Objects.requireNonNull(PotionEffectType.getByName(s)))) {
                                ev.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.getByName(s), Integer.MAX_VALUE, 1));
                            }
                        }
                    }
                }            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    @EventHandler
    public void on(PlayerInteractEvent ev) {
        if (ev.getItem() != null && ev.getItem().hasItemMeta()) {
            if (CustomItems.hasTag(ev.getItem())) {
                ev.setCancelled(true);
                CustomEnchantsGui c = CustomEnchantsGui.getFor(ev.getPlayer());
                if (c != null) {
                    c.open(ev.getItem());
                } else {
                    new CustomEnchantsGui(ev.getPlayer()).open(ev.getItem());
                }
            }
        }
    }
    @EventHandler
    public void on(InventoryClickEvent ev) {
        if (ev.getView().getTitle().equals(Util.cl("&eSorcerer's pants"))) {
            ev.setCancelled(true);
            CustomEnchantsGui.getFor((Player) ev.getWhoClicked()).clicked(ev.getSlot(), ev.getCurrentItem(), (Player) ev.getWhoClicked());
        }
    }
    @EventHandler
    public void on(PrepareItemEnchantEvent ev) {
        try {
            if (ev.getItem().hasItemMeta()) {
                ItemMeta m = ev.getItem().getItemMeta();
                int x = m.getPersistentDataContainer().get(new NamespacedKey(Empyre.getPlugin(), "noenchant"), PersistentDataType.INTEGER);
                if (x == 1) {
                    ev.setCancelled(true);
                }
            }
        } catch (NullPointerException ignored) {}
    }
    @EventHandler
    public void on(PrepareAnvilEvent ev) {
        try {
            if (ev.getInventory().getFirstItem().hasItemMeta()) {
                ItemMeta m = ev.getInventory().getContents()[0].getItemMeta();
                int x = m.getPersistentDataContainer().get(new NamespacedKey(Empyre.getPlugin(), "noenchant"), PersistentDataType.INTEGER);
                if (x == 1) {
                    ev.setResult(new ItemStack(Material.AIR));
                }
            }
        } catch (NullPointerException ignored) {}
    }
    @EventHandler
    public void on(PrepareSmithingEvent ev) {
        try {
            if (ev.getInventory().getInputEquipment().hasItemMeta()) {
                ItemMeta m = ev.getInventory().getInputEquipment().getItemMeta();
                int x = m.getPersistentDataContainer().get(new NamespacedKey(Empyre.getPlugin(), "noenchant"), PersistentDataType.INTEGER);
                if (x == 1) {
                    ev.setResult(new ItemStack(Material.AIR));
                }
            }
        } catch (NullPointerException ignored) {}
    }
    @EventHandler(priority = EventPriority.HIGH)
    public void on(EntityDeathEvent ev) {
        try {
            if (ev.getEntity().getPersistentDataContainer().has(Keys.immortalKey, PersistentDataType.SHORT)) {
                if (ev.getEntity().getPersistentDataContainer().get(Keys.immortalKey, PersistentDataType.SHORT) == (short)1) {
                    ev.setCancelled(true);
                    if (ev.getEntity().getKiller() != null) {
                        ev.getEntity().getKiller().sendMessage(Util.cl("&cThat entity is immortal!"));
                    }
                }
            }
        } catch (NullPointerException ignored) {

        }
    }
    @EventHandler(priority = EventPriority.HIGH)
    public void on(EntityDamageEvent ev) {
        try {
            if (ev.getEntity().getPersistentDataContainer().has(Keys.immortalKey, PersistentDataType.SHORT)) {
                if (ev.getEntity().getPersistentDataContainer().get(Keys.immortalKey, PersistentDataType.SHORT) == (short)1) {
                    ev.setCancelled(true);
                    Damageable d = (Damageable) ev.getEntity();
                    d.setHealth(20);
                }
            }
        } catch (NullPointerException ignored) {

        }
    }

}
