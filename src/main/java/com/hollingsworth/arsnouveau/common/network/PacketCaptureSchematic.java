package com.hollingsworth.arsnouveau.common.network;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.structure.SchematicManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;


public class PacketCaptureSchematic extends AbstractPacket {
    public static final Type<PacketCaptureSchematic> TYPE = new Type<>(ArsNouveau.prefix("capture_schematic"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketCaptureSchematic> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            p -> p.first,
            BlockPos.STREAM_CODEC,
            p -> p.second,
            UUIDUtil.STREAM_CODEC,
            p -> p.uuid,
            PacketCaptureSchematic::new
    );

    public BlockPos first;
    public BlockPos second;
    public UUID uuid;

    public PacketCaptureSchematic(BlockPos first, BlockPos second, UUID uuid) {
        this.first = first;
        this.second = second;
        this.uuid = uuid;
    }

    @Override
    public void onServerReceived(MinecraftServer minecraftServer, ServerPlayer player) {
        SchematicManager.saveSchematic(player, BoundingBox.fromCorners(first, second), uuid);
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
