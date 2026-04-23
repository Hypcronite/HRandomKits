package me.hypcronite.hRandomKits.spawn;

import me.hypcronite.hRandomKits.Plugin;
import me.hypcronite.hRandomKits.playerdata.PlayerData;
import me.hypcronite.hRandomKits.playerdata.PlayerDataManager;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

public class Spawn {

    Location spawnLocation;
    Plugin plugin;

    public Spawn(Plugin plugin, World world) {
        this.plugin = plugin;

        Object s = plugin.getConfig().get("spawn.location");
        if (s != null) {
            spawnLocation = plugin.getConfig().getLocation("spawn.location");
        } else {
            spawnLocation = world.getSpawnLocation();
            plugin.getLogger().warning("Spawn is not set in config. Please set the spawn using \"randomkits setspawn\".\nSpawn has been temporarily set to world spawn at x: " + spawnLocation.x() + ", y: " + spawnLocation.y() + ", z:" + spawnLocation.z() + ".");
        }

    }

    public Location getSpawnLocation() {
        return spawnLocation;
    }

    public void setSpawnLocation(Location spawnLocation) {
        this.spawnLocation = spawnLocation;
        plugin.getConfig().set("spawn.location", spawnLocation);
    }

    public void sendToSpawn(Player player) {
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        if (playerData.inCombat()) {
            playerData.stopCombatTag(true);
        }
        player.teleport(this.spawnLocation);
        player.setHealth(20.0);
        player.setFoodLevel(20);
        player.setSaturation(20.0f);
    }
}
