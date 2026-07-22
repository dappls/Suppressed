package net.dapple.mixin;

import net.dapple.client.GuidebookScreen;
import net.dapple.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.CommonListenerCookie;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundOpenBookPacket;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Opens the guidebook through {@link GuidebookScreen} instead of the plain
 * vanilla book screen, so its pages reflect the live toggle state and a
 * toggle-sync packet can refresh the open screen. Opened through the player's
 * own client handle, mirroring vanilla's openItemGui.
 */

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin extends ClientCommonPacketListenerImpl {

    private ClientPacketListenerMixin(Minecraft minecraft, Connection connection, CommonListenerCookie cookie) {super(minecraft, connection, cookie);}

    @Inject(
            method = "handleOpenBook",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/inventory/BookViewScreen$BookAccess;fromItem(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/client/gui/screens/inventory/BookViewScreen$BookAccess;"
            ),
            cancellable = true
    )
    private void suppressed$handleOpenBook(ClientboundOpenBookPacket packet, CallbackInfo ci) {
        ItemStack held = minecraft.player.getItemInHand(packet.getHand());

        if (held.is(ModItems.GUIDEBOOK)) {
            minecraft.gui.setScreen(new GuidebookScreen());
            ci.cancel();
        }
    }
}
