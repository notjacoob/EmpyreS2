package io.empyre;

import io.empyre.conf.Util;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;

public class CustomEnchantsGui {

    private static final HashMap<Player, CustomEnchantsGui> uiMap = new HashMap<>();
    public static CustomEnchantsGui getFor(Player pl) {
        return uiMap.get(pl);
    }
    private final Player p;
    private final Inventory inv;
    public CustomEnchantsGui(Player p) {
        this.p=p;
        inv = Bukkit.createInventory(null, 27, Util.cl("&eSorcerer's pants"));
        uiMap.put(p, this);
    }
    private ItemStack legs;
    public void open(ItemStack legs) {
        //10 12 14 16
        this.legs = legs;
        for (CustomItems.CustomStatusType type : CustomItems.CustomStatusType.values()) {
            ItemStackBuilder builder = new ItemStackBuilder(type.GUI_MATERIAL).name(Util.cl(type.META)).addLore(Util.cl(CustomItems.hasEnchant(p, type) ? ("&6Add the &c&l" + type.META + "&r&6 enchant to your leggings!") : ("&cYou don't own this enchant! Click to buy"))).addLore(Util.cl("&3Price: " + type.price));
            if (CustomItems.hasEnchant(p, type) && CustomItems.contains(legs, type)) {
                builder.addLore(Util.cl("&aEquipped"));
            } else {
                builder.addLore(Util.cl("&cNot equipped "));
            }
            inv.setItem(type.GUI_SLOT, builder.build());
        }
        p.openInventory(inv);
    }
    public void clicked(int slot, ItemStack stack, Player p) {
        CustomItems.CustomStatusType type = CustomItems.CustomStatusType.bySlot(slot);
        if (type != null && legs != null) {
            boolean has = CustomItems.hasEnchant(p, type);
            if (has) {
                if (CustomItems.contains(legs, type)) {
                    CustomItems.remove(legs, type);
                    ItemMeta meta = stack.getItemMeta();
                    meta.getLore().set(2, Util.cl("&cUnequipped"));
                    stack.setItemMeta(meta);
                } else {
                    CustomItems.add(legs, type);
                    ItemMeta meta = stack.getItemMeta();
                    meta.getLore().set(2, Util.cl("&aEquipped"));
                    stack.setItemMeta(meta);
                }
                inv.setItem(type.GUI_SLOT, stack);
                p.openInventory(inv);
            } else {
                boolean buy = CustomItems.buyEnchant(p, type);
                p.closeInventory();
                if (buy) {
                    p.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(Util.cl("&2Purchased!")));
                } else {
                    p.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(Util.cl("&cYou can't afford that! Price: " + type.price)));
                }
            }
        }
    }

}
