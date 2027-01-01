package com.cortezromeo.clansplus.inventory;

import com.cortezromeo.clansplus.ClansPlus;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

/** Decides who gets a dialog. Must not reference dialog classes: they do not exist before 1.21.7. */
public final class DialogSupport {

    private static final boolean AVAILABLE = classExists("io.papermc.paper.dialog.Dialog");

    private DialogSupport() {
    }

    public static boolean shouldUseDialog(Player player, String menuKey) {
        return isEnabled(player, "ui.dialog.menus." + menuKey);
    }

    public static boolean shouldUseTextInput(Player player) {
        return isEnabled(player, "ui.dialog.text-input");
    }

    private static boolean isEnabled(Player player, String path) {
        var config = ClansPlus.plugin.getConfig();
        return AVAILABLE
                && config.getBoolean("ui.dialog.enabled")
                && config.getBoolean(path)
                && !isBedrock(player.getUniqueId());
    }

    private static boolean isBedrock(UUID uuid) {
        if (!Bukkit.getPluginManager().isPluginEnabled("floodgate"))
            return false;
        try {
            Class<?> api = Class.forName("org.geysermc.floodgate.api.FloodgateApi");
            Object instance = api.getMethod("getInstance").invoke(null);
            return (boolean) api.getMethod("isFloodgatePlayer", UUID.class).invoke(instance, uuid);
        } catch (ReflectiveOperationException exception) {
            return false;
        }
    }

    private static boolean classExists(String name) {
        try {
            Class.forName(name);
            return true;
        } catch (ClassNotFoundException exception) {
            return false;
        }
    }
}
