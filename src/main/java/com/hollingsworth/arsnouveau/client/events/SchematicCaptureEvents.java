package com.hollingsworth.arsnouveau.client.events;

import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import com.hollingsworth.arsnouveau.common.network.PacketSetSchematicPlacement;
import com.hollingsworth.arsnouveau.common.items.data.SchematicPlacement;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.structure.SchematicManager;
import com.hollingsworth.arsnouveau.client.gui.drawing_case.UploadSchematicScreen;
import com.hollingsworth.arsnouveau.client.gui.drawing_case.DrawingCaseToolTray;
import com.hollingsworth.arsnouveau.client.registry.ModKeyBindings;
import com.hollingsworth.arsnouveau.common.items.SchematicItem;
import com.hollingsworth.arsnouveau.common.items.data.SchematicData;
import com.hollingsworth.arsnouveau.common.network.Networking;
import com.hollingsworth.arsnouveau.common.network.PacketRequestSchematic;
import com.hollingsworth.arsnouveau.common.network.PacketSchematicDownload;
import com.hollingsworth.nuggets.client.area_capture.AreaCaptureHandler;
import com.hollingsworth.nuggets.client.area_capture.RenderStructureHandler;
import com.hollingsworth.nuggets.client.rendering.CachedStructureRenderData;
import com.hollingsworth.nuggets.client.rendering.StructureRenderer;
import com.hollingsworth.nuggets.common.util.WorldHelpers;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

@EventBusSubscriber(value = Dist.CLIENT, modid = ArsNouveau.MODID)
public class SchematicCaptureEvents {
    public static SchematicData activeSchematic;
    public static SchematicData placedSchematic;
    public static CachedStructureRenderData placedRender;
    public static final DrawingCaseToolTray TOOL_TRAY = new DrawingCaseToolTray();

    public static final AreaCaptureHandler CAPTURE_HANDLER = new AreaCaptureHandler(ArsNouveau.MODID, ModKeyBindings.TOOL_FOCUS,
            (bounds, areaCaptureHandler) -> {
                if (bounds == null) {
                    return;
                }
                var structure = WorldHelpers.getStructure(Minecraft.getInstance().level, areaCaptureHandler.firstTarget, areaCaptureHandler.secondTarget);
                Minecraft.getInstance().setScreen(new UploadSchematicScreen(structure, areaCaptureHandler.firstTarget, areaCaptureHandler.secondTarget));
            });

    public static RenderStructureHandler<CachedStructureRenderData> RENDER_HANDLER = createRenderHandler();

    static {
        CAPTURE_HANDLER.toolRenderer = TOOL_TRAY;
    }


    private static RenderStructureHandler<CachedStructureRenderData> createRenderHandler() {
//        Consumer<RenderStructureHandler<BlockPrintsStructureData>> onPrint = null;
//        if(Minecraft.getInstance().player != null && Minecraft.getInstance().player.isCreative() && ClientConstants.blockprintsServerside) {
//            onPrint = (handler) -> {
//                if(handler.placingData != null){
//                    Services.PLATFORM.sendClientToServerPacket(new PlaceSchematicPacket(handler.placingData.structureTemplate, handler.placingData.structurePlaceSettings, handler.placingData.anchorPos.above(1)));
//                }
//            };
//
//        }
        RenderStructureHandler<CachedStructureRenderData> handler = new RenderStructureHandler<>(ArsNouveau.MODID, ModKeyBindings.TOOL_FOCUS, null, (h) -> {
            LocalPlayer player = Minecraft.getInstance().player;
            ItemStack held = SchematicItem.getHeldSchematic(player);
            if (h.placingData != null && h.placingData.anchorPos != null && activeSchematic != null && activeSchematic.equals(held.get(DataComponentRegistry.SCHEMATIC))) {
                InteractionHand hand = held == player.getMainHandItem() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
                Networking.sendToServer(new PacketSetSchematicPlacement(hand, h.placingData.anchorPos, h.placingData.rotation, h.placingData.mirror));
            }
            clearStructure();
        }, (h) -> {
            if (h.placingData != null) {
                h.placingData.anchorPos = null;
            }
            h.schematicTools.tools.clear();
            h.schematicTools.tools.add(h.schematicTools.placeTool);
            h.schematicTools.selection = 0;
        }, null);
        handler.schematicTools.renderer = TOOL_TRAY;
        handler.schematicTools.deleteTool.name = Component.translatable("gui.cancel");
        handler.schematicTools.confirmTool.name = Component.translatable("ars_nouveau.gui.confirm");
        handler.schematicTools.confirmTool.description = List.of(Component.translatable("ars_nouveau.schematic.confirm_description"));
        handler.schematicTools.deleteTool.description = List.of(Component.translatable("ars_nouveau.schematic.cancel_description"));
        return handler;
    }

    public static void requestSchematic(String owner, String id, Consumer<StructureTemplate> onLoaded) {
        Minecraft minecraft = Minecraft.getInstance();
        Path path = SchematicManager.getPath(minecraft.level, owner, id);
        if (!Files.exists(path) && minecraft.hasSingleplayerServer()) {
            path = SchematicManager.getUploadedPath(owner, id);
        }
        if (Files.exists(path)) {
            onLoaded.accept(SchematicManager.loadStructure(minecraft.level, path));
        } else if (PacketSchematicDownload.PENDING_DOWNLOADS.putIfAbsent(id, onLoaded) == null) {
            Networking.sendToServer(new PacketRequestSchematic(owner, id));
        }
    }

    public static void startStructureRenderer(SchematicData schematic, StructureTemplate template) {
        if (template.getSize().equals(Vec3i.ZERO)) {
            return;
        }
        CAPTURE_HANDLER.cancelCapture();
        clearStructure();
        activeSchematic = schematic;
        RENDER_HANDLER.placingData = new CachedStructureRenderData(template);
    }

    public static void closePlacedRender() {
        if (placedRender != null) {
            placedRender.close();
        }
        placedRender = null;
        placedSchematic = null;
    }

    public static void clearStructure() {
        if (!RenderSystem.isOnRenderThread()) {
            RenderSystem.recordRenderCall(SchematicCaptureEvents::clearStructure);
            return;
        }
        if (RENDER_HANDLER.placingData != null) {
            RENDER_HANDLER.placingData.close();
        }
        activeSchematic = null;
        RENDER_HANDLER = createRenderHandler();
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            CAPTURE_HANDLER.cancelCapture();
            return;
        }
        CAPTURE_HANDLER.tick();
        CAPTURE_HANDLER.toolKeyHit(ModKeyBindings.TOOL_FOCUS.isDown());

        if (shouldShowRenderHandler()) {
            RENDER_HANDLER.tick();
            RENDER_HANDLER.toolKeyHit(ModKeyBindings.TOOL_FOCUS.isDown());
        }
        SchematicData held = SchematicItem.getHeldSchematic(player).get(DataComponentRegistry.SCHEMATIC);
        if (held == null || held.placement().isEmpty()) {
            closePlacedRender();
        } else if (!held.equals(placedSchematic)) {
            closePlacedRender();
            placedSchematic = held;
            requestSchematic(held.owner(), held.name(), template -> {
                if (!held.equals(placedSchematic) || template.getSize().equals(Vec3i.ZERO)) {
                    return;
                }
                SchematicPlacement placement = held.placement().get();
                placedRender = new CachedStructureRenderData(template);
                placedRender.anchorPos = placement.anchor().pos();
                placedRender.rotate(placement.rotation());
                placedRender.flipped = placement.mirror() != Mirror.NONE;
                placedRender.mirror(placedRender.flipped);
            });
        }
    }

    @SubscribeEvent
    public static void renderBoundary(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY && shouldShowCaptureHandler()) {
            CAPTURE_HANDLER.renderBoundary(event.getPoseStack(), event.getModelViewMatrix());
        } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            LocalPlayer player = Minecraft.getInstance().player;
            CachedStructureRenderData data = null;
            if (shouldShowRenderHandler()) {
                data = RENDER_HANDLER.placingData;
            } else if (placedRender != null && player != null && placedSchematic.placement().get().anchor().dimension().equals(player.level().dimension())) {
                data = placedRender;
            }
            if (data != null) {
                StructureRenderer.buildRender(data, event.getPoseStack(), player);
                StructureRenderer.drawRender(data, event.getPoseStack(), event.getProjectionMatrix(), event.getModelViewMatrix(), player);
            }
        }
    }

    @SubscribeEvent
    public static void renderInstructions(RenderGuiLayerEvent.Post event) {
        if (!event.getName().equals(VanillaGuiLayers.CROSSHAIR)) {
            return;
        }
        if (shouldShowCaptureHandler()) {
            CAPTURE_HANDLER.renderInstructions(event.getGuiGraphics(), Minecraft.getInstance().getWindow());
        }
        if (shouldShowRenderHandler()) {
            RENDER_HANDLER.renderInstructions(event.getGuiGraphics(), Minecraft.getInstance().getWindow());
        }
    }

    @SubscribeEvent
    public static void mouseScrolled(InputEvent.MouseScrollingEvent event) {
        if (shouldShowCaptureHandler() && CAPTURE_HANDLER.mouseScrolled(event.getScrollDeltaY())) {
            event.setCanceled(true);
            return;
        }
        if (shouldShowRenderHandler() && RENDER_HANDLER.mouseScrolled(event.getScrollDeltaY())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void mouseClicked(InputEvent.MouseButton.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (shouldShowCaptureHandler() && CAPTURE_HANDLER.showBoundary && minecraft.screen == null && event.getAction() == InputConstants.PRESS && minecraft.options.keyUse.matchesMouse(event.getButton())) {
            CAPTURE_HANDLER.rightClickEvent();
            event.setCanceled(true);
            return;
        }
        if (shouldShowRenderHandler() && minecraft.screen == null && event.getAction() == InputConstants.PRESS && minecraft.options.keyUse.matchesMouse(event.getButton())) {
            RENDER_HANDLER.rightClickEvent();
            event.setCanceled(true);
        }
    }

    private static boolean shouldShowCaptureHandler() {
        return Minecraft.getInstance().player != null && CAPTURE_HANDLER.showBoundary;
    }

    private static boolean shouldShowRenderHandler() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && RENDER_HANDLER.placingData != null && SchematicItem.getHeldSchematic(player).getItem() instanceof SchematicItem;
    }
}
