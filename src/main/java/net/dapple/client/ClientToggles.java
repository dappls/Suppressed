package net.dapple.client;

import net.dapple.network.TogglesPayload;

/**
 * Client-side mirror of the server's global toggles, kept current by
 * {@link TogglesPayload}. Defaults match the server's startup values so the
 * guidebook reads correctly before the first sync arrives.
 */
public final class ClientToggles {

    private ClientToggles() {
    }

    public static TogglesPayload apply(TogglesPayload payload) {
        boolean blockEntitySwapping = payload.blockEntitySwapping();
        boolean suppressionCrashWrapper = payload.suppressionCrashWrapper();
        boolean allowCollisions = payload.allowCollisions();
        boolean animate = payload.animate();
        return  new TogglesPayload(blockEntitySwapping, suppressionCrashWrapper, allowCollisions, animate);
    }

}
