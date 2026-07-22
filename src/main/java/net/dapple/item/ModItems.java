package net.dapple.item;

import java.util.List;
import java.util.Optional;
import net.dapple.SoundSuppressor;
import net.dapple.block.ModBlocks;
import net.dapple.command.ToggleCommand;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraft.world.item.component.WrittenBookContent;
import org.jetbrains.annotations.NotNull;

public final class ModItems {

    public static final Identifier GUIDEBOOK_ID =
            Identifier.fromNamespaceAndPath(SoundSuppressor.MOD_ID, "guidebook");

    public static final ResourceKey<@NotNull Item> GUIDEBOOK_KEY =
            ResourceKey.create(Registries.ITEM, GUIDEBOOK_ID);

    /**
     * The in-game wiki: a vanilla written book with the guide baked in as a
     * default component, so right-clicking opens the book screen with no custom
     * screen code.
     */
    public static final Item GUIDEBOOK = new WrittenBookItem(new Item.Properties()
            .setId(GUIDEBOOK_KEY)
            .stacksTo(1)
            .component(DataComponents.WRITTEN_BOOK_CONTENT, guideContent()));

    public static final ResourceKey<@NotNull CreativeModeTab> TAB_KEY = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(SoundSuppressor.MOD_ID, "suppressed"));

    private ModItems() {
    }

    public static void register() {
        Registry.register(BuiltInRegistries.ITEM, GUIDEBOOK_KEY, GUIDEBOOK);
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, TAB_KEY, FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.suppressed"))
                .icon(() -> new ItemStack(GUIDEBOOK))
                .displayItems((_, output) -> {
                    output.accept(ModBlocks.SOUND_SUPPRESSOR);
                    output.accept(ModBlocks.CCE_SUPPRESSOR);
                    output.accept(GUIDEBOOK);
                })
                .build());
    }

    private static WrittenBookContent guideContent() {
        List<Filterable<@NotNull Component>> pages = guidePages(false, false, true, true, true).stream()
                .map(Filterable::passThrough)
                .toList();
        return new WrittenBookContent(
                Filterable.passThrough("Suppressed Guide"),
                "dapple",
                0,
                pages,
                true);
    }

    public static List<Component> guidePages(boolean interactive, boolean blockEntitySwapping,
                                             boolean suppressionCrashWrapper, boolean allowCollisions, boolean animate) {
        return List.of(
                Component.empty()
                        .append(Component.literal("Suppressed\n")
                                .withStyle(ChatFormatting.BOLD, ChatFormatting.DARK_PURPLE))
                        .append(Component.literal("A field guide\n\n")
                                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC))
                        .append(Component.literal(
                                "Brings back Minecraft's old update suppressors. Every original"
                                        + " behaviour is kept, with a few minor tweaks on aesthetics and error handling.")),
                Component.empty()
                        .append(header("Contents"))
                        .append(Component.literal(
                                """
                                        p3  Sound Suppressor
                                        p4  CCE Suppressor
                                        p6  Entity ID
                                        p7  Toggles""")),
                Component.empty()
                        .append(header("Sound Suppressor"))
                        .append(Component.literal(
                                """
                                        A calibrated sculk sensor in a chest.
                                        
                                        Place a comparator from a source it can read (Lectern recommended)\
                                         works best. It must enter the\s"""))
                        .append(Component.literal("back").withStyle(ChatFormatting.BOLD))
                        .append(Component.literal(
                                """
                                         of the chest to filter out game events.
                                        
                                        It has 15 modes.""")),
                Component.empty()
                        .append(header("CCE Suppressor"))
                        .append(Component.literal(
                                "A shulker box with a lectern inside. Acts as a real CCE box"
                                        + "A comparator reading it throws. Toggle by placing a"
                                        + " block between the comparator and the box, then powering it.")),
                Component.empty()
                        .append(header("Entity ID"))
                        .append(Component.literal(
                                """
                                        A command allows for entity-id suppression. It defaults to enabled.
                                        
                                        See the Toggles page for how to switch it on or off.""")),
                Component.empty()
                        .append(header("Toggles"))
                        .append(Component.literal("Four switches:\n\n"))
                        .append(toggle("Suppressor animations", ToggleCommand.KEY_ANIMATE, animate, interactive))
                        .append(toggle("Tile-entity swapping (old-style TES)", ToggleCommand.KEY_BLOCK_ENTITY_SWAPPING, blockEntitySwapping, interactive))
                        .append(toggle("Prevent server crashes", ToggleCommand.KEY_CRASH_FIX, suppressionCrashWrapper, interactive))
                        .append(toggle("Let entity IDs crash", ToggleCommand.KEY_ENTITY_ID_OVERFLOW, allowCollisions, interactive)));
    }

    private static Component header(String text) {
        return Component.literal(text + "\n\n").withStyle(ChatFormatting.BOLD);
    }

    private static Component toggle(String name, String key, boolean on, boolean interactive) {
        MutableComponent state = Component.literal("(" + (on ? "on" : "off") + ")")
                .withStyle(on ? ChatFormatting.DARK_GREEN : ChatFormatting.DARK_RED);
        if (interactive) {
            state = state.withStyle(style -> style
                    .withUnderlined(true)
                    .withClickEvent(new ClickEvent.Custom(
                            Identifier.fromNamespaceAndPath(SoundSuppressor.MOD_ID, key), Optional.empty()))
                    .withHoverEvent(new HoverEvent.ShowText(Component.literal("Click to toggle"))));
        }
        return Component.empty()
                .append(Component.literal("- " + name + " "))
                .append(state)
                .append(Component.literal("\n"));
    }
}
