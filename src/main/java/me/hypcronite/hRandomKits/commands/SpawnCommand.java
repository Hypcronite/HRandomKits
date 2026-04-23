package me.hypcronite.hRandomKits.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import me.hypcronite.hRandomKits.Plugin;
import me.hypcronite.hRandomKits.playerdata.PlayerData;
import me.hypcronite.hRandomKits.playerdata.PlayerDataManager;
import me.hypcronite.hRandomKits.spawn.Spawn;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class SpawnCommand {

    public static LiteralCommandNode<CommandSourceStack> createCommand() {
        return Commands.literal("spawn")
                .executes(SpawnCommand::runSpawnLogic)
                .build();
    }

    private static int runSpawnLogic(CommandContext<CommandSourceStack> ctx) {
        CommandSender sender = ctx.getSource().getSender();
        Entity executor = ctx.getSource().getExecutor();

        if (!(executor instanceof Player player)) {
            sender.sendPlainMessage("Only players go to spawn.");
            return Command.SINGLE_SUCCESS;
        }

        if (!(player.getWorld() == Plugin.getWorld())) {
            player.sendMessage(Component.text("This command only works in the Random Kits game.").color(NamedTextColor.RED));
            return Command.SINGLE_SUCCESS;
        }

        PlayerData playerData = PlayerDataManager.getPlayerData(player);

        if (playerData.inCombat()) {
            player.sendMessage(Component.text("You cannot teleport to spawn while in combat!").color(NamedTextColor.RED));
        } else {
            Spawn spawn = Plugin.getSpawn();
            spawn.sendToSpawn(player);
            player.sendMessage(Component.text("You have teleported to ").color(NamedTextColor.YELLOW)
                    .append(Component.text("Spawn").color(NamedTextColor.GOLD))
                    .append(Component.text(".").color(NamedTextColor.YELLOW)));
        }

        return Command.SINGLE_SUCCESS;
    }

}
