package me.hypcronite.hRandomKits.playerdata;

import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class PlayerDataManager {

    public static Map<Player, PlayerData> playerDataMap = new HashMap<>();

    public static void createPlayerData(Player player) {
        playerDataMap.put(player, new PlayerData());
    }
    public static void deletePlayerData(Player player) {
        playerDataMap.remove(player);
    }
    public static PlayerData getPlayerData(Player player) {
        return playerDataMap.get(player);
    }
}
