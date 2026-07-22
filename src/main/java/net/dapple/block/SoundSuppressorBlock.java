package net.dapple.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CalibratedSculkSensorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public class SoundSuppressorBlock extends CalibratedSculkSensorBlock {
    private static final VoxelShape CHEST_SHAPE = Block.box(1, 0, 1, 15, 14, 15);

    public SoundSuppressorBlock(Properties properties) {super(properties);}

    @Override
    protected @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return CHEST_SHAPE;
    }
}
