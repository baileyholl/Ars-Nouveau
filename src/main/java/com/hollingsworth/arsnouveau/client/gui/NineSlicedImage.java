package com.hollingsworth.arsnouveau.client.gui;

import com.hollingsworth.arsnouveau.api.documentation.DocAssets;
import net.minecraft.client.gui.GuiGraphics;

public record NineSlicedImage(DocAssets.BlitInfo blitInfo, int left, int top, int right, int bottom) {

    public NineSlicedImage(DocAssets.BlitInfo blitInfo, int horizontalOffset, int verticalOffset) {
        this(blitInfo, horizontalOffset, verticalOffset, horizontalOffset, verticalOffset);
    }

    public void draw(GuiGraphics guiGraphics, int x, int y) {
        draw(guiGraphics, x, y, blitInfo.width(), blitInfo.height());
    }

    public void draw(GuiGraphics guiGraphics, int x, int y, int width, int height) {
        int texW = blitInfo.width();
        int texH = blitInfo.height();
        int midTexW = texW - left - right;
        int midTexH = texH - top - bottom;
        int midW = width - left - right;
        int midH = height - top - bottom;

        guiGraphics.blit(blitInfo.location(), x, y, 0, 0, left, top, texW, texH);
        guiGraphics.blit(blitInfo.location(), x + left, y, midW, top, left, 0, midTexW, top, texW, texH);
        guiGraphics.blit(blitInfo.location(), x + width - right, y, texW - right, 0, right, top, texW, texH);

        guiGraphics.blit(blitInfo.location(), x, y + top, left, midH, 0, top, left, midTexH, texW, texH);
        guiGraphics.blit(blitInfo.location(), x + left, y + top, midW, midH, left, top, midTexW, midTexH, texW, texH);
        guiGraphics.blit(blitInfo.location(), x + width - right, y + top, right, midH, texW - right, top, right, midTexH, texW, texH);

        guiGraphics.blit(blitInfo.location(), x, y + height - bottom, 0, texH - bottom, left, bottom, texW, texH);
        guiGraphics.blit(blitInfo.location(), x + left, y + height - bottom, midW, bottom, left, texH - bottom, midTexW, bottom, texW, texH);
        guiGraphics.blit(blitInfo.location(), x + width - right, y + height - bottom, texW - right, texH - bottom, right, bottom, texW, texH);
    }
}
