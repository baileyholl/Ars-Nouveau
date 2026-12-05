package com.hollingsworth.arsnouveau.common.network;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.event.EventQueue;
import com.hollingsworth.arsnouveau.api.event.FadeLightTimedEvent;
import com.hollingsworth.arsnouveau.api.structure.SchematicManager;
import com.hollingsworth.arsnouveau.client.gui.ViewSchematicsScreen;
import com.hollingsworth.arsnouveau.common.items.SchematicItem;
import com.hollingsworth.arsnouveau.common.items.data.SchematicData;
import com.hollingsworth.arsnouveau.common.light.LightManager;
import com.hollingsworth.arsnouveau.setup.config.Config;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

public class PacketGetSchematicList extends AbstractPacket {
    public static final Type<PacketGetSchematicList> TYPE = new Type<>(ArsNouveau.prefix("get_schematics"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketGetSchematicList> CODEC = StreamCodec.composite(
            SchematicManager.StructureLocations.STREAM.apply(ByteBufCodecs.list()),
            p -> p.structureLocations,
            PacketGetSchematicList::new
    );

    public List<SchematicManager.StructureLocations> structureLocations;

    public PacketGetSchematicList(List<SchematicManager.StructureLocations> structureLocations) {
        this.structureLocations = structureLocations;
    }

    @Override
    public void onServerReceived(MinecraftServer minecraftServer, ServerPlayer player) {

    }

    @Override
    public void onClientReceived(Minecraft minecraft, Player player) {
        Handle.handle(this, minecraft, player);
    }

    private static class Handle {
        public static void handle(PacketGetSchematicList packet, Minecraft minecraft, Player player) {
            ArsNouveau.proxy.getMinecraft().setScreen(new ViewSchematicsScreen(packet.structureLocations));
        }
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
