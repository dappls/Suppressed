package net.dapple.block;

import com.google.common.collect.ImmutableSet;
import net.dapple.SoundSuppressor;
import net.dapple.mixin.BlockEntityTypeAccessor;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jetbrains.annotations.NotNull;

import java.util.function.UnaryOperator;

public class ModBlocks {

    public static final Identifier SOUND_SUPPRESSOR_ID =
            Identifier.fromNamespaceAndPath(
                    SoundSuppressor.MOD_ID,
                    "sound_suppressor"
            );

    public static final ResourceKey<@NotNull Block> SOUND_SUPPRESSOR_KEY =
            ResourceKey.create(
                    Registries.BLOCK,
                    SOUND_SUPPRESSOR_ID
            );

    public static final SoundSuppressorBlock SOUND_SUPPRESSOR =
            new SoundSuppressorBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.CALIBRATED_SCULK_SENSOR)
                            .noOcclusion()
                            .setId(SOUND_SUPPRESSOR_KEY)

            );


    public static final Identifier CCE_SUPPRESSOR_ID =
            Identifier.fromNamespaceAndPath(
                    SoundSuppressor.MOD_ID,
                    "cce_suppressor"
            );

    public static final ResourceKey<@NotNull Block> CCE_SUPPRESSOR_KEY =
            ResourceKey.create(
                    Registries.BLOCK,
                    CCE_SUPPRESSOR_ID
            );

    public static final CCESuppressorBlock CCE_SUPPRESSOR =
            new CCESuppressorBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.SHULKER_BOX)
                            .noOcclusion()
                            .setId(CCE_SUPPRESSOR_KEY)
            );


    public static void register() {
        registerBlock(
                SOUND_SUPPRESSOR_ID,
                SOUND_SUPPRESSOR_KEY,
                SOUND_SUPPRESSOR,
                properties -> properties
                        .stacksTo(1)
        );

        registerBlock(
                CCE_SUPPRESSOR_ID,
                CCE_SUPPRESSOR_KEY,
                CCE_SUPPRESSOR,
                properties -> properties
                        .stacksTo(1)
                        .component(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
        );


        BlockEntityTypeAccessor sculk = (BlockEntityTypeAccessor) BlockEntityTypes.CALIBRATED_SCULK_SENSOR;
        sculk.setValidBlocks(
                ImmutableSet.<Block>builder()
                        .addAll(sculk.getValidBlocks())
                        .add(SOUND_SUPPRESSOR)
                        .build()
        );

        BlockEntityTypeAccessor shulker = (BlockEntityTypeAccessor) BlockEntityTypes.SHULKER_BOX;
        shulker.setValidBlocks(
                ImmutableSet.<Block>builder()
                        .addAll(shulker.getValidBlocks())
                        .add(CCE_SUPPRESSOR)
                        .build());
    }


    private static void registerBlock(Identifier id, ResourceKey<@NotNull Block> blockKey, Block block,
                                      UnaryOperator<Item.@NotNull Properties> itemProperties) {
        Registry.register(BuiltInRegistries.BLOCK, blockKey, block);
        ResourceKey<@NotNull Item> itemKey = ResourceKey.create(Registries.ITEM, id);
        Registry.register(BuiltInRegistries.ITEM, itemKey, new BlockItem(
                block, itemProperties.apply(new Item.Properties().setId(itemKey).useBlockDescriptionPrefix())
        ));
    }
}