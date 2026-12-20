package com.hollingsworth.arsnouveau.api.structure;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.compat.CreateHandler;
import com.hollingsworth.arsnouveau.common.items.data.SchematicData;
import com.hollingsworth.arsnouveau.common.util.Log;
import com.hollingsworth.arsnouveau.setup.config.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;

public class SchematicManager {
    public static final Path SCHEMATICS_DIR = FMLPaths.GAMEDIR.get().resolve("schematics");
    public static final Path UPLOADED_SCHEMATICS_DIR = SCHEMATICS_DIR.resolve("uploaded");
    public static final StreamCodec<RegistryFriendlyByteBuf, StructureTemplate> TEMPLATE_STREAM = StreamCodec.of(
            (buf, template) -> ByteBufCodecs.TRUSTED_COMPOUND_TAG.encode(buf, template.save(new CompoundTag())),
            buf -> {
                StructureTemplate template = new StructureTemplate();
                template.load(buf.registryAccess().lookupOrThrow(Registries.BLOCK), ByteBufCodecs.compoundTagCodec(NbtAccounter::unlimitedHeap).decode(buf));
                return template;
            });

    // Yoinked from create
    public static String sanitizeName(String name) {
        return name.toLowerCase(Locale.ROOT).replaceAll("\\W+", "_");
    }

    public static boolean isValidOwner(String owner) {
        return owner.matches("[.*]?\\w{1,16}");
    }

    public static boolean saveSchematic(Player player, BoundingBox bounds, String name) {
        Level level = player.level();
        if (exceedsMaxDimension(bounds.getXSpan(), bounds.getYSpan(), bounds.getZSpan())) {
            player.displayClientMessage(Component.translatable("ars_nouveau.schematic.too_large"), false);
            return false;
        }
        if (!level.hasChunksAt(bounds.minX(), bounds.minY(), bounds.minZ(), bounds.maxX(), bounds.maxY(), bounds.maxZ())) {
            return false;
        }
        StructureTemplate template = new StructureTemplate();
        template.fillFromWorld(level, new BlockPos(bounds.minX(), bounds.minY(), bounds.minZ()), new Vec3i(bounds.getXSpan(), bounds.getYSpan(), bounds.getZSpan()), true, Blocks.AIR);
        CompoundTag tag = template.save(new CompoundTag());
        String structureVoid = BuiltInRegistries.BLOCK.getKey(Blocks.STRUCTURE_VOID).toString();
        for (Tag state : tag.getList(StructureTemplate.PALETTE_TAG, Tag.TAG_COMPOUND)) {
            if (state instanceof CompoundTag compound && compound.getString("Name").equals(structureVoid)) {
                compound.putString("Name", BuiltInRegistries.BLOCK.getKey(Blocks.AIR).toString());
            }
        }
        if (ArsNouveau.createLoaded) {
            CreateHandler.clampGlueBoxes(level, AABB.of(bounds), tag);
        }
        return saveSchematic(player, tag, name);
    }

    public static boolean saveSchematic(Player player, CompoundTag tag, String name) {
        Level level = player.level();
        name = sanitizeName(name);
        if (name.isEmpty()) {
            return false;
        }
        ListTag size = tag.getList(StructureTemplate.SIZE_TAG, Tag.TAG_INT);
        if (size.size() != 3 || exceedsMaxDimension(size.getInt(0), size.getInt(1), size.getInt(2))) {
            player.displayClientMessage(Component.translatable("ars_nouveau.schematic.too_large"), false);
            return false;
        }
        Path path = getPath(level, player.getGameProfile().getName(), name);
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            NbtIo.writeCompressed(tag, out);
            int maxSize = ServerConfig.MAX_SCHEMATIC_SIZE.get();
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (out.size() > maxSize * 1000L && (server == null || !server.isSingleplayerOwner(player.getGameProfile()))) {
                player.displayClientMessage(Component.translatable("ars_nouveau.schematic.too_large", out.size() / 1000, maxSize), false);
                return false;
            }
            Files.createDirectories(path.getParent());
            if (!level.isClientSide) {
                List<Path> others;
                try (Stream<Path> files = Files.list(path.getParent())) {
                    others = files.filter(file -> !file.equals(path)).sorted(Comparator.comparingLong(file -> file.toFile().lastModified())).toList();
                }
                for (Path file : others.subList(0, Math.max(0, others.size() - ServerConfig.MAX_SCHEMATICS.get() + 1))) {
                    Files.deleteIfExists(file);
                }
            }
            Files.write(path, out.toByteArray());
            return true;
        } catch (IOException e) {
            Log.getLogger().error("Failed to save schematic {}", path, e);
            return false;
        }
    }

    private static boolean exceedsMaxDimension(int x, int y, int z) {
        int maxDimension = ServerConfig.MAX_SCHEMATIC_DIMENSION.get();
        return x > maxDimension || y > maxDimension || z > maxDimension;
    }

    public static StructureTemplate loadSchematic(Level level, SchematicData data) {
        return loadStructure(level, getPath(level, data.owner(), data.name()));
    }

    public static StructureTemplate loadStructure(Level level, Path path) {
        StructureTemplate template = new StructureTemplate();
        if (Files.exists(path)) {
            try {
                byte[] header;
                try (InputStream in = Files.newInputStream(path)) {
                    header = in.readNBytes(2);
                }
                if (header.length == 2 && ((header[0] & 0xFF) | (header[1] & 0xFF) << 8) == GZIPInputStream.GZIP_MAGIC) {
                    template.load(level.holderLookup(Registries.BLOCK), NbtIo.readCompressed(path, NbtAccounter.create(0x20000000L)));
                } else {
                    Log.getLogger().warn("Schematic {} is not GZIP encoded", path);
                }
            } catch (IOException | NbtException e) {
                Log.getLogger().error("Failed to load schematic {}", path, e);
            }
        }
        return template;
    }

    public static Path getPath(Level level, String owner, String name) {
        return level.isClientSide ? SCHEMATICS_DIR.resolve(name + ".nbt") : getUploadedPath(owner, name);
    }

    public static Path getUploadedPath(String owner, String name) {
        return UPLOADED_SCHEMATICS_DIR.resolve(owner).resolve(name + ".nbt");
    }

    public static List<StructureLocations> getUploadedLocations() {
        List<StructureLocations> locations = new ArrayList<>();
        if (!Files.isDirectory(UPLOADED_SCHEMATICS_DIR)) {
            return locations;
        }
        try (Stream<Path> ownerDirs = Files.list(UPLOADED_SCHEMATICS_DIR)) {
            for (Path ownerDir : ownerDirs.filter(Files::isDirectory).toList()) {
                String owner = ownerDir.getFileName().toString();
                if (!isValidOwner(owner)) {
                    continue;
                }
                collectLocations(ownerDir, owner, true, false, locations);
            }
        } catch (IOException e) {
            Log.getLogger().error("Failed to list uploaded schematics in {}", UPLOADED_SCHEMATICS_DIR, e);
        }
        return locations;
    }

    public static List<StructureLocations> getClientLocations(String owner) {
        List<StructureLocations> locations = new ArrayList<>();
        collectLocations(SCHEMATICS_DIR, owner, false, true, locations);
        return locations;
    }

    private static void collectLocations(Path dir, String owner, boolean isUploaded, boolean isClientSide, List<StructureLocations> out) {
        if (!Files.isDirectory(dir)) {
            return;
        }
        try (Stream<Path> files = Files.list(dir)) {
            for (Path file : files.filter(Files::isRegularFile).toList()) {
                String name = file.getFileName().toString();
                if (!name.endsWith(".nbt")) {
                    continue;
                }
                String id = name.substring(0, name.length() - 4);
                if (!id.isEmpty() && id.equals(sanitizeName(id))) {
                    out.add(new StructureLocations(id, owner, isUploaded, isClientSide));
                }
            }
        } catch (IOException e) {
            Log.getLogger().error("Failed to list schematics in {}", dir, e);
        }
    }

    public record StructureLocations(String id, String owner, boolean isUploaded, boolean isClientSide){
        public static StreamCodec<RegistryFriendlyByteBuf, StructureLocations> STREAM = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8,
                StructureLocations::id,
                ByteBufCodecs.STRING_UTF8,
                StructureLocations::owner,
                ByteBufCodecs.BOOL,
                StructureLocations::isUploaded,
                ByteBufCodecs.BOOL,
                StructureLocations::isClientSide,
                StructureLocations::new
        );
    }
}
