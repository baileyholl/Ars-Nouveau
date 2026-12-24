package com.hollingsworth.arsnouveau.common.items.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

public record SchematicPlacement(GlobalPos anchor, Rotation rotation, Mirror mirror) {
    public static final Codec<SchematicPlacement> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            GlobalPos.CODEC.fieldOf("anchor").forGetter(SchematicPlacement::anchor),
            Rotation.CODEC.fieldOf("rotation").forGetter(SchematicPlacement::rotation),
            Mirror.CODEC.fieldOf("mirror").forGetter(SchematicPlacement::mirror)
    ).apply(instance, SchematicPlacement::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, SchematicPlacement> STREAM_CODEC = StreamCodec.composite(
            GlobalPos.STREAM_CODEC,
            SchematicPlacement::anchor,
            NeoForgeStreamCodecs.enumCodec(Rotation.class),
            SchematicPlacement::rotation,
            NeoForgeStreamCodecs.enumCodec(Mirror.class),
            SchematicPlacement::mirror,
            SchematicPlacement::new
    );
}
