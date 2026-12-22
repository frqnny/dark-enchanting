package io.github.frqnny.darkenchanting.client;

import dev.architectury.registry.client.gui.MenuScreenRegistry;
import io.github.frqnny.darkenchanting.client.screen.DarkEnchanterScreen;
import io.github.frqnny.darkenchanting.init.ModGUIs;

public class DarkEnchantingClient {

    public static void init() {
        MenuScreenRegistry.registerScreenFactory(ModGUIs.DARK_ENCHANTER, DarkEnchanterScreen::new);
    }
}
