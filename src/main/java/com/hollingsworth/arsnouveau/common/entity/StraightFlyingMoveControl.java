package com.hollingsworth.arsnouveau.common.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.phys.Vec3;

public class StraightFlyingMoveControl extends MoveControl {
    private final float maxTurn;

    public StraightFlyingMoveControl(Mob mob, float maxTurn) {
        super(mob);
        this.maxTurn = maxTurn;
    }

    @Override
    public void tick() {
        if (operation != Operation.MOVE_TO) {
            return;
        }
        operation = Operation.WAIT;

        Vec3 toTarget = new Vec3(wantedX, wantedY, wantedZ).subtract(mob.position());
        double maxSpeed = speedModifier * mob.getAttributeValue(Attributes.FLYING_SPEED) * 0.25;
        double acceleratedSpeed = mob.getDeltaMovement().length() + maxSpeed * 0.2;
        double brakingSpeed = toTarget.length() * 0.09;
        mob.setDeltaMovement(toTarget.normalize().scale(Math.min(maxSpeed, Math.min(acceleratedSpeed, brakingSpeed))));

        if (toTarget.horizontalDistanceSqr() > 1.0E-4) {
            float yaw = (float) (Mth.atan2(toTarget.z, toTarget.x) * Mth.RAD_TO_DEG) - 90.0F;
            mob.setYRot(rotlerp(mob.getYRot(), yaw, maxTurn));
        }
    }
}
