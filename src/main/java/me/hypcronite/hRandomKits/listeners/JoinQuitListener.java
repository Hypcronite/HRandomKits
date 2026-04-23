package me.hypcronite.hRandomKits.listeners;

import me.hypcronite.hRandomKits.Plugin;
import me.hypcronite.hRandomKits.other.JoinLeaveLogic;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class JoinQuitListener implements Listener {

    Plugin plugin;
    World world;

    public JoinQuitListener(Plugin plugin, World world) {
        this.plugin = plugin;
        this.world = world;
    }

    @EventHandler (priority = EventPriority.HIGHEST) // If other plugins take player out of RandomKits world.
    public void onJoin(PlayerJoinEvent e) {
        Player player = e.getPlayer();
        if (player.getWorld() == world) {
            JoinLeaveLogic.joinGame(player, plugin.getBossBar());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player player = e.getPlayer();
        if (player.getWorld() == world) {
            JoinLeaveLogic.leaveGame(player, plugin.getBossBar());
        }
    }
}
