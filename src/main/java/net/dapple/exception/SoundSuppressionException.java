package net.dapple.exception;

import net.minecraft.core.BlockPos;

public class SoundSuppressionException extends IllegalArgumentException {
    public final BlockPos pos;
    public SoundSuppressionException(BlockPos pos) {
        super("Sound Suppression @ " + pos.toShortString());
        this.pos = pos;
    }

    public static SoundSuppressionException extractInCauses(Throwable t) {
        for (; t != null; t = t.getCause()) {
            if (t instanceof SoundSuppressionException e) return e;
        }
        return null;
    }
}
