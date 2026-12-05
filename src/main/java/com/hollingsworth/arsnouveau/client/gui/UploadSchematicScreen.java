package com.hollingsworth.arsnouveau.client.gui;

import com.hollingsworth.arsnouveau.api.documentation.DocAssets;
import com.hollingsworth.arsnouveau.api.documentation.DocClientUtils;
import com.hollingsworth.arsnouveau.client.gui.book.BaseBook;
import com.hollingsworth.nuggets.client.gui.BaseScreen;
import com.hollingsworth.nuggets.client.gui.ScenePreview;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class UploadSchematicScreen extends BaseScreen {
    BoundingBox bounds;

    StructureTemplate structureTemplate;

    ScenePreview scenePreview;

    NoShadowTextField nameField;

    public UploadSchematicScreen(StructureTemplate template, BoundingBox bounds) {
        super(Component.empty(), DocAssets.DC_BACKGROUND.width(), DocAssets.DC_BACKGROUND.height(), DocAssets.DC_BACKGROUND.location());
        this.bounds = bounds;
        this.structureTemplate = template;
    }

    @Override
    public void init() {
        super.init();
        if (scenePreview != null) {
            scenePreview.close();
        }
        scenePreview = new ScenePreview(screenLeft + 46, screenTop + 62, 100, 100, structureTemplate);
        scenePreview.setYaw(225);
        scenePreview.setPitch(30);
        addRenderableWidget(scenePreview);
        nameField = new NoShadowTextField(font, screenLeft + 24, screenTop + 38, 140, 12, nameField, Component.translatable("ars_nouveau.schematic_gui.type_here"));
        nameField.setBordered(false);
        nameField.setTextColor(BaseBook.FONT_COLOR);
        if (nameField.getValue().isEmpty()) {
            nameField.setSuggestion(Component.translatable("ars_nouveau.schematic_gui.type_here").getString());
        }
        nameField.setResponder(val -> nameField.setSuggestion(val.isEmpty() ? Component.translatable("ars_nouveau.schematic_gui.type_here").getString() : ""));
        addRenderableWidget(nameField);
    }

    @Override
    public void tick() {
        super.tick();
        scenePreview.tick();
    }

    @Override
    public void removed() {
        super.removed();
        scenePreview.close();
    }
    
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        super.render(graphics, mouseX, mouseY, partialTicks);
        int yOffset = 50;
        DocClientUtils.blit(graphics, DocAssets.DC_BORDER_PREVIEW, screenLeft + 20, screenTop + yOffset);
        yOffset += DocAssets.DC_BORDER_PREVIEW.height() + 2;
        Vec3i size = structureTemplate.getSize();
        graphics.drawString(font, size.getX() + " x " + size.getY() + " x " + size.getZ(), screenLeft + 72, screenTop + yOffset, BaseBook.FONT_COLOR, false);
    }
}
