package com.hollingsworth.arsnouveau.client.gui.drawing_case;

import com.hollingsworth.arsnouveau.api.documentation.DocAssets;
import com.hollingsworth.arsnouveau.api.documentation.DocClientUtils;
import com.hollingsworth.arsnouveau.client.gui.book.BaseBook;
import com.hollingsworth.arsnouveau.client.gui.buttons.FramedImageButton;
import com.hollingsworth.arsnouveau.client.gui.buttons.GimbalButton;
import com.hollingsworth.nuggets.client.area_capture.StructureRenderData;
import com.hollingsworth.nuggets.client.gui.GuiHelpers;
import com.hollingsworth.nuggets.client.gui.ScenePreview;
import com.hollingsworth.nuggets.client.rendering.StatePos;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.ArrayList;
import java.util.List;

public class ViewSchematicScreen extends BaseDrawingCaseScreen{
    BoundingBox bounds;

    StructureTemplate structureTemplate;
    ScenePreview scenePreview;



    public ViewSchematicScreen(StructureTemplate template) {
        super();
        this.structureTemplate = template;
        Vec3i size = template.getSize();
        this.bounds = new BoundingBox(0, 0, 0, size.getX() - 1, size.getY() - 1, size.getZ() - 1);
    }

    @Override
    public void init() {
        super.init();
        if (scenePreview != null) {
            scenePreview.close();
        }
        scenePreview = new ScenePreview(screenLeft + 46, screenTop + 65, 120, 120, structureTemplate);
        scenePreview.setYaw(225);
        scenePreview.setPitch(30);
        addRenderableWidget(scenePreview);
        int gimbalX = screenLeft + 159;
        int gimbalY = screenTop + 54;
        addRenderableWidget(new GimbalButton(gimbalX + 3, gimbalY + 3, DocAssets.DC_GIMBAL_NORTHWEST, b -> setView(135)));
        addRenderableWidget(new GimbalButton(gimbalX + 9, gimbalY + 3, DocAssets.DC_GIMBAL_NORTHEAST, b -> setView(225)));
        addRenderableWidget(new GimbalButton(gimbalX + 3, gimbalY + 9, DocAssets.DC_GIMBAL_SOUTHWEST, b -> setView(45)));
        addRenderableWidget(new GimbalButton(gimbalX + 9, gimbalY + 9, DocAssets.DC_GIMBAL_SOUTHEAST, b -> setView(315)));

        addRenderableWidget(new FramedImageButton(screenLeft + 170, screenTop + 6, DocAssets.DC_ICON_LIST_BLOCK, DocAssets.DC_BUTTON.width(), DocAssets.DC_BUTTON.height(), (b) -> {
            List<StatePos> statePos = new StructureRenderData(structureTemplate).statePosCache;
            Minecraft.getInstance().setScreen(new ViewBlockListScreen(StatePos.getItemList(statePos == null ? new ArrayList<>() : new ArrayList<>(statePos)), this));
        }).withFrame(DocAssets.DC_BUTTON_FRAME, DocAssets.DC_BUTTON_FRAME));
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
        DocClientUtils.blit(graphics, DocAssets.DC_BORDER_PREVIEW, screenLeft + 30, screenTop + yOffset);
        DocClientUtils.blit(graphics, DocAssets.DC_GIMBAL_CARDINAL, screenLeft + 159, screenTop + 54);
        yOffset += DocAssets.DC_BORDER_PREVIEW.height() + 2;
        Vec3i size = structureTemplate.getSize();
        GuiHelpers.drawCenteredStringNoShadow(font, graphics, Component.literal(size.getX() + " x " + size.getY() + " x " + size.getZ()), screenLeft + 105, screenTop + yOffset, BaseBook.FONT_COLOR);
    }

}
