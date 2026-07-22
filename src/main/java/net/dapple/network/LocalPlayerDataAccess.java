package net.dapple.network;


import org.jetbrains.annotations.Nullable;

public interface LocalPlayerDataAccess {

    @Nullable
    TogglesPayload dapple$getBookData();

    void dapple$setBookData(@Nullable TogglesPayload data);
}
