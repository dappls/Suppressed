package net.dapple.command;

import com.mojang.authlib.minecraft.client.MinecraftClient;
import net.dapple.network.LocalPlayerDataAccess;
import net.dapple.network.ModNetworking;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public class ToggleCommand {

    public static boolean blockEntitySwapping = false;
    public static boolean suppressionCrashWrapper = true;
    public static boolean allowCollisions = true;
    public static boolean animate = true;

    // Keys identifying each toggle, shared by the guidebook's click-to-toggle links.
    public static final String KEY_BLOCK_ENTITY_SWAPPING = "block_entity_swapping";
    public static final String KEY_CRASH_FIX = "crash_fix";
    public static final String KEY_ENTITY_ID_OVERFLOW = "entity_id_overflow";
    public static final String KEY_ANIMATE = "animate";

    /** The {@code /toggle} subcommand literal for a key, or null if unknown. */
    @Nullable
    public static String subcommand(String key) {
        return switch (key) {
            case KEY_BLOCK_ENTITY_SWAPPING -> "tileEntitySwapping";
            case KEY_CRASH_FIX -> "crashFix";
            case KEY_ENTITY_ID_OVERFLOW -> "entityIdOverflow";
            case KEY_ANIMATE -> "animate";
            default -> null;
        };
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, _, _) ->
                dispatcher.register(
                        Commands.literal("toggle")
                                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                                .then(Commands.literal("tileEntitySwapping")
                                        .executes(ctx -> {
                                            blockEntitySwapping = !blockEntitySwapping;

                                            ctx.getSource().sendSuccess(
                                                    () -> Component.literal(
                                                            blockEntitySwapping
                                                                    ? "Block entity swapping: old version"
                                                                    : "Block entity swapping: newest version"
                                                    ),
                                                    true
                                            );
                                            sync(ctx.getSource());
                                            return 1;
                                        })
                                )

                                .then(Commands.literal("crashFix")
                                        .executes(ctx -> {
                                            suppressionCrashWrapper = !suppressionCrashWrapper;

                                            ctx.getSource().sendSuccess(
                                                    () -> Component.literal(
                                                            suppressionCrashWrapper
                                                                    ? "Crash wrapper enabled"
                                                                    : "Crash wrapper disabled"
                                                    ),
                                                    true
                                            );
                                            sync(ctx.getSource());
                                            return 1;
                                        })
                                )
                                .then(Commands.literal("entityIdOverflow")
                                        .executes(ctx -> {
                                            allowCollisions = !allowCollisions;
                                            ctx.getSource().sendSuccess(() -> Component.literal(
                                                    allowCollisions
                                                            ? "entity_id collision guard DISABLED — lowered counters can reuse live ids"
                                                            : "entity_id collision guard enabled — ids in use will be skipped"), true);
                                            sync(ctx.getSource());
                                            return allowCollisions ? 1 : 0;
                                        }))
                                .then(Commands.literal("animate")
                                        .executes(ctx -> {
                                            animate = !animate;

                                            ctx.getSource().sendSuccess(
                                                    () -> Component.literal(
                                                            animate
                                                                    ? "CCE suppressor animation enabled"
                                                                    : "CCE suppressor animation disabled"
                                                    ),
                                                    true
                                            );
                                            sync(ctx.getSource());
                                            return 1;
                                        })
                                )
                ));
    }

    /** Push the new toggle state to every client so open guidebooks refresh. */
    private static void sync(CommandSourceStack source) {
        ModNetworking.broadcast(source.getServer());
    }
}