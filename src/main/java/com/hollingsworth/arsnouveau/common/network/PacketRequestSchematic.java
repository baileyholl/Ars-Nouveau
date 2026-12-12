package com.hollingsworth.arsnouveau.common.network;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.structure.SchematicManager;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.Vec3i;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

public class PacketRequestSchematic extends AbstractPacket {
    public static final Type<PacketRequestSchematic> TYPE = new Type<>(ArsNouveau.prefix("request_schematic"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketRequestSchematic> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC,
            p -> p.owner,
            UUIDUtil.STREAM_CODEC,
            p -> p.id,
            PacketRequestSchematic::new
    );

    public UUID owner;
    public UUID id;

    public PacketRequestSchematic(UUID owner, UUID id) {
        this.owner = owner;
        this.id = id;
    }

    @Override
    public void onServerReceived(MinecraftServer minecraftServer, ServerPlayer player) {
        Path path = SchematicManager.UPLOADED_SCHEMATICS_DIR.resolve(owner.toString()).resolve(id + ".nbt");
        if (!Files.isRegularFile(path)) {
            return;
        }
        StructureTemplate template = SchematicManager.loadStructure(player.level(), path);
        if (!template.getSize().equals(Vec3i.ZERO)) {
            Networking.sendToPlayerClient(new PacketSchematicDownload(owner, id, template), player);
        }
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
