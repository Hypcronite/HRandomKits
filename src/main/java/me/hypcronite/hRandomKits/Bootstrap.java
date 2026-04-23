package me.hypcronite.hRandomKits;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import me.hypcronite.hRandomKits.commands.KitCommand;
import me.hypcronite.hRandomKits.commands.RandomKitsCommand;
import me.hypcronite.hRandomKits.commands.SpawnCommand;
import me.hypcronite.hRandomKits.commands.TestCommand;

public class Bootstrap implements PluginBootstrap {

    @Override
    public void bootstrap(BootstrapContext context) {
        context.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, commands -> {

            LiteralCommandNode<CommandSourceStack> kitCommand = KitCommand.createCommand();
            LiteralCommandNode<CommandSourceStack> randomKitsCommand = RandomKitsCommand.createCommand();
            LiteralCommandNode<CommandSourceStack> spawnCommand = SpawnCommand.createCommand();
            LiteralCommandNode<CommandSourceStack> testCommand = TestCommand.createCommand();

            commands.registrar().register(kitCommand);
            commands.registrar().register(randomKitsCommand);
            commands.registrar().register(spawnCommand);
            commands.registrar().register(testCommand);
        });
    }

}
