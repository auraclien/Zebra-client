package com.zebra;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

public final class Modules {
    public static boolean sprint = false;
    public static boolean fullBright = false;
    public static float brightness = 3.0f;
    public static boolean airstake = false;

    private static boolean prevBright = false;
    private static boolean prevAs = false;
    private static double sx, sy, sz;

    private Modules(){}

    public static void tick(MinecraftClient mc){
        if(mc.player==null) return;

        if(sprint && mc.player.isAlive() && !mc.player.isSneaking()
            && mc.player.input.hasForwardMovement()) mc.player.setSprinting(true);

        if(fullBright!=prevBright){
            prevBright=fullBright;
            mc.options.getGamma().setValue(fullBright?(double)brightness:0.5);
        } else if(fullBright){
            mc.options.getGamma().setValue((double)brightness);
        }

        if(airstake && !prevAs){ sx=mc.player.getX(); sy=mc.player.getY(); sz=mc.player.getZ(); }
        if(airstake){
            mc.player.setNoGravity(true);
            mc.player.setPosition(sx,sy,sz);
            mc.player.setVelocity(Vec3d.ZERO);
            mc.player.fallDistance=0;
            mc.player.setOnGround(true);
        } else if(prevAs){
            mc.player.setNoGravity(false);
        }
        prevAs=airstake;
    }
}
