package net.dapple.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.List;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;

public class DeepShulkerCommand {

    private static final int MAX_DEPTH = 4096;

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, _, _) ->
                dispatcher.register(
                        Commands.literal("deepshulker")
                                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                                .then(Commands.argument("depth", IntegerArgumentType.integer(0, MAX_DEPTH))
                                        .executes(context -> {
                                            CommandSourceStack source = context.getSource();
                                            ServerLevel world = source.getLevel();
                                            BlockPos pos = BlockPos.containing(source.getPosition());
                                            int depth = IntegerArgumentType.getInteger(context, "depth");

                                            world.setBlock(pos, Blocks.SHULKER_BOX.defaultBlockState(), 3);
                                            if (!(world.getBlockEntity(pos) instanceof ShulkerBoxBlockEntity shulker)) {
                                                source.sendFailure(Component.literal("Failed to place shulker box"));
                                                return 0;
                                            }

                                            ItemStack item = new ItemStack(Items.SHULKER_BOX);
                                            for (int i = 0; i < depth; i++) {
                                                ItemStack next = new ItemStack(Items.SHULKER_BOX);
                                                next.set(
                                                        DataComponents.CONTAINER,
                                                        ItemContainerContents.fromItems(List.of(item))
                                                );
                                                item = next;
                                            }

                                            shulker.setItem(0, item);
                                            shulker.setChanged();

                                            source.sendSuccess(() -> Component.literal(
                                                    "Placed a shulker box holding an item nested " + depth + " level(s) deep"), true);
                                            return depth;
                                        }))));
    }
}
