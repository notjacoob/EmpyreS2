package io.empyre;

import io.empyre.conf.Util;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.material.MaterialData;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ItemStackBuilder {
    private final ItemStack stack;
    private final List<String> lore = new ArrayList<>();
    private final ItemMeta meta;
    public ItemStackBuilder(Material material) {
        stack = new ItemStack(material);
        meta = stack.getItemMeta();
    }
    public ItemStackBuilder name(String name) {
        meta.setDisplayName(Util.cl(name));
        return this;
    }
    public ItemStackBuilder addLore(String lore) {
        this.lore.add(lore);
        return this;
    }
    public ItemStackBuilder setLore(String... lore) {
        this.lore.clear();
        this.lore.addAll(Arrays.asList(lore));
        return this;
    }
    public ItemStackBuilder addTag(ItemFlag flag) {
        meta.addItemFlags(flag);
        return this;
    }
    public ItemStackBuilder addEnchant(Enchantment ench, int level, boolean a) {
        meta.addEnchant(ench, level, a);
        return this;
    }
    public ItemStackBuilder unbreakable() {
        meta.setUnbreakable(true);
        return this;
    }
    public ItemStackBuilder setData(MaterialData data) {
        stack.setData(data);
        return this;
    }
    public ItemStack build() {
        meta.setLore(lore);
        stack.setItemMeta(meta);
        return stack;
    }

}
