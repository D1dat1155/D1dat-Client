package com.mycheat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class MyCheatClient implements ClientModInitializer {
    public static KeyBinding openMenuKey;
    public static ClickGUI clickGUI;

    @Override
    public void onInitializeClient() {
        clickGUI = new ClickGUI();

        // ТУТ ПРАВЫЙ ШИФТ
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mycheat.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "MyCheat"
        ));

        // Проверка в чате: если мод загрузился, ты увидишь это сообщение
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (client.player != null) {
                client.player.sendMessage(Text.literal("§a[MyCheat] Мод загружен! Нажми Right Shift для меню."), false);
            }
        });

        // Открытие меню
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openMenuKey.wasPressed() && client.currentScreen == null) {
                client.setScreen(clickGUI);
            }
        });
    }
}
