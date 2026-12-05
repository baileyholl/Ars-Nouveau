package com.hollingsworth.arsnouveau.client.gui;

import com.hollingsworth.arsnouveau.api.documentation.DocAssets;
import com.hollingsworth.arsnouveau.api.documentation.DocClientUtils;
import com.hollingsworth.arsnouveau.client.gui.book.BaseBook;
import com.hollingsworth.arsnouveau.client.gui.buttons.FramedImageButton;
import com.hollingsworth.arsnouveau.client.gui.buttons.GimbalButton;
import com.hollingsworth.nuggets.client.gui.BaseScreen;
import com.hollingsworth.nuggets.client.gui.GuiHelpers;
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
        addRenderableWidget(new FramedImageButton(screenLeft + 150, screenTop + 7, DocAssets.DC_ICON_CONFIRM, DocAssets.DC_BUTTON.width(), DocAssets.DC_BUTTON.height(), (b) -> {

        }).withFrame(DocAssets.DC_BUTTON_FRAME, DocAssets.DC_BUTTON_FRAME));
        addRenderableWidget(new FramedImageButton(screenLeft + 162, screenTop + 7, DocAssets.DC_ICON_LIST_BLOCK, DocAssets.DC_BUTTON.width(), DocAssets.DC_BUTTON.height(), (b) -> {

        }).withFrame(DocAssets.DC_BUTTON_FRAME, DocAssets.DC_BUTTON_FRAME));
        if (scenePreview != null) {
            scenePreview.close();
        }
        scenePreview = new ScenePreview(screenLeft + 46, screenTop + 75, 100, 100, structureTemplate);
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
        int gimbalX = screenLeft + 149;
        int gimbalY = screenTop + 54;
        addRenderableWidget(new GimbalButton(gimbalX + 3, gimbalY + 3, DocAssets.DC_GIMBAL_NORTHWEST, b -> setView(135)));
        addRenderableWidget(new GimbalButton(gimbalX + 9, gimbalY + 3, DocAssets.DC_GIMBAL_NORTHEAST, b -> setView(225)));
        addRenderableWidget(new GimbalButton(gimbalX + 3, gimbalY + 9, DocAssets.DC_GIMBAL_SOUTHWEST, b -> setView(45)));
        addRenderableWidget(new GimbalButton(gimbalX + 9, gimbalY + 9, DocAssets.DC_GIMBAL_SOUTHEAST, b -> setView(315)));
    }

    private void setView(int yaw) {
        scenePreview.setYaw(yaw);
        scenePreview.setPitch(30);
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
        DocClientUtils.blit(graphics, DocAssets.DC_GIMBAL_CARDINAL, screenLeft + 149, screenTop + 54);
        yOffset += DocAssets.DC_BORDER_PREVIEW.height() + 2;
        Vec3i size = structureTemplate.getSize();
        GuiHelpers.drawCenteredStringNoShadow(font, graphics, Component.literal(size.getX() + " x " + size.getY() + " x " + size.getZ()), screenLeft + 95, screenTop + yOffset, BaseBook.FONT_COLOR);
    }
}
