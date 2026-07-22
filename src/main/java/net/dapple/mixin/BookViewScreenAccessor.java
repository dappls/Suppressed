package net.dapple.mixin;

import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes the book screen's current page so the guidebook can remember it. */
@Mixin(BookViewScreen.class)
public interface BookViewScreenAccessor {

    @Accessor("currentPage")
    int dapple$getCurrentPage();
}
