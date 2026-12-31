package com.hollingsworth.arsnouveau.common.entity;

import com.hollingsworth.arsnouveau.api.ANFakePlayer;
import com.hollingsworth.arsnouveau.api.util.SummonUtil;
import com.hollingsworth.arsnouveau.common.block.tile.BuilderGeistTile;
import com.hollingsworth.arsnouveau.common.entity.statemachine.IStateEvent;
import com.hollingsworth.arsnouveau.common.entity.statemachine.SimpleStateMachine;
import com.hollingsworth.arsnouveau.common.entity.statemachine.buildergeist.BuilderGeistState;
import com.hollingsworth.arsnouveau.common.entity.statemachine.buildergeist.GeistIdleState;
import com.hollingsworth.arsnouveau.common.items.data.ICharmSerializable;
import com.hollingsworth.arsnouveau.common.items.data.PersistentFamiliarData;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import com.hollingsworth.arsnouveau.setup.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class BuilderGeist extends AbstractFlyingCreature implements ICharmSerializable, GeoEntity {

    public SimpleStateMachine<BuilderGeistState, IStateEvent> stateMachine = new SimpleStateMachine<>(new GeistIdleState(this));
    public @Nullable BlockPos homePos;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public BuilderGeist(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.moveControl = new StraightFlyingMoveControl(this, 10);
    }

    public BuilderGeist(Level level) {
        this(ModEntities.BUILDER_GEIST.get(), level);
    }

    @Override
    public void tick() {
        this.noPhysics = true;
        super.tick();
        this.noPhysics = false;
        if (level.isClientSide) {
            return;
        }
        SummonUtil.healOverTime(this);
        if (homePos == null || !(level.getBlockEntity(homePos) instanceof BuilderGeistTile geistTile) || geistTile.assignedGeist == null || !geistTile.assignedGeist.equals(getUUID())) {
            hurt(level.damageSources().playerAttack(ANFakePlayer.getPlayer((ServerLevel) level)), 99);
            return;
        }
        stateMachine.tick();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void fromCharmData(PersistentFamiliarData data) {
        setCustomName(data.name());
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        level.addFreshEntity(new ItemEntity(level, getX(), getY(), getZ(), getStack()));
    }

    public ItemStack getStack(){
        ItemStack stack = new ItemStack(ItemsRegistry.BUILDER_GEIST_CHARM);
        stack.set(DataComponentRegistry.PERSISTENT_FAMILIAR_DATA, createCharmData());
        return stack;
    }

    public @Nullable BuilderGeistTile getHome() {
        if (homePos != null && level.isLoaded(homePos) && level.getBlockEntity(homePos) instanceof BuilderGeistTile tile) {
            return tile;
        }
        return null;
    }

    protected PathNavigation createNavigation(Level worldIn) {
        FlyingPathNavigation flyingpathnavigator = new FlyingPathNavigation(this, worldIn);
        flyingpathnavigator.setCanOpenDoors(true);
        flyingpathnavigator.setCanFloat(true);
        flyingpathnavigator.setCanPassDoors(true);
        return flyingpathnavigator;
    }

    @Override
    protected void dropExperience(@Nullable Entity entity) {}

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        if (homePos != null) {
            compound.putLong("homePos", homePos.asLong());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        homePos = compound.contains("homePos") ? BlockPos.of(compound.getLong("homePos")) : null;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "idleController", 1, (event) ->{
            event.getController().setAnimation(RawAnimation.begin().thenPlay("idle"));
            return PlayState.CONTINUE;
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 14.0D).add(Attributes.MOVEMENT_SPEED, 0.5D).add(Attributes.FLYING_SPEED, 0.5f);
    }
}
