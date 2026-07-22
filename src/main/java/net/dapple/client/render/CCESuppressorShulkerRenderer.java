package net.dapple.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import net.dapple.block.CCESuppressorBlock;
import net.dapple.block.ModBlocks;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.book.BookModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.EnchantTableRenderer;
import net.minecraft.client.renderer.blockentity.ShulkerBoxRenderer;
import net.minecraft.client.renderer.blockentity.state.ShulkerBoxRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

/**
 * Vanilla shulker box renderer, except CCE suppressors open and close on a
 * fixed silent cycle so the lectern hidden inside peeks out, and the lectern
 * carries the vanilla open book when the has_book state is set. Registered over
 * the vanilla shulker box renderer; real shulker boxes fall through to the
 * superclass untouched.
 */
public class CCESuppressorShulkerRenderer extends ShulkerBoxRenderer {

    static final float CYCLE_TICKS = 270.0F;
    static final float OPEN_HOLD_TICKS = 40.0F;
    static final float LID_SPEED = 0.1F;
    private static final long STALE_TICKS = 200L;
    static final BookModel.State BOOK_STATE = BookModel.State.forAnimation(0.0F, 0.0F, 1.0F, 1.2F);
    static final float BOOK_Y_ROT = -Direction.NORTH.getClockWise().toYRot();
    private final Map<Long, Lid> lids = new HashMap<>();
    private float lastPurgeTime;
    private final BookModel bookModel;
    private final SpriteGetter sprites;

    private static final class Lid {
        float lastTime;
        float progress;

        Lid(float time) {
            this.lastTime = time;
        }
    }

    public static class State extends ShulkerBoxRenderState {
        boolean hasBook;
        float orientX;
        float orientY;
    }

    public CCESuppressorShulkerRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
        this.bookModel = new BookModel(context.bakeLayer(ModelLayers.BOOK));
        this.sprites = context.sprites();
    }

    @Override
    public @NotNull State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(@NotNull ShulkerBoxBlockEntity blockEntity, @NotNull ShulkerBoxRenderState state, float partialTick,
                                   @NotNull Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        super.extractRenderState(blockEntity, state, partialTick, cameraPos, crumblingOverlay);
        State suppressorState = (State) state;
        suppressorState.hasBook = false;
        BlockState blockState = blockEntity.getBlockState();
        if (!blockState.is(ModBlocks.CCE_SUPPRESSOR)) {
            return;
        }

        suppressorState.hasBook = blockState.getValue(CCESuppressorBlock.HAS_BOOK);
        extractOrientation(blockState, suppressorState);

        Level level = blockEntity.getLevel();
        if (level == null) {
            state.progress = 0.0F;
            return;
        }

        float now = AnimationClock.getPartialTicks();

        Lid lid = this.lids.computeIfAbsent(
                blockEntity.getBlockPos().asLong(),
                _ -> {
                     Lid lid2 = new Lid(now);
                    lid2.progress = openness(now % CYCLE_TICKS);
                return lid2;}
        );

        float elapsed = now - lid.lastTime;
        if (elapsed < 0.0F) {
            elapsed = 0.0F;
        }
        lid.lastTime = now;

        float target = wantsOpen(now) && canOpen(blockState, level, blockEntity)
                ? 1.0F
                : 0.0F;

        lid.progress = approach(lid.progress, target, LID_SPEED * elapsed);
        purgeStale(now);

        state.progress = lid.progress;
    }

    private static void extractOrientation(BlockState blockState, State state) {
        Direction facing = blockState.getValue(ShulkerBoxBlock.FACING);
        Direction lecternFacing = blockState.getValue(CCESuppressorBlock.LECTERN_FACING);
        if (facing == Direction.UP) {
            state.orientX = 0.0F;
            state.orientY = blockstateYaw(lecternFacing);
        } else if (facing == Direction.DOWN) {
            state.orientX = 180.0F;
            state.orientY = (blockstateYaw(lecternFacing) + 180.0F) % 360.0F;
        } else {
            state.orientX = 90.0F;
            state.orientY = blockstateYaw(facing);
        }
    }

    @Override
    public void submit(@NotNull ShulkerBoxRenderState state, @NotNull PoseStack poseStack, @NotNull SubmitNodeCollector collector,
                       @NotNull CameraRenderState cameraState) {
        super.submit(state, poseStack, collector, cameraState);
        if (!(state instanceof State suppressorState) || !suppressorState.hasBook) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-suppressorState.orientY));
        poseStack.mulPose(Axis.XP.rotationDegrees(-suppressorState.orientX));
        poseStack.translate(-0.5F, -0.5F, -0.5F);
        poseStack.translate(0.5F, 0.87F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(BOOK_Y_ROT));
        poseStack.mulPose(Axis.ZP.rotationDegrees(67.5F));
        poseStack.translate(0.0F, -0.125F, 0.0F);
        collector.submitModel(this.bookModel, BOOK_STATE, poseStack, suppressorState.lightCoords,
                OverlayTexture.NO_OVERLAY, -1, EnchantTableRenderer.BOOK_TEXTURE, this.sprites,
                0, suppressorState.breakProgress);
        poseStack.popPose();
    }

    private static float blockstateYaw(Direction direction) {
        return (direction.toYRot() + 180.0F) % 360.0F;
    }

    static boolean wantsOpen(float time) {
        return time % CYCLE_TICKS < OPEN_HOLD_TICKS;
    }

    static float openness(float cycleTime) {
        float lidTicks = 1.0F / LID_SPEED;
        if (cycleTime < lidTicks) {
            return cycleTime / lidTicks;
        }
        if (cycleTime < OPEN_HOLD_TICKS) {
            return 1.0F;
        }
        if (cycleTime < OPEN_HOLD_TICKS + lidTicks) {
            return (OPEN_HOLD_TICKS + lidTicks - cycleTime) / lidTicks;
        }
        return 0.0F;
    }

    private static boolean canOpen(BlockState blockState, Level level, ShulkerBoxBlockEntity blockEntity) {
        Direction facing = blockState.getValue(ShulkerBoxBlock.FACING);
        AABB opened = Shulker.getProgressDeltaAabb(1.0F, facing, 0.0F, 0.5F,
                Vec3.atBottomCenterOf(blockEntity.getBlockPos())).deflate(1.0E-6D);
        return level.noCollision(opened);
    }

    private static float approach(float value, float target, float maxStep) {
        return value < target
                ? Math.min(value + maxStep, target)
                : Math.max(value - maxStep, target);
    }

    private void purgeStale(float time) {
        if (Math.abs(time - this.lastPurgeTime) < STALE_TICKS) {
            return;
        }
        this.lastPurgeTime = time;
        this.lids.values().removeIf(lid -> Math.abs(time - lid.lastTime) > STALE_TICKS);
    }
}
