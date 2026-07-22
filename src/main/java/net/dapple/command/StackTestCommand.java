package net.dapple.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.serialization.DataResult;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * /stacktest &lt;stackKb&gt; &lt;depth&gt; — runtime-configurable overflow test.
 *
 * <p>{@code -Xss} is fixed at JVM launch and can't be changed live, but a thread's
 * stack size is chosen when the thread is created. So this builds a {@code depth}-nested
 * shulker and runs the real item-codec encode on a fresh thread whose stack size you
 * pass in-game — letting you dial the tolerance without touching build.gradle or a restart.
 * The overflow is contained on that thread, so it reports the result instead of crashing
 * the server. Op-gated.
 */
public class StackTestCommand {

    // Unique tag per run so the shared EncoderCache can't short-circuit a previous attempt.
    private static final AtomicInteger UNIQ = new AtomicInteger();

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(
                        Commands.literal("stacktest")
                                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                                .then(Commands.argument("stackKb", IntegerArgumentType.integer(16, 32768))
                                        .then(Commands.argument("depth", IntegerArgumentType.integer(1, 100000))
                                                .executes(ctx -> run(
                                                        ctx.getSource(),
                                                        IntegerArgumentType.getInteger(ctx, "stackKb"),
                                                        IntegerArgumentType.getInteger(ctx, "depth")))))));
    }

    private static int run(CommandSourceStack source, int stackKb, int depth) {
        RegistryOps<Tag> ops = source.getServer().registryAccess().createSerializationContext(NbtOps.INSTANCE);

        // Build the depth-nested shulker, unique at the core so no cross-run cache hit.
        ItemStack item = new ItemStack(Items.SHULKER_BOX);
        item.set(DataComponents.CUSTOM_NAME, Component.literal("t" + UNIQ.incrementAndGet()));
        for (int i = 0; i < depth; i++) {
            ItemStack next = new ItemStack(Items.SHULKER_BOX);
            next.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(item)));
            item = next;
        }
        final ItemStack toEncode = item;

        AtomicReference<String> outcome = new AtomicReference<>("no result");
        // The real encode path (ItemStack.CODEC -> components -> CONTAINER -> recurse),
        // run on a thread whose stack size we picked at runtime.
        Thread t = new Thread(null, () -> {
            try {
                DataResult<Tag> r = ItemStack.CODEC.encodeStart(ops, toEncode);
                outcome.set(r.isSuccess() ? "encoded OK, no overflow" : "codec error (not an overflow)");
            } catch (StackOverflowError e) {
                outcome.set("StackOverflowError (~" + e.getStackTrace().length + " frames captured)");
            } catch (Throwable e) {
                outcome.set(e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }, "dapple-stacktest", stackKb * 1024L);

        t.start();
        try {
            t.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            source.sendFailure(Component.literal("stacktest interrupted"));
            return 0;
        }

        source.sendSuccess(() -> Component.literal(
                "stacktest depth=" + depth + " stack=" + stackKb + "KB -> " + outcome.get()), false);
        return 1;
    }
}
