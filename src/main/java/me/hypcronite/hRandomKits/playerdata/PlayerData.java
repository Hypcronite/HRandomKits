package me.hypcronite.hRandomKits.playerdata;

import me.hypcronite.hRandomKits.Plugin;
import org.bukkit.Server;
import org.bukkit.entity.Player;

import javax.annotation.Nullable;

public class PlayerData {

    private boolean editMode;
    private int combatTag;
    private final int combatTagLength;
    private final Plugin plugin;
    private final Server server;
    private Player attacker;

    public PlayerData() {
        this.editMode = false;
        this.plugin = Plugin.getPlugin();
        this.combatTagLength = this.plugin.getConfig().getInt("arena.combat-timer");
        this.combatTag = -(this.combatTagLength * 20);
        this.server = this.plugin.getServer();
        this.attacker = null;
    }

    public boolean getEditMode() {
        return editMode;
    }

    public void setEditMode(boolean bool) {
        editMode = bool;
    }

    public void setAttacker(@Nullable Player player) {
        this.attacker = player;
    }

    public Player getAttacker() {
        return this.attacker;
    }

    public float getCombatTimer() {
        int currentTick = this.server.getCurrentTick();
        return (float) (this.combatTagLength - ((currentTick - this.combatTag) * 0.05));
    }

    public void startCombatTag() {
        this.combatTag = server.getCurrentTick();
    }

    public void stopCombatTag(boolean showMessage) {
        int currentTick = this.server.getCurrentTick();

        this.combatTag = currentTick - (this.combatTagLength * 20);
        if (showMessage) {
            this.combatTag++;
        }
    }

    public boolean inCombat() {
        int currentTick = this.server.getCurrentTick();
        return (currentTick - this.combatTag <= 20 * this.combatTagLength);
    }
}
