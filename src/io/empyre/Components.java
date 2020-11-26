package io.empyre;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;

public final class Components {

    private Components() {
        //no instance
    }

    public static final TextComponent NOPERMISSION = Component.text("You don't have permission to do that!").color(NamedTextColor.DARK_RED);
    public static final TextComponent NOCONSOLE = Component.text("This command can only be run ingame!").color(NamedTextColor.DARK_RED);

}
