package io.empyre;

import io.empyre.conf.Util;
import io.empyre.main.Empyre;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffectType;

import java.util.Arrays;
import java.util.stream.Collectors;

public final class CustomItems {

    private CustomItems() {
        //no instance
    }
    public static final ItemStack CUSTOM_LEGGINGS; //TODO make up a name

    public enum CustomStatusType {
        SHULKER_FLOAT(PotionEffectType.LEVITATION, 35000, "&3Shulker Levitation", 10, Material.SHULKER_BOX),
        DOLPHIN_SPEED(PotionEffectType.DOLPHINS_GRACE, 50000, "&1Dolphin's Grace", 12, Material.TRIDENT),
        CONDUIT(PotionEffectType.CONDUIT_POWER, 50000, "&eConduit Power", 14, Material.CONDUIT),
        MINING_FATIGUE(PotionEffectType.SLOW_DIGGING, 7500, "&cMining Fatigue", 16, Material.WOODEN_PICKAXE);
        public final PotionEffectType EFFECTS;
        public final int price;
        public final String META;
        public final int GUI_SLOT;
        public final Material GUI_MATERIAL;
        CustomStatusType(PotionEffectType def, int money, String meta, int guiSlot, Material guiMaterial) {
            EFFECTS=def;
            this.price = money;
            this.META=meta;
            GUI_SLOT=guiSlot;
            GUI_MATERIAL=guiMaterial;
        }
        public static CustomStatusType bySlot(int slot) {
            switch (slot) {
                case 10:
                    return SHULKER_FLOAT;
                case 12:
                    return DOLPHIN_SPEED;
                case 14:
                    return CONDUIT;
                case 16:
                    return MINING_FATIGUE;
                default:
                    return null;
            }
        }
    }

    public static boolean add(ItemStack stack, CustomStatusType type) {
        ItemMeta meta = stack.getItemMeta();
        String fromContainer = meta.getPersistentDataContainer().get(Keys.itemCustomEnchantsKey, PersistentDataType.STRING);
        if (fromContainer != null) {
            String r = (!fromContainer.equals("") ? fromContainer + "&" : fromContainer) + type.EFFECTS.getName();
            meta.getPersistentDataContainer().set(Keys.itemCustomEnchantsKey, PersistentDataType.STRING, r);
            stack.setItemMeta(meta);
            return true;
        }
        return false;
    }
    public static boolean hasTag(ItemStack stack) {
        try {
            return stack.getItemMeta().getPersistentDataContainer().get(Keys.itemCustomEnchantsKey, PersistentDataType.STRING) != null;
        } catch (NullPointerException ex) {
            return false;
        }
    }
    public static boolean contains(ItemStack stack, CustomStatusType type) {
        try {
            return Arrays.stream(stack.getItemMeta().getPersistentDataContainer().get(Keys.itemCustomEnchantsKey, PersistentDataType.STRING).split("&")).anyMatch(str -> str.equalsIgnoreCase(type.EFFECTS.getName()));
        } catch (NullPointerException ex) {
            return false;
        }
    }
    public static boolean buyEnchant(Player p, CustomStatusType status) {
        Economy eco = Empyre.getPlugin().getEconomy();
        if (eco.getBalance(p) >= 50000) {
            StringBuilder sb = new StringBuilder();
            String r = p.getPersistentDataContainer().get(new NamespacedKey(Empyre.getPlugin(), "owned"), PersistentDataType.STRING);
            if (!r.equals("")) sb.append(r).append("&");
            sb.append(status.EFFECTS.getName());
            p.getPersistentDataContainer().set(Keys.playerOwnedEnchantsKey, PersistentDataType.STRING, sb.toString());
            return true;
        }
        return false;
    }
    public static boolean hasEnchant(Player p, CustomStatusType status) {
        return Arrays.stream(p.getPersistentDataContainer().get(Keys.playerOwnedEnchantsKey, PersistentDataType.STRING).split("&")).anyMatch(s -> s.equals(status.EFFECTS.getName()));
    }
    public static boolean remove(ItemStack stack, CustomStatusType type) {
        try {
            if (contains(stack, type)) {
                StringBuilder sb = new StringBuilder();
                String str = Arrays.stream(stack.getItemMeta().getPersistentDataContainer().get(Keys.itemCustomEnchantsKey, PersistentDataType.STRING).split("&")).filter(ss -> !ss.equals(type.EFFECTS.getName())).map(s -> "&" + s).collect(Collectors.joining());
                System.out.println(str);
                ItemMeta meta = stack.getItemMeta();
                meta.getPersistentDataContainer().set(Keys.itemCustomEnchantsKey, PersistentDataType.STRING, str);
                stack.setItemMeta(meta);
                return true;
            }
            return false;
        } catch (NullPointerException ex) {
            return false;
        }
    }

    static {
        CUSTOM_LEGGINGS = new ItemStack(Material.DIAMOND_LEGGINGS);
        ItemMeta meta = CUSTOM_LEGGINGS.getItemMeta();
        meta.setUnbreakable(true);
        meta.getPersistentDataContainer().set(new NamespacedKey(Empyre.getPlugin(), "noenchant"), PersistentDataType.INTEGER, 1);
        meta.getPersistentDataContainer().set(new NamespacedKey(Empyre.getPlugin(), "custom"), PersistentDataType.STRING, "");
        meta.setDisplayName(Util.cl("&6Custom Pants (still need a name)"));
        CUSTOM_LEGGINGS.setItemMeta(meta);
    }

}
