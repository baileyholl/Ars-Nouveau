package com.hollingsworth.arsnouveau.common.block.tile;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.items.data.SchematicData;
import com.hollingsworth.arsnouveau.common.network.Networking;
import com.hollingsworth.arsnouveau.common.network.PacketUpdateDimTile;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Tuple;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

public class StructureProjectorTile extends PlanariumRenderingTile {
    private StructureTemplate template;
    private boolean schematic;

    public StructureProjectorTile(BlockPos pos, BlockState state) {
        super(BlockRegistry.STRUCTURE_PROJECTOR_TILE, pos, state);
    }

    @Override
    public void setName(Component name) {
        if (level instanceof ServerLevel serverLevel) {
            if (name == null) {
                this.name = null;
                this.key = null;
                updateBlock();
            } else {
                setDimension(name.getString(), serverLevel);
            }
        }
    }

    @Override
    public @Nullable ServerLevel setDimension(String dimName, ServerLevel serverLevel) {
        this.template = null;
        this.schematic = false;
        Tuple<ServerLevel, PlanariumTile.DimManager.Entry> dimension = PlanariumTile.dimManager.getExistingPlanarium(dimName, serverLevel, worldPosition);
        if (dimension == null) {
            this.key = null;
            this.name = null;
            updateBlock();
            return null;
        }
        this.key = dimension.getA().dimension();
        this.name = Component.literal(dimName);
        var managerEntry = dimension.getB();
        if (managerEntry != null) {
            lastUpdated = managerEntry.lastUpdated();
            Networking.sendToNearbyClient(level, worldPosition, new PacketUpdateDimTile(worldPosition, managerEntry.template()));
        }
        updateBlock();
        return dimension.getA();
    }

    public void setSchematic(SchematicData data, StructureTemplate template) {
        if (level.isClientSide || template.getSize().equals(Vec3i.ZERO)) {
            return;
        }
        String owner = data.owner().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9._-]", "_");
        ResourceLocation keyId = ArsNouveau.prefix("schematic/" + owner + "/" + data.name());
        this.template = fitToPlanarium(template);
        this.schematic = true;
        this.name = null;
        this.key = ResourceKey.create(Registries.DIMENSION, keyId);
        this.lastUpdated = level.getGameTime();
        Networking.sendToNearbyClient(level, worldPosition, new PacketUpdateDimTile(worldPosition, this.template));
        updateBlock();
    }

    private StructureTemplate fitToPlanarium(StructureTemplate template) {
        CompoundTag tag = template.save(new CompoundTag());
        Vec3i size = template.getSize();
        int offsetX = (32 - size.getX()) / 2;
        int offsetZ = (32 - size.getZ()) / 2;
        ListTag kept = new ListTag();
        for (Tag blockTag : tag.getList(StructureTemplate.BLOCKS_TAG, Tag.TAG_COMPOUND)) {
            CompoundTag block = (CompoundTag) blockTag;
            ListTag pos = block.getList(StructureTemplate.BLOCK_TAG_POS, Tag.TAG_INT);
            int x = pos.getInt(0) + offsetX;
            int y = pos.getInt(1);
            int z = pos.getInt(2) + offsetZ;
            if (x < 0 || x >= 32 || y < 0 || y >= 31 || z < 0 || z >= 32) {
                continue;
            }
            block.put(StructureTemplate.BLOCK_TAG_POS, intList(x, y, z));
            kept.add(block);
        }
        tag.put(StructureTemplate.BLOCKS_TAG, kept);
        tag.put(StructureTemplate.ENTITIES_TAG, new ListTag());
        tag.put(StructureTemplate.SIZE_TAG, intList(32, 31, 32));
        StructureTemplate fitted = new StructureTemplate();
        fitted.load(level.holderLookup(Registries.BLOCK), tag);
        return fitted;
    }

    private static ListTag intList(int... values) {
        ListTag list = new ListTag();
        for (int value : values) {
            list.add(IntTag.valueOf(value));
        }
        return list;
    }

    @Override
    public @Nullable StructureTemplate getTemplate() {
        return template != null ? template : super.getTemplate();
    }


    public boolean isSchematicRendering() {
        return schematic;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("schematic", schematic);
        if (template != null) {
            tag.put("template", template.save(new CompoundTag()));
        }
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.@NotNull Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.remove("template");
        return tag;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        schematic = tag.getBoolean("schematic");
        if (tag.contains("template")) {
            template = new StructureTemplate();
            template.load(registries.lookupOrThrow(Registries.BLOCK), tag.getCompound("template"));
        }
    }
}
