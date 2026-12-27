package com.hollingsworth.arsnouveau.common.items;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.structure.SchematicManager;
import com.hollingsworth.arsnouveau.common.block.tile.BuilderGeistTile;
import com.hollingsworth.arsnouveau.common.block.tile.StructureProjectorTile;
import com.hollingsworth.arsnouveau.common.compat.CreateHandler;
import com.hollingsworth.arsnouveau.client.events.SchematicCaptureEvents;
import com.hollingsworth.arsnouveau.common.items.data.SchematicData;
import com.hollingsworth.arsnouveau.common.items.data.SchematicPlacement;
import com.hollingsworth.arsnouveau.common.util.Log;
import com.hollingsworth.arsnouveau.setup.config.ServerConfig;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.NotNull;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;

public class SchematicItem extends ModItem {

    public SchematicItem() {
        super(ItemsRegistry.defaultItemProperties().stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos clickedPos = context.getClickedPos();
        ItemStack stack = context.getItemInHand();
        SchematicData schematicData = stack.get(DataComponentRegistry.SCHEMATIC);
        if(level.getBlockEntity(clickedPos) instanceof StructureProjectorTile projectorTile){
            if(schematicData == null || schematicData.size().isEmpty()){
                return InteractionResult.FAIL;
            }
            if(!level.isClientSide){
                projectorTile.setSchematic(schematicData, SchematicManager.loadSchematic(level, schematicData));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if(level.getBlockEntity(clickedPos) instanceof BuilderGeistTile builderGeistTile){
            if(schematicData == null || schematicData.size().isEmpty() || schematicData.placement().isEmpty()){
                return InteractionResult.FAIL;
            }
            SchematicPlacement placement = schematicData.placement().get();
            if(!placement.anchor().dimension().equals(level.dimension())){
                return InteractionResult.FAIL;
            }
            if(!level.isClientSide){
                builderGeistTile.setStructure(SchematicManager.loadSchematic(level, schematicData), placement);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        SchematicData data = stack.get(DataComponentRegistry.SCHEMATIC);
        if (data == null || data.size().isEmpty()) {
            return InteractionResultHolder.pass(stack);
        }
        if (level.isClientSide && !data.equals(SchematicCaptureEvents.activeSchematic)) {
            SchematicCaptureEvents.requestSchematic(data.owner(), data.name(), template -> {
                if (data.equals(getHeldSchematic(player).get(DataComponentRegistry.SCHEMATIC))) {
                    SchematicCaptureEvents.startStructureRenderer(data, template);
                }
            });
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static ItemStack getHeldSchematic(Player player) {
        return player.getMainHandItem().getItem() instanceof SchematicItem ? player.getMainHandItem() : player.getOffhandItem();
    }


    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip2, @NotNull TooltipFlag flagIn) {
        super.appendHoverText(stack, context, tooltip2, flagIn);
        SchematicData data = stack.get(DataComponentRegistry.SCHEMATIC);
        if (data != null) {
            data.size().ifPresent(size -> tooltip2.add(Component.translatable("ars_nouveau.schematic.size", size.getX(), size.getY(), size.getZ())));
        } else {
            tooltip2.add(Component.translatable("ars_nouveau.schematic.no_data"));
        }
    }
}
