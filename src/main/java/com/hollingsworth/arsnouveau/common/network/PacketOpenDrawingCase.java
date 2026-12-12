package com.hollingsworth.arsnouveau.common.network;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.structure.SchematicManager;
import com.hollingsworth.arsnouveau.client.gui.drawing_case.DrawingCaseScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class PacketOpenDrawingCase extends AbstractPacket {
    public static final Type<PacketOpenDrawingCase> TYPE = new Type<>(ArsNouveau.prefix("open_drawing_case"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketOpenDrawingCase> CODEC = StreamCodec.composite(
            SchematicManager.StructureLocations.STREAM.apply(ByteBufCodecs.list()),
            p -> p.structureLocations,
            PacketOpenDrawingCase::new
    );

    public List<SchematicManager.StructureLocations> structureLocations;

    public PacketOpenDrawingCase() {
        this.structureLocations = new ArrayList<>();
    }

    public PacketOpenDrawingCase(List<SchematicManager.StructureLocations> structureLocations) {
        this.structureLocations = structureLocations;
    }


    @Override
    public void onServerReceived(MinecraftServer minecraftServer, ServerPlayer player) {
        Networking.sendToPlayerClient(new PacketOpenDrawingCase(SchematicManager.getUploadedLocations()), player);
    }

    @Override
    public void onClientReceived(Minecraft minecraft, Player player) {
        Handle.handle(this, minecraft, player);
    }

    private static class Handle {
        public static void handle(PacketOpenDrawingCase packet, Minecraft minecraft, Player player) {
            ArsNouveau.proxy.getMinecraft().setScreen(new DrawingCaseScreen(packet.structureLocations));
        }
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
