package com.hollingsworth.arsnouveau.client.gui;

import com.hollingsworth.arsnouveau.api.documentation.DocAssets;
import com.hollingsworth.nuggets.client.gui.BaseScreen;
import com.hollingsworth.nuggets.client.gui.ScenePreview;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class UploadSchematicScreen extends BaseScreen {
    BoundingBox bounds;

    StructureTemplate structureTemplate;

    ScenePreview scenePreview;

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
        scenePreview = new ScenePreview(screenLeft + 46, screenRight + 62, 100, 100, structureTemplate);
        scenePreview.setYaw(225);
        scenePreview.setPitch(30);
        addRenderableWidget(scenePreview);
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
    }
}
