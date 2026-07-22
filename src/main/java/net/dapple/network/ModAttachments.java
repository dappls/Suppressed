package net.dapple.network;

import com.mojang.serialization.Codec;
import net.dapple.SoundSuppressor;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public final class ModAttachments {

    public static final AttachmentType<@NotNull Integer> BOOK_PAGE = AttachmentRegistry.<Integer>builder()
            .initializer(() -> 0)
            .persistent(Codec.INT)
            .syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.targetOnly())
            .copyOnDeath()
            .buildAndRegister(Identifier.fromNamespaceAndPath(SoundSuppressor.MOD_ID, "book_page"));

    private ModAttachments() {
    }

    public static void register() {
    }
}
