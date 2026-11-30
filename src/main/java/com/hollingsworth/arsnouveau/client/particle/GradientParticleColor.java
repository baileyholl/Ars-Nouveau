package com.hollingsworth.arsnouveau.client.particle;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.particle.IParticleColorType;
import com.hollingsworth.arsnouveau.api.registry.ParticleColorRegistry;
import com.hollingsworth.arsnouveau.client.ClientInfo;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.Objects;
import java.util.Optional;

// TODO: breaking change: remove extension of particle color
public class GradientParticleColor extends ParticleColor {

    public static final ResourceLocation ID = ArsNouveau.prefix("gradient");

    public static final MapCodec<GradientParticleColor> GRADIENT_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ParticleColor.CODEC.fieldOf("color1").forGetter(GradientParticleColor::color1),
            ParticleColor.CODEC.codec().lenientOptionalFieldOf("color2").forGetter((e) -> Optional.ofNullable(e.color2)),
            ParticleColor.CODEC.fieldOf("color3").forGetter(GradientParticleColor::color3),
            Codec.INT.fieldOf("transitionTime").forGetter(GradientParticleColor::transitionTime)
    ).apply(instance, GradientParticleColor::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, GradientParticleColor> GRADIENT_STREAM = StreamCodec.composite(
            ParticleColor.STREAM, GradientParticleColor::color1,
            ParticleColor.STREAM.apply(ByteBufCodecs::optional), e -> Optional.ofNullable(e.color2),
            ParticleColor.STREAM, GradientParticleColor::color3,
            ByteBufCodecs.INT, GradientParticleColor::transitionTime,
            GradientParticleColor::new
    );
    private ParticleColor[] frames = null;

    public ParticleColor color1;
    public ParticleColor color2;
    public ParticleColor color3;
    private int transitionTime;
    public int tickOffset;

    public GradientParticleColor(ParticleColor color1, ParticleColor color2, ParticleColor color3, int transitionTime) {
        this(color1, Optional.ofNullable(color2), color3, transitionTime);
    }

    public GradientParticleColor(ParticleColor color1, Optional<ParticleColor> color2, ParticleColor color3, int transitionTime) {
        super(0, 0, 0);
        this.color1 = color1;
        this.color2 = color2.orElse(null);
        if (this.color2 == ParticleColor.NONE) {
            this.color2 = null;
        }
        this.color3 = color3;
        this.transitionTime = transitionTime;
        this.tickOffset = 0;
    }

    public void generateFrames() {
        frames = new ParticleColor[1536];
        for (int i = 0; i < frames.length; i++) {
            float delta = i / (float) (frames.length - 1);
            ParticleColor from = color1;
            ParticleColor to = color3;
            if (color2 != null) {
                boolean firstHalf = delta < 0.5f;
                from = firstHalf ? color1 : color2;
                to = firstHalf ? color2 : color3;
                delta = firstHalf ? delta * 2 : delta * 2 - 1;
            }
            float red = Mth.lerp(delta, from.getRedInt(), to.getRedInt());
            float green = Mth.lerp(delta, from.getGreenInt(), to.getGreenInt());
            float blue = Mth.lerp(delta, from.getBlueInt(), to.getBlueInt());
            frames[i] = new ParticleColor(red, green, blue);
        }
    }

    public ParticleColor color1() {
        return color1;
    }

    public ParticleColor color2() {
        return color2;
    }

    public ParticleColor color3() {
        return color3;
    }

    public int transitionTime() {
        return transitionTime;
    }

    public ParticleColor[] frames() {
        if (frames == null) {
            generateFrames();
        }
        return frames;
    }

    @Deprecated(forRemoval = true) // Goes away when ParticleColor is no longer parent class
    public GradientParticleColor(int r, int g, int b) {
        super(r, g, b);
        this.color1 = new ParticleColor(r, g, b);
        this.color2 = null;
        this.color3 = ParticleColor.GRAY;
        this.transitionTime = 20;
        this.tickOffset = 0;
    }

    @Override
    public IParticleColorType<?> getType() {
        return ParticleColorRegistry.GRADIENT.get();
    }

    @Override
    public ParticleColor nextColor(int ticks) {
        return transition(ticks);
    }

    @Override
    public ParticleColor transition(int ticks) {
        ParticleColor[] frames = frames();
        long scaled = (long) ticks * Math.max(transitionTime, 1) / 20;
        int pos = (int) Math.floorMod(tickOffset + scaled, 2L * frames.length);
        return frames[pos < frames.length ? pos : 2 * frames.length - 1 - pos];
    }

    @Override
    public float getRed() {
        return transition(ClientInfo.ticksInGame).getRed();
    }

    @Override
    public int getRedInt() {
        return transition(ClientInfo.ticksInGame).getRedInt();
    }

    @Override
    public float getBlue() {
        return transition(ClientInfo.ticksInGame).getBlue();
    }

    @Override
    public int getBlueInt() {
        return transition(ClientInfo.ticksInGame).getBlueInt();
    }

    @Override
    public int getGreenInt() {
        return transition(ClientInfo.ticksInGame).getGreenInt();
    }

    @Override
    public float getGreen() {
        return transition(ClientInfo.ticksInGame).getGreen();
    }

    @Override
    public int getColor() {
        return transition(ClientInfo.ticksInGame).getColor();
    }

    @Override
    public ResourceLocation getRegistryName() {
        return ID;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        GradientParticleColor that = (GradientParticleColor) o;
        return transitionTime == that.transitionTime && Objects.equals(color1, that.color1) && Objects.equals(color2, that.color2) && Objects.equals(color3, that.color3);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), color1, color2, transitionTime, color3);
    }
}
