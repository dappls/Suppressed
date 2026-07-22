package net.dapple.client.render;

import net.dapple.command.ToggleCommand;

public class AnimationClock {

    private static long startTime = System.currentTimeMillis();
    private static long pausedTime;
    private static boolean lastState;

    private static long getElapsedTime() {
        boolean enabled = ToggleCommand.animate;
        long now = System.currentTimeMillis();

        if (enabled != lastState) {
            if (enabled) {
                startTime = now - pausedTime;
            } else {
                pausedTime = now - startTime;
            }
            lastState = enabled;
        }

        return enabled ? now - startTime : pausedTime;
    }

    public static float getTicks(float cycleTicks) {
        return (getElapsedTime() / 50.0F) % cycleTicks;
    }

    public static float getPartialTicks() {
        return getElapsedTime() / 50.0F;
    }
}