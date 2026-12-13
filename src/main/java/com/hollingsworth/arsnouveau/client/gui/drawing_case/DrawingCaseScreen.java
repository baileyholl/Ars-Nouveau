package com.hollingsworth.arsnouveau.client.gui.drawing_case;

import com.hollingsworth.arsnouveau.api.documentation.DocAssets;
import com.hollingsworth.arsnouveau.api.documentation.DocClientUtils;
import com.hollingsworth.arsnouveau.api.structure.SchematicManager;
import com.hollingsworth.arsnouveau.client.gui.book.BaseBook;
import com.hollingsworth.arsnouveau.client.gui.buttons.GuiImageButton;
import com.hollingsworth.arsnouveau.client.gui.buttons.SchematicRow;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.List;

public class DrawingCaseScreen extends BaseDrawingCaseScreen {
    public static final int ROWS_PER_PAGE = 13;
    List<SchematicManager.StructureLocations> structureLocations;
    List<SchematicRow> rows = new ArrayList<>();
    int rowOffset = 0;
    boolean hasMoreElements = false;
    boolean hasPreviousElements = false;
    GuiImageButton upButton;
    GuiImageButton downButton;

    public DrawingCaseScreen(List<SchematicManager.StructureLocations> serverLocations){
        super();
        this.structureLocations = SchematicManager.getClientLocations(Minecraft.getInstance().player.getGameProfile().getName());
        for (var struct : serverLocations) {
            if (structureLocations.stream().noneMatch(s -> s.id().equals(struct.id()))) {
                structureLocations.add(struct);
            }
        }
    }

    private static ListTag intList(int x, int y, int z) {
        ListTag list = new ListTag();
        list.add(IntTag.valueOf(x));
        list.add(IntTag.valueOf(y));
        list.add(IntTag.valueOf(z));
        return list;
    }

    @Override
    public void init() {
        super.init();
        rows.clear();
//        addRenderableWidget(new GuiImageButton(screenLeft + 14, screenTop + 10, DocAssets.DC_ICON_CREATE, (b) ->{
//            Minecraft.getInstance().setScreen(null);
//            SchematicCaptureEvents.CAPTURE_HANDLER.startCapture();
////            CompoundTag tag = new CompoundTag();
////            tag.put("size", intList(100, 100, 100));
////            CompoundTag dirt = new CompoundTag();
////            dirt.putString("Name", "minecraft:dirt");
////            ListTag palette = new ListTag();
////            palette.add(dirt);
////            tag.put("palette", palette);
////            ListTag blocks = new ListTag();
////            for (int x = 0; x < 100; x++) {
////                for (int y = 0; y < 100; y++) {
////                    for (int z = 0; z < 100; z++) {
////                        if (x > 0 && x < 99 && y > 0 && y < 99 && z > 0 && z < 99) {
////                            continue;
////                        }
////                        CompoundTag block = new CompoundTag();
////                        block.put("pos", intList(x, y, z));
////                        block.putInt("state", 0);
////                        blocks.add(block);
////                    }
////                }
////            }
////            tag.put("blocks", blocks);
////            StructureTemplate template = new StructureTemplate();
////            template.load(Minecraft.getInstance().level.holderLookup(Registries.BLOCK), tag);
////            Minecraft.getInstance().setScreen(new UploadSchematicScreen(template, BoundingBox.fromCorners(BlockPos.ZERO, new BlockPos(99, 99, 99))));
//        }));
        int xOffset = 89;
        int yOffset = 200;
        downButton = new GuiImageButton(screenLeft + xOffset, screenTop + yOffset, DocAssets.BUTTON_DOWN, (b) -> {
            rowOffset = rowOffset + 1;
            layoutRows();
        }).withHoverImage(DocAssets.BUTTON_DOWN_HOVER);
        xOffset += 17;
        upButton = new GuiImageButton(screenLeft + xOffset, screenTop + yOffset, DocAssets.BUTTON_UP, (b) -> {
            rowOffset = Math.max(rowOffset - 1, 0);
            layoutRows();
        }).withHoverImage(DocAssets.BUTTON_UP_HOVER);
        addRenderableWidget(upButton);
        addRenderableWidget(downButton);
        layoutRows();
    }

    private void layoutRows() {
        for (SchematicRow row : rows) {
            removeWidget(row);
        }
        rows.clear();
        if (rowOffset >= structureLocations.size()) {
            rowOffset = 0;
        }
        List<SchematicManager.StructureLocations> sliced = structureLocations.subList(rowOffset, Math.min(rowOffset + ROWS_PER_PAGE, structureLocations.size()));
        for (int i = 0; i < sliced.size(); i++) {
            rows.add(addRenderableWidget(new SchematicRow(screenLeft + 32, screenTop + 42 + i * 12, sliced.get(i))));
        }
        hasMoreElements = rowOffset + ROWS_PER_PAGE < structureLocations.size();
        hasPreviousElements = rowOffset > 0;
        upButton.visible = hasPreviousElements;
        upButton.active = hasPreviousElements;
        downButton.visible = hasMoreElements;
        downButton.active = hasMoreElements;
    }

    @Override
    public boolean mouseScrolled(double pMouseX, double pMouseY, double pScrollX, double pScrollY) {
        if (pScrollY < 0 && hasMoreElements) {
            rowOffset = rowOffset + 1;
        } else if (pScrollY > 0 && hasPreviousElements) {
            rowOffset = rowOffset - 1;
        } else {
            return true;
        }
        layoutRows();
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
        return true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        super.render(graphics, mouseX, mouseY, partialTicks);
        graphics.drawString(Minecraft.getInstance().font, Component.translatable("ars_nouveau.choose_structure"), screenLeft + 32, screenTop + 27, BaseBook.FONT_COLOR, false);
        DocClientUtils.blit(graphics, DocAssets.DC_GRAPHIC_LIST, screenLeft + 24, screenTop + 37);
    }
}
