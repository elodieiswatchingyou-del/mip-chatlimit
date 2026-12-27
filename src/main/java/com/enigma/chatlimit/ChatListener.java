package com.enigma.chatlimit;

import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class ChatListener implements Listener {

    private final MiPChatLimitPlugin plugin;
    private final ConcurrentMap<UUID, Position> positions = new ConcurrentHashMap<>();

    public ChatListener(MiPChatLimitPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        updatePosition(event.getPlayer(), event.getPlayer().getLocation());
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (event.getTo() != null) {
            updatePosition(event.getPlayer(), event.getTo());
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        updatePosition(event.getPlayer(), event.getRespawnLocation());
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        updatePosition(event.getPlayer(), event.getPlayer().getLocation());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        positions.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onChat(AsyncChatEvent event) {
        Position origin = positions.get(event.getPlayer().getUniqueId());
        event.viewers().removeIf(audience -> {
            if (!(audience instanceof Player recipient)) {
                return false;
            }
            Position target = positions.get(recipient.getUniqueId());
            return !isWithinRange(origin, target);
        });
    }

    private void updatePosition(Player player, Location location) {
        if (location.getWorld() == null) {
            positions.remove(player.getUniqueId());
            return;
        }
        positions.put(player.getUniqueId(), new Position(
                location.getWorld().getUID(),
                location.getX(),
                location.getY(),
                location.getZ()
        ));
    }

    private boolean isWithinRange(Position source, Position target) {
        if (source == null || target == null || !source.worldId().equals(target.worldId())) {
            return false;
        }

        double dx = source.x() - target.x();
        double dy = source.y() - target.y();
        double dz = source.z() - target.z();
        return dx * dx + dy * dy + dz * dz <= plugin.getDistanceSquared();
    }

    private record Position(UUID worldId, double x, double y, double z) {}
}
