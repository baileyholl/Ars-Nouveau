package com.hollingsworth.arsnouveau.common.entity.statemachine.buildergeist;

import com.hollingsworth.arsnouveau.api.util.BlockUtil;
import com.hollingsworth.arsnouveau.common.block.tile.BuilderGeistTile;
import com.hollingsworth.arsnouveau.common.entity.BuilderGeist;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public class GeistPlaceBlockState extends BuilderGeistState{
    BuilderGeistTile home;
    public GeistPlaceBlockState(BuilderGeist geist) {
        super(geist);
        home = geist.getHome();
    }

    @Override
    public BuilderGeistState tick() {
        if(home.isRemoved()){
            return new GeistIdleState(geist);
        }

        var task = home.getCurrentTask();
        if(task == null){
            return new GeistIdleState(geist);
        }

        BlockPos target = task.pos().above(1);
        Vec3 targetVec = target.getCenter();
        System.out.println("going");
        if(BlockUtil.distanceFrom(geist.level, targetVec, geist.position) <= 0.5){
            System.out.println("close enough");
            geist.getNavigation().stop();
            geist.level.setBlock(task.pos(), task.state(), 3);
        } else {
            geist.getMoveControl().setWantedPosition(targetVec.x, targetVec.y, targetVec.z, 1.0);
        }
        return null;
    }


}
