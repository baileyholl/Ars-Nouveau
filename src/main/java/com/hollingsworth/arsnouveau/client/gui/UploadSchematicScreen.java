package com.hollingsworth.arsnouveau.client.gui;

import com.hollingsworth.arsnouveau.api.structure.SchematicManager;
import com.hollingsworth.arsnouveau.client.gui.book.BaseBook;
import com.hollingsworth.arsnouveau.client.gui.buttons.SaveButton;
import com.hollingsworth.arsnouveau.client.gui.structure.GuidebookLevel;
import com.hollingsworth.arsnouveau.common.network.Networking;
import com.hollingsworth.arsnouveau.common.network.PacketCaptureSchematic;
import com.hollingsworth.nuggets.client.gui.ScenePreview;
import com.hollingsworth.nuggets.common.util.WorldHelpers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.SingleThreadedRandomSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.UUID;

public class UploadSchematicScreen extends BaseBook {
    BoundingBox bounds;

    StructureTemplate structureTemplate;

    ScenePreview scenePreview;

    public UploadSchematicScreen(StructureTemplate template, BoundingBox bounds) {
        this.bounds = bounds;
        this.structureTemplate = template;
    }

    @Override
    public void init() {
        super.init();
        if (scenePreview != null) {
            scenePreview.close();
        }
        scenePreview = new ScenePreview(bookLeft + 46, bookTop + 62, 100, 100, structureTemplate);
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
