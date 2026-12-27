package com.enigma.chatlimit;

import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

public final class ChatListener implements Listener {

    private final MiPChatLimitPlugin plugin;

    public ChatListener(MiPChatLimitPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onChat(AsyncChatEvent event) {
        Player sender = event.getPlayer();
        Location origin = sender.getLocation();

        event.viewers().removeIf(audience -> {
            if (!(audience instanceof Player recipient)) {
                return false;
            }
            return !plugin.canReceive(origin, recipient.getLocation());
        });
    }
}
