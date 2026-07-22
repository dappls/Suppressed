package net.dapple.mixin;


import net.dapple.command.ToggleCommand;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.debug.DebugValueSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.lighting.LightEngine;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(LevelChunk.class)
public abstract class LevelChunkSetBlockMixin extends ChunkAccess  implements DebugValueSource {
    protected LevelChunkSetBlockMixin(ChunkPos pos, UpgradeData upgradeData,
                                      LevelHeightAccessor heightAccessor,
                                      PalettedContainerFactory containerFactory,
                                      long inhabitedTime,
                                      LevelChunkSection[] sections,
                                      @Nullable BlendingData blendingData) {
        super(pos, upgradeData, heightAccessor, containerFactory, inhabitedTime, sections, blendingData);
    }
    @Shadow
    @Final
    private Level level;

    @Shadow
    public abstract @Nullable BlockEntity getBlockEntity(final BlockPos pos, LevelChunk.EntityCreationType creationType);

    @Shadow
    public abstract void removeBlockEntity(final @NotNull BlockPos pos);

    @Shadow
    public abstract void addAndRegisterBlockEntity(final BlockEntity blockEntity);

    @Shadow
    protected abstract <T extends BlockEntity> void updateBlockEntityTicker(final T blockEntity);


    @Shadow
    public abstract void markUnsaved();

    @Inject(method = "setBlockState", at = @At("HEAD"), cancellable = true)
    private void dapple$setBlockState(BlockPos pos, BlockState state, int flags, CallbackInfoReturnable<BlockState> cir) {
        if(ToggleCommand.blockEntitySwapping) {
            int i = pos.getY();
            LevelChunkSection levelChunkSection = this.getSection(this.getSectionIndex(i));
            boolean bl2 = levelChunkSection.hasOnlyAir();
            if (bl2 && state.isAir()) {
                cir.setReturnValue(null);
            } else {
                int j = pos.getX() & 15;
                int k = i & 15;
                int l = pos.getZ() & 15;
                BlockState blockState2 = levelChunkSection.setBlockState(j, k, l, state);
                if (blockState2 == state) {
                    cir.setReturnValue(null);
                } else {
                    Block block = state.getBlock();
                    ((Heightmap)this.heightmaps.get(Heightmap.Types.MOTION_BLOCKING)).update(j, i, l, state);
                    ((Heightmap)this.heightmaps.get(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES)).update(j, i, l, state);
                    ((Heightmap)this.heightmaps.get(Heightmap.Types.OCEAN_FLOOR)).update(j, i, l, state);
                    ((Heightmap)this.heightmaps.get(Heightmap.Types.WORLD_SURFACE)).update(j, i, l, state);
                    boolean bl3 = levelChunkSection.hasOnlyAir();
                    if (bl2 != bl3) {
                        this.level.getChunkSource().getLightEngine().updateSectionStatus(pos, bl3);
                    }

                    if (LightEngine.hasDifferentLightProperties(blockState2, state)) {
                        ProfilerFiller profilerFiller = Profiler.get();
                        profilerFiller.push("updateSkyLightSources");
                        this.skyLightSources.update((LevelChunk) (Object)this, j, i, l);
                        profilerFiller.popPush("queueCheckLight");
                        this.level.getChunkSource().getLightEngine().checkBlock(pos);
                        profilerFiller.pop();
                    }

                    boolean oldHasBlockEntity = blockState2.hasBlockEntity();
                    boolean movedByPiston = (flags & 64) != 0;
                    boolean blockChanged = !blockState2.is(block);

                    // Old-version blockState2.onRemove(this.level, pos, state, movedByPiston).
                    // onRemove was removed and split into affectNeighborsAfterRemoval +
                    // preRemoveSideEffects + removeBlockEntity. Kept faithful to the old
                    // semantics, where the container drop was decided by the BLOCK: a
                    // shulker/CCE block never spills its BE contents, so the loot table's
                    // copy_components keeps them in the dropped item.
                    if (!this.level.isClientSide()) {
                        if (blockChanged) {
                            blockState2.affectNeighborsAfterRemoval((ServerLevel) this.level, pos, movedByPiston);
                        }
                        if (blockChanged && oldHasBlockEntity) {
                            BlockEntity removing = this.getBlockEntity(pos, LevelChunk.EntityCreationType.CHECK);
                            if (removing != null && !(blockState2.getBlock() instanceof ShulkerBoxBlock)) {
                                removing.preRemoveSideEffects(pos, blockState2);
                            }
                            this.removeBlockEntity(pos);
                        }
                    } else if (blockChanged && oldHasBlockEntity) {
                        this.removeBlockEntity(pos);
                    }

                    if (!levelChunkSection.getBlockState(j, k, l).is(block)) {
                        cir.setReturnValue(null);
                    } else {
                        if (!this.level.isClientSide()) {
                            state.onPlace(this.level, pos, blockState2, movedByPiston);
                        }

                        if (state.hasBlockEntity()) {
                            BlockEntity blockEntity = this.getBlockEntity(pos, LevelChunk.EntityCreationType.CHECK);
                            if (blockEntity == null) {
                                blockEntity = ((EntityBlock)block).newBlockEntity(pos, state);
                                if (blockEntity != null) {
                                    this.addAndRegisterBlockEntity(blockEntity);
                                }
                            } else {
                                blockEntity.setBlockState(state);
                                this.updateBlockEntityTicker(blockEntity);
                            }
                        }

                        this.markUnsaved();
                        cir.setReturnValue(blockState2);
                    }
                }
            }
        }
    }
}
