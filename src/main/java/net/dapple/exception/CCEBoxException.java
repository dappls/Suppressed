package net.dapple.exception;

import net.minecraft.core.BlockPos;

public class CCEBoxException extends ClassCastException{
    BlockPos pos;
    public CCEBoxException(BlockPos pos) {
        super("CCE Exception at "+pos.toString());
        this.pos = pos;
    }

    public BlockPos getPos() {return this.pos;}

    public static CCEBoxException extractInCauses(Throwable t) {
        for (; t != null; t = t.getCause()) {
            if (t instanceof CCEBoxException e) return e;
        }
        return null;
    }
}
