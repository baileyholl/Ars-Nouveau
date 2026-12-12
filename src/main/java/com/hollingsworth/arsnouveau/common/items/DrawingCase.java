package com.hollingsworth.arsnouveau.common.items;

import com.hollingsworth.arsnouveau.api.structure.SchematicManager;
import com.hollingsworth.arsnouveau.common.network.Networking;
import com.hollingsworth.arsnouveau.common.network.PacketOpenDrawingCase;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class DrawingCase extends ModItem {

    public DrawingCase() {
        super(defaultProps().stacksTo(1));
    }


    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        if(player instanceof ServerPlayer serverPlayer){
            Networking.sendToPlayerClient(new PacketOpenDrawingCase(SchematicManager.getUploadedLocations()), serverPlayer);
        }
        return super.use(level, player, usedHand);
    }
}
