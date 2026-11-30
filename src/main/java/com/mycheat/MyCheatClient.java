package com.mycheat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class MyCheatClient implements ClientModInitializer {
    public static KeyBinding openMenuKey;
    public static ClickGUI clickGUI;

    @Override
    public void onInitializeClient() {
        clickGUI = new ClickGUI();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mycheat.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "MyCheat"
        ));

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (client.player != null) {
                client.player.sendMessage(Text.literal("§a[MyCheat] Загружен! /menu для открытия."), false);
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openMenuKey.wasPressed() && client.currentScreen == null) {
                client.setScreen(clickGUI);
            }

            // --- ЛОГИКА AUTO-SPRINT ---
            if (ClickGUI.autoSprintEnabled && client.player != null) {
                if (client.options.forwardKey.isPressed() && !client.player.isSneaking() && client.player.getHungerManager().getFoodLevel() > 6) {
                    client.player.setSprinting(true);
                }
            }

            // --- ЛОГИКА ESP (GLOW) ---
            if (client.world != null) {
                for (Entity entity : client.world.getEntities()) {
                    // Если это игрок и это не мы сами
                    if (entity instanceof PlayerEntity && entity != client.player) {
                        if (ClickGUI.espEnabled) {
                            entity.setGlowing(true); // Включаем свечение сквозь стены
                        } else {
                            entity.setGlowing(false); // Выключаем
                        }
                    }
                }
            }
        });
    }
}
