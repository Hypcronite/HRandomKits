package me.hypcronite.hRandomKits.listeners;

import me.hypcronite.hRandomKits.other.Kit;
import me.hypcronite.hRandomKits.Plugin;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class RespawnListener implements Listener {

    Plugin plugin;
    World world;

    public RespawnListener(Plugin plugin, World world) {
        this.plugin = plugin;
        this.world = world;
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        Player player = e.getPlayer();
        if (player.getWorld() != world) {
            return;
        }

        Location spawn = Plugin.getSpawn().getSpawnLocation();
        e.setRespawnLocation(spawn);

        if (player.getInventory().isEmpty()) {
            Kit.equip(player);
        }

        NightVisionRunnable nvRunnable = new NightVisionRunnable(player);
        nvRunnable.runTask(plugin);


    }
}

class NightVisionRunnable extends BukkitRunnable {

    private final Player player;

    NightVisionRunnable(Player player) {
        this.player = player;
    }

    @Override
    public void run() {
        PotionEffect effect = new PotionEffect(PotionEffectType.NIGHT_VISION, -1, 0, false, false, true);
        player.addPotionEffect(effect);
    }
}