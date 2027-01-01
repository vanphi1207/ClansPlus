package com.cortezromeo.clansplus.inventory;

import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

/** A click on a menu entry, whatever UI (chest, dialog) it came from. */
public final class MenuClick {

    private final ItemStack item;
    private final ClickType click;

    public MenuClick(ItemStack item, ClickType click) {
        this.item = item;
        this.click = click;
    }

    public ItemStack getCurrentItem() {
        return item;
    }

    public ClickType getClick() {
        return click;
    }
}
