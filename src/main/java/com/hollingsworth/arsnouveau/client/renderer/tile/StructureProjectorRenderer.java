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
        return 1.5f;
    }
}
