package io.github.frqnny.darkenchanting.blockentity.inventory;

import io.github.frqnny.darkenchanting.screen.DarkEnchanterMenu;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

public class DarkEnchanterInventory extends SimpleContainer {
    private final DarkEnchanterMenu menu;

    public DarkEnchanterInventory(DarkEnchanterMenu menu) {
        super(1);
        this.menu = menu;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        menu.slotsChanged(this);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return stack.isEnchantable() || stack.isEnchanted();
    }
}
