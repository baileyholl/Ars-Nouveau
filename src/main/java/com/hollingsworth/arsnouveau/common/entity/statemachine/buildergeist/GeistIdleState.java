package com.hollingsworth.arsnouveau.common.entity.statemachine.buildergeist;

import com.hollingsworth.arsnouveau.common.entity.BuilderGeist;
import org.jetbrains.annotations.Nullable;

public class GeistIdleState extends BuilderGeistState{
    public GeistIdleState(BuilderGeist geist) {
        super(geist);
    }

    @Override
    public @Nullable BuilderGeistState tick() {
        var home = geist.getHome();
        if(home != null){
            var task = home.getCurrentTask();
            if(task != null){
                return new GeistPlaceBlockState(geist);
            }
        }
        return super.tick();
    }
}
