package me.hypcronite.hRandomKits.arena;

import me.hypcronite.hRandomKits.Plugin;
import me.hypcronite.hRandomKits.spawn.Spawn;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class Arena {

    private Location lowCorner, highCorner, lowBlockCorner, highBlockCorner, lowHoleCorner, highHoleCorner;
    private int heightLimit;
    private final World world;
    private final Plugin plugin;
    private boolean resettingArena;
    private int resetTimer;
    private int resetTimerLength;
    private BossBar bar;

    public Arena(Plugin plugin, World world, BossBar bar) {
        this.plugin = plugin;
        this.world = world;
        this.resettingArena = false;
        this.bar = bar;

        loadArenaAttributes();
    }

    public void loadArenaAttributes() {

        Object rt = plugin.getConfig().get("arena.reset-timer");
        if (rt != null) {
            this.resetTimerLength = (int) rt;
        } else {
            plugin.getLogger().warning("Reset timer is not set in config. Defaulting to 1200 seconds (20 minutes).");
            this.resetTimerLength = 1200;
        }

        this.resetTimer = this.resetTimerLength;

        Location unorderedCorner1 = plugin.getConfig().getLocation("arena.location.corner-1");
        Location unorderedCorner2 = plugin.getConfig().getLocation("arena.location.corner-2");

        Location unorderedHoleCorner1 = plugin.getConfig().getLocation("arena.location.hole-corner-1");
        Location unorderedHoleCorner2 = plugin.getConfig().getLocation("arena.location.hole-corner-2");

        if (unorderedCorner1 == null) {
            plugin.getLogger().warning("Could not create arena. Arena corner 1 is not set.");
            return;
        } else if (unorderedCorner2 == null) {
            plugin.getLogger().warning("Could not create arena. Arena corner 2 is not set.");
            return;
        }

        else if (unorderedCorner1.getWorld() != unorderedCorner2.getWorld()) {
            plugin.getLogger().warning("Could not create arena. Arena corners are set in two different worlds.");
            return;
        }

        // Get lowest & highest co-ordinates

        Location[] orderedCorners = orderCorners(unorderedCorner1, unorderedCorner2);

        lowBlockCorner = orderedCorners[0];
        highBlockCorner = orderedCorners[1];

        lowCorner = new Location(world,
                lowBlockCorner.x() - 1,
                lowBlockCorner.y() - 1,
                lowBlockCorner.z() - 1
        );

        highCorner = new Location(world,
                highBlockCorner.x() + 1,
                highBlockCorner.y() + 1,
                highBlockCorner.z() + 1
        );

        // Height Limit

        Object hl = plugin.getConfig().get("arena.height-limit");
        if (hl != null) {
            this.heightLimit = (int) hl;
        } else {
            plugin.getLogger().warning("Height limit is not set. Defaulting to height of arena.");
            this.heightLimit = (int) highBlockCorner.getY();
        }

        // Hole Corners

        if (unorderedHoleCorner1 == null && unorderedHoleCorner2 == null) {
            plugin.getLogger().warning("Both Hole Corners are not set. Resetting the arena will not cover the hole.");
            return;
        } else if (unorderedHoleCorner1 == null) {
            plugin.getLogger().warning("Hole Corner 1 is not set. Resetting the arena will not cover the hole.");
            return;
        } else if (unorderedHoleCorner2 == null) {
            plugin.getLogger().warning("Hole Corner 2 is not set. Resetting the arena will not cover the hole.");
            return;
        }

        Location[] orderedHoleCorners = orderCorners(unorderedHoleCorner1, unorderedHoleCorner2);

        lowHoleCorner = orderedHoleCorners[0];

        highHoleCorner = new Location(world,
                orderedHoleCorners[1].x() + 1,
                orderedHoleCorners[1].y() + 1,
                orderedHoleCorners[1].z() + 1
                );
    }

    private Location[] orderCorners(Location corner1, Location corner2) {
        double lowX, highX, lowY, highY, lowZ, highZ;
        if (corner1.x() < corner2.x()) {
            lowX = corner1.x();
            highX = corner2.x();
        } else {
            lowX = corner2.x();
            highX = corner1.x();
        }

        if (corner1.y() < corner2.y()) {
            lowY = corner1.y();
            highY = corner2.y();
        } else {
            lowY = corner2.y();
            highY = corner1.y();
        }

        if (corner1.z() < corner2.z()) {
            lowZ = corner1.z();
            highZ = corner2.z();
        } else {
            lowZ = corner2.z();
            highZ = corner1.z();
        }

        Location lowestCorner = new Location(world, lowX, lowY, lowZ);
        Location highestCorner = new Location(world, highX, highY, highZ);

        return new Location[]{lowestCorner, highestCorner};
    }

    public boolean withinArena(Location location) {

        if (location.x() > lowCorner.x() && location.x() < highCorner.x()) {
            if (location.y() > lowCorner.y() && location.y() < highCorner.y()) {
                return (location.z() > lowCorner.z() && location.z() < highCorner.z());
            }
        }
        return false;
    }

    public boolean withinBuildLimit(Location location) {
        return withinArena(location) && location.y() <= this.heightLimit;
    }

    Location getLowBlockCorner() {
        return this.lowBlockCorner;
    }

    Location getHighBlockCorner() {
        return this.highBlockCorner;
    }

    int getHeightLimit() {
        return this.heightLimit;
    }

    public void setHeightLimit(int heightLimit) {
        this.heightLimit = heightLimit;
        plugin.getConfig().set("arena.height-limit", heightLimit);
        loadArenaAttributes();
    }

    public int getResetTimer() {
        return this.resetTimer;
    }

    public void setResetTimer(int seconds) {
        this.resetTimer = seconds;
    }

    public void decrementResetTimer() {
        this.resetTimer--;
        this.bar.name(Component.text("Map Timer: ").color(NamedTextColor.YELLOW)
                .append(Component.text((this.resetTimer / 60) + "m" + (this.resetTimer % 60) + "s").color(NamedTextColor.GOLD)));
        this.bar.progress((float) this.resetTimer / this.resetTimerLength);
    }

    public boolean isResettingArena() {
        return this.resettingArena;
    }

    public void resetArena() {

        this.resettingArena = true;

        fillHole(Material.AIR, Material.RED_STAINED_GLASS);

        List<Player> allPlayers = world.getPlayers();
        Spawn spawn = Plugin.getSpawn();

        for (Player player : allPlayers) {
            if (withinArena(player.getLocation())) {
                spawn.sendToSpawn(player);
            }
            player.sendMessage(Component.text("Resetting Arena...").color(NamedTextColor.YELLOW));
        }



        ResetArena arenaRunnable = new ResetArena(plugin, world, 1000, this);
        arenaRunnable.runTaskTimer(plugin, 0, 1);
    }

    void finishResettingArena() {
        this.resettingArena = false;
        fillHole(Material.RED_STAINED_GLASS, Material.AIR);

        this.resetTimer = this.resetTimerLength;
    }

    private void fillHole(Material toReplace, Material replaceWith) {
        for (double x = lowHoleCorner.x(); x < highHoleCorner.x(); x++) {
            for (double y = lowHoleCorner.y(); y < highHoleCorner.y(); y++) {
                for (double z = lowHoleCorner.z(); z < highHoleCorner.z(); z++) {
                    Location location = new Location(world, x, y, z);
                    Block block = location.getBlock();
                    if (block.getType() == toReplace) {
                        block.setType(replaceWith);
                    }
                }
            }
        }
    }
}
