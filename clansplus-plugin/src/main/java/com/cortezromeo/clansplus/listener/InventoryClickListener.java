package com.cortezromeo.clansplus.listener;

import com.cortezromeo.clansplus.inventory.MenuClick;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import com.cortezromeo.clansplus.ClansPlus;
import com.cortezromeo.clansplus.inventory.ClanPlusInventoryBase;
import com.cortezromeo.clansplus.inventory.ClanPlusStorageInventoryBase;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.InventoryHolder;

public class InventoryClickListener implements Listener {


    public InventoryClickListener() {
        Bukkit.getPluginManager().registerEvents(this, ClansPlus.plugin);
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        Inventory top = event.getInventory();
        if (top.getHolder() instanceof ClanPlusInventoryBase
                && event.getRawSlots().stream().anyMatch(slot -> slot < top.getSize()))
            event.setCancelled(true);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();

        if (holder instanceof ClanPlusInventoryBase menu) {
            event.setCancelled(true);
            menu.handleMenu(new MenuClick(event.getCurrentItem(), event.getClick()));
        }
        if (holder instanceof ClanPlusStorageInventoryBase) ((ClanPlusStorageInventoryBase) holder).handleMenu(event);
    }

}
