package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.hollingsworth.arsnouveau.common.entity.BuilderGeist;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class BuilderGeistRenderer extends GeoEntityRenderer<BuilderGeist> {

    public BuilderGeistRenderer(EntityRendererProvider.Context context) {
        super(context, new BuilderGeistModel());
    }

    @Override
    protected int getBlockLightLevel(BuilderGeist entity, BlockPos pos) {
        return 15;
    }
}
