package com.zebra;

import net.minecraft.client.MinecraftClient;

public final class Modules {
    public static boolean sprint = false;
    public static boolean fullBright = false;
    private static boolean prevBright = false;

    private Modules() {}

    public static void tick(MinecraftClient mc) {
        if (mc.player != null && sprint && mc.player.isAlive() && !mc.player.isSneaking()
            && mc.player.input.hasForwardMovement()) {
            mc.player.setSprinting(true);
        }
        if (fullBright != prevBright) {
            prevBright = fullBright;
            mc.options.getGamma().setValue(fullBright ? 1.0 : 0.5);
        }
    }
}
