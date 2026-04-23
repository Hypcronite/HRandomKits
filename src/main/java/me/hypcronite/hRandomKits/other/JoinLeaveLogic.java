package me.hypcronite.hRandomKits.other;

import me.hypcronite.hRandomKits.Plugin;
import me.hypcronite.hRandomKits.playerdata.PlayerData;
import me.hypcronite.hRandomKits.playerdata.PlayerDataManager;
import me.hypcronite.hRandomKits.spawn.Spawn;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class JoinLeaveLogic {

    public static void joinGame(Player player, BossBar bar) {
        PlayerDataManager.createPlayerData(player);

        if (player.getHealth() == 0) {
            return;
        }

        Spawn spawn = Plugin.getSpawn();
        try {
            spawn.sendToSpawn(player);
        } catch (IllegalArgumentException e) {
            Plugin.getPlugin().getLogger().warning("Tried to teleport player " + player.getName() + " to spawn, but spawn is not set.");
        }

        PotionEffect effect = new PotionEffect(PotionEffectType.NIGHT_VISION, -1, 0, false, false, true);
        player.addPotionEffect(effect);

        if (player.getInventory().isEmpty()) {
            Kit.equip(player);
        }
        bar.addViewer(player);
    }

    public static void leaveGame(Player player, BossBar bar) {

        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        if (playerData.inCombat()) {
            player.setHealth(0.0);
        }
        bar.removeViewer(player);

        PlayerDataManager.deletePlayerData(player);
    }

}
