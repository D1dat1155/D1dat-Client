package com.mycheat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.renderer.ShapeRenderer; // ИСПРАВЛЕННЫЙ ИМПОРТ ДЛЯ 1.21.1
import org.lwjgl.glfw.GLFW;

public class MyCheatClient implements ClientModInitializer {
    public static KeyBinding openMenuKey;
    public static ClickGUI clickGUI;

    @Override
    public void onInitializeClient() {
        clickGUI = new ClickGUI();

        // Меню на Правый Шифт
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mycheat.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "MyCheat"
        ));

        // Приветствие в чате
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (client.player != null) {
                client.player.sendMessage(Text.literal("§a[MyCheat] Загружен! /menu для открытия."), false);
            }
        });

        // --- ОТРИСОВКА BOX ESP ---
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (!ClickGUI.espEnabled) return;
            
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world == null || client.player == null) return;

            MatrixStack matrices = context.matrixStack();
            Vec3d camPos = context.camera().getPos();
            
            VertexConsumerProvider.Immediate immediate = client.getBufferBuilders().getEntityVertexConsumers();
            VertexConsumer vertexConsumer = immediate.getBuffer(RenderLayer.getLines());

            matrices.push();
            matrices.translate(-camPos.x, -camPos.y, -camPos.z);

            for (Entity entity : client.world.getEntities()) {
                if (entity instanceof PlayerEntity && entity != client.player && entity.isAlive()) {
                    Box box = entity.getBoundingBox().expand(0.1);
                    ShapeRenderer.renderLineBox(matrices, vertexConsumer, box, 1.0f, 0.0f, 0.0f, 1.0f);
                }
            }
            matrices.pop();
            immediate.draw();
        });

        // Логика каждый тик (Автоспринт и открытие меню)
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openMenuKey.wasPressed() && client.currentScreen == null) {
                client.setScreen(clickGUI);
            }

            if (ClickGUI.autoSprintEnabled && client.player != null) {
                if (client.options.forwardKey.isPressed() && !client.player.isSneaking() && client.player.getHungerManager().getFoodLevel() > 6) {
                    client.player.setSprinting(true);
                }
            }
        });
    }
                                                }
