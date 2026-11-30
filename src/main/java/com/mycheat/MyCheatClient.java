package com.mycheat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class MyCheatClient implements ClientModInitializer {
    public static KeyBinding openMenuKey;
    public static ClickGUI clickGUI;

    @Override
    public void onInitializeClient() {
        clickGUI = new ClickGUI();
        
        // Открытие меню на Right Shift
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mycheat.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.mycheat"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openMenuKey.wasPressed() && client.currentScreen == null) {
                client.setScreen(clickGUI);
            }
        });
    }
}
