package com.mycheat;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.List;

public class ClickGUI extends Screen {
    // Цвета Gravity
    private static final int COLOR_SIDEBAR = 0xEE18181B; 
    private static final int COLOR_CONTENT = 0xEE202025; 
    private static final int COLOR_ACCENT = 0xFFFF9900;  
    private static final int COLOR_TEXT = 0xFFFFFFFF;
    private static final int COLOR_TEXT_DARK = 0xFFAAAAAA;

    private int selectedTab = 0;
    private final List<String> tabs = List.of("Combat", "Movement", "Render", "Misc", "Player");
    
    // Настройки
    private boolean watermarkEnabled = true;
    private boolean espEnabled = false;
    private float blurStrength = 8.0f; // Ползунок (для красоты)

    public ClickGUI() {
        super(Text.literal("Gravity GUI"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // 1. СБРОС ЦВЕТА (лечит серый экран на серверах)
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();

        // 2. ВАНИЛЬНЫЙ БЛЮР (как на фото 2)
        super.renderBackground(context, mouseX, mouseY, delta);

        int startX = this.width / 2 - 200;
        int startY = this.height / 2 - 125;
        int sidebarWidth = 100;
        int contentWidth = 300;
        int height = 250;

        // 3. Левая панель
        context.fill(startX, startY, startX + sidebarWidth, startY + height, COLOR_SIDEBAR);
        
        // Логотип и полоска
        context.drawTextWithShadow(this.textRenderer, "§lGravity", startX + 10, startY + 12, COLOR_ACCENT);
        context.fill(startX + 10, startY + 25, startX + 90, startY + 26, COLOR_ACCENT);

        // Вкладки
        int tabY = startY + 40;
        for (int i = 0; i < tabs.size(); i++) {
            boolean isSelected = (i == selectedTab);
            int color = isSelected ? COLOR_ACCENT : COLOR_TEXT_DARK;
            
            if (isSelected) {
                context.fill(startX, tabY - 2, startX + 2, tabY + 10, COLOR_ACCENT); // Полоска слева
            }
            context.drawTextWithShadow(this.textRenderer, tabs.get(i), startX + 15, tabY, color);
            tabY += 20;
        }

        // 4. Правая панель
        int contentX = startX + sidebarWidth;
        context.fill(contentX, startY, contentX + contentWidth, startY + height, COLOR_CONTENT);
        
        // Заголовок
        context.drawTextWithShadow(this.textRenderer, tabs.get(selectedTab), contentX + 15, startY + 12, COLOR_TEXT);
        context.drawHorizontalLine(contentX + 15, contentX + contentWidth - 15, startY + 25, 0xFF444444);

        // Контент вкладки Render
        if (selectedTab == 2) { 
            drawToggle(context, "Watermark", contentX + 15, startY + 40, watermarkEnabled);
            drawToggle(context, "ESP (Players)", contentX + 15, startY + 70, espEnabled);
            drawSlider(context, "Blur Strength", contentX + 15, startY + 100, blurStrength);
        } else {
            context.drawTextWithShadow(this.textRenderer, "Modules coming soon...", contentX + 15, startY + 40, COLOR_TEXT_DARK);
        }

        // Кнопка закрытия (крестик)
        context.drawTextWithShadow(this.textRenderer, "x", contentX + contentWidth - 15, startY + 12, 0xFFFF5555);

        // ОБЯЗАТЕЛЬНО ВЫКЛЮЧАЕМ BLEND, ЧТОБЫ НЕ ЛОМАТЬ ИГРУ
        RenderSystem.disableBlend();
    }

    // Красивый оранжевый переключатель
    private void drawToggle(DrawContext context, String name, int x, int y, boolean enabled) {
        context.drawTextWithShadow(this.textRenderer, name, x, y + 4, COLOR_TEXT);
        
        int toggleX = x + 230;
        int bgColor = enabled ? COLOR_ACCENT : 0xFF444444;
        context.fill(toggleX, y, toggleX + 30, y + 14, bgColor); // Фон кнопки
        
        // Кружочек
        int circleX = enabled ? toggleX + 18 : toggleX + 2;
        context.fill(circleX, y + 2, circleX + 10, y + 12, COLOR_TEXT); 
    }

    // Красивый ползунок
    private void drawSlider(DrawContext context, String name, int x, int y, float value) {
        context.drawTextWithShadow(this.textRenderer, name, x, y, COLOR_TEXT);
        
        int sliderX = x + 150;
        int sliderY = y + 10;
        int width = 100;
        
        context.fill(sliderX, sliderY, sliderX + width, sliderY + 4, 0xFF444444); // Задний фон
        int fillWidth = (int) ((value / 10.0f) * width);
        context.fill(sliderX, sliderY, sliderX + fillWidth, sliderY + 4, COLOR_ACCENT); // Оранжевая заливка
        
        context.fill(sliderX + fillWidth - 3, sliderY - 3, sliderX + fillWidth + 3, sliderY + 7, COLOR_TEXT); // Кружок
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int startX = this.width / 2 - 200;
        int startY = this.height / 2 - 125;
        int sidebarWidth = 100;
        int contentX = startX + sidebarWidth;

        if (button == 0) {
            // Клик по вкладкам
            int tabY = startY + 40;
            for (int i = 0; i < tabs.size(); i++) {
                if (mouseX >= startX + 10 && mouseX <= startX + sidebarWidth && mouseY >= tabY && mouseY <= tabY + 15) {
                    this.selectedTab = i;
                    return true;
                }
                tabY += 20;
            }

            // Клик по крестику
            if (mouseX >= contentX + 285 && mouseX <= contentX + 300 && mouseY >= startY + 5 && mouseY <= startY + 20) {
                this.close();
                return true;
            }

            // Клик по переключателям
            if (selectedTab == 2) {
                if (mouseX >= contentX + 245 && mouseX <= contentX + 275 && mouseY >= startY + 40 && mouseY <= startY + 54) {
                    watermarkEnabled = !watermarkEnabled;
                    return true;
                }
                if (mouseX >= contentX + 245 && mouseX <= contentX + 275 && mouseY >= startY + 70 && mouseY <= startY + 84) {
                    espEnabled = !espEnabled;
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
                    }
