package io.github.frqnny.darkenchanting.screen;

import io.github.frqnny.darkenchanting.blockentity.inventory.DarkEnchanterInventory;
import io.github.frqnny.darkenchanting.init.ModBlocks;
import io.github.frqnny.darkenchanting.init.ModGUIs;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class DarkEnchanterScreenHandler extends AbstractContainerMenu {
    public final DarkEnchanterInventory inv = new DarkEnchanterInventory(this);
    protected final Inventory playerInventory;
    private final ContainerLevelAccess context;
    private boolean stackUpdate = false;

    public DarkEnchanterScreenHandler(int syncId, Inventory playerInventory, ContainerLevelAccess context) {
        super(ModGUIs.DARK_ENCHANTER, syncId);
        this.context = context;
        this.playerInventory = playerInventory;

        //enchantment slot
        this.addSlot(new Slot(this.inv, 0, 17, 47) {
            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });

        //player inventory
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 9; x++) {
                int index = x + y * 9 + 9;
                int xOffset = x * 18;
                int yOffset = y * 18;
                this.addSlot(new Slot(playerInventory, index, 8 + xOffset, 184 + yOffset));
            }
        }
        //hotbar
        for (int x = 0; x < 9; x++) {
            int xOffset = x * 18;
            this.addSlot(new Slot(playerInventory, x, 8 + xOffset, 242));
        }
    }


    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot.hasItem()) {
            ItemStack itemStack2 = slot.getItem();
            itemStack = itemStack2.copy();
            if (slotIndex == 0) {
                if (!this.moveItemStackTo(itemStack2, 1, 37, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (this.slots.getFirst().hasItem() || !this.slots.getFirst().mayPlace(itemStack2)) {
                    return ItemStack.EMPTY;
                }

                ItemStack itemStack3 = itemStack2.copyWithCount(1);
                itemStack2.shrink(1);
                this.slots.getFirst().setByPlayer(itemStack3);
            }

            if (itemStack2.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (itemStack2.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, itemStack2);
        }

        return itemStack;
    }

    @Override
    public boolean stillValid(Player player) {
        return AbstractContainerMenu.stillValid(this.context, player, ModBlocks.DARK_ENCHANTER.get());
    }

    public BlockPos getPos() {
        var position = context.evaluate((world, pos) -> pos);
        return position.orElse(BlockPos.ZERO);
    }


    public void onStackUpdate() {
        this.stackUpdate = true;
    }


    public ItemStack getEnchantStack() {
        return this.inv.getEnchantStack();
    }

    public boolean hasStackUpdate() {
        return this.stackUpdate;
    }

    public void handleStackUpdate() {
        this.stackUpdate = false;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.context.execute((world, pos) -> this.clearContainer(player, this.inv));
    }
}
