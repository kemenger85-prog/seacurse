package ru.seacurse;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class DocksScreen extends AbstractContainerScreen<DocksMenu> {
    private static final ResourceLocation TABLE =
            new ResourceLocation("textures/gui/container/crafting_table.png");

    public DocksScreen(DocksMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        titleLabelX = 29;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        g.blit(TABLE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        // закрываем сетку 3x3 и рисуем две ячейки
        g.fill(leftPos + 29, topPos + 16, leftPos + 83, topPos + 70, 0xFFC6C6C6);
        g.blit(TABLE, leftPos + 38, topPos + 34, 29, 16, 18, 18);
        g.blit(TABLE, leftPos + 56, topPos + 34, 29, 16, 18, 18);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partial);
        renderTooltip(g, mouseX, mouseY);
    }
}
