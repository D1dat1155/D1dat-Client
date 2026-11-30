package com.mycheat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.List;

public class ClickGUI extends Screen {
    private static final int COLOR_BG = 0xFF1E1E1E; 
    private static final int COLOR_ACCENT = 0xFFFFA500;  
    private static final int COLOR_TEXT = 0xFFFFFFFF;

    private final List<String> tabs = List.of("Combat", "Movement", "Render", "Misc", "Player");
    private int selectedTab = 0;

    public ClickGUI() {
        super(Text.literal("MyCheat GUI"));
    }

    // Обход блюра
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x80000000);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

        int startX = this.width / 2 - 150;
        int startY = this.height / 2 - 100;

        // Левая панель (вкладки)
        context.fill(startX, startY, startX + 100, startY + 200, COLOR_BG);
        context.drawText(this.textRenderer, "§lMyCheat", startX + 10, startY + 10, COLOR_ACCENT, false);

        int tabY = startY + 40;
        for (int i = 0; i < tabs.size(); i++) {
            int color = (i == selectedTab) ? COLOR_ACCENT : 0xFFAAAAAA;
            context.drawText(this.textRenderer, tabs.get(i), startX + 15, tabY, color, false);
            tabY += 20;
        }

        // Правая панель (контент)
        int contentX = startX + 100;
        context.fill(contentX, startY, contentX + 200, startY + 200, COLOR_BG);
        context.drawText(this.textRenderer, "Module: " + tabs.get(selectedTab), contentX + 10, startY + 10, COLOR_TEXT, false);
        
        if (selectedTab == 2) {
            context.drawText(this.textRenderer, "ESP: [OFF]", contentX + 10, startY + 40, 0xFFFF5555, false);
            context.drawText(this.textRenderer, "Watermark: [ON]", contentX + 10, startY + 60, 0xFF55FF55, false);
        } else {
            context.drawText(this.textRenderer, "Coming soon...", contentX + 10, startY + 40, 0xFFAAAAAA, false);
        }

        context.drawText(this.textRenderer, "X", contentX + 185, startY + 10, 0xFFFF5555, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int startX = this.width / 2 - 150;
        int startY = this.height / 2 - 100;

        // Закрытие на крестик
        if (button == 0 && mouseX >= startX + 285 && mouseX <= startX + 300 && mouseY >= startY + 5 && mouseY <= startY + 20) {
            this.close();
            return true;
        }

        // Клик по вкладкам
        int tabY = startY + 40;
        for (int i = 0; i < tabs.size(); i++) {
            if (button == 0 && mouseX >= startX + 10 && mouseX <= startX + 90 && mouseY >= tabY && mouseY <= tabY + 15) {
                this.selectedTab = i;
                return true;
            }
            tabY += 20;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
            }
