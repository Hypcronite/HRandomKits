package me.hypcronite.hRandomKits.listeners;

import me.hypcronite.hRandomKits.Plugin;
import me.hypcronite.hRandomKits.arena.Arena;
import me.hypcronite.hRandomKits.playerdata.PlayerData;
import me.hypcronite.hRandomKits.playerdata.PlayerDataManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.plugin.IllegalPluginAccessException;

import java.util.ArrayList;
import java.util.List;

public class BlockListeners implements Listener {

    World world;
    Arena arena;

    public BlockListeners(World world, Arena arena) {
        this.world = world;
        this.arena = arena;
    }

    static TextComponent getMessage() {
        return Component.text("Oi. Stop that.")
                .color(NamedTextColor.YELLOW);
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent e) {
        Location location = e.getBlock().getLocation();
        if (location.getWorld() != world) {
            return;
        }

        Player player = e.getPlayer();

        PlayerData playerData = PlayerDataManager.getPlayerData(player);


        if (!(arena.withinBuildLimit(location))) {
            if (!playerData.getEditMode()) {
                e.setCancelled(true);

                player.sendMessage(getMessage());
            }
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent e) {
        Location location = e.getBlock().getLocation();
        if (location.getWorld() != world) {
            return;
        }

        Player player = e.getPlayer();

        PlayerData playerData = PlayerDataManager.getPlayerData(player);

        if (!(arena.withinBuildLimit(location))) {
            if (!playerData.getEditMode()) {
                e.setCancelled(true);

                player.sendMessage(getMessage());
            }
        } else { // Primes the TNT automatically
            if (e.getBlock().getType() == Material.TNT) {
                location.getBlock().setType(Material.AIR);

                location.setX(location.getX() + 0.5);
                location.setZ(location.getZ() + 0.5);

                world.spawnEntity(location, EntityType.TNT);
            }
        }
    }

    @EventHandler
    public void onPlayerBucketEmpty (PlayerBucketEmptyEvent e) {
        Location location = e.getBlock().getLocation();
        if (location.getWorld() != world) {
            return;
        }

        Player player = e.getPlayer();

        PlayerData playerData = PlayerDataManager.getPlayerData(player);

        if (!arena.withinBuildLimit(location)) {
            if (!playerData.getEditMode()) {
                e.setCancelled(true);

                player.sendMessage(getMessage());
            }
        }
    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent e) {
        Location location = e.getLocation();
        if (location.getWorld() != world) {
            return;
        }

        if (!arena.withinArena(location)) {
            e.setCancelled(true);
        } else {
            List<Block> noBreak = new ArrayList<>();
            for (Block block : e.blockList()) {

                if (!(arena.withinArena(block.getLocation()))) {
                    noBreak.add(block);
                }
            }
            for (Block block : noBreak) {
                e.blockList().remove(block);
            }
        }
    }


    @EventHandler
    public void onBlockPistonExtend(BlockPistonExtendEvent e) {
        Location location = e.getBlock().getLocation();
        if (location.getWorld() != world) {
            return;
        }

        List<Block> blocks = e.getBlocks();
        BlockFace direction = e.getDirection();
        e.setCancelled(cancelPistonEvent(blocks, direction, true));

    }

    @EventHandler
    public void onBlockPistonRetract(BlockPistonRetractEvent e) {
        Location location = e.getBlock().getLocation();
        if (location.getWorld() != world) {
            return;
        }

        Plugin plugin = Plugin.getPlugin();

        if (e.isSticky()) {
            List<Block> blocks = e.getBlocks();
            BlockFace direction = e.getDirection();
            e.setCancelled(cancelPistonEvent(blocks, direction, false));
        }
    }

    private boolean cancelPistonEvent(List<Block> blocks, BlockFace direction, boolean extending) {
        Plugin plugin = Plugin.getPlugin();
        for (Block block : blocks) {
            Location loc = block.getLocation();
            if (extending) {
                loc.set(loc.x() + direction.getModX(), loc.y() + direction.getModY(), loc.z() + direction.getModZ());
            }

            if (!arena.withinBuildLimit(loc)) {
                return true;
            }
        }
        return false;
    }
}

