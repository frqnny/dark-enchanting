package io.github.frqnny.darkenchanting.init;

import dev.architectury.registry.menu.MenuRegistry;
import dev.architectury.registry.registries.Registrar;
import io.github.frqnny.darkenchanting.DarkEnchanting;
import io.github.frqnny.darkenchanting.screen.DarkEnchanterScreenHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;

public class ModGUIs {
    public static final MenuType<DarkEnchanterScreenHandler> DARK_ENCHANTER = MenuRegistry.ofExtended(
            (id, playerInv, pos) -> new DarkEnchanterScreenHandler(id, playerInv, ContainerLevelAccess.create(playerInv.player.level(), pos)), BlockPos.STREAM_CODEC
    );


    public static void init() {
        Registrar<MenuType<?>> screenHandlers = DarkEnchanting.MANAGER.get().get(Registries.MENU);
        screenHandlers.register(DarkEnchanting.id("dark_enchanter"), () -> DARK_ENCHANTER);
    }
}
