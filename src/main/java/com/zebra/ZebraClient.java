package com.zebra;

import com.zebra.modules.KillAura;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public class ZebraClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Команды в чат (удобно с планшета): .aura / .range 3.0 / .players
        ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            String m = message.trim();
            if (m.equalsIgnoreCase(".aura")) {
                KillAura.enabled = !KillAura.enabled;
                status();
                return false;
            }
            if (m.equalsIgnoreCase(".players")) {
                KillAura.playersOnly = !KillAura.playersOnly;
                status();
                return false;
            }
            if (m.toLowerCase().startsWith(".range ")) {
                try {
                    KillAura.range = Math.max(1, Math.min(6, Double.parseDouble(m.substring(7).trim())));
                } catch (Exception ignored) {}
                status();
                return false;
            }
            return true;
        });

        ClientTickEvents.END_CLIENT_TICK.register(KillAura::tick);
    }

    private static void status() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        mc.player.sendMessage(Text.literal(
            "§8[§fZebra§8] §7KillAura: " + (KillAura.enabled ? "§aON" : "§cOFF")
            + " §7range §f" + KillAura.range
            + " §7playersOnly §f" + KillAura.playersOnly), true);
    }
}
