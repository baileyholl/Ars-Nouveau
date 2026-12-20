package com.hollingsworth.arsnouveau.client.gui.drawing_case;

import com.hollingsworth.arsnouveau.api.documentation.DocAssets;
import com.hollingsworth.arsnouveau.client.gui.book.BaseBook;
import com.hollingsworth.arsnouveau.client.gui.buttons.FramedImageButton;
import com.hollingsworth.arsnouveau.common.network.Networking;
import com.hollingsworth.arsnouveau.common.network.PacketPrintSchematic;
import com.hollingsworth.nuggets.client.area_capture.StructureRenderData;
import com.hollingsworth.nuggets.client.gui.GuiHelpers;
import com.hollingsworth.nuggets.client.rendering.StatePos;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ViewSchematicScreen extends BaseDrawingCaseScreen{
    BoundingBox bounds;

    StructureTemplate structureTemplate;
    String owner;
    boolean uploadOnPrint;
    String name;
    SchematicPreviewWidget preview;

    public ViewSchematicScreen(StructureTemplate template, String owner, String name, boolean uploadOnPrint) {
        super();
        this.structureTemplate = template;
        this.owner = owner;
        this.uploadOnPrint = uploadOnPrint;
        this.name = name;
        Vec3i size = template.getSize();
        this.bounds = new BoundingBox(0, 0, 0, size.getX() - 1, size.getY() - 1, size.getZ() - 1);
    }

    @Override
    public void init() {
        super.init();
        if (preview != null) {
            preview.close();
        }
        preview = new SchematicPreviewWidget(screenLeft + 30, screenTop + 37, structureTemplate);
        addRenderableWidget(preview);


        addRenderableWidget(new FramedImageButton(screenLeft + 155, screenTop + 6, DocAssets.DC_ICON_PRINT, DocAssets.DC_BUTTON.width(), DocAssets.DC_BUTTON.height(), (b) -> {
            Networking.sendToServer(new PacketPrintSchematic(owner, name, uploadOnPrint ? Optional.of(structureTemplate) : Optional.empty()));
            Minecraft.getInstance().setScreen(null);
        }).withFrame(DocAssets.DC_BUTTON_FRAME, DocAssets.DC_BUTTON_FRAME));

        addRenderableWidget(new FramedImageButton(screenLeft + 169, screenTop + 6, DocAssets.DC_ICON_LIST_BLOCK, DocAssets.DC_BUTTON.width(), DocAssets.DC_BUTTON.height(), (b) -> {
            List<StatePos> statePos = new StructureRenderData(structureTemplate).statePosCache;
            Minecraft.getInstance().setScreen(new ViewBlockListScreen(StatePos.getItemList(statePos == null ? new ArrayList<>() : new ArrayList<>(statePos)), this));
        }).withFrame(DocAssets.DC_BUTTON_FRAME, DocAssets.DC_BUTTON_FRAME));
    }

    @Override
    public void tick() {
        super.tick();
        preview.tick();
    }

    @Override
    public void removed() {
        super.removed();
        preview.close();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        super.render(graphics, mouseX, mouseY, partialTicks);
        Vec3i size = structureTemplate.getSize();
        if (!name.isEmpty()) {
            graphics.drawString(font, Component.literal(name), screenLeft + 32, screenTop + 27, BaseBook.FONT_COLOR, false);
        }
        GuiHelpers.drawCenteredStringNoShadow(font, graphics, Component.literal(size.getX() + " x " + size.getY() + " x " + size.getZ()), screenLeft + 105, screenTop + 37 + preview.getHeight() + 2, BaseBook.FONT_COLOR);
    }

}
