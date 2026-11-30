package com.mycheat;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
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

        // 1. Открытие по кнопке G (мобилки ее видят лучше)
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mycheat.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "MyCheat"
        ));

        // 2. ОТКРЫТИЕ ЧЕРЕЗ КОМАНДУ /menu (Спасательный круг для телефонов)
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("menu").executes(context -> {
                MinecraftClient client = context.getSource().getClient();
                client.execute(() -> client.setScreen(clickGUI));
                return 1;
            }));
        });

        // 3. Сообщение в чат (проверка, что мод загрузился)
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (client.player != null) {
                client.player.sendMessage(Text.literal("§a[MyCheat] Успешно загружен! Напиши /menu или нажми G."), false);
            }
        });

        // 4. Открытие меню по кнопке
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openMenuKey.wasPressed() && client.currentScreen == null) {
                client.setScreen(clickGUI);
            }
        });
    }
}
