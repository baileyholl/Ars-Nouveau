package com.hollingsworth.arsnouveau.client.gui.drawing_case;

import com.hollingsworth.arsnouveau.api.documentation.DocAssets;
import com.hollingsworth.arsnouveau.client.events.SchematicCaptureEvents;
import com.hollingsworth.arsnouveau.client.gui.buttons.FramedImageButton;
import com.hollingsworth.arsnouveau.common.network.Networking;
import com.hollingsworth.arsnouveau.common.network.PacketOpenDrawingCase;
import com.hollingsworth.nuggets.client.gui.BaseScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public class BaseDrawingCaseScreen extends BaseScreen {
    public BaseDrawingCaseScreen() {
        super(Component.empty(), DocAssets.DC_BACKGROUND.width(), DocAssets.DC_BACKGROUND.height(), DocAssets.DC_BACKGROUND.location());
    }

    @Override
    public void init() {
        super.init();
        addRenderableWidget(new FramedImageButton(screenLeft + 30, screenTop + 6, DocAssets.DC_ICON_CREATE, DocAssets.DC_BUTTON.width(), DocAssets.DC_BUTTON.height(), (b) -> {
            Minecraft.getInstance().setScreen(null);
            SchematicCaptureEvents.clearStructure();
            SchematicCaptureEvents.CAPTURE_HANDLER.startCapture();
        }).withFrame(DocAssets.DC_BUTTON_FRAME, DocAssets.DC_BUTTON_FRAME));

        addRenderableWidget(new FramedImageButton(screenLeft + 44, screenTop + 6, DocAssets.DC_ICON_LIST_SCHEMATIC, DocAssets.DC_BUTTON.width(), DocAssets.DC_BUTTON.height(), (b) -> {
            if(!(this instanceof DrawingCaseScreen)){
                Networking.sendToServer(new PacketOpenDrawingCase());
            }
        }).withFrame(DocAssets.DC_BUTTON_FRAME, DocAssets.DC_BUTTON_FRAME));
    }

    public void addBackButton(Consumer<Void> onClick) {

        addRenderableWidget(new FramedImageButton(screenLeft + 170, screenTop + 6, DocAssets.DC_ICON_BACK, DocAssets.DC_BUTTON.width(), DocAssets.DC_BUTTON.height(), (b) -> {
            onClick.accept(null);
        }).withFrame(DocAssets.DC_BUTTON_FRAME, DocAssets.DC_BUTTON_FRAME));
    }
}
