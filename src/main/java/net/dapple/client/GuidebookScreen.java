package net.dapple.client;


import java.util.Objects;

import net.dapple.SoundSuppressor;
import net.dapple.item.ModItems;
import net.dapple.mixin.BookViewScreenAccessor;
import net.dapple.network.BookPagePayload;
import net.dapple.network.LocalPlayerDataAccess;
import net.dapple.network.ModAttachments;
import net.dapple.network.ToggleRequestPayload;
import net.dapple.network.TogglesPayload;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.resources.Identifier;

/**
 * The guidebook's reader screen. A marker subclass of the vanilla book screen
 * so a toggle-sync packet can recognise an open guide and update it. Pages are
 * built from {@link ClientToggles}, so the Toggles page always shows the live
 * global command state.
 */
public class GuidebookScreen extends BookViewScreen {

    // Custom book background, swapped in for BOOK_LOCATION by BookViewScreenMixin.
    // Same layout as vanilla book.png: 256x256 image, book art in the top-left 192x192.
    public static final Identifier BOOK_TEXTURE =
            Identifier.fromNamespaceAndPath(SoundSuppressor.MOD_ID, "textures/item/tutorial_book.png");

    public GuidebookScreen() {
        super(liveAccess(Minecraft.getInstance().player));
        System.out.println("Constructed " + System.identityHashCode(this));
    }

    private static BookAccess liveAccess(LocalPlayer localPlayer) {
        TogglesPayload data = Objects.requireNonNull(
                ((LocalPlayerDataAccess) localPlayer).dapple$getBookData()
        );
        return new BookAccess(ModItems.guidePages(
                true,
                data.blockEntitySwapping(),
                data.suppressionCrashWrapper(),
                data.allowCollisions(),
                data.animate()));
    }

    // Clicking an on/off link sends a toggle request to the server without
    // closing the book (unlike a run_command link); the resulting sync refreshes
    // this open screen in place.
    @Override
    protected boolean handleClickEvent(ClickEvent event) {
        if (event instanceof ClickEvent.Custom custom
                && custom.id().getNamespace().equals(SoundSuppressor.MOD_ID)) {
            ClientPlayNetworking.send(new ToggleRequestPayload(custom.id().getPath()));
            return true;
        }
        return super.handleClickEvent(event);
    }
    private boolean pageRestored;

    // Restore the page the player was last on when the guide reopens (read from
    // the synced, save-persisted attachment). Guarded so a window resize (which
    // re-runs init) doesn't snap back off the current page.
    @Override
    protected void init() {
        super.init();
        if (!pageRestored) {
            pageRestored = true;
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null) {
                setPage(((AttachmentTarget) player).getAttachedOrElse(ModAttachments.BOOK_PAGE, 0));
            }
        }
    }

    // Tell the server the page we closed on so it persists it in the player's save
    // data (and syncs it back). The guide always reopens via a server packet, so
    // the stored page is up to date by the next open.
    @Override
    public void removed() {
        if (Minecraft.getInstance().player != null) {
            int page = ((BookViewScreenAccessor) (Object) this).dapple$getCurrentPage();
            ClientPlayNetworking.send(new BookPagePayload(page));
        }
        super.removed();
    }

    /**
     * React to a toggle sync: refresh an open guide in place (someone else
     * toggled while you read), or reopen one you just closed to run the command.
     */
    public static void onTogglesUpdated(TogglesPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer localPlayer = minecraft.player;
        Screen current = minecraft.gui.screen();
        if (localPlayer != null) {
            ((LocalPlayerDataAccess) localPlayer).dapple$setBookData(payload);
        }
        if (current instanceof GuidebookScreen screen) {
            screen.setBookAccess(liveAccess(localPlayer));
        }
    }
}
