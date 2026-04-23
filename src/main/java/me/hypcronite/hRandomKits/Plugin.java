package me.hypcronite.hRandomKits;

import me.hypcronite.hRandomKits.arena.Arena;
import me.hypcronite.hRandomKits.listeners.*;
import me.hypcronite.hRandomKits.spawn.Spawn;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/*
    To-Do:

    Combat Tag & Stats
    - Make players not get kill credit for shooting themselves [x]
    - Store kills & deaths [ ]
    - Make players get credits upon killing someone [ ]
    - Save kills, deaths & credits to database [ ]

    Spawn Island
    - Add enchanting table to spawn & Villager to trade credits for xp bottles [ ]
    - Add area for potion NPC [ ]

    Arena
    - Prevent pistons from moving blocks outside the arena [x]
    - Make arena terrain vary between resets & give it a random biome [ ]
    - Add underground ores [ ]
    - Add caves [ ]
    - Give arena trees if plains or snow biome, lakes in plains biomes, frozen rivers in snow biome,
      desert temples in desert biome, etc [ ]



 */

public final class Plugin extends JavaPlugin {

    private static Plugin plugin;
    private static Arena arena;
    private static Spawn spawn;
    private static World world;
    private BossBar bar;

    @Override
    public void onEnable() {
        // Plugin startup logic

        plugin = this;
        saveDefaultConfig();

        String strWorld = getConfig().getString("world");
        if (strWorld != null) {
            world = Bukkit.getWorld(strWorld);
        } else {
            world = Bukkit.getWorlds().getFirst();
            getLogger().warning("World name not defined in config.yml. Defaulting to world \"" + world.getName() + "\".");
        }

        bar = BossBar.bossBar(Component.text(""), 1f, BossBar.Color.YELLOW, BossBar.Overlay.PROGRESS);
        arena = new Arena(this, world, bar);
        spawn = new Spawn(this, world);

        getServer().getPluginManager().registerEvents(new JoinQuitListener(this, world), this);
        getServer().getPluginManager().registerEvents(new BlockListeners(world, arena), this);
        getServer().getPluginManager().registerEvents(new WorldChangeListener(this, world), this);

        getServer().getPluginManager().registerEvents(new DamageListener(arena, this, world), this);
        getServer().getPluginManager().registerEvents(new DeathListener(this, world), this);
        getServer().getPluginManager().registerEvents(new RespawnListener(this, world), this);

        MainLoop loop = new MainLoop(this, world);

        loop.runTaskTimer(this, 0, 1);

    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        saveConfig();
    }

    public BossBar getBossBar() {
        return this.bar;
    }

    public static Plugin getPlugin() {
        return plugin;
    }

    public static Arena getArena() {
        return arena;
    }

    public static Spawn getSpawn() {
        return spawn;
    }

    public static World getWorld() {
        return world;
    }
}
