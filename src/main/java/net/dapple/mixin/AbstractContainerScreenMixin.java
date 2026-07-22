package net.dapple.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.dapple.ItemRenderContext;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(AbstractContainerScreen.class)
public class AbstractContainerScreenMixin {
    @WrapMethod(method = "extractFloatingItem")
    private void dapple$extractFloatingItem(
            GuiGraphicsExtractor graphics,
            ItemStack carried,
            int x,
            int y,
            String itemCount,
            Operation<Void> original
    ) {
        ItemRenderContext.renderingCursor = true;

        try {
            original.call(graphics, carried, x, y, itemCount);
        } finally {
            ItemRenderContext.renderingCursor = false;
        }
    }

}
