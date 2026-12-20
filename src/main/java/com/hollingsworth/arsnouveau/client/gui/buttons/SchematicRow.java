package com.hollingsworth.arsnouveau.client.gui.buttons;

import com.hollingsworth.arsnouveau.api.documentation.DocAssets;
import com.hollingsworth.arsnouveau.api.structure.SchematicManager;
import com.hollingsworth.arsnouveau.client.gui.book.BaseBook;
import com.hollingsworth.arsnouveau.client.gui.drawing_case.ViewSchematicScreen;
import com.hollingsworth.arsnouveau.common.network.Networking;
import com.hollingsworth.arsnouveau.common.network.PacketRequestSchematic;
import com.hollingsworth.arsnouveau.common.network.PacketSchematicDownload;
import com.hollingsworth.nuggets.client.gui.GuiHelpers;
import com.hollingsworth.nuggets.client.gui.NestedWidgets;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class SchematicRow extends AbstractWidget implements NestedWidgets {
    SchematicManager.StructureLocations location;

    public SchematicRow(int x, int y, SchematicManager.StructureLocations location) {
        super(x, y, 200, 10, Component.empty());
        this.location = location;
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        String name = location.id();
        guiGraphics.drawString(Minecraft.getInstance().font, Component.literal(name.substring(0, Math.min(name.length(), 20))), x, y, GuiHelpers.isMouseInRelativeRange(mouseX, mouseY, this) ? ChatFormatting.DARK_PURPLE.getColor() : BaseBook.FONT_COLOR, false);
    }

    @Override
    public void onClick(double mouseX, double mouseY, int button) {
        super.onClick(mouseX, mouseY, button);
        if(isHovered()){
            Minecraft minecraft = Minecraft.getInstance();
            Path path = SchematicManager.getPath(minecraft.level, location.owner(), location.id());
            if(!Files.exists(path) && minecraft.hasSingleplayerServer()){
                path = SchematicManager.getUploadedPath(location.owner(), location.id());
            }
            if(Files.exists(path)){
                StructureTemplate template = SchematicManager.loadStructure(minecraft.level, path);
                minecraft.setScreen(new ViewSchematicScreen(template, location.owner(), location.id(), location.isClientSide()));
            }else if(PacketSchematicDownload.PENDING_DOWNLOADS.add(location.id())){
                Networking.sendToServer(new PacketRequestSchematic(location.owner(), location.id()));
            }
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {

    }

    @Override
    public void addBeforeParent(List<AbstractWidget> widgets) {
        int offset = 125;
        widgets.add(new GuiImageButton(x + offset, y + 2, DocAssets.FAVORITE_ICON, (b) ->{
            System.out.println("on favorite");
        }));
        offset += 10;
        if(location.isClientSide()){
            widgets.add(new GuiImageButton(x + offset, y + 2, DocAssets.DC_ICON_LOCAL, (b) ->{
                System.out.println("on local");
            }));
        }else{
            widgets.add(new GuiImageButton(x + offset, y + 2, DocAssets.DC_ICON_SERVER, (b) ->{
                System.out.println("on server");
            }));
        }
    }
}
