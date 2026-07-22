package net.dapple.network;

import net.dapple.SoundSuppressor;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public record ToggleRequestPayload(String key) implements CustomPacketPayload {

    public static final Type<@NotNull ToggleRequestPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(SoundSuppressor.MOD_ID, "toggle_request"));

    public static final StreamCodec<@NotNull RegistryFriendlyByteBuf, @NotNull ToggleRequestPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ToggleRequestPayload::key,
            ToggleRequestPayload::new);

    @Override
    public @NotNull Type<@NotNull ToggleRequestPayload> type() {
        return TYPE;
    }
}
