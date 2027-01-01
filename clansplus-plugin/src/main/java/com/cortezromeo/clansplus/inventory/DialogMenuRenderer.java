package com.cortezromeo.clansplus.inventory;

import com.cortezromeo.clansplus.ClansPlus;
import com.cortezromeo.clansplus.language.Messages;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/** Renders a filled chest menu as a dialog. Clicks go through the same handleMenu as the chest. */
final class DialogMenuRenderer {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.builder()
            .character('\u00a7')
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();
    // entries that only show information
    private static final Set<String> INFO_ENTRIES = Set.of("clanListInfoItem", "clanStorageInfo", "invalidSkillLevel");
    private static final int BUTTON_WIDTH = 200;

    private DialogMenuRenderer() {
    }

    static void show(ClanPlusInventoryBase menu) {
        List<ActionButton> buttons = new ArrayList<>();
        List<ActionButton> navigation = new ArrayList<>();
        List<DialogBody> body = new ArrayList<>();
        Set<String> seenInfo = new java.util.HashSet<>();
        Component closeLabel = null;

        for (ItemStack item : menu.getInventory().getContents()) {
            if (item == null || item.getType().isAir())
                continue;
            String data = ClansPlus.nms.getCustomData(item);
            ItemMeta meta = item.getItemMeta();
            if (data == null || data.isEmpty() || data.equals("border") || meta == null)
                continue;

            Component name = meta.hasDisplayName() ? LEGACY.deserialize(meta.getDisplayName()) : Component.text(data);
            Component lore = lore(meta);
            Component label = DialogIcons.label(item, data, name);

            // the chest's own close button becomes the dialog's exit button
            if (data.equals("close")) {
                closeLabel = label;
                continue;
            }

            if (INFO_ENTRIES.contains(data)) {
                if (seenInfo.add(data))
                    body.add(DialogBody.plainMessage(lore == null ? label : label.appendNewline().append(lore), 300));
                continue;
            }

            ActionButton button = button(menu.getOwner(), label, lore, view -> click(menu, item, data, lore));
            if (data.equals("back") || data.equals("prevPage") || data.equals("nextPage"))
                navigation.add(button);
            else
                buttons.add(button);
        }
        buttons.addAll(navigation);

        if (closeLabel == null)
            closeLabel = LEGACY.deserialize(color(Messages.DIALOG_CLOSE));
        ActionButton close = ActionButton.create(closeLabel, null, BUTTON_WIDTH, null);
        if (buttons.isEmpty()) {
            open(menu.getOwner(), title(menu), body, List.of(), DialogType.notice(close));
            return;
        }
        open(menu.getOwner(), title(menu), body, List.of(),
                DialogType.multiAction(buttons).columns(2).exitAction(close).build());
    }

    private static void click(ClanPlusInventoryBase menu, ItemStack item, String data, Component lore) {
        if (data.equals("search") && menu instanceof PaginatedInventory paginated) {
            askSearch(paginated);
            return;
        }
        if (!menu.hasSecondaryAction(data)) {
            menu.handleMenu(new MenuClick(item, ClickType.LEFT));
            return;
        }
        // right-click replacement: let the player pick
        Player player = menu.getOwner();
        List<DialogBody> body = lore == null ? List.of() : List.of(DialogBody.plainMessage(lore, 300));
        open(player, title(menu), body, List.of(), DialogType.confirmation(
                button(player, LEGACY.deserialize(color(Messages.DIALOG_PRIMARY_ACTION)), null,
                        view -> menu.handleMenu(new MenuClick(item, ClickType.LEFT))),
                button(player, LEGACY.deserialize(color(Messages.DIALOG_SECONDARY_ACTION)), null,
                        view -> menu.handleMenu(new MenuClick(item, ClickType.RIGHT)))));
    }

    private static void askSearch(PaginatedInventory menu) {
        askText(menu.getOwner(), color(Messages.DIALOG_SEARCH_LABEL), menu.getSearch(), query -> {
            menu.setSearch(query.isBlank() ? null : query.trim());
            menu.setPage(0);
            menu.open();
        }, menu::open);
    }

    static void askText(Player player, String title, String initial, Consumer<String> onSubmit, Runnable onCancel) {
        Component heading = LEGACY.deserialize(title);
        String value = initial == null ? "" : initial;
        DialogInput input = DialogInput.text("text", heading)
                .labelVisible(false)
                .initial(value)
                .maxLength(Math.max(256, value.length()))
                .build();
        ActionButton submit = button(player, LEGACY.deserialize(color(Messages.DIALOG_SUBMIT)), null, view -> {
            String text = view.getText("text");
            onSubmit.accept(text == null ? "" : text);
        });
        ActionButton cancel = button(player, LEGACY.deserialize(color(Messages.DIALOG_CLOSE)), null, view -> onCancel.run());
        open(player, heading, List.of(), List.of(input), DialogType.confirmation(submit, cancel));
    }

    private static ActionButton button(Player owner, Component label, Component tooltip, Consumer<DialogResponseView> action) {
        return ActionButton.create(label, tooltip, BUTTON_WIDTH, DialogAction.customClick((view, audience) -> {
            if (!(audience instanceof Player player) || !player.getUniqueId().equals(owner.getUniqueId()))
                return;
            ClansPlus.support.getFoliaLib().getScheduler().runAtEntity(player, task -> action.accept(view));
        }, ClickCallback.Options.builder().uses(1).lifetime(Duration.ofMinutes(10)).build()));
    }

    private static void open(Player player, Component title, List<DialogBody> body, List<DialogInput> inputs, DialogType type) {
        Dialog dialog = Dialog.create(factory -> factory.empty()
                .base(DialogBase.builder(title).body(body).inputs(inputs).build())
                .type(type));
        player.closeInventory();
        player.showDialog(dialog);
    }

    private static Component title(ClanPlusInventoryBase menu) {
        return LEGACY.deserialize(menu.getMenuName());
    }

    private static Component lore(ItemMeta meta) {
        List<String> lines = meta.getLore();
        return lines == null || lines.isEmpty() ? null : LEGACY.deserialize(String.join("\n", lines));
    }

    private static String color(String text) {
        return ClansPlus.nms.addColor(text);
    }
}
