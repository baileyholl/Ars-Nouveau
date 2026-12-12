package com.hollingsworth.arsnouveau.client.gui.drawing_case;

import com.hollingsworth.arsnouveau.api.documentation.DocAssets;
import com.hollingsworth.arsnouveau.api.documentation.DocClientUtils;
import com.hollingsworth.arsnouveau.client.gui.book.BaseBook;
import com.hollingsworth.arsnouveau.client.gui.buttons.BlockListRow;
import com.hollingsworth.arsnouveau.client.gui.buttons.GuiImageButton;
import com.hollingsworth.nuggets.client.gui.GuiHelpers;
import com.hollingsworth.nuggets.common.util.ItemStackKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ViewBlockListScreen extends BaseDrawingCaseScreen {
    public static final int ROWS_PER_PAGE = 13;
    List<Map.Entry<ItemStackKey, Integer>> blockList;
    int total;
    Screen parent;
    List<BlockListRow> rows = new ArrayList<>();
    int rowOffset = 0;
    boolean hasMoreElements = false;
    boolean hasPreviousElements = false;
    GuiImageButton upButton;
    GuiImageButton downButton;

    public ViewBlockListScreen(Map<ItemStackKey, Integer> blockList, Screen parent) {
        super();
        this.blockList = new ArrayList<>(blockList.entrySet());
        this.blockList.sort(Map.Entry.<ItemStackKey, Integer>comparingByValue().reversed());
        this.total = blockList.values().stream().mapToInt(Integer::intValue).sum();
        this.parent = parent;
    }

    @Override
    public void init() {
        super.init();
        rows.clear();
        addBackButton(v -> Minecraft.getInstance().setScreen(parent));
        upButton = new GuiImageButton(screenLeft + 125, screenTop + 212, DocAssets.BUTTON_UP, (b) -> {
            rowOffset = Math.max(rowOffset - 1, 0);
            layoutRows();
        }).withHoverImage(DocAssets.BUTTON_UP_HOVER);
        downButton = new GuiImageButton(screenLeft + 142, screenTop + 212, DocAssets.BUTTON_DOWN, (b) -> {
            rowOffset = rowOffset + 1;
            layoutRows();
        }).withHoverImage(DocAssets.BUTTON_DOWN_HOVER);
        addRenderableWidget(upButton);
        addRenderableWidget(downButton);
        layoutRows();
    }

    private void layoutRows() {
        for (BlockListRow row : rows) {
            removeWidget(row);
        }
        rows.clear();
        if (rowOffset >= blockList.size()) {
            rowOffset = 0;
        }
        List<Map.Entry<ItemStackKey, Integer>> sliced = blockList.subList(rowOffset, Math.min(rowOffset + ROWS_PER_PAGE, blockList.size()));
        for (int i = 0; i < sliced.size(); i++) {
            rows.add(addRenderableWidget(new BlockListRow(screenLeft + 20, screenTop + 44 + i * 12, sliced.get(i).getKey().getStack(), sliced.get(i).getValue())));
        }
        hasMoreElements = rowOffset + ROWS_PER_PAGE < blockList.size();
        hasPreviousElements = rowOffset > 0;
        upButton.visible = hasPreviousElements;
        upButton.active = hasPreviousElements;
        downButton.visible = hasMoreElements;
        downButton.active = hasMoreElements;
    }

    @Override
    public boolean mouseScrolled(double pMouseX, double pMouseY, double pScrollX, double pScrollY) {
        if (pScrollY < 0 && hasMoreElements) {
            rowOffset = rowOffset + 1;
        } else if (pScrollY > 0 && hasPreviousElements) {
            rowOffset = rowOffset - 1;
        } else {
            return true;
        }
        layoutRows();
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
        return true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        super.render(graphics, mouseX, mouseY, partialTicks);
        DocClientUtils.blit(graphics, DocAssets.DC_GRAPHIC_LIST2, screenLeft + 10, screenTop + 40);
        graphics.drawString(font, Component.translatable("ars_nouveau.blocks"), screenLeft + 20, screenTop + 31, BaseBook.FONT_COLOR, false);
        graphics.drawString(font, Component.translatable("ars_nouveau.qty"), screenLeft + 143, screenTop + 31, BaseBook.FONT_COLOR, false);
        graphics.drawString(font, Component.translatable("ars_nouveau.total"), screenLeft + 104, screenTop + 201, BaseBook.FONT_COLOR, false);
        GuiHelpers.drawCenteredStringNoShadow(font, graphics, Component.literal(String.valueOf(total)), screenLeft + 152, screenTop + 201, BaseBook.FONT_COLOR);
    }
}
