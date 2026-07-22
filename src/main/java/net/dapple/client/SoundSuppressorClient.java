package net.dapple.client;

import net.dapple.client.render.CCESuppressorItemRenderer;
import net.dapple.client.render.CCESuppressorShulkerRenderer;
import net.dapple.client.render.SoundSuppressorChestRenderer;
import net.dapple.client.render.SoundSuppressorItemRenderer;
import net.dapple.network.TogglesPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.world.level.block.entity.BlockEntityTypes;

public class SoundSuppressorClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockEntityRenderers.register(BlockEntityTypes.CALIBRATED_SCULK_SENSOR, _ -> new SoundSuppressorChestRenderer());
        BlockEntityRenderers.register(BlockEntityTypes.SHULKER_BOX, CCESuppressorShulkerRenderer::new);
        SpecialModelRenderers.ID_MAPPER.put(SoundSuppressorItemRenderer.ID, SoundSuppressorItemRenderer.Unbaked.MAP_CODEC);
        SpecialModelRenderers.ID_MAPPER.put(CCESuppressorItemRenderer.ID, CCESuppressorItemRenderer.Unbaked.MAP_CODEC);

        // Apply synced toggle state and live-refresh an open guidebook. Marshalled
        // onto the client thread since the receiver fires on the network thread.
        ClientPlayNetworking.registerGlobalReceiver(TogglesPayload.TYPE, (payload, context) ->
                context.client().execute(() -> GuidebookScreen.onTogglesUpdated(ClientToggles.apply(payload))));
    }
}
