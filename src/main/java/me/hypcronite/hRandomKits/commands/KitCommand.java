package me.hypcronite.hRandomKits.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import me.hypcronite.hRandomKits.Plugin;
import me.hypcronite.hRandomKits.other.Kit;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class KitCommand {

    public static LiteralCommandNode<CommandSourceStack> createCommand() {
        return Commands.literal("kit")
                .requires(sender -> sender.getSender().hasPermission("hrandomkits.kit"))
                .executes(KitCommand::runKitLogic)
                .build();
    }

    private static int runKitLogic(CommandContext<CommandSourceStack> ctx) {
        CommandSender sender = ctx.getSource().getSender();
        Entity executor = ctx.getSource().getExecutor();

        if (!(executor instanceof Player player)) {
            sender.sendPlainMessage("Only players can equip a kit.");
            return Command.SINGLE_SUCCESS;
        }

        if (!(player.getWorld() == Plugin.getWorld())) {
            player.sendMessage(Component.text("This command only works in the Random Kits game.").color(NamedTextColor.RED));
            return Command.SINGLE_SUCCESS;
        }

        Kit.equip(player);
        TextComponent text = Component.text("Fresh kit equipped!")
                .color(NamedTextColor.YELLOW);

        player.sendMessage(text);
        return Command.SINGLE_SUCCESS;
    }
}
