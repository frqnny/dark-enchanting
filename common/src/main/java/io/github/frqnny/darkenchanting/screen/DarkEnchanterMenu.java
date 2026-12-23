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

public class DarkEnchanterMenu extends AbstractContainerMenu {
    private final DarkEnchanterInventory input = new DarkEnchanterInventory(this);
    private final ContainerLevelAccess access;
    private final BlockPos pos;

    // The client needs the shrine position for previews. Only the server returns items on close.
    public DarkEnchanterMenu(int syncId, Inventory playerInventory, BlockPos pos) {
        this(syncId, playerInventory, pos, ContainerLevelAccess.NULL);
    }

    public DarkEnchanterMenu(int syncId, Inventory playerInventory, BlockPos pos, ContainerLevelAccess access) {
        super(ModGUIs.DARK_ENCHANTER, syncId);
        this.pos = pos;
        this.access = access;
        addSlot(new Slot(input, 0, 17, 47, Slot.Section.INPUT) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return input.canPlaceItem(0, stack);
            }
        });
        addStandardInventorySlots(playerInventory, 8, 184);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        Slot source = getSlot(slotIndex);
        if (!source.hasItem()) return ItemStack.EMPTY;

        ItemStack stack = source.getItem();
        ItemStack original = stack.copy();
        if (slotIndex == 0) {
            if (!moveItemStackTo(stack, 1, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            Slot target = getSlot(0);
            if (target.hasItem() || !target.mayPlace(stack)) return ItemStack.EMPTY;
            target.setByPlayer(stack.split(1));
        }

        if (stack.isEmpty()) {
            source.setByPlayer(ItemStack.EMPTY);
        } else {
            source.setChanged();
        }
        source.onTake(player, stack);
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.DARK_ENCHANTER.get());
    }

    public BlockPos getPos() {
        return pos;
    }

    public ItemStack getEnchantStack() {
        return input.getItem(0);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((_, _) -> clearContainer(player, input));
    }
}
