package io.empyre.abs;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public interface Gui {

    Map<Integer, ItemStack> fillItems();
    void open(Player pl);
    void open(Player pl, Map<Integer, ItemStack> override);

}
