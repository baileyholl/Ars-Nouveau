package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.client.renderer.tile.GenericModel;
import com.hollingsworth.arsnouveau.common.entity.BuilderGeist;

public class BuilderGeistModel extends GenericModel<BuilderGeist> {

    public BuilderGeistModel() {
        super("buildergeist");
        this.textLoc = ArsNouveau.prefix("textures/block/buildergeist_plinth.png");
    }
}
