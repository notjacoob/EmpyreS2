package io.empyre.management;

import io.empyre.ItemStackBuilder;
import io.empyre.abs.Gui;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class GuiManager {
    public static final ItemStack GRAY_PANE = new ItemStackBuilder(Material.GRAY_STAINED_GLASS_PANE).name("&8Empyre").addTag(ItemFlag.HIDE_ATTRIBUTES).build();
    private GuiManager() {
        //no instance
    }
    private static final List<Gui> cache = new ArrayList<>();
    private static final Map<Player, Gui> uiTracker = new HashMap<>();
    public static void register(Gui ui) {
        cache.add(ui);
    }
    public static void open(Player pl, Gui ui, Map<Integer, ItemStack> override) {
        if (override != null) {
            ui.open(pl, override);
        } else {
            ui.open(pl);
        }
    }
    public static void open(Player pl, Gui ui) {
        open(pl, ui, null);
    }

}
