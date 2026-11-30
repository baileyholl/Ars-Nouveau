package com.hollingsworth.arsnouveau.api.particle.configurations.properties;

import com.hollingsworth.arsnouveau.api.documentation.DocAssets;
import com.hollingsworth.arsnouveau.api.documentation.DocClientUtils;
import com.hollingsworth.arsnouveau.api.documentation.DocPlayerData;
import com.hollingsworth.arsnouveau.api.particle.configurations.ParticleConfigWidgetProvider;
import com.hollingsworth.arsnouveau.api.registry.ParticleColorRegistry;
import com.hollingsworth.arsnouveau.api.registry.ParticlePropertyRegistry;
import com.hollingsworth.arsnouveau.client.ClientInfo;
import com.hollingsworth.arsnouveau.client.gui.*;
import com.hollingsworth.arsnouveau.client.gui.buttons.ColorPresetButton;
import com.hollingsworth.arsnouveau.client.gui.buttons.FavoritedColorButton;
import com.hollingsworth.arsnouveau.client.gui.buttons.FramedImageButton;
import com.hollingsworth.arsnouveau.client.gui.buttons.SelectedParticleButton;
import com.hollingsworth.arsnouveau.client.particle.GradientParticleColor;
import com.hollingsworth.arsnouveau.client.particle.ParticleColor;
import com.hollingsworth.arsnouveau.client.particle.RainbowParticleColor;
import com.hollingsworth.nuggets.client.gui.NoShadowTextField;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ColorProperty extends BaseProperty<ColorProperty> {

    public static MapCodec<ColorProperty> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ParticleColor.CODEC.fieldOf("particleColor").forGetter(i -> i.particleColor),
            Codec.BOOL.fieldOf("tintDisabled").orElse(false).forGetter(i -> i.tintDisabled)
    ).apply(instance, ColorProperty::new));

    public static StreamCodec<RegistryFriendlyByteBuf, ColorProperty> STREAM_CODEC = StreamCodec.composite(ParticleColor.STREAM,
            (i) -> i.particleColor,
            ByteBufCodecs.BOOL,
            ColorProperty::isTintDisabled,
            ColorProperty::new);

    public ParticleColor particleColor;
    boolean tintDisabled = false;

    public ColorProperty(ParticleColor property, boolean tintDisabled) {
        super();
        this.particleColor = property;
        this.tintDisabled = tintDisabled;
        this.displayColor = particleColor;
    }

    public ColorProperty() {
        this(ParticleColor.defaultParticleColor(), true);
    }

    public ParticleColor color() {
        return tintDisabled ? ParticleColor.WHITE : particleColor;
    }

    public boolean isTintDisabled() {
        return tintDisabled;
    }

    private ParticleColor displayColor;

    @Override
    public ParticleConfigWidgetProvider buildWidgets(int x, int y, int width, int height) {
        ColorProperty property = this;
        return new ParticleConfigWidgetProvider(x, y, width, height) {
            HueSlider hueSlider;
            SatLumSlider saturation;
            SatLumSlider lightness;
            SelectedParticleButton rainbowButton;
            SelectedParticleButton noneButton;
            ColorPresetButton gradient1;
            ColorPresetButton gradient2;
            ColorPresetButton gradient3;
            List<SelectedParticleButton> selectableButtons = new ArrayList<>();
            NoShadowTextField textField;
            boolean gradientMode;
            HorizontalSlider gradientSlider;
            FramedImageButton solidButton;
            FramedImageButton gradientButton;

            @Override
            public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
                DocClientUtils.drawHeader(getName(), graphics, x, y, width, mouseX, mouseY, partialTicks);

                int xOffset = x + 7;
                int yOffset = y + 18;

                DocClientUtils.blit(graphics, DocAssets.SPELL_STYLE_BUTTON, xOffset, yOffset, 70, 14);
                int hueOffset = 35;
                DocClientUtils.drawParagraph(Component.translatable("ars_nouveau.hue"), graphics, x + 8, y + hueOffset, width, mouseX, mouseY, partialTicks);
                DocClientUtils.drawParagraph(Component.translatable("ars_nouveau.sat"), graphics, x + 8, y + hueOffset + 20, width, mouseX, mouseY, partialTicks);
                DocClientUtils.drawParagraph(Component.translatable("ars_nouveau.lightness"), graphics, x + 8, y + hueOffset + 40, width, mouseX, mouseY, partialTicks);
            }

            @Override
            public void renderBg(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
                super.renderBg(graphics, mouseX, mouseY, partialTicks);

                Color color;
                if (displayColor instanceof RainbowParticleColor) {
                    color = new Color(displayColor.transition(ClientInfo.ticksInGame * 20).getColor(), false);
                } else {
                    color = new Color(displayColor.getColor(), false);
                }

                int xOffset = 160;
                int yOffset = 35;
                int width = 70;
                int height = 14;
                graphics.fill(xOffset + 2, yOffset + 3, xOffset - 2 + width, yOffset - 3 + height, color.getRGB());
                graphics.fill(xOffset + 3, yOffset + 2, xOffset - 3 + width, yOffset - 2 + height, color.getRGB());

                if (gradientMode) {
                    DocClientUtils.blit(graphics, DocAssets.SPELLSTYLE_GRADIENT_MENU, xOffset, 114);

                    if (particleColor instanceof GradientParticleColor gradient) {
                        int totalSlices = 52;
                        ParticleColor[] frames = gradient.frames();
                        for (int i = 0; i < totalSlices; i++) {
                            ParticleColor frame = frames[i * (frames.length - 1) / (totalSlices - 1)];
                            Color gradientColor = new Color(frame.getColor(), false);
                            if (i == 0 || i == totalSlices - 1) {
                                graphics.fill(xOffset + 6 + i, yOffset + 115, xOffset + 7 + i, yOffset + 123, gradientColor.getRGB());
                            } else {
                                graphics.fill(xOffset + 6 + i, yOffset + 114, xOffset + 7 + i, yOffset + 124, gradientColor.getRGB());
                            }
                        }
                    }
                }

            }

            @Override
            public void addWidgets(List<AbstractWidget> widgets) {
                int hueOffset = 45;
                int xOffset = x + 7;
                hueSlider = new HueSlider(xOffset, y + hueOffset, false, () -> HSLColor.hsl(hueSlider.getValueInt(), saturation.getValue(), lightness.getValue()), (val) -> {
                    applyColor(HSLColor.hsl(hueSlider.getValueInt(), saturation.getValue(), lightness.getValue()).toColor().toParticle());
                });
                saturation = new SatLumSlider(xOffset, y + hueOffset + 20, false, false, () -> HSLColor.hsl(hueSlider.getValueInt(), saturation.getValue(), lightness.getValue()), (val) -> {
                    applyColor(HSLColor.hsl(hueSlider.getValueInt(), saturation.getValue(), lightness.getValue()).toColor().toParticle());
                });
                lightness = new SatLumSlider(xOffset, y + hueOffset + 40, false, true, () -> HSLColor.hsl(hueSlider.getValueInt(), saturation.getValue(), lightness.getValue()), (val) -> {
                    applyColor(HSLColor.hsl(hueSlider.getValueInt(), saturation.getValue(), lightness.getValue()).toColor().toParticle());
                });

                textField = new NoShadowTextField(Minecraft.getInstance().font, xOffset, y + 15, 100, 20, Component.empty());
                setSlidersFromColor(particleColor);
                int numPerRow = 4;
                int perXOffset = 13;
                int perYOffset = 13;
                int yOffset = y + 97;
                for (int i = 0; i < ParticleColor.PRESET_COLORS.size(); i++) {
                    ParticleColor color = ParticleColor.PRESET_COLORS.get(i);
                    var button = new ColorPresetButton(xOffset + (i % numPerRow) * perXOffset, yOffset + (i / numPerRow) * perYOffset, color, (b) -> {
                        setSlidersFromColor(color);
                        applyColor(color);
                    });
                    selectableButtons.add(button);
                    widgets.add(button);
                }
                rainbowButton = new ColorPresetButton(xOffset + 4 * perXOffset, yOffset + 2 * perYOffset, new RainbowParticleColor(), (button) -> {
                    particleColor = new RainbowParticleColor();
                    displayColor = particleColor;
                    tintDisabled = false;
                    propertyHolder.set(getType(), property);
                    select(rainbowButton);
                });
                noneButton = new ColorPresetButton(xOffset + 4 * perXOffset, yOffset + 3 * perYOffset, ParticleColor.NONE, (button) -> {
                    tintDisabled = true;
                    particleColor = ParticleColor.NONE;
                    displayColor = particleColor;
                    propertyHolder.set(getType(), property);
                    select(noneButton);
                });

                for (int i = 0; i < 12; i++) {
                    ParticleColor color = DocPlayerData.favoriteColors.size() > i ? DocPlayerData.favoriteColors.get(i) : null;
                    var button = new FavoritedColorButton(xOffset + 69 + (i % 3) * perXOffset, yOffset + (i / 3) * perYOffset, i, color, (b) -> {
                        if (b instanceof FavoritedColorButton favoritedColorButton) {
                            if (favoritedColorButton.particleColor != null) {
                                if (favoritedColorButton.particleColor instanceof GradientParticleColor gradientParticleColor) {
                                    gradientMode = true;
                                    particleColor = gradientParticleColor;
                                    displayColor = particleColor;
                                    applyColor(particleColor);
                                    setSlidersFromColor(gradientParticleColor.color1);
                                    onGradientPressed(gradient1);
                                    propertyHolder.set(getType(), property);
                                    updateModeButtons();
                                } else {
                                    setSlidersFromColor(favoritedColorButton.particleColor);
                                    applyColor(favoritedColorButton.particleColor);
                                }
                            } else {
                                DocPlayerData.favoriteColors.set(favoritedColorButton.index, particleColor);
                                favoritedColorButton.particleColor = particleColor;
                            }
                        }
                    });
                    widgets.add(button);
                }
                rainbowButton.withTooltip(Component.translatable("ars_nouveau.color_rainbow"));
                noneButton.withTooltip(Component.translatable("ars_nouveau.color_none"));
                selectableButtons.add(noneButton);
                selectableButtons.add(rainbowButton);
                textField.setValue(displayColor.toHex());
                textField.textColor = displayColor.getOppositeColor().getColor();
                textField.setResponder((val) -> {
                    if (val.length() == 7) {
                        ParticleColor color = ParticleColor.fromHex(val);
                        setSlidersFromColor(color);
                        applyColor(color);
                    }
                });
                textField.setMaxLength(7);
                textField.setFilter((s) -> {
                    if (!s.startsWith("#")) {
                        return false;
                    }
                    if (s.length() > 7) {
                        return false;
                    }
                    if (s.length() < 7) {
                        return true;
                    }
                    try {
                        ParticleColor.fromHex(s);
                        return true;
                    } catch (Exception e) {
                        return false;
                    }
                });

                solidButton = new FramedImageButton(x + 78, y + 18, DocAssets.SPELLSTYLE_SOLID_MODE, 14, 14, (b) -> {
                    gradientMode = false;
                    if (particleColor instanceof GradientParticleColor gradientParticleColor) {
                        particleColor = gradientParticleColor.color1;
                        applyColor(particleColor);
                        setSlidersFromColor(particleColor);
                        propertyHolder.set(getType(), property);
                    }
                    updateModeButtons();
                });
                solidButton.withTooltip(Component.translatable("ars_nouveau.solid_mode"));
                widgets.add(solidButton);

                gradientButton = new FramedImageButton(x + 93, y + 18, DocAssets.SPELLSTYLE_GRADIENT_MODE, 14, 14, (b) -> {
                    if (gradientMode) {
                        return;
                    }
                    gradientMode = true;
                    tintDisabled = false;
                    if (particleColor.getType() != ParticleColorRegistry.CONSTANT_TYPE.get()) {
                        particleColor = ParticleColor.WHITE;
                    }
                    gradient1.particleColor = particleColor == ParticleColor.NONE ? ParticleColor.WHITE : particleColor;
                    particleColor = new GradientParticleColor(gradient1.particleColor, gradient2.particleColor == ParticleColor.NONE ? null : gradient2.particleColor, gradient3.particleColor, gradientSlider.getValueInt());
                    displayColor = particleColor;
                    propertyHolder.set(getType(), property);
                    onGradientPressed(gradient1);
                    updateModeButtons();
                });
                gradientButton.withTooltip(Component.translatable("ars_nouveau.gradient_mode"));
                widgets.add(gradientButton);
                widgets.add(rainbowButton);
                widgets.add(textField);
                widgets.add(hueSlider);
                widgets.add(saturation);
                widgets.add(lightness);
                widgets.add(noneButton);
                gradientMode = particleColor instanceof GradientParticleColor;
                gradient1 = new ColorPresetButton(x + 11, y + 101, ParticleColor.BLUE, (b) -> onGradientPressed(gradient1));
                gradient2 = new ColorPresetButton(x + 33, y + 101, ParticleColor.NONE, (b) -> onGradientPressed(gradient2)) {
                    @Override
                    public boolean mouseReleased(double mouseX, double mouseY, int button) {
                        if (button == 1) {
                            this.particleColor = ParticleColor.NONE;
                            setGradientColor();
                            return true;
                        }
                        return super.mouseReleased(mouseX, mouseY, button);
                    }
                };
                gradient2.withTooltip(Component.translatable("ars_nouveau.gradient_color_2"));
                gradient3 = new ColorPresetButton(x + 55, y + 101, ParticleColor.RED, (b) -> onGradientPressed(gradient3));
                gradientSlider = new HorizontalSlider(x + 20, y + 118, DocAssets.SPELLSTYLE_SLIDER_BAR_GRADIENT, DocAssets.SPELLSTYLE_SLIDER, Component.empty(), Component.empty(), 5, 200, 40, 5, 1, false, (value) -> {
                    if (particleColor instanceof GradientParticleColor gradientParticleColor) {
                        setGradientColor();
                    }
                });
                if (particleColor instanceof GradientParticleColor gradientParticleColor) {
                    gradient1.particleColor = gradientParticleColor.color1;
                    gradient2.particleColor = gradientParticleColor.color2;
                    gradient3.particleColor = gradientParticleColor.color3;
                    gradientSlider.setValue(gradientParticleColor.transitionTime());
                }

                if (gradientMode && !gradient1.selected && !gradient2.selected && !gradient3.selected) {
                    onGradientPressed(gradient1);
                }

                widgets.add(gradient1);
                widgets.add(gradient2);
                widgets.add(gradient3);
                widgets.add(gradientSlider);
                updateSelectedColor();
                updateModeButtons();
            }

            public void onGradientPressed(ColorPresetButton gradientButton) {
                this.gradient1.selected = gradientButton == gradient1;
                this.gradient2.selected = gradientButton == gradient2;
                this.gradient3.selected = gradientButton == gradient3;
                setDisplayColor(gradientButton.particleColor);
                setSlidersFromColor(gradientButton.particleColor);
            }

            public void setDisplayColor(ParticleColor color) {
                displayColor = color == null ? ParticleColor.NONE : color;
                textField.setTextColor(displayColor.getOppositeColor().getColor());
                if (!textField.value.equals(displayColor.toHex())) {
                    textField.value = displayColor.toHex();
                }
            }

            public void updateModeButtons() {
                for (var b : selectableButtons) {
                    b.visible = !gradientMode;
                }
                gradient1.visible = gradientMode;
                gradient2.visible = gradientMode;
                gradient3.visible = gradientMode;
                gradientSlider.visible = gradientMode;
                solidButton.selected = !gradientMode;
                gradientButton.selected = gradientMode;
            }

            public void applyColor(ParticleColor color) {
                tintDisabled = false;
                if (!gradientMode) {
                    particleColor = color;
                    displayColor = color;
                    propertyHolder.set(getType(), property);
                    updateSelectedColor();
                    setDisplayColor(color);
                } else {
                    if (color.getType() == ParticleColorRegistry.CONSTANT_TYPE.get()) {
                        if (gradient1.selected) {
                            gradient1.particleColor = color;
                        } else if (gradient2.selected) {
                            gradient2.particleColor = color;
                        } else if (gradient3.selected) {
                            gradient3.particleColor = color;
                        }
                        setDisplayColor(color);
                    } else if (color instanceof GradientParticleColor gradientParticleColor) {
                        gradient1.particleColor = gradientParticleColor.color1;
                        gradient2.particleColor = gradientParticleColor.color2;
                        gradient3.particleColor = gradientParticleColor.color3;
                        gradientSlider.setValue(gradientParticleColor.transitionTime());
                    }
                    setGradientColor();
                }
            }

            public void setGradientColor() {
                ParticleColor gradient = new GradientParticleColor(gradient1.particleColor, gradient2.particleColor, gradient3.particleColor, (int) gradientSlider.getValue());
                particleColor = gradient;
                propertyHolder.set(getType(), property);
            }

            public void select(SelectedParticleButton active) {
                for (SelectedParticleButton button : selectableButtons) {
                    button.selected = button == active;
                }
            }

            public void updateSelectedColor() {
                SelectedParticleButton match = null;
                if (tintDisabled) {
                    match = noneButton;
                } else if (particleColor instanceof RainbowParticleColor) {
                    match = rainbowButton;
                } else {
                    String hex = particleColor.toHex();
                    for (SelectedParticleButton button : selectableButtons) {
                        if (button instanceof ColorPresetButton presetButton && hex.equals(presetButton.particleColor.toHex())) {
                            match = button;
                            break;
                        }
                    }
                }
                select(match);
            }

            public void setSlidersFromColor(ParticleColor preset) {
                if (preset == null) {
                    return;
                }
                HSLColor color = HSLColor.rgb(preset.getRedInt(), preset.getGreenInt(), preset.getBlueInt());
                hueSlider.setValueNoUpdate(color.getHue());
                saturation.setValueNoUpdate(color.getSaturation());
                lightness.setValueNoUpdate(color.getLightness());
            }

            @Override
            public void renderIcon(GuiGraphics graphics, int x, int y, int mouseX, int mouseY, float partialTicks) {
                if (tintDisabled) {
                    DocClientUtils.blit(graphics, DocAssets.STYLE_ICON_NONE, x, y);
                    return;
                }
                Color color = new Color(particleColor.transition(ClientInfo.ticksInGame * 20).getColor(), false);
                graphics.fill(x + 3, y + 2, x + 11, y + 3, color.getRGB());
                graphics.fill(x + 2, y + 3, x + 12, y + 11, color.getRGB());
                graphics.fill(x + 3, y + 11, x + 11, y + 12, color.getRGB());
            }

            @Override
            public Component getButtonTitle() {
                return getName();
            }
        };
    }

    @Override
    public IPropertyType<ColorProperty> getType() {
        return ParticlePropertyRegistry.COLOR_PROPERTY.get();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ColorProperty property = (ColorProperty) o;
        return Objects.equals(particleColor, property.particleColor) && tintDisabled == property.tintDisabled;
    }

    @Override
    public int hashCode() {
        return Objects.hash(particleColor, tintDisabled);
    }
}
