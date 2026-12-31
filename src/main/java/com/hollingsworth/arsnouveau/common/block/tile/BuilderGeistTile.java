package com.hollingsworth.arsnouveau.common.block.tile;

import com.hollingsworth.arsnouveau.api.util.BlockUtil;
import com.hollingsworth.arsnouveau.api.util.NBTUtil;
import com.hollingsworth.arsnouveau.common.block.tile.schematic.SchematicPrinter;
import com.hollingsworth.arsnouveau.common.block.tile.schematic.SchematicPrinter.BuildTask;
import com.hollingsworth.arsnouveau.common.items.data.SchematicPlacement;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import com.hollingsworth.nuggets.client.overlay.IWorldTooltipProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.UUID;

public class BuilderGeistTile extends ModdedTile implements GeoBlockEntity, IWorldTooltipProvider {
    public static final int SCAN_LIMIT_PER_TICK = 256;

    protected StructureTemplate structureTemplate;
    protected final SchematicPrinter printer = new SchematicPrinter();
    public BlockPos targetPos;
    public Rotation rotation = Rotation.NONE;
    public Mirror mirror = Mirror.NONE;
    public boolean started;
    private @Nullable BuildTask currentTask;
    public UUID assignedGeist;

    public BuilderGeistTile(BlockPos pos, BlockState state) {
        super(BlockRegistry.BUILDER_GEIST_TILE, pos, state);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        loadPrinter(true);
    }

    private boolean hasValidTarget() {
        return structureTemplate != null && targetPos != null && BlockUtil.distanceFrom(level, targetPos, worldPosition) <= getRange();
    }

    private void loadPrinter(boolean keepCursor) {
        currentTask = null;
        if (level.isClientSide)
            return;
        if (!hasValidTarget()) {
            printer.resetSchematic();
            return;
        }
        boolean resumed = printer.loadSchematic(structureTemplate, targetPos, new StructurePlaceSettings().setRotation(rotation).setMirror(mirror), level, keepCursor);
        if (printer.isErrored() || printer.isWorldEmpty() || (!resumed && !printer.advanceCurrentPos()))
            finishPrinting();
    }

    public @Nullable BuildTask getCurrentTask() {
        if (level.isClientSide || !started)
            return null;
        for (int scanned = 0; scanned < SCAN_LIMIT_PER_TICK && printer.isLoaded(); scanned++) {
            if (!printer.isCurrentTargetLoaded(level))
                return null;
            if (printer.shouldPlaceCurrent(level, this::shouldPlace)) {
                if (currentTask == null)
                    currentTask = printer.getCurrentTask();
                if (currentTask != null)
                    return currentTask;
            }
            advance();
        }
        return null;
    }

    public void completeCurrentTask() {
        if (currentTask != null)
            advance();
    }

    private void advance() {
        currentTask = null;
        if (printer.advanceCurrentPos())
            setChanged();
        else
            finishPrinting();
    }

    protected boolean shouldPlace(BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, BlockState toReplace, @Nullable BlockState toReplaceOther, boolean isNormalCube) {
        return true;
    }

    protected void finishPrinting() {
        printer.sendBlockUpdates(level);
        printer.resetSchematic();
        structureTemplate = null;
        started = false;
        updateBlock();
    }

    public void setPowered(boolean powered) {
        boolean shouldRun = powered && hasValidTarget();
        if (started == shouldRun) {
            return;
        }
        started = shouldRun;
        updateBlock();
    }

    public int getRange() {
        return 40;
    }

    public void setStructure(StructureTemplate structureTemplate, SchematicPlacement placement) {
        if(this.level.isClientSide) {
            return;
        }
        this.structureTemplate = structureTemplate;
        this.targetPos = placement.anchor().pos().above();
        this.rotation = placement.rotation();
        this.mirror = placement.mirror();
        loadPrinter(false);
        started = hasValidTarget() && level.hasNeighborSignal(worldPosition);
        updateBlock();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (structureTemplate != null) {
            tag.put("structureTemplate", structureTemplate.save(new CompoundTag()));
        }
        NBTUtil.storeNullableBlockPos(tag, "targetPos", targetPos);
        tag.putString("rotation", rotation.getSerializedName());
        tag.putString("mirror", mirror.getSerializedName());
        tag.putBoolean("started", started);
        if(assignedGeist != null){
            tag.putUUID("assignedGeist", assignedGeist);
        }
        CompoundTag printerTag = new CompoundTag();
        printer.write(printerTag);
        tag.put("printer", printerTag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("structureTemplate")) {
            structureTemplate = new StructureTemplate();
            structureTemplate.load(registries.lookupOrThrow(Registries.BLOCK), tag.getCompound("structureTemplate"));
        }
        targetPos = NBTUtil.getNullablePos(tag, "targetPos");
        rotation = Rotation.CODEC.parse(NbtOps.INSTANCE, tag.get("rotation")).result().orElse(Rotation.NONE);
        mirror = Mirror.CODEC.parse(NbtOps.INSTANCE, tag.get("mirror")).result().orElse(Mirror.NONE);
        started = tag.getBoolean("started");
        if(tag.contains("assignedGeist")){
            assignedGeist = tag.getUUID("assignedGeist");
        }
        if (tag.contains("printer"))
            printer.fromTag(tag.getCompound("printer"), false);
    }


    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {

    }

    AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void getTooltip(List<Component> tooltip) {
        if(started){
            tooltip.add(Component.translatable("ars_nouveau.builder_geist.started"));
        }
        if(targetPos == null){
            tooltip.add(Component.translatable("ars_nouveau.builder_geist.no_target"));
        } else {
            tooltip.add(Component.translatable("ars_nouveau.builder_geist.target", targetPos.getX(), targetPos.getY(), targetPos.getZ()));
        }
        if(structureTemplate == null){
            tooltip.add(Component.translatable("ars_nouveau.builder_geist.no_structure"));
        } else {
            tooltip.add(Component.translatable("ars_nouveau.builder_geist.structure", structureTemplate.getSize().getX(), structureTemplate.getSize().getY(), structureTemplate.getSize().getZ()));
        }
    }
}
