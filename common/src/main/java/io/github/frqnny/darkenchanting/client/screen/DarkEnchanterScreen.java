package io.github.frqnny.darkenchanting.client.screen;

import com.google.common.collect.ImmutableList;
import dev.architectury.networking.NetworkManager;
import io.github.frqnny.darkenchanting.DarkEnchanting;
import io.github.frqnny.darkenchanting.client.screen.widget.EnchantSlidersListWidget;
import io.github.frqnny.darkenchanting.network.EnchantPacket;
import io.github.frqnny.darkenchanting.network.RepairPacket;
import io.github.frqnny.darkenchanting.screen.DarkEnchanterScreenHandler;
import io.github.frqnny.darkenchanting.util.BookcaseUtils;
import io.github.frqnny.darkenchanting.util.CostUtils;
import io.github.frqnny.darkenchanting.util.EnchantingUtils;
import io.github.frqnny.darkenchanting.util.PlayerUtils;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.List;

public class DarkEnchanterScreen extends AbstractContainerScreen<DarkEnchanterScreenHandler> {
    public static final Identifier BACKGROUND = DarkEnchanting.id("textures/gui/dark_enchanter.png");
    public final Object2IntMap<Holder<Enchantment>> enchantmentsToApply = new Object2IntOpenHashMap<>();
    public final Object2IntMap<Holder<Enchantment>> enchantmentsOnStack = new Object2IntOpenHashMap<>();
    private final BlockPos pos;
    public int enchantCost = 0;
    public int repairCost = 0;
    public int bookshelfDiscount = 0;
    private String bookcaseStats = "";
    private List<Component> tooltip;
    private int tooltipExperience;
    private Button enchantButton;
    private Button repairButton;
    private EnchantSlidersListWidget enchantSliders;

    public DarkEnchanterScreen(DarkEnchanterScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title, DEFAULT_IMAGE_WIDTH, DEFAULT_IMAGE_HEIGHT + 100);
        this.titleLabelX -= 9;
        this.inventoryLabelY = this.imageHeight - 94;
        this.pos = handler.getPos();
    }

    @Override
    protected void init() {
        super.init();
        this.enchantButton = this.addRenderableWidget(
                Button.builder(Component.literal("E"), button -> this.enchant())
                        .bounds(this.leftPos + 15, this.topPos + 85, 20, 20)
                        .build()
        );
        enchantButton.active = false;
        this.repairButton = this.addRenderableWidget(
                Button.builder(Component.literal("R"), button -> this.repair())
                        .bounds(this.leftPos + 15, this.topPos + 110, 20, 20)
                        .build()
        );
        repairButton.active = false;
        this.enchantSliders = this.addRenderableWidget(
                new EnchantSlidersListWidget(
                        this,
                        this.leftPos + 45,
                        this.topPos + 25,
                        130,
                        135
                )
        );
    }

    public void onStackUpdate(ItemStack stack) {
        enchantmentsToApply.clear();
        enchantmentsOnStack.clear();

        if (!stack.isEmpty()) {
            var enchantmentMap = EnchantingUtils.getEnchantmentMap(stack);
            enchantmentsToApply.putAll(enchantmentMap);
            enchantmentsOnStack.putAll(enchantmentMap);
        }

        var stats = BookcaseUtils.inspect(getClient().level, pos);
        recalculateEnchantmentCost(stats);
        recalculateRepairCost(stats.discount());

        enchantSliders.populateSliders();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractBackground(context, mouseX, mouseY, delta);
        context.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, leftPos - 9, topPos, 0, 0, this.imageWidth + 40, this.imageHeight, 304, 304);
        context.setComponentTooltipForNextFrame(getClient().font, this.getTooltip(), leftPos - 120, topPos + 43);
    }

    public void recalculateEnchantmentCost() {
        recalculateEnchantmentCost(BookcaseUtils.inspect(getClient().level, pos));
    }

    private void recalculateEnchantmentCost(BookcaseUtils.Stats stats) {
        LocalPlayer player = getClient().player;
        int totalExperience = PlayerUtils.syncAndGetTotalExperience(player);
        int baseCost = CostUtils.getExperienceCost(getClient().level, enchantmentsToApply, enchantmentsOnStack);
        double discount = stats.discount();
        enchantCost = BookcaseUtils.applyDiscount(baseCost, discount);
        bookshelfDiscount = (int) (discount * 100);
        int stars = (stats.innerRing() ? 1 : 0) + (stats.outerRing() ? 1 : 0) + (stats.conduits() ? 1 : 0);
        bookcaseStats = "☆".repeat(stars);
        tooltip = null;
        enchantButton.active = hasEnchantmentChanges() && (totalExperience >= enchantCost || player.isCreative());
    }

    private boolean hasEnchantmentChanges() {
        for (var entry : enchantmentsToApply.object2IntEntrySet()) {
            var key = entry.getKey();
            int level = entry.getIntValue();
            if (level == 0 ? enchantmentsOnStack.containsKey(key) : enchantmentsOnStack.getInt(key) != level) {
                return true;
            }
        }
        return false;
    }

    public void recalculateRepairCost() {
        recalculateRepairCost(BookcaseUtils.getDiscount(getClient().level, pos));
    }

    private void recalculateRepairCost(double discount) {
        LocalPlayer player = getClient().player;
        int totalExperience = PlayerUtils.syncAndGetTotalExperience(player);
        ItemStack stack = getMenu().inv.getEnchantStack();
        repairCost = BookcaseUtils.applyDiscount(CostUtils.getRepairCost(stack), discount);
        tooltip = null;
        repairButton.active = stack.isDamaged() && (totalExperience >= repairCost || player.isCreative());
    }

    public void onSliderValueChange(Holder<Enchantment> enchantment, int level) {
        enchantmentsToApply.put(enchantment, level);
        recalculateEnchantmentCost();
        this.enchantSliders.checkIncompabilities();
    }

    public void enchant() {
        NetworkManager.sendToServer(new EnchantPacket(menu.containerId, menu.getStateId(), pos, enchantmentsToApply));
    }

    public void repair() {
        NetworkManager.sendToServer(new RepairPacket(menu.containerId, menu.getStateId(), pos));
    }

    public List<Component> getTooltip() {
        int experience = PlayerUtils.getTotalExperience(getClient().player);
        if (tooltip != null && tooltipExperience == experience) return tooltip;

        tooltipExperience = experience;
        String costLine = enchantCost >= 0 ? "Pay: " + enchantCost + " XP" : "Receive: " + -enchantCost + " XP";
        var emptyLine = Component.literal("");

        tooltip = ImmutableList.of(
                Component.literal("Enchant Cost:").withStyle(ChatFormatting.DARK_GREEN),
                Component.literal(costLine),
                emptyLine,
                emptyLine,
                Component.literal("Repair Cost:").withStyle(ChatFormatting.BLUE),
                Component.literal("Pay: " + repairCost + " XP"),
                emptyLine,
                emptyLine,
                Component.literal("Shrine Discount:").withStyle(ChatFormatting.DARK_PURPLE),
                Component.literal(bookcaseStats + " " + bookshelfDiscount + " %"),
                emptyLine,
                emptyLine,
                Component.literal("You have: " + experience + " XP").withStyle(ChatFormatting.GOLD),
                emptyLine,
                emptyLine);
        return tooltip;
    }

    public Minecraft getClient() {
        return Minecraft.getInstance();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        var screenHandler = getMenu();
        if (screenHandler.hasStackUpdate()) {
            screenHandler.handleStackUpdate();
            this.onStackUpdate(screenHandler.inv.getEnchantStack());
        }
    }

    //fix dragging issues not implemented by vanilla
    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        if (this.getFocused() != null && this.isDragging()) {
            if (this.getFocused() instanceof EnchantSlidersListWidget listWidget) {
                listWidget.mouseDragged(event, deltaX, deltaY);
            }
        }

        return super.mouseDragged(event, deltaX, deltaY);
    }
}

