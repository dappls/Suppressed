package net.dapple.mixin;

import net.dapple.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(HopperBlockEntity.class)
public abstract class HopperBlockEntityMixin {

    @Inject(method = "getBlockContainer", at = @At("HEAD"), cancellable = true)
    private static void suppressed$hideCceSuppressorContainer(Level level, BlockPos pos, BlockState state,
                                                              CallbackInfoReturnable<Container> cir) {
        if (state.is(ModBlocks.CCE_SUPPRESSOR)) {
            cir.setReturnValue(null);
        }
    }
}
