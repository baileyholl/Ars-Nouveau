package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.hollingsworth.arsnouveau.common.entity.BuilderGeist;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class BuilderGeistRenderer extends GeoEntityRenderer<BuilderGeist> {

    public BuilderGeistRenderer(EntityRendererProvider.Context context) {
        super(context, new BuilderGeistModel());
    }


    @Override
    public void render(BuilderGeist entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0, -0.35, 0);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }

    @Override
    protected int getBlockLightLevel(BuilderGeist entity, BlockPos pos) {
        return 15;
    }
}
