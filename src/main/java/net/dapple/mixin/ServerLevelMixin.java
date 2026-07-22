package net.dapple.mixin;


import net.dapple.command.ToggleCommand;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.atomic.AtomicInteger;

@Mixin(ServerLevel.class)
public class ServerLevelMixin {
    @Shadow
    @Final
    private static AtomicInteger ENTITY_COUNTER;

    @Inject(method = "getNextEntityId", at = @At("HEAD"), cancellable = true)
    private void dapple$getNextEntityId(CallbackInfoReturnable<Integer> cir) {
        if(ToggleCommand.allowCollisions) {
            cir.setReturnValue(ENTITY_COUNTER.incrementAndGet());
        }
    }
}
