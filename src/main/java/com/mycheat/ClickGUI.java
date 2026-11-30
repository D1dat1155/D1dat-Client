package com.mycheat;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.List;

public class ClickGUI extends Screen {
    private static final int COLOR_SIDEBAR = 0xEE18181B; 
    private static final int COLOR_CONTENT = 0xEE202025; 
    private static final int COLOR_ACCENT = 0xFFFF9900;  
    private static final int COLOR_TEXT = 0xFFFFFFFF;
    private static final int COLOR_TEXT_DARK = 0xFFAAAAAA;

    private int selectedTab = 0;
    private final List<String> tabs = List.of("Combat", "Movement", "Render", "Misc", "Player");
    
    // ПУБЛИЧНЫЕ ПЕРЕМЕННЫЕ ДЛЯ СВЯЗИ С ГЛАВНЫМ КЛАССОМ
    public static boolean watermarkEnabled = true;
    public static boolean espEnabled = false;
    public static boolean autoSprintEnabled = false;

    public ClickGUI() {
        super(Text.literal("Gravity GUI"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Сброс цветов (лечит серый экран на серверах)
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        
        // Ванильный блюр
        super.renderBackground(context, mouseX, mouseY, delta);

        int startX = this.width / 2 - 200;
        int startY = this.height / 2 - 125;
        int sidebarWidth = 100;
        int contentWidth = 300;
        int height = 250;

        // Левая панель
        context.fill(startX, startY, startX + sidebarWidth, startY + height, COLOR_SIDEBAR);
        context.drawTextWithShadow(this.textRenderer, "§lGravity", startX + 10, startY + 12, COLOR_ACCENT);
        context.fill(startX + 10, startY + 25, startX + 90, startY + 26, COLOR_ACCENT);

        // Вкладки
        int tabY = startY + 40;
        for (int i = 0; i < tabs.size(); i++) {
            boolean isSelected = (i == selectedTab);
            int color = isSelected ? COLOR_ACCENT : COLOR_TEXT_DARK;
            if (isSelected) {
                context.fill(startX, tabY - 2, startX + 2, tabY + 10, COLOR_ACCENT);
            }
            context.drawTextWithShadow(this.textRenderer, tabs.get(i), startX + 15, tabY, color);
            tabY += 20;
        }

        // Правая панель
        int contentX = startX + sidebarWidth;
        context.fill(contentX, startY, contentX + contentWidth, startY + height, COLOR_CONTENT);
        context.drawTextWithShadow(this.textRenderer, tabs.get(selectedTab), contentX + 15, startY + 12, COLOR_TEXT);
        context.drawHorizontalLine(contentX + 15, contentX + contentWidth - 15, startY + 25, 0xFF444444);

        // Контент вкладок
        if (selectedTab == 2) { 
            drawToggle(context, "Watermark", contentX + 15, startY + 40, watermarkEnabled);
            drawToggle(context, "Box ESP", contentX + 15, startY + 70, espEnabled);
        } 
        else if (selectedTab == 1) {
            drawToggle(context, "AutoSprint", contentX + 15, startY + 40, autoSprintEnabled);
        }
        else {
            context.drawTextWithShadow(this.textRenderer, "Modules coming soon...", contentX + 15, startY + 40, COLOR_TEXT_DARK);
        }

        // Крестик
        context.drawTextWithShadow(this.textRenderer, "x", contentX + contentWidth - 15, startY + 12, 0xFFFF5555);
        RenderSystem.disableBlend();
    }

    private void drawToggle(DrawContext context, String name, int x, int y, boolean enabled) {
        context.drawTextWithShadow(this.textRenderer, name, x, y + 4, COLOR_TEXT);
        int toggleX = x + 230;
        int bgColor = enabled ? COLOR_ACCENT : 0xFF444444;
        context.fill(toggleX, y, toggleX + 30, y + 14, bgColor);
        int circleX = enabled ? toggleX + 18 : toggleX + 2;
        context.fill(circleX, y + 2, circleX + 10, y + 12, COLOR_TEXT); 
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

            // Клики по кнопкам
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
            else if (selectedTab == 1) {
                if (mouseX >= contentX + 245 && mouseX <= contentX + 275 && mouseY >= startY + 40 && mouseY <= startY + 54) {
                    autoSprintEnabled = !autoSprintEnabled;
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
