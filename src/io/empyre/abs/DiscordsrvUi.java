package io.empyre.abs;

import io.empyre.management.GuiManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class DiscordsrvUi implements Gui {
    Map<Integer, ItemStack> ss = new HashMap<>();

    private void fill() {
        for (int i = 0; i < 8; i++) {
            ss.put(i, GuiManager.GRAY_PANE);
        }
        ss.put(9, GuiManager.GRAY_PANE);
        ss.put(17, GuiManager.GRAY_PANE);
        for (int i = 18; i < 27; i++) {
            ss.put(i, GuiManager.GRAY_PANE);
        }
    }

    @Override
    public Map<Integer, ItemStack> fillItems() {
        return ss;
    }

    @Override
    public void open(Player pl) {
        pl.openInventory(Bukkit.createInventory(null, 27));
    }

    @Override
    public void open(Player pl, Map<Integer, ItemStack> override) {

    }
}
