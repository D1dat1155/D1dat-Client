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

        // --- ЛОГИКА ОТРИСОВКИ BOX ESP ---
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (!ClickGUI.espEnabled) return;
            
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world == null || client.player == null) return;

            MatrixStack matrices = context.matrixStack();
            Vec3d camPos = context.camera().getPos();
            
            VertexConsumerProvider.Immediate immediate = client.getBufferBuilders().getEntityVertexConsumers();
            VertexConsumer vertexConsumer = immediate.getBuffer(RenderLayer.getLines());

            matrices.push();
            // Сдвигаем матрицу в мировые координаты
            matrices.translate(-camPos.x, -camPos.y, -camPos.z);

            for (Entity entity : client.world.getEntities()) {
                // Рисуем только для игроков (не для мобов и не для себя)
                if (entity instanceof PlayerEntity && entity != client.player && entity.isAlive()) {
                    Box box = entity.getBoundingBox().expand(0.1); // Чуть увеличиваем коробку
                    
                    // Рисуем красный контур
                    drawBox(matrices, vertexConsumer, box, 1.0f, 0.0f, 0.0f, 1.0f); 
                }
            }
            matrices.pop();
            immediate.draw();
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openMenuKey.wasPressed() && client.currentScreen == null) {
                client.setScreen(clickGUI);
            }

            // Автоспринт
            if (ClickGUI.autoSprintEnabled && client.player != null) {
                if (client.options.forwardKey.isPressed() && !client.player.isSneaking() && client.player.getHungerManager().getFoodLevel() > 6) {
                    client.player.setSprinting(true);
                }
            }
        });
    }

    // Метод для ручной отрисовки 3D-коробки
    private static void drawBox(MatrixStack matrices, VertexConsumer vertexConsumer, Box box, float r, float g, float b, float a) {
        float x1 = (float) box.minX;
        float y1 = (float) box.minY;
        float z1 = (float) box.minZ;
        float x2 = (float) box.maxX;
        float y2 = (float) box.maxY;
        float z2 = (float) box.maxZ;

        // Нижняя часть
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x1, y1, z1).color(r, g, b, a).next();
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x2, y1, z1).color(r, g, b, a).next();
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x2, y1, z1).color(r, g, b, a).next();
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x2, y1, z2).color(r, g, b, a).next();
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x2, y1, z2).color(r, g, b, a).next();
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x1, y1, z2).color(r, g, b, a).next();
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x1, y1, z2).color(r, g, b, a).next();
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x1, y1, z1).color(r, g, b, a).next();

        // Верхняя часть
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x1, y2, z1).color(r, g, b, a).next();
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x2, y2, z1).color(r, g, b, a).next();
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x2, y2, z1).color(r, g, b, a).next();
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x2, y2, z2).color(r, g, b, a).next();
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x2, y2, z2).color(r, g, b, a).next();
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x1, y2, z2).color(r, g, b, a).next();
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x1, y2, z2).color(r, g, b, a).next();
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x1, y2, z1).color(r, g, b, a).next();

        // Вертикальные линии
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x1, y1, z1).color(r, g, b, a).next();
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x1, y2, z1).color(r, g, b, a).next();
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x2, y1, z1).color(r, g, b, a).next();
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x2, y2, z1).color(r, g, b, a).next();
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x2, y1, z2).color(r, g, b, a).next();
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x2, y2, z2).color(r, g, b, a).next();
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x1, y1, z2).color(r, g, b, a).next();
        vertexConsumer.vertex(matrices.peek().getPositionMatrix(), x1, y2, z2).color(r, g, b, a).next();
    }
}
