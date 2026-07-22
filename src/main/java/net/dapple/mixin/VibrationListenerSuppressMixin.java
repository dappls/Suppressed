package net.dapple.mixin;

import net.dapple.exception.SoundSuppressionException;
import net.dapple.block.SoundSuppressorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.world.level.block.entity.SculkSensorBlockEntity$VibrationUser")
public abstract class VibrationListenerSuppressMixin {

    @Final
    @Shadow
    protected BlockPos blockPos;

    @Inject(method = "canReceiveVibration", at = @At("HEAD"))
    private void dapple$canRecieveVibration(ServerLevel level, BlockPos pos, Holder<@NotNull GameEvent> event, GameEvent.@Nullable Context context, CallbackInfoReturnable<Boolean> cir) {
        if (level.getBlockState(this.blockPos).getBlock() instanceof SoundSuppressorBlock && (!pos.equals(this.blockPos) || !event.is(GameEvent.BLOCK_DESTROY) && !event.is(GameEvent.BLOCK_PLACE))) {
            throw new SoundSuppressionException(this.blockPos);
        }
    }
}