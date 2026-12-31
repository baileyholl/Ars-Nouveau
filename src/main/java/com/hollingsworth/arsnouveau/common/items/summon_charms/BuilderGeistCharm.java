package com.hollingsworth.arsnouveau.common.items.summon_charms;

import com.hollingsworth.arsnouveau.api.item.AbstractSummonCharm;
import com.hollingsworth.arsnouveau.common.block.tile.BuilderGeistTile;
import com.hollingsworth.arsnouveau.common.block.tile.SummoningTile;
import com.hollingsworth.arsnouveau.common.entity.BuilderGeist;
import com.hollingsworth.arsnouveau.common.items.data.PersistentFamiliarData;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class BuilderGeistCharm extends AbstractSummonCharm {

    @Override
    public InteractionResult useOnBlock(UseOnContext context, Level world, BlockPos pos) {
        if (!(world.getBlockEntity(pos) instanceof BuilderGeistTile tile)) {
            return InteractionResult.PASS;
        }
        if(world.isClientSide){
            return InteractionResult.PASS;
        }
        BuilderGeist geist = new BuilderGeist(world);
        geist.homePos = pos;
        geist.fromCharmData(context.getItemInHand().getOrDefault(DataComponentRegistry.PERSISTENT_FAMILIAR_DATA, new PersistentFamiliarData()));
        geist.setPos(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
        world.addFreshEntity(geist);
        tile.assignedGeist = geist.getUUID();
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useOnSummonTile(UseOnContext context, Level world, SummoningTile tile, BlockPos pos) {
        return InteractionResult.PASS;
    }
}
