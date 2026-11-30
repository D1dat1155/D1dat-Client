package com.mycheat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;

public class ClickGUI extends Screen {
    // Цвета (Темно-серый фон и фиолетовый акцент)
    private static final int COLOR_BG = 0xE01E1E28;       
    private static final int COLOR_ACCENT = 0xFF8A2BE2;   
    private static final int COLOR_TEXT = 0xFFFFFFFF;       

    private int selectedTab = 0;
    private final List<String> tabs = List.of("Combat", "Movement", "Visuals", "Targets", "Misc");

    public ClickGUI() {
        super(Text.literal("ClickGUI"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // 1. Затемняем фон игры
        context.fill(0, 0, this.width, this.height, 0x80000000);

        // 2. Левая панель с вкладками
        int panelX = 50;
        int panelY = 50;
        int panelWidth = 100;
        context.fill(panelX, panelY, panelX + panelWidth, panelY + 200, COLOR_BG);

        int tabY = panelY + 10;
        for (int i = 0; i < tabs.size(); i++) {
            int tabColor = (i == selectedTab) ? COLOR_ACCENT : 0x20FFFFFF;
            context.fill(panelX + 5, tabY, panelX + panelWidth - 5, tabY + 20, tabColor);
            context.drawText(this.textRenderer, tabs.get(i), panelX + 10, tabY + 6, COLOR_TEXT, false);
            tabY += 25;
        }

        // 3. Правая панель контента
        int contentX = panelX + panelWidth;
        context.fill(contentX, panelY, contentX + 250, panelY + 200, COLOR_BG);
        context.drawText(this.textRenderer, "Settings for: " + tabs.get(selectedTab), contentX + 10, panelY + 10, COLOR_TEXT, false);

        // 4. Кнопка ESP: OFF (как на скрине)
        if (selectedTab == 2) { // Если выбрана вкладка Visuals
            int btnX = contentX + 10;
            int btnY = panelY + 40;
            context.fill(btnX, btnY, btnX + 120, btnY + 20, 0xFF333333);
            context.drawText(this.textRenderer, "ESP: OFF", btnX + 10, btnY + 6, 0xFFFF5555, false);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int panelX = 50;
            int panelY = 50;
            int tabY = panelY + 10;
            for (int i = 0; i < tabs.size(); i++) {
                if (mouseX >= panelX + 5 && mouseX <= panelX + 95 && mouseY >= tabY && mouseY <= tabY + 20) {
                    this.selectedTab = i;
                    return true;
                }
                tabY += 25;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
