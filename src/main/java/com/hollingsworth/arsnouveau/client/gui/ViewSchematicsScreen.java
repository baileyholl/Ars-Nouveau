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
import net.minecraft.network.chat.Component;

import java.util.List;

public class ViewSchematicsScreen extends BaseScreen {
    List<SchematicManager.StructureLocations> structureLocations;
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
        addRenderableWidget(new GuiImageButton(screenLeft + 14, screenTop + 10, DocAssets.DC_ICON_CREATE, (b) ->{
            Minecraft.getInstance().setScreen(null);
            SchematicCaptureEvents.CAPTURE_HANDLER.startCapture();
        }));
        for(int i = 0; i < structureLocations.size(); i++){
            addRenderableWidget(new SchematicRow(screenLeft + 20, screenTop + 45 + i * 12, structureLocations.get(i)));
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        super.render(graphics, mouseX, mouseY, partialTicks);
        graphics.drawString(Minecraft.getInstance().font, Component.translatable("ars_nouveau.choose_structure"), screenLeft + 20, screenTop + 30, BaseBook.FONT_COLOR, false);
        DocClientUtils.blit(graphics, DocAssets.DC_GRAPHIC_LIST, screenLeft + 10, screenTop + 40);
    }
}
