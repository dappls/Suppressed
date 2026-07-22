package net.dapple.mixin;

import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ServerLevel.class)
public interface EntityCounterAccessor {
    @Accessor("ENTITY_COUNTER")
    static AtomicInteger getEntityCounter() {
        throw new AssertionError();
    }
}
