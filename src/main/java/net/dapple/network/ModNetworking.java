package net.dapple.network;

import net.dapple.command.ToggleCommand;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

public final class ModNetworking {

    private ModNetworking() {
    }

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(TogglesPayload.TYPE, TogglesPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ToggleRequestPayload.TYPE, ToggleRequestPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(BookPagePayload.TYPE, BookPagePayload.CODEC);

        ServerPlayConnectionEvents.JOIN.register((handler, _, _) ->
                ServerPlayNetworking.send(handler.player, snapshot()));

        ServerPlayNetworking.registerGlobalReceiver(BookPagePayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            int page = Math.max(0, payload.page());
            context.server().execute(() ->
                    player.setAttached(ModAttachments.BOOK_PAGE, page));
        });

        ServerPlayNetworking.registerGlobalReceiver(ToggleRequestPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            MinecraftServer server = context.server();
            server.execute(() -> {
                String subcommand = ToggleCommand.subcommand(payload.key());
                if (subcommand == null) {
                    return;
                }
                server.getCommands().performPrefixedCommand(
                        player.createCommandSourceStack(), "toggle " + subcommand);
            });
        });
    }

    public static TogglesPayload snapshot() {
        return new TogglesPayload(
                ToggleCommand.blockEntitySwapping,
                ToggleCommand.suppressionCrashWrapper,
                ToggleCommand.allowCollisions,
                ToggleCommand.animate);
    }

    public static void broadcast(@Nullable MinecraftServer server) {
        if (server == null) {
            return;
        }
        TogglesPayload payload = snapshot();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(player, payload);
        }
    }
}
