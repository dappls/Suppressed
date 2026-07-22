package net.dapple.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.dapple.mixin.EntityCounterAccessor;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class EidCommand {
    private static final double REACH = 32.0;

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, _, _) ->
                dispatcher.register(Commands.literal("eid").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("show")
                                .executes(ctx -> {
                                    int current = EntityCounterAccessor.getEntityCounter().get();
                                    ctx.getSource().sendSuccess(() -> Component.literal(
                                            "entity_id counter is at " + current), false);
                                    return current;
                                }))
                        .then(Commands.literal("set")
                                .then(Commands.argument("value", IntegerArgumentType.integer(0))
                                        .executes(ctx -> {
                                            int value = IntegerArgumentType.getInteger(ctx, "value");
                                            EntityCounterAccessor.getEntityCounter().set(value);
                                            ctx.getSource().sendSuccess(() -> Component.literal(
                                                    "entity_id counter set to " + value), true);
                                            return value;
                                        })))
                        .then(Commands.literal("get")
                                .executes(EidCommand::getLookedAtEntity))));

    }

    private static int getLookedAtEntity(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        Entity target = pickEntity(player);
        if (target == null) {
            ctx.getSource().sendFailure(Component.literal("Not looking at any entity (within " + (int) REACH + " blocks)"));
            return 0;
        }
        int id = target.getId();
        ctx.getSource().sendSuccess(() -> Component.literal(
                target.getType().getDescription().getString() + " has entity_id " + id), false);
        return id;
    }

    private static Entity pickEntity(ServerPlayer player) {
        Vec3 view = player.getViewVector(1.0F);
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(view.scale(REACH));
        AABB search = player.getBoundingBox().expandTowards(view.scale(REACH)).inflate(1.0);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(
                player.level(), player, eye, end, search, e -> !e.isSpectator() && e.isPickable(), 0.3F);
        return hit != null ? hit.getEntity() : null;
    }
}
