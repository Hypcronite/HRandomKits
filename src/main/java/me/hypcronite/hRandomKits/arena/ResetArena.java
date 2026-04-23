package me.hypcronite.hRandomKits.arena;

import me.hypcronite.hRandomKits.Plugin;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Random;

class ResetArena extends BukkitRunnable {

    Plugin plugin;
    World world;
    Arena arena;
    Location lowBlockCorner, highBlockCorner;
    double xAmount, yAmount, zAmount;
    int counter, blocksPerTick;
    int[][] points;

    ResetArena(Plugin plugin, World world, int blocksPerTick, Arena arena) {
        this.plugin = plugin;
        this.world = world;
        this.arena = arena;
        this.blocksPerTick = blocksPerTick;

        this.lowBlockCorner = arena.getLowBlockCorner();
        this.highBlockCorner = arena.getHighBlockCorner();
        this.highBlockCorner.setY(arena.getHeightLimit());

        this.counter = 0;

        this.xAmount = this.highBlockCorner.x() - this.lowBlockCorner.x() + 1;
        this.yAmount = this.highBlockCorner.y() - this.lowBlockCorner.y() + 1;
        this.zAmount = this.highBlockCorner.z() - this.lowBlockCorner.z() + 1;

        generateNewPoints();

    }

    void generateNewPoints() {
        Random random = new Random();

        int noOfPoints = 1;//random.nextInt(2, 5); // random number between 2 and 4 inclusive
        this.points = new int[noOfPoints][4];
        int x, z, width, height;
        for (int i = 0; i < noOfPoints; i++) {

            x = random.nextInt((int) this.lowBlockCorner.x(), (int) this.highBlockCorner.x() + 1);
            z = random.nextInt((int) this.lowBlockCorner.z(), (int) this.highBlockCorner.z() + 1);
            width = random.nextInt(1, 6);
            height = random.nextInt(1, 6);

            this.points[i] = new int[]{x, z, width, height};
        }
    }

    @Override
    public void run() {
        double x, y, z;
        int maxY;

        for (int i = 0; i < blocksPerTick; i++) {
            x = lowBlockCorner.x() + Math.floor(counter / (zAmount * yAmount));
            z = lowBlockCorner.z() + (Math.floor(counter / yAmount)) % zAmount;
            y = lowBlockCorner.y() + counter % yAmount;

            Location location = new Location(world, x, y, z);

            // Map Calculations go here
            Material block;

            if (y - lowBlockCorner.y() == 19) { // 20 blocks high
                block = Material.GRASS_BLOCK;
            } else if (y - lowBlockCorner.y() <= 18) {
                block = Material.DIRT;
                if (y - lowBlockCorner.y() <= 16) {
                    block = Material.STONE;
                    if (y - lowBlockCorner.y() <= 6) {
                        block = Material.DEEPSLATE;
                    }
                }
            } else {
                block = Material.AIR;
            }


            if (counter == xAmount * yAmount * zAmount) {
                this.cancel();
                arena.finishResettingArena();
                return;
            }
            location.getBlock().setType(block);

            counter++;
        }
    }
}
