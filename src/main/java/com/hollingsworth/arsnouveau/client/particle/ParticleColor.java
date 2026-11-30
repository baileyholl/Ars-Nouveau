package com.hollingsworth.arsnouveau.client.particle;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.particle.IParticleColor;
import com.hollingsworth.arsnouveau.api.particle.IParticleColorType;
import com.hollingsworth.arsnouveau.api.registry.ParticleColorRegistry;
import com.hollingsworth.arsnouveau.common.util.ANCodecs;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.common.util.NeoForgeExtraCodecs;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Modified class of ElementType: https://github.com/Sirttas/ElementalCraft/blob/b91ca42b3d139904d9754d882a595406bad1bd18/src/main/java/sirttas/elementalcraft/ElementType.java
 */
public class ParticleColor implements IParticleColor, Cloneable {
    // TODO: breaking change, make this Codec<IParticleColor> when deprecated codecs are removed
    public static final MapCodec<ParticleColor> CODEC = MapCodec.recursive("ParticleColor", self -> NeoForgeExtraCodecs.withAlternative(
            ParticleColorRegistry.PARTICLE_COLOR_REGISTRY.byNameCodec().dispatchMap(ParticleColor::getType, IParticleColorType::codec),
            ParticleColor.OLD_REGISTRY_CODEC));

    public static final StreamCodec<RegistryFriendlyByteBuf, ParticleColor> STREAM = NeoForgeStreamCodecs.lazy(() -> ByteBufCodecs.registry(ParticleColorRegistry.PARTICLE_COLOR_REGISTRY_KEY).dispatch(ParticleColor::getType, IParticleColorType::streamCodec));

    @Deprecated(forRemoval = true)
    public static final StreamCodec<RegistryFriendlyByteBuf, ParticleColor> OLD_REGISTRY_STREAM = StreamCodec.of(
            (buf, val) -> {
                buf.writeResourceLocation(val.getRegistryName());
                buf.writeInt(val.getRedInt());
                buf.writeInt(val.getGreenInt());
                buf.writeInt(val.getBlueInt());
            },
            buf -> ParticleColorRegistry.from(buf.readResourceLocation(), buf.readInt(), buf.readInt(), buf.readInt())
    );

    @Deprecated(forRemoval = true)
    public static final MapCodec<ParticleColor> OLD_REGISTRY_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("id").forGetter(ParticleColor::getRegistryName),
            Codec.INT.fieldOf("r").forGetter(ParticleColor::getRedInt),
            Codec.INT.fieldOf("g").forGetter(ParticleColor::getGreenInt),
            Codec.INT.fieldOf("b").forGetter(ParticleColor::getBlueInt)
    ).apply(instance, ParticleColorRegistry::from));

    public static final MapCodec<ParticleColor> CONSTANT_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.fieldOf("r").forGetter(ParticleColor::getRedInt),
            Codec.INT.fieldOf("g").forGetter(ParticleColor::getGreenInt),
            Codec.INT.fieldOf("b").forGetter(ParticleColor::getBlueInt)
    ).apply(instance, ParticleColor::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ParticleColor> CONSTANT_STREAM = StreamCodec.of(
            (buf, val) -> {
                buf.writeInt(val.getRedInt());
                buf.writeInt(val.getGreenInt());
                buf.writeInt(val.getBlueInt());
            },
            buf -> {
                int r = buf.readInt();
                int g = buf.readInt();
                int b = buf.readInt();
                return new ParticleColor(r, g, b);
            }
    );

    @Deprecated(forRemoval = true)
    public static final ResourceLocation ID = ArsNouveau.prefix("constant");

    public static final ParticleColor DEFAULT = new ParticleColor(255, 25, 180);
    public static final ParticleColor WHITE = new ParticleColor(255, 255, 255);
    public static final ParticleColor RED = new ParticleColor(255, 50, 50);
    public static final ParticleColor GREEN = new ParticleColor(50, 255, 50);
    public static final ParticleColor BLUE = new ParticleColor(50, 50, 255);
    public static final ParticleColor YELLOW = new ParticleColor(255, 255, 0);
    public static final ParticleColor PURPLE = new ParticleColor(255, 50, 255);
    public static final ParticleColor CYAN = new ParticleColor(50, 255, 255);
    public static final ParticleColor ORANGE = new ParticleColor(255, 128, 0);

    public static final ParticleColor MAGENTA = new ParticleColor(255, 0, 255);
    public static final ParticleColor LIGHT_BLUE = new ParticleColor(173, 216, 230);
    public static final ParticleColor LIME = new ParticleColor(0, 255, 0);
    public static final ParticleColor PINK = new ParticleColor(255, 192, 203);
    public static final ParticleColor GRAY = new ParticleColor(128, 128, 128);
    public static final ParticleColor LIGHT_GRAY = new ParticleColor(211, 211, 211);
    public static final ParticleColor BROWN = new ParticleColor(125, 42, 42);

    public static final ParticleColor BLACK = new ParticleColor(0, 0, 0);
    // Used to represent 'no tint' in the styles menu.
    public static final ParticleColor NONE = new ParticleColor(255, 255, 255);

    // all 16 colors in rainbow order
    public static final List<ParticleColor> PRESET_COLORS = List.of(
            BROWN, RED, ORANGE, YELLOW, LIME, GREEN, CYAN, LIGHT_BLUE, BLUE, PURPLE, MAGENTA, PINK, WHITE, LIGHT_GRAY, GRAY, BLACK
    );

    public static final ParticleColor TO_HIGHLIGHT = RED;
    public static final ParticleColor FROM_HIGHLIGHT = CYAN;
    public static final Random random = new Random();

    private final float r;
    private final float g;
    private float b;
    private final int color;

    public ParticleColor(int r, int g, int b) {
        this.r = Math.max(r, 1) / 255F;
        this.g = Math.max(g, 1) / 255F;
        this.b = Math.max(b, 1) / 255F;
        this.color = (r << 16) | (g << 8) | b;
    }

    public ParticleColor(double red, double green, double blue) {
        this((int) red, (int) green, (int) blue);
    }

    public static ParticleColor makeRandomColor(int r, int g, int b, RandomSource random) {
        return new ParticleColor(random.nextInt(r), random.nextInt(g), random.nextInt(b));
    }

    public ParticleColor(float r, float g, float b) {
        this((int) r, (int) g, (int) b);
    }

    public ParticleColor(CompoundTag compoundTag) {
        this(compoundTag.getInt("r"), compoundTag.getInt("g"), compoundTag.getInt("b"));
    }

    public static ParticleColor fromInt(int color) {
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = (color) & 0xFF;
        return new ParticleColor(r, g, b);
    }

    public static ParticleColor defaultParticleColor() {
        return new ParticleColor(255, 25, 180);
    }

    public float getRed() {
        return r;
    }

    public int getRedInt() {
        return (int) (r * 255.0);
    }

    public float getGreen() {
        return g;
    }

    public int getGreenInt() {
        return (int) (g * 255.0);
    }

    public float getBlue() {
        return b;
    }

    public int getBlueInt() {
        return (int) (b * 255.0);
    }

    public int getColor() {
        return color;
    }

    @Override
    public ResourceLocation getRegistryName() {
        return ID;
    }

    @Override
    public IParticleColorType<?> getType() {
        return getClass() == ParticleColor.class ? ParticleColorRegistry.CONSTANT_TYPE.get() : ParticleColorRegistry.LEGACY_TYPE.get();
    }

    @Deprecated(forRemoval = true)
    public CompoundTag serialize() {
        IParticleColorType<?> type = getType();
        if (type != ParticleColorRegistry.CONSTANT_TYPE.get() && type != ParticleColorRegistry.LEGACY_TYPE.get()) {
            return (CompoundTag) ANCodecs.encode(CODEC.codec(), this);
        }
        CompoundTag tag = new CompoundTag();
        // Wrap and store as int because we don't want to lose precision
        ParticleColor.IntWrapper wrapper = toWrapper();
        tag.putInt("r", wrapper.r);
        tag.putInt("g", wrapper.g);
        tag.putInt("b", wrapper.b);
        tag.putString("type", getRegistryName().toString());
        return tag;
    }

    public String toString() {
        return "" + this.r + "," + this.g + "," + this.b;
    }

    @Deprecated(forRemoval = true)
    public IntWrapper toWrapper() {
        return new IntWrapper(this);
    }

    public ParticleColor nextColor(int ticks) {
        ParticleColor.IntWrapper wrapper = toWrapper();
        return new ParticleColor(random.nextInt(wrapper.r), random.nextInt(wrapper.g), random.nextInt(wrapper.b));
    }

    public double euclideanDistance(ParticleColor color) {
        return Math.sqrt(Math.pow(this.r - color.getRed(), 2) + Math.pow(this.g - color.getGreen(), 2) + Math.pow(this.b - color.getBlue(), 2));
    }

    @Override
    public ParticleColor clone() {
        try {
            ParticleColor clone = (ParticleColor) super.clone();

            return clone;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ParticleColor that = (ParticleColor) o;
        return Objects.equals(getRegistryName(), that.getRegistryName()) && Float.compare(r, that.r) == 0 && Float.compare(g, that.g) == 0 && Float.compare(b, that.b) == 0 && color == that.color;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getRegistryName(), r, g, b, color);
    }

    public String toHex() {
        return String.format("#%02x%02x%02x", getRedInt(), getGreenInt(), getBlueInt());
    }

    public static ParticleColor fromHex(String colorStr) {
        return new ParticleColor(
                Integer.valueOf(colorStr.substring(1, 3), 16),
                Integer.valueOf(colorStr.substring(3, 5), 16),
                Integer.valueOf(colorStr.substring(5, 7), 16));
    }

    public ParticleColor getOppositeColor() {
        double y = (299 * getRedInt() + 587 * getGreenInt() + 114 * getBlueInt()) / 1000;
        return y >= 128 ? ParticleColor.BLACK : ParticleColor.WHITE;
    }


    @Deprecated(forRemoval = true)
    public static class IntWrapper implements Cloneable {
        public int r;
        public int g;
        public int b;

        public IntWrapper(int r, int g, int b) {
            this.r = Math.max(1, r);
            this.g = Math.max(1, g);
            this.b = Math.max(1, b);
        }

        public IntWrapper(ParticleColor color) {
            this.r = Math.max(1, (int) (color.getRed() * 255.0));
            this.g = Math.max(1, (int) (color.getGreen() * 255.0));
            this.b = Math.max(1, (int) (color.getBlue() * 255.0));
        }

        public ParticleColor toParticleColor() {
            return new ParticleColor(r, g, b);
        }

        @Override
        public IntWrapper clone() {
            try {
                IntWrapper clone = (IntWrapper) super.clone();
                return clone;
            } catch (CloneNotSupportedException e) {
                throw new AssertionError();
            }
        }
    }
}
