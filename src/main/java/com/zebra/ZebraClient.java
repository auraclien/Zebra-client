package com.zebra;

import com.zebra.modules.KillAura;
import com.zebra.modules.AimAssist;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class ZebraClient implements ClientModInitializer {
    private boolean keyWasDown = false;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            boolean down = InputUtil.isKeyPressed(mc.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
            if (down && !keyWasDown && mc.currentScreen == null) {
                mc.setScreen(new ClickGuiScreen());
            }
            keyWasDown = down;

            Modules.tick(mc);
            AimAssist.tick(mc);
            KillAura.tick(mc);
        });
    }
}
