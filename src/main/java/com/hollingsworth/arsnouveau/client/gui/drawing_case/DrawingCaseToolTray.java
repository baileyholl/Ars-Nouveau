package com.hollingsworth.arsnouveau.client.gui.drawing_case;

import com.hollingsworth.arsnouveau.api.documentation.DocAssets;
import com.hollingsworth.arsnouveau.api.documentation.DocClientUtils;
import com.hollingsworth.nuggets.client.area_capture.BaseSchematicScreen;
import com.hollingsworth.nuggets.client.area_capture.CaptureSchematicScreen;
import com.hollingsworth.nuggets.client.area_capture.PlaceSchematicScreen;
import com.hollingsworth.nuggets.client.area_capture.ToolType;
import com.hollingsworth.nuggets.client.gui.GuiHelpers;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DrawingCaseToolTray implements BaseSchematicScreen.Renderer {
    private final Map<Class<?>, DocAssets.BlitInfo> icons = Map.ofEntries(
            Map.entry(PlaceSchematicScreen.PlaceTool.class, DocAssets.DC_ICON_CONFIRM),
            Map.entry(PlaceSchematicScreen.RotateTool.class, DocAssets.DC_ICON_ROTATE),
            Map.entry(PlaceSchematicScreen.MoveHorizontalTool.class, DocAssets.DC_ICON_HORIZONTAL),
            Map.entry(PlaceSchematicScreen.MoveVerticalTool.class, DocAssets.DC_ICON_VERTICAL),
            Map.entry(PlaceSchematicScreen.ConfirmTool.class, DocAssets.DC_ICON_CONFIRM),
            Map.entry(PlaceSchematicScreen.PrintTool.class, DocAssets.DC_ICON_PRINT),
            Map.entry(PlaceSchematicScreen.DeleteTool.class, DocAssets.DC_ICON_CANCEL),
            Map.entry(PlaceSchematicScreen.MirrorTool.class, DocAssets.DC_ICON_MIRROR),
            Map.entry(CaptureSchematicScreen.SelectPositionTool.class, DocAssets.DC_ICON_CONFIRM),
            Map.entry(CaptureSchematicScreen.HorizontalMoveTool.class, DocAssets.DC_ICON_HORIZONTAL),
            Map.entry(CaptureSchematicScreen.VerticalMoveTool.class, DocAssets.DC_ICON_VERTICAL),
            Map.entry(CaptureSchematicScreen.ExpandTool.class, DocAssets.DC_ICON_RESIZE),
            Map.entry(CaptureSchematicScreen.ConfirmTool.class, DocAssets.DC_ICON_CONFIRM),
            Map.entry(CaptureSchematicScreen.CancelTool.class, DocAssets.DC_ICON_CANCEL));

    @Override
    public void render(BaseSchematicScreen screen, GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        Window window = minecraft.getWindow();
        List<ToolType> tools = screen.tools;
        int count = tools.size();
        ToolType<?> selected = tools.get(screen.selection);
        boolean expanded = screen.focused || Screen.hasControlDown();
        List<FormattedCharSequence> lines = new ArrayList<>();
        int trayW = 150;
        if (expanded) {
            for (Component line : selected.getDescription()) {
                lines.addAll(minecraft.font.split(line, trayW - 10));
            }
        }
        int trayH = expanded ? 77 : 36;
        int x = (window.getGuiScaledWidth() - trayW) / 2;
        int y = window.getGuiScaledHeight() - trayH - 45;
        int cellsX = x + (trayW - count * 20 + 8) / 2;

        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(0, -screen.yOffset, screen.focused ? 100 : 0);
        DocClientUtils.blit(graphics, DocAssets.DC_VISUALIZER_TRAY_FRAME, x, y, trayW, trayH);
        for (int i = 0; i < count; i++) {
            int cellX = cellsX + i * 20;
            DocClientUtils.blit(graphics, i == screen.selection ? DocAssets.DC_BOXLIGHT_ON : DocAssets.DC_BOXLIGHT_OFF, cellX + 4, y - 2);
            ToolType<?> tool = tools.get(i);
            DocAssets.BlitInfo icon = icons.get(tool.getClass());
            if (icon == null) {
                graphics.blit(tool.getIcon(), cellX - 2, y + 4, 0, 0, 16, 16, 16, 16);
            } else {
                DocClientUtils.blit(graphics, icon, cellX, y + 6);
            }
        }
        GuiHelpers.drawCenteredStringNoShadow(minecraft.font, graphics, selected.getDisplayName(), x + trayW / 2, y + 21, 0xFFFFFF);
        for (int i = 0; i < lines.size(); i++) {
            GuiHelpers.drawCenteredStringNoShadow(minecraft.font, graphics, lines.get(i), x + trayW / 2, y + 38 + i * 10, 0xFFFFFF);
        }

        String keyName = screen.focusKey.getTranslatedKeyMessage().getString();
        Component hint = screen.focused ? Component.translatable("nuggets.scroll") : Component.translatable(screen.holdToFocus, keyName);
        GuiHelpers.drawCenteredOutlinedText(minecraft.font, graphics, hint, window.getGuiScaledWidth() / 2, y - 12);
        pose.popPose();
    }
}
