package com.hollingsworth.arsnouveau.client.events;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.client.gui.drawing_case.UploadSchematicScreen;
import com.hollingsworth.arsnouveau.client.registry.ModKeyBindings;
import com.hollingsworth.arsnouveau.client.renderer.tile.PlanariumRenderer;
import com.hollingsworth.arsnouveau.common.items.SchematicItem;
import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import com.hollingsworth.nuggets.client.area_capture.AreaCaptureHandler;
import com.hollingsworth.nuggets.client.area_capture.RenderStructureHandler;
import com.hollingsworth.nuggets.client.area_capture.StructureRenderData;
import com.hollingsworth.nuggets.common.util.WorldHelpers;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(value = Dist.CLIENT, modid = ArsNouveau.MODID)
public class SchematicCaptureEvents {
    public static List<StructureRenderData> structures = new ArrayList<>();

    public static final AreaCaptureHandler CAPTURE_HANDLER = new AreaCaptureHandler(ArsNouveau.MODID, ModKeyBindings.TOOL_FOCUS,
            (bounds, areaCaptureHandler) -> {
                if (bounds == null) {
                    return;
                }
                var structure = WorldHelpers.getStructure(Minecraft.getInstance().level, areaCaptureHandler.firstTarget, areaCaptureHandler.secondTarget);
                Minecraft.getInstance().setScreen(new UploadSchematicScreen(structure, areaCaptureHandler.firstTarget, areaCaptureHandler.secondTarget));
            });

    public static RenderStructureHandler<PlanariumRenderer.StructureRenderData> RENDER_HANDLER = createRenderHandler();


    private static RenderStructureHandler<PlanariumRenderer.StructureRenderData> createRenderHandler() {
//        Consumer<RenderStructureHandler<BlockPrintsStructureData>> onPrint = null;
//        if(Minecraft.getInstance().player != null && Minecraft.getInstance().player.isCreative() && ClientConstants.blockprintsServerside) {
//            onPrint = (handler) -> {
//                if(handler.placingData != null){
//                    Services.PLATFORM.sendClientToServerPacket(new PlaceSchematicPacket(handler.placingData.structureTemplate, handler.placingData.structurePlaceSettings, handler.placingData.anchorPos.above(1)));
//                }
//            };
//
//        }
        return new RenderStructureHandler<>(ArsNouveau.MODID, ModKeyBindings.TOOL_FOCUS, null, (handler) -> {
            // On confirmed placement, reset handler to dismiss it
            SchematicCaptureEvents.RENDER_HANDLER = createRenderHandler();
        }, (handler) -> {
            // On Delete
            if (handler.placingData != null) {
                SchematicCaptureEvents.structures.remove(handler.placingData);
                handler.placingData = null;
            }
        }, null);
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
    }

    @SubscribeEvent
    public static void renderBoundary(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY && shouldShowCaptureHandler()) {
            CAPTURE_HANDLER.renderBoundary(event.getPoseStack(), event.getModelViewMatrix());
        }
    }

    @SubscribeEvent
    public static void renderInstructions(RenderGuiLayerEvent.Post event) {
        if (event.getName().equals(VanillaGuiLayers.CROSSHAIR) && shouldShowCaptureHandler()) {
            CAPTURE_HANDLER.renderInstructions(event.getGuiGraphics(), Minecraft.getInstance().getWindow());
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
        }
    }

    private static boolean shouldShowCaptureHandler() {
        return Minecraft.getInstance().player != null && CAPTURE_HANDLER.showBoundary;
    }

    private static boolean shouldShowRenderHandler() {
        Player player = Minecraft.getInstance().player;
        return player != null && SchematicItem.getHeldSchematic(player).is(ItemsRegistry.SCHEMATIC.get());
    }
}
