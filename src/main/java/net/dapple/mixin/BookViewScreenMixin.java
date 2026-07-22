package net.dapple.mixin;

import net.dapple.client.GuidebookScreen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Gives the guidebook its own book background. The vanilla book screen blits a
 * fixed BOOK_LOCATION texture; here we swap only that Identifier argument, and
 * only for our screen, so vanilla books are unaffected.
 */
@Mixin(BookViewScreen.class)
public abstract class BookViewScreenMixin {

    @ModifyArg(
            method = "extractBackground",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"),
            index = 1)
    private Identifier suppressed$guidebookTexture(Identifier original) {
        if ((Object) this instanceof GuidebookScreen) {
            return GuidebookScreen.BOOK_TEXTURE;
        }
        return original;
    }
}
