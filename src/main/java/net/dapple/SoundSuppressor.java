package net.dapple;

import net.dapple.block.ModBlocks;
import net.dapple.command.DeepShulkerCommand;
import net.dapple.command.EidCommand;
import net.dapple.command.ToggleCommand;
import net.dapple.item.ModItems;
import net.dapple.network.ModAttachments;
import net.dapple.network.ModNetworking;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SoundSuppressor implements ModInitializer {
    public static final Logger LOGGER =
            LoggerFactory.getLogger("suppressed");
    public static final String MOD_ID = "suppressed";


    @Override
    public void onInitialize() {
        ModBlocks.register();
        ModItems.register();
        ModAttachments.register();
        ModNetworking.register();
        DeepShulkerCommand.register();
        ToggleCommand.register();
        EidCommand.register();
    }
}