package com.hollingsworth.arsnouveau.client.gui;

import com.hollingsworth.arsnouveau.api.documentation.DocAssets;
import com.hollingsworth.arsnouveau.api.documentation.DocClientUtils;
import com.hollingsworth.arsnouveau.api.structure.SchematicManager;
import com.hollingsworth.arsnouveau.client.events.SchematicCaptureEvents;
import com.hollingsworth.arsnouveau.client.gui.book.BaseBook;
import com.hollingsworth.arsnouveau.client.gui.buttons.GuiImageButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.List;

public class ViewSchematicsScreen extends BaseBook {
    List<SchematicManager.StructureLocations> structureLocations;
    public ViewSchematicsScreen(List<SchematicManager.StructureLocations> serverLocations){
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
        addRenderableWidget(new GuiImageButton(bookLeft + 2, bookTop + 10, DocAssets.SPELLSTYLE_SOLID_MODE, (b) ->{
            Minecraft.getInstance().setScreen(null);
            SchematicCaptureEvents.CAPTURE_HANDLER.startCapture();
        }));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        super.render(graphics, mouseX, mouseY, partialTicks);
        for(int i = 0; i < structureLocations.size(); i++){
            var structure = structureLocations.get(i);
            graphics.drawString(minecraft.font, Component.literal(structure.id().toString()), bookLeft + 2, bookTop + 10 + 10 * i, BaseBook.FONT_COLOR, false);
        }
    }
}
