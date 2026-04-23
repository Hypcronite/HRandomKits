package me.hypcronite.hRandomKits.listeners;

import me.hypcronite.hRandomKits.Plugin;
import me.hypcronite.hRandomKits.playerdata.PlayerData;
import me.hypcronite.hRandomKits.playerdata.PlayerDataManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.World;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

import java.util.List;
import java.util.Random;

public class DeathListener implements Listener {

    Plugin plugin;
    World world;

    public DeathListener(Plugin plugin, World world) {
        this.plugin = plugin;
        this.world = world;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player victim = e.getPlayer();
        if (victim.getWorld() != world) {
            return;
        }

        PlayerData victimData = PlayerDataManager.getPlayerData(victim);
        victimData.stopCombatTag(false);
        victim.sendActionBar(Component.text(""));

        Player attacker = victimData.getAttacker();

        DamageType damageType = e.getDamageSource().getDamageType();

        TextComponent deathMessage;
        if (attacker == null) {
            deathMessage = getDeathMessage(victim, damageType);
        } else {
            deathMessage = getDeathMessage(victim, attacker, damageType);
        }

        victimData.setAttacker(null);

        List<Player> allPlayers = world.getPlayers();
        for (Player player : allPlayers) {
            player.sendMessage(deathMessage);
        }
    }

    private TextComponent getDeathMessage(Player victim, Player attacker, DamageType damageType) {
        TextComponent deathMessageStart = Component.text("☠").color(NamedTextColor.DARK_RED)
                .append(Component.text(" | ").color(NamedTextColor.DARK_GRAY))
                .append(Component.text(victim.getName()).color(NamedTextColor.RED));

        String description;

        Random random = new Random();
        if (damageType == DamageType.ARROW) {
            description = " was shot by ";
        } else if (damageType == DamageType.PLAYER_ATTACK) {


            int randInt = random.nextInt(3);
            if (randInt == 0) {
                description = " was struck down by ";
            } else if (randInt == 1) {
                description = " was stabbed by ";
            } else {
                description = " was killed by ";
            }

        } else if (damageType == DamageType.DROWN) {
            description = " was waterboarded (wtf) by ";
        } else if (damageType == DamageType.FALLING_ANVIL) {
            description = " was squashed by ";
        } else if (damageType == DamageType.EXPLOSION) {
            description = " was exploded by ";
        } else if (damageType == DamageType.LAVA || damageType == DamageType.ON_FIRE || damageType == DamageType.IN_FIRE) {

            int randInt = random.nextInt(2);
            if (randInt == 0) {
                description = " was turned to ash by ";
            } else {
                description = " was burned to death by ";
            }
        } else if (damageType == DamageType.FALL) {

            int randInt = random.nextInt(3);
            if (randInt == 0) {
                description = " was doomed to fall against ";
            } else if (randInt == 1) {
                description = " tripped over whilst fighting ";
            } else {
                description = " was sent off the plank by ";
            }
        }

        else {
            description = " was killed by ";
        }

        return deathMessageStart.append(Component.text(description).color(NamedTextColor.WHITE))
                .append(Component.text(attacker.getName()).color(NamedTextColor.RED))
                .append(Component.text(".").color(NamedTextColor.WHITE));
    }

    private TextComponent getDeathMessage(Player victim, DamageType damageType) {
        TextComponent deathMessageStart = Component.text("☠").color(NamedTextColor.DARK_RED)
                .append(Component.text(" | ").color(NamedTextColor.DARK_GRAY))
                .append(Component.text(victim.getName()).color(NamedTextColor.RED));

        String description;

        if (damageType == DamageType.DROWN) {
            description = " drowned.";
        } else if (damageType == DamageType.FALLING_ANVIL) {
            description = " was squashed.";
        } else if (damageType == DamageType.EXPLOSION) {
            description = " exploded.";
        } else if (damageType == DamageType.LAVA || damageType == DamageType.ON_FIRE || damageType == DamageType.IN_FIRE) {
            description = " burned to death.";
        } else {
            description = " died.";
        }
        return deathMessageStart.append(Component.text(description).color(NamedTextColor.WHITE));
    }
}
