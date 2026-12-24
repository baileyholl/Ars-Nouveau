package com.hollingsworth.arsnouveau.common.network;

import net.minecraft.core.GlobalPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.core.BlockPos;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.items.SchematicItem;
import com.hollingsworth.arsnouveau.common.items.data.SchematicData;
import com.hollingsworth.arsnouveau.common.items.data.SchematicPlacement;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class PacketSetSchematicPlacement extends AbstractPacket {
    public static final Type<PacketSetSchematicPlacement> TYPE = new Type<>(ArsNouveau.prefix("set_schematic_placement"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetSchematicPlacement> CODEC = StreamCodec.composite(
            NeoForgeStreamCodecs.enumCodec(InteractionHand.class),
            p -> p.hand,
            BlockPos.STREAM_CODEC,
            p -> p.anchor,
            NeoForgeStreamCodecs.enumCodec(Rotation.class),
            p -> p.rotation,
            NeoForgeStreamCodecs.enumCodec(Mirror.class),
            p -> p.mirror,
            PacketSetSchematicPlacement::new
    );

    public InteractionHand hand;
    public BlockPos anchor;
    public Rotation rotation;
    public Mirror mirror;

    public PacketSetSchematicPlacement(InteractionHand hand, BlockPos anchor, Rotation rotation, Mirror mirror) {
        this.hand = hand;
        this.anchor = anchor;
        this.rotation = rotation;
        this.mirror = mirror;
    }

    @Override
    public void onServerReceived(MinecraftServer minecraftServer, ServerPlayer player) {
        ItemStack stack = player.getItemInHand(hand);
        SchematicData data = stack.get(DataComponentRegistry.SCHEMATIC);
        if (!(stack.getItem() instanceof SchematicItem) || data == null || data.size().isEmpty() || !player.level().isInWorldBounds(anchor)) {
            return;
        }
        stack.set(DataComponentRegistry.SCHEMATIC, new SchematicData(data.name(), data.owner(), data.size(), Optional.of(new SchematicPlacement(GlobalPos.of(player.level().dimension(), anchor), rotation, mirror))));
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
