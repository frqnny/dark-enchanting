package io.github.frqnny.darkenchanting.init;

import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.Registrar;
import dev.architectury.registry.registries.RegistrySupplier;
import io.github.frqnny.darkenchanting.DarkEnchanting;
import io.github.frqnny.darkenchanting.block.DarkConduitBlock;
import io.github.frqnny.darkenchanting.block.DarkEnchanterBlock;
import io.github.frqnny.darkenchanting.item.TableUpgradeItem;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.*;

public class ModItems {
    public static RegistrySupplier<CreativeModeTab> GROUP;
    public static RegistrySupplier<Item> DARK_ENCHANTER_BLOCK;

    public static void init() {
        Registrar<CreativeModeTab> itemGroups = DarkEnchanting.MANAGER.get().get(Registries.CREATIVE_MODE_TAB);
        GROUP = itemGroups.register(DarkEnchanting.id("dark_enchanting"), () -> CreativeTabRegistry.create(
                Component.translatable("itemGroup.darkenchanting.dark_enchanting_group"),
                () -> DARK_ENCHANTER_BLOCK.get().getDefaultInstance()
        ));
        Registrar<Item> items = DarkEnchanting.MANAGER.get().get(Registries.ITEM);
        DARK_ENCHANTER_BLOCK = items.register(DarkEnchanterBlock.ID, () ->
                new BlockItem(ModBlocks.DARK_ENCHANTER.get(), new Item.Properties().arch$tab(GROUP).setId(getKey(DarkEnchanterBlock.ID))));
        items.register(DarkConduitBlock.ID, () ->
                new StandingAndWallBlockItem(ModBlocks.DARK_TORCH.get(), ModBlocks.DARK_TORCH_WALL.get(), Direction.DOWN, new Item.Properties().arch$tab(GROUP).setId(getKey(DarkConduitBlock.ID))));
        items.register(TableUpgradeItem.ID, () ->
                new TableUpgradeItem(new Item.Properties().arch$tab(GROUP).stacksTo(1).rarity(Rarity.EPIC).setId(getKey(TableUpgradeItem.ID))));

    }


    private static ResourceKey<Item> getKey(Identifier identifier) {
        return ResourceKey.create(Registries.ITEM, identifier);
    }
}
