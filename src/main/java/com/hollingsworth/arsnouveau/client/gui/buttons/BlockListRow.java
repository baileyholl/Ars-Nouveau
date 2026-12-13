package com.hollingsworth.arsnouveau.client.gui.buttons;

import com.hollingsworth.arsnouveau.client.gui.book.BaseBook;
import com.hollingsworth.arsnouveau.client.gui.utils.RenderUtils;
import com.hollingsworth.nuggets.client.gui.GuiHelpers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class BlockListRow extends AbstractWidget {
    ItemStack stack;
    int count;

    public BlockListRow(int x, int y, ItemStack stack, int count) {
        super(x, y, 150, 10, Component.empty());
        this.stack = stack;
        this.count = count;
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        var pose = guiGraphics.pose();
        pose.pushPose();
        pose.translate(0, -0.5, 0);
        RenderUtils.drawItemAsIcon(stack, guiGraphics, x - 3, y - 3, 8, false);
        pose.popPose();
        String name = stack.getHoverName().getString();
        guiGraphics.drawString(Minecraft.getInstance().font, name.substring(0, Math.min(name.length(), 24)), x + 12, y + 1, BaseBook.FONT_COLOR, false);
//        DocClientUtils.drawStringScaled(guiGraphics, Component.literal(name.substring(0, Math.min(name.length(), 24))), x + 10, y + 1, BaseBook.FONT_COLOR, 0.8f, false);
        Font font = Minecraft.getInstance().font;
        Component countText = Component.literal(String.valueOf(count));//.withStyle(Style.EMPTY.withFont(Minecraft.UNIFORM_FONT));
//        guiGraphics.drawString(Minecraft.getInstance().font, countText, x + 133 - font.width(countText), y + 1, BaseBook.FONT_COLOR, false);
        GuiHelpers.drawCenteredStringNoShadow(Minecraft.getInstance().font, guiGraphics, countText, x + 136, y + 1, BaseBook.FONT_COLOR);
//        DocClientUtils.drawStringScaled(guiGraphics, countText, x + 133 - font.width(countText), y + 1, BaseBook.FONT_COLOR, 0.8f, false);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {

    }
}
