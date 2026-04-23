package me.hypcronite.hRandomKits.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import me.hypcronite.hRandomKits.Plugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class TestCommand {

    private static Plugin plugin;

    public static LiteralCommandNode<CommandSourceStack> createCommand() {
        return Commands.literal("test")
                .requires(sender -> sender.getSender().hasPermission("hrandomkits.admin"))
                .then(Commands.argument("gradientMin", IntegerArgumentType.integer())
                        .then(Commands.argument("gradientMax", IntegerArgumentType.integer())
                                .then(Commands.argument("width", IntegerArgumentType.integer())
                                        .executes(TestCommand::test)
                                )
                        )
                )
                .build();
    }

    private static int test(CommandContext<CommandSourceStack> ctx) {
        CommandSender sender = ctx.getSource().getSender();
        Entity executor = ctx.getSource().getExecutor();

        if (!(executor instanceof Player player)) {
            sender.sendPlainMessage("Only players can run /test.");
            return Command.SINGLE_SUCCESS;
        }

        plugin = Plugin.getPlugin();

        Location playerLoc = player.getLocation().getBlock().getLocation();
        Location bottomLeft = new Location(playerLoc.getWorld(), playerLoc.getX() - 128, playerLoc.getY() - 128, playerLoc.getZ() - 50);

        ArrayList<int[]> points = new ArrayList<>();

        Random random = new Random();
        int gradient = 0;
        int gradientMax = IntegerArgumentType.getInteger(ctx, "gradientMax");
        int gradientMin = IntegerArgumentType.getInteger(ctx, "gradientMin");
        int width = IntegerArgumentType.getInteger(ctx, "width");
        int y = 128;
        for (int x = 0; x < 64; x++) {
            int rand = random.nextInt(gradientMin, gradientMax + 1);
            if (random.nextInt(0, width) == 0) {
                if (rand > gradient) {
                    gradient++;
                } else if (rand < gradient) {
                    gradient--;
                }
                y += gradient;
                int[] point = new int[]{x, y};
                points.add(point);
            }
        }

        drawGraph(bottomLeft, points);

        return Command.SINGLE_SUCCESS;
    }

    static void drawGraph(Location baseLoc, ArrayList<int[]> points) {

        int length = points.getLast()[0] - points.getFirst()[0];
        int currentPointIndex = 0;
        int nextPointIndex = 1;
        int[] nextPoint, currentPoint;

        for (int x = 0; x < length; x++) {
            if (nextPointIndex < points.size() - 1) {
                if (points.get(nextPointIndex)[0] == x) {
                    currentPointIndex += 1;
                    nextPointIndex += 1;
                }


                nextPoint = points.get(nextPointIndex);
                currentPoint = points.get(currentPointIndex);

                int xBetweenPoints = nextPoint[0] - currentPoint[0];
                int yBetweenPonts = nextPoint[1] - currentPoint[1];
                int currentX = x - currentPoint[0];
                double y;

                y = ((double) currentX / xBetweenPoints) *
                        ((double) yBetweenPonts / xBetweenPoints)
                        + currentPoint[1];


                Location blockLoc = new Location(
                        baseLoc.getWorld(),
                        baseLoc.getX() + x,
                        baseLoc.getY() + y,
                        baseLoc.getZ()
                );

                blockLoc.getBlock().setType(Material.DIAMOND_BLOCK);

            }
        }
    }
}