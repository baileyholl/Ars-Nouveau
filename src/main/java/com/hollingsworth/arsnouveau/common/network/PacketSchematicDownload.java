package com.hollingsworth.arsnouveau.common.network;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.structure.SchematicManager;
import com.hollingsworth.arsnouveau.client.gui.drawing_case.ViewSchematicScreen;
import com.hollingsworth.arsnouveau.common.util.Log;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public class PacketSchematicDownload extends AbstractPacket {
    public static final Type<PacketSchematicDownload> TYPE = new Type<>(ArsNouveau.prefix("schematic_download"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSchematicDownload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            p -> p.owner,
            ByteBufCodecs.STRING_UTF8,
            p -> p.id,
            SchematicManager.TEMPLATE_STREAM,
            p -> p.template,
            PacketSchematicDownload::new
    );

    public static final Set<String> PENDING_DOWNLOADS = new HashSet<>();

    public String owner;
    public String id;
    public StructureTemplate template;

    public PacketSchematicDownload(String owner, String id, StructureTemplate template) {
        this.owner = owner;
        this.id = id;
        this.template = template;
    }

    @Override
    public void onClientReceived(Minecraft minecraft, Player player) {
        Handle.handle(this, minecraft, player);
    }

    private static class Handle {
        public static void handle(PacketSchematicDownload packet, Minecraft minecraft, Player player) {
            if (!PENDING_DOWNLOADS.remove(packet.id)) {
                Log.getLogger().warn("Ignoring unrequested schematic download {}", packet.id);
                return;
            }
            if (packet.template.getSize().equals(Vec3i.ZERO)) {
                Log.getLogger().warn("Downloaded schematic {} is empty", packet.id);
                return;
            }
            if (!minecraft.hasSingleplayerServer()) {
                Path path = SchematicManager.getPath(player.level(), packet.owner, packet.id);
                try {
                    Files.createDirectories(path.getParent());
                    NbtIo.writeCompressed(packet.template.save(new CompoundTag()), path);
                } catch (IOException e) {
                    Log.getLogger().error("Failed to save downloaded schematic {}", path, e);
                    return;
                }
            }
            minecraft.setScreen(new ViewSchematicScreen(packet.template, packet.owner, packet.id, false));
        }
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
