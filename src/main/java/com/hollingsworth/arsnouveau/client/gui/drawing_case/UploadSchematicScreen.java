package com.hollingsworth.arsnouveau.client.gui.drawing_case;

import com.hollingsworth.arsnouveau.api.documentation.DocAssets;
import com.hollingsworth.arsnouveau.client.gui.NoShadowTextField;
import com.hollingsworth.arsnouveau.client.gui.book.BaseBook;
import com.hollingsworth.arsnouveau.client.gui.buttons.FramedImageButton;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;


public class UploadSchematicScreen extends ViewSchematicScreen {

    NoShadowTextField nameField;

    public UploadSchematicScreen(StructureTemplate template) {
        super(template);
        this.structureTemplate = template;
    }

    @Override
    public void init() {
        super.init();
        addRenderableWidget(new FramedImageButton(screenLeft + 156, screenTop + 6, DocAssets.DC_ICON_CONFIRM, DocAssets.DC_BUTTON.width(), DocAssets.DC_BUTTON.height(), (b) -> {

        }).withFrame(DocAssets.DC_BUTTON_FRAME, DocAssets.DC_BUTTON_FRAME));
        nameField = new NoShadowTextField(font, screenLeft + 34, screenTop + 38, 140, 12, nameField, Component.translatable("ars_nouveau.schematic_gui.type_here"));
        nameField.setBordered(false);
        nameField.setTextColor(BaseBook.FONT_COLOR);
        if (nameField.getValue().isEmpty()) {
            nameField.setSuggestion(Component.translatable("ars_nouveau.schematic_gui.type_here").getString());
        }
        nameField.setResponder(val -> nameField.setSuggestion(val.isEmpty() ? Component.translatable("ars_nouveau.schematic_gui.type_here").getString() : ""));
        addRenderableWidget(nameField);
    }
}
