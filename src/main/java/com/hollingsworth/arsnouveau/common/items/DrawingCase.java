package com.hollingsworth.arsnouveau.common.items;

import com.hollingsworth.arsnouveau.api.structure.SchematicManager;
import com.hollingsworth.arsnouveau.common.network.Networking;
import com.hollingsworth.arsnouveau.common.network.PacketGetSchematicList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

public class DrawingCase extends ModItem {

    public DrawingCase() {
        super(defaultProps().stacksTo(1));
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        if(context.getPlayer() instanceof ServerPlayer serverPlayer){
            Networking.sendToPlayerClient(new PacketGetSchematicList(SchematicManager.getUploadedLocations()), serverPlayer);
        }
        return super.onItemUseFirst(stack, context);
    }
}
