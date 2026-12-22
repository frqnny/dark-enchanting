package io.github.frqnny.darkenchanting.client.screen.widget;

import io.github.frqnny.darkenchanting.util.TagUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.InputType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.function.IntConsumer;

/*
 * Based on SliderWidget, this enchant slider instead focuses on:
 *  1. Integer-based slider system rather than an internal double
 *  2. Built in min/max values
 *  3. Hardcoded interoperability with Enchantments to insert more logic here
 */
public class EnchantSliderWidget extends AbstractWidget {
    private static final Identifier TEXTURE = Identifier.parse("widget/slider");
    private static final Identifier HIGHLIGHTED_TEXTURE = Identifier.parse("widget/slider_highlighted");
    private static final Identifier HANDLE_TEXTURE = Identifier.parse("widget/slider_handle");
    private static final Identifier HANDLE_HIGHLIGHTED_TEXTURE = Identifier.parse("widget/slider_handle_highlighted");
    private static final int MIN_ENCHANT_VALUE = 0;
    private final Holder<Enchantment> enchantment;
    private final int max;
    protected int level;
    private boolean sliderFocused;
    private IntConsumer callback = null;
    private boolean activated = true;

    public EnchantSliderWidget(Holder<Enchantment> enchantment, int level, int max) {
        super(0, 0, 120, 18, getLabel(enchantment, level, true));
        this.enchantment = enchantment;
        this.level = level;
        this.max = max;
    }

    public static Component getLabel(Holder<Enchantment> enchantment, int level, boolean activated) {
        MutableComponent mutableText = MutableComponent.create(enchantment.value().description().getContents());
        var world = Minecraft.getInstance().level;
        if (activated) {
            if (TagUtils.isEnchantmentCurse(world, enchantment.value())) {
                mutableText.withStyle(ChatFormatting.RED);
            } else if (TagUtils.isEnchantmentTreasure(world, enchantment.value())) {
                mutableText.withStyle(ChatFormatting.BLUE);
            } else {
                mutableText.withStyle(ChatFormatting.WHITE);
            }
        } else {
            mutableText.withStyle(ChatFormatting.DARK_GRAY);
        }

        if (level > 0) {
            mutableText.append(" ").append(Component.translatable("enchantment.level." + level));
        }

        return mutableText;
    }

    public boolean isActivated() {
        return this.activated;
    }

    public void setActivated(boolean activated) {
        this.activated = activated;
        if (!activated) {
            this.setValue(0);
        }
        updateMessage();

    }

    public Enchantment getEnchantment() {
        return this.enchantment.value();
    }

    private Identifier getTexture() {
        if (this.isFocused() && !this.sliderFocused) {
            return HIGHLIGHTED_TEXTURE;
        }
        return TEXTURE;
    }

    private Identifier getHandleTexture() {
        if (this.isHovered || this.sliderFocused) {
            return HANDLE_HIGHLIGHTED_TEXTURE;
        }
        return HANDLE_TEXTURE;
    }

    @Override
    protected MutableComponent createNarrationMessage() {
        return Component.translatable("gui.narrate.slider", this.getMessage());
    }

    @Override
    public void updateWidgetNarration(NarrationElementOutput builder) {
        builder.add(NarratedElementType.TITLE, this.createNarrationMessage());
        if (this.active) {
            if (this.isFocused()) {
                builder.add(NarratedElementType.USAGE, Component.translatable("narration.slider.usage.focused"));
            } else {
                builder.add(NarratedElementType.USAGE, Component.translatable("narration.slider.usage.hovered"));
            }
        }
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        context.blitSprite(RenderPipelines.GUI_TEXTURED, this.getTexture(), this.getX(), this.getY(), this.getWidth(), this.getHeight());
        if (activated) {
            double ratio = (double) this.level / this.max;
            int xOffset = (int) Math.round(ratio * (this.getWidth() - 8));
            context.blitSprite(RenderPipelines.GUI_TEXTURED, this.getHandleTexture(), this.getX() + xOffset, this.getY(), 8, this.getHeight());
        }
        extractScrollingStringOverContents(context.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE), getMessage(), 8);

    }


    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        this.setValueFromMouse(event.x());
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        if (!focused) {
            this.sliderFocused = false;
            return;
        }
        InputType guiNavigationType = Minecraft.getInstance().getLastInputType();
        if (guiNavigationType == InputType.MOUSE || guiNavigationType == InputType.KEYBOARD_TAB) {
            this.sliderFocused = true;
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isSelection()) {
            this.sliderFocused = !this.sliderFocused;
            return true;
        }
        if (this.sliderFocused) {
            int change = event.isLeft() ? -1 : event.isRight() ? 1 : 0;
            this.setValue(this.level + change);
            return true;
        }
        return false;
    }

    private void setValueFromMouse(double mouseX) {
        double relativeX = mouseX - this.getX();
        double ratio = relativeX / width;
        int value = (int) Math.round(ratio * max);
        this.setValue(value);
    }

    private void setValue(int value) {
        if (isActivated()) {
            int d = this.level;
            this.level = Mth.clamp(value, MIN_ENCHANT_VALUE, max);
            if (d != this.level) {
                this.applyValue();
            }
            this.updateMessage();
        } else {
            this.level = 0;
        }
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double deltaX, double deltaY) {
        this.setValueFromMouse(event.x());
        super.onDrag(event, deltaX, deltaY);
    }

    @Override
    public void playDownSound(SoundManager soundManager) {
    }

    @Override
    public void onRelease(MouseButtonEvent event) {
        super.playDownSound(Minecraft.getInstance().getSoundManager());
    }

    protected void updateMessage() {
        this.setMessage(getLabel(this.enchantment, level, activated));
    }

    protected void applyValue() {
        if (this.callback != null) {
            callback.accept(this.level);
        }
    }

    public void setCallback(IntConsumer callback) {
        this.callback = callback;
    }
}
