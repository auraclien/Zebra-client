package com.zebra;

import com.zebra.modules.AimAssist;
import com.zebra.modules.KillAura;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.message.v1.ClientSendMessageEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

public class ZebraClient implements ClientModInitializer {
    private boolean keyWasDown=false;
    private final boolean[] prevKeys=new boolean[GLFW.GLFW_KEY_LAST+1];
    private final Set<Integer> prevBind=new HashSet<>();

    @Override
    public void onInitializeClient(){
        ClientSendMessageEvents.ALLOW_CHAT.register(msg->{
            String m=msg.trim();
            if(!m.startsWith("."))return true;
            handleCommand(m.substring(1).toLowerCase());
            return false;
        });

        WorldRenderEvents.AFTER_TRANSLUCENT.register(Modules::renderJumpCircles);

        ClientTickEvents.END_CLIENT_TICK.register(mc->{
            boolean down=InputUtil.isKeyPressed(mc.getWindow(),GLFW.GLFW_KEY_RIGHT_SHIFT);
            if(down&&!keyWasDown&&mc.currentScreen==null)mc.setScreen(new ClickGuiScreen());
            keyWasDown=down;

            handleBinds(mc);
            Modules.tick(mc);
            AimAssist.tick(mc);
            KillAura.tick(mc);
        });
    }

    private void handleBinds(MinecraftClient mc){
        long h=mc.getWindow().getHandle();
        if(ModuleManager.waitingBind!=null){
            for(int k=0;k<prevKeys.length;k++){
                boolean now=GLFW.glfwGetKey(h,k)==GLFW.GLFW_PRESS;
                if(now&&!prevKeys[k]&&k!=GLFW.GLFW_KEY_ESCAPE){
                    ModuleManager.waitingBind.bind=k;
                    prevBind.add(k);
                    ModuleManager.waitingBind=null;
                }
                prevKeys[k]=now;
            }
            return;
        }
        Set<Integer> cur=new HashSet<>();
        for(ModuleManager.Module m:ModuleManager.MODULES){
            if(m.bind<0)continue;
            boolean now=GLFW.glfwGetKey(h,m.bind)==GLFW.GLFW_PRESS;
            if(now&&!prevBind.contains(m.bind))m.toggle();
            if(now)cur.add(m.bind);
        }
        prevBind.clear();prevBind.addAll(cur);
    }

    private void handleCommand(String c){
        MinecraftClient mc=MinecraftClient.getInstance();
        String[] a=c.split("\\s+");
        if(a.length==0)return;
        switch(a[0]){
            case "help":
                say(mc,".help .modules .t <имя> .bind <имя> .unbind <имя> .preset <имя>");break;
            case "modules":
                StringBuilder sb=new StringBuilder();
                for(ModuleManager.Module m:ModuleManager.MODULES)sb.append(m.name).append(m.on()?"+ ":"- ");
                say(mc,sb.toString());break;
            case "t":
                if(a.length>1){ModuleManager.Module m=ModuleManager.byName(a[1]);
                    if(m!=null){m.toggle();say(mc,m.name+": "+(m.on()?"ON":"OFF"));}}break;
            case "bind":
                if(a.length>1){ModuleManager.Module m=ModuleManager.byName(a[1]);
                    if(m!=null){ModuleManager.waitingBind=m;say(mc,"Нажми клавишу для "+m.name);}}break;
            case "unbind":
                if(a.length>1){ModuleManager.Module m=ModuleManager.byName(a[1]);
                    if(m!=null){m.bind=-1;say(mc,m.name+": бинд снят");}}break;
            case "preset":
                if(a.length>1){KillAura.setPreset(a[1]);say(mc,"Пресет: "+KillAura.preset);}break;
            default: say(mc,"Неизвестно. .help");
        }
    }
    private void say(MinecraftClient mc,String s){
        if(mc.player!=null)mc.player.sendMessage(Text.literal("§8[§fZebra§8] §7"+s),true);
    }
}
