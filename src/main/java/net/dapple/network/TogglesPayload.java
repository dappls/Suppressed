package net.dapple.network;

import net.dapple.SoundSuppressor;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;


public record TogglesPayload(boolean blockEntitySwapping, boolean suppressionCrashWrapper,
                             boolean allowCollisions, boolean animate) implements CustomPacketPayload {

    public static final Type<@NotNull TogglesPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(SoundSuppressor.MOD_ID, "toggles"));

    public static final StreamCodec<@NotNull RegistryFriendlyByteBuf, @NotNull TogglesPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, TogglesPayload::blockEntitySwapping,
            ByteBufCodecs.BOOL, TogglesPayload::suppressionCrashWrapper,
            ByteBufCodecs.BOOL, TogglesPayload::allowCollisions,
            ByteBufCodecs.BOOL, TogglesPayload::animate,
            TogglesPayload::new);

    @Override
    public @NotNull Type<@NotNull TogglesPayload> type() {
        return TYPE;
    }
}
