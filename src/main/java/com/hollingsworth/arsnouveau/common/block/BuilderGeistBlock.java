package com.hollingsworth.arsnouveau.common.block;

import com.hollingsworth.arsnouveau.api.structure.SchematicManager;
import com.hollingsworth.arsnouveau.common.block.tile.BuilderGeistTile;
import com.hollingsworth.arsnouveau.common.items.ModItem;
import com.hollingsworth.arsnouveau.common.items.data.SchematicData;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class BuilderGeistBlock extends ModBlock implements EntityBlock {

    public BuilderGeistBlock() {
        super(defaultProperties().noOcclusion());
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new BuilderGeistTile(blockPos, blockState);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof BuilderGeistTile tile) {
            tile.setPowered(level.hasNeighborSignal(pos));
        }
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        SchematicData data = stack.get(DataComponentRegistry.SCHEMATIC);
        if (data == null || !(level.getBlockEntity(pos) instanceof BuilderGeistTile tile)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
        }
        if (data.size().isEmpty() || data.placement().isEmpty() || !data.placement().get().anchor().dimension().equals(level.dimension())) {
            return ItemInteractionResult.FAIL;
        }
        if (!level.isClientSide) {
            tile.setStructure(SchematicManager.loadSchematic(level, data), data.placement().get());
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }
}
