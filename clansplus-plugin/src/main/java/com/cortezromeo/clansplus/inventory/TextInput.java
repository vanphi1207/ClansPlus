package com.cortezromeo.clansplus.inventory;

import com.cortezromeo.clansplus.ClansPlus;
import com.cortezromeo.clansplus.listener.ChatListenerHandler;
import org.bukkit.entity.Player;

import java.util.List;

/** Dialog replacement for "type it in chat". The result goes through the same code as a chat message. */
public final class TextInput {

    private TextInput() {
    }

    /**
     * @param waiting the ChatListenerHandler list that says what the text is for
     * @return false if this player has to use chat instead
     */
    public static boolean open(Player player, String title, String initial, List<Player> waiting, Runnable onCancel) {
        if (!DialogSupport.shouldUseTextInput(player))
            return false;

        // next tick: we are usually still inside a click event here
        ClansPlus.support.getFoliaLib().getScheduler().runAtEntity(player, task ->
                DialogMenuRenderer.askText(player, ClansPlus.nms.addColor(title), initial, text -> {
                    if (text.isBlank()) {
                        onCancel.run();
                        return;
                    }
                    ChatListenerHandler.createClan.remove(player);
                    ChatListenerHandler.setCustomName.remove(player);
                    ChatListenerHandler.setMessage.remove(player);
                    waiting.add(player);
                    ChatListenerHandler.handlePlayerChat(player, text.trim());
                }, onCancel));
        return true;
    }
}
