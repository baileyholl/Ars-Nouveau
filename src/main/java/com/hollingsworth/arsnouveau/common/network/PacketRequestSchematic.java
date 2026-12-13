package com.hollingsworth.arsnouveau.common.network;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.structure.SchematicManager;
import net.minecraft.core.Vec3i;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Files;
import java.nio.file.Path;

public class PacketRequestSchematic extends AbstractPacket {
    public static final Type<PacketRequestSchematic> TYPE = new Type<>(ArsNouveau.prefix("request_schematic"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketRequestSchematic> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            p -> p.owner,
            ByteBufCodecs.STRING_UTF8,
            p -> p.id,
            PacketRequestSchematic::new
    );

    public String owner;
    public String id;

    public PacketRequestSchematic(String owner, String id) {
        this.owner = owner;
        this.id = id;
    }

    @Override
    public void onServerReceived(MinecraftServer minecraftServer, ServerPlayer player) {
        if (!SchematicManager.isValidOwner(owner) || id.isEmpty() || !id.equals(SchematicManager.sanitizeName(id))) {
            return;
        }
        Path path = SchematicManager.getUploadedPath(owner, id);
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
