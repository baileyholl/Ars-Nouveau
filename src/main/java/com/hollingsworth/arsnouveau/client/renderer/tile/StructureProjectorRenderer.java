package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.hollingsworth.arsnouveau.common.block.tile.PlanariumRenderingTile;
import com.hollingsworth.arsnouveau.common.block.tile.StructureProjectorTile;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class StructureProjectorRenderer extends PlanariumRenderer<StructureProjectorTile> {

    public StructureProjectorRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public float renderYOffset(PlanariumRenderingTile tile) {
        return isSchematic(tile) ? 1.0f : 1.5f;
    }

    @Override
    public float renderScale(PlanariumRenderingTile tile) {
        return isSchematic(tile) ? 1.0f / 32.0f : scale;
    }

    @Override
    public float renderOffset(PlanariumRenderingTile tile) {
        return isSchematic(tile) ? 0.0f : offset;
    }

    private static boolean isSchematic(PlanariumRenderingTile tile) {
        return tile instanceof StructureProjectorTile projector && projector.isSchematicRendering();
    }
}
