package net.dapple.mixin;



import net.dapple.network.LocalPlayerDataAccess;
import net.dapple.network.TogglesPayload;
import net.minecraft.client.player.LocalPlayer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin implements LocalPlayerDataAccess {

    @Unique
    @Nullable
    private TogglesPayload dapple$bookData;

    @Override
    public TogglesPayload dapple$getBookData() {
        return dapple$bookData;
    }

    @Override
    public void dapple$setBookData(@Nullable TogglesPayload data) {
        this.dapple$bookData = data;
    }
}
