package net.dapple.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.dapple.SoundSuppressor;
import net.dapple.block.ModBlocks;
import net.dapple.client.model.SculkInnardsModel;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.CalibratedSculkSensorBlock;
import net.minecraft.world.level.block.entity.CalibratedSculkSensorBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class SoundSuppressorChestRenderer
        implements BlockEntityRenderer<@NotNull CalibratedSculkSensorBlockEntity, SoundSuppressorChestRenderer.@NotNull State> {

    static final RenderType RENDER_TYPE = RenderTypes.entityCutout(
            Identifier.fromNamespaceAndPath(SoundSuppressor.MOD_ID, "textures/block/sculk_chest.png"));


    private static final float OPEN_TICKS = 10.0F;
    private static final float HOLD_OPEN_TICKS = 30.0F;
    private static final float CLOSE_TICKS = 10.0F;
    static final float CYCLE_TICKS = 270.0F;
    private static final float SCULK_RISE_DELAY_TICKS = -1.5F;
    private static final float SCULK_DROP_LEAD_TICKS = -3.0F;

    private final ChestModel model;
    private final SculkInnardsModel sculkModel;

    public SoundSuppressorChestRenderer() {
        this.model = new ChestModel(ChestModel.createSingleBodyLayer().bakeRoot());
        this.sculkModel = new SculkInnardsModel();
    }

    public static class State extends BlockEntityRenderState {
        boolean suppressor;
        float open;
        float sculkOpen;
        Direction facing = Direction.NORTH;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CalibratedSculkSensorBlockEntity blockEntity, State state, float partialTick,
                                   @NotNull Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, cameraPos, crumblingOverlay);
        state.suppressor = blockEntity.getBlockState().is(ModBlocks.SOUND_SUPPRESSOR);
        if (!state.suppressor) {
            return;
        }
        state.facing = blockEntity.getBlockState().getValue(CalibratedSculkSensorBlock.FACING);
        float cycleTime = AnimationClock.getTicks(CYCLE_TICKS);
        state.open = openness(cycleTime);
        state.sculkOpen = sculkOpenness(cycleTime);
    }
    static float eased(float openness) {
        float inverted = 1.0F - openness;
        return 1.0F - inverted * inverted * inverted;
    }

    static float openness(float cycleTime) {
        if (cycleTime < OPEN_TICKS) {
            return cycleTime / OPEN_TICKS;
        }
        if (cycleTime < OPEN_TICKS + HOLD_OPEN_TICKS) {
            return 1.0F;
        }
        if (cycleTime < OPEN_TICKS + HOLD_OPEN_TICKS + CLOSE_TICKS) {
            return 1.0F - (cycleTime - OPEN_TICKS - HOLD_OPEN_TICKS) / CLOSE_TICKS;
        }
        return 0.0F;
    }
    static float sculkOpenness(float cycleTime) {
        float growStart = SCULK_RISE_DELAY_TICKS;
        float shrinkStart = OPEN_TICKS + HOLD_OPEN_TICKS - SCULK_DROP_LEAD_TICKS;
        if (cycleTime < growStart) {
            return 0.0F;
        }
        if (cycleTime < growStart + OPEN_TICKS) {
            return (cycleTime - growStart) / OPEN_TICKS;
        }
        if (cycleTime < shrinkStart) {
            return 1.0F;
        }
        if (cycleTime < shrinkStart + CLOSE_TICKS) {
            return 1.0F - (cycleTime - shrinkStart) / CLOSE_TICKS;
        }
        return 0.0F;
    }

    @Override
    public void submit(State state, @NotNull PoseStack poseStack, @NotNull SubmitNodeCollector collector, @NotNull CameraRenderState cameraState) {
        if (!state.suppressor) {
            return;
        }
        float eased = eased(state.open);

        poseStack.pushPose();
        poseStack.translate(0.0, 0.002, 0.0);
        poseStack.mulPose(ChestRenderer.modelTransformation(state.facing));
        collector.submitModel(this.model, eased, poseStack, RENDER_TYPE,
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0, state.breakProgress);
        this.sculkModel.submitScaled(poseStack, collector, eased(state.sculkOpen),
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0, state.breakProgress);
        poseStack.popPose();
    }
}
