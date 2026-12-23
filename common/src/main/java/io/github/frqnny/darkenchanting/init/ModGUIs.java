package io.github.frqnny.darkenchanting.init;

import dev.architectury.registry.menu.MenuRegistry;
import dev.architectury.registry.registries.Registrar;
import io.github.frqnny.darkenchanting.DarkEnchanting;
import io.github.frqnny.darkenchanting.screen.DarkEnchanterMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;

public class ModGUIs {
    public static final MenuType<DarkEnchanterMenu> DARK_ENCHANTER = MenuRegistry.ofExtended(
            DarkEnchanterMenu::new, BlockPos.STREAM_CODEC
    );


    public static void init() {
        Registrar<MenuType<?>> screenHandlers = DarkEnchanting.MANAGER.get().get(Registries.MENU);
        screenHandlers.register(DarkEnchanting.id("dark_enchanter"), () -> DARK_ENCHANTER);
    }
}
