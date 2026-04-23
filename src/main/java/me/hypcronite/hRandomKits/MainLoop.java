package me.hypcronite.hRandomKits;

import me.hypcronite.hRandomKits.arena.Arena;
import me.hypcronite.hRandomKits.playerdata.PlayerData;
import me.hypcronite.hRandomKits.playerdata.PlayerDataManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public class MainLoop extends BukkitRunnable {

    Plugin plugin;
    Server server;
    World world;
    Arena arena;

    MainLoop(Plugin plugin, World world) {
        this.plugin = plugin;
        this.server = plugin.getServer();
        this.world = world;
        this.arena = Plugin.getArena();
    }

    @Override
    public void run() {

        updateCombatTimers();
        updateArenaTimer();

    }

    private void updateCombatTimers() {
        List<Player> allPlayers = world.getPlayers();

        for (Player player : allPlayers) {
            PlayerData playerData = PlayerDataManager.getPlayerData(player);

            if (playerData.inCombat()) {
                float timer = playerData.getCombatTimer();
                TextComponent actionBar;

                if ((timer * 10) % 1 == 0) {
                    if (timer != 0) {
                        actionBar = Component.text("CT: ").color(NamedTextColor.YELLOW)
                                .append(Component.text(timer).color(NamedTextColor.GOLD));
                    } else {
                        actionBar = Component.text("You are no longer in combat.").color(NamedTextColor.YELLOW);
                        player.sendMessage(actionBar);

                        playerData.setAttacker(null);
                    }

                    player.sendActionBar(actionBar);
                }
            }
        }
    }
    private void updateArenaTimer() {
        int tick = server.getCurrentTick();
        if (tick % 20 == 0) {
            if (arena.getResetTimer() > 1) {
                arena.decrementResetTimer();
            } else {
                if (!arena.isResettingArena()) {
                    arena.resetArena();
                }
            }
        }
    }
}
