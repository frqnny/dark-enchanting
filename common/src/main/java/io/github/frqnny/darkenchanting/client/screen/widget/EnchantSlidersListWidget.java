package io.github.frqnny.darkenchanting.client.screen.widget;

import io.github.frqnny.darkenchanting.client.screen.DarkEnchanterScreen;
import io.github.frqnny.darkenchanting.util.EnchantingUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.List;

public class EnchantSlidersListWidget extends ContainerObjectSelectionList<EnchantSlidersListWidget.WidgetEntry> {
    private final DarkEnchanterScreen screen;

    public EnchantSlidersListWidget(DarkEnchanterScreen darkEnchanterScreen, int x, int y, int width, int height) {
        super(darkEnchanterScreen.getClient(), width, height, 0, 20);
        this.screen = darkEnchanterScreen;
        this.setX(x);
        this.setY(y);
    }

    @Override
    public int getRowWidth() {
        return this.getWidth();
    }

    @Override
    protected int scrollBarX() {
        return super.scrollBarX() - 16;
    }

    public void populateSliders() {
        this.clearEntries();
        ItemStack stack = screen.getMenu().inv.getEnchantStack();
        if (stack.isEmpty()) {
            return;
        }

        var enchantmentRegistry = screen.getClient().level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        for (Enchantment enchantment : enchantmentRegistry) {
            var registryEntry = enchantmentRegistry.wrapAsHolder(enchantment);
            if (EnchantingUtils.canEdit(screen.getClient().level, stack, enchantment)) {
                EnchantSliderWidget slider = new EnchantSliderWidget(registryEntry,
                        screen.enchantmentsToApply.getInt(registryEntry), enchantment.getMaxLevel());
                slider.setCallback(level -> screen.onSliderValueChange(registryEntry, level));
                WidgetEntry entry = WidgetEntry.create(slider);
                this.addEntry(entry);
            }
        }

        checkIncompabilities();
    }

    public void checkIncompabilities() {
        var registry = this.minecraft.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);

        for (WidgetEntry entry : this.children()) {
            Enchantment enchantment = entry.getEnchantment();
            Holder<Enchantment> enchantmentRegistryEntry = registry.wrapAsHolder(enchantment);

            entry.slider.setActivated(EnchantingUtils.compatible(enchantmentRegistryEntry, screen.enchantmentsToApply));
        }
    }

    @Override
    protected void extractListSeparators(GuiGraphicsExtractor context) {

    }

    @Override
    protected void extractListBackground(GuiGraphicsExtractor context) {

    }

    protected static class WidgetEntry extends ContainerObjectSelectionList.Entry<WidgetEntry> {
        private final EnchantSliderWidget slider;
        private final List<EnchantSliderWidget> cachedChildrenList;

        private WidgetEntry(EnchantSliderWidget slider) {
            this.slider = slider;
            cachedChildrenList = List.of(slider);
        }

        public static WidgetEntry create(EnchantSliderWidget widget) {
            return new WidgetEntry(widget);
        }

        @Override
        public void extractContent(GuiGraphicsExtractor context, int mouseX, int mouseY, boolean hovered, float tickDelta) {
            slider.setPosition(getContentX(), getContentY());
            slider.extractRenderState(context, mouseX, mouseY, tickDelta);
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return this.cachedChildrenList;
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return this.cachedChildrenList;
        }

        public Enchantment getEnchantment() {
            return slider.getEnchantment();
        }
    }
}
