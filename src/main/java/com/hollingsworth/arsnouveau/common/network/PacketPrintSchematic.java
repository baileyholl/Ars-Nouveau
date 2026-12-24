package com.hollingsworth.arsnouveau.common.network;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.structure.SchematicManager;
import com.hollingsworth.arsnouveau.common.items.data.SchematicData;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class PacketPrintSchematic extends AbstractPacket {
    public static final Type<PacketPrintSchematic> TYPE = new Type<>(ArsNouveau.prefix("print_schematic"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketPrintSchematic> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            p -> p.owner,
            ByteBufCodecs.STRING_UTF8,
            p -> p.id,
            ByteBufCodecs.optional(SchematicManager.TEMPLATE_STREAM),
            p -> p.upload,
            PacketPrintSchematic::new
    );

    public String owner;
    public String id;
    public Optional<StructureTemplate> upload;

    public PacketPrintSchematic(String owner, String id, Optional<StructureTemplate> upload) {
        this.owner = owner;
        this.id = id;
        this.upload = upload;
    }

    @Override
    public void onServerReceived(MinecraftServer minecraftServer, ServerPlayer player) {
        if (!SchematicManager.isValidOwner(owner) || id.isEmpty() || !id.equals(SchematicManager.sanitizeName(id))) {
            return;
        }
        StructureTemplate template;
        if (upload.isPresent()) {
            owner = player.getGameProfile().getName();
            template = upload.get();
            if (!SchematicManager.saveSchematic(player, template.save(new CompoundTag()), id)) {
                return;
            }
        } else {
            template = SchematicManager.loadStructure(player.level(), SchematicManager.getUploadedPath(owner, id));
        }
        if (template.getSize().equals(Vec3i.ZERO)) {
            return;
        }
        ItemStack stack = ItemsRegistry.SCHEMATIC.get().getDefaultInstance();
        stack.set(DataComponentRegistry.SCHEMATIC, new SchematicData(id, owner, Optional.of(template.getSize()), Optional.empty()));
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
