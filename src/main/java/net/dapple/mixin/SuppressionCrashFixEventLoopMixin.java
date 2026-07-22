package net.dapple.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.dapple.command.ToggleCommand;
import net.dapple.exception.CCEBoxException;
import net.dapple.exception.EntityIdException;
import net.dapple.exception.SoundSuppressionException;
import net.dapple.SoundSuppressor;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ReentrantBlockableEventLoop.class)
public abstract class SuppressionCrashFixEventLoopMixin<R extends Runnable> {
    @WrapOperation(method = "doRunTask", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/util/thread/BlockableEventLoop;doRunTask(Ljava/lang/Runnable;)V"))
    private void dapple$doRunTask(ReentrantBlockableEventLoop<@NotNull R> self, R task, Operation<Void> original) {
        try {
            original.call(self, task);
        } catch (Throwable t) {
            if (!ToggleCommand.suppressionCrashWrapper) {
                throw t;
            }
            boolean suppress =
                    SoundSuppressionException.extractInCauses(t) != null
                            || EntityIdException.extractInCauses(t) != null
                            || CCEBoxException.extractInCauses(t) != null;

            if (!suppress) {
                throw t;
            }

            SoundSuppressor.LOGGER.warn("Suppressed async task crash");
        }
    }
}
