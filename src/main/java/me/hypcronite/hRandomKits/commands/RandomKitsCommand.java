package me.hypcronite.hRandomKits.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import me.hypcronite.hRandomKits.Plugin;
import me.hypcronite.hRandomKits.arena.Arena;
import me.hypcronite.hRandomKits.playerdata.PlayerData;
import me.hypcronite.hRandomKits.playerdata.PlayerDataManager;
import me.hypcronite.hRandomKits.spawn.Spawn;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import javax.inject.Named;

public class RandomKitsCommand {

    public static LiteralCommandNode<CommandSourceStack> createCommand() {
        return Commands.literal("randomkits")
                .requires(sender -> sender.getSender().hasPermission("hrandomkits.admin"))
                .then(Commands.literal("editmode")
                        .executes(RandomKitsCommand::runEditModeLogic)
                )
                .then(Commands.literal("arena")
                        .then(Commands.literal("setcorner")
                                .then(Commands.argument("corner", IntegerArgumentType.integer(1, 2))
                                        .then(Commands.argument("x", IntegerArgumentType.integer())
                                                .then(Commands.argument("y", IntegerArgumentType.integer())
                                                        .then(Commands.argument("z", IntegerArgumentType.integer())
                                                                .executes(RandomKitsCommand::runSetCornerLogic)
                                                        )
                                                )

                                        )
                                )
                        )
                        .then(Commands.literal("reset")
                                .executes(RandomKitsCommand::runResetArenaLogic)
                        )
                        .then(Commands.literal("setholecorner")
                                .then(Commands.argument("corner", IntegerArgumentType.integer(1, 2))
                                        .then(Commands.argument("x", IntegerArgumentType.integer())
                                                .then(Commands.argument("y", IntegerArgumentType.integer())
                                                        .then(Commands.argument("z", IntegerArgumentType.integer())
                                                                .executes(RandomKitsCommand::runSetHoleCornerLogic)
                                                        )
                                                )

                                        )
                                )
                        )
                        .then(Commands.literal("setheightlimit")
                                .then(Commands.argument("height limit", IntegerArgumentType.integer())
                                        .executes(RandomKitsCommand::runSetHeightLimitLogic)))
                )
                .then(Commands.literal("setspawn")
                        .executes(RandomKitsCommand::runSetSpawnLogic))
                .build();
    }

    private static int runEditModeLogic(CommandContext<CommandSourceStack> ctx) {
        CommandSender sender = ctx.getSource().getSender();

        if (!(sender instanceof Player player)) {
            sender.sendPlainMessage("Only players can toggle edit mode.");
            return Command.SINGLE_SUCCESS;
        }

        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        if (playerData.getEditMode()) {
            playerData.setEditMode(false);
            player.sendMessage(Component.text("Disabled ").color(NamedTextColor.YELLOW)
                    .append(Component.text("Edit Mode").color(NamedTextColor.GOLD))
                    .append(Component.text(".").color(NamedTextColor.YELLOW)));
        } else {
            playerData.setEditMode(true);
            player.sendMessage(Component.text("Enabled ").color(NamedTextColor.YELLOW)
                    .append(Component.text("Edit Mode").color(NamedTextColor.GOLD))
                    .append(Component.text(".").color(NamedTextColor.YELLOW)));
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int runSetCornerLogic(CommandContext<CommandSourceStack> ctx) {
        CommandSender sender = ctx.getSource().getSender();

        if (!(sender instanceof Player player)) {
            sender.sendPlainMessage("Only players can configure the arena location.");
            return Command.SINGLE_SUCCESS;
        }

        int corner = IntegerArgumentType.getInteger(ctx, "corner");
        int x = IntegerArgumentType.getInteger(ctx, "x");
        int y = IntegerArgumentType.getInteger(ctx, "y");
        int z = IntegerArgumentType.getInteger(ctx, "z");

        Location location = new Location(player.getWorld(), x, y, z);

        TextComponent message = Component.text("Set corner ").color(NamedTextColor.YELLOW)
                .append(Component.text(corner).color(NamedTextColor.GOLD))
                .append(Component.text(" to coordinates: ").color(NamedTextColor.YELLOW))
                .append(Component.text(x + ", " + y + ", " + z).color(NamedTextColor.GOLD));

        sender.sendMessage(message);

        Plugin plugin = Plugin.getPlugin();
        plugin.getConfig().set("arena.location.corner-" + corner, location);

        Arena arena = Plugin.getArena();
        arena.loadArenaAttributes();

        return Command.SINGLE_SUCCESS;
    }

    private static int runSetHoleCornerLogic(CommandContext<CommandSourceStack> ctx) {
        CommandSender sender = ctx.getSource().getSender();

        if (!(sender instanceof Player player)) {
            sender.sendPlainMessage("Only players can configure the arena hole location.");
            return Command.SINGLE_SUCCESS;
        }

        int corner = IntegerArgumentType.getInteger(ctx, "corner");
        int x = IntegerArgumentType.getInteger(ctx, "x");
        int y = IntegerArgumentType.getInteger(ctx, "y");
        int z = IntegerArgumentType.getInteger(ctx, "z");

        Location location = new Location(player.getWorld(), x, y, z);

        TextComponent message = Component.text("Set hole corner ").color(NamedTextColor.YELLOW)
                .append(Component.text(corner).color(NamedTextColor.GOLD))
                .append(Component.text(" to coordinates: ").color(NamedTextColor.YELLOW))
                .append(Component.text(x + ", " + y + ", " + z).color(NamedTextColor.GOLD));

        sender.sendMessage(message);

        Plugin plugin = Plugin.getPlugin();
        plugin.getConfig().set("arena.location.hole-corner-" + corner, location);

        Arena arena = Plugin.getArena();
        arena.loadArenaAttributes();

        return Command.SINGLE_SUCCESS;
    }

    private static int runResetArenaLogic(CommandContext<CommandSourceStack> ctx) {

        Arena arena = Plugin.getArena();
        arena.setResetTimer(11);

        return Command.SINGLE_SUCCESS;
    }

    private static int runSetHeightLimitLogic(CommandContext<CommandSourceStack> ctx) {

        CommandSender sender = ctx.getSource().getSender();

        Plugin plugin = Plugin.getPlugin();
        Arena arena = Plugin.getArena();
        int heightLimit = IntegerArgumentType.getInteger(ctx, "height limit");

        arena.setHeightLimit(heightLimit);


        TextComponent message = Component.text("Set height limit to ").color(NamedTextColor.YELLOW)
                .append(Component.text(heightLimit).color(NamedTextColor.GOLD))
                .append(Component.text(".").color(NamedTextColor.YELLOW));

        sender.sendMessage(message);

        return Command.SINGLE_SUCCESS;
    }

    private static int runSetSpawnLogic(CommandContext<CommandSourceStack> ctx) {
        CommandSender sender = ctx.getSource().getSender();

        if (!(sender instanceof Player player)) {
            sender.sendPlainMessage("Only players can set the spawn.");
            return Command.SINGLE_SUCCESS;
        }

        Spawn spawn = Plugin.getSpawn();
        Location loc = player.getLocation();

        spawn.setSpawnLocation(loc);

        TextComponent message = Component.text("Set spawn to coordinates: ").color(NamedTextColor.YELLOW)
                .append(Component.text(loc.x() + ", " + loc.y() + ", " + ", " + loc.z() + ". Pitch: " + loc.getPitch() + ". Yaw: " + loc.getYaw() + ".").color(NamedTextColor.GOLD));

        player.sendMessage(message);

        return Command.SINGLE_SUCCESS;
    }
}
