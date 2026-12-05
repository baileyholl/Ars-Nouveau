package com.hollingsworth.arsnouveau.client.gui;

import com.hollingsworth.arsnouveau.api.documentation.DocAssets;
import com.hollingsworth.arsnouveau.api.documentation.DocClientUtils;
import com.hollingsworth.arsnouveau.api.structure.SchematicManager;
import com.hollingsworth.arsnouveau.client.events.SchematicCaptureEvents;
import com.hollingsworth.arsnouveau.client.gui.book.BaseBook;
import com.hollingsworth.arsnouveau.client.gui.buttons.GuiImageButton;
import com.hollingsworth.arsnouveau.client.gui.buttons.SchematicRow;
import com.hollingsworth.nuggets.client.gui.BaseScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.List;

public class ViewSchematicsScreen extends BaseScreen {
    public static final int ROWS_PER_PAGE = 15;
    List<SchematicManager.StructureLocations> structureLocations;
    List<SchematicRow> rows = new ArrayList<>();
    int rowOffset = 0;
    boolean hasMoreElements = false;
    boolean hasPreviousElements = false;
    GuiImageButton upButton;
    GuiImageButton downButton;

    public ViewSchematicsScreen(List<SchematicManager.StructureLocations> serverLocations){
        super(Component.empty(), DocAssets.DC_BACKGROUND.width(), DocAssets.DC_BACKGROUND.height(), DocAssets.DC_BACKGROUND.location());
        this.structureLocations = serverLocations;
        var localStructures = SchematicManager.getClientLocations(Minecraft.getInstance().player.getUUID());
        for(var struct : localStructures){
            if(structureLocations.stream().noneMatch(s -> s.id().equals(struct.id()))){
                structureLocations.add(struct);
            }
        }
    }

    @Override
    public void init() {
        super.init();
        rows.clear();
        addRenderableWidget(new GuiImageButton(screenLeft + 14, screenTop + 10, DocAssets.DC_ICON_CREATE, (b) ->{
            Minecraft.getInstance().setScreen(null);
            SchematicCaptureEvents.CAPTURE_HANDLER.startCapture();
        }));
        upButton = new GuiImageButton(screenLeft + 125, screenTop + 238, DocAssets.BUTTON_UP, (b) -> {
            rowOffset = Math.max(rowOffset - 1, 0);
            layoutRows();
        }).withHoverImage(DocAssets.BUTTON_UP_HOVER);
        downButton = new GuiImageButton(screenLeft + 142, screenTop + 238, DocAssets.BUTTON_DOWN, (b) -> {
            rowOffset = rowOffset + 1;
            layoutRows();
        }).withHoverImage(DocAssets.BUTTON_DOWN_HOVER);
        addRenderableWidget(upButton);
        addRenderableWidget(downButton);
        layoutRows();
    }

    private void layoutRows() {
        for (SchematicRow row : rows) {
            removeWidget(row);
        }
        rows.clear();
        if (rowOffset >= structureLocations.size()) {
            rowOffset = 0;
        }
        List<SchematicManager.StructureLocations> sliced = structureLocations.subList(rowOffset, Math.min(rowOffset + ROWS_PER_PAGE, structureLocations.size()));
        for (int i = 0; i < sliced.size(); i++) {
            rows.add(addRenderableWidget(new SchematicRow(screenLeft + 20, screenTop + 45 + i * 12, sliced.get(i))));
        }
        hasMoreElements = rowOffset + ROWS_PER_PAGE < structureLocations.size();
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
        graphics.drawString(Minecraft.getInstance().font, Component.translatable("ars_nouveau.choose_structure"), screenLeft + 20, screenTop + 30, BaseBook.FONT_COLOR, false);
        DocClientUtils.blit(graphics, DocAssets.DC_GRAPHIC_LIST, screenLeft + 10, screenTop + 40);
    }
}
