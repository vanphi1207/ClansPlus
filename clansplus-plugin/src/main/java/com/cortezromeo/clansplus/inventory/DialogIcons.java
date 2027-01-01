package com.cortezromeo.clansplus.inventory;

import com.cortezromeo.clansplus.ClansPlus;
import com.destroystokyo.paper.profile.ProfileProperty;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.stream.Collectors;

/** The icon shown on a dialog button: the same head or material as in the chest menu. */
final class DialogIcons {

    // sprite and head components exist since 1.21.9
    private static final boolean SUPPORTED = supported();
    // item textures got their own atlas in 1.21.11, before that they were in "blocks"
    private static final String ITEM_ATLAS = itemAtlas();
    private static final Set<String> TEXTURES = loadTextures();

    private DialogIcons() {
    }

    static Component label(ItemStack item, String data, Component name) {
        Component icon = icon(item, data);
        if (icon == null)
            return name;
        // white, otherwise the icon is tinted by the text color
        return Component.empty().append(icon.colorIfAbsent(NamedTextColor.WHITE)).append(Component.space()).append(name);
    }

    private static Component icon(ItemStack item, String data) {
        var config = ClansPlus.plugin.getConfig();
        if (!SUPPORTED || !config.getBoolean("ui.dialog.icons.enabled"))
            return null;
        try {
            String action = data.split("=", 2)[0];
            String override = config.getString("ui.dialog.icons.overrides." + action);
            if (override != null && !override.isBlank())
                return override.startsWith("<") ? MiniMessage.miniMessage().deserialize(override) : sprite(override);

            if (item.getItemMeta() instanceof SkullMeta skull)
                return head(skull);

            String key = item.getType().getKey().getKey();
            for (String texture : new String[]{"item/" + key, "block/" + key, "block/" + key + "_front",
                    "block/" + key + "_side", "block/" + key + "_top"}) {
                if (TEXTURES.contains(texture))
                    return sprite(texture);
            }
            return null;
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private static Component sprite(String texture) {
        String atlas = texture.startsWith("item/") ? ITEM_ATLAS : "blocks";
        return MiniMessage.miniMessage().deserialize("<sprite:" + atlas + ":" + texture + ">");
    }

    // MiniMessage's <head> cannot take a base64 skin, so build the vanilla object component
    private static Component head(SkullMeta skull) {
        if (skull.getPlayerProfile() == null)
            return null;
        for (ProfileProperty property : skull.getPlayerProfile().getProperties()) {
            if (!property.getName().equals("textures"))
                continue;
            JsonObject texture = new JsonObject();
            texture.addProperty("name", "textures");
            texture.addProperty("value", property.getValue());
            JsonArray properties = new JsonArray();
            properties.add(texture);
            JsonObject profile = new JsonObject();
            profile.add("properties", properties);
            JsonObject component = new JsonObject();
            component.addProperty("object", "player");
            component.add("player", profile);
            component.addProperty("hat", true);
            return GsonComponentSerializer.gson().deserialize(component.toString());
        }
        return null;
    }

    private static boolean supported() {
        try {
            Class.forName("net.kyori.adventure.text.ObjectComponent");
            return true;
        } catch (ClassNotFoundException exception) {
            return false;
        }
    }

    private static String itemAtlas() {
        String[] version = Bukkit.getMinecraftVersion().split("[.-]");
        int major = Integer.parseInt(version[0]);
        if (major > 1)
            return "items";
        int minor = Integer.parseInt(version[1]);
        int patch = version.length > 2 ? Integer.parseInt(version[2]) : 0;
        return minor > 21 || (minor == 21 && patch >= 11) ? "items" : "blocks";
    }

    private static Set<String> loadTextures() {
        try (InputStream stream = ClansPlus.plugin.getResource("dialog-sprites.txt")) {
            if (stream == null)
                return Set.of();
            return new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))
                    .lines().collect(Collectors.toSet());
        } catch (IOException exception) {
            return Set.of();
        }
    }
}
