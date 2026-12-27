package com.enigma.chatlimit;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class MiPChatLimitPlugin extends JavaPlugin {

    private double distance;
    private double distanceSquared;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadSettings();
        getServer().getPluginManager().registerEvents(new ChatListener(this), this);
        getLogger().info("MiP-ChatLimit enabled. Chat distance: " + distance + " blocks.");
    }

    private void loadSettings() {
        distance = Math.max(0.0, getConfig().getDouble("distance", 100.0));
        distanceSquared = distance * distance;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1 || !args[0].equalsIgnoreCase("reload")) {
            sender.sendMessage("§c用法：/chatlimit reload");
            return true;
        }
        if (!sender.hasPermission("mipchatlimit.admin")) {
            sender.sendMessage("§c你没有权限执行此操作。");
            return true;
        }

        reloadConfig();
        loadSettings();
        sender.sendMessage("§aMiP-ChatLimit 已重载，聊天距离：" + distance + " 格。");
        return true;
    }

    public boolean canReceive(Location source, Location receiver) {
        if (source == null || receiver == null || source.getWorld() == null
                || receiver.getWorld() == null || !source.getWorld().equals(receiver.getWorld())) {
            return false;
        }
        return source.distanceSquared(receiver) <= distanceSquared;
    }

    /**
     * Sends a plugin-generated dialogue line only to players within range of its speaker.
     * The source player's current location is checked for every line.
     */
    public void broadcastNear(Player source, Component message) {
        if (source == null || !source.isOnline() || message == null) {
            return;
        }

        Location origin = source.getLocation();
        for (Player recipient : Bukkit.getOnlinePlayers()) {
            if (canReceive(origin, recipient.getLocation())) {
                recipient.sendMessage(message);
            }
        }
    }

    /** Convenience overload for other plugins that generate plain-text dialogue. */
    public void broadcastNear(Player source, String message) {
        if (message != null) {
            broadcastNear(source, Component.text(message));
        }
    }

    /** Returns whether a receiver is close enough to hear a source player. */
    public boolean canReceive(Player source, Player receiver) {
        return source != null && receiver != null
                && source.isOnline() && receiver.isOnline()
                && canReceive(source.getLocation(), receiver.getLocation());
    }

    public double getDistance() {
        return distance;
    }

    public double getDistanceSquared() {
        return distanceSquared;
    }
}
