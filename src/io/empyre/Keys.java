package io.empyre;

import io.empyre.main.Empyre;
import org.bukkit.NamespacedKey;

public final class Keys {

    private Keys() {
        //no instance
    }
    static {
        itemCustomEnchantsKey = new NamespacedKey(Empyre.getPlugin(), "custom");
        playerOwnedEnchantsKey = new NamespacedKey(Empyre.getPlugin(), "owned");
        noEnchantsKey = new NamespacedKey(Empyre.getPlugin(), "noenchant");
        immortalKey = new NamespacedKey(Empyre.getPlugin(), "immortal");
    }

    public static final NamespacedKey itemCustomEnchantsKey;
    public static final NamespacedKey playerOwnedEnchantsKey;
    public static final NamespacedKey noEnchantsKey;
    public static final NamespacedKey immortalKey;

}
