package net.dapple.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.dapple.command.ToggleCommand;
import net.dapple.exception.CCEBoxException;
import net.dapple.exception.EntityIdException;
import net.dapple.exception.SoundSuppressionException;
import net.dapple.SoundSuppressor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.BooleanSupplier;

@Mixin(MinecraftServer.class)
public abstract class SuppressionCrashFixServerMixin {

    @WrapOperation(
            method = "tickChildren",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;tick(Ljava/util/function/BooleanSupplier;)V"
            )
    )
    private void dapple$tickChildren(
            ServerLevel level,
            BooleanSupplier haveTime,
            Operation<Void> original
    )  {
        try {
            original.call(level, haveTime);
        } catch (Throwable throwable) {
            if (!ToggleCommand.suppressionCrashWrapper) {
                throw throwable;
            }

            SoundSuppressionException soundException =
                    SoundSuppressionException.extractInCauses(throwable);

            if (soundException != null) {
                SoundSuppressor.LOGGER.warn(
                        "Suppressed sound suppression crash in {} at {}",
                        level.dimension(),
                        soundException.pos != null
                                ? soundException.pos.toShortString()
                                : "unknown position"
                );
                return;
            }

            EntityIdException entityException =
                    EntityIdException.extractInCauses(throwable);

            if (entityException != null) {
                SoundSuppressor.LOGGER.warn(
                        "Suppressed entity ID crash in {}",
                        level.dimension()
                );
                return;
            }

            CCEBoxException cceBoxException =
                    CCEBoxException.extractInCauses(throwable);
            if (cceBoxException != null) {
                SoundSuppressor.LOGGER.warn(
                        "Suppressed CCE crash in {}",
                        level.dimension()
                );
            }

            throw throwable;
        }
    }


    @WrapOperation(
            method = "tickServer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/MinecraftServer;tickChildren(Ljava/util/function/BooleanSupplier;)V"
            )
    )
    private void dapple$tickServer(
            MinecraftServer server,
            BooleanSupplier haveTime,
            Operation<Void> original
    ) {
        try {
            original.call(server, haveTime);

        } catch (Throwable throwable) {

            if (!ToggleCommand.suppressionCrashWrapper) {
                throw throwable;
            }

            SoundSuppressionException soundException =
                    SoundSuppressionException.extractInCauses(throwable);

            if (soundException != null) {
                SoundSuppressor.LOGGER.warn(
                        "Suppressed sound suppression crash at {}",
                        soundException.pos != null
                                ? soundException.pos.toShortString()
                                : "unknown position"
                );
                return;
            }

            EntityIdException entityIdException =
                    EntityIdException.extractInCauses(throwable);

            if (entityIdException != null) {
                SoundSuppressor.LOGGER.warn(
                        "Suppressed entity ID crash"
                );
                return;
            }

            CCEBoxException cceBoxException =
                    CCEBoxException.extractInCauses(throwable);

            if (cceBoxException != null) {
                SoundSuppressor.LOGGER.warn(
                        "Suppressed CCE crash at {}",
                        cceBoxException.getPos() != null
                                ? cceBoxException.getPos().toShortString()
                                : "unknown position"
                );
                return;
            }

            throw throwable;
        }
    }


}
