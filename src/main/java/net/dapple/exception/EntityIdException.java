package net.dapple.exception;

import net.minecraft.world.entity.Entity;

public class EntityIdException extends IllegalStateException {
    int key;
    Entity existing;
    Entity entity;
    public EntityIdException(int key, Entity existing, Entity entity) {
        super("Duplicate entity ID " + key + "\nExisting: " + existing + "\nNew: " + entity);
        this.key = key;
        this.existing = existing;
        this.entity = entity;
    }

    public static EntityIdException extractInCauses(Throwable t) {
        for (; t != null; t = t.getCause()) {
            if (t instanceof EntityIdException e) return e;
        }
        return null;
    }
}
