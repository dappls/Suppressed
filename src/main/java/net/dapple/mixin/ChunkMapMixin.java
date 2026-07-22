package net.dapple.mixin;


import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.dapple.command.ToggleCommand;
import net.dapple.exception.EntityIdException;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;

@Mixin(ChunkMap.class)
public class ChunkMapMixin {
    @Final
    @Shadow
    private Int2ObjectMap<?> entityMap;

    @WrapOperation(
            method = "addEntity",
            at = @At(
                    value = "INVOKE",
                    target = "Lit/unimi/dsi/fastutil/ints/Int2ObjectMap;containsKey(I)Z"
            )
    )
    private boolean dapple$addEntity(
            Int2ObjectMap<?> map,
            int key,
            Operation<Boolean> original,
            Entity entity
    ) {
        boolean duplicate = original.call(map, key);

        if (duplicate && ToggleCommand.allowCollisions) {
            Object tracked = entityMap.get(key);
            Entity existing = ((TrackedEntityAccessor) tracked).getEntity();
            throw new EntityIdException(key, existing, entity);
        }


        return duplicate;
    }
}
