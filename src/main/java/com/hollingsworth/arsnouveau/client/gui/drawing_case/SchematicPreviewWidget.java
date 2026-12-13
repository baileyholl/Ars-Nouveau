package com.hollingsworth.arsnouveau.client.gui.drawing_case;

import com.hollingsworth.arsnouveau.api.documentation.DocAssets;
import com.hollingsworth.arsnouveau.api.documentation.DocClientUtils;
import com.hollingsworth.arsnouveau.client.gui.buttons.ANButton;
import com.hollingsworth.nuggets.client.gui.ScenePreview;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class SchematicPreviewWidget extends AbstractContainerWidget implements AutoCloseable {
    private final ScenePreview scenePreview;
    private final List<AbstractWidget> children = new ArrayList<>();

    public SchematicPreviewWidget(int x, int y, StructureTemplate template) {
        super(x, y, DocAssets.DC_BORDER_PREVIEW.width(), DocAssets.DC_BORDER_PREVIEW.height(), Component.empty());
        scenePreview = new ScenePreview(x + 16, y + 15, 120, 120, template);
        setView(225);
        children.add(scenePreview);
        int gimbalX = x + 129;
        int gimbalY = y + 4;
        children.add(new GimbalButton(gimbalX + 3, gimbalY + 3, DocAssets.DC_GIMBAL_NORTHWEST, b -> setView(135)));
        children.add(new GimbalButton(gimbalX + 9, gimbalY + 3, DocAssets.DC_GIMBAL_NORTHEAST, b -> setView(225)));
        children.add(new GimbalButton(gimbalX + 3, gimbalY + 9, DocAssets.DC_GIMBAL_SOUTHWEST, b -> setView(45)));
        children.add(new GimbalButton(gimbalX + 9, gimbalY + 9, DocAssets.DC_GIMBAL_SOUTHEAST, b -> setView(315)));
    }

    public void setView(int yaw) {
        scenePreview.setYaw(yaw);
        scenePreview.setPitch(30);
    }

    public void tick() {
        scenePreview.tick();
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        scenePreview.render(graphics, mouseX, mouseY, partialTicks);
        DocClientUtils.blit(graphics, DocAssets.DC_BORDER_PREVIEW, getX(), getY());
        DocClientUtils.blit(graphics, DocAssets.DC_GIMBAL_CARDINAL, getX() + 129, getY() + 4);
        for (AbstractWidget child : children) {
            if (child != scenePreview) {
                child.render(graphics, mouseX, mouseY, partialTicks);
            }
        }
    }

    @Override
    public @NotNull List<? extends GuiEventListener> children() {
        return children;
    }

    @Override
    protected void updateWidgetNarration(@NotNull NarrationElementOutput narrationElementOutput) {
    }

    @Override
    public void close() {
        scenePreview.close();
    }

    private static class GimbalButton extends ANButton {
        final DocAssets.BlitInfo image;

        GimbalButton(int x, int y, DocAssets.BlitInfo image, OnPress onPress) {
            super(x, y, image.width(), image.height(), Component.empty(), onPress);
            this.image = image;
        }

        @Override
        protected void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
            if (!this.visible) {
                return;
            }
            float alpha = isMouseOver(mouseX, mouseY) ? 1.0f : 100 / 255.0f;
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            graphics.setColor(1.0f, 1.0f, 1.0f, alpha);
            graphics.blit(image.location(), getX(), getY(), image.u(), image.v(), width, height, image.width(), image.height());
            graphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
        }
    }
}
