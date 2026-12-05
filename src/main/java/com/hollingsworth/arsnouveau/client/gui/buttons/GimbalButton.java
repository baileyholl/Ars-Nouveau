package com.hollingsworth.arsnouveau.client.gui.buttons;

import com.hollingsworth.arsnouveau.api.documentation.DocAssets;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

public class GimbalButton extends ANButton {
    final DocAssets.BlitInfo image;

    public GimbalButton(int x, int y, DocAssets.BlitInfo image, OnPress onPress) {
        super(x, y, image.width(), image.height(), Component.empty(), onPress);
        this.image = image;
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        if (!this.visible) {
            return;
        }
        float alpha = isMouseOver(mouseX, mouseY) ? 1.0f : 100 / 255.0f;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.setColor(1.0f, 1.0f, 1.0f, alpha);
        graphics.blit(image.location(), getX(), getY(), image.u(), image.v(), width, height, image.width(), image.height());
        graphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
    }
}
