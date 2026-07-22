package net.dapple.block;

import net.dapple.exception.CCEBoxException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.LevelReader;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;


public class CCESuppressorBlock extends ShulkerBoxBlock {
    public static final EnumProperty<@NotNull Direction> LECTERN_FACING = EnumProperty.create("lectern_facing", Direction.class, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST);
    public static final BooleanProperty HAS_BOOK = BlockStateProperties.HAS_BOOK;

    public CCESuppressorBlock(Properties properties) {
        super(null, properties);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(LECTERN_FACING, Direction.NORTH)
                .setValue(HAS_BOOK, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.@NotNull Builder<@NotNull Block, @NotNull BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LECTERN_FACING, HAS_BOOK);
    }

    @Override
    protected @NotNull InteractionResult useItemOn(@NotNull ItemStack stack, @NotNull BlockState state, @NotNull Level level,
                                                   @NotNull BlockPos pos, @NotNull Player player, @NotNull InteractionHand hand,
                                                   @NotNull BlockHitResult hitResult) {
        if (isBook(stack)) {
            boolean addingBook = !state.getValue(HAS_BOOK);

            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(HAS_BOOK, addingBook), Block.UPDATE_CLIENTS);
            }

            level.playSound(
                    null,
                    pos,
                    addingBook ? SoundEvents.BOOK_PUT : SoundEvents.ITEM_PICKUP,
                    SoundSource.BLOCKS,
                    addingBook ? 20.0F : 0.3F,
                    1.0F
            );

            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    private static boolean isBook(ItemStack stack) {
        return stack.is(ItemTags.LECTERN_BOOKS) || stack.is(Items.BOOK);
    }

    @Override
    protected @NotNull ItemStack getCloneItemStack(@NotNull LevelReader level, @NotNull BlockPos pos,
                                                   @NotNull BlockState state, boolean includeData) {
        ItemStack stack = super.getCloneItemStack(level, pos, state, includeData);
        if (state.getValue(HAS_BOOK)) {
            stack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(HAS_BOOK, true));
        }
        return stack;
    }

    @Override
    public @NotNull BlockState getStateForPlacement(@NotNull BlockPlaceContext context) {
        return super.getStateForPlacement(context)
                .setValue(LECTERN_FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected @NotNull BlockState rotate(@NotNull BlockState state, @NotNull Rotation rotation) {
        return super.rotate(state, rotation)
                .setValue(LECTERN_FACING, rotation.rotate(state.getValue(LECTERN_FACING)));
    }

    @Override
    protected @NotNull BlockState mirror(@NotNull BlockState state, @NotNull Mirror mirror) {
        Direction lecternFacing = state.getValue(LECTERN_FACING);
        return super.mirror(state, mirror)
                .setValue(LECTERN_FACING, mirror.getRotation(lecternFacing).rotate(lecternFacing));
    }

    @Override
    protected int getAnalogOutputSignal(final @NotNull BlockState state, final Level level, final @NotNull BlockPos pos, final @NotNull Direction direction) {
        if(!level.isClientSide()) {
            throw new CCEBoxException(pos);
        }
        else {
            return 0;
        }
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos,
                                                        @NotNull Player player, @NotNull BlockHitResult hitResult) {
        return InteractionResult.SUCCESS;
    }

    @Override public <T extends BlockEntity> @Nullable BlockEntityTicker<@NotNull T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<@NotNull T> blockEntityType) {return null;}
}
