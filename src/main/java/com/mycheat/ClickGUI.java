package com.mycheat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.List;

public class ClickGUI extends Screen {
    // Цвета (Темный фон, оранжевый акцент)
    private static final int COLOR_SIDEBAR = 0xEE1A1A1A; 
    private static final int COLOR_CONTENT = 0xEE252525; 
    private static final int COLOR_ACCENT = 0xFFFFA500;  
    private static final int COLOR_TEXT = 0xFFFFFFFF;
    private static final int COLOR_TEXT_DARK = 0xFFAAAAAA;

    private int selectedTab = 0;
    private final List<String> tabs = List.of("Combat", "Movement", "Render", "Misc", "Player");
    
    // Функции
    private boolean watermarkEnabled = true;
    private boolean espEnabled = false;

    public ClickGUI() {
        super(Text.literal("Gravity GUI"));
    }

    // ОБХОД БЛЮРА (не вызываем super.renderBackground)
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Просто легкое затемнение вместо размытия
        context.fill(0, 0, this.width, this.height, 0x60000000);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

        int startX = this.width / 2 - 200;
        int startY = this.height / 2 - 125;
        int sidebarWidth = 100;
        int contentWidth = 300;
        int height = 250;

        // Левая панель
        context.fill(startX, startY, startX + sidebarWidth, startY + height, COLOR_SIDEBAR);
        
        // Название
        context.drawText(this.textRenderer, "§lGravity", startX + 10, startY + 10, COLOR_ACCENT, false);

        // Вкладки
        int tabY = startY + 40;
        for (int i = 0; i < tabs.size(); i++) {
            boolean isSelected = (i == selectedTab);
            int color = isSelected ? COLOR_ACCENT : COLOR_TEXT_DARK;
            
            context.drawText(this.textRenderer, tabs.get(i), startX + 20, tabY, color, false);
            tabY += 20;
        }

        // Правая панель
        int contentX = startX + sidebarWidth;
        context.fill(contentX, startY, contentX + contentWidth, startY + height, COLOR_CONTENT);
        
        // Заголовок
        context.drawText(this.textRenderer, tabs.get(selectedTab), contentX + 15, startY + 10, COLOR_TEXT, false);
        
        // Исправленная линия (drawHorizontalLine)
        context.drawHorizontalLine(contentX + 15, contentX + contentWidth - 15, startY + 25, 0xFF444444);

        // Контент вкладки Render
        if (selectedTab == 2) { 
            drawToggle(context, "Watermark", contentX + 15, startY + 40, watermarkEnabled);
            drawToggle(context, "ESP", contentX + 15, startY + 65, espEnabled);
        } else {
            context.drawText(this.textRenderer, "Modules coming soon...", contentX + 15, startY + 40, COLOR_TEXT_DARK, false);
        }

        // Кнопка закрытия (крестик)
        context.drawText(this.textRenderer, "x", contentX + contentWidth - 15, startY + 10, 0xFFFF5555, false);
    }

    private void drawToggle(DrawContext context, String name, int x, int y, boolean enabled) {
        context.drawText(this.textRenderer, name, x, y + 4, COLOR_TEXT, false);
        
        int toggleX = x + 150;
        int bgColor = enabled ? COLOR_ACCENT : 0xFF444444;
        context.fill(toggleX, y, toggleX + 25, y + 12, bgColor);
        
        int circleX = enabled ? toggleX + 15 : toggleX + 2;
        context.fill(circleX, y + 2, circleX + 8, y + 10, COLOR_TEXT);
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
                if (mouseX >= startX + 15 && mouseX <= startX + sidebarWidth && mouseY >= tabY && mouseY <= tabY + 15) {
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
                if (mouseX >= contentX + 165 && mouseX <= contentX + 190 && mouseY >= startY + 40 && mouseY <= startY + 52) {
                    watermarkEnabled = !watermarkEnabled;
                    return true;
                }
                if (mouseX >= contentX + 165 && mouseX <= contentX + 190 && mouseY >= startY + 65 && mouseY <= startY + 77) {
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
