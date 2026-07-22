package net.dapple.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Consumer;
import net.dapple.SoundSuppressor;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.book.BookModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.EnchantTableRenderer;
import net.minecraft.client.renderer.blockentity.ShulkerBoxRenderer;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3fc;

public record CCESuppressorItemRenderer(ShulkerBoxRenderer shulkerBoxRenderer, boolean book, BookModel bookModel,
                                        SpriteGetter sprites) implements NoDataSpecialModelRenderer {
    public static final Identifier ID =
            Identifier.fromNamespaceAndPath(SoundSuppressor.MOD_ID, "cce_suppressor");

    @Override
    public void submit(@NotNull PoseStack poseStack, @NotNull SubmitNodeCollector collector, int light, int overlay,
                       boolean hasFoil, int outlineColor) {
        float cycleTicks = AnimationClock.getTicks(CCESuppressorShulkerRenderer.CYCLE_TICKS);
        float openness = CCESuppressorShulkerRenderer.openness(cycleTicks);
        this.shulkerBoxRenderer.submit(poseStack, collector, light, overlay, openness,
                null, Sheets.DEFAULT_SHULKER_TEXTURE_LOCATION, outlineColor);
        if (this.book) {
            poseStack.pushPose();
            poseStack.scale(1.0F / 0.9995F, 1.0F / 0.9995F, 1.0F / 0.9995F);
            poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
            poseStack.translate(-0.5F, -1.4995F, -0.5F);
            poseStack.translate(0.5F, 0.87F, 0.5F);
            poseStack.mulPose(Axis.YP.rotationDegrees(CCESuppressorShulkerRenderer.BOOK_Y_ROT + 180.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(67.5F));
            poseStack.translate(0.0F, -0.125F, 0.0F);
            collector.submitModel(this.bookModel, CCESuppressorShulkerRenderer.BOOK_STATE, poseStack,
                    light, overlay, -1, EnchantTableRenderer.BOOK_TEXTURE, this.sprites,
                    outlineColor, null);
            poseStack.popPose();
        }
    }

    @Override
    public void getExtents(@NotNull Consumer<Vector3fc> consumer) {this.shulkerBoxRenderer.getExtents(1.0F, consumer);}

    public record Unbaked(boolean book) implements NoDataSpecialModelRenderer.Unbaked {
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.BOOL.optionalFieldOf("book", false).forGetter(Unbaked::book)
        ).apply(instance, Unbaked::new));

        @Override
        public @NotNull MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public SpecialModelRenderer<@NotNull Void> bake(@NotNull BakingContext context) {
            return new CCESuppressorItemRenderer(
                    new ShulkerBoxRenderer(context),
                    this.book,
                    new BookModel(context.entityModelSet().bakeLayer(ModelLayers.BOOK)),
                    context.sprites());
        }
    }
}
