package net.dapple.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.dapple.command.ToggleCommand;
import net.dapple.exception.CCEBoxException;
import net.dapple.exception.EntityIdException;
import net.dapple.exception.SoundSuppressionException;
import net.dapple.SoundSuppressor;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class SuppressionCrashFixPlayerMixin {

    @Inject(
            method = "doTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/CrashReport;forThrowable(Ljava/lang/Throwable;Ljava/lang/String;)Lnet/minecraft/CrashReport;"
            ),
            cancellable = true
    )
    private void dapple$doTick(CallbackInfo ci, @Local(name = "t") Throwable t) {
        if (!ToggleCommand.suppressionCrashWrapper) {
            return;
        }

        SoundSuppressionException soundException =
                SoundSuppressionException.extractInCauses(t);

        if (soundException != null) {
            SoundSuppressor.LOGGER.warn(
                    "Suppressed sound suppression crash while ticking player at {}",
                    soundException.pos != null
                            ? soundException.pos.toShortString()
                            : "unknown position"
            );

            ci.cancel();
            return;
        }

        EntityIdException entityException =
                EntityIdException.extractInCauses(t);

        if (entityException != null) {
            SoundSuppressor.LOGGER.warn(
                    "Suppressed entity ID crash while ticking player"
            );

            ci.cancel();
        }

        CCEBoxException cceBoxException =
                CCEBoxException.extractInCauses(t);
        if (cceBoxException != null) {
            SoundSuppressor.LOGGER.warn(
                    "Suppressed CCE while ticking player"
            );
        }
    }
}
