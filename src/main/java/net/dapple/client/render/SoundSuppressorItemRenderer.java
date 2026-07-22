package net.dapple.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.dapple.SoundSuppressor;
import net.dapple.client.model.SculkInnardsModel;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3fc;

public class SoundSuppressorItemRenderer implements NoDataSpecialModelRenderer {
    public static final Identifier ID =
            Identifier.fromNamespaceAndPath(SoundSuppressor.MOD_ID, "sound_suppressor");

    private final ChestModel model = new ChestModel(ChestModel.createSingleBodyLayer().bakeRoot());
    private final SculkInnardsModel sculkModel = new SculkInnardsModel();

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay,
                       boolean hasFoil, int outlineColor) {
        float cycleTicks = AnimationClock.getTicks(SoundSuppressorChestRenderer.CYCLE_TICKS);
        float lid = SoundSuppressorChestRenderer.eased(
                SoundSuppressorChestRenderer.openness(cycleTicks)
        );
        float sculk = SoundSuppressorChestRenderer.eased(
                SoundSuppressorChestRenderer.sculkOpenness(cycleTicks)
        );
        poseStack.pushPose();
        poseStack.mulPose(ChestRenderer.modelTransformation(Direction.NORTH));
        collector.submitModel(this.model, lid, poseStack, SoundSuppressorChestRenderer.RENDER_TYPE,
                light, overlay, outlineColor, null);
        this.sculkModel.submitScaled(poseStack, collector, sculk, light, overlay, outlineColor, null);
        poseStack.popPose();
    }

    @Override
    public void getExtents(@NotNull Consumer<Vector3fc> consumer) {
        PoseStack poseStack = new PoseStack();
        poseStack.mulPose(ChestRenderer.modelTransformation(Direction.NORTH));
        this.model.setupAnim(1.0F);
        this.model.root().getExtentsForGui(poseStack, consumer);
    }

    public record Unbaked() implements NoDataSpecialModelRenderer.Unbaked {
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

        @Override
        public @NotNull MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public SpecialModelRenderer<@NotNull Void> bake(SpecialModelRenderer.@NotNull BakingContext context) {
            return new SoundSuppressorItemRenderer();
        }
    }
}
