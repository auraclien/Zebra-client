package com.zebra;

import net.minecraft.client.MinecraftClient;

public final class Modules {
    public static boolean sprint = false;
    public static boolean fullBright = false;
    public static boolean airstake = false;
    public static float brightness = 3.0f;

    private static boolean prevBright = false;
    private static boolean prevOnGround = true;

    private Modules() {}

    public static void tick(MinecraftClient mc) {
        if (mc.player == null) return;

        if (sprint && mc.player.isAlive() && !mc.player.isSneaking()
            && mc.player.input.hasForwardMovement()) {
            mc.player.setSprinting(true);
        }

        if (fullBright != prevBright) {
            prevBright = fullBright;
            if (fullBright) mc.options.getGamma().setValue((double)brightness);
            else mc.options.getGamma().setValue(0.5);
        }

        if (airstake && mc.player.isAlive()) {
            mc.player.setNoGravity(true);
            mc.player.setVelocity(0, 0, 0);
        } else if (mc.player.isAlive()) {
            mc.player.setNoGravity(false);
        }

        prevOnGround = mc.player.isOnGround();
    }
}
