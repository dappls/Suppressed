package net.dapple.mixin;


import net.dapple.command.ToggleCommand;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntity.class)
public class BlockEntityMixin {

    @Inject(method = "validateBlockState", at = @At("HEAD"), cancellable = true)
    private void validateBlockState(BlockState blockState, CallbackInfo ci) {
        if(ToggleCommand.blockEntitySwapping) {
            ci.cancel();
        }
    }
}
