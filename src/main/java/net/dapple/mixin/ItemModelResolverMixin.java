package net.dapple.mixin;


import net.dapple.ItemRenderContext;
import net.dapple.block.ModBlocks;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemModelResolver.class)
public class ItemModelResolverMixin {

    @Inject(
            method = "updateForTopItem",
            at = @At("TAIL")
    )
    private static void dapple$updateForTopItem(
            ItemStackRenderState output,
            ItemStack item,
            ItemDisplayContext displayContext,
            Level level,
            ItemOwner owner,
            int seed,
            CallbackInfo ci
    ) {
        if (item.is(ModBlocks.SOUND_SUPPRESSOR.asItem()) || item.is(ModBlocks.CCE_SUPPRESSOR.asItem())) {
            output.setAnimated();

            if (ItemRenderContext.renderingCursor) {
                output.setOversizedInGui(true);
            }
        }
    }
}