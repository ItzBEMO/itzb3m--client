package com.itzb3mpvp.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;

public class ItzB3MPvpClient implements ClientModInitializer {
    private static KeyBinding toggleSprintKey;
    private static KeyBinding fullbrightKey;
    private static boolean toggleSprint = false;
    private static final List<Long> leftClicks = new ArrayList<>();
    private static final List<Long> rightClicks = new ArrayList<>();

    public static int getCPS(boolean left) {
        long now = System.currentTimeMillis();
        List<Long> list = left ? leftClicks : rightClicks;
        list.removeIf(t -> now - t > 1000);
        return list.size();
    }

    @Override
    public void onInitializeClient() {
        toggleSprintKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.itzb3mpvp.togglesprint", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.itzb3mpvp"
        ));
        fullbrightKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.itzb3mpvp.fullbright", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F9, "category.itzb3mpvp"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.options == null) return;
            while (toggleSprintKey.wasPressed()) {
                toggleSprint = !toggleSprint;
                if (client.player != null) client.player.sendMessage(Text.literal("Toggle Sprint: " + (toggleSprint ? "ON" : "OFF")), true);
            }
            if (toggleSprint && client.player != null) client.options.sprintKey.setPressed(true);
        });

        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;
            int fps = client.getCurrentFps();
            drawContext.drawText(client.textRenderer, "ItzB3M0pvp | " + fps + " FPS", 10, 10, 0xFFFFFF, true);
            drawContext.drawText(client.textRenderer, "CPS: " + getCPS(true) + " | " + getCPS(false), 10, 22, 0x00FFAA, true);
        });
    }
}