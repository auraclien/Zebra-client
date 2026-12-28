package com.zebra;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.math.Vec3d;

public final class Modules {
    public static boolean sprint = false;
    public static boolean fullBright = false;
    public static float brightness = 0.6f;
    public static boolean airstake = false;
    public static boolean itemscroller = false;

    private static boolean prevBright = false;
    private static boolean prevAs = false;
    private static double sx, sy, sz;

    private Modules(){}

    public static void tick(MinecraftClient mc){
        if(mc.player==null) return;

        if(sprint && mc.player.isAlive() && !mc.player.isSneaking()
            && mc.player.input.hasForwardMovement()) mc.player.setSprinting(true);

        double gamma = fullBright ? (0.5 + brightness*20.0) : 0.5;
        if(fullBright!=prevBright || fullBright){
            prevBright=fullBright;
            mc.options.getGamma().setValue(gamma);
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

        if(itemscroller && mc.interactionManager!=null
            && mc.currentScreen instanceof HandledScreen<?> hs){
            ScreenHandler sh=hs.getScreenHandler();
            for(Slot s:sh.slots){
                if(s.hasStack() && s.inventory!=mc.player.getInventory()){
                    mc.interactionManager.clickSlot(sh.syncId, s.id, 0, SlotActionType.QUICK_MOVE, mc.player);
                    break;
                }
            }
        }
    }
}
