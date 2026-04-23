package me.hypcronite.hRandomKits.listeners;

import me.hypcronite.hRandomKits.Plugin;
import me.hypcronite.hRandomKits.arena.Arena;
import me.hypcronite.hRandomKits.playerdata.PlayerData;
import me.hypcronite.hRandomKits.playerdata.PlayerDataManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.projectiles.ProjectileSource;

public class DamageListener implements Listener {

    Plugin plugin;
    Arena arena;
    World world;
    TextComponent message;

    public DamageListener(Arena arena, Plugin plugin, World world) {
        this.arena = arena;
        this.plugin = plugin;
        this.world = world;
        this.message = Component.text("You are now in combat.").color(NamedTextColor.YELLOW);
    }

    @EventHandler (ignoreCancelled = true)
    public void onEntityDamageEvent(EntityDamageEvent e) {
        Entity entity = e.getEntity();
        Location location = entity.getLocation();

        if (location.getWorld() != world) {
            return;
        }

        if (!arena.withinArena(location)) {
            e.setCancelled(true);
            if (e instanceof EntityDamageByEntityEvent event) {
                if (event.getDamager() instanceof Player attacker) {
                    attacker.sendMessage(BlockListeners.getMessage());
                }
            }
            return;
        }

        Entity eVictim = e.getEntity();
        if (!(eVictim instanceof Player victim)) {
            return;
        }

        PlayerData victimData = PlayerDataManager.getPlayerData(victim);

        if (!victimData.inCombat()) {
            if (e.getCause() == EntityDamageEvent.DamageCause.FALL) {
                e.setCancelled(true);
                return;
            }
            victim.sendMessage(message);
        }
        if (e.getCause() != EntityDamageEvent.DamageCause.FALL) {
            victimData.startCombatTag();
        }

        if (e instanceof EntityDamageByEntityEvent event) {
            Entity eAttacker = event.getDamager();
            if (eAttacker instanceof Player attacker) {

                startCombat(victim, attacker);

            } else if (eAttacker instanceof Projectile arrow) {
                ProjectileSource source = arrow.getShooter();
                if (source instanceof Player attacker) {

                    startCombat(victim, attacker);

                }
            }
        }
    }

    private void startCombat(Player victim, Player attacker) {
        if (victim != attacker) {
            PlayerData victimData = PlayerDataManager.getPlayerData(victim);
            victimData.setAttacker(attacker);

            PlayerData attackerData = PlayerDataManager.getPlayerData(attacker);

            if (!attackerData.inCombat()) {
                attacker.sendMessage(message);
            }
            attackerData.startCombatTag();
        }

    }
}
