package me.hypcronite.hRandomKits.listeners;

import me.hypcronite.hRandomKits.Plugin;
import me.hypcronite.hRandomKits.other.JoinLeaveLogic;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;

public class WorldChangeListener implements Listener {

    Plugin plugin;
    World world;

    public WorldChangeListener(Plugin plugin, World world) {
        this.plugin = plugin;
        this.world = world;
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent e) {

        Player player = e.getPlayer();
        World newWorld = player.getWorld();
        if (this.world == newWorld) {
            JoinLeaveLogic.joinGame(player, plugin.getBossBar());
        } else if (e.getFrom() == this.world) {
            JoinLeaveLogic.leaveGame(player, plugin.getBossBar());
        }
    }
}
