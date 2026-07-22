package net.dapple.network;

import net.dapple.SoundSuppressor;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public record BookPagePayload(int page) implements CustomPacketPayload {

    public static final Type<@NotNull BookPagePayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(SoundSuppressor.MOD_ID, "set_book_page"));

    public static final StreamCodec<@NotNull RegistryFriendlyByteBuf, @NotNull BookPagePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, BookPagePayload::page,
            BookPagePayload::new);

    @Override
    public @NotNull Type<@NotNull BookPagePayload> type() {
        return TYPE;
    }
}
